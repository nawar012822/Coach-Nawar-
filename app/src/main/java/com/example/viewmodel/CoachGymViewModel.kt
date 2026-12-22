package com.example.viewmodel

import android.app.Application
import android.graphics.Bitmap
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.withTransaction
import com.example.ai.AiStreamChunk
import com.example.ai.CoachAction
import com.example.ai.CoachActionParser
import com.example.ai.CoachAiRepository
import com.example.ai.FirebaseCoachAiRepository
import com.example.analytics.FitnessAnalyticsEngine
import com.example.auth.deleteLocalAvatarIfAny
import com.example.data.local.BackupRepository
import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CoachGymDatabase
import com.example.data.local.ExerciseCatalogEntity
import com.example.data.local.ManualHealthLogEntity
import com.example.data.local.MealEntryEntity
import com.example.data.local.PendingBackupImport
import com.example.data.local.PreferencesRepository
import com.example.data.local.ExtraExerciseSeed
import com.example.data.local.SeedData
import com.example.data.local.SetLogEntity
import com.example.data.local.WaterLogEntity
import com.example.data.local.WorkoutDayEntity
import com.example.data.local.WorkoutPlanExerciseEntity
import com.example.data.model.AiGeneratedPlan
import com.example.data.model.AiPlanUiState
import com.example.data.model.AppTab
import com.example.data.model.CustomSchedulePreset
import com.example.data.model.FitnessAnalyticsSnapshot
import com.example.data.model.FitnessGoal
import com.example.data.model.FocusArea
import com.example.data.model.HealthMetrics
import com.example.data.model.HealthSyncStatus
import com.example.data.model.MealScanUiState
import com.example.data.model.MealType
import com.example.data.model.ParsedMealScan
import com.example.data.model.PresetFoodItem
import com.example.data.model.ReminderSettings
import com.example.data.model.RestTimerState
import com.example.data.model.SetItemUi
import com.example.data.model.ThemeMode
import com.example.data.model.UserProfile
import com.example.data.model.WorkoutExerciseDetail
import com.example.data.model.arabDayName
import com.example.data.model.todayArabDayIndex
import com.example.data.model.activeCycleLength
import com.example.data.model.cycleSlotFor
import com.example.data.remote.UserProfileRepository
import com.example.health.HealthConnectManager
import com.example.notifications.CHANNEL_WORKOUT
import com.example.notifications.NotificationScheduler
import com.example.notifications.RestHaptics
import com.example.notifications.showCoachNotification
import com.example.ui.components.DailyHistoryItem
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.format.DateTimeFormatter

private const val TAG = "CoachGymVM"

data class DayWorkoutSummary(
    val day: WorkoutDayEntity,
    val exercises: List<WorkoutExerciseDetail>,
    val completedSets: Int,
    val totalSets: Int
) {
    val progress: Float
        get() = if (totalSets == 0) 0f else (completedSets.toFloat() / totalSets.toFloat()).coerceIn(0f, 1f)
}

@OptIn(ExperimentalCoroutinesApi::class)
class CoachGymViewModel(application: Application) : AndroidViewModel(application) {

    private val db = CoachGymDatabase.getInstance(application)
    private val workoutDao = db.workoutDao()
    private val nutritionDao = db.nutritionDao()
    private val chatDao = db.chatDao()
    private val prefs = PreferencesRepository(application)
    val healthManager = HealthConnectManager(application)
    private val scheduler = NotificationScheduler(application)
    private val haptics = RestHaptics(application)
    private val aiRepository: CoachAiRepository = FirebaseCoachAiRepository(application)
    private val profileRepo = UserProfileRepository(application)
    private val backupRepo = BackupRepository(application, db, prefs)
    private var activeUserId: String? = null
    private val _pendingBackupImport = MutableStateFlow<PendingBackupImport?>(null)
    val pendingBackupImport: StateFlow<PendingBackupImport?> = _pendingBackupImport.asStateFlow()
    private var profileSyncJob: Job? = null
    private val _isProfileSyncedCloud = MutableStateFlow(false)
    val isProfileSyncedCloud: StateFlow<Boolean> = _isProfileSyncedCloud.asStateFlow()

    val onboardingCompleted: StateFlow<Boolean?> = prefs.onboardingCompleted
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private data class CoachUndoSnapshot(
        val previousProfile: UserProfile,
        val profileChanged: Boolean,
        val previousOverrideDay: Int?,
        val waterDeltaAdded: Int,
        val previousRestSeconds: Int?,
        val insertedMealIds: List<Long>
    )
    private var lastUndoSnapshot: CoachUndoSnapshot? = null
    private val _canUndoCoachAction = MutableStateFlow(false)
    val canUndoCoachAction: StateFlow<Boolean> = _canUndoCoachAction.asStateFlow()

    private val _todayDate = MutableStateFlow(LocalDate.now())
    private val todayIsoFlow: StateFlow<String> = _todayDate.map { it.toString() }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        LocalDate.now().toString()
    )
    private val currentTodayIso: String get() = _todayDate.value.toString()

    val cycleLength: StateFlow<Int> = prefs.cycleLength.stateIn(viewModelScope, SharingStarted.Eagerly, 7)
    val cycleAnchorIso: StateFlow<String> = prefs.cycleAnchor.stateIn(viewModelScope, SharingStarted.Eagerly, "")

    /** رقم يوم الدورة النهاردة (أسبوعي = يوم الأسبوع، متحرك = (النهاردة − المرساة) mod طول الدورة). */
    val calendarTodayDayIndex: Int
        get() = cycleSlotFor(_todayDate.value, cycleLength.value, cycleAnchorIso.value)

    val themeMode: StateFlow<ThemeMode> = prefs.themeMode.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ThemeMode.DARK
    )

    val overrideTodayDayIndex: StateFlow<Int> = prefs.overrideTodayDayIndex.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        -1
    )

    val todayDayIndex: StateFlow<Int> = combine(
        overrideTodayDayIndex, _todayDate, cycleLength, cycleAnchorIso
    ) { override, date, len, anchor ->
        if (override in 0..6) override else cycleSlotFor(date, len, anchor)
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        todayArabDayIndex()
    )

    private val _currentTab = MutableStateFlow(AppTab.HOME)
    val currentTab: StateFlow<AppTab> = _currentTab.asStateFlow()

    private val _selectedDayIndex = MutableStateFlow(todayArabDayIndex())
    val selectedDayIndex: StateFlow<Int> = _selectedDayIndex.asStateFlow()

    private val _hcMetrics = MutableStateFlow(HealthMetrics(status = HealthSyncStatus.NEEDS_PERMISSION))
    val isRefreshingHealth = MutableStateFlow(false)

    private val _restTimer = MutableStateFlow(RestTimerState())
    val restTimer: StateFlow<RestTimerState> = _restTimer.asStateFlow()
    private var timerJob: Job? = null

    private val _isAiGenerating = MutableStateFlow(false)
    val isAiGenerating: StateFlow<Boolean> = _isAiGenerating.asStateFlow()

    private val _aiError = MutableStateFlow<String?>(null)
    val aiError: StateFlow<String?> = _aiError.asStateFlow()

    private val _streamingPreview = MutableStateFlow<String?>(null)
    val streamingPreview: StateFlow<String?> = _streamingPreview.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    private val _openPlanBuilderSignal = MutableStateFlow(false)
    val openPlanBuilderSignal: StateFlow<Boolean> = _openPlanBuilderSignal.asStateFlow()

    val isLiveGeminiAvailable: Boolean
        get() = aiRepository.isLiveGeminiAvailable()

    val userProfile: StateFlow<UserProfile> = prefs.userProfile.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        UserProfile()
    )

    val reminderSettings: StateFlow<ReminderSettings> = prefs.reminderSettings.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        ReminderSettings()
    )

    private val _aiPlanState = MutableStateFlow<AiPlanUiState>(AiPlanUiState.Idle)
    val aiPlanState: StateFlow<AiPlanUiState> = _aiPlanState.asStateFlow()

    private val _mealScanState = MutableStateFlow<MealScanUiState>(MealScanUiState.Idle)
    val mealScanState: StateFlow<MealScanUiState> = _mealScanState.asStateFlow()

    val activeSplitLabel: StateFlow<String> = prefs.activeSplitLabel.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        "يومين لعب ويوم راحة"
    )

    val workoutDays: StateFlow<List<WorkoutDayEntity>> = workoutDao.observeDays().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        SeedData.twoOnOneOffDays
    )

    val exerciseCatalog: StateFlow<List<ExerciseCatalogEntity>> = workoutDao.observeCatalog().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val mealsToday: StateFlow<List<MealEntryEntity>> = todayIsoFlow
        .flatMapLatest { iso -> nutritionDao.observeMealsForDate(iso) }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            emptyList()
        )

    val waterCupsToday: StateFlow<Int> = todayIsoFlow
        .flatMapLatest { iso -> nutritionDao.observeWaterForDate(iso) }
        .map { it?.cups ?: 0 }
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            0
        )

    val chatMessages: StateFlow<List<ChatMessageEntity>> = chatDao.observeMessages().stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyList()
    )

    val healthMetrics: StateFlow<HealthMetrics> = combine(
        _hcMetrics,
        todayIsoFlow.flatMapLatest { iso -> nutritionDao.observeManualHealthForDate(iso) }
    ) { hc, manual ->
        when {
            hc.status == HealthSyncStatus.CONNECTED_SYNCED -> hc
            manual != null -> {
                val t = java.time.Instant.ofEpochMilli(manual.updatedAt)
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalTime()
                    .format(DateTimeFormatter.ofPattern("HH:mm"))
                HealthMetrics(
                    steps = manual.steps,
                    caloriesBurned = manual.caloriesBurned,
                    heartRateBpm = manual.heartRateBpm,
                    isManual = true,
                    status = HealthSyncStatus.MANUAL_FALLBACK,
                    lastSyncedLabel = "إدخال يدوي الساعة $t",
                    statusMessageAr = "تظهر الآن القيم الاحتياطية المسجلة يدويًا. يمكنك مزامنة Health Connect في أي وقت."
                )
            }
            else -> hc
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        HealthMetrics()
    )

    val analyticsSnapshot: StateFlow<FitnessAnalyticsSnapshot> = combine(
        workoutDao.observeAllSetLogs(),
        workoutDao.observeAllPlanExercises(),
        workoutDao.observeCatalog(),
        todayIsoFlow
    ) { allLogs, plans, catalog, todayIso ->
        FitnessAnalyticsEngine.compute(
            allLogs = allLogs,
            plans = plans,
            catalog = catalog,
            todayIso = todayIso
        )
    }.flowOn(Dispatchers.Default).stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        FitnessAnalyticsSnapshot()
    )

    val bodyWeightLogs: StateFlow<List<BodyWeightLogEntity>> = nutritionDao.observeWeightLogs()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dailyHistoryItems: StateFlow<List<DailyHistoryItem>> = combine(
        workoutDao.observeAllSetLogs(),
        workoutDao.observeCatalog(),
        workoutDao.observeAllPlanExercises(),
        nutritionDao.observeAllMeals(),
        nutritionDao.observeAllWaterLogs()
    ) { allLogs, catalog, plans, allMeals, allWater ->
        val catalogById = catalog.associateBy { it.id }
        val plansById = plans.associateBy { it.id }
        val completedByDate = allLogs.filter { it.isCompleted }.groupBy { it.dateIso }
        val mealsByDate = allMeals.groupBy { it.dateIso }
        val waterByDate = allWater.associate { it.dateIso to it.cups }
        val allDates = (completedByDate.keys + mealsByDate.keys + waterByDate.keys)
            .sortedDescending()
        allDates.take(60).map { dateIso ->
            val setsForDay = completedByDate[dateIso].orEmpty()
            val mealsForDay = mealsByDate[dateIso].orEmpty()
            val volume = setsForDay.sumOf { log ->
                val w = log.weightKg.trim().replace(',', '.').toDoubleOrNull()?.coerceAtLeast(0.0) ?: 0.0
                val r = log.reps.trim().toIntOrNull() ?: 0
                w * r
            }
            val exLines = setsForDay.groupBy { log ->
                val exId = log.exerciseId.ifBlank { plansById[log.planExerciseId]?.exerciseId.orEmpty() }
                catalogById[exId]?.nameAr ?: "تمرين"
            }.map { (name, logs) ->
                val formatted = logs.sortedBy { it.setNumber }.map { s ->
                    "${s.weightKg.ifBlank { "0" }}كجم×${s.reps.ifBlank { "0" }}"
                }
                name to formatted
            }
            DailyHistoryItem(
                dateIso = dateIso,
                completedSetsCount = setsForDay.size,
                totalVolumeKg = volume,
                totalCalories = mealsForDay.sumOf { it.calories },
                totalProteinG = mealsForDay.sumOf { it.proteinG },
                waterCups = waterByDate[dateIso] ?: 0,
                exerciseLines = exLines,
                meals = mealsForDay
            )
        }
    }.flowOn(Dispatchers.Default).stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val allDaySummaries: StateFlow<Map<Int, DayWorkoutSummary>> = combine(
        workoutDao.observeDays(),
        workoutDao.observeCatalog(),
        workoutDao.observeAllPlanExercises(),
        todayIsoFlow.flatMapLatest { iso -> workoutDao.observeSetLogsForDate(iso) },
        analyticsSnapshot
    ) { days, catalog, plans, logs, analytics ->
        val todayIso = currentTodayIso
        val catalogById = catalog.associateBy { it.id }
        val logsByPlan = logs.groupBy { it.planExerciseId }
        val plansByDay = plans.groupBy { it.dayIndex }

        days.associate { day ->
            val items = (plansByDay[day.dayIndex] ?: emptyList())
                .sortedBy { it.orderIndex }
                .mapNotNull { plan ->
                    val ex = catalogById[plan.exerciseId] ?: return@mapNotNull null
                    val exLogs = (logsByPlan[plan.id] ?: emptyList()).associateBy { it.setNumber }
                    val prevBySet = analytics.previousSetsByPlan[plan.id].orEmpty()
                    val pr = analytics.personalRecordsByExercise[ex.id]
                    val overload = analytics.overloadSuggestionsByPlan[plan.id]
                    val sets = (1..plan.targetSets).map { num ->
                        val log = exLogs[num]
                        val prev = prevBySet[num]
                        val logW = log?.weightKg?.trim()?.replace(",", ".")?.toDoubleOrNull() ?: 0.0
                        val logR = log?.reps?.trim()?.toIntOrNull() ?: 0
                        val log1Rm = FitnessAnalyticsEngine.estimate1Rm(logW, logR)
                        val isSetPr = log?.isCompleted == true && pr != null &&
                            logW > 0.0 && logR > 0 && (
                                (logW >= pr.maxWeightKg - 0.01 && logR >= pr.bestRepsAtMax && pr.achievedDateIso == todayIso) ||
                                    logW > pr.maxWeightKg + 0.01 ||
                                    (log1Rm >= pr.est1RmKg - 0.5 && pr.achievedDateIso == todayIso)
                                )
                        SetItemUi(
                            setNumber = num,
                            weightKg = log?.weightKg ?: "",
                            reps = log?.reps ?: plan.targetReps.substringBefore("-"),
                            isCompleted = log?.isCompleted ?: false,
                            prevWeightKg = prev?.weightKg?.takeIf { it.isNotBlank() },
                            prevReps = prev?.reps?.takeIf { it.isNotBlank() },
                            isPr = isSetPr
                        )
                    }
                    WorkoutExerciseDetail(
                        planId = plan.id,
                        dayIndex = plan.dayIndex,
                        orderIndex = plan.orderIndex,
                        targetSets = plan.targetSets,
                        targetReps = plan.targetReps,
                        exerciseId = ex.id,
                        nameAr = ex.nameAr,
                        muscleGroupAr = ex.muscleGroupAr,
                        altGroup = ex.altGroup,
                        equipmentAr = ex.equipmentAr,
                        difficultyAr = ex.difficultyAr,
                        illustrationKey = ex.illustrationKey,
                        steps = ex.stepsJoined.split("||").filter { it.isNotBlank() },
                        postureTips = ex.postureJoined.split("||").filter { it.isNotBlank() },
                        commonMistakes = ex.mistakesJoined.split("||").filter { it.isNotBlank() },
                        sets = sets,
                        overloadSuggestion = overload,
                        personalRecord = pr
                    )
                }
            val totalSets = items.sumOf { it.sets.size }
            val completedSets = items.sumOf { item -> item.sets.count { it.isCompleted } }
            day.dayIndex to DayWorkoutSummary(day, items, completedSets, totalSets)
        }
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        emptyMap()
    )

    val todaySummary: StateFlow<DayWorkoutSummary?> = combine(
        allDaySummaries,
        todayDayIndex
    ) { map, idx -> map[idx] }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val selectedDaySummary: StateFlow<DayWorkoutSummary?> = combine(
        allDaySummaries,
        _selectedDayIndex
    ) { map, idx -> map[idx] }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        viewModelScope.launch {
            // الأسماء («يوم 1..») بتتغير حسب نظام الجدول
            cycleLength.collect { activeCycleLength = it }
        }
        viewModelScope.launch {
            seedOfflineDatabaseIfNeeded()
            val savedOverride = prefs.overrideTodayDayIndex.first()
            val startSlot = cycleSlotFor(_todayDate.value, prefs.cycleLength.first(), prefs.cycleAnchor.first())
            _selectedDayIndex.value = if (savedOverride in 0..6) savedOverride else startSlot
            refreshHealthConnect()
            val savedReminders = prefs.reminderSettings.first()
            reapplyReminders(savedReminders, dayIndex = if (savedOverride in 0..6) savedOverride else startSlot)
        }
    }

    fun refreshTodayDateIfNeeded() {
        val now = LocalDate.now()
        if (now != _todayDate.value) {
            _todayDate.value = now
            if (overrideTodayDayIndex.value !in 0..6) {
                _selectedDayIndex.value = calendarTodayDayIndex
            }
        }
    }

    fun reportErrorMessage(msg: String) {
        postMessage(msg)
    }

    private suspend fun seedOfflineDatabaseIfNeeded() {
        // Always refresh built-in catalog so newly added machines/plank/stretches appear immediately
        workoutDao.upsertCatalog(SeedData.exerciseCatalog + ExtraExerciseSeed.items)
        val scheduleVersion = prefs.getScheduleVersion()
        if (workoutDao.planCount() == 0) {
            // النهاردة = يوم الراحة (slot 2) → بكرة رجل، وبعده علوي، وبعده راحة، وبعدها دفع وسحب...
            applyRollingCycleSeed(todaySlot = 2)
            prefs.saveScheduleMeta(version = 9, label = "يومين لعب ويوم راحة")
        } else if (scheduleVersion < 9) {
            prefs.saveScheduleMeta(version = 9, label = prefs.activeSplitLabel.first())
        }
    }

    /** يطبّق دورة الـ6 أيام (يومين لعب + راحة) ويظبط المرساة بحيث النهاردة = [todaySlot]. */
    private suspend fun applyRollingCycleSeed(todaySlot: Int) {
        db.withTransaction {
            workoutDao.clearAllPlanExercises()
            workoutDao.upsertDays(SeedData.twoOnOneOffDays)
            workoutDao.deleteDaysFrom(SeedData.CYCLE_LENGTH)
            workoutDao.insertPlanExercises(SeedData.twoOnOneOffAssignments)
        }
        val slot = todaySlot.coerceIn(0, SeedData.CYCLE_LENGTH - 1)
        prefs.saveCycle(SeedData.CYCLE_LENGTH, LocalDate.now().minusDays(slot.toLong()).toString())
        prefs.saveOverrideTodayDayIndex(-1)
    }

    private suspend fun useWeeklyCycle() {
        if (prefs.cycleLength.first() != 7) prefs.saveCycle(7, "")
    }

    // === Google Auth & Firestore Personal Profile Sync ===
    fun bindAuthenticatedUser(user: FirebaseUser) {
        if (activeUserId == user.uid && profileSyncJob?.isActive == true) return
        profileSyncJob?.cancel()
        activeUserId = user.uid
        _isProfileSyncedCloud.value = false

        profileSyncJob = viewModelScope.launch {
            val previousUid = prefs.getLastUserUid()
            if (previousUid.isNotEmpty() && previousUid != user.uid) {
                val previousAvatar = prefs.userProfile.first().localAvatarPath
                deleteLocalAvatarIfAny(getApplication(), previousAvatar)
                db.withTransaction {
                    workoutDao.clearAllSetLogs()
                    nutritionDao.clearAllMeals()
                    nutritionDao.clearAllWaterLogs()
                    nutritionDao.clearAllManualHealthLogs()
                    nutritionDao.clearAllWeightLogs()
                    chatDao.clearAll()
                }
                prefs.clearAccountProfile()
            }
            prefs.saveLastUserUid(user.uid)

            // Seed immediate local Google identity if local profile is still blank
            val localInitial = prefs.userProfile.first()
            val mergedLocal = localInitial.copy(
                displayName = localInitial.displayName.ifBlank { user.displayName.orEmpty() },
                email = user.email.orEmpty().ifBlank { localInitial.email },
                photoUrl = user.photoUrl?.toString()?.takeIf { it.startsWith("https://") && it.length <= 512 }
                    ?: localInitial.photoUrl
            )
            if (mergedLocal != localInitial) {
                prefs.saveUserProfile(mergedLocal)
            }

            profileRepo.observeProfile(user.uid)
                .catch { e ->
                    if (e is CancellationException) throw e
                    _isProfileSyncedCloud.value = false
                    if (e is FirebaseFirestoreException) {
                        Log.w(TAG, "Profile sync listener failed (${e.code})", e)
                    } else {
                        Log.w(TAG, "Profile sync listener error", e)
                    }
                }
                .collect { remote ->
                    val currentLocal = prefs.userProfile.first()
                    if (remote != null) {
                        val merged = remote.copy(
                            displayName = remote.displayName.ifBlank { user.displayName.orEmpty() },
                            email = remote.email.ifBlank { user.email.orEmpty() },
                            photoUrl = remote.photoUrl
                                ?: user.photoUrl?.toString()?.takeIf { it.startsWith("https://") },
                            localAvatarPath = currentLocal.localAvatarPath
                        )
                        prefs.saveUserProfile(merged)
                        prefs.saveOnboardingCompleted(true)
                        _isProfileSyncedCloud.value = true
                    } else {
                        val toSeed = currentLocal.copy(
                            displayName = currentLocal.displayName.ifBlank { user.displayName.orEmpty() },
                            email = currentLocal.email.ifBlank { user.email.orEmpty() },
                            photoUrl = currentLocal.photoUrl
                                ?: user.photoUrl?.toString()?.takeIf { it.startsWith("https://") }
                        )
                        prefs.saveUserProfile(toSeed)
                        val result = profileRepo.upsertProfile(user.uid, toSeed)
                        _isProfileSyncedCloud.value = result.isSuccess
                    }
                }
        }
    }

    fun completeOnboarding(profile: UserProfile) {
        viewModelScope.launch {
            prefs.saveOnboardingCompleted(true)
            saveUserProfile(profile)
            reapplyReminders(reminderSettings.value)
        }
    }

    fun exportBackupToUri(uri: Uri) {
        viewModelScope.launch {
            val result = backupRepo.exportToUri(uri)
            result.onSuccess { s ->
                postMessage("تم تصدير النسخة الاحتياطية (${s.setLogsCount} مجموعة، ${s.mealsCount} وجبة، ${s.chatCount} رسالة).")
            }.onFailure { e ->
                Log.e(TAG, "Backup export failed", e)
                postMessage(e.localizedMessage ?: "تعذّر تصدير النسخة الاحتياطية.")
            }
        }
    }

    fun requestBackupImportPreview(uri: Uri) {
        viewModelScope.launch {
            val result = backupRepo.peekBackupUri(uri)
            result.onSuccess { summary ->
                _pendingBackupImport.value = PendingBackupImport(uri = uri, summary = summary)
            }.onFailure { e ->
                Log.e(TAG, "Backup preview failed", e)
                postMessage(e.localizedMessage ?: "الملف مش صالح أو تعذّر قراءته.")
            }
        }
    }

    fun dismissPendingBackupImport() {
        _pendingBackupImport.value = null
    }

    fun confirmPendingBackupImport() {
        val pending = _pendingBackupImport.value ?: return
        _pendingBackupImport.value = null
        viewModelScope.launch {
            val result = backupRepo.importFromUri(pending.uri)
            result.onSuccess { (s, importedProfile) ->
                if (importedProfile != null) {
                    val uid = activeUserId
                    if (uid != null) {
                        val syncRes = profileRepo.upsertProfile(uid, importedProfile)
                        _isProfileSyncedCloud.value = syncRes.isSuccess
                    }
                }
                reapplyReminders(reminderSettings.value)
                postMessage("تم استيراد النسخة الاحتياطية (${s.setLogsCount} مجموعة، ${s.mealsCount} وجبة، ${s.weightLogsCount} قراءة وزن).")
            }.onFailure { e ->
                Log.e(TAG, "Backup import failed", e)
                postMessage(e.localizedMessage ?: "الملف مش صالح أو تعذّر استيراده.")
            }
        }
    }

    fun logBodyWeight(weightKg: Double) {
        val safe = weightKg.coerceIn(25.0, 280.0)
        viewModelScope.launch {
            nutritionDao.upsertWeightLog(BodyWeightLogEntity(currentTodayIso, safe))
            val updated = userProfile.value.copy(weightKg = safe)
            saveUserProfile(updated)
        }
    }

    suspend fun deleteAccountAndAllData(): Result<Unit> = withContext(NonCancellable) {
        runCatching {
            val uid = activeUserId
            if (uid != null) {
                profileRepo.deleteProfile(uid).getOrThrow()
            }
            val currentLocalAvatar = prefs.userProfile.first().localAvatarPath
            deleteLocalAvatarIfAny(getApplication(), currentLocalAvatar)
            db.withTransaction {
                workoutDao.clearAllSetLogs()
                nutritionDao.clearAllMeals()
                nutritionDao.clearAllWaterLogs()
                nutritionDao.clearAllManualHealthLogs()
                nutritionDao.clearAllWeightLogs()
                chatDao.clearAll()
            }
            prefs.clearAccountProfile()
            prefs.saveLastUserUid("")
            profileSyncJob?.cancel()
            profileSyncJob = null
            activeUserId = null
            _isProfileSyncedCloud.value = false
        }
    }

    suspend fun prepareForSignOut() {
        withContext(NonCancellable) {
            profileSyncJob?.cancel()
            profileSyncJob = null
            activeUserId = null
            _isProfileSyncedCloud.value = false
        }
    }

    fun selectTab(tab: AppTab) {
        _currentTab.value = tab
    }

    fun selectDay(dayIndex: Int) {
        _selectedDayIndex.value = dayIndex.coerceIn(0, 6)
    }

    fun setTodayWorkoutDay(dayIndex: Int) {
        viewModelScope.launch {
            val len = prefs.cycleLength.first()
            val safe = dayIndex.coerceIn(0, (if (len == 7) 7 else len) - 1)
            if (len != 7) {
                // في الدورة المتحركة تثبيت اليوم = إعادة ضبط المرساة عشان الدورة تكمل صح بعده
                prefs.saveCycle(len, _todayDate.value.minusDays(safe.toLong()).toString())
                prefs.saveOverrideTodayDayIndex(-1)
            } else {
                prefs.saveOverrideTodayDayIndex(safe)
            }
            _selectedDayIndex.value = safe
            reapplyReminders(reminderSettings.value, dayIndex = safe)
            val title = workoutDays.value.firstOrNull { it.dayIndex == safe }?.titleAr
                ?: arabDayName(safe)
            postMessage("تم تحديد تمرين النهاردة: $title (${arabDayName(safe)})")
        }
    }

    fun useAutoTodayDay() {
        viewModelScope.launch {
            prefs.saveOverrideTodayDayIndex(-1)
            _selectedDayIndex.value = calendarTodayDayIndex
            reapplyReminders(reminderSettings.value, dayIndex = calendarTodayDayIndex)
            postMessage("رجعنا لتمرين اليوم التلقائي (${arabDayName(calendarTodayDayIndex)}).")
        }
    }

    fun consumeOpenPlanBuilderSignal() {
        _openPlanBuilderSignal.value = false
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch {
            prefs.saveThemeMode(mode)
        }
    }

    fun cycleThemeMode() {
        val next = when (themeMode.value) {
            ThemeMode.DARK -> ThemeMode.LIGHT
            ThemeMode.LIGHT -> ThemeMode.DARK
            ThemeMode.SYSTEM -> ThemeMode.DARK
        }
        setThemeMode(next)
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun postMessage(msg: String) {
        _snackbarMessage.value = msg
    }

    // === Health Connect + Manual Fallback ===
    fun refreshHealthConnect() {
        if (isRefreshingHealth.value) return
        viewModelScope.launch {
            isRefreshingHealth.value = true
            try {
                _hcMetrics.value = healthManager.readTodayMetrics()
            } finally {
                isRefreshingHealth.value = false
            }
        }
    }

    fun saveManualHealthMetrics(steps: Long, caloriesBurned: Int, heartRateBpm: Int) {
        viewModelScope.launch {
            nutritionDao.upsertManualHealth(
                ManualHealthLogEntity(
                    dateIso = currentTodayIso,
                    steps = steps.coerceAtLeast(0L),
                    caloriesBurned = caloriesBurned.coerceAtLeast(0),
                    heartRateBpm = heartRateBpm.coerceIn(0, 240)
                )
            )
            postMessage("تم حفظ القراءات اليدوية بنجاح.")
        }
    }

    // === Reminders & Motivational Notifications ===
    private fun resolveDayMeta(dayIndex: Int? = null): Pair<String, Boolean> {
        val activeIdx = (dayIndex ?: todayDayIndex.value).coerceIn(0, 6)
        val day = workoutDays.value.firstOrNull { it.dayIndex == activeIdx }
            ?: SeedData.twoOnOneOffDays.firstOrNull { it.dayIndex == activeIdx }
        return (day?.titleAr.orEmpty()) to (day?.isRestDay == true)
    }

    private fun reapplyReminders(settings: ReminderSettings, dayIndex: Int? = null) {
        val (title, isRest) = resolveDayMeta(dayIndex)
        scheduler.applySchedule(settings, todayTitle = title, isRestDay = isRest)
    }

    fun saveAndApplyReminders(settings: ReminderSettings) {
        viewModelScope.launch {
            prefs.saveReminderSettings(settings)
            reapplyReminders(settings)
            postMessage("تم تحديث وجدولة التنبيهات والرسائل التشجيعية.")
        }
    }

    fun sendMotivationNotificationNow(customNote: String? = null) {
        val (title, isRest) = resolveDayMeta()
        scheduler.sendMotivationNow(todayTitle = title, isRestDay = isRest, customNote = customNote)
        postMessage("تم إرسال رسالة تشجيعية لهاتفك (وللساعة إن كانت متصلة).")
    }

    fun sendTestNotification() {
        scheduler.sendTestNotification()
        postMessage("تم إرسال إشعار تجريبي لهاتفك (وسيظهر على الساعة إن كانت متصلة).")
    }

    // === Workouts & Schedule Editing ===
    fun updateSetLog(
        planId: Long,
        exerciseName: String,
        setNumber: Int,
        weightKg: String,
        reps: String,
        isCompleted: Boolean,
        startTimerIfCompleted: Boolean = false
    ) {
        viewModelScope.launch {
            val detail = allDaySummaries.value.values
                .asSequence()
                .flatMap { it.exercises.asSequence() }
                .firstOrNull { it.planId == planId }
            val prevPr = detail?.personalRecord
            val stableExId = detail?.exerciseId.orEmpty()

            workoutDao.upsertSetLog(
                SetLogEntity(
                    dateIso = currentTodayIso,
                    planExerciseId = planId,
                    setNumber = setNumber,
                    weightKg = weightKg,
                    reps = reps,
                    isCompleted = isCompleted,
                    exerciseId = stableExId
                )
            )
            if (isCompleted) {
                val parsedW = weightKg.trim().replace(",", ".").toDoubleOrNull() ?: 0.0
                val parsedR = reps.trim().toIntOrNull() ?: 0
                val brokePr = parsedW > 0.0 && parsedR > 0 && prevPr != null &&
                    FitnessAnalyticsEngine.isNewPersonalRecord(prevPr, parsedW, parsedR)
                if (brokePr) {
                    haptics.restFinished()
                    postMessage("رقم قياسي جديد (PR) في $exerciseName: ${FitnessAnalyticsEngine.formatKg(parsedW)} كجم × $parsedR!")
                } else if (startTimerIfCompleted) {
                    haptics.lightClick()
                }
                if (startTimerIfCompleted) {
                    val restSec = userProfile.value.defaultRestSeconds
                    startRestTimer(restSec, exerciseName)
                }
            }
        }
    }

    fun applyOverloadWeight(
        planId: Long,
        exerciseName: String,
        suggestedWeightKg: Double,
        sets: List<SetItemUi>
    ) {
        viewModelScope.launch {
            val stableExId = allDaySummaries.value.values
                .asSequence()
                .flatMap { it.exercises.asSequence() }
                .firstOrNull { it.planId == planId }
                ?.exerciseId.orEmpty()
            val formatted = FitnessAnalyticsEngine.formatKg(suggestedWeightKg)
            sets.filter { !it.isCompleted }.forEach { set ->
                workoutDao.upsertSetLog(
                    SetLogEntity(
                        dateIso = currentTodayIso,
                        planExerciseId = planId,
                        setNumber = set.setNumber,
                        weightKg = formatted,
                        reps = set.reps,
                        isCompleted = false,
                        exerciseId = stableExId
                    )
                )
            }
            postMessage("تم تطبيق الوزن المقترح ($formatted كجم) على $exerciseName!")
        }
    }

    fun swapExercise(planId: Long, newExercise: ExerciseCatalogEntity) {
        viewModelScope.launch {
            workoutDao.swapPlanExercise(planId, newExercise.id)
            workoutDao.clearSetLogsForExercise(currentTodayIso, planId)
            postMessage("تم استبدال التمرين بـ ${newExercise.nameAr}")
        }
    }

    fun getAlternativesFor(exercise: WorkoutExerciseDetail): List<ExerciseCatalogEntity> {
        return exerciseCatalog.value.filter {
            it.altGroup == exercise.altGroup && it.id != exercise.exerciseId
        }.ifEmpty {
            exerciseCatalog.value.filter {
                it.muscleGroupAr == exercise.muscleGroupAr && it.id != exercise.exerciseId
            }
        }
    }

    fun toggleRestDay(day: WorkoutDayEntity) {
        viewModelScope.launch {
            workoutDao.upsertDay(day.copy(isRestDay = !day.isRestDay))
        }
    }

    fun updateDayTitle(day: WorkoutDayEntity, newTitle: String, newFocus: String) {
        viewModelScope.launch {
            val cleanTitle = newTitle.trim().ifEmpty { day.titleAr }
            val titleChanged = cleanTitle != day.titleAr
            val template = if (titleChanged) templateDayIndexForTitle(cleanTitle) else null
            val becomesRest = template != null &&
                SeedData.twoOnOneOffDays.firstOrNull { it.dayIndex == template }?.isRestDay == true
            workoutDao.upsertDay(
                day.copy(
                    titleAr = cleanTitle,
                    focusMusclesAr = newFocus.trim().ifEmpty { day.focusMusclesAr },
                    isRestDay = if (template != null) becomesRest else day.isRestDay
                )
            )
            if (template != null) {
                // تغيير نوع اليوم بيبدّل تمارين اليوم أوتوماتيك لتمارين النوع الجديد
                workoutDao.clearDayExercises(day.dayIndex)
                workoutDao.insertPlanExercises(
                    SeedData.twoOnOneOffAssignments
                        .filter { it.dayIndex == template }
                        .map { it.copy(id = 0L, dayIndex = day.dayIndex) }
                )
                postMessage("اتغيّرت تمارين اليوم تلقائيًا لتمارين «$cleanTitle».")
            }
        }
    }

    /** يرجّع رقم يوم القالب في SeedData اللي يناسب عنوان اليوم، أو null لو مفيش قالب مناسب. */
    private fun templateDayIndexForTitle(title: String): Int? {
        val key = when {
            title.contains("راحة") -> "راحة"
            title.startsWith("سحب") || title.startsWith("ظهر") -> "سحب"
            title.startsWith("دفع") || title.startsWith("صدر") || title.startsWith("كتف") -> "دفع"
            title.startsWith("رجل") || title.startsWith("جزء سفلي") -> "رجل"
            title.startsWith("علوي") || title.startsWith("جزء علوي") -> "علوي"
            else -> return null
        }
        return SeedData.twoOnOneOffDays.firstOrNull { it.titleAr.startsWith(key) || (key == "راحة" && it.isRestDay) }
            ?.dayIndex
    }

    fun addExerciseToDay(dayIndex: Int, exerciseId: String, targetSets: Int, targetReps: String) {
        viewModelScope.launch {
            val currentCount = allDaySummaries.value[dayIndex]?.exercises?.size ?: 0
            workoutDao.insertPlanExercise(
                WorkoutPlanExerciseEntity(
                    dayIndex = dayIndex,
                    exerciseId = exerciseId,
                    orderIndex = currentCount,
                    targetSets = targetSets.coerceIn(1, 8),
                    targetReps = targetReps.ifBlank { "10-12" }
                )
            )
            postMessage("تمت إضافة التمرين إلى جدول اليوم.")
        }
    }

    fun removeExerciseFromDay(planId: Long) {
        viewModelScope.launch {
            workoutDao.deletePlanExercise(planId)
            postMessage("تم حذف التمرين من الجدول.")
        }
    }

    fun updatePlanExerciseTarget(planId: Long, targetSets: Int, targetReps: String) {
        viewModelScope.launch {
            val safeSets = targetSets.coerceIn(1, 8)
            workoutDao.updatePlanTarget(planId, safeSets, targetReps.ifBlank { "10-12" })
            postMessage("تم تعديل التمرين إلى $safeSets مجموعات.")
        }
    }

    fun applySchedulePreset(preset: CustomSchedulePreset) {
        viewModelScope.launch {
            when (preset) {
                CustomSchedulePreset.TWO_ON_ONE_OFF -> {
                    applyRollingCycleSeed(todaySlot = 0)
                }
                CustomSchedulePreset.PPL -> {
                    useWeeklyCycle()
                    db.withTransaction {
                        workoutDao.clearAllPlanExercises()
                        workoutDao.upsertDays(SeedData.defaultPplDays)
                        workoutDao.insertPlanExercises(SeedData.defaultPlanAssignments)
                    }
                }
            }
            prefs.saveActiveSplitLabel(preset.labelAr)
            postMessage("تم تطبيق نظام: ${preset.labelAr} مع الاحتفاظ بسجلك وأرقامك القياسية.")
        }
    }

    /**
     * Shifts the entire 7-day workout schedule (days + assigned exercises) forward (+1) or backward (-1).
     * All historical SetLogs remain intact because logs are keyed by exerciseId.
     */
    fun shiftEntireSchedule(deltaDays: Int) {
        viewModelScope.launch {
            val len = prefs.cycleLength.first()
            if (len != 7) {
                val anchor = runCatching { LocalDate.parse(prefs.cycleAnchor.first()) }.getOrDefault(_todayDate.value)
                val newAnchor = anchor.plusDays(deltaDays.toLong()).toString()
                prefs.saveCycle(len, newAnchor)
                prefs.saveOverrideTodayDayIndex(-1)
                val slot = cycleSlotFor(_todayDate.value, len, newAnchor)
                _selectedDayIndex.value = slot
                reapplyReminders(reminderSettings.value, dayIndex = slot)
                postMessage("تم تعديل الدورة • النهاردة: ${workoutDays.value.firstOrNull { it.dayIndex == slot }?.titleAr.orEmpty()}")
                return@launch
            }
            val shift = ((deltaDays % 7) + 7) % 7
            if (shift == 0) return@launch
            val currentDays = workoutDao.getAllDaysOnce()
            val currentPlans = workoutDao.getAllPlanExercisesOnce()
            if (currentDays.isEmpty()) return@launch

            val shiftedDays = currentDays.map { d ->
                d.copy(dayIndex = (d.dayIndex + shift) % 7)
            }.sortedBy { it.dayIndex }

            val shiftedPlans = currentPlans.map { p ->
                p.copy(id = 0, dayIndex = (p.dayIndex + shift) % 7)
            }

            db.withTransaction {
                workoutDao.clearAllPlanExercises()
                workoutDao.upsertDays(shiftedDays)
                workoutDao.insertPlanExercises(shiftedPlans)
            }
            prefs.saveOverrideTodayDayIndex(-1)
            val realToday = calendarTodayDayIndex
            _selectedDayIndex.value = realToday
            reapplyReminders(reminderSettings.value, dayIndex = realToday)
            val label = if (deltaDays > 0) "تم تقديم جدول الأسبوع يوم للأمام" else "تم تأخير جدول الأسبوع يوم للخلف"
            val todayTitle = shiftedDays.firstOrNull { it.dayIndex == realToday }?.titleAr.orEmpty()
            postMessage("$label • النهاردة: $todayTitle")
        }
    }

    /**
     * Aligns the user's 2-on / 1-off rotation (Rest -> Push -> Pull -> Rest -> Legs -> Push B -> Pull B)
     * so that [targetDayIndex] (usually today) lands on [anchorRoleIndex] (1=Push, 2=Pull, 3=Rest, 4=Legs).
     */
    fun alignTwoOnOneOffToDay(targetDayIndex: Int, anchorRoleIndex: Int) {
        viewModelScope.launch {
            // النهاردة = الدور اللي اخترته، وباقي الدورة بتكمل بنفس الترتيب بغض النظر عن يوم الأسبوع
            applyRollingCycleSeed(anchorRoleIndex)
            val slot = anchorRoleIndex.coerceIn(0, SeedData.CYCLE_LENGTH - 1)
            _selectedDayIndex.value = slot
            prefs.saveActiveSplitLabel("يومين لعب ويوم راحة")
            reapplyReminders(reminderSettings.value, dayIndex = slot)
            val title = SeedData.twoOnOneOffDays.firstOrNull { it.dayIndex == slot }?.titleAr.orEmpty()
            postMessage("تم ضبط الدورة ✅ النهاردة: $title")
        }
    }

    fun applyFocusedSchedule(
        focusAreas: Set<FocusArea>,
        trainingDaysPerWeek: Int,
        includeStretches: Boolean,
        preferredSets: Int = 3
    ) {
        viewModelScope.launch {
            val (days, assignments) = SeedData.buildFocusedSchedule(
                focusAreas = focusAreas,
                trainingDaysPerWeek = trainingDaysPerWeek,
                includeStretches = includeStretches,
                defaultSets = preferredSets
            )
            useWeeklyCycle()
            db.withTransaction {
                workoutDao.clearAllPlanExercises()
                workoutDao.upsertDays(days)
                workoutDao.insertPlanExercises(assignments)
            }
            val label = "تركيز مخصص ($trainingDaysPerWeek أيام • $preferredSets مجموعات)"
            prefs.saveActiveSplitLabel(label)
            postMessage("تم تطبيق جدول التركيز المخصص مع الحفاظ على تاريخك الرياضي!")
        }
    }

    fun createAndAddCustomExercise(
        dayIndex: Int,
        name: String,
        muscleGroup: String,
        equipment: String,
        sets: Int,
        reps: String,
        notes: String
    ) {
        viewModelScope.launch {
            val customId = "custom_${System.currentTimeMillis()}"
            val ex = ExerciseCatalogEntity(
                id = customId,
                nameAr = name.trim(),
                muscleGroupAr = muscleGroup.trim().ifBlank { "تمرين مخصص" },
                altGroup = "custom",
                equipmentAr = equipment.trim().ifBlank { "حر" },
                difficultyAr = "مخصص",
                illustrationKey = when {
                    muscleGroup.contains("ظهر") || muscleGroup.contains("قطن") || muscleGroup.contains("سحب") -> "pull"
                    muscleGroup.contains("رجل") || muscleGroup.contains("بطن") || muscleGroup.contains("بلانك") -> "legs"
                    else -> "push"
                },
                stepsJoined = notes.trim().ifBlank { "نفّذ التمرين بتحكم كامل وتنفس منتظم مع الحفاظ على استقامة الظهر." },
                postureJoined = "ثبّت عضلات الكور وتجنب المرجحة الزائدة أثناء الحركة.",
                mistakesJoined = "تجنب الأوزان المبالغ فيها أو إسراع مرحلة النزول."
            )
            workoutDao.upsertCatalogItem(ex)
            addExerciseToDay(dayIndex, customId, sets.coerceIn(1, 6), reps.ifBlank { "10-12" })
            postMessage("تمت إضافة تمرينك المخصص «${ex.nameAr}» لليوم.")
        }
    }

    fun generateAiWorkoutPlan(
        weightKg: Double,
        heightCm: Double,
        goal: FitnessGoal,
        splitPatternAr: String,
        focusAreas: Set<FocusArea>,
        preferredSets: Int,
        includeStretches: Boolean,
        customRequest: String
    ) {
        if (_aiPlanState.value is AiPlanUiState.Generating) return
        viewModelScope.launch {
            _aiPlanState.value = AiPlanUiState.Generating
            try {
                val targetProfile = userProfile.value.copy(
                    weightKg = weightKg,
                    heightCm = heightCm,
                    goal = goal
                )
                val catalogList = exerciseCatalog.value.ifEmpty { SeedData.exerciseCatalog + ExtraExerciseSeed.items }
                val plan = aiRepository.generateCustomWorkoutPlan(
                    profile = targetProfile,
                    splitPatternAr = splitPatternAr,
                    focusAreas = focusAreas,
                    preferredSets = preferredSets,
                    includeStretches = includeStretches,
                    customRequest = customRequest,
                    catalog = catalogList
                )
                _aiPlanState.value = AiPlanUiState.Preview(plan)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI plan generation timed out", e)
                _aiPlanState.value = AiPlanUiState.Error("الطلب اتأخر بسبب الشبكة، جرّب تاني يا بطل.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI plan generation failed", e)
                _aiPlanState.value = AiPlanUiState.Error(
                    e.localizedMessage ?: "حصلت مشكلة أثناء تصميم الجدول. تأكد من الإنترنت وجرّب تاني."
                )
            }
        }
    }

    fun applyAiGeneratedPlan(
        plan: AiGeneratedPlan,
        weightKg: Double,
        heightCm: Double,
        goal: FitnessGoal
    ) {
        viewModelScope.launch {
            val updatedProfile = userProfile.value.copy(weightKg = weightKg, heightCm = heightCm, goal = goal)
            prefs.saveUserProfile(updatedProfile)
            activeUserId?.let { uid ->
                val syncResult = profileRepo.upsertProfile(uid, updatedProfile)
                _isProfileSyncedCloud.value = syncResult.isSuccess
            }

            val dayEntities = plan.days.map { d ->
                WorkoutDayEntity(
                    dayIndex = d.dayIndex,
                    titleAr = d.titleAr,
                    focusMusclesAr = d.focusMusclesAr.ifBlank { if (d.isRestDay) "استشفاء ومشي خفيف" else "تمرين مخصص" },
                    isRestDay = d.isRestDay
                )
            }
            val planEntities = plan.days.flatMap { d ->
                d.exercises.mapIndexed { idx, ex ->
                    WorkoutPlanExerciseEntity(
                        dayIndex = d.dayIndex,
                        exerciseId = ex.exerciseId,
                        orderIndex = idx,
                        targetSets = ex.sets.coerceIn(1, 6),
                        targetReps = ex.reps
                    )
                }
            }
            useWeeklyCycle()
            db.withTransaction {
                workoutDao.clearAllPlanExercises()
                workoutDao.upsertDays(dayEntities)
                workoutDao.insertPlanExercises(planEntities)
            }
            prefs.saveActiveSplitLabel(plan.planTitleAr)

            chatDao.insertMessage(
                ChatMessageEntity(
                    role = "model",
                    text = "تم اعتماد وتطبيق جدول «${plan.planTitleAr}» يا بطل!\n${plan.coachSummaryAr}\n\n${plan.bmiNoteAr}\n${plan.calorieAdviceAr}".trim()
                )
            )
            _aiPlanState.value = AiPlanUiState.Idle
            postMessage("تم تطبيق جدول الكوتش «${plan.planTitleAr}» بنجاح!")
            _currentTab.value = AppTab.WORKOUT
        }
    }

    fun resetAiPlanState() {
        _aiPlanState.value = AiPlanUiState.Idle
    }

    // === Rest Timer ===
    fun setDefaultRestSeconds(seconds: Int) {
        viewModelScope.launch {
            prefs.saveDefaultRestSeconds(seconds)
            if (_restTimer.value.isVisible) {
                startRestTimer(seconds, _restTimer.value.exerciseName)
            }
        }
    }

    fun startRestTimer(seconds: Int, exerciseName: String) {
        timerJob?.cancel()
        val safeSec = seconds.coerceAtLeast(10)
        _restTimer.value = RestTimerState(
            isRunning = true,
            isVisible = true,
            totalSeconds = safeSec,
            remainingSeconds = safeSec,
            exerciseName = exerciseName,
            completedJustNow = false
        )
        runTimerLoop()
    }

    fun toggleRestTimerPause() {
        val current = _restTimer.value
        if (!current.isVisible) return
        if (current.isRunning) {
            timerJob?.cancel()
            _restTimer.value = current.copy(isRunning = false)
        } else {
            if (current.remainingSeconds <= 0) {
                startRestTimer(current.totalSeconds, current.exerciseName)
            } else {
                _restTimer.value = current.copy(isRunning = true, completedJustNow = false)
                runTimerLoop()
            }
        }
    }

    fun addRestSeconds(delta: Int) {
        val current = _restTimer.value
        if (!current.isVisible) return
        val newRemaining = (current.remainingSeconds + delta).coerceAtLeast(5)
        val newTotal = maxOf(current.totalSeconds, newRemaining)
        _restTimer.value = current.copy(
            remainingSeconds = newRemaining,
            totalSeconds = newTotal,
            completedJustNow = false
        )
    }

    fun dismissRestTimer() {
        timerJob?.cancel()
        _restTimer.value = RestTimerState()
    }

    private fun runTimerLoop() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (_restTimer.value.remainingSeconds > 0 && _restTimer.value.isRunning) {
                delay(1000L)
                val next = _restTimer.value.remainingSeconds - 1
                if (next <= 0) {
                    _restTimer.value = _restTimer.value.copy(
                        remainingSeconds = 0,
                        isRunning = false,
                        completedJustNow = true
                    )
                    haptics.restFinished()
                    val finishedName = _restTimer.value.exerciseName.ifBlank { "المجموعة الجاية" }
                    showCoachNotification(
                        context = getApplication(),
                        channelId = CHANNEL_WORKOUT,
                        notifId = 8888,
                        title = "انتهى وقت الراحة!",
                        body = "يلا ادخل على $finishedName يا بطل!",
                        highPriority = true
                    )
                } else {
                    _restTimer.value = _restTimer.value.copy(remainingSeconds = next)
                }
            }
        }
    }

    // === Nutrition & Water ===
    fun saveUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            prefs.saveUserProfile(profile)
            if (profile.weightKg in 25.0..280.0) {
                nutritionDao.upsertWeightLog(BodyWeightLogEntity(currentTodayIso, profile.weightKg))
            }
            val uid = activeUserId
            if (uid != null) {
                val syncResult = profileRepo.upsertProfile(uid, profile)
                _isProfileSyncedCloud.value = syncResult.isSuccess
                if (syncResult.isSuccess) {
                    postMessage("تم حفظ بياناتك ومزامنتها سحابيًا • هدفك ${profile.targetCalories} سعرة / ${profile.targetProteinGrams} جم بروتين.")
                } else {
                    postMessage("تم حفظ بياناتك محليًا (تعذرت المزامنة السحابية الآن). هدفك ${profile.targetCalories} سعرة.")
                }
            } else {
                postMessage("تم تحديث هدف السعرات (${profile.targetCalories} سعرة) والبروتين (${profile.targetProteinGrams} جم).")
            }
        }
    }

    fun addWaterCups(delta: Int) {
        viewModelScope.launch {
            val next = (waterCupsToday.value + delta).coerceIn(0, 40)
            nutritionDao.upsertWater(WaterLogEntity(currentTodayIso, next))
            if (delta > 0) haptics.lightClick()
        }
    }

    fun addPresetFood(food: PresetFoodItem, mealType: MealType) {
        viewModelScope.launch {
            nutritionDao.insertMeal(
                MealEntryEntity(
                    dateIso = currentTodayIso,
                    nameAr = "${food.nameAr} (${food.servingLabel})",
                    mealType = mealType.labelAr,
                    calories = food.calories,
                    proteinG = food.proteinG,
                    carbsG = food.carbsG,
                    fatG = food.fatG
                )
            )
            postMessage("تمت إضافة ${food.nameAr} إلى وجبات اليوم.")
        }
    }

    fun addCustomMeal(
        nameAr: String,
        mealType: MealType,
        calories: Int,
        proteinG: Int,
        carbsG: Int,
        fatG: Int
    ) {
        viewModelScope.launch {
            nutritionDao.insertMeal(
                MealEntryEntity(
                    dateIso = currentTodayIso,
                    nameAr = nameAr.trim(),
                    mealType = mealType.labelAr,
                    calories = calories.coerceAtLeast(0),
                    proteinG = proteinG.coerceAtLeast(0),
                    carbsG = carbsG.coerceAtLeast(0),
                    fatG = fatG.coerceAtLeast(0)
                )
            )
            postMessage("تم تسجيل الوجبة بنجاح.")
        }
    }

    fun deleteMeal(id: Long) {
        viewModelScope.launch {
            nutritionDao.deleteMealById(id)
        }
    }

    // === AI Meal Photo Scanner (Gemini Vision) ===
    fun analyzeMealPhoto(bitmap: Bitmap) {
        if (_mealScanState.value is MealScanUiState.Analyzing) return
        viewModelScope.launch {
            _mealScanState.value = MealScanUiState.Analyzing
            try {
                val parsed = aiRepository.analyzeMealPhoto(bitmap, userProfile.value)
                _mealScanState.value = MealScanUiState.Preview(parsed)
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Meal photo analysis timed out", e)
                _mealScanState.value = MealScanUiState.Error("التحليل اتأخر بسبب الشبكة، جرّب تاني يا بطل.")
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Meal photo analysis failed", e)
                _mealScanState.value = MealScanUiState.Error(
                    e.localizedMessage ?: "مقدرناش نحلل الصورة دلوقتي. تأكد من الإنترنت وجرّب صورة أوضح."
                )
            }
        }
    }

    fun saveScannedMeal(meal: ParsedMealScan, mealType: MealType) {
        val label = if (meal.estimatedPortionAr.isNotBlank()) {
            "${meal.mealNameAr} (${meal.estimatedPortionAr})"
        } else meal.mealNameAr
        addCustomMeal(
            nameAr = label,
            mealType = mealType,
            calories = meal.calories,
            proteinG = meal.proteinG,
            carbsG = meal.carbsG,
            fatG = meal.fatG
        )
        _mealScanState.value = MealScanUiState.Idle
    }

    fun resetMealScanState() {
        _mealScanState.value = MealScanUiState.Idle
    }

    // === AI Personal Trainer (Egyptian Dialect via Firebase AI Logic) ===
    private fun buildLiveAppContextSummary(): String {
        val sb = StringBuilder()
        val today = todaySummary.value
        if (today != null) {
            sb.appendLine("النظام النشط: ${activeSplitLabel.value}")
            sb.appendLine("تمرين اليوم: ${today.day.titleAr} (${today.day.focusMusclesAr}) — مكتمل ${today.completedSets}/${today.totalSets} مجموعة.")
            if (today.exercises.isNotEmpty()) {
                sb.appendLine("تمارين اليوم:")
                today.exercises.forEach { ex ->
                    val done = ex.sets.count { it.isCompleted }
                    val prTxt = ex.personalRecord?.let { " | PR: ${FitnessAnalyticsEngine.formatKg(it.maxWeightKg)}كجم×${it.bestRepsAtMax}" } ?: ""
                    val ovTxt = ex.overloadSuggestion?.let { " | مقترح: ${FitnessAnalyticsEngine.formatKg(it.suggestedWeightKg)}كجم" } ?: ""
                    sb.appendLine("- ${ex.nameAr} (${ex.equipmentAr}): ${ex.targetSets}×${ex.targetReps} (خلصت $done/${ex.sets.size})$prTxt$ovTxt")
                }
            }
        }
        val analytics = analyticsSnapshot.value
        if (analytics.muscleRecovery.isNotEmpty()) {
            val summary = analytics.muscleRecovery.joinToString("، ") { "${it.key.labelAr}: ${it.readinessPercent}% (${it.status.labelAr})" }
            sb.appendLine("استشفاء العضلات: $summary")
        }
        val topPrs = analytics.personalRecordsByExercise.values
            .sortedByDescending { it.maxWeightKg }
            .take(10)
        if (topPrs.isNotEmpty()) {
            val prLine = topPrs.joinToString("، ") {
                "${it.exerciseNameAr}: ${FitnessAnalyticsEngine.formatKg(it.maxWeightKg)}كجم×${it.bestRepsAtMax}"
            }
            sb.appendLine("أبرز الأرقام القياسية (PRs): $prLine")
        }
        val meals = mealsToday.value
        val cals = meals.sumOf { it.calories }
        val prot = meals.sumOf { it.proteinG }
        val prof = userProfile.value
        sb.appendLine("تغذية اليوم: أكل $cals من ${prof.targetCalories} سعرة | بروتين $prot من ${prof.targetProteinGrams} جم | ماء ${waterCupsToday.value}/${prof.waterGoalCups} كوب.")
        val hm = healthMetrics.value
        sb.appendLine("الساعة (معلوماتية فقط دون إضافة للسعرات): خطوات ${hm.steps} | حرق نشط ${hm.caloriesBurned} سعرة | نبض ${if (hm.heartRateBpm > 0) "${hm.heartRateBpm} BPM" else "غير متاح"}.")
        return sb.toString().trim()
    }

    fun sendRecordsSummaryToCoach() {
        val analytics = analyticsSnapshot.value
        val today = todaySummary.value
        val topPrs = analytics.personalRecordsByExercise.values
            .sortedByDescending { it.maxWeightKg }
            .take(8)
        val prSection = if (topPrs.isNotEmpty()) {
            topPrs.joinToString("\n") {
                "• ${it.exerciseNameAr}: ${FitnessAnalyticsEngine.formatKg(it.maxWeightKg)} كجم × ${it.bestRepsAtMax} عدة (${it.achievedDateIso})"
            }
        } else {
            "لسه مفيش أرقام قياسية متسجلة."
        }
        val cals = mealsToday.value.sumOf { it.calories }
        val prot = mealsToday.value.sumOf { it.proteinG }
        val prompt = buildString {
            appendLine("دي خلاصة أرقامي وسجلي الحالي في التطبيق يا كوتش، راجعها وقولي أركز على إيه وأزود إيه:")
            appendLine(prSection)
            if (today != null) {
                appendLine("تمرين النهاردة: ${today.day.titleAr} (${today.completedSets}/${today.totalSets} مجموعة)")
            }
            appendLine("الأكل النهاردة: $cals سعرة، $prot جم بروتين، ماء ${waterCupsToday.value} كوب.")
        }.trim()
        sendChatMessage(prompt, null)
    }

    fun clearUndoOffer() {
        _canUndoCoachAction.value = false
        lastUndoSnapshot = null
    }

    fun undoLastCoachAction() {
        val snap = lastUndoSnapshot ?: return
        lastUndoSnapshot = null
        _canUndoCoachAction.value = false
        viewModelScope.launch {
            if (snap.profileChanged) {
                saveUserProfile(snap.previousProfile)
            }
            snap.previousOverrideDay?.let { prevDay ->
                prefs.saveOverrideTodayDayIndex(prevDay)
                _selectedDayIndex.value = if (prevDay in 0..6) prevDay else calendarTodayDayIndex
                reapplyReminders(reminderSettings.value)
            }
            if (snap.waterDeltaAdded > 0) {
                val restored = (waterCupsToday.value - snap.waterDeltaAdded).coerceIn(0, 40)
                nutritionDao.upsertWater(WaterLogEntity(currentTodayIso, restored))
            }
            snap.previousRestSeconds?.let { prevSec ->
                prefs.saveDefaultRestSeconds(prevSec)
            }
            snap.insertedMealIds.forEach { mealId ->
                nutritionDao.deleteMealAndReturn(mealId)
            }
            postMessage("تم التراجع عن آخر تعديل للكوتش الذكي.")
        }
    }

    private suspend fun executeCoachActions(actions: List<CoachAction>): List<String> {
        val confirmations = mutableListOf<String>()
        val initialProfile = userProfile.value
        var currentProfile = initialProfile
        var profileChanged = false
        var prevOverrideDay: Int? = null
        var waterAddedTotal = 0
        var prevRestSeconds: Int? = null
        val addedMealIds = mutableListOf<Long>()

        actions.forEach { action ->
            when (action) {
                is CoachAction.SetTodayWorkout -> {
                    if (prevOverrideDay == null) {
                        prevOverrideDay = prefs.overrideTodayDayIndex.first()
                    }
                    setTodayWorkoutDay(action.dayIndex)
                    val title = resolveDayMeta(action.dayIndex).first.ifBlank { arabDayName(action.dayIndex) }
                    confirmations.add("تم تغيير تمرين النهاردة إلى: $title")
                }
                is CoachAction.AddWater -> {
                    waterAddedTotal += action.cups
                    val next = (waterCupsToday.value + waterAddedTotal).coerceIn(0, 40)
                    nutritionDao.upsertWater(WaterLogEntity(currentTodayIso, next))
                    haptics.lightClick()
                    confirmations.add("تم تسجيل ${action.cups} كوب ماء")
                }
                is CoachAction.UpdateGoal -> {
                    currentProfile = currentProfile.copy(goal = action.goal)
                    profileChanged = true
                    confirmations.add("تم تحديث هدفك إلى: ${action.goal.labelAr}")
                }
                is CoachAction.UpdateRestSeconds -> {
                    if (prevRestSeconds == null) {
                        prevRestSeconds = initialProfile.defaultRestSeconds
                    }
                    setDefaultRestSeconds(action.seconds)
                    confirmations.add("تم ضبط وقت الراحة الافتراضي على ${action.seconds} ثانية")
                }
                is CoachAction.StartRestTimer -> {
                    startRestTimer(action.seconds, action.label)
                    confirmations.add("بدأ مؤقت الراحة (${action.seconds} ثانية)")
                }
                is CoachAction.LogMeal -> {
                    val insertedId = nutritionDao.insertMealReturningId(
                        MealEntryEntity(
                            dateIso = currentTodayIso,
                            nameAr = action.nameAr,
                            mealType = action.mealType.labelAr,
                            calories = action.calories,
                            proteinG = action.proteinG,
                            carbsG = action.carbsG,
                            fatG = action.fatG
                        )
                    )
                    if (insertedId > 0L) addedMealIds.add(insertedId)
                    confirmations.add("تم تسجيل وجبة: ${action.nameAr} (${action.calories} سعرة)")
                }
                is CoachAction.UpdateWeight -> {
                    currentProfile = currentProfile.copy(weightKg = action.weightKg)
                    profileChanged = true
                    confirmations.add("تم تحديث الوزن إلى ${FitnessAnalyticsEngine.formatKg(action.weightKg)} كجم")
                }
                is CoachAction.UpdateHeight -> {
                    currentProfile = currentProfile.copy(heightCm = action.heightCm)
                    profileChanged = true
                    confirmations.add("تم تحديث الطول إلى ${FitnessAnalyticsEngine.formatKg(action.heightCm)} سم")
                }
                is CoachAction.UpdateActivityLevel -> {
                    currentProfile = currentProfile.copy(activityLevel = action.level)
                    profileChanged = true
                    confirmations.add("تم تحديث مستوى النشاط إلى: ${action.level.labelAr}")
                }
                is CoachAction.SendMotivationNow -> {
                    sendMotivationNotificationNow(action.customNote)
                    confirmations.add("تم إرسال رسالة تشجيعية لإشعاراتك")
                }
                is CoachAction.OpenTab -> {
                    selectTab(action.tab)
                    confirmations.add("تم فتح تبويب ${action.tab.labelAr}")
                }
                CoachAction.OpenPlanBuilder -> {
                    _openPlanBuilderSignal.value = true
                    confirmations.add("تم فتح مُصمّم الجدول الذكي")
                }
            }
        }
        if (profileChanged) {
            saveUserProfile(currentProfile)
        }
        val canUndo = profileChanged || prevOverrideDay != null || waterAddedTotal > 0 || prevRestSeconds != null || addedMealIds.isNotEmpty()
        if (canUndo) {
            lastUndoSnapshot = CoachUndoSnapshot(
                previousProfile = initialProfile,
                profileChanged = profileChanged,
                previousOverrideDay = prevOverrideDay,
                waterDeltaAdded = waterAddedTotal,
                previousRestSeconds = prevRestSeconds,
                insertedMealIds = addedMealIds
            )
            _canUndoCoachAction.value = true
        }
        return confirmations
    }

    fun sendChatMessage(rawPrompt: String, attachedImage: Bitmap? = null) {
        val prompt = rawPrompt.trim()
        if ((prompt.isEmpty() && attachedImage == null) || _isAiGenerating.value) return
        val effectivePrompt = prompt.ifBlank { "حلّل الصورة دي كمدرب جيم مصري وقولي رأيك ونصيحتك." }
        val displayPrompt = if (attachedImage != null && !effectivePrompt.contains("[صورة مرفقة]")) {
            "[صورة مرفقة] $effectivePrompt"
        } else {
            effectivePrompt
        }

        viewModelScope.launch {
            _aiError.value = null
            _isAiGenerating.value = true
            _streamingPreview.value = null

            val historySnapshot = chatMessages.value
            chatDao.insertMessage(ChatMessageEntity(role = "user", text = displayPrompt))

            val todayFocus = todaySummary.value?.let { "${it.day.titleAr} (${it.day.focusMusclesAr})" }
                ?: activeSplitLabel.value
            val appContext = buildLiveAppContextSummary()

            val buffer = StringBuilder()
            var isNotice = false
            try {
                aiRepository.sendMessageStream(
                    userMessage = effectivePrompt,
                    history = historySnapshot,
                    profile = userProfile.value,
                    todayFocusAr = todayFocus,
                    appContextSummary = appContext,
                    attachedImage = attachedImage
                ).collect { chunk ->
                    when (chunk) {
                        AiStreamChunk.Reset -> {
                            buffer.clear()
                            isNotice = false
                            _streamingPreview.value = null
                        }
                        is AiStreamChunk.Delta -> {
                            buffer.append(chunk.text)
                            _streamingPreview.value = CoachActionParser
                                .stripForStreamingPreview(buffer.toString())
                                .ifBlank { null }
                        }
                        is AiStreamChunk.Notice -> {
                            isNotice = true
                            buffer.append(chunk.message)
                            _streamingPreview.value = buffer.toString()
                        }
                    }
                }
                val rawReply = buffer.toString().trim()
                if (rawReply.isNotEmpty()) {
                    val savedText = if (isNotice) {
                        rawReply
                    } else {
                        val parsed = CoachActionParser.extract(rawReply)
                        val applied = if (parsed.actions.isNotEmpty()) {
                            executeCoachActions(parsed.actions)
                        } else {
                            emptyList()
                        }
                        if (applied.isNotEmpty()) {
                            postMessage(applied.first())
                            buildString {
                                if (parsed.cleanText.isNotBlank()) {
                                    appendLine(parsed.cleanText)
                                    appendLine()
                                }
                                appendLine("الإجراءات المنفّذة:")
                                applied.forEach { appendLine("• $it") }
                            }.trim()
                        } else {
                            parsed.cleanText
                        }
                    }
                    if (savedText.isNotEmpty()) {
                        chatDao.insertMessage(
                            ChatMessageEntity(role = "model", text = savedText, isNotice = isNotice)
                        )
                    }
                }
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Coach timed out", e)
                _aiError.value = "الرد اتأخر بسبب الشبكة، جرّب تاني يا بطل."
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Coach failed", e)
                _aiError.value = e.localizedMessage ?: "حصلت مشكلة في الاتصال بالكوتش الذكي. تأكد من الإنترنت وجرّب تاني."
            } finally {
                _streamingPreview.value = null
                _isAiGenerating.value = false
            }
        }
    }

    fun clearChatHistory() {
        viewModelScope.launch {
            chatDao.clearAll()
            _aiError.value = null
            postMessage("تم مسح سجل المحادثة.")
        }
    }

    fun dismissAiError() {
        _aiError.value = null
    }
}
