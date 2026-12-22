package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// === DISTINCT EXERCISE & STRETCH ANIMATIONS (zero reused lookalikes) ===

internal fun DrawScope.sceneDeclineChestPress(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawWeightStack(xLeft = 44f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    drawSteelTube(Offset(68f, 44f), Offset(68f, floor), 12f)
    drawLeatherPad(Offset(118f, 174f), Offset(184f, 182f), 14f)
    drawLeatherPad(Offset(102f, 118f), Offset(126f, 174f), 14f)

    val hip = Offset(146f, 168f); val sh = Offset(120f, 118f)
    drawMuscularLimb(hip, Offset(198f, 174f), 19f, 14f, accent)
    drawMuscularLimb(Offset(198f, 174f), Offset(208f, floor - 10f), 13f, 9f, accent)
    drawShoe(Offset(208f, floor - 10f))
    drawTorsoSide(hip, sh, accent, highlightChest = true, glow = t)
    drawAthleticHead(Offset(sh.x - 4f, sh.y - 24f))

    val hand = lerpPt(Offset(sh.x + 22f, sh.y + 8f), Offset(sh.x + 92f, sh.y + 42f), t)
    val elbow = lerpPt(Offset(sh.x + 6f, sh.y + 28f), Offset(sh.x + 52f, sh.y + 32f), t)
    drawSteelTube(Offset(116f, 64f), hand, 8f)
    if (guides) drawTrajectoryGuide(Offset(sh.x + 26f, sh.y + 18f), Offset(sh.x + 94f, sh.y + 52f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawCircle(accent, 6.5f, hand)
}

internal fun DrawScope.sceneInclineDbFly(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(114f, 166f), Offset(114f, floor), 10f)
    drawSteelTube(Offset(214f, 186f), Offset(214f, floor), 10f)
    drawLeatherPad(Offset(102f, 112f), Offset(172f, 176f), 14f)
    drawLeatherPad(Offset(170f, 178f), Offset(228f, 178f), 14f)

    val sh = Offset(126f, 116f); val hip = Offset(176f, 166f)
    drawTorsoSide(hip, sh, accent, highlightChest = true, glow = t)
    drawAthleticHead(Offset(sh.x - 16f, sh.y - 16f), 12f)
    drawMuscularLimb(hip, Offset(232f, 168f), 19f, 13f, accent)
    drawMuscularLimb(Offset(232f, 168f), Offset(240f, floor - 10f), 13f, 9f, accent)
    drawShoe(Offset(240f, floor - 10f))

    val open = lerpF(72f, 12f, t)
    val hand = Offset(sh.x + open * 0.45f, sh.y - lerpF(18f, 76f, t))
    val elbow = Offset(sh.x + open * 0.65f, sh.y - lerpF(4f, 44f, t))
    if (guides) drawTrajectoryGuide(Offset(sh.x + 56f, sh.y - 22f), Offset(sh.x + 12f, sh.y - 78f), accent)
    drawMuscularLimb(sh, elbow, 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 10f, 8f, accent)
    drawChromeDumbbell(hand, 0.95f, accent)
}

internal fun DrawScope.sceneSmithInclinePress(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    // Vertical Smith rails
    drawSteelTube(Offset(152f, 22f), Offset(152f, floor), 8f)
    drawSteelTube(Offset(172f, 22f), Offset(172f, floor), 8f)
    drawLeatherPad(Offset(102f, 124f), Offset(164f, 178f), 14f)
    drawLeatherPad(Offset(162f, 180f), Offset(216f, 180f), 14f)

    val sh = Offset(126f, 126f); val hip = Offset(174f, 170f)
    drawTorsoSide(hip, sh, accent, highlightChest = true, glow = t)
    drawAthleticHead(Offset(sh.x - 16f, sh.y - 16f), 12f)
    drawMuscularLimb(hip, Offset(224f, 170f), 18f, 13f, accent)
    drawMuscularLimb(Offset(224f, 170f), Offset(234f, floor - 10f), 13f, 9f, accent)
    val barY = lerpF(108f, 48f, t)
    val hand = Offset(162f, barY)
    val elbow = lerpPt(Offset(136f, 138f), Offset(152f, 92f), t)
    if (guides) drawTrajectoryGuide(Offset(188f, 108f), Offset(188f, 48f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawBarbellPlate(hand, 18f, accent)
}

internal fun DrawScope.sceneArnoldPress(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawLeatherPad(Offset(cx, 104f), Offset(cx, 174f), 34f)
    drawAthleticHead(Offset(cx, 84f), 14f)
    drawTorsoFront(Offset(cx, 168f), Offset(cx, 108f), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 14f, 168f), Offset(cx - 28f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 14f, 168f), Offset(cx + 28f, floor - 10f), 16f, 10f, accent)

    // Starts in front of face, rotates out and presses up
    val lHand = lerpPt(Offset(cx - 18f, 92f), Offset(cx - 32f, 34f), t)
    val rHand = lerpPt(Offset(cx + 18f, 92f), Offset(cx + 32f, 34f), t)
    val lEl = lerpPt(Offset(cx - 26f, 126f), Offset(cx - 46f, 76f), t)
    val rEl = lerpPt(Offset(cx + 26f, 126f), Offset(cx + 46f, 76f), t)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 56f, 102f), Offset(cx - 56f, 40f), accent)
        drawTrajectoryGuide(Offset(cx + 56f, 102f), Offset(cx + 56f, 40f), accent)
    }
    drawMuscularLimb(Offset(cx - 26f, 110f), lEl, 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(lEl, lHand, 11f, 8f, accent)
    drawMuscularLimb(Offset(cx + 26f, 110f), rEl, 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(rEl, rHand, 11f, 8f, accent)
    drawChromeDumbbell(lHand, 0.95f, accent)
    drawChromeDumbbell(rHand, 0.95f, accent)
}

internal fun DrawScope.sceneUprightRow(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawPulleyWheel(Offset(cx, floor - 16f), 8f, accent)
    drawAthleticHead(Offset(cx, 60f), 14f)
    drawTorsoFront(Offset(cx, 152f), Offset(cx, 90f), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 12f, 152f), Offset(cx - 22f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 152f), Offset(cx + 22f, floor - 10f), 16f, 10f, accent)

    val barY = lerpF(158f, 94f, t)
    val elY = lerpF(126f, 76f, t)
    drawCable(listOf(Offset(cx, floor - 16f), Offset(cx, barY)), accent)
    drawSteelTube(Offset(cx - 32f, barY), Offset(cx + 32f, barY), 6f)
    drawMuscularLimb(Offset(cx - 26f, 92f), Offset(cx - 48f, elY), 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx - 48f, elY), Offset(cx - 16f, barY), 10f, 8f, accent)
    drawMuscularLimb(Offset(cx + 26f, 92f), Offset(cx + 48f, elY), 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx + 48f, elY), Offset(cx + 16f, barY), 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(cx + 70f, 152f), Offset(cx + 70f, 86f), accent)
}

internal fun DrawScope.sceneSkullCrusher(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val benchY = floor - 52f
    drawSteelTube(Offset(96f, benchY + 6f), Offset(96f, floor), 10f)
    drawSteelTube(Offset(214f, benchY + 6f), Offset(214f, floor), 10f)
    drawLeatherPad(Offset(76f, benchY), Offset(234f, benchY), 14f)

    val sh = Offset(118f, benchY - 14f); val hip = Offset(194f, benchY - 12f)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x - 24f, sh.y - 4f), 12f)
    drawMuscularLimb(hip, Offset(240f, benchY + 12f), 18f, 13f, accent)
    drawMuscularLimb(Offset(240f, benchY + 12f), Offset(248f, floor - 10f), 13f, 9f, accent)

    val elbow = Offset(sh.x - 4f, sh.y - 44f)
    val hand = lerpPt(Offset(sh.x - 42f, sh.y - 34f), Offset(sh.x + 2f, sh.y - 88f), t)
    if (guides) drawTrajectoryGuide(Offset(sh.x - 42f, sh.y - 44f), Offset(sh.x - 4f, sh.y - 88f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawBarbellPlate(hand, 13f, accent)
}

internal fun DrawScope.sceneTricepKickback(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(96f, 158f), Offset(228f, 158f), 14f)
    drawSteelTube(Offset(112f, 164f), Offset(112f, floor), 9f)
    drawSteelTube(Offset(212f, 164f), Offset(212f, floor), 9f)
    val hip = Offset(134f, 114f); val sh = Offset(202f, 110f)
    drawMuscularLimb(hip, Offset(130f, floor - 10f), 18f, 12f, accent)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 24f, sh.y - 4f), 12f)
    drawMuscularLimb(sh, Offset(218f, 152f), 11f, 8f, accent)

    val elbow = Offset(sh.x - 36f, sh.y + 8f)
    val hand = lerpPt(Offset(elbow.x, elbow.y + 38f), Offset(elbow.x - 38f, elbow.y + 2f), t)
    if (guides) drawTrajectoryGuide(Offset(elbow.x - 6f, elbow.y + 44f), Offset(elbow.x - 42f, elbow.y + 8f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawChromeDumbbell(hand, 0.85f, accent)
}

internal fun DrawScope.sceneStraightArmPulldown(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(268f, 22f), Offset(268f, floor), 12f)
    drawPulleyWheel(Offset(262f, 44f), 8f, accent)
    val hip = Offset(142f, 142f); val sh = Offset(164f, 86f)
    drawMuscularLimb(hip, Offset(132f, floor - 10f), 19f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 10f, sh.y - 22f), 12f)

    val ang = lerpF(-14f, 74f, t) * (PI / 180.0).toFloat()
    val hand = Offset(sh.x + cos(ang) * 68f, sh.y + sin(ang) * 68f)
    drawCable(listOf(Offset(262f, 44f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(sh.x + 74f, sh.y - 12f), Offset(sh.x + 36f, sh.y + 68f), accent)
    drawMuscularLimb(sh, hand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    drawCircle(accent, 6f, hand)
}

internal fun DrawScope.sceneBarbellBentRow(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val ankle = Offset(148f, floor - 10f)
    val knee = Offset(158f, floor - 54f)
    val hip = Offset(136f, 128f)
    val sh = Offset(202f, 96f)
    drawMuscularLimb(ankle, knee, 14f, 10f, accent)
    drawMuscularLimb(knee, hip, 19f, 15f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 20f, sh.y - 10f), 12f)

    val hand = Offset(sh.x - 10f, lerpF(178f, 126f, t))
    val elbow = Offset(sh.x - 24f, lerpF(142f, 92f, t))
    if (guides) drawTrajectoryGuide(Offset(sh.x - 36f, 178f), Offset(sh.x - 36f, 124f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawBarbellPlate(hand, 18f, accent)
}

internal fun DrawScope.sceneShrug(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    val shrug = lerpF(0f, -14f, t)
    drawAthleticHead(Offset(cx, 62f), 14f)
    drawTorsoFront(Offset(cx, 156f), Offset(cx, 94f + shrug), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 12f, 156f), Offset(cx - 22f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 156f), Offset(cx + 22f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx - 28f, 96f + shrug), Offset(cx - 34f, 158f + shrug), 13f, 9f, accent)
    drawMuscularLimb(Offset(cx + 28f, 96f + shrug), Offset(cx + 34f, 158f + shrug), 13f, 9f, accent)
    drawChromeDumbbell(Offset(cx - 34f, 158f + shrug), 0.9f, accent)
    drawChromeDumbbell(Offset(cx + 34f, 158f + shrug), 0.9f, accent)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 56f, 102f), Offset(cx - 56f, 76f), accent)
        drawTrajectoryGuide(Offset(cx + 56f, 102f), Offset(cx + 56f, 76f), accent)
    }
}

internal fun DrawScope.sceneHammerCurl(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val hip = Offset(164f, 146f); val sh = Offset(162f, 80f)
    drawMuscularLimb(hip, Offset(162f, floor - 10f), 20f, 13f, accent)
    drawShoe(Offset(162f, floor - 10f))
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))
    val elbow = Offset(sh.x + 8f, sh.y + 38f)
    val ang = lerpF(82f, -56f, t) * (PI / 180.0).toFloat()
    val hand = Offset(elbow.x + cos(ang) * 44f, elbow.y + sin(ang) * 44f)
    if (guides) drawTrajectoryGuide(Offset(elbow.x + 38f, elbow.y + 30f), Offset(elbow.x + 42f, elbow.y - 28f), accent)
    drawMuscularLimb(sh, elbow, 15f, 12f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 13f, 10f, accent, isActive = true, glowIntensity = t * 0.6f)
    // Vertical neutral-grip dumbbell
    drawLine(Color(0xFFDDE6F2), Offset(hand.x, hand.y - 11f), Offset(hand.x, hand.y + 11f), 6f, cap = StrokeCap.Round)
    drawCircle(accent, 4f, hand)
}

internal fun DrawScope.sceneConcentrationCurl(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(102f, 166f), Offset(168f, 166f), 14f)
    drawSteelTube(Offset(132f, 170f), Offset(132f, floor), 10f)
    val hip = Offset(136f, 154f); val sh = Offset(168f, 102f); val knee = Offset(194f, 162f)
    drawMuscularLimb(hip, knee, 19f, 14f, accent)
    drawMuscularLimb(knee, Offset(198f, floor - 10f), 13f, 9f, accent)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 12f, sh.y - 20f), 12f)
    val elbow = Offset(188f, 154f)
    val ang = lerpF(72f, -72f, t) * (PI / 180.0).toFloat()
    val hand = Offset(elbow.x + cos(ang) * 40f, elbow.y + sin(ang) * 40f)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
    drawChromeDumbbell(hand, 0.9f, accent)
    if (guides) drawTrajectoryGuide(Offset(224f, 178f), Offset(214f, 112f), accent)
}

internal fun DrawScope.sceneSplitSquat(t: Float, accent: Color, isWalking: Boolean, guides: Boolean) {
    val floor = 226f
    if (!isWalking) {
        drawLeatherPad(Offset(64f, 168f), Offset(112f, 168f), 14f)
        drawSteelTube(Offset(88f, 172f), Offset(88f, floor), 9f)
    }
    val hip = lerpPt(Offset(172f, 128f), Offset(172f, 164f), t)
    val sh = lerpPt(Offset(180f, 68f), Offset(184f, 104f), t)
    val frontFoot = Offset(228f, floor - 10f)
    val frontKnee = lerpPt(Offset(224f, 172f), Offset(232f, 168f), t)
    val backFoot = if (isWalking) Offset(104f, floor - 10f) else Offset(96f, 160f)
    val backKnee = lerpPt(Offset(140f, 174f), Offset(132f, floor - 18f), t)

    drawMuscularLimb(hip, backKnee, 17f, 13f, accent)
    drawMuscularLimb(backKnee, backFoot, 12f, 9f, accent)
    drawMuscularLimb(hip, frontKnee, 20f, 15f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(frontKnee, frontFoot, 13f, 9f, accent)
    drawShoe(frontFoot)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 22f), 12f)
    drawChromeDumbbell(Offset(hip.x + 6f, hip.y + 18f), 0.9f, accent)
    if (guides) drawTrajectoryGuide(Offset(148f, 120f), Offset(148f, 166f), accent)
}

internal fun DrawScope.sceneHipAdductor(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawLeatherPad(Offset(cx, 96f), Offset(cx, 166f), 36f)
    drawAthleticHead(Offset(cx, 72f), 13f)
    drawTorsoFront(Offset(cx, 162f), Offset(cx, 104f), accent = accent)
    val spread = lerpF(78f, 16f, t)
    drawMuscularLimb(Offset(cx - 12f, 162f), Offset(cx - spread, 198f), 18f, 13f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx + 12f, 162f), Offset(cx + spread, 198f), 18f, 13f, accent, isActive = true, glowIntensity = t)
    drawCircle(accent, 9f, Offset(cx - spread + 10f, 196f))
    drawCircle(accent, 9f, Offset(cx + spread - 10f, 196f))
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 76f, 216f), Offset(cx - 24f, 216f), accent)
        drawTrajectoryGuide(Offset(cx + 76f, 216f), Offset(cx + 24f, 216f), accent)
    }
}

internal fun DrawScope.sceneSeatedCalfRaise(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(122f, 154f), Offset(122f, floor), 10f)
    drawLeatherPad(Offset(96f, 152f), Offset(158f, 152f), 14f)
    drawSteelTube(Offset(192f, floor - 8f), Offset(228f, floor - 8f), 10f)

    val hip = Offset(128f, 140f); val sh = Offset(126f, 78f)
    val lift = lerpF(0f, 22f, t)
    val knee = Offset(198f, 142f - lift * 0.45f)
    val ankle = Offset(200f, floor - 24f - lift)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f), 12f)
    drawMuscularLimb(hip, knee, 20f, 15f, accent)
    drawMuscularLimb(knee, ankle, 16f, 12f, accent, isActive = true, glowIntensity = t)
    drawLine(accent, Offset(ankle.x - 4f, ankle.y + 4f), Offset(214f, floor - 14f), 8f, cap = StrokeCap.Round)
    drawLeatherPad(Offset(knee.x - 16f, knee.y - 16f), Offset(knee.x + 16f, knee.y - 16f), 10f)
    if (guides) drawTrajectoryGuide(Offset(238f, floor - 22f), Offset(238f, floor - 62f), accent)
}

// === NEW DISTINCT STRETCHES ===

internal fun DrawScope.sceneStretchTricepsOverhead(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawAthleticHead(Offset(cx, 72f), 14f)
    drawTorsoFront(Offset(cx, 160f), Offset(cx, 96f), shoulderHalfW = 26f, accent = accent, highlightShoulders = true, glow = 0.45f + t * 0.5f)
    drawMuscularLimb(Offset(cx - 12f, 160f), Offset(cx - 22f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 160f), Offset(cx + 22f, floor - 10f), 16f, 10f, accent)

    val pull = lerpF(0f, 10f, t)
    val lEl = Offset(cx - 22f + pull, 40f)
    val lHand = Offset(cx + 2f + pull * 0.4f, 88f)
    drawMuscularLimb(Offset(cx - 26f, 96f), lEl, 13f, 10f, accent, isActive = true, glowIntensity = 0.5f + t * 0.5f)
    drawMuscularLimb(lEl, lHand, 10f, 8f, accent)
    drawMuscularLimb(Offset(cx + 26f, 96f), Offset(cx + 16f, 44f), 11f, 8f, accent)
    drawMuscularLimb(Offset(cx + 16f, 44f), lEl, 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(cx - 34f, 34f), Offset(cx + 4f, 34f), accent)
}

internal fun DrawScope.sceneStretchGluteFigure4(t: Float, accent: Color, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val sh = Offset(102f, floor - 18f)
    val hip = Offset(172f, floor - 18f)
    val pull = lerpF(0f, 22f, t)
    val knee = Offset(214f - pull, floor - 76f)
    val foot = Offset(246f - pull, floor - 42f)
    val crossKnee = Offset(196f - pull * 0.8f, floor - 48f)

    drawAthleticHead(Offset(sh.x - 22f, sh.y - 4f), 12f)
    drawTorsoSide(hip, sh, accent, facingRight = false, highlightCore = true, glow = 0.3f)
    drawMuscularLimb(hip, knee, 19f, 14f, accent, isActive = true, glowIntensity = 0.5f + t * 0.5f)
    drawMuscularLimb(knee, foot, 13f, 9f, accent)
    // Crossed ankle forming figure-4
    drawMuscularLimb(hip, crossKnee, 17f, 13f, accent, isActive = true, glowIntensity = 0.5f + t * 0.5f)
    drawMuscularLimb(crossKnee, knee, 12f, 9f, accent)
    drawMuscularLimb(sh, knee, 11f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(232f, floor - 86f), Offset(188f, floor - 86f), accent)
}

internal fun DrawScope.sceneStretchCobraAbs(t: Float, accent: Color, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val lift = lerpF(6f, 52f, t)
    val ankle = Offset(78f, floor - 16f)
    val hip = Offset(164f, floor - 16f)
    val sh = Offset(234f, floor - 24f - lift)
    val hand = Offset(236f, floor - 12f)
    drawMuscularLimb(ankle, hip, 12f, 16f, accent)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = 0.5f + t * 0.5f)
    drawMuscularLimb(sh, hand, 11f, 8f, accent)
    drawAthleticHead(Offset(sh.x + 14f, sh.y - 18f), 12f)
    if (guides) drawTrajectoryGuide(Offset(262f, floor - 32f), Offset(262f, floor - 86f), accent)
}

internal fun DrawScope.sceneStretchCrossBodyShoulder(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawAthleticHead(Offset(cx, 72f), 14f)
    drawTorsoFront(Offset(cx, 160f), Offset(cx, 96f), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = 0.5f + t * 0.5f)
    drawMuscularLimb(Offset(cx - 12f, 160f), Offset(cx - 22f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 160f), Offset(cx + 22f, floor - 10f), 16f, 10f, accent)

    val sweep = lerpF(0f, 14f, t)
    val rShoulder = Offset(cx + 28f, 98f)
    val rElbow = Offset(cx - 2f - sweep, 108f)
    val rHand = Offset(cx - 38f - sweep, 104f)
    drawMuscularLimb(rShoulder, rElbow, 13f, 10f, accent, isActive = true, glowIntensity = 0.6f + t * 0.4f)
    drawMuscularLimb(rElbow, rHand, 10f, 8f, accent)
    // Supporting opposite arm pulling forearm toward chest
    drawMuscularLimb(Offset(cx - 28f, 98f), Offset(cx - 16f - sweep * 0.4f, 136f), 11f, 8f, accent)
    drawMuscularLimb(Offset(cx - 16f - sweep * 0.4f, 136f), rElbow, 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(cx + 6f, 128f), Offset(cx - 38f, 128f), accent)
}

internal fun DrawScope.sceneStretchWristForearm(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val cx = 148f
    drawAthleticHead(Offset(cx, 72f), 14f)
    drawTorsoFront(Offset(cx, 160f), Offset(cx, 96f), shoulderHalfW = 24f, accent = accent)
    drawMuscularLimb(Offset(cx - 10f, 160f), Offset(cx - 18f, floor - 10f), 15f, 10f, accent)
    drawMuscularLimb(Offset(cx + 10f, 160f), Offset(cx + 18f, floor - 10f), 15f, 10f, accent)

    val sh = Offset(cx + 20f, 102f)
    val elbow = Offset(cx + 58f, 106f)
    val wrist = Offset(cx + 98f, 106f)
    val pull = lerpF(0f, 16f, t)
    val tips = Offset(wrist.x + 8f - pull * 0.55f, wrist.y + 22f)
    drawMuscularLimb(sh, elbow, 12f, 10f, accent)
    drawMuscularLimb(elbow, wrist, 10f, 8f, accent, isActive = true, glowIntensity = 0.5f + t * 0.5f)
    drawLine(accent, wrist, tips, 7f, cap = StrokeCap.Round)
    drawMuscularLimb(Offset(cx - 16f, 112f), Offset(cx + 42f, 134f), 10f, 8f, accent)
    drawMuscularLimb(Offset(cx + 42f, 134f), tips, 9f, 7f, accent)
    if (guides) drawTrajectoryGuide(Offset(wrist.x + 12f, wrist.y + 30f), Offset(wrist.x - 18f, wrist.y + 30f), accent)
}

internal fun DrawScope.sceneStretchBicepsWall(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    // Wall pillar on right
    drawSteelTube(Offset(256f, 28f), Offset(256f, floor), 14f)
    val hip = Offset(152f, 150f)
    val sh = Offset(156f, 92f)
    drawMuscularLimb(hip, Offset(146f, floor - 10f), 18f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightChest = true, glow = 0.35f + t * 0.35f)
    drawAthleticHead(Offset(sh.x - 2f, sh.y - 24f), 13f)

    val stretchShift = lerpF(0f, 16f, t)
    val armSh = Offset(sh.x - stretchShift * 0.3f, sh.y + 4f)
    val palm = Offset(250f, sh.y + 4f)
    drawMuscularLimb(armSh, palm, 13f, 9f, accent, isActive = true, glowIntensity = 0.5f + t * 0.5f)
    if (guides) drawTrajectoryGuide(Offset(172f, 126f), Offset(132f, 126f), accent)
}

internal fun DrawScope.sceneStretchMidBackHug(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    val hip = Offset(164f, 152f)
    val round = lerpF(0f, 18f, t)
    val sh = Offset(172f + round * 0.5f, 92f)
    drawMuscularLimb(hip, Offset(156f, floor - 10f), 18f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = 0.55f + t * 0.45f)
    drawAthleticHead(Offset(sh.x + 16f, sh.y - 16f), 12f)
    val reach = Offset(sh.x + 56f + round, sh.y + 12f)
    drawMuscularLimb(sh, Offset(sh.x + 32f + round * 0.4f, sh.y + 8f), 12f, 9f, accent)
    drawMuscularLimb(Offset(sh.x + 32f + round * 0.4f, sh.y + 8f), reach, 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(156f, 114f), Offset(118f, 114f), accent)
}

internal fun DrawScope.sceneStretchSpineTwist(t: Float, accent: Color, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val sh = Offset(118f, floor - 20f)
    val hip = Offset(194f, floor - 20f)
    drawAthleticHead(Offset(sh.x - 24f, sh.y - 6f), 12f)
    drawTorsoSide(hip, sh, accent, facingRight = false, highlightBack = true, glow = 0.45f + t * 0.55f)
    // Open T-arm
    drawMuscularLimb(sh, Offset(sh.x + 8f, floor - 52f), 10f, 7f, accent)
    // Bent knees twisting across
    val twist = lerpF(10f, 44f, t)
    val knee = Offset(228f, floor - 64f + twist * 0.55f)
    val foot = Offset(256f, floor - 22f)
    drawMuscularLimb(hip, knee, 18f, 13f, accent, isActive = true, glowIntensity = 0.45f + t * 0.5f)
    drawMuscularLimb(knee, foot, 12f, 9f, accent)
    if (guides) drawTrajectoryGuide(Offset(224f, floor - 78f), Offset(224f, floor - 36f), accent)
}

internal fun DrawScope.sceneStretchHipFlexorLunge(t: Float, accent: Color, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val push = lerpF(0f, 22f, t)
    val backKnee = Offset(128f, floor - 14f)
    val backFoot = Offset(82f, floor - 12f)
    val hip = Offset(164f + push, floor - 68f)
    val sh = Offset(164f + push * 0.85f, floor - 128f)
    val frontKnee = Offset(224f + push * 0.4f, floor - 66f)
    val frontFoot = Offset(228f, floor - 12f)

    drawMuscularLimb(hip, backKnee, 18f, 13f, accent, isActive = true, glowIntensity = 0.55f + t * 0.45f)
    drawMuscularLimb(backKnee, backFoot, 12f, 9f, accent)
    drawMuscularLimb(hip, frontKnee, 19f, 14f, accent)
    drawMuscularLimb(frontKnee, frontFoot, 13f, 9f, accent)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = 0.35f)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 22f), 12f)
    drawMuscularLimb(sh, Offset(frontKnee.x - 2f, frontKnee.y - 4f), 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(146f, floor - 74f), Offset(198f, floor - 74f), accent)
}

internal fun DrawScope.sceneStretchCalfWall(t: Float, accent: Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(266f, 28f), Offset(266f, floor), 14f)
    val lean = lerpF(0f, 16f, t)
    val backFoot = Offset(102f, floor - 10f)
    val backKnee = Offset(146f + lean * 0.3f, floor - 56f)
    val hip = Offset(184f + lean * 0.5f, floor - 94f)
    val sh = Offset(214f + lean, floor - 146f)
    val frontKnee = Offset(218f + lean * 0.5f, floor - 52f)
    val frontFoot = Offset(212f, floor - 10f)

    drawMuscularLimb(backFoot, backKnee, 14f, 11f, accent, isActive = true, glowIntensity = 0.55f + t * 0.45f)
    drawMuscularLimb(backKnee, hip, 18f, 14f, accent)
    drawMuscularLimb(hip, frontKnee, 17f, 13f, accent)
    drawMuscularLimb(frontKnee, frontFoot, 12f, 9f, accent)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 12f, sh.y - 20f), 12f)
    drawMuscularLimb(sh, Offset(256f, sh.y + 8f), 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(102f, floor - 34f), Offset(102f, floor - 6f), accent)
}

internal fun DrawScope.sceneStretchAdductorButterfly(t: Float, accent: Color, guides: Boolean) {
    val floor = 222f
    val cx = 180f
    drawLeatherPad(Offset(64f, floor - 4f), Offset(296f, floor - 4f), 8f)
    drawAthleticHead(Offset(cx, 74f), 13f)
    drawTorsoFront(Offset(cx, 160f), Offset(cx, 102f), shoulderHalfW = 24f, accent = accent)
    val drop = lerpF(0f, 22f, t)
    val lKnee = Offset(cx - 72f, 168f + drop)
    val rKnee = Offset(cx + 72f, 168f + drop)
    val feet = Offset(cx, floor - 14f)
    drawMuscularLimb(Offset(cx - 12f, 164f), lKnee, 17f, 12f, accent, isActive = true, glowIntensity = 0.55f + t * 0.45f)
    drawMuscularLimb(lKnee, feet, 12f, 8f, accent)
    drawMuscularLimb(Offset(cx + 12f, 164f), rKnee, 17f, 12f, accent, isActive = true, glowIntensity = 0.55f + t * 0.45f)
    drawMuscularLimb(rKnee, feet, 12f, 8f, accent)
    drawMuscularLimb(Offset(cx - 22f, 106f), Offset(cx - 24f, floor - 24f), 10f, 7f, accent)
    drawMuscularLimb(Offset(cx + 22f, 106f), Offset(cx + 24f, floor - 24f), 10f, 7f, accent)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 82f, 156f), Offset(cx - 82f, 198f), accent)
        drawTrajectoryGuide(Offset(cx + 82f, 156f), Offset(cx + 82f, 198f), accent)
    }
}

