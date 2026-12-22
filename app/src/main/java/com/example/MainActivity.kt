package com.example

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.outlined.FitnessCenter
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Insights
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Restaurant
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.runtime.key
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import com.example.ai.configureAppCheck
import com.example.auth.signOutGoogle
import com.example.data.model.AppTab
import com.example.notifications.ensureNotificationChannels
import com.example.ui.components.ProfileSheet
import com.example.ui.components.RestTimerFloatingBanner
import com.example.ui.screens.AiCoachScreen
import com.example.ui.screens.AiPlanBuilderSheet
import com.example.ui.screens.AuthScreen
import com.example.data.model.RecoveryStatus
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.NutritionScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.WorkoutScreen
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.data.model.ThemeMode
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.CoachGymTheme
import com.example.ui.theme.DarkBgStatic
import com.example.ui.theme.DarkSurfaceStatic
import com.example.ui.theme.LightBgStatic
import com.example.ui.theme.LightSurfaceStatic
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeContainer
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.TextSecondary
import com.example.viewmodel.CoachGymViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure Firebase App Check with launch intent before any UI or ViewModel
        configureAppCheck(this, intent)

        // Ensure local notification channels exist
        ensureNotificationChannels(this)

        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(DarkBgStatic.toArgb()),
            navigationBarStyle = SystemBarStyle.dark(DarkSurfaceStatic.toArgb())
        )

        setContent {
            val firebaseReady = remember {
                runCatching { FirebaseApp.getApps(this@MainActivity).isNotEmpty() }.getOrDefault(false)
            }
            var currentUser by remember {
                mutableStateOf<FirebaseUser?>(
                    if (firebaseReady) runCatching { Firebase.auth.currentUser }.getOrNull() else null
                )
            }
            if (firebaseReady) {
                DisposableEffect(Unit) {
                    val auth = runCatching { Firebase.auth }.getOrNull()
                    if (auth == null) {
                        onDispose {}
                    } else {
                        val listener = FirebaseAuth.AuthStateListener { state ->
                            currentUser = state.currentUser
                        }
                        auth.addAuthStateListener(listener)
                        currentUser = auth.currentUser
                        onDispose { auth.removeAuthStateListener(listener) }
                    }
                }
            }
            val user = currentUser
            if (firebaseReady && user == null) {
                LaunchedEffect(Unit) {
                    enableEdgeToEdge(
                        statusBarStyle = SystemBarStyle.dark(DarkBgStatic.toArgb()),
                        navigationBarStyle = SystemBarStyle.dark(DarkSurfaceStatic.toArgb())
                    )
                }
                CoachGymTheme(darkTheme = true) {
                    AuthScreen(onSignedIn = { signedIn -> currentUser = signedIn })
                }
            } else {
                val vmKey = user?.uid ?: "local-offline"
                key(vmKey) {
                    val vm: CoachGymViewModel = viewModel(key = vmKey)
                    LaunchedEffect(user?.uid) {
                        if (user != null) {
                            vm.bindAuthenticatedUser(user)
                        }
                    }
                    val themeMode by vm.themeMode.collectAsStateWithLifecycle()
                    val darkTheme = when (themeMode) {
                        ThemeMode.DARK -> true
                        ThemeMode.LIGHT -> false
                        ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    }

                    LaunchedEffect(darkTheme) {
                        if (darkTheme) {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.dark(DarkBgStatic.toArgb()),
                                navigationBarStyle = SystemBarStyle.dark(DarkSurfaceStatic.toArgb())
                            )
                        } else {
                            enableEdgeToEdge(
                                statusBarStyle = SystemBarStyle.light(LightBgStatic.toArgb(), DarkBgStatic.toArgb()),
                                navigationBarStyle = SystemBarStyle.light(LightSurfaceStatic.toArgb(), DarkSurfaceStatic.toArgb())
                            )
                        }
                    }

                    CoachGymTheme(darkTheme = darkTheme) {
                        val onboardingDone by vm.onboardingCompleted.collectAsStateWithLifecycle()
                        val initialProf by vm.userProfile.collectAsStateWithLifecycle()
                        when (onboardingDone) {
                            false -> com.example.ui.screens.OnboardingSetupScreen(
                                initialProfile = initialProf,
                                onCompleteSetup = { completed -> vm.completeOnboarding(completed) }
                            )
                            true -> CoachGymApp(viewModel = vm, darkTheme = darkTheme)
                            null -> Box(modifier = Modifier.fillMaxSize())
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CoachGymApp(
    viewModel: CoachGymViewModel,
    darkTheme: Boolean
) {
    val currentTab by viewModel.currentTab.collectAsStateWithLifecycle()
    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val reminders by viewModel.reminderSettings.collectAsStateWithLifecycle()
    val healthMetrics by viewModel.healthMetrics.collectAsStateWithLifecycle()
    val isRefreshingHealth by viewModel.isRefreshingHealth.collectAsStateWithLifecycle()
    val days by viewModel.workoutDays.collectAsStateWithLifecycle()
    val activeSplitLabel by viewModel.activeSplitLabel.collectAsStateWithLifecycle()
    val todayDayIndex by viewModel.todayDayIndex.collectAsStateWithLifecycle()
    val overrideTodayDayIndex by viewModel.overrideTodayDayIndex.collectAsStateWithLifecycle()
    val isTodayOverridden = overrideTodayDayIndex in 0..6
    val selectedDayIndex by viewModel.selectedDayIndex.collectAsStateWithLifecycle()
    val todaySummary by viewModel.todaySummary.collectAsStateWithLifecycle()
    val selectedSummary by viewModel.selectedDaySummary.collectAsStateWithLifecycle()
    val catalog by viewModel.exerciseCatalog.collectAsStateWithLifecycle()
    val restTimer by viewModel.restTimer.collectAsStateWithLifecycle()
    val meals by viewModel.mealsToday.collectAsStateWithLifecycle()
    val waterCups by viewModel.waterCupsToday.collectAsStateWithLifecycle()
    val chatMessages by viewModel.chatMessages.collectAsStateWithLifecycle()
    val isAiGenerating by viewModel.isAiGenerating.collectAsStateWithLifecycle()
    val streamingPreview by viewModel.streamingPreview.collectAsStateWithLifecycle()
    val aiError by viewModel.aiError.collectAsStateWithLifecycle()
    val aiPlanState by viewModel.aiPlanState.collectAsStateWithLifecycle()
    val analyticsSnapshot by viewModel.analyticsSnapshot.collectAsStateWithLifecycle()
    val bodyWeightLogs by viewModel.bodyWeightLogs.collectAsStateWithLifecycle()
    val dailyHistoryItems by viewModel.dailyHistoryItems.collectAsStateWithLifecycle()
    val pendingBackupImport by viewModel.pendingBackupImport.collectAsStateWithLifecycle()
    val mealScanState by viewModel.mealScanState.collectAsStateWithLifecycle()
    val isProfileSyncedCloud by viewModel.isProfileSyncedCloud.collectAsStateWithLifecycle()
    val snackbarMsg by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    var pendingCoachPrompt by remember { mutableStateOf<String?>(null) }
    var showAiPlanBuilder by remember { mutableStateOf(false) }
    var showProfileSheet by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshTodayDateIfNeeded()
                viewModel.refreshHealthConnect()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val openPlanBuilderSignal by viewModel.openPlanBuilderSignal.collectAsStateWithLifecycle()

    LaunchedEffect(openPlanBuilderSignal) {
        if (openPlanBuilderSignal) {
            showAiPlanBuilder = true
            viewModel.consumeOpenPlanBuilderSignal()
        }
    }

    val canUndoCoachAction by viewModel.canUndoCoachAction.collectAsStateWithLifecycle()

    LaunchedEffect(snackbarMsg) {
        val msg = snackbarMsg
        if (!msg.isNullOrBlank()) {
            val result = snackbarHostState.showSnackbar(
                message = msg,
                actionLabel = if (canUndoCoachAction) "تراجع" else null,
                duration = if (canUndoCoachAction) SnackbarDuration.Long else SnackbarDuration.Short
            )
            if (result == SnackbarResult.ActionPerformed && canUndoCoachAction) {
                viewModel.undoLastCoachAction()
            } else if (canUndoCoachAction) {
                viewModel.clearUndoOffer()
            }
            viewModel.clearSnackbar()
        }
    }

    // Real Health Connect permission launcher
    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { _ ->
        viewModel.refreshHealthConnect()
    }

    // Android 13+ notification permission launcher
    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ -> }

    val requestNotificationsIfNeeded = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    val consumedCalories = meals.sumOf { it.calories }
    val consumedProtein = meals.sumOf { it.proteinG }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useRail = maxWidth >= 700.dp

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = BgObsidian,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(snackbarHostState) },
            bottomBar = {
                if (!useRail) {
                    NavigationBar(containerColor = SurfaceCard, tonalElevation = 4.dp) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = {
                                    Text(
                                        text = tab.labelAr,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NeonLime,
                                    selectedTextColor = NeonLime,
                                    indicatorColor = NeonLimeContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("nav_tab_${tab.route}")
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .consumeWindowInsets(innerPadding)
            ) {
                if (useRail) {
                    NavigationRail(containerColor = SurfaceCard) {
                        AppTab.entries.forEach { tab ->
                            val selected = currentTab == tab
                            NavigationRailItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(tab) },
                                icon = { TabIcon(tab, selected) },
                                label = { Text(tab.labelAr, style = MaterialTheme.typography.labelSmall) },
                                colors = NavigationRailItemDefaults.colors(
                                    selectedIconColor = NeonLime,
                                    selectedTextColor = NeonLime,
                                    indicatorColor = NeonLimeContainer,
                                    unselectedIconColor = TextSecondary,
                                    unselectedTextColor = TextSecondary
                                ),
                                modifier = Modifier.testTag("rail_tab_${tab.route}")
                            )
                        }
                    }
                }

                Box(modifier = Modifier.weight(1f).fillMaxSize()) {
                    Crossfade(targetState = currentTab, label = "tab_crossfade") { tab ->
                        when (tab) {
                            AppTab.HOME -> HomeScreen(
                                days = days,
                                todayDayIndex = todayDayIndex,
                                isTodayOverridden = isTodayOverridden,
                                darkTheme = darkTheme,
                                todaySummary = todaySummary,
                                healthMetrics = healthMetrics,
                                isRefreshingHealth = isRefreshingHealth,
                                userProfile = userProfile,
                                consumedCalories = consumedCalories,
                                consumedProtein = consumedProtein,
                                waterCups = waterCups,
                                reminders = reminders,
                                overallRecoveryPercent = analyticsSnapshot.weeklyStats.overallRecoveryPercent,
                                readyMuscles = analyticsSnapshot.muscleRecovery
                                    .filter { it.status == RecoveryStatus.FRESH }
                                    .map { it.key.labelAr },
                                fatiguedCount = analyticsSnapshot.muscleRecovery
                                    .count { it.status == RecoveryStatus.FATIGUED },
                                onToggleTheme = { viewModel.cycleThemeMode() },
                                onOpenProfile = { showProfileSheet = true },
                                onSetTodayWorkoutDay = { viewModel.setTodayWorkoutDay(it) },
                                onUseAutoTodayDay = { viewModel.useAutoTodayDay() },
                                onAlignTwoOnOneOff = { targetDay, role ->
                                    viewModel.alignTwoOnOneOffToDay(targetDay, role)
                                },
                                onShiftWeek = { delta ->
                                    viewModel.shiftEntireSchedule(delta)
                                },
                                onRequestHealthPermissions = {
                                    runCatching {
                                        healthPermissionLauncher.launch(viewModel.healthManager.requiredPermissions)
                                    }.onFailure {
                                        viewModel.healthManager.openHealthConnectStoreOrSettings()
                                    }
                                },
                                onOpenHealthSettings = {
                                    viewModel.healthManager.openHealthConnectStoreOrSettings()
                                },
                                onRefreshHealth = { viewModel.refreshHealthConnect() },
                                onSaveManualHealth = { s, c, hr ->
                                    viewModel.saveManualHealthMetrics(s, c, hr)
                                },
                                onAddWaterCup = { viewModel.addWaterCups(1) },
                                onOpenWorkoutTab = {
                                    viewModel.selectDay(todayDayIndex)
                                    viewModel.selectTab(AppTab.WORKOUT)
                                },
                                onOpenProgressTab = { viewModel.selectTab(AppTab.PROGRESS) },
                                onOpenNutritionTab = { viewModel.selectTab(AppTab.NUTRITION) },
                                onOpenAiCoachTab = { viewModel.selectTab(AppTab.AI_COACH) },
                                onSaveReminders = { viewModel.saveAndApplyReminders(it) },
                                onTestNotification = { viewModel.sendTestNotification() },
                                onSendMotivationNow = { viewModel.sendMotivationNotificationNow() },
                                onRequestNotificationPermission = requestNotificationsIfNeeded
                            )

                            AppTab.WORKOUT -> WorkoutScreen(
                                days = days,
                                activeSplitLabel = activeSplitLabel,
                                todayDayIndex = todayDayIndex,
                                isTodayOverridden = isTodayOverridden,
                                selectedDayIndex = selectedDayIndex,
                                selectedSummary = selectedSummary,
                                catalog = catalog,
                                defaultRestSeconds = userProfile.defaultRestSeconds,
                                onSelectDay = { viewModel.selectDay(it) },
                                onSetTodayWorkoutDay = { viewModel.setTodayWorkoutDay(it) },
                                onUseAutoTodayDay = { viewModel.useAutoTodayDay() },
                                onSetRestDuration = { viewModel.setDefaultRestSeconds(it) },
                                onUpdateSet = { planId, name, setNum, w, r, done, startTimer ->
                                    viewModel.updateSetLog(planId, name, setNum, w, r, done, startTimer)
                                },
                                onGetAlternatives = { viewModel.getAlternativesFor(it) },
                                onSwapExercise = { planId, alt -> viewModel.swapExercise(planId, alt) },
                                onToggleRestDay = { viewModel.toggleRestDay(it) },
                                onUpdateDayMeta = { day, title, focus ->
                                    viewModel.updateDayTitle(day, title, focus)
                                },
                                onAddExerciseToDay = { dayIdx, exId, sets, reps ->
                                    viewModel.addExerciseToDay(dayIdx, exId, sets, reps)
                                },
                                onRemoveExerciseFromDay = { viewModel.removeExerciseFromDay(it) },
                                onUpdateExerciseTarget = { planId, sets, reps ->
                                    viewModel.updatePlanExerciseTarget(planId, sets, reps)
                                },
                                onApplyPreset = { viewModel.applySchedulePreset(it) },
                                onApplyFocusedSchedule = { areas, daysCount, stretches, sets ->
                                    viewModel.applyFocusedSchedule(areas, daysCount, stretches, sets)
                                },
                                onCreateCustomExercise = { dayIdx, n, m, e, s, r, notes ->
                                    viewModel.createAndAddCustomExercise(dayIdx, n, m, e, s, r, notes)
                                },
                                onOpenAiPlanBuilder = { showAiPlanBuilder = true },
                                onAskCoachAboutExercise = { question ->
                                    pendingCoachPrompt = question
                                    viewModel.selectTab(AppTab.AI_COACH)
                                },
                                onApplyOverload = { planId, exName, weightKg, sets ->
                                    viewModel.applyOverloadWeight(planId, exName, weightKg, sets)
                                },
                                onStartRestTimer = { sec, label ->
                                    viewModel.startRestTimer(sec, label)
                                },
                                onAlignTwoOnOneOff = { targetDay, role ->
                                    viewModel.alignTwoOnOneOffToDay(targetDay, role)
                                },
                                onShiftWeek = { delta ->
                                    viewModel.shiftEntireSchedule(delta)
                                }
                            )

                            AppTab.PROGRESS -> ProgressScreen(
                                snapshot = analyticsSnapshot,
                                bodyWeightLogs = bodyWeightLogs,
                                currentWeightKg = userProfile.weightKg,
                                historyItems = dailyHistoryItems,
                                onLogWeight = { viewModel.logBodyWeight(it) }
                            )

                            AppTab.AI_COACH -> AiCoachScreen(
                                messages = chatMessages,
                                streamingPreview = streamingPreview,
                                isGenerating = isAiGenerating,
                                errorMessage = aiError,
                                isLiveGeminiAvailable = viewModel.isLiveGeminiAvailable,
                                userProfile = userProfile,
                                todayFocusAr = todaySummary?.let { "${it.day.titleAr} (${it.day.focusMusclesAr})" }
                                    ?: activeSplitLabel,
                                prefilledPrompt = pendingCoachPrompt,
                                onConsumePrefilledPrompt = { pendingCoachPrompt = null },
                                onSendMessage = { text, bmp -> viewModel.sendChatMessage(text, bmp) },
                                onSendRecordsSummary = { viewModel.sendRecordsSummaryToCoach() },
                                onClearChat = { viewModel.clearChatHistory() },
                                onDismissError = { viewModel.dismissAiError() },
                                onOpenPlanBuilder = { showAiPlanBuilder = true },
                                onReportInfo = { viewModel.reportErrorMessage(it) }
                            )

                            AppTab.NUTRITION -> NutritionScreen(
                                userProfile = userProfile,
                                meals = meals,
                                waterCups = waterCups,
                                mealScanState = mealScanState,
                                onSaveProfile = { viewModel.saveUserProfile(it) },
                                onAddWaterCups = { viewModel.addWaterCups(it) },
                                onAddPresetFood = { food, type -> viewModel.addPresetFood(food, type) },
                                onAddCustomMeal = { n, t, c, p, cb, f ->
                                    viewModel.addCustomMeal(n, t, c, p, cb, f)
                                },
                                onDeleteMeal = { viewModel.deleteMeal(it) },
                                onAnalyzeMealPhoto = { viewModel.analyzeMealPhoto(it) },
                                onSaveScannedMeal = { meal, type -> viewModel.saveScannedMeal(meal, type) },
                                onResetMealScan = { viewModel.resetMealScanState() },
                                onImageError = { msg -> viewModel.reportErrorMessage(msg) }
                            )
                        }
                    }

                    // Global Floating Rest Timer Banner (stays visible across tabs while resting)
                    RestTimerFloatingBanner(
                        timer = restTimer,
                        onTogglePause = { viewModel.toggleRestTimerPause() },
                        onAdd15s = { viewModel.addRestSeconds(15) },
                        onDismiss = { viewModel.dismissRestTimer() },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = if (currentTab == AppTab.AI_COACH) 66.dp else 4.dp)
                    )
                }
            }
        }
    }

    // Global AI Custom Workout Plan Builder Sheet (Weight, Height, BMI, Focus, Custom Request)
    if (showAiPlanBuilder) {
        ModalBottomSheet(
            onDismissRequest = { showAiPlanBuilder = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            AiPlanBuilderSheet(
                userProfile = userProfile,
                planState = aiPlanState,
                onGenerate = { w, h, goal, split, areas, sets, stretches, req ->
                    viewModel.generateAiWorkoutPlan(w, h, goal, split, areas, sets, stretches, req)
                },
                onApplyPlan = { plan, w, h, goal ->
                    viewModel.applyAiGeneratedPlan(plan, w, h, goal)
                },
                onReset = { viewModel.resetAiPlanState() },
                onDismiss = { showAiPlanBuilder = false }
            )
        }
    }

    if (showProfileSheet) {
        ModalBottomSheet(
            onDismissRequest = { showProfileSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            ProfileSheet(
                userProfile = userProfile,
                isSyncedWithCloud = isProfileSyncedCloud,
                onSaveProfile = { updated ->
                    viewModel.saveUserProfile(updated)
                    showProfileSheet = false
                },
                onSignOut = {
                    showProfileSheet = false
                    scope.launch {
                        signOutGoogle(context) { viewModel.prepareForSignOut() }
                    }
                },
                onDismiss = { showProfileSheet = false },
                onError = { msg -> viewModel.reportErrorMessage(msg) },
                onExportBackup = { uri -> viewModel.exportBackupToUri(uri) },
                onImportBackup = { uri -> viewModel.requestBackupImportPreview(uri) },
                onDeleteAccount = {
                    showProfileSheet = false
                    scope.launch {
                        val res = viewModel.deleteAccountAndAllData()
                        if (res.isSuccess) {
                            signOutGoogle(context) {}
                        } else {
                            viewModel.reportErrorMessage("تعذّر حذف الحساب الآن. اتأكد من الإنترنت وجرّب تاني.")
                        }
                    }
                }
            )
        }
    }

    val pendingImport = pendingBackupImport
    if (pendingImport != null) {
        val s = pendingImport.summary
        val dateText = if (s.exportedAtMs > 0L) {
            java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.US)
                .format(java.util.Date(s.exportedAtMs))
        } else "غير محدد"
        AlertDialog(
            onDismissRequest = { viewModel.dismissPendingBackupImport() },
            containerColor = SurfaceCard,
            title = { Text("تأكيد استيراد النسخة الاحتياطية", color = NeonLime) },
            text = {
                Text(
                    text = "تاريخ النسخة: $dateText\n" +
                        "• مجموعات التمرين: ${s.setLogsCount}\n" +
                        "• الوجبات: ${s.mealsCount}\n" +
                        "• قراءات الوزن: ${s.weightLogsCount}\n" +
                        "• رسائل الكوتش: ${s.chatCount}\n" +
                        "• تشمل البروفايل: ${if (s.hasProfile) "نعم" else "لا"}\n\n" +
                        "تحذير: الاستيراد هيستبدل بياناتك الحالية بالنسخة دي.",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = { viewModel.confirmPendingBackupImport() },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = com.example.ui.theme.OnNeonLime)
                ) {
                    Text("تأكيد الاستيراد")
                }
            },
            dismissButton = {
                TextButton(onClick = { viewModel.dismissPendingBackupImport() }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun TabIcon(tab: AppTab, selected: Boolean) {
    val icon = when (tab) {
        AppTab.HOME -> if (selected) Icons.Filled.Home else Icons.Outlined.Home
        AppTab.WORKOUT -> if (selected) Icons.Filled.FitnessCenter else Icons.Outlined.FitnessCenter
        AppTab.PROGRESS -> if (selected) Icons.Filled.Insights else Icons.Outlined.Insights
        AppTab.AI_COACH -> if (selected) Icons.Filled.Psychology else Icons.Outlined.Psychology
        AppTab.NUTRITION -> if (selected) Icons.Filled.Restaurant else Icons.Outlined.Restaurant
    }
    Icon(imageVector = icon, contentDescription = tab.labelAr)
}
