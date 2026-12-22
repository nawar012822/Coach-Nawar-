package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.analytics.FitnessAnalyticsEngine
import com.example.data.local.BodyWeightLogEntity
import com.example.data.local.MealEntryEntity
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

data class DailyHistoryItem(
    val dateIso: String,
    val completedSetsCount: Int,
    val totalVolumeKg: Double,
    val totalCalories: Int,
    val totalProteinG: Int,
    val waterCups: Int,
    val exerciseLines: List<Pair<String, List<String>>>,
    val meals: List<MealEntryEntity>
)

@Composable
fun BodyWeightTrendCard(
    logs: List<BodyWeightLogEntity>,
    currentWeightKg: Double,
    onLogWeight: (Double) -> Unit
) {
    var showLogDialog by remember { mutableStateOf(false) }
    var weightInput by remember(currentWeightKg) {
        mutableStateOf(FitnessAnalyticsEngine.formatKg(currentWeightKg))
    }

    SectionCard(borderColor = SuccessMint.copy(alpha = 0.28f)) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Default.MonitorWeight, contentDescription = null, tint = SuccessMint)
                    Text(
                        text = "تطور وزن الجسم",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                OutlinedButton(
                    onClick = { showLogDialog = true },
                    border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("log_body_weight_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = "سجل وزن اليوم", tint = SuccessMint, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("سجّل وزنك", color = SuccessMint, style = MaterialTheme.typography.labelLarge)
                }
            }

            if (logs.isEmpty()) {
                Text(
                    text = "وزنك الحالي: ${FitnessAnalyticsEngine.formatKg(currentWeightKg)} كجم. اضغط «سجّل وزنك» لبناء منحنى تطور وزنك بمرور الشهور.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                val values = logs.map { it.weightKg }
                val first = values.first()
                val latest = values.last()
                val delta = latest - first
                val deltaText = when {
                    delta > 0.0 -> "+${FitnessAnalyticsEngine.formatKg(delta)} كجم"
                    delta < 0.0 -> "${FitnessAnalyticsEngine.formatKg(delta)} كجم"
                    else -> "ثابت"
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    WeightMiniStat("البداية", "${FitnessAnalyticsEngine.formatKg(first)} كجم")
                    WeightMiniStat("الأخير", "${FitnessAnalyticsEngine.formatKg(latest)} كجم")
                    WeightMiniStat("التغيير", deltaText)
                }

                val lineColor = SuccessMint
                val gridColor = BorderSubtle.copy(alpha = 0.6f)
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(SurfaceElevated.copy(alpha = 0.55f))
                        .padding(horizontal = 14.dp, vertical = 14.dp)
                ) {
                    val minV = (values.minOrNull() ?: 50.0) - 1.5
                    val maxV = (values.maxOrNull() ?: 80.0) + 1.5
                    val span = (maxV - minV).coerceAtLeast(1.0)
                    repeat(3) { g ->
                        val gy = size.height * g / 2f
                        drawLine(gridColor, Offset(0f, gy), Offset(size.width, gy), strokeWidth = 1f)
                    }
                    val coords = values.mapIndexed { idx, v ->
                        val x = if (values.size == 1) size.width / 2f else size.width * idx / (values.size - 1)
                        val y = size.height * (1f - ((v - minV) / span).toFloat().coerceIn(0f, 1f))
                        Offset(x, y)
                    }
                    if (coords.size >= 2) {
                        val path = Path().apply {
                            moveTo(coords.first().x, coords.first().y)
                            for (i in 1 until coords.size) lineTo(coords[i].x, coords[i].y)
                        }
                        val fillPath = Path().apply {
                            addPath(path)
                            lineTo(coords.last().x, size.height)
                            lineTo(coords.first().x, size.height)
                            close()
                        }
                        drawPath(
                            path = fillPath,
                            brush = Brush.verticalGradient(listOf(lineColor.copy(alpha = 0.25f), lineColor.copy(alpha = 0.02f)))
                        )
                        drawPath(path = path, color = lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
                    }
                    coords.forEach { c ->
                        drawCircle(color = lineColor, radius = 6.5f, center = c)
                    }
                }
            }
        }
    }

    if (showLogDialog) {
        AlertDialog(
            onDismissRequest = { showLogDialog = false },
            containerColor = SurfaceElevated,
            title = { Text("تسجيل وزن اليوم", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = weightInput,
                    onValueChange = { weightInput = it.filter { ch -> ch.isDigit() || ch == '.' }.take(6) },
                    label = { Text("الوزن (كجم)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = weightInput.toDoubleOrNull()?.takeIf { it in 25.0..280.0 }
                        if (parsed != null) {
                            onLogWeight(parsed)
                            showLogDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime)
                ) {
                    Text("حفظ")
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }
}

@Composable
private fun WeightMiniStat(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyHistoryCard(
    historyItems: List<DailyHistoryItem>
) {
    var selectedItem by remember { mutableStateOf<DailyHistoryItem?>(null) }

    SectionCard(borderColor = BorderSubtle) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Default.History, contentDescription = null, tint = NeonLime)
                Text(
                    text = "سجل الأيام السابقة",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            }

            if (historyItems.isEmpty()) {
                Text(
                    text = "أي تمرين أو وجبة هتسجلها هتظهر هنا بالتاريخ عشان ترجعلها في أي وقت.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted
                )
            } else {
                historyItems.take(20).forEach { item ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedItem = item }
                            .testTag("history_day_${item.dateIso}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(
                                    text = item.dateIso,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = buildString {
                                        if (item.completedSetsCount > 0) append("${item.completedSetsCount} مجموعة (${item.totalVolumeKg.toInt()} كجم)")
                                        if (item.totalCalories > 0) {
                                            if (isNotEmpty()) append(" • ")
                                            append("${item.totalCalories} سعرة")
                                        }
                                        if (item.waterCups > 0) {
                                            if (isNotEmpty()) append(" • ")
                                            append("${item.waterCups} كوب")
                                        }
                                    }.ifBlank { "سجل يومي" },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "عرض تفاصيل اليوم",
                                tint = TextMuted
                            )
                        }
                    }
                }
            }
        }
    }

    val active = selectedItem
    if (active != null) {
        ModalBottomSheet(
            onDismissRequest = { selectedItem = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "سجل يوم ${active.dateIso}",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (active.completedSetsCount > 0) {
                        DayStatPill("${active.completedSetsCount} مجموعة", NeonLime, Modifier.weight(1f))
                    }
                    if (active.totalCalories > 0) {
                        DayStatPill("${active.totalCalories} سعرة", EnergyAmber, Modifier.weight(1f))
                    }
                    if (active.waterCups > 0) {
                        DayStatPill("${active.waterCups} كوب ماء", HydrationCyan, Modifier.weight(1f))
                    }
                }

                if (active.exerciseLines.isNotEmpty()) {
                    Text(
                        text = "التمارين والمجموعات",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonLime,
                        fontWeight = FontWeight.Bold
                    )
                    active.exerciseLines.forEach { (exName, setsText) ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(exName, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Bold)
                                Text(setsText.joinToString("  •  "), style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                            }
                        }
                    }
                }

                if (active.meals.isNotEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(Icons.Default.Restaurant, contentDescription = null, tint = EnergyAmber, modifier = Modifier.size(18.dp))
                        Text(
                            text = "الوجبات (${active.totalProteinG} جم بروتين)",
                            style = MaterialTheme.typography.titleSmall,
                            color = EnergyAmber,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    active.meals.forEach { meal ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(meal.nameAr, style = MaterialTheme.typography.bodyMedium, color = TextPrimary, fontWeight = FontWeight.Medium)
                                    Text(meal.mealType, style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Text("${meal.calories} سعرة • ${meal.proteinG}g P", style = MaterialTheme.typography.labelSmall, color = EnergyAmber)
                            }
                        }
                    }
                }

                if (active.waterCups > 0) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Default.WaterDrop, contentDescription = null, tint = HydrationCyan, modifier = Modifier.size(16.dp))
                        Text("إجمالي الماء: ${active.waterCups} كوب (${active.waterCups * 250} مل)", style = MaterialTheme.typography.bodySmall, color = HydrationCyan)
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DayStatPill(label: String, color: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
    }
}
