package com.example.analytics

import com.example.data.local.ExerciseCatalogEntity
import com.example.data.local.SetLogEntity
import com.example.data.local.WorkoutPlanExerciseEntity
import com.example.data.model.ExerciseProgressPoint
import com.example.data.model.ExerciseProgressSeries
import com.example.data.model.FitnessAnalyticsSnapshot
import com.example.data.model.MuscleGroupKey
import com.example.data.model.MuscleRecoveryState
import com.example.data.model.OverloadSuggestion
import com.example.data.model.PersonalRecord
import com.example.data.model.PreviousSetRef
import com.example.data.model.RecoveryStatus
import com.example.data.model.WeeklyDayVolume
import com.example.data.model.WeeklyTrainingStats
import com.example.data.model.arabWeekdayName
import com.example.data.model.todayArabDayIndex
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import kotlin.math.roundToInt

/**
 * Pure Kotlin analytics engine computing:
 * - Previous session references per set
 * - Smart Progressive Overload weight-bump suggestions
 * - Personal Records (PRs) & Epley 1RM curves
 * - 10-muscle Recovery Heatmap states from actual Room set logs
 * - Last-7-days training volume & consistency stats
 */
object FitnessAnalyticsEngine {

    fun compute(
        allLogs: List<SetLogEntity>,
        plans: List<WorkoutPlanExerciseEntity>,
        catalog: List<ExerciseCatalogEntity>,
        todayIso: String
    ): FitnessAnalyticsSnapshot {
        val today = runCatching { LocalDate.parse(todayIso) }.getOrElse { LocalDate.now() }
        val plansById = plans.associateBy { it.id }
        val catalogById = catalog.associateBy { it.id }

        val completedLogs = allLogs.filter { it.isCompleted }
        val pastCompletedLogs = completedLogs.filter { it.dateIso < todayIso }

        // 1. Previous session sets per planId (most recent past date with completed sets)
        val previousSetsByPlan = mutableMapOf<Long, Map<Int, PreviousSetRef>>()
        val overloadSuggestionsByPlan = mutableMapOf<Long, OverloadSuggestion>()

        val pastByPlan = pastCompletedLogs.groupBy { it.planExerciseId }
        pastByPlan.forEach { (planId, logs) ->
            val latestDate = logs.maxOfOrNull { it.dateIso } ?: return@forEach
            val latestSession = logs.filter { it.dateIso == latestDate }
            previousSetsByPlan[planId] = latestSession.associate { log ->
                log.setNumber to PreviousSetRef(
                    weightKg = log.weightKg,
                    reps = log.reps,
                    dateIso = log.dateIso
                )
            }

            // Compute smart weight-bump suggestion if all completed sets hit target upper reps
            val plan = plansById[planId] ?: return@forEach
            val ex = catalogById[plan.exerciseId] ?: return@forEach
            if (isStretchOrIsometric(ex)) return@forEach

            val upperRep = parseUpperTargetReps(plan.targetReps)
            val parsedPairs = latestSession.mapNotNull { log ->
                val w = parseWeight(log.weightKg)
                val r = log.reps.trim().toIntOrNull() ?: return@mapNotNull null
                if (w <= 0.0 || r <= 0) null else (w to r)
            }
            if (parsedPairs.isNotEmpty()) {
                val maxW = parsedPairs.maxOf { it.first }
                val avgR = parsedPairs.map { it.second }.average()
                val hitTopRange = parsedPairs.count { it.second >= upperRep } >= (parsedPairs.size + 1) / 2
                if (hitTopRange && maxW >= 2.0) {
                    val delta = when {
                        maxW >= 60.0 -> 5.0
                        maxW >= 15.0 -> 2.5
                        else -> 1.25
                    }
                    val nextWeight = roundToHalfOrQuarter(maxW + delta)
                    val bestReps = parsedPairs.maxOf { it.second }
                    overloadSuggestionsByPlan[planId] = OverloadSuggestion(
                        planId = planId,
                        exerciseId = ex.id,
                        lastWeightKg = maxW,
                        lastReps = bestReps,
                        suggestedWeightKg = nextWeight,
                        deltaKg = delta,
                        reasonAr = "وصلت لـ ${formatKg(maxW)} كجم × $bestReps عدّة المرة اللي فاتت — جرّب ترفع لـ ${formatKg(nextWeight)} كجم اليوم!"
                    )
                }
            }
        }

        // 2. Personal Records & Exercise Strength Progress Curves (keyed by stable exerciseId)
        val logsByExercise = completedLogs.mapNotNull { log ->
            val resolvedExId = log.exerciseId.ifBlank { plansById[log.planExerciseId]?.exerciseId.orEmpty() }
            if (resolvedExId.isBlank()) return@mapNotNull null
            val ex = catalogById[resolvedExId] ?: return@mapNotNull null
            if (isStretchOrIsometric(ex)) return@mapNotNull null
            Triple(ex, log, parseWeight(log.weightKg) to (log.reps.trim().toIntOrNull() ?: 0))
        }.filter { it.third.first > 0.0 && it.third.second > 0 }
            .groupBy { it.first.id }

        val prMap = mutableMapOf<String, PersonalRecord>()
        val progressSeriesList = mutableListOf<ExerciseProgressSeries>()

        logsByExercise.forEach { (exerciseId, entries) ->
            val ex = entries.first().first
            val byDate = entries.groupBy { it.second.dateIso }.toSortedMap()

            val points = byDate.map { (dateIso, dayEntries) ->
                val maxEntry = dayEntries.maxByOrNull { it.third.first }!!
                val best1Rm = dayEntries.maxOf { estimate1Rm(it.third.first, it.third.second) }
                val volume = dayEntries.sumOf { it.third.first * it.third.second }
                ExerciseProgressPoint(
                    dateIso = dateIso,
                    maxWeightKg = maxEntry.third.first,
                    est1RmKg = round1(best1Rm),
                    volumeKg = round1(volume)
                )
            }

            val bestWeightEntry = entries.maxWithOrNull(
                compareBy<Triple<ExerciseCatalogEntity, SetLogEntity, Pair<Double, Int>>> { it.third.first }
                    .thenBy { it.third.second }
            ) ?: return@forEach
            val best1Rm = entries.maxOf { estimate1Rm(it.third.first, it.third.second) }
            val pr = PersonalRecord(
                exerciseId = exerciseId,
                exerciseNameAr = ex.nameAr,
                muscleGroupAr = ex.muscleGroupAr,
                maxWeightKg = bestWeightEntry.third.first,
                bestRepsAtMax = bestWeightEntry.third.second,
                est1RmKg = round1(best1Rm),
                achievedDateIso = bestWeightEntry.second.dateIso
            )
            prMap[exerciseId] = pr
            progressSeriesList.add(
                ExerciseProgressSeries(
                    exerciseId = exerciseId,
                    exerciseNameAr = ex.nameAr,
                    muscleGroupAr = ex.muscleGroupAr,
                    points = points,
                    personalRecord = pr
                )
            )
        }

        val sortedSeries = progressSeriesList.sortedByDescending { it.points.size * 100 + it.personalRecord.maxWeightKg }

        // 3. 10-Muscle Recovery Heatmap
        val lastDateByMuscle = mutableMapOf<MuscleGroupKey, Pair<String, Int>>() // dateIso to setCount
        completedLogs.groupBy { it.dateIso }.toSortedMap().forEach { (dateIso, dayLogs) ->
            val counts = mutableMapOf<MuscleGroupKey, Int>()
            dayLogs.forEach { log ->
                val resolvedExId = log.exerciseId.ifBlank { plansById[log.planExerciseId]?.exerciseId.orEmpty() }
                if (resolvedExId.isBlank()) return@forEach
                val ex = catalogById[resolvedExId] ?: return@forEach
                if (isStretchOrIsometric(ex)) return@forEach
                mapExerciseToMuscles(ex).forEach { m ->
                    counts[m] = (counts[m] ?: 0) + 1
                }
            }
            counts.forEach { (m, c) ->
                val existing = lastDateByMuscle[m]
                if (existing == null || dateIso >= existing.first) {
                    lastDateByMuscle[m] = dateIso to c
                }
            }
        }

        val muscleRecovery = MuscleGroupKey.entries.map { key ->
            val info = lastDateByMuscle[key]
            if (info == null) {
                MuscleRecoveryState(
                    key = key,
                    status = RecoveryStatus.FRESH,
                    readinessPercent = 100,
                    daysSinceLastTrained = null,
                    lastDateIso = null,
                    setsLastSession = 0,
                    adviceAr = "جاهزة تمامًا! لسه مسجلتش لها تمرين قريب."
                )
            } else {
                val lastDate = runCatching { LocalDate.parse(info.first) }.getOrElse { today }
                val daysAgo = ChronoUnit.DAYS.between(lastDate, today).toInt().coerceAtLeast(0)
                val (status, pct, advice) = when {
                    daysAgo == 0 -> Triple(
                        RecoveryStatus.FATIGUED,
                        20,
                        "اتمرّنت النهاردة (${info.second} مجموعات) — سيبها ترتاح وتستشفي."
                    )
                    daysAgo == 1 -> Triple(
                        RecoveryStatus.RECOVERING,
                        55,
                        "عدّى يوم واحد على آخر تمرين — الأفضل تريحها النهاردة وتلعب عضلة تانية."
                    )
                    daysAgo == 2 -> Triple(
                        RecoveryStatus.RECOVERING,
                        80,
                        "قربت تكمل استشفاءها — ممكن تتمرنها خفيف أو تستنى يوم كمان."
                    )
                    else -> Triple(
                        RecoveryStatus.FRESH,
                        100,
                        "مستشفية بالكامل وجاهزة لأقوى أداء وتحقيق رقم قياسي جديد!"
                    )
                }
                MuscleRecoveryState(
                    key = key,
                    status = status,
                    readinessPercent = pct,
                    daysSinceLastTrained = daysAgo,
                    lastDateIso = info.first,
                    setsLastSession = info.second,
                    adviceAr = advice
                )
            }
        }

        // 4. Last 7 Days Training Volume & Weekly Consistency
        val last7Dates = (6 downTo 0).map { today.minusDays(it.toLong()) }
        val logsByDate = completedLogs.groupBy { it.dateIso }
        val dailyVolumes = last7Dates.map { d ->
            val iso = d.toString()
            val dayLogs = logsByDate[iso] ?: emptyList()
            val vol = dayLogs.sumOf { log ->
                val w = parseWeight(log.weightKg)
                val r = log.reps.toIntOrNull() ?: 0
                if (w > 0.0 && r > 0) w * r else 0.0
            }
            WeeklyDayVolume(
                dateIso = iso,
                dayLabelAr = arabWeekdayName(todayArabDayIndex(d)).take(5),
                volumeKg = round1(vol),
                completedSets = dayLogs.size
            )
        }

        val overallReadiness = if (muscleRecovery.isEmpty()) 100 else {
            muscleRecovery.map { it.readinessPercent }.average().roundToInt()
        }

        val weeklyStats = WeeklyTrainingStats(
            totalVolumeKg = round1(dailyVolumes.sumOf { it.volumeKg }),
            totalCompletedSets = dailyVolumes.sumOf { it.completedSets },
            activeDaysCount = dailyVolumes.count { it.completedSets > 0 },
            overallRecoveryPercent = overallReadiness,
            dailyVolumes = dailyVolumes
        )

        return FitnessAnalyticsSnapshot(
            previousSetsByPlan = previousSetsByPlan,
            overloadSuggestionsByPlan = overloadSuggestionsByPlan,
            personalRecordsByExercise = prMap,
            progressSeries = sortedSeries,
            muscleRecovery = muscleRecovery,
            weeklyStats = weeklyStats
        )
    }

    /** Detects whether a newly completed set breaks the previous best weight or 1RM. */
    fun isNewPersonalRecord(
        previousPr: PersonalRecord?,
        newWeightKg: Double,
        newReps: Int
    ): Boolean {
        if (newWeightKg <= 0.0 || newReps <= 0) return false
        if (previousPr == null) return true
        val new1Rm = estimate1Rm(newWeightKg, newReps)
        return newWeightKg > previousPr.maxWeightKg + 0.01 || new1Rm > previousPr.est1RmKg + 0.5
    }

    fun estimate1Rm(weightKg: Double, reps: Int): Double {
        if (weightKg <= 0.0 || reps <= 0) return 0.0
        if (reps == 1) return weightKg
        return weightKg * (1.0 + (reps.coerceAtMost(20) / 30.0))
    }

    fun formatKg(kg: Double): String {
        return if (kg % 1.0 == 0.0) kg.toInt().toString()
        else String.format(java.util.Locale.US, "%.1f", kg)
    }

    private fun parseWeight(raw: String): Double = raw.trim().replace(",", ".").toDoubleOrNull() ?: 0.0

    private fun parseUpperTargetReps(targetReps: String): Int {
        val cleaned = targetReps.replace(" ", "")
        return when {
            "-" in cleaned -> cleaned.substringAfter("-").filter(Char::isDigit).toIntOrNull() ?: 12
            else -> cleaned.filter(Char::isDigit).toIntOrNull() ?: 12
        }.coerceIn(4, 30)
    }

    private fun roundToHalfOrQuarter(value: Double): Double = (value * 4.0).roundToInt() / 4.0

    private fun round1(value: Double): Double = (value * 10.0).roundToInt() / 10.0

    private fun isStretchOrIsometric(ex: ExerciseCatalogEntity): Boolean {
        return ex.id.startsWith("stretch_") || ex.muscleGroupAr.contains("استرتش")
    }

    private fun mapExerciseToMuscles(ex: ExerciseCatalogEntity): Set<MuscleGroupKey> {
        val id = ex.id.lowercase()
        val m = ex.muscleGroupAr
        val set = mutableSetOf<MuscleGroupKey>()
        when {
            "صدر" in m || "chest" in id || "pec" in id || "bench" in id -> {
                set += MuscleGroupKey.CHEST
                set += MuscleGroupKey.TRICEPS
                set += MuscleGroupKey.SHOULDERS
            }
            "كتف" in m || "shoulder" in id || "lateral" in id || "face_pull" in id -> {
                set += MuscleGroupKey.SHOULDERS
            }
            "تراي" in m || "tricep" in id || "skull" in id -> {
                set += MuscleGroupKey.TRICEPS
            }
            "باي" in m || "bicep" in id || "curl" in id && "leg" !in id -> {
                set += MuscleGroupKey.BICEPS
            }
            "قطنية" in m || "back_extension" in id -> {
                set += MuscleGroupKey.LOWER_BACK
            }
            "ظهر" in m || "row" in id || "pulldown" in id || "pullup" in id -> {
                set += MuscleGroupKey.BACK
                set += MuscleGroupKey.BICEPS
                set += MuscleGroupKey.LOWER_BACK
            }
            "أمام" in m || "leg_press" in id || "squat" in id || "leg_extension" in id -> {
                set += MuscleGroupKey.QUADS
            }
            "خلف" in m || "leg_curl" in id || "romanian" in id || "hip_thrust" in id -> {
                set += MuscleGroupKey.HAMSTRINGS
                set += MuscleGroupKey.LOWER_BACK
            }
            "سمانة" in m || "calf" in id -> {
                set += MuscleGroupKey.CALVES
            }
            "بطن" in m || "بلانك" in m || "plank" in id || "crunch" in id || "leg_raise" in id -> {
                set += MuscleGroupKey.ABS
            }
            else -> {
                if ("رجل" in m || "فخذ" in m) {
                    set += MuscleGroupKey.QUADS
                    set += MuscleGroupKey.HAMSTRINGS
                }
            }
        }
        return set
    }
}
