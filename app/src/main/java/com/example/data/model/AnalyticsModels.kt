package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class RecoveryStatus(
    val labelAr: String,
    val color: Color,
    val readinessMin: Int
) {
    FRESH("جاهزة للتمرين", Color(0xFF34D399), 85),
    RECOVERING("قيد الاستشفاء", Color(0xFFF59E0B), 45),
    FATIGUED("مُجهدة اليوم", Color(0xFFF4728C), 15)
}

enum class MuscleGroupKey(
    val labelAr: String,
    val isFront: Boolean,
    val isBack: Boolean
) {
    CHEST("الصدر", isFront = true, isBack = false),
    SHOULDERS("الأكتاف", isFront = true, isBack = true),
    BICEPS("البايسبس", isFront = true, isBack = false),
    TRICEPS("الترايسبس", isFront = false, isBack = true),
    ABS("البطن والكور", isFront = true, isBack = false),
    BACK("الظهر", isFront = false, isBack = true),
    LOWER_BACK("القطنية", isFront = false, isBack = true),
    QUADS("الفخذ الأمامي", isFront = true, isBack = false),
    HAMSTRINGS("الفخذ الخلفي", isFront = false, isBack = true),
    CALVES("السمانة", isFront = false, isBack = true)
}

data class MuscleRecoveryState(
    val key: MuscleGroupKey,
    val status: RecoveryStatus,
    val readinessPercent: Int,
    val daysSinceLastTrained: Int?, // null = never logged yet
    val lastDateIso: String?,
    val setsLastSession: Int,
    val adviceAr: String
)

data class OverloadSuggestion(
    val planId: Long,
    val exerciseId: String,
    val lastWeightKg: Double,
    val lastReps: Int,
    val suggestedWeightKg: Double,
    val deltaKg: Double,
    val reasonAr: String
)

data class PersonalRecord(
    val exerciseId: String,
    val exerciseNameAr: String,
    val muscleGroupAr: String,
    val maxWeightKg: Double,
    val bestRepsAtMax: Int,
    val est1RmKg: Double,
    val achievedDateIso: String
)

data class ExerciseProgressPoint(
    val dateIso: String,
    val maxWeightKg: Double,
    val est1RmKg: Double,
    val volumeKg: Double
)

data class ExerciseProgressSeries(
    val exerciseId: String,
    val exerciseNameAr: String,
    val muscleGroupAr: String,
    val points: List<ExerciseProgressPoint>,
    val personalRecord: PersonalRecord
)

data class WeeklyDayVolume(
    val dateIso: String,
    val dayLabelAr: String,
    val volumeKg: Double,
    val completedSets: Int
)

data class WeeklyTrainingStats(
    val totalVolumeKg: Double,
    val totalCompletedSets: Int,
    val activeDaysCount: Int,
    val overallRecoveryPercent: Int,
    val dailyVolumes: List<WeeklyDayVolume>
)

data class FitnessAnalyticsSnapshot(
    val previousSetsByPlan: Map<Long, Map<Int, PreviousSetRef>> = emptyMap(),
    val overloadSuggestionsByPlan: Map<Long, OverloadSuggestion> = emptyMap(),
    val personalRecordsByExercise: Map<String, PersonalRecord> = emptyMap(),
    val progressSeries: List<ExerciseProgressSeries> = emptyList(),
    val muscleRecovery: List<MuscleRecoveryState> = emptyList(),
    val weeklyStats: WeeklyTrainingStats = WeeklyTrainingStats(0.0, 0, 0, 100, emptyList())
)

data class PreviousSetRef(
    val weightKg: String,
    val reps: String,
    val dateIso: String
)

data class ParsedMealScan(
    val mealNameAr: String,
    val estimatedPortionAr: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val coachTipAr: String
)

sealed interface MealScanUiState {
    data object Idle : MealScanUiState
    data object Analyzing : MealScanUiState
    data class Preview(val meal: ParsedMealScan) : MealScanUiState
    data class Error(val message: String) : MealScanUiState
}
