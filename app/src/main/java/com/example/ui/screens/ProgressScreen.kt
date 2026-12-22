package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.analytics.FitnessAnalyticsEngine
import com.example.data.local.BodyWeightLogEntity
import com.example.data.model.ExerciseProgressSeries
import com.example.data.model.FitnessAnalyticsSnapshot
import com.example.data.model.PersonalRecord
import com.example.data.model.WeeklyDayVolume
import com.example.ui.components.BodyWeightTrendCard
import com.example.ui.components.DailyHistoryCard
import com.example.ui.components.DailyHistoryItem
import com.example.ui.components.MuscleRecoveryHeatmapCard
import com.example.ui.components.SectionCard
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ProgressScreen(
    snapshot: FitnessAnalyticsSnapshot,
    bodyWeightLogs: List<BodyWeightLogEntity> = emptyList(),
    currentWeightKg: Double = 75.0,
    historyItems: List<DailyHistoryItem> = emptyList(),
    onLogWeight: (Double) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val stats = snapshot.weeklyStats
    val seriesList = snapshot.progressSeries
    val prs = remember(snapshot.personalRecordsByExercise) {
        snapshot.personalRecordsByExercise.values.sortedByDescending { it.maxWeightKg }
    }
    var selectedExerciseId by remember(seriesList) {
        mutableStateOf(seriesList.firstOrNull()?.exerciseId)
    }
    val selectedSeries = seriesList.firstOrNull { it.exerciseId == selectedExerciseId } ?: seriesList.firstOrNull()
    var show1Rm by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header
            item {
                Column {
                    Text(
                        text = "التقدم والاستشفاء",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "أرقامك القياسية، منحنى القوة، وحرارة استشفاء جسمك لحظيًا",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }

            // 4 KPI Summary Tiles
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressKpiTile(
                            label = "حجم الأسبوع",
                            value = "${stats.totalVolumeKg.toInt()}",
                            unit = "كجم",
                            accent = NeonLime,
                            icon = Icons.Default.FitnessCenter,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressKpiTile(
                            label = "مجموعات مكتملة",
                            value = "${stats.totalCompletedSets}",
                            unit = "مجموعة",
                            accent = HydrationCyan,
                            icon = Icons.Default.TrendingUp,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        ProgressKpiTile(
                            label = "أيام التمرين",
                            value = "${stats.activeDaysCount}/7",
                            unit = "يوم",
                            accent = EnergyAmber,
                            icon = Icons.Default.CalendarToday,
                            modifier = Modifier.weight(1f)
                        )
                        ProgressKpiTile(
                            label = "جاهزية الجسم",
                            value = "${stats.overallRecoveryPercent}%",
                            unit = "استشفاء",
                            accent = SuccessMint,
                            icon = Icons.Default.HealthAndSafety,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Interactive Realistic Anatomical Muscle Recovery Heatmap (Front & Back)
            item {
                MuscleRecoveryHeatmapCard(recoveryStates = snapshot.muscleRecovery)
            }

            // 7-Day Weekly Volume Bar Chart
            item {
                WeeklyVolumeChartCard(dailyVolumes = stats.dailyVolumes)
            }

            // Strength Progress Curve Chart
            item {
                StrengthCurveCard(
                    seriesList = seriesList,
                    selectedSeries = selectedSeries,
                    show1Rm = show1Rm,
                    onSelectExercise = { selectedExerciseId = it },
                    onToggle1Rm = { show1Rm = it }
                )
            }

            // Body Weight Trend Chart & Quick Log
            item {
                BodyWeightTrendCard(
                    logs = bodyWeightLogs,
                    currentWeightKg = currentWeightKg,
                    onLogWeight = onLogWeight
                )
            }

            // Past Days Workout & Nutrition History Browser
            item {
                DailyHistoryCard(historyItems = historyItems)
            }

            // Personal Records (PRs) Hall of Fame
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = null,
                        tint = EnergyAmber,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "الأرقام القياسية (PRs) (${prs.size})",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (prs.isEmpty()) {
                item {
                    SectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.EmojiEvents, null, tint = TextMuted, modifier = Modifier.size(34.dp))
                            Text(
                                text = "لسه مفيش أرقام قياسية مسجّلة",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextSecondary
                            )
                            Text(
                                text = "سجّل وزن وعدات في شاشة التمرين واضغط علامة تم، وهنحسبلك أرقامك القياسية تلقائيًا!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            } else {
                items(prs, key = { it.exerciseId }) { pr ->
                    PersonalRecordRowCard(pr = pr)
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }
}

@Composable
private fun ProgressKpiTile(
    label: String,
    value: String,
    unit: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
                Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            }
            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.padding(bottom = 3.dp)
                )
            }
        }
    }
}

@Composable
private fun WeeklyVolumeChartCard(dailyVolumes: List<WeeklyDayVolume>) {
    val maxVol = remember(dailyVolumes) {
        (dailyVolumes.maxOfOrNull { it.volumeKg } ?: 0.0).coerceAtLeast(1.0)
    }

    SectionCard {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "حجم التدريب آخر 7 أيام",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "كجم × عدّات",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }

            if (dailyVolumes.all { it.completedSets == 0 }) {
                Text(
                    text = "أكمل مجموعاتك اليوم ليظهر رسم نشاط الأسبوع هنا.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                val barColor = NeonLime
                val trackColor = SurfaceElevated
                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                ) {
                    val count = dailyVolumes.size.coerceAtLeast(1)
                    val slotW = size.width / count
                    val barW = (slotW * 0.52f).coerceAtMost(28.dp.toPx())
                    val chartH = size.height - 8f

                    dailyVolumes.forEachIndexed { idx, day ->
                        val x = idx * slotW + (slotW - barW) / 2f
                        // Track
                        drawRoundRect(
                            color = trackColor,
                            topLeft = Offset(x, 0f),
                            size = Size(barW, chartH),
                            cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                        )
                        val ratio = (day.volumeKg / maxVol).toFloat().coerceIn(0f, 1f)
                        val fillH = if (day.completedSets > 0 && ratio < 0.08f) chartH * 0.08f else chartH * ratio
                        if (fillH > 0f) {
                            drawRoundRect(
                                color = if (idx == count - 1) barColor else barColor.copy(alpha = 0.65f),
                                topLeft = Offset(x, chartH - fillH),
                                size = Size(barW, fillH),
                                cornerRadius = CornerRadius(barW / 2f, barW / 2f)
                            )
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    dailyVolumes.forEach { d ->
                        Text(
                            text = d.dayLabelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (d.completedSets > 0) TextPrimary else TextMuted,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun StrengthCurveCard(
    seriesList: List<ExerciseProgressSeries>,
    selectedSeries: ExerciseProgressSeries?,
    show1Rm: Boolean,
    onSelectExercise: (String) -> Unit,
    onToggle1Rm: (Boolean) -> Unit
) {
    SectionCard(borderColor = HydrationCyan.copy(alpha = 0.28f)) {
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
                    Icon(Icons.Default.ShowChart, null, tint = HydrationCyan)
                    Text(
                        text = "منحنى تطور الأوزان",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetricModeChip("أعلى وزن", !show1Rm) { onToggle1Rm(false) }
                    MetricModeChip("1RM تقديري", show1Rm) { onToggle1Rm(true) }
                }
            }

            if (seriesList.isEmpty()) {
                Text(
                    text = "سجّل أول مجموعة بوزن حقيقي في شاشة التمرين ليبدأ تتبع منحنى قوتك!",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextMuted,
                    modifier = Modifier.padding(vertical = 10.dp)
                )
            } else {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(seriesList, key = { it.exerciseId }) { series ->
                        val active = series.exerciseId == selectedSeries?.exerciseId
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) HydrationCyan.copy(alpha = 0.18f) else SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) HydrationCyan else BorderSubtle),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(50))
                                .clickable { onSelectExercise(series.exerciseId) }
                                .testTag("curve_chip_${series.exerciseId}")
                        ) {
                            Text(
                                text = series.exerciseNameAr.substringBefore("(").trim(),
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) HydrationCyan else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                if (selectedSeries != null) {
                    val values = selectedSeries.points.map { if (show1Rm) it.est1RmKg else it.maxWeightKg }
                    val latestVal = values.lastOrNull() ?: 0.0
                    val firstVal = values.firstOrNull() ?: 0.0
                    val gain = latestVal - firstVal

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = selectedSeries.exerciseNameAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "${FitnessAnalyticsEngine.formatKg(latestVal)} كجم" +
                                if (values.size >= 2 && gain > 0.0) " (+${FitnessAnalyticsEngine.formatKg(gain)})" else "",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (gain > 0.0) SuccessMint else HydrationCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    val lineColor = HydrationCyan
                    val gridColor = BorderSubtle.copy(alpha = 0.6f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(145.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(SurfaceElevated.copy(alpha = 0.55f))
                            .padding(horizontal = 14.dp, vertical = 14.dp)
                    ) {
                        val minV = (values.minOrNull() ?: 0.0).let { (it * 0.90) }
                        val maxV = (values.maxOrNull() ?: 10.0).let { if (it <= minV) minV + 10.0 else it * 1.08 }
                        val span = (maxV - minV).coerceAtLeast(1.0)

                        // Subtle horizontal gridlines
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
                            val linePath = Path().apply {
                                moveTo(coords.first().x, coords.first().y)
                                for (i in 1 until coords.size) {
                                    lineTo(coords[i].x, coords[i].y)
                                }
                            }
                            val fillPath = Path().apply {
                                addPath(linePath)
                                lineTo(coords.last().x, size.height)
                                lineTo(coords.first().x, size.height)
                                close()
                            }
                            drawPath(
                                path = fillPath,
                                brush = Brush.verticalGradient(
                                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                                )
                            )
                            drawPath(
                                path = linePath,
                                color = lineColor,
                                style = Stroke(width = 4f, cap = StrokeCap.Round)
                            )
                        }
                        coords.forEachIndexed { idx, c ->
                            drawCircle(
                                color = Color.White,
                                radius = if (idx == coords.lastIndex) 7f else 5f,
                                center = c
                            )
                            drawCircle(
                                color = lineColor,
                                radius = if (idx == coords.lastIndex) 5f else 3.5f,
                                center = c
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = selectedSeries.points.first().dateIso,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                        Text(
                            text = "${selectedSeries.points.size} جلسة مسجّلة",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = selectedSeries.points.last().dateIso,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricModeChip(label: String, active: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = if (active) HydrationCyan else SurfaceElevated,
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (active) Color(0xFF061124) else TextSecondary,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun PersonalRecordRowCard(pr: PersonalRecord) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, EnergyAmber.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(EnergyAmber.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.EmojiEvents,
                    contentDescription = "رقم قياسي",
                    tint = EnergyAmber,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pr.exerciseNameAr,
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "${pr.muscleGroupAr} • 1RM تقديري ${FitnessAnalyticsEngine.formatKg(pr.est1RmKg)} كجم • ${pr.achievedDateIso}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${FitnessAnalyticsEngine.formatKg(pr.maxWeightKg)} كجم",
                    style = MaterialTheme.typography.titleMedium,
                    color = EnergyAmber,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "× ${pr.bestRepsAtMax} عدّة",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
            }
        }
    }
}
