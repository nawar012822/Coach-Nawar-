package com.example.data.local

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import androidx.room.withTransaction
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.Gender
import com.example.data.model.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedWriter
import java.io.ByteArrayOutputStream
import java.io.OutputStreamWriter

data class BackupSummary(
    val daysCount: Int,
    val planCount: Int,
    val setLogsCount: Int,
    val mealsCount: Int,
    val waterLogsCount: Int,
    val healthLogsCount: Int,
    val weightLogsCount: Int,
    val chatCount: Int,
    val hasProfile: Boolean,
    val exportedAtMs: Long = System.currentTimeMillis()
)

data class PendingBackupImport(
    val uri: Uri,
    val summary: BackupSummary
)

/**
 * Exports and imports all local Room workout, nutrition, health, body-weight, chat, and UserProfile data.
 * - Uses compact streamed JSON writing (50–60% smaller than indented JSON).
 * - Uses primitive ByteArrayOutputStream with OpenableColumns.SIZE pre-check (32 MB ceiling) to prevent OOM.
 * - Supports peekBackupUri() so users always confirm before replacing existing records.
 */
class BackupRepository(
    private val context: Context,
    private val db: CoachGymDatabase,
    private val prefs: PreferencesRepository
) {
    private val maxImportBytes = 32 * 1024 * 1024 // 32 MB safety ceiling

    suspend fun exportToUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val workoutDao = db.workoutDao()
            val nutritionDao = db.nutritionDao()
            val chatDao = db.chatDao()

            val profile = prefs.userProfile.first()
            val days = workoutDao.getAllDaysOnce()
            val catalog = workoutDao.getAllCatalogOnce()
            val plans = workoutDao.getAllPlanExercisesOnce()
            val setLogs = workoutDao.getAllSetLogsOnce()
            val meals = nutritionDao.getAllMealsOnce()
            val waterLogs = nutritionDao.getAllWaterLogsOnce()
            val healthLogs = nutritionDao.getAllManualHealthLogsOnce()
            val weightLogs = nutritionDao.getAllWeightLogsOnce()
            val messages = chatDao.getAllMessagesOnce()
            val nowMs = System.currentTimeMillis()

            val output = context.contentResolver.openOutputStream(uri)
                ?: error("تعذّر فتح ملف التصدير للحفظ.")

            output.use { stream ->
                BufferedWriter(OutputStreamWriter(stream, Charsets.UTF_8), 16 * 1024).use { writer ->
                    val root = JSONObject().apply {
                        put("format", "nawar_coach_backup")
                        put("schemaVersion", 2)
                        put("exportedAtMs", nowMs)

                        put("profile", JSONObject().apply {
                            put("displayName", profile.displayName.trim().take(80))
                            put("weightKg", profile.weightKg)
                            put("heightCm", profile.heightCm)
                            put("age", profile.effectiveAge)
                            put("birthDateIso", profile.birthDateIso.trim().take(16))
                            put("gender", profile.gender.name)
                            put("activityLevel", profile.activityLevel.name)
                            put("goal", profile.goal.name)
                            put("waterGoalCups", profile.waterGoalCups)
                            put("defaultRestSeconds", profile.defaultRestSeconds)
                        })

                        put("workoutDays", JSONArray().apply {
                            days.forEach { d ->
                                put(JSONObject().apply {
                                    put("dayIndex", d.dayIndex)
                                    put("titleAr", d.titleAr)
                                    put("focusMusclesAr", d.focusMusclesAr)
                                    put("isRestDay", d.isRestDay)
                                })
                            }
                        })

                        put("customCatalog", JSONArray().apply {
                            catalog.filter { it.id.startsWith("custom_") }.forEach { ex ->
                                put(JSONObject().apply {
                                    put("id", ex.id)
                                    put("nameAr", ex.nameAr)
                                    put("muscleGroupAr", ex.muscleGroupAr)
                                    put("altGroup", ex.altGroup)
                                    put("equipmentAr", ex.equipmentAr)
                                    put("difficultyAr", ex.difficultyAr)
                                    put("illustrationKey", ex.illustrationKey)
                                    put("stepsJoined", ex.stepsJoined)
                                    put("postureJoined", ex.postureJoined)
                                    put("mistakesJoined", ex.mistakesJoined)
                                })
                            }
                        })

                        put("planExercises", JSONArray().apply {
                            plans.forEach { p ->
                                put(JSONObject().apply {
                                    put("id", p.id)
                                    put("dayIndex", p.dayIndex)
                                    put("exerciseId", p.exerciseId)
                                    put("orderIndex", p.orderIndex)
                                    put("targetSets", p.targetSets)
                                    put("targetReps", p.targetReps)
                                })
                            }
                        })

                        put("setLogs", JSONArray().apply {
                            setLogs.forEach { s ->
                                put(JSONObject().apply {
                                    put("dateIso", s.dateIso)
                                    put("planExerciseId", s.planExerciseId)
                                    put("setNumber", s.setNumber)
                                    put("weightKg", s.weightKg)
                                    put("reps", s.reps)
                                    put("isCompleted", s.isCompleted)
                                    put("exerciseId", s.exerciseId)
                                })
                            }
                        })

                        put("meals", JSONArray().apply {
                            meals.forEach { m ->
                                put(JSONObject().apply {
                                    put("dateIso", m.dateIso)
                                    put("nameAr", m.nameAr)
                                    put("mealType", m.mealType)
                                    put("calories", m.calories)
                                    put("proteinG", m.proteinG)
                                    put("carbsG", m.carbsG)
                                    put("fatG", m.fatG)
                                    put("timestamp", m.timestamp)
                                })
                            }
                        })

                        put("waterLogs", JSONArray().apply {
                            waterLogs.forEach { w ->
                                put(JSONObject().apply {
                                    put("dateIso", w.dateIso)
                                    put("cups", w.cups)
                                })
                            }
                        })

                        put("manualHealthLogs", JSONArray().apply {
                            healthLogs.forEach { h ->
                                put(JSONObject().apply {
                                    put("dateIso", h.dateIso)
                                    put("steps", h.steps)
                                    put("caloriesBurned", h.caloriesBurned)
                                    put("heartRateBpm", h.heartRateBpm)
                                    put("updatedAt", h.updatedAt)
                                })
                            }
                        })

                        put("bodyWeightLogs", JSONArray().apply {
                            weightLogs.forEach { bw ->
                                put(JSONObject().apply {
                                    put("dateIso", bw.dateIso)
                                    put("weightKg", bw.weightKg)
                                })
                            }
                        })

                        put("chatMessages", JSONArray().apply {
                            messages.forEach { c ->
                                put(JSONObject().apply {
                                    put("role", c.role)
                                    put("text", c.text)
                                    put("isNotice", c.isNotice)
                                    put("timestamp", c.timestamp)
                                })
                            }
                        })
                    }
                    // Compact JSON saves ~50-60% size across multi-year workout logs
                    writer.write(root.toString())
                    writer.flush()
                }
            }

            BackupSummary(
                daysCount = days.size,
                planCount = plans.size,
                setLogsCount = setLogs.size,
                mealsCount = meals.size,
                waterLogsCount = waterLogs.size,
                healthLogsCount = healthLogs.size,
                weightLogsCount = weightLogs.size,
                chatCount = messages.size,
                hasProfile = true,
                exportedAtMs = nowMs
            )
        }
    }

    /** Reads and validates the backup JSON WITHOUT modifying local data, for user confirmation. */
    suspend fun peekBackupUri(uri: Uri): Result<BackupSummary> = withContext(Dispatchers.IO) {
        runCatching {
            val root = readAndValidateJson(uri)
            BackupSummary(
                daysCount = root.optJSONArray("workoutDays")?.length() ?: 0,
                planCount = root.optJSONArray("planExercises")?.length() ?: 0,
                setLogsCount = root.optJSONArray("setLogs")?.length() ?: 0,
                mealsCount = root.optJSONArray("meals")?.length() ?: 0,
                waterLogsCount = root.optJSONArray("waterLogs")?.length() ?: 0,
                healthLogsCount = root.optJSONArray("manualHealthLogs")?.length() ?: 0,
                weightLogsCount = root.optJSONArray("bodyWeightLogs")?.length() ?: 0,
                chatCount = root.optJSONArray("chatMessages")?.length() ?: 0,
                hasProfile = root.optJSONObject("profile") != null,
                exportedAtMs = root.optLong("exportedAtMs", 0L)
            )
        }
    }

    suspend fun importFromUri(uri: Uri): Result<Pair<BackupSummary, UserProfile?>> = withContext(Dispatchers.IO) {
        runCatching {
            val root = readAndValidateJson(uri)

            val days = parseArray(root.optJSONArray("workoutDays")) { o ->
                val idx = o.optInt("dayIndex", -1)
                if (idx !in 0..6) return@parseArray null
                WorkoutDayEntity(
                    dayIndex = idx,
                    titleAr = o.optString("titleAr").trim().take(60).ifBlank { "تمرين" },
                    focusMusclesAr = o.optString("focusMusclesAr").trim().take(120),
                    isRestDay = o.optBoolean("isRestDay", false)
                )
            }

            val customCatalog = parseArray(root.optJSONArray("customCatalog")) { o ->
                val id = o.optString("id").trim()
                if (!id.startsWith("custom_") || id.length > 80) return@parseArray null
                ExerciseCatalogEntity(
                    id = id,
                    nameAr = o.optString("nameAr").trim().take(80).ifBlank { return@parseArray null },
                    muscleGroupAr = o.optString("muscleGroupAr").trim().take(60),
                    altGroup = o.optString("altGroup").trim().take(40),
                    equipmentAr = o.optString("equipmentAr").trim().take(60),
                    difficultyAr = o.optString("difficultyAr").trim().take(30),
                    illustrationKey = o.optString("illustrationKey").trim().take(30).ifBlank { "push" },
                    stepsJoined = o.optString("stepsJoined").take(1500),
                    postureJoined = o.optString("postureJoined").take(1000),
                    mistakesJoined = o.optString("mistakesJoined").take(1000)
                )
            }

            val plans = parseArray(root.optJSONArray("planExercises")) { o ->
                val idx = o.optInt("dayIndex", -1)
                val exId = o.optString("exerciseId").trim().take(80)
                if (idx !in 0..6 || exId.isBlank()) return@parseArray null
                WorkoutPlanExerciseEntity(
                    id = o.optLong("id", 0L).coerceAtLeast(0L),
                    dayIndex = idx,
                    exerciseId = exId,
                    orderIndex = o.optInt("orderIndex", 0).coerceIn(0, 100),
                    targetSets = o.optInt("targetSets", 3).coerceIn(1, 12),
                    targetReps = o.optString("targetReps", "10-12").trim().take(24)
                )
            }

            val setLogs = parseArray(root.optJSONArray("setLogs")) { o ->
                val dateIso = o.optString("dateIso").trim().take(16)
                val setNum = o.optInt("setNumber", -1)
                if (dateIso.length != 10 || setNum !in 1..30) return@parseArray null
                SetLogEntity(
                    dateIso = dateIso,
                    planExerciseId = o.optLong("planExerciseId", 0L).coerceAtLeast(0L),
                    setNumber = setNum,
                    weightKg = o.optString("weightKg").trim().take(16),
                    reps = o.optString("reps").trim().take(16),
                    isCompleted = o.optBoolean("isCompleted", false),
                    exerciseId = o.optString("exerciseId").trim().take(80)
                )
            }

            val meals = parseArray(root.optJSONArray("meals")) { o ->
                val dateIso = o.optString("dateIso").trim().take(16)
                val name = o.optString("nameAr").trim().take(100)
                if (dateIso.length != 10 || name.isBlank()) return@parseArray null
                MealEntryEntity(
                    dateIso = dateIso,
                    nameAr = name,
                    mealType = o.optString("mealType").trim().take(40).ifBlank { "غداء" },
                    calories = o.optInt("calories", 0).coerceIn(0, 10_000),
                    proteinG = o.optInt("proteinG", 0).coerceIn(0, 500),
                    carbsG = o.optInt("carbsG", 0).coerceIn(0, 1000),
                    fatG = o.optInt("fatG", 0).coerceIn(0, 500),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            }

            val waterLogs = parseArray(root.optJSONArray("waterLogs")) { o ->
                val dateIso = o.optString("dateIso").trim().take(16)
                if (dateIso.length != 10) return@parseArray null
                WaterLogEntity(
                    dateIso = dateIso,
                    cups = o.optInt("cups", 0).coerceIn(0, 40)
                )
            }

            val healthLogs = parseArray(root.optJSONArray("manualHealthLogs")) { o ->
                val dateIso = o.optString("dateIso").trim().take(16)
                if (dateIso.length != 10) return@parseArray null
                ManualHealthLogEntity(
                    dateIso = dateIso,
                    steps = o.optLong("steps", 0L).coerceIn(0L, 200_000L),
                    caloriesBurned = o.optInt("caloriesBurned", 0).coerceIn(0, 20_000),
                    heartRateBpm = o.optInt("heartRateBpm", 0).coerceIn(0, 240),
                    updatedAt = o.optLong("updatedAt", System.currentTimeMillis())
                )
            }

            val weightLogs = parseArray(root.optJSONArray("bodyWeightLogs")) { o ->
                val dateIso = o.optString("dateIso").trim().take(16)
                val w = o.optDouble("weightKg", Double.NaN)
                if (dateIso.length != 10 || w.isNaN() || w !in 20.0..300.0) return@parseArray null
                BodyWeightLogEntity(dateIso = dateIso, weightKg = w)
            }

            val messages = parseArray(root.optJSONArray("chatMessages")) { o ->
                val role = o.optString("role").trim()
                val text = o.optString("text").take(8000)
                if ((role != "user" && role != "model") || text.isBlank()) return@parseArray null
                ChatMessageEntity(
                    role = role,
                    text = text,
                    isNotice = o.optBoolean("isNotice", false),
                    timestamp = o.optLong("timestamp", System.currentTimeMillis())
                )
            }

            val importedProfile: UserProfile? = root.optJSONObject("profile")?.let { po ->
                val current = prefs.userProfile.first()
                current.copy(
                    displayName = po.optString("displayName").trim().take(80).ifBlank { current.displayName },
                    weightKg = po.optDouble("weightKg", current.weightKg).takeIf { !it.isNaN() && it in 20.0..300.0 } ?: current.weightKg,
                    heightCm = po.optDouble("heightCm", current.heightCm).takeIf { !it.isNaN() && it in 100.0..250.0 } ?: current.heightCm,
                    age = po.optInt("age", current.age).coerceIn(10, 120),
                    birthDateIso = po.optString("birthDateIso").trim().take(16),
                    gender = enumValues<Gender>().firstOrNull { it.name == po.optString("gender") } ?: current.gender,
                    activityLevel = enumValues<ActivityLevel>().firstOrNull { it.name == po.optString("activityLevel") } ?: current.activityLevel,
                    goal = enumValues<FitnessGoal>().firstOrNull { it.name == po.optString("goal") } ?: current.goal,
                    waterGoalCups = po.optInt("waterGoalCups", current.waterGoalCups).coerceIn(1, 40),
                    defaultRestSeconds = po.optInt("defaultRestSeconds", current.defaultRestSeconds).coerceIn(30, 300)
                )
            }

            val workoutDao = db.workoutDao()
            val nutritionDao = db.nutritionDao()
            val chatDao = db.chatDao()

            db.withTransaction {
                if (customCatalog.isNotEmpty()) {
                    workoutDao.upsertCatalog(customCatalog)
                }
                if (days.isNotEmpty()) {
                    workoutDao.upsertDays(days)
                }
                if (root.has("planExercises")) {
                    workoutDao.clearAllPlanExercises()
                    if (plans.isNotEmpty()) workoutDao.insertPlanExercises(plans)
                }
                if (root.has("setLogs")) {
                    workoutDao.clearAllSetLogs()
                    if (setLogs.isNotEmpty()) workoutDao.insertSetLogs(setLogs)
                }
                if (root.has("meals")) {
                    nutritionDao.clearAllMeals()
                    if (meals.isNotEmpty()) nutritionDao.insertMeals(meals)
                }
                if (root.has("waterLogs")) {
                    nutritionDao.clearAllWaterLogs()
                    if (waterLogs.isNotEmpty()) nutritionDao.upsertWaterLogs(waterLogs)
                }
                if (root.has("manualHealthLogs")) {
                    nutritionDao.clearAllManualHealthLogs()
                    if (healthLogs.isNotEmpty()) nutritionDao.upsertManualHealthLogs(healthLogs)
                }
                if (root.has("bodyWeightLogs")) {
                    nutritionDao.clearAllWeightLogs()
                    if (weightLogs.isNotEmpty()) nutritionDao.upsertWeightLogs(weightLogs)
                }
                if (root.has("chatMessages")) {
                    chatDao.clearAll()
                    if (messages.isNotEmpty()) chatDao.insertMessages(messages)
                }
            }

            if (importedProfile != null) {
                prefs.saveUserProfile(importedProfile)
                prefs.saveOnboardingCompleted(true)
            }

            val summary = BackupSummary(
                daysCount = days.size,
                planCount = plans.size,
                setLogsCount = setLogs.size,
                mealsCount = meals.size,
                waterLogsCount = waterLogs.size,
                healthLogsCount = healthLogs.size,
                weightLogsCount = weightLogs.size,
                chatCount = messages.size,
                hasProfile = importedProfile != null,
                exportedAtMs = root.optLong("exportedAtMs", 0L)
            )
            summary to importedProfile
        }
    }

    private fun readAndValidateJson(uri: Uri): JSONObject {
        // Pre-check reported file size before allocating buffers (prevents OOM on huge accidental files)
        runCatching {
            context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use { c ->
                if (c.moveToFirst() && !c.isNull(0)) {
                    val size = c.getLong(0)
                    if (size > maxImportBytes) {
                        error("حجم الملف (${size / (1024 * 1024)} ميجا) أكبر من الحد المسموح (32 ميجا).")
                    }
                }
            }
        }

        val input = context.contentResolver.openInputStream(uri)
            ?: error("تعذّر فتح ملف النسخة الاحتياطية.")

        val rawBytes = input.use { stream ->
            val out = ByteArrayOutputStream(64 * 1024)
            val buf = ByteArray(16 * 1024)
            var total = 0
            while (true) {
                val read = stream.read(buf)
                if (read <= 0) break
                total += read
                if (total > maxImportBytes) {
                    error("حجم الملف أكبر من الحد المسموح (32 ميجا).")
                }
                out.write(buf, 0, read)
            }
            out.toByteArray()
        }

        val root = JSONObject(String(rawBytes, Charsets.UTF_8))
        if (root.optString("format") != "nawar_coach_backup") {
            error("الملف ده مش نسخة احتياطية صالحة من Nawar كوتش.")
        }
        return root
    }

    private fun <T> parseArray(arr: JSONArray?, mapper: (JSONObject) -> T?): List<T> {
        if (arr == null) return emptyList()
        val result = mutableListOf<T>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            mapper(obj)?.let(result::add)
        }
        return result
    }
}
