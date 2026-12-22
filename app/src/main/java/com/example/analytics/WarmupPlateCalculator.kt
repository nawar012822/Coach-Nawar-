package com.example.analytics

import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.roundToInt

/** Standard metric plate options with realistic gym colors and proportional heights. */
enum class PlateSpec(
    val weightKg: Double,
    val label: String,
    val color: Color,
    val heightFraction: Float,
    val widthDpFactor: Float
) {
    KG_25(25.0, "25", Color(0xFFEF4444), 1.00f, 1.25f),
    KG_20(20.0, "20", Color(0xFF3B82F6), 0.96f, 1.15f),
    KG_15(15.0, "15", Color(0xFFF59E0B), 0.86f, 1.02f),
    KG_10(10.0, "10", Color(0xFF10B981), 0.74f, 0.92f),
    KG_5(5.0, "5", Color(0xFFE2E8F0), 0.58f, 0.78f),
    KG_2_5(2.5, "2.5", Color(0xFF94A3B8), 0.48f, 0.68f),
    KG_1_25(1.25, "1.25", Color(0xFF64748B), 0.40f, 0.60f)
}

enum class BarbellPreset(
    val weightKg: Double,
    val labelAr: String,
    val shortLabelAr: String
) {
    OLYMPIC_20(20.0, "بار أولمبي (20 كجم)", "20 كجم"),
    WOMEN_15(15.0, "بار متوسط (15 كجم)", "15 كجم"),
    EZ_10(10.0, "بار صغير / EZ (10 كجم)", "10 كجم"),
    MACHINE_0(0.0, "جهاز / دمبل (بدون بار)", "بدون بار")
}

data class PlateCount(
    val spec: PlateSpec,
    val countPerSide: Int
)

data class PlateBreakdown(
    val targetTotalKg: Double,
    val barWeightKg: Double,
    val achievedTotalKg: Double,
    val perSideTargetKg: Double,
    val perSideAchievedKg: Double,
    val platesPerSide: List<PlateCount>,
    val isBelowBarWeight: Boolean,
    val remainderKg: Double
) {
    val flatPlatesPerSide: List<PlateSpec>
        get() = platesPerSide.flatMap { pc -> List(pc.countPerSide) { pc.spec } }

    fun summaryPerSideAr(): String {
        if (barWeightKg <= 0.0) return "وزن جهاز/دمبل مباشر"
        if (isBelowBarWeight) return "الوزن أقل من وزن البار (${FitnessAnalyticsEngine.formatKg(barWeightKg)} كجم)"
        if (platesPerSide.isEmpty()) return "بار فاضي بدون طارات"
        return platesPerSide.joinToString(" + ") { pc ->
            if (pc.countPerSide > 1) "${pc.countPerSide}×${pc.spec.label}" else pc.spec.label
        } + " كجم لكل جنب"
    }
}

data class WarmupSetPlan(
    val stepNumber: Int,
    val labelAr: String,
    val percent: Int,
    val weightKg: Double,
    val repsAr: String,
    val restSeconds: Int,
    val noteAr: String,
    val plateBreakdown: PlateBreakdown
)

object WarmupPlateCalculator {

    val defaultAvailablePlates: Set<PlateSpec> = PlateSpec.entries.toSet()

    /**
     * Distributes plates greedily per side to match [totalWeightKg] as closely as possible.
     */
    fun calculatePlates(
        totalWeightKg: Double,
        barWeightKg: Double,
        availablePlates: Set<PlateSpec> = defaultAvailablePlates
    ): PlateBreakdown {
        val safeTarget = totalWeightKg.coerceAtLeast(0.0)
        val safeBar = barWeightKg.coerceAtLeast(0.0)

        if (safeBar <= 0.0) {
            return PlateBreakdown(
                targetTotalKg = safeTarget,
                barWeightKg = 0.0,
                achievedTotalKg = safeTarget,
                perSideTargetKg = 0.0,
                perSideAchievedKg = 0.0,
                platesPerSide = emptyList(),
                isBelowBarWeight = false,
                remainderKg = 0.0
            )
        }

        if (safeTarget < safeBar - 0.01) {
            return PlateBreakdown(
                targetTotalKg = safeTarget,
                barWeightKg = safeBar,
                achievedTotalKg = safeBar,
                perSideTargetKg = 0.0,
                perSideAchievedKg = 0.0,
                platesPerSide = emptyList(),
                isBelowBarWeight = true,
                remainderKg = safeTarget - safeBar
            )
        }

        val perSideTarget = ((safeTarget - safeBar) / 2.0).coerceAtLeast(0.0)
        var remaining = perSideTarget + 1e-6 // tolerate tiny float inaccuracy
        val sortedPlates = availablePlates.sortedByDescending { it.weightKg }
        val result = mutableListOf<PlateCount>()

        for (plate in sortedPlates) {
            val count = floor(remaining / plate.weightKg).toInt()
            if (count > 0) {
                result.add(PlateCount(plate, count))
                remaining -= count * plate.weightKg
            }
        }

        val achievedPerSide = result.sumOf { it.spec.weightKg * it.countPerSide }
        val achievedTotal = safeBar + achievedPerSide * 2.0
        val diff = safeTarget - achievedTotal

        return PlateBreakdown(
            targetTotalKg = safeTarget,
            barWeightKg = safeBar,
            achievedTotalKg = roundQuarter(achievedTotal),
            perSideTargetKg = roundQuarter(perSideTarget),
            perSideAchievedKg = roundQuarter(achievedPerSide),
            platesPerSide = result,
            isBelowBarWeight = false,
            remainderKg = if (abs(diff) < 0.05) 0.0 else roundQuarter(diff)
        )
    }

    /**
     * Generates a safe, progressive warm-up ramp leading up to [targetWeightKg].
     */
    fun generateWarmupSets(
        targetWeightKg: Double,
        barWeightKg: Double,
        availablePlates: Set<PlateSpec> = defaultAvailablePlates
    ): List<WarmupSetPlan> {
        val safeTarget = targetWeightKg.coerceAtLeast(2.5)
        val safeBar = barWeightKg.coerceAtLeast(0.0)
        val minStep = if (safeBar > 0.0) {
            val smallestPlate = availablePlates.minOfOrNull { it.weightKg } ?: 1.25
            (smallestPlate * 2.0).coerceAtLeast(2.5)
        } else {
            2.5
        }

        fun roundToStep(raw: Double): Double {
            val clamped = raw.coerceAtLeast(if (safeBar > 0.0) safeBar else 2.5)
            if (safeBar > 0.0) {
                val added = (clamped - safeBar).coerceAtLeast(0.0)
                val roundedAdded = (added / minStep).roundToInt() * minStep
                return (safeBar + roundedAdded).coerceAtMost(safeTarget.coerceAtLeast(safeBar))
            }
            val rounded = (clamped / minStep).roundToInt() * minStep
            return rounded.coerceAtLeast(2.5).coerceAtMost(safeTarget)
        }

        val stages = when {
            safeBar > 0.0 && safeTarget <= safeBar + 2.5 -> listOf(
                RawWarmupStage("تهيئة المفاصل", 100, safeBar, "10-12 عدّة", 45, "سخّن بالبار الفاضي بتركيز على المسار الصحيح.")
            )
            safeTarget < 40.0 -> listOf(
                RawWarmupStage("تسخين أول", 50, roundToStep(safeTarget * 0.50), "10 عدّات", 45, "حركة بطيئة ومنضبطة لتنشيط العضلة وضخ الدم."),
                RawWarmupStage("تسخين ثاني", 75, roundToStep(safeTarget * 0.75), "5 عدّات", 60, "جهّز أعصابك للوزن الأساسي بدون إجهاد.")
            )
            safeTarget < 60.0 -> listOf(
                RawWarmupStage("بار خفيف / 45%", 45, roundToStep(safeTarget * 0.45), "10-12 عدّة", 45, "تهيئة المفاصل والأوتار بمدى حركي كامل."),
                RawWarmupStage("متوسط / 65%", 65, roundToStep(safeTarget * 0.65), "6 عدّات", 60, "ابدأ تحس بالتحكم والانقباض في العضلة."),
                RawWarmupStage("تجهيز / 82%", 82, roundToStep(safeTarget * 0.82), "3 عدّات", 75, "عدّات سريعة ومركّزة قبل أول مجموعة شغل.")
            )
            else -> listOf(
                RawWarmupStage("بار فاضي / 40%", 40, if (safeBar > 0.0) safeBar else roundToStep(safeTarget * 0.40), "10-12 عدّة", 45, "فتح المدى الحركي وتسخين الكتف والمرفق/الركبة."),
                RawWarmupStage("تسخين متوسط / 60%", 60, roundToStep(safeTarget * 0.60), "6-8 عدّات", 60, "تنشيط العضلة وزيادة تدفق الدم."),
                RawWarmupStage("تسخين ثقيل / 75%", 75, roundToStep(safeTarget * 0.75), "4 عدّات", 75, "تعود على الإحساس بالوزن بدون تعب."),
                RawWarmupStage("تفعيل / 90%", 90, roundToStep(safeTarget * 0.90), "1-2 عدّة", 90, "تفعيل عصبي كامل عشان أول جولة شغل تبقى خفيفة!")
            )
        }

        // Remove accidental duplicate rounded weights while keeping sequence sensible
        val deduplicated = mutableListOf<RawWarmupStage>()
        for (st in stages) {
            if (deduplicated.isEmpty() || abs(deduplicated.last().weightKg - st.weightKg) >= 0.5 || stages.size == 1) {
                deduplicated.add(st)
            }
        }

        return deduplicated.mapIndexed { idx, st ->
            WarmupSetPlan(
                stepNumber = idx + 1,
                labelAr = st.labelAr,
                percent = st.percent,
                weightKg = st.weightKg,
                repsAr = st.repsAr,
                restSeconds = st.restSeconds,
                noteAr = st.noteAr,
                plateBreakdown = calculatePlates(st.weightKg, safeBar, availablePlates)
            )
        }
    }

    /** Infers sensible default barbell preset from exercise name/equipment text. */
    fun inferDefaultBarPreset(equipmentAr: String, nameAr: String): BarbellPreset {
        val text = "$equipmentAr $nameAr".lowercase()
        return when {
            "دمبل" in text || "dumbbell" in text || "جهاز" in text || "كابل" in text || "cable" in text || "وزن الجسم" in text ->
                BarbellPreset.MACHINE_0
            "متعرج" in text || "ez" in text ->
                BarbellPreset.EZ_10
            else -> BarbellPreset.OLYMPIC_20
        }
    }

    private fun roundQuarter(value: Double): Double = (value * 4.0).roundToInt() / 4.0

    private data class RawWarmupStage(
        val labelAr: String,
        val percent: Int,
        val weightKg: Double,
        val repsAr: String,
        val restSeconds: Int,
        val noteAr: String
    )
}
