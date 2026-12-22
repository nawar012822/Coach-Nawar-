package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

// === Clean Minimal Neutral Studio Palette ===
val ArtBgTop = Color(0xFF10141C)
val ArtBgBottom = Color(0xFF181E2A)
val ArtGridColor = Color(0xFF222A39)
val ArtFloorLine = Color(0xFF333E52)

val ArtSteelFrame = Color(0xFF475569)
val ArtSteelHighlight = Color(0xFF64748B)
val ArtSteelDark = Color(0xFF262F3F)
val ArtPadLeather = Color(0xFF222834)
val ArtPadBorder = Color(0xFF3B4659)

val ArtBodyFill = Color(0xFF333E50)
val ArtBodyHighlight = Color(0xFF4B5970)
val ArtBodyOutline = Color(0xFF94A3B8)
val ArtHeadFill = Color(0xFF283142)
val ArtShoeColor = Color(0xFF1E2532)

fun lerpF(a: Float, b: Float, t: Float): Float = a + (b - a) * t

fun lerpPt(a: Offset, b: Offset, t: Float): Offset = Offset(lerpF(a.x, b.x, t), lerpF(a.y, b.y, t))

fun DrawScope.drawStudioBackdrop(showGrid: Boolean = true) {
    drawRect(
        brush = Brush.verticalGradient(listOf(ArtBgTop, ArtBgBottom))
    )
    // Subtle overhead studio spotlight cone
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(Color(0x1C5B9BFF), Color.Transparent),
            center = Offset(size.width * 0.5f, size.height * 0.25f),
            radius = size.width * 0.55f
        ),
        radius = size.width * 0.55f,
        center = Offset(size.width * 0.5f, size.height * 0.25f)
    )
    if (showGrid) {
        val step = 28.dp.toPx()
        var x = step
        while (x < size.width) {
            drawLine(ArtGridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1f)
            x += step
        }
        var y = step
        while (y < size.height) {
            drawLine(ArtGridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
            y += step
        }
    }
    // Clean studio floor
    val floorY = size.height * 0.87f
    drawLine(
        color = ArtFloorLine,
        start = Offset(size.width * 0.05f, floorY),
        end = Offset(size.width * 0.95f, floorY),
        strokeWidth = 3.5f,
        cap = StrokeCap.Round
    )
}

/**
 * Draws a tapered, shaded muscular limb between [a] (proximal, thicker) and [b] (distal, slimmer).
 * If [muscleGlow] > 0f, overlays a glowing neon muscle belly along the limb.
 */
fun DrawScope.drawMuscularLimb(
    a: Offset,
    b: Offset,
    startWidth: Float,
    endWidth: Float,
    accent: Color,
    isActive: Boolean = false,
    glowIntensity: Float = 0f,
    baseColor: Color = ArtBodyFill,
    outlineColor: Color = ArtBodyOutline
) {
    val dx = b.x - a.x
    val dy = b.y - a.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = -dy / len
    val ny = dx / len
    val sR = startWidth * 0.5f
    val eR = endWidth * 0.5f

    // Mid muscle belly bulge
    val midX = (a.x + b.x) * 0.5f
    val midY = (a.y + b.y) * 0.5f
    val mR = ((sR + eR) * 0.5f) * 1.18f

    val path = Path().apply {
        moveTo(a.x + nx * sR, a.y + ny * sR)
        quadraticTo(midX + nx * mR, midY + ny * mR, b.x + nx * eR, b.y + ny * eR)
        lineTo(b.x - nx * eR, b.y - ny * eR)
        quadraticTo(midX - nx * mR, midY - ny * mR, a.x - nx * sR, a.y - ny * sR)
        close()
    }

    // Soft ambient neon bloom when muscle is active
    if (isActive && glowIntensity > 0f) {
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(accent.copy(alpha = 0.25f + 0.35f * glowIntensity), Color.Transparent),
                center = Offset(midX, midY),
                radius = len * 0.65f
            ),
            radius = len * 0.65f,
            center = Offset(midX, midY)
        )
    }

    val fillBrush = if (isActive) {
        Brush.linearGradient(
            colors = listOf(
                accent.copy(alpha = 0.55f + 0.35f * glowIntensity),
                accent.copy(alpha = 0.85f),
                accent.copy(alpha = 0.45f)
            ),
            start = a,
            end = b
        )
    } else {
        Brush.linearGradient(
            colors = listOf(ArtBodyHighlight, baseColor, ArtSteelDark),
            start = Offset(midX - nx * mR, midY - ny * mR),
            end = Offset(midX + nx * mR, midY + ny * mR)
        )
    }

    drawPath(path, brush = fillBrush)
    drawPath(
        path,
        color = if (isActive) accent else outlineColor,
        style = Stroke(width = if (isActive) 2.2f else 1.8f, join = StrokeJoin.Round)
    )
    drawCircle(color = if (isActive) accent.copy(alpha = 0.7f) else baseColor, radius = sR * 0.9f, center = a)
    drawCircle(color = if (isActive) accent.copy(alpha = 0.5f) else baseColor, radius = eR * 0.9f, center = b)
}

/** Draws a shaded athletic torso side-view with optional chest/back/core highlight */
fun DrawScope.drawTorsoSide(
    hip: Offset,
    shoulder: Offset,
    accent: Color,
    highlightChest: Boolean = false,
    highlightBack: Boolean = false,
    highlightCore: Boolean = false,
    glow: Float = 0.5f,
    facingRight: Boolean = true
) {
    val dir = if (facingRight) 1f else -1f
    val dx = shoulder.x - hip.x
    val dy = shoulder.y - hip.y
    val len = hypot(dx, dy).coerceAtLeast(1f)
    val nx = (-dy / len) * dir
    val ny = (dx / len) * dir

    val hipHalf = 13f
    val chestFront = 18f
    val backRear = 14f

    val path = Path().apply {
        moveTo(hip.x - nx * hipHalf, hip.y - ny * hipHalf)
        quadraticTo(
            lerpF(hip.x, shoulder.x, 0.5f) - nx * backRear,
            lerpF(hip.y, shoulder.y, 0.5f) - ny * backRear,
            shoulder.x - nx * 13f,
            shoulder.y - ny * 13f
        )
        lineTo(shoulder.x + nx * 14f, shoulder.y + ny * 14f)
        quadraticTo(
            lerpF(hip.x, shoulder.x, 0.72f) + nx * chestFront,
            lerpF(hip.y, shoulder.y, 0.72f) + ny * chestFront,
            hip.x + nx * hipHalf,
            hip.y + ny * hipHalf
        )
        close()
    }

    drawPath(
        path,
        brush = Brush.linearGradient(
            listOf(ArtBodyHighlight, ArtBodyFill, ArtSteelDark),
            start = shoulder,
            end = hip
        )
    )
    drawPath(path, color = ArtBodyOutline, style = Stroke(width = 2f, join = StrokeJoin.Round))

    if (highlightChest) {
        val c = Offset(
            lerpF(hip.x, shoulder.x, 0.74f) + nx * 10f,
            lerpF(hip.y, shoulder.y, 0.74f) + ny * 10f
        )
        drawGlowEllipse(c, 16f, 20f, accent, glow)
    }
    if (highlightBack) {
        val c = Offset(
            lerpF(hip.x, shoulder.x, 0.62f) - nx * 8f,
            lerpF(hip.y, shoulder.y, 0.62f) - ny * 8f
        )
        drawGlowEllipse(c, 15f, 26f, accent, glow)
    }
    if (highlightCore) {
        val c = Offset(
            lerpF(hip.x, shoulder.x, 0.36f) + nx * 7f,
            lerpF(hip.y, shoulder.y, 0.36f) + ny * 7f
        )
        drawGlowEllipse(c, 13f, 22f, accent, glow)
    }
}

/** Draws a shaded athletic torso front/rear view with optional pecs/lats/delts highlight */
fun DrawScope.drawTorsoFront(
    hipCenter: Offset,
    shoulderCenter: Offset,
    shoulderHalfW: Float = 26f,
    waistHalfW: Float = 16f,
    accent: Color,
    highlightChest: Boolean = false,
    highlightLats: Boolean = false,
    highlightShoulders: Boolean = false,
    glow: Float = 0.5f
) {
    val path = Path().apply {
        moveTo(hipCenter.x - waistHalfW, hipCenter.y)
        quadraticTo(
            lerpF(hipCenter.x - waistHalfW, shoulderCenter.x - shoulderHalfW, 0.55f),
            lerpF(hipCenter.y, shoulderCenter.y, 0.55f),
            shoulderCenter.x - shoulderHalfW,
            shoulderCenter.y
        )
        lineTo(shoulderCenter.x + shoulderHalfW, shoulderCenter.y)
        quadraticTo(
            lerpF(hipCenter.x + waistHalfW, shoulderCenter.x + shoulderHalfW, 0.55f),
            lerpF(hipCenter.y, shoulderCenter.y, 0.55f),
            hipCenter.x + waistHalfW,
            hipCenter.y
        )
        close()
    }
    drawPath(
        path,
        brush = Brush.verticalGradient(listOf(ArtBodyHighlight, ArtBodyFill, ArtSteelDark))
    )
    drawPath(path, color = ArtBodyOutline, style = Stroke(width = 2f, join = StrokeJoin.Round))

    if (highlightChest) {
        drawGlowEllipse(Offset(shoulderCenter.x - 11f, shoulderCenter.y + 13f), 11f, 9f, accent, glow)
        drawGlowEllipse(Offset(shoulderCenter.x + 11f, shoulderCenter.y + 13f), 11f, 9f, accent, glow)
    }
    if (highlightLats) {
        drawGlowEllipse(Offset(shoulderCenter.x - 14f, lerpF(shoulderCenter.y, hipCenter.y, 0.42f)), 11f, 20f, accent, glow)
        drawGlowEllipse(Offset(shoulderCenter.x + 14f, lerpF(shoulderCenter.y, hipCenter.y, 0.42f)), 11f, 20f, accent, glow)
    }
    if (highlightShoulders) {
        drawGlowEllipse(Offset(shoulderCenter.x - shoulderHalfW, shoulderCenter.y + 2f), 11f, 10f, accent, glow)
        drawGlowEllipse(Offset(shoulderCenter.x + shoulderHalfW, shoulderCenter.y + 2f), 11f, 10f, accent, glow)
    }
}

fun DrawScope.drawGlowEllipse(center: Offset, rx: Float, ry: Float, accent: Color, intensity: Float) {
    val bloomR = maxOf(rx, ry) * 2.1f
    drawCircle(
        brush = Brush.radialGradient(
            listOf(accent.copy(alpha = 0.25f + 0.40f * intensity), Color.Transparent),
            center = center,
            radius = bloomR
        ),
        radius = bloomR,
        center = center
    )
    drawOval(
        color = accent.copy(alpha = 0.65f + 0.35f * intensity),
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f)
    )
    drawOval(
        color = accent,
        topLeft = Offset(center.x - rx, center.y - ry),
        size = Size(rx * 2f, ry * 2f),
        style = Stroke(width = 1.5f)
    )
}

fun DrawScope.drawAthleticHead(center: Offset, radius: Float = 13f) {
    drawCircle(color = ArtHeadFill, radius = radius, center = center)
    drawCircle(color = ArtBodyOutline, radius = radius, center = center, style = Stroke(width = 2.2f))
}

fun DrawScope.drawShoe(ankle: Offset, facingRight: Boolean = true) {
    val dir = if (facingRight) 1f else -1f
    val path = Path().apply {
        moveTo(ankle.x - 6f * dir, ankle.y - 4f)
        lineTo(ankle.x + 16f * dir, ankle.y + 5f)
        lineTo(ankle.x + 16f * dir, ankle.y + 9f)
        lineTo(ankle.x - 8f * dir, ankle.y + 9f)
        close()
    }
    drawPath(path, color = ArtShoeColor)
    drawPath(path, color = ArtBodyOutline, style = Stroke(width = 1.6f, join = StrokeJoin.Round))
}

/** Realistic gym machine steel frame tube with highlight edge */
fun DrawScope.drawSteelTube(a: Offset, b: Offset, width: Float = 12f) {
    drawLine(ArtSteelDark, a, b, strokeWidth = width + 2f, cap = StrokeCap.Round)
    drawLine(ArtSteelFrame, a, b, strokeWidth = width, cap = StrokeCap.Round)
    drawLine(ArtSteelHighlight.copy(alpha = 0.45f), a, b, strokeWidth = width * 0.32f, cap = StrokeCap.Round)
}

/** Leather padded bench or backrest */
fun DrawScope.drawLeatherPad(a: Offset, b: Offset, thickness: Float = 15f) {
    drawLine(ArtPadBorder, a, b, strokeWidth = thickness + 3f, cap = StrokeCap.Round)
    drawLine(ArtPadLeather, a, b, strokeWidth = thickness, cap = StrokeCap.Round)
}

/** Detailed moving weight stack column with selector pin */
fun DrawScope.drawWeightStack(
    xLeft: Float,
    topY: Float,
    bottomY: Float,
    plateWidth: Float = 32f,
    liftFraction: Float,
    accent: Color
) {
    // Frame housing
    drawRoundRect(
        color = ArtSteelDark,
        topLeft = Offset(xLeft - 5f, topY - 8f),
        size = Size(plateWidth + 10f, bottomY - topY + 12f),
        cornerRadius = CornerRadius(6f, 6f)
    )
    drawRoundRect(
        color = ArtSteelFrame,
        topLeft = Offset(xLeft - 5f, topY - 8f),
        size = Size(plateWidth + 10f, bottomY - topY + 12f),
        cornerRadius = CornerRadius(6f, 6f),
        style = Stroke(width = 2.5f)
    )
    // Stacked base plates
    val totalPlates = 7
    val liftedPlates = 4
    val plateH = 6.5f
    val gap = 2.5f
    val liftPx = liftFraction * (bottomY - topY - totalPlates * (plateH + gap) - 8f).coerceAtLeast(18f)

    for (i in 0 until totalPlates) {
        val isLifted = i >= (totalPlates - liftedPlates)
        val y = bottomY - (i + 1) * (plateH + gap) - if (isLifted) liftPx else 0f
        drawRoundRect(
            color = if (isLifted) accent.copy(alpha = 0.72f) else ArtSteelFrame,
            topLeft = Offset(xLeft, y),
            size = Size(plateWidth, plateH),
            cornerRadius = CornerRadius(2f, 2f)
        )
    }
    // Guide rod
    val rodX = xLeft + plateWidth * 0.5f
    drawLine(ArtSteelHighlight.copy(alpha = 0.5f), Offset(rodX, topY), Offset(rodX, bottomY), 2f)
}

fun DrawScope.drawPulleyWheel(center: Offset, radius: Float = 8f, accent: Color) {
    drawCircle(ArtSteelDark, radius, center)
    drawCircle(ArtSteelHighlight, radius, center, style = Stroke(width = 2.2f))
    drawCircle(accent, 3f, center)
}

fun DrawScope.drawCable(points: List<Offset>, accent: Color) {
    if (points.size < 2) return
    val p = Path().apply {
        moveTo(points.first().x, points.first().y)
        for (i in 1 until points.size) lineTo(points[i].x, points[i].y)
    }
    drawPath(p, color = accent.copy(alpha = 0.85f), style = Stroke(width = 2.8f, join = StrokeJoin.Round))
}

fun DrawScope.drawChromeDumbbell(center: Offset, sizeScale: Float = 1f, accent: Color) {
    val w = 24f * sizeScale
    val h = 16f * sizeScale
    // Outer plates
    drawRoundRect(ArtSteelDark, Offset(center.x - w * 0.5f, center.y - h * 0.5f), Size(w * 0.28f, h), CornerRadius(3f, 3f))
    drawRoundRect(ArtSteelDark, Offset(center.x + w * 0.22f, center.y - h * 0.5f), Size(w * 0.28f, h), CornerRadius(3f, 3f))
    drawRoundRect(accent, Offset(center.x - w * 0.5f, center.y - h * 0.5f), Size(w * 0.28f, h), CornerRadius(3f, 3f), style = Stroke(1.8f))
    drawRoundRect(accent, Offset(center.x + w * 0.22f, center.y - h * 0.5f), Size(w * 0.28f, h), CornerRadius(3f, 3f), style = Stroke(1.8f))
    // Bar
    drawLine(ArtBodyOutline, Offset(center.x - w * 0.22f, center.y), Offset(center.x + w * 0.22f, center.y), 4.5f * sizeScale, cap = StrokeCap.Round)
}

fun DrawScope.drawBarbellPlate(center: Offset, radius: Float = 16f, accent: Color) {
    drawCircle(ArtSteelDark, radius, center)
    drawCircle(accent.copy(alpha = 0.8f), radius, center, style = Stroke(width = 2.5f))
    drawCircle(ArtSteelHighlight, radius * 0.35f, center)
}

fun DrawScope.drawTrajectoryGuide(start: Offset, end: Offset, accent: Color) {
    drawLine(
        color = accent.copy(alpha = 0.45f),
        start = start,
        end = end,
        strokeWidth = 2.5f,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(7f, 7f)),
        cap = StrokeCap.Round
    )
    // Arrowhead
    val angle = atan2((end.y - start.y).toDouble(), (end.x - start.x).toDouble())
    val arrowLen = 9f
    val p1 = Offset(
        end.x - (arrowLen * cos(angle - 0.5)).toFloat(),
        end.y - (arrowLen * sin(angle - 0.5)).toFloat()
    )
    val p2 = Offset(
        end.x - (arrowLen * cos(angle + 0.5)).toFloat(),
        end.y - (arrowLen * sin(angle + 0.5)).toFloat()
    )
    drawLine(accent, end, p1, 2.5f, cap = StrokeCap.Round)
    drawLine(accent, end, p2, 2.5f, cap = StrokeCap.Round)
}
