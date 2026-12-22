package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.HourglassBottom
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.MuscleGroupKey
import com.example.data.model.MuscleRecoveryState
import com.example.data.model.RecoveryStatus
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.DarkSurfaceStatic
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.hypot

/** Exact anatomical muscle overlay anchor point on the 3:4 real human anatomy illustrations. */
private data class MuscleAnchor(
    val key: MuscleGroupKey,
    val nx: Float,
    val ny: Float,
    val radiusFracX: Float,
    val radiusFracY: Float
)

private val frontAnchors = listOf(
    MuscleAnchor(MuscleGroupKey.SHOULDERS, 0.345f, 0.215f, 0.068f, 0.050f),
    MuscleAnchor(MuscleGroupKey.SHOULDERS, 0.655f, 0.215f, 0.068f, 0.050f),
    MuscleAnchor(MuscleGroupKey.CHEST, 0.440f, 0.242f, 0.072f, 0.048f),
    MuscleAnchor(MuscleGroupKey.CHEST, 0.560f, 0.242f, 0.072f, 0.048f),
    MuscleAnchor(MuscleGroupKey.BICEPS, 0.320f, 0.312f, 0.048f, 0.060f),
    MuscleAnchor(MuscleGroupKey.BICEPS, 0.680f, 0.312f, 0.048f, 0.060f),
    MuscleAnchor(MuscleGroupKey.ABS, 0.500f, 0.352f, 0.070f, 0.085f),
    MuscleAnchor(MuscleGroupKey.QUADS, 0.432f, 0.565f, 0.068f, 0.110f),
    MuscleAnchor(MuscleGroupKey.QUADS, 0.568f, 0.565f, 0.068f, 0.110f)
)

private val backAnchors = listOf(
    MuscleAnchor(MuscleGroupKey.SHOULDERS, 0.350f, 0.218f, 0.066f, 0.050f),
    MuscleAnchor(MuscleGroupKey.SHOULDERS, 0.650f, 0.218f, 0.066f, 0.050f),
    MuscleAnchor(MuscleGroupKey.BACK, 0.440f, 0.268f, 0.082f, 0.082f),
    MuscleAnchor(MuscleGroupKey.BACK, 0.560f, 0.268f, 0.082f, 0.082f),
    MuscleAnchor(MuscleGroupKey.LOWER_BACK, 0.500f, 0.382f, 0.075f, 0.055f),
    MuscleAnchor(MuscleGroupKey.TRICEPS, 0.326f, 0.305f, 0.050f, 0.060f),
    MuscleAnchor(MuscleGroupKey.TRICEPS, 0.674f, 0.305f, 0.050f, 0.060f),
    MuscleAnchor(MuscleGroupKey.HAMSTRINGS, 0.435f, 0.565f, 0.064f, 0.095f),
    MuscleAnchor(MuscleGroupKey.HAMSTRINGS, 0.565f, 0.565f, 0.064f, 0.095f),
    MuscleAnchor(MuscleGroupKey.CALVES, 0.436f, 0.755f, 0.050f, 0.072f),
    MuscleAnchor(MuscleGroupKey.CALVES, 0.564f, 0.755f, 0.050f, 0.072f)
)

private fun MuscleGroupKey.isFrontMuscle(): Boolean =
    this in setOf(
        MuscleGroupKey.CHEST,
        MuscleGroupKey.SHOULDERS,
        MuscleGroupKey.BICEPS,
        MuscleGroupKey.ABS,
        MuscleGroupKey.QUADS
    )

/**
 * Realistic anatomical Front & Back Muscle Recovery Heatmap powered by detailed medical-grade
 * human musculature illustrations with soft translucent heat-glow overlays and tap selection.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MuscleRecoveryHeatmapCard(
    recoveryStates: List<MuscleRecoveryState>,
    modifier: Modifier = Modifier
) {
    val byKey = remember(recoveryStates) { recoveryStates.associateBy { it.key } }
    var selectedKey by remember { mutableStateOf(MuscleGroupKey.CHEST) }
    // 0 = Both side-by-side, 1 = Zoomed Front, 2 = Zoomed Back
    var viewMode by remember { mutableIntStateOf(0) }
    val selectedState = byKey[selectedKey] ?: recoveryStates.firstOrNull()

    val pulseTransition = rememberInfiniteTransition(label = "muscle_pulse")
    val pulse by pulseTransition.animateFloat(
        initialValue = 0.75f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(950), RepeatMode.Reverse),
        label = "pulse_alpha"
    )

    val avgReadiness = remember(recoveryStates) {
        if (recoveryStates.isEmpty()) 100
        else recoveryStates.sumOf { it.readinessPercent } / recoveryStates.size
    }

    SectionCard(
        modifier = modifier,
        borderColor = BorderSubtle
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(NeonLime.copy(alpha = 0.14f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccessibilityNew,
                            contentDescription = null,
                            tint = NeonLime,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "خريطة عضلات الجسم",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "اضغط على أي عضلة على الجسم لمعرفة جاهزيتها",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }
                val overallColor = when {
                    avgReadiness >= 80 -> RecoveryStatus.FRESH.color
                    avgReadiness >= 50 -> RecoveryStatus.RECOVERING.color
                    else -> RecoveryStatus.FATIGUED.color
                }
                Surface(
                    shape = RoundedCornerShape(50),
                    color = overallColor.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, overallColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "جاهزية $avgReadiness%",
                        style = MaterialTheme.typography.labelSmall,
                        color = overallColor,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // View Mode Segmented Switch (Both / Front / Back)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(SurfaceElevated)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                listOf(0 to "الأمام والخلف", 1 to "تكبير الأمام", 2 to "تكبير الخلف").forEach { (mode, title) ->
                    val active = viewMode == mode
                    Surface(
                        shape = RoundedCornerShape(9.dp),
                        color = if (active) NeonLime else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .clickable { viewMode = mode }
                            .testTag("anatomy_view_mode_$mode")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) OnNeonLime else TextSecondary,
                                fontWeight = if (active) FontWeight.ExtraBold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // Legend Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                LegendDot(RecoveryStatus.FRESH.labelAr, RecoveryStatus.FRESH.color)
                LegendDot(RecoveryStatus.RECOVERING.labelAr, RecoveryStatus.RECOVERING.color)
                LegendDot(RecoveryStatus.FATIGUED.labelAr, RecoveryStatus.FATIGUED.color)
            }

            // Realistic Anatomical Human Body Viewport (seamless dark slate background)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(DarkSurfaceStatic)
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                when (viewMode) {
                    1 -> AnatomyFigurePane(
                        label = "العضلات الأمامية",
                        drawableRes = R.drawable.img_anatomy_front_1797850506696,
                        anchors = frontAnchors,
                        statesByKey = byKey,
                        selectedKey = selectedKey,
                        pulse = pulse,
                        onSelect = { selectedKey = it },
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .fillMaxWidth()
                    )
                    2 -> AnatomyFigurePane(
                        label = "العضلات الخلفية",
                        drawableRes = R.drawable.img_anatomy_back_1797850505826,
                        anchors = backAnchors,
                        statesByKey = byKey,
                        selectedKey = selectedKey,
                        pulse = pulse,
                        onSelect = { selectedKey = it },
                        modifier = Modifier
                            .widthIn(max = 320.dp)
                            .fillMaxWidth()
                    )
                    else -> Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AnatomyFigurePane(
                            label = "الأمام",
                            drawableRes = R.drawable.img_anatomy_front_1797850506696,
                            anchors = frontAnchors,
                            statesByKey = byKey,
                            selectedKey = selectedKey,
                            pulse = pulse,
                            onSelect = { selectedKey = it },
                            modifier = Modifier.weight(1f)
                        )
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(220.dp)
                                .background(Color.White.copy(alpha = 0.08f))
                        )
                        AnatomyFigurePane(
                            label = "الخلف",
                            drawableRes = R.drawable.img_anatomy_back_1797850505826,
                            anchors = backAnchors,
                            statesByKey = byKey,
                            selectedKey = selectedKey,
                            pulse = pulse,
                            onSelect = { selectedKey = it },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // Interactive Muscle Chip Selector (ensures 48dp accessible hit targets too)
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                recoveryStates.forEach { state ->
                    val active = state.key == selectedKey
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (active) state.status.color.copy(alpha = 0.22f) else SurfaceElevated,
                        border = BorderStroke(
                            width = if (active) 1.5.dp else 1.dp,
                            color = if (active) state.status.color else BorderSubtle
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(50))
                            .clickable {
                                selectedKey = state.key
                                if (viewMode == 1 && !state.key.isFrontMuscle()) viewMode = 2
                                if (viewMode == 2 && state.key.isFrontMuscle() && state.key != MuscleGroupKey.SHOULDERS) viewMode = 1
                            }
                            .testTag("recovery_chip_${state.key.name.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(state.status.color)
                            )
                            Text(
                                text = "${state.key.labelAr} ${state.readinessPercent}%",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) TextPrimary else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            // Selected Muscle Detail Card
            if (selectedState != null) {
                AnimatedContent(targetState = selectedState, label = "muscle_detail") { st ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = st.status.color.copy(alpha = 0.11f),
                        border = BorderStroke(1.dp, st.status.color.copy(alpha = 0.44f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(st.status.color.copy(alpha = 0.20f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${st.readinessPercent}%",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = st.status.color,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = st.key.labelAr,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "• ${st.status.labelAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = st.status.color,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = st.adviceAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                                val lastInfo = when (st.daysSinceLastTrained) {
                                    null -> "لم يُسجل تمرين بعد"
                                    0 -> "آخر تمرين: اليوم (${st.setsLastSession} مجموعات)"
                                    1 -> "آخر تمرين: أمس (${st.setsLastSession} مجموعات)"
                                    else -> "آخر تمرين: منذ ${st.daysSinceLastTrained} أيام (${st.setsLastSession} مجموعات)"
                                }
                                Text(
                                    text = lastInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextMuted
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(label: String, color: Color) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
private fun AnatomyFigurePane(
    label: String,
    drawableRes: Int,
    anchors: List<MuscleAnchor>,
    statesByKey: Map<MuscleGroupKey, MuscleRecoveryState>,
    selectedKey: MuscleGroupKey,
    pulse: Float,
    onSelect: (MuscleGroupKey) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFFCBD5E1),
            fontWeight = FontWeight.Bold
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(14.dp))
                .pointerInput(anchors) {
                    detectTapGestures { offset ->
                        val nx = (offset.x / size.width).coerceIn(0f, 1f)
                        val ny = (offset.y / size.height).coerceIn(0f, 1f)
                        val hit = findNearestAnchor(nx, ny, anchors)
                        if (hit != null) onSelect(hit.key)
                    }
                }
        ) {
            // High-detail realistic anatomical musculature illustration
            Image(
                painter = painterResource(id = drawableRes),
                contentDescription = label,
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )

            // Translucent heat-glow overlay mapped onto the real muscle fibers
            Canvas(modifier = Modifier.fillMaxSize()) {
                anchors.forEach { anchor ->
                    val state = statesByKey[anchor.key]
                    val color = state?.status?.color ?: RecoveryStatus.FRESH.color
                    val isSelected = anchor.key == selectedKey
                    drawMuscleHeatGlow(
                        anchor = anchor,
                        color = color,
                        isSelected = isSelected,
                        pulse = pulse
                    )
                }
            }
        }
    }
}

private fun DrawScope.drawMuscleHeatGlow(
    anchor: MuscleAnchor,
    color: Color,
    isSelected: Boolean,
    pulse: Float
) {
    val cx = size.width * anchor.nx
    val cy = size.height * anchor.ny
    val r = maxOf(size.width * anchor.radiusFracX, size.height * anchor.radiusFracY) * 1.15f
    val peakAlpha = when {
        isSelected -> 0.52f * pulse
        else -> 0.24f
    }

    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                color.copy(alpha = peakAlpha),
                color.copy(alpha = peakAlpha * 0.45f),
                Color.Transparent
            ),
            center = Offset(cx, cy),
            radius = r
        ),
        radius = r,
        center = Offset(cx, cy),
        blendMode = BlendMode.Screen
    )

    // Focus dot + subtle glowing ring for selected muscle
    val dotRadius = if (isSelected) 5.dp.toPx() else 2.5.dp.toPx()
    if (isSelected) {
        drawCircle(
            color = color.copy(alpha = 0.85f * pulse),
            radius = (11.dp.toPx()) * (0.9f + 0.14f * pulse),
            center = Offset(cx, cy),
            style = Stroke(width = 2.dp.toPx())
        )
        drawCircle(
            color = Color.White,
            radius = dotRadius,
            center = Offset(cx, cy)
        )
    } else {
        drawCircle(
            color = color.copy(alpha = 0.78f),
            radius = dotRadius,
            center = Offset(cx, cy)
        )
    }
}

private fun findNearestAnchor(
    nx: Float,
    ny: Float,
    anchors: List<MuscleAnchor>
): MuscleAnchor? {
    var best: MuscleAnchor? = null
    var bestDist = Float.MAX_VALUE
    for (a in anchors) {
        val dx = (nx - a.nx) / (a.radiusFracX * 1.65f)
        val dy = (ny - a.ny) / (a.radiusFracY * 1.65f)
        val dist = hypot(dx.toDouble(), dy.toDouble()).toFloat()
        if (dist <= 1.25f && dist < bestDist) {
            bestDist = dist
            best = a
        }
    }
    return best
}

/**
 * Compact readiness preview card displayed on HomeScreen linking straight to the Progress tab.
 */
@Composable
fun HomeRecoveryPreviewCard(
    overallPercent: Int,
    readyMuscles: List<String>,
    fatiguedCount: Int,
    onOpenProgressTab: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = when {
        overallPercent >= 80 -> RecoveryStatus.FRESH.color
        overallPercent >= 50 -> RecoveryStatus.RECOVERING.color
        else -> RecoveryStatus.FATIGUED.color
    }

    SectionCard(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onOpenProgressTab() }
            .testTag("home_recovery_preview_card"),
        borderColor = accent.copy(alpha = 0.34f)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Mini real human anatomy thumbnail preview!
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(DarkSurfaceStatic),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_anatomy_front_1797850506696),
                    contentDescription = "خريطة عضلات الجسم",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, DarkSurfaceStatic.copy(alpha = 0.85f))
                            )
                        )
                )
                Text(
                    text = "$overallPercent%",
                    style = MaterialTheme.typography.labelSmall,
                    color = accent,
                    fontWeight = FontWeight.ExtraBold,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 3.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = when {
                            overallPercent >= 80 -> Icons.Default.CheckCircle
                            overallPercent >= 50 -> Icons.Default.HourglassBottom
                            else -> Icons.Default.LocalFireDepartment
                        },
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "خريطة استشفاء العضلات",
                        style = MaterialTheme.typography.titleSmall,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                val summary = if (readyMuscles.isNotEmpty()) {
                    "جاهزة للتمرين: ${readyMuscles.take(3).joinToString(" • ")}"
                } else {
                    "جسمك قيد الاستشفاء — افتح الخريطة للتفاصيل"
                }
                Text(
                    text = summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (fatiguedCount > 0) {
                    Text(
                        text = "$fatiguedCount عضلة مُجهدة اليوم • اضغط لعرض الخريطة الحقيقية",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Spacer(Modifier.width(2.dp))
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "فتح شاشة التقدم والاستشفاء",
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}
