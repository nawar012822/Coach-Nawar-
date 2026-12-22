package com.example.data.model

import java.time.LocalDate
import java.time.DayOfWeek
import java.time.Period

enum class AppTab(val route: String, val labelAr: String) {
    HOME("home", "الرئيسية"),
    WORKOUT("workout", "التمرين"),
    PROGRESS("progress", "التقدم"),
    AI_COACH("ai_coach", "الكوتش"),
    NUTRITION("nutrition", "السعرات")
}

enum class ThemeMode(val labelAr: String) {
    DARK("داكن"),
    LIGHT("فاتح"),
    SYSTEM("تلقائي")
}

enum class FitnessGoal(val labelAr: String, val calorieDelta: Int, val proteinPerKg: Double) {
    BULK("تضخيم وبناء عضل", 300, 2.0),
    MAINTAIN("تثبيت ولياقة", 0, 1.8),
    CUT("تنشيف وحرق دهون", -500, 2.2)
}

enum class Gender(val labelAr: String) {
    MALE("ذكر"),
    FEMALE("أنثى")
}

enum class ActivityLevel(val labelAr: String, val factor: Double) {
    SEDENTARY("قليل الحركة", 1.2),
    LIGHT("خفيف (1-2 يوم/أسبوع)", 1.375),
    MODERATE("متوسط (3-5 أيام/أسبوع)", 1.55),
    ACTIVE("نشيط (6-7 أيام/أسبوع)", 1.725),
    ATHLETE("رياضي مكثف", 1.9)
}

enum class MealType(val labelAr: String) {
    BREAKFAST("فطار"),
    LUNCH("غداء"),
    DINNER("عشاء"),
    SNACK("سناك / بعد التمرين")
}

enum class HealthSyncStatus {
    CONNECTED_SYNCED,
    CONNECTED_NO_DATA,
    NEEDS_PERMISSION,
    UNAVAILABLE_UPDATE_REQUIRED,
    UNAVAILABLE_NOT_INSTALLED,
    MANUAL_FALLBACK
}

data class HealthMetrics(
    val steps: Long = 0L,
    val caloriesBurned: Int = 0,
    val heartRateBpm: Int = 0,
    val isManual: Boolean = false,
    val status: HealthSyncStatus = HealthSyncStatus.MANUAL_FALLBACK,
    val lastSyncedLabel: String = "غير متزامن بعد",
    val statusMessageAr: String = ""
)

data class UserProfile(
    val weightKg: Double = 75.0,
    val heightCm: Double = 175.0,
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATE,
    val goal: FitnessGoal = FitnessGoal.BULK,
    val waterGoalCups: Int = 12,
    val defaultRestSeconds: Int = 90,
    val displayName: String = "",
    val email: String = "",
    val photoUrl: String? = null,
    val localAvatarPath: String? = null,
    val birthDateIso: String = ""
) {
    val effectiveAge: Int
        get() {
            if (birthDateIso.isNotBlank()) {
                val parsed = runCatching { LocalDate.parse(birthDateIso) }.getOrNull()
                if (parsed != null && !parsed.isAfter(LocalDate.now())) {
                    return Period.between(parsed, LocalDate.now()).years.coerceIn(10, 120)
                }
            }
            return age.coerceIn(10, 120)
        }

    val firstNameOrDefault: String
        get() = displayName.trim().substringBefore(" ").takeIf { it.isNotBlank() } ?: "بطل"

    val bmr: Int
        get() {
            val base = (10.0 * weightKg) + (6.25 * heightCm) - (5.0 * effectiveAge)
            return if (gender == Gender.MALE) (base + 5.0).toInt() else (base - 161.0).toInt()
        }

    val tdee: Int
        get() = (bmr * activityLevel.factor).toInt()

    val targetCalories: Int
        get() = (tdee + goal.calorieDelta).coerceAtLeast(1200)

    val targetProteinGrams: Int
        get() = (weightKg * goal.proteinPerKg).toInt().coerceAtLeast(60)

    val targetFatGrams: Int
        get() = ((targetCalories * 0.25) / 9.0).toInt().coerceAtLeast(35)

    val targetCarbsGrams: Int
        get() {
            val used = (targetProteinGrams * 4) + (targetFatGrams * 9)
            return ((targetCalories - used) / 4).coerceAtLeast(50)
        }

    val bmi: Double
        get() {
            val hm = (heightCm / 100.0).coerceAtLeast(0.5)
            return weightKg / (hm * hm)
        }

    val bmiCategoryAr: String
        get() = when {
            bmi < 18.5 -> "نحافة"
            bmi < 25.0 -> "وزن مثالي"
            bmi < 30.0 -> "زيادة وزن بسيطة"
            bmi < 35.0 -> "سمنة درجة أولى"
            else -> "سمنة مرتفعة"
        }
}

enum class FocusArea(val labelAr: String, val muscleHintAr: String) {
    CHEST("الصدر", "صدر"),
    BACK_LOWER_BACK("الظهر والقطنية", "ظهر وقطنية"),
    SHOULDERS("الأكتاف", "أكتاف"),
    ARMS("البايسبس والترايسبس", "ذراعين"),
    LEGS("الأرجل والجلوتس", "أرجل"),
    ABS_PLANK("البطن والبلانك", "بطن وبلانك"),
    STRETCHES("استرتشات ومرونة", "استرتشات")
}

enum class CustomSchedulePreset(val labelAr: String, val subtitleAr: String) {
    TWO_ON_ONE_OFF(
        "يومين لعب ويوم راحة",
        "سحب وقطنية • دفع وبطن • راحة • رجل وبلانك + استرتشات مخصصة"
    ),
    PPL(
        "دفع / سحب / أرجل (PPL)",
        "6 أيام تدريب في الأسبوع + يوم راحة"
    )
}

data class AiGeneratedExercise(
    val exerciseId: String,
    val displayNameAr: String,
    val sets: Int,
    val reps: String
)

data class AiGeneratedDay(
    val dayIndex: Int,
    val titleAr: String,
    val focusMusclesAr: String,
    val isRestDay: Boolean,
    val exercises: List<AiGeneratedExercise>
)

data class AiGeneratedPlan(
    val planTitleAr: String,
    val coachSummaryAr: String,
    val calorieAdviceAr: String,
    val bmiNoteAr: String,
    val days: List<AiGeneratedDay>
)

sealed interface AiPlanUiState {
    data object Idle : AiPlanUiState
    data object Generating : AiPlanUiState
    data class Preview(val plan: AiGeneratedPlan) : AiPlanUiState
    data class Error(val message: String) : AiPlanUiState
}

data class ReminderSettings(
    val workoutEnabled: Boolean = true,
    val workoutHour: Int = 18,
    val workoutMinute: Int = 0,
    val waterEnabled: Boolean = true,
    val mealEnabled: Boolean = true,
    val breakfastHour: Int = 9,
    val lunchHour: Int = 14,
    val dinnerHour: Int = 21,
    val motivationEnabled: Boolean = true,
    val motivationIntervalHours: Int = 4,
    val preWorkoutMotivationEnabled: Boolean = true
)

data class RestTimerState(
    val isRunning: Boolean = false,
    val isVisible: Boolean = false,
    val totalSeconds: Int = 90,
    val remainingSeconds: Int = 90,
    val exerciseName: String = "",
    val completedJustNow: Boolean = false
)

data class PresetFoodItem(
    val nameAr: String,
    val servingLabel: String,
    val calories: Int,
    val proteinG: Int,
    val carbsG: Int,
    val fatG: Int,
    val suggestedMealType: MealType
)

data class WorkoutExerciseDetail(
    val planId: Long,
    val dayIndex: Int,
    val orderIndex: Int,
    val targetSets: Int,
    val targetReps: String,
    val exerciseId: String,
    val nameAr: String,
    val muscleGroupAr: String,
    val altGroup: String,
    val equipmentAr: String,
    val difficultyAr: String,
    val illustrationKey: String,
    val steps: List<String>,
    val postureTips: List<String>,
    val commonMistakes: List<String>,
    val sets: List<SetItemUi>,
    val overloadSuggestion: OverloadSuggestion? = null,
    val personalRecord: PersonalRecord? = null
)

data class SetItemUi(
    val setNumber: Int,
    val weightKg: String,
    val reps: String,
    val isCompleted: Boolean,
    val prevWeightKg: String? = null,
    val prevReps: String? = null,
    val isPr: Boolean = false
)

/** Maps calendar day to Saturday=0 .. Friday=6 matching Arab week layout */
fun todayArabDayIndex(date: LocalDate = LocalDate.now()): Int = when (date.dayOfWeek) {
    DayOfWeek.SATURDAY -> 0
    DayOfWeek.SUNDAY -> 1
    DayOfWeek.MONDAY -> 2
    DayOfWeek.TUESDAY -> 3
    DayOfWeek.WEDNESDAY -> 4
    DayOfWeek.THURSDAY -> 5
    DayOfWeek.FRIDAY -> 6
}

/** طول دورة الجدول الحالية: 7 = أسبوعي بأيام الأسبوع، 6 = دورة متحركة (يومين لعب + راحة) مش مرتبطة باليوم. */
@Volatile
var activeCycleLength: Int = 7

/** رقم اليوم (slot) في الدورة لتاريخ معيّن. في النظام الأسبوعي بيرجع يوم الأسبوع زي الأول. */
fun cycleSlotFor(date: LocalDate, cycleLen: Int, anchorIso: String): Int {
    if (cycleLen <= 0 || cycleLen == 7 || anchorIso.isBlank()) return todayArabDayIndex(date)
    val anchor = runCatching { LocalDate.parse(anchorIso) }.getOrNull() ?: return todayArabDayIndex(date)
    val diff = java.time.temporal.ChronoUnit.DAYS.between(anchor, date)
    return Math.floorMod(diff, cycleLen.toLong()).toInt()
}

/** اسم يوم الأسبوع الحقيقي (للرسوم البيانية والتواريخ). */
fun arabWeekdayName(dayIndex: Int): String = when (dayIndex) {
    0 -> "السبت"
    1 -> "الأحد"
    2 -> "الاثنين"
    3 -> "الثلاثاء"
    4 -> "الأربعاء"
    5 -> "الخميس"
    6 -> "الجمعة"
    else -> "السبت"
}

/** في الدورة المتحركة بنسمّي الأيام «يوم 1، يوم 2...» لأن الجدول مش مرتبط بأيام الأسبوع. */
fun arabDayName(dayIndex: Int): String =
    if (activeCycleLength != 7) "يوم ${dayIndex + 1}" else arabWeekdayName(dayIndex)

private fun legacyArabDayName(dayIndex: Int): String = when (dayIndex) {
    0 -> "السبت"
    1 -> "الأحد"
    2 -> "الاثنين"
    3 -> "الثلاثاء"
    4 -> "الأربعاء"
    5 -> "الخميس"
    6 -> "الجمعة"
    else -> "السبت"
}
