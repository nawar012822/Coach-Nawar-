package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.analytics.BarbellPreset
import com.example.analytics.FitnessAnalyticsEngine
import com.example.analytics.PlateBreakdown
import com.example.analytics.PlateSpec
import com.example.analytics.WarmupPlateCalculator
import com.example.analytics.WarmupSetPlan
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Interactive ModalBottomSheet content showing:
 * 1) Target working weight input with quick +/- steppers
 * 2) Barbell preset selector (20 / 15 / 10 / 0 kg for machines)
 * 3) Live color-coded barbell sleeve Canvas showing exact plate distribution per side
 * 4) Collapsible available-plates filter for custom gym setups
 * 5) Auto-generated progressive Warm-up Sets with completion ticks & one-tap rest timer
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun WarmupPlateCalculatorSheet(
    exerciseTitleAr: String = "حاسبة التسخين وتوزيع الطارات",
    initialTargetWeightKg: Double = 60.0,
    initialBarPreset: BarbellPreset = BarbellPreset.OLYMPIC_20,
    onStartRestTimer: ((Int, String) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    var weightText by remember(initialTargetWeightKg) {
        mutableStateOf(FitnessAnalyticsEngine.formatKg(initialTargetWeightKg.coerceAtLeast(10.0)))
    }
    var selectedBar by remember(initialBarPreset) { mutableStateOf(initialBarPreset) }
    var showPlateFilter by remember { mutableStateOf(false) }
    var availablePlates by remember { mutableStateOf(WarmupPlateCalculator.defaultAvailablePlates) }
    val completedWarmups = remember { mutableStateMapOf<Int, Boolean>() }

    val parsedWeight = weightText.trim().replace(",", ".").toDoubleOrNull()?.coerceIn(0.0, 500.0)
        ?: initialTargetWeightKg
    val workingBreakdown = remember(parsedWeight, selectedBar, availablePlates) {
        WarmupPlateCalculator.calculatePlates(
            totalWeightKg = parsedWeight,
            barWeightKg = selectedBar.weightKg,
            availablePlates = availablePlates
        )
    }
    val warmupSets = remember(parsedWeight, selectedBar, availablePlates) {
        WarmupPlateCalculator.generateWarmupSets(
            targetWeightKg = parsedWeight,
            barWeightKg = selectedBar.weightKg,
            availablePlates = availablePlates
        )
    }

    fun adjustWeight(delta: Double) {
        val next = (parsedWeight + delta).coerceIn(2.5, 500.0)
        weightText = FitnessAnalyticsEngine.formatKg(next)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(NeonLime.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.FitnessCenter,
                    contentDescription = null,
                    tint = NeonLime,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "التسخين وتوزيع طارات البار",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = exerciseTitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Target Working Weight Input + Steppers
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "وزن الشغل المستهدف (كجم)",
                    style = MaterialTheme.typography.labelLarge,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { adjustWeight(-2.5) },
                        border = BorderStroke(1.dp, BorderSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("plate_calc_minus_button")
                    ) {
                        Icon(Icons.Default.Remove, contentDescription = "إنقاص 2.5 كجم", tint = TextPrimary)
                    }
                    OutlinedTextField(
                        value = weightText,
                        onValueChange = { raw ->
                            weightText = raw.filter { it.isDigit() || it == '.' || it == ',' }
                        },
                        singleLine = true,
                        textStyle = MaterialTheme.typography.headlineSmall.copy(
                            color = NeonLime,
                            fontWeight = FontWeight.ExtraBold,
                            textAlign = TextAlign.Center
                        ),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NeonLime,
                            unfocusedBorderColor = BorderSubtle,
                            focusedContainerColor = SurfaceCard,
                            unfocusedContainerColor = SurfaceCard
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("plate_calc_weight_input")
                    )
                    OutlinedButton(
                        onClick = { adjustWeight(2.5) },
                        border = BorderStroke(1.dp, BorderSubtle),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("plate_calc_plus_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = "زيادة 2.5 كجم", tint = TextPrimary)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(-10.0, -5.0, 5.0, 10.0).forEach { delta ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { adjustWeight(delta) }
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            ) {
                                Text(
                                    text = if (delta > 0) "+${delta.toInt()}" else "${delta.toInt()}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (delta > 0) NeonLime else TextSecondary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Barbell Weight Preset Selector
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "نوع البار / الجهاز",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { showPlateFilter = !showPlateFilter }
                        .testTag("toggle_plate_filter_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Tune, null, tint = HydrationCyan, modifier = Modifier.size(16.dp))
                        Text("الطارات المتاحة", style = MaterialTheme.typography.labelSmall, color = HydrationCyan)
                    }
                }
            }

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BarbellPreset.entries.forEach { preset ->
                    val selected = preset == selectedBar
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NeonLime else SurfaceElevated,
                        border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedBar = preset }
                            .testTag("bar_preset_${preset.name.lowercase()}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = preset.shortLabelAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) OnNeonLime else TextSecondary,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = showPlateFilter && selectedBar.weightKg > 0.0) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PlateSpec.entries.forEach { spec ->
                        val enabled = spec in availablePlates
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (enabled) spec.color.copy(alpha = 0.22f) else SurfaceCard,
                            border = BorderStroke(
                                width = if (enabled) 1.5.dp else 1.dp,
                                color = if (enabled) spec.color else BorderSubtle
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable {
                                    availablePlates = if (enabled && availablePlates.size > 1) {
                                        availablePlates - spec
                                    } else {
                                        availablePlates + spec
                                    }
                                }
                        ) {
                            Text(
                                text = "${spec.label} كجم",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (enabled) TextPrimary else TextMuted,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }
        }

        // Visual Barbell Plate Loading Diagram Card
        if (selectedBar.weightKg > 0.0) {
            BarbellPlateVisualCard(breakdown = workingBreakdown)
        } else {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = HydrationCyan.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "تمرين جهاز أو دمبل: ضع وزن الشغل ${FitnessAnalyticsEngine.formatKg(parsedWeight)} كجم مباشرة — وابدأ بمجموعات التسخين التدرّجية بالأسفل!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextPrimary,
                    modifier = Modifier.padding(14.dp)
                )
            }
        }

        // Progressive Warm-up Sets Section
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(Icons.Default.LocalFireDepartment, null, tint = EnergyAmber, modifier = Modifier.size(20.dp))
            Text(
                text = "مجموعات التسخين المقترحة (${warmupSets.size})",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        }

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            warmupSets.forEach { set ->
                val done = completedWarmups[set.stepNumber] == true
                WarmupSetRowCard(
                    set = set,
                    isDone = done,
                    onToggleDone = { checked ->
                        completedWarmups[set.stepNumber] = checked
                        if (checked && onStartRestTimer != null) {
                            onStartRestTimer(set.restSeconds, "تسخين #${set.stepNumber} • $exerciseTitleAr")
                        }
                    },
                    onStartRest = if (onStartRestTimer != null) {
                        { onStartRestTimer(set.restSeconds, "تسخين #${set.stepNumber} • $exerciseTitleAr") }
                    } else null
                )
            }

            // Final Working Weight Card Highlight
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = SuccessMint.copy(alpha = 0.12f),
                border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.CheckCircle, null, tint = SuccessMint, modifier = Modifier.size(20.dp))
                        Column {
                            Text(
                                text = "جاهز لمجموعات الشغل الأساسية (3×)",
                                style = MaterialTheme.typography.titleSmall,
                                color = SuccessMint,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = workingBreakdown.summaryPerSideAr(),
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }
                    Text(
                        text = "${FitnessAnalyticsEngine.formatKg(workingBreakdown.achievedTotalKg)} كجم",
                        style = MaterialTheme.typography.titleMedium,
                        color = SuccessMint,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
        }

        Button(
            onClick = onDismiss,
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("close_plate_calc_button")
        ) {
            Text("تمام، ابدأ التمرين")
        }
        Spacer(Modifier.height(14.dp))
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BarbellPlateVisualCard(breakdown: PlateBreakdown) {
    SectionCard(borderColor = NeonLime.copy(alpha = 0.35f)) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "توزيع الطارات لكل جنب",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = breakdown.summaryPerSideAr(),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (breakdown.isBelowBarWeight) EnergyAmber else NeonLime
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = "${FitnessAnalyticsEngine.formatKg(breakdown.achievedTotalKg)} كجم",
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "الإجمالي الفعلي",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }
            }

            // Symmetric Barbell Graphic (Canvas)
            val platesPerSide = breakdown.flatPlatesPerSide.take(8)
            val barMetalColor = Color(0xFF94A3B8)
            val collarColor = Color(0xFFE2E8F0)

            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF0F131A))
            ) {
                val w = size.width
                val h = size.height
                val cy = h / 2f
                val maxPlateH = h * 0.78f
                val centerSpan = w * 0.28f
                val barStartX = w * 0.04f
                val barEndX = w * 0.96f

                // Main horizontal barbell shaft
                drawRoundRect(
                    color = barMetalColor.copy(alpha = 0.75f),
                    topLeft = Offset(barStartX, cy - 5.dp.toPx()),
                    size = Size(barEndX - barStartX, 10.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                )

                // Center knurling accent
                drawLine(
                    color = Color.White.copy(alpha = 0.25f),
                    start = Offset(w / 2f - centerSpan * 0.42f, cy),
                    end = Offset(w / 2f + centerSpan * 0.42f, cy),
                    strokeWidth = 3.dp.toPx()
                )

                // Inner sleeves / stops
                val leftInnerX = w / 2f - centerSpan / 2f
                val rightInnerX = w / 2f + centerSpan / 2f
                drawRoundRect(
                    color = collarColor,
                    topLeft = Offset(leftInnerX - 6.dp.toPx(), cy - 16.dp.toPx()),
                    size = Size(6.dp.toPx(), 32.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )
                drawRoundRect(
                    color = collarColor,
                    topLeft = Offset(rightInnerX, cy - 16.dp.toPx()),
                    size = Size(6.dp.toPx(), 32.dp.toPx()),
                    cornerRadius = CornerRadius(2.dp.toPx(), 2.dp.toPx())
                )

                val gap = 3.dp.toPx()
                val availableSideW = (leftInnerX - 10.dp.toPx() - barStartX).coerceAtLeast(24f)
                val baseUnitW = if (platesPerSide.isEmpty()) 12.dp.toPx() else {
                    (availableSideW / (platesPerSide.sumOf { it.widthDpFactor.toDouble() }.toFloat() + platesPerSide.size * 0.16f))
                        .coerceIn(7.dp.toPx(), 16.dp.toPx())
                }

                // Draw Left side plates (heaviest closest to center)
                var lx = leftInnerX - 6.dp.toPx() - gap
                platesPerSide.forEach { plate ->
                    val pw = baseUnitW * plate.widthDpFactor
                    val ph = maxPlateH * plate.heightFraction
                    lx -= pw
                    drawRoundRect(
                        color = plate.color,
                        topLeft = Offset(lx, cy - ph / 2f),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.3f),
                        topLeft = Offset(lx, cy - ph / 2f),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    lx -= gap
                }

                // Draw Right side plates (mirror)
                var rx = rightInnerX + 6.dp.toPx() + gap
                platesPerSide.forEach { plate ->
                    val pw = baseUnitW * plate.widthDpFactor
                    val ph = maxPlateH * plate.heightFraction
                    drawRoundRect(
                        color = plate.color,
                        topLeft = Offset(rx, cy - ph / 2f),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                    drawRoundRect(
                        color = Color.Black.copy(alpha = 0.3f),
                        topLeft = Offset(rx, cy - ph / 2f),
                        size = Size(pw, ph),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = Stroke(width = 1.dp.toPx())
                    )
                    rx += pw + gap
                }
            }

            // Legend Chips for Exact Per-Side Counts
            if (breakdown.platesPerSide.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    breakdown.platesPerSide.forEach { pc ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = pc.spec.color.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, pc.spec.color.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(9.dp)
                                        .clip(CircleShape)
                                        .background(pc.spec.color)
                                )
                                Text(
                                    text = "${pc.countPerSide} × ${pc.spec.label} كجم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (breakdown.remainderKg != 0.0) {
                Text(
                    text = "ملاحظة: أقرب وزن متاح بالطارات المختارة هو ${FitnessAnalyticsEngine.formatKg(breakdown.achievedTotalKg)} كجم (فرق ${FitnessAnalyticsEngine.formatKg(kotlin.math.abs(breakdown.remainderKg))} كجم).",
                    style = MaterialTheme.typography.labelSmall,
                    color = EnergyAmber
                )
            }
        }
    }
}

@Composable
private fun WarmupSetRowCard(
    set: WarmupSetPlan,
    isDone: Boolean,
    onToggleDone: (Boolean) -> Unit,
    onStartRest: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isDone) SuccessMint.copy(alpha = 0.10f) else SurfaceElevated,
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) SuccessMint.copy(alpha = 0.45f) else BorderSubtle
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .clickable { onToggleDone(!isDone) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Checkbox(
                checked = isDone,
                onCheckedChange = onToggleDone,
                colors = CheckboxDefaults.colors(
                    checkedColor = SuccessMint,
                    checkmarkColor = Color.White,
                    uncheckedColor = TextSecondary
                )
            )
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "#${set.stepNumber} • ${set.labelAr}",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (isDone) SuccessMint else TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "• ${set.repsAr}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EnergyAmber,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = set.plateBreakdown.summaryPerSideAr(),
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonLime
                )
                Text(
                    text = set.noteAr,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "${FitnessAnalyticsEngine.formatKg(set.weightKg)} كجم",
                    style = MaterialTheme.typography.titleMedium,
                    color = if (isDone) SuccessMint else TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (onStartRest != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable { onStartRest() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Timer, null, tint = HydrationCyan, modifier = Modifier.size(13.dp))
                            Text(
                                text = "${set.restSeconds}ث",
                                style = MaterialTheme.typography.labelSmall,
                                color = HydrationCyan
                            )
                        }
                    }
                }
            }
        }
    }
}
