package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import com.example.ui.theme.VitalCoral
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Dispatches each gym exercise/machine ID to its exact custom muscular + machine animation.
 * Scales smoothly to any Canvas aspect ratio (both full 310dp player and compact 62dp thumbnails).
 */
fun DrawScope.drawMachineExercise(exerciseId: String, t: Float, accent: androidx.compose.ui.graphics.Color, showGuides: Boolean = true) {
    // Normalize coordinates into a virtual 360 x 260 studio viewport centered cleanly
    val vW = 360f
    val vH = 260f
    val scale = minOf(size.width / vW, size.height / vH) * 0.96f
    val offsetX = (size.width - vW * scale) * 0.5f
    val offsetY = (size.height - vH * scale) * 0.5f

    drawContext.canvas.save()
    drawContext.canvas.translate(offsetX, offsetY)
    drawContext.canvas.scale(scale, scale)

    when (exerciseId) {
        "chest_press_machine" -> sceneChestPress(t, accent, incline = false, showGuides)
        "incline_chest_press" -> sceneChestPress(t, accent, incline = true, showGuides)
        "smith_incline_press" -> sceneSmithInclinePress(t, accent, showGuides)
        "decline_chest_press" -> sceneDeclineChestPress(t, accent, showGuides)
        "incline_db_fly" -> sceneInclineDbFly(t, accent, showGuides)
        "dumbbell_bench_press", "barbell_bench_press", "close_grip_bench" ->
            sceneFlatBench(t, accent, isBarbell = exerciseId != "dumbbell_bench_press", showGuides)
        "pec_deck_fly" -> scenePecDeckFly(t, accent, showGuides)
        "cable_crossover" -> sceneCableCrossover(t, accent, showGuides)
        "chest_dip_machine" -> sceneDipMachine(t, accent, forTriceps = false, showGuides)
        "shoulder_press_machine" -> sceneShoulderPress(t, accent, isMachine = true, showGuides)
        "dumbbell_shoulder_press" -> sceneShoulderPress(t, accent, isMachine = false, showGuides)
        "arnold_press" -> sceneArnoldPress(t, accent, showGuides)
        "upright_row_cable" -> sceneUprightRow(t, accent, showGuides)
        "lateral_raise_dumbbell", "lateral_raise_cable", "lateral_raise_machine" ->
            sceneLateralRaise(t, accent, isMachine = exerciseId == "lateral_raise_machine", showGuides)
        "cable_front_raise" -> sceneFrontRaise(t, accent, showGuides)
        "tricep_pushdown" -> sceneTricepPushdown(t, accent, showGuides)
        "overhead_tricep_cable" -> sceneOverheadTricep(t, accent, showGuides)
        "tricep_dip_machine" -> sceneDipMachine(t, accent, forTriceps = true, showGuides)
        "ez_skull_crusher" -> sceneSkullCrusher(t, accent, showGuides)
        "tricep_kickback_db" -> sceneTricepKickback(t, accent, showGuides)
        "lat_pulldown", "neutral_lat_pulldown" -> sceneLatPulldown(t, accent, isAssisted = false, showGuides)
        "assisted_pullup" -> sceneLatPulldown(t, accent, isAssisted = true, showGuides)
        "straight_arm_pulldown" -> sceneStraightArmPulldown(t, accent, showGuides)
        "seated_cable_row" -> sceneSeatedRow(t, accent, chestPad = false, showGuides)
        "chest_supported_row", "tbar_row_machine" -> sceneSeatedRow(t, accent, chestPad = true, showGuides)
        "barbell_bent_row" -> sceneBarbellBentRow(t, accent, showGuides)
        "single_arm_db_row" -> sceneOneArmDbRow(t, accent, showGuides)
        "back_extension" -> sceneBackExtension(t, accent, showGuides)
        "face_pull" -> sceneFacePull(t, accent, showGuides)
        "reverse_pec_deck" -> sceneReversePecDeck(t, accent, showGuides)
        "cable_shrug" -> sceneShrug(t, accent, showGuides)
        "dumbbell_bicep_curl", "ez_bar_curl" -> sceneStandingCurl(t, accent, isCable = false, showGuides)
        "hammer_curl" -> sceneHammerCurl(t, accent, showGuides)
        "concentration_curl" -> sceneConcentrationCurl(t, accent, showGuides)
        "cable_bicep_curl" -> sceneStandingCurl(t, accent, isCable = true, showGuides)
        "preacher_curl_machine" -> scenePreacherCurl(t, accent, showGuides)
        "leg_press" -> sceneLegPress(t, accent, showGuides)
        "hack_squat_machine" -> sceneHackSquat(t, accent, showGuides)
        "smith_squat", "goblet_squat" -> sceneSquat(t, accent, isSmith = exerciseId == "smith_squat", showGuides)
        "bulgarian_split_squat" -> sceneSplitSquat(t, accent, isWalking = false, showGuides)
        "walking_lunges" -> sceneSplitSquat(t, accent, isWalking = true, showGuides)
        "leg_extension" -> sceneLegExtension(t, accent, showGuides)
        "seated_leg_curl" -> sceneSeatedLegCurl(t, accent, showGuides)
        "lying_leg_curl" -> sceneLyingLegCurl(t, accent, showGuides)
        "romanian_deadlift_db" -> sceneRdl(t, accent, showGuides)
        "hip_thrust_machine" -> sceneHipThrust(t, accent, showGuides)
        "hip_abductor_machine" -> sceneHipAbductor(t, accent, showGuides)
        "hip_adductor_machine" -> sceneHipAdductor(t, accent, showGuides)
        "calf_raise_machine" -> sceneCalfRaise(t, accent, showGuides)
        "seated_calf_raise" -> sceneSeatedCalfRaise(t, accent, showGuides)
        "cable_crunch" -> sceneCableCrunch(t, accent, showGuides)
        "ab_crunch_machine" -> sceneAbCrunchMachine(t, accent, showGuides)
        "hanging_leg_raise" -> sceneCaptainLegRaise(t, accent, showGuides)
        "plank_hold" -> scenePlank(t, accent, isSide = false, showGuides)
        "side_plank" -> scenePlank(t, accent, isSide = true, showGuides)
        "stretch_chest_shoulder" -> sceneStretchStanding(t, accent, mode = "chest", showGuides)
        "stretch_lats_back" -> sceneStretchFloorBack(t, accent, isCatCow = false, showGuides)
        "stretch_lower_back" -> sceneStretchFloorBack(t, accent, isCatCow = true, showGuides)
        "stretch_hamstring_hip" -> sceneStretchFloorLeg(t, accent, showGuides)
        "stretch_quad_calf" -> sceneStretchStanding(t, accent, mode = "quad", showGuides)
        "stretch_neck_traps" -> sceneStretchStanding(t, accent, mode = "neck", showGuides)
        "stretch_triceps_overhead" -> sceneStretchTricepsOverhead(t, accent, showGuides)
        "stretch_glute_figure4" -> sceneStretchGluteFigure4(t, accent, showGuides)
        "stretch_cobra_abs" -> sceneStretchCobraAbs(t, accent, showGuides)
        "stretch_cross_body_shoulder" -> sceneStretchCrossBodyShoulder(t, accent, showGuides)
        "stretch_wrist_forearm" -> sceneStretchWristForearm(t, accent, showGuides)
        "stretch_biceps_wall" -> sceneStretchBicepsWall(t, accent, showGuides)
        "stretch_mid_back_hug" -> sceneStretchMidBackHug(t, accent, showGuides)
        "stretch_spine_twist" -> sceneStretchSpineTwist(t, accent, showGuides)
        "stretch_hip_flexor_lunge" -> sceneStretchHipFlexorLunge(t, accent, showGuides)
        "stretch_calf_wall" -> sceneStretchCalfWall(t, accent, showGuides)
        "stretch_adductor_butterfly" -> sceneStretchAdductorButterfly(t, accent, showGuides)
        else -> if (!drawRigExercise(exerciseId, t, accent, showGuides)) drawNeutralStanding(accent)
    }

    drawContext.canvas.restore()
}

// 1. Seated Chest Press / Incline Press Machine
private fun DrawScope.sceneChestPress(t: Float, accent: androidx.compose.ui.graphics.Color, incline: Boolean, guides: Boolean) {
    val floor = 226f
    // Weight stack housing behind machine
    drawSteelTube(Offset(68f, 44f), Offset(68f, floor), 12f)
    drawSteelTube(Offset(68f, 48f), Offset(140f, 48f), 10f)
    drawWeightStack(xLeft = 52f, topY = 92f, bottomY = floor - 4f, plateWidth = 32f, liftFraction = t, accent = accent)

    // Seat & backrest
    val seatY = floor - 52f
    drawSteelTube(Offset(132f, seatY), Offset(132f, floor), 10f)
    drawLeatherPad(Offset(118f, seatY), Offset(188f, seatY), 14f)
    val backTop = if (incline) Offset(104f, seatY - 72f) else Offset(118f, seatY - 78f)
    drawLeatherPad(Offset(122f, seatY - 6f), backTop, 14f)

    // Athlete
    val hip = Offset(142f, seatY - 12f)
    val shoulder = if (incline) Offset(120f, seatY - 64f) else Offset(132f, seatY - 68f)
    val knee = Offset(198f, seatY - 10f)
    val ankle = Offset(208f, floor - 10f)

    drawMuscularLimb(hip, knee, 20f, 15f, accent)
    drawMuscularLimb(knee, ankle, 14f, 10f, accent)
    drawShoe(ankle)
    drawTorsoSide(hip, shoulder, accent, highlightChest = true, glow = t)
    drawAthleticHead(Offset(shoulder.x + 2f, shoulder.y - 24f))

    val handStart = if (incline) Offset(shoulder.x + 18f, shoulder.y - 12f) else Offset(shoulder.x + 20f, shoulder.y + 4f)
    val handEnd = if (incline) Offset(shoulder.x + 76f, shoulder.y - 54f) else Offset(shoulder.x + 88f, shoulder.y + 4f)
    val hand = lerpPt(handStart, handEnd, t)
    val elbow = lerpPt(Offset(shoulder.x + 2f, shoulder.y + 24f), lerpPt(shoulder, hand, 0.52f).copy(y = lerpPt(shoulder, hand, 0.52f).y + 10f), t)

    // Pressing lever arm
    val pivot = Offset(118f, 52f)
    drawSteelTube(pivot, hand, 9f)
    if (guides) drawTrajectoryGuide(handStart, handEnd, accent)
    drawMuscularLimb(shoulder, elbow, 15f, 12f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 12f, 9f, accent)
    drawCircle(accent, 6.5f, hand)
}

// 2. Flat Dumbbell / Barbell Bench Press
private fun DrawScope.sceneFlatBench(t: Float, accent: androidx.compose.ui.graphics.Color, isBarbell: Boolean, guides: Boolean) {
    val floor = 226f
    val benchY = floor - 52f
    drawSteelTube(Offset(96f, benchY + 6f), Offset(96f, floor), 10f)
    drawSteelTube(Offset(214f, benchY + 6f), Offset(214f, floor), 10f)
    drawLeatherPad(Offset(76f, benchY), Offset(234f, benchY), 14f)

    if (isBarbell) {
        drawSteelTube(Offset(102f, benchY - 78f), Offset(102f, floor), 9f)
    }

    val shoulder = Offset(116f, benchY - 14f)
    val hip = Offset(194f, benchY - 12f)
    val knee = Offset(244f, benchY + 10f)
    val ankle = Offset(250f, floor - 10f)

    drawMuscularLimb(hip, knee, 19f, 14f, accent)
    drawMuscularLimb(knee, ankle, 13f, 9f, accent)
    drawShoe(ankle)
    drawTorsoSide(hip, shoulder, accent, highlightChest = true, glow = t)
    drawAthleticHead(Offset(shoulder.x - 24f, shoulder.y - 4f), 12f)

    val handStart = Offset(shoulder.x + 8f, shoulder.y - 24f)
    val handEnd = Offset(shoulder.x + 10f, shoulder.y - 86f)
    val hand = lerpPt(handStart, handEnd, t)
    val elbow = lerpPt(Offset(shoulder.x - 10f, shoulder.y + 4f), Offset(shoulder.x + 6f, shoulder.y - 46f), t)

    if (guides) drawTrajectoryGuide(handStart, handEnd, accent)
    drawMuscularLimb(shoulder, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 9f, accent)
    if (isBarbell) drawBarbellPlate(hand, 20f, accent) else drawChromeDumbbell(hand, 1.15f, accent)
}

// 3. Pec Deck / Butterfly Machine
private fun DrawScope.scenePecDeckFly(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawSteelTube(Offset(cx, 38f), Offset(cx, floor), 14f)
    drawSteelTube(Offset(cx - 72f, 44f), Offset(cx + 72f, 44f), 9f)
    drawLeatherPad(Offset(cx, 88f), Offset(cx, 166f), 42f)

    drawAthleticHead(Offset(cx, 72f), 14f)
    drawTorsoFront(Offset(cx, 162f), Offset(cx, 98f), shoulderHalfW = 28f, accent = accent, highlightChest = true, glow = t)
    drawMuscularLimb(Offset(cx - 14f, 162f), Offset(cx - 28f, floor - 10f), 17f, 11f, accent)
    drawMuscularLimb(Offset(cx + 14f, 162f), Offset(cx + 28f, floor - 10f), 17f, 11f, accent)
    drawShoe(Offset(cx - 28f, floor - 10f), facingRight = false)
    drawShoe(Offset(cx + 28f, floor - 10f), facingRight = true)

    val spread = lerpF(98f, 18f, t)
    val lSh = Offset(cx - 26f, 102f)
    val rSh = Offset(cx + 26f, 102f)
    val lHand = Offset(cx - spread, lerpF(112f, 122f, t))
    val rHand = Offset(cx + spread, lerpF(112f, 122f, t))

    drawSteelTube(Offset(cx - 64f, 46f), lHand, 7f)
    drawSteelTube(Offset(cx + 64f, 46f), rHand, 7f)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 96f, 128f), Offset(cx - 22f, 128f), accent)
        drawTrajectoryGuide(Offset(cx + 96f, 128f), Offset(cx + 22f, 128f), accent)
    }
    drawMuscularLimb(lSh, lHand, 14f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(rSh, rHand, 14f, 10f, accent, isActive = true, glowIntensity = t)
    drawCircle(accent, 6f, lHand)
    drawCircle(accent, 6f, rHand)
}

// 4. Dual Cable Crossover
private fun DrawScope.sceneCableCrossover(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawSteelTube(Offset(42f, 24f), Offset(42f, floor), 12f)
    drawSteelTube(Offset(318f, 24f), Offset(318f, floor), 12f)
    drawPulleyWheel(Offset(48f, 68f), 8f, accent)
    drawPulleyWheel(Offset(312f, 68f), 8f, accent)

    drawAthleticHead(Offset(cx, 74f), 14f)
    drawTorsoFront(Offset(cx, 158f), Offset(cx, 100f), accent = accent, highlightChest = true, glow = t)
    drawMuscularLimb(Offset(cx - 12f, 158f), Offset(cx - 26f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 158f), Offset(cx + 26f, floor - 10f), 16f, 10f, accent)
    drawShoe(Offset(cx - 26f, floor - 10f), false)
    drawShoe(Offset(cx + 26f, floor - 10f), true)

    val spread = lerpF(96f, 14f, t)
    val lHand = Offset(cx - spread, lerpF(110f, 146f, t))
    val rHand = Offset(cx + spread, lerpF(110f, 146f, t))
    drawCable(listOf(Offset(48f, 68f), lHand), accent)
    drawCable(listOf(Offset(312f, 68f), rHand), accent)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 90f, 118f), Offset(cx - 18f, 150f), accent)
        drawTrajectoryGuide(Offset(cx + 90f, 118f), Offset(cx + 18f, 150f), accent)
    }
    drawMuscularLimb(Offset(cx - 24f, 102f), lHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx + 24f, 102f), rHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
}

// 5. Shoulder Press (Machine or Dumbbell)
private fun DrawScope.sceneShoulderPress(t: Float, accent: androidx.compose.ui.graphics.Color, isMachine: Boolean, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    if (isMachine) {
        drawSteelTube(Offset(cx, 26f), Offset(cx, floor), 14f)
        drawWeightStack(xLeft = 44f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    }
    drawLeatherPad(Offset(cx, 102f), Offset(cx, 174f), 36f)
    drawAthleticHead(Offset(cx, 84f), 14f)
    drawTorsoFront(Offset(cx, 168f), Offset(cx, 106f), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 14f, 168f), Offset(cx - 28f, floor - 10f), 16f, 11f, accent)
    drawMuscularLimb(Offset(cx + 14f, 168f), Offset(cx + 28f, floor - 10f), 16f, 11f, accent)

    val handY = lerpF(96f, 34f, t)
    val lHand = Offset(lerpF(cx - 58f, cx - 22f, t), handY)
    val rHand = Offset(lerpF(cx + 58f, cx + 22f, t), handY)
    val lEl = Offset(lerpF(cx - 58f, cx - 34f, t), lerpF(118f, 72f, t))
    val rEl = Offset(lerpF(cx + 58f, cx + 34f, t), lerpF(118f, 72f, t))

    if (guides) {
        drawTrajectoryGuide(Offset(cx - 72f, 96f), Offset(cx - 72f, 38f), accent)
        drawTrajectoryGuide(Offset(cx + 72f, 96f), Offset(cx + 72f, 38f), accent)
    }
    drawMuscularLimb(Offset(cx - 26f, 108f), lEl, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(lEl, lHand, 11f, 8f, accent)
    drawMuscularLimb(Offset(cx + 26f, 108f), rEl, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(rEl, rHand, 11f, 8f, accent)
    if (isMachine) {
        drawCircle(accent, 7f, lHand); drawCircle(accent, 7f, rHand)
    } else {
        drawChromeDumbbell(lHand, 1.0f, accent); drawChromeDumbbell(rHand, 1.0f, accent)
    }
}

// 6. Lateral Raise
private fun DrawScope.sceneLateralRaise(t: Float, accent: androidx.compose.ui.graphics.Color, isMachine: Boolean, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    if (isMachine) {
        drawSteelTube(Offset(cx, 66f), Offset(cx, floor), 12f)
        drawWeightStack(xLeft = 40f, topY = 96f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    }
    drawAthleticHead(Offset(cx, 62f), 14f)
    drawTorsoFront(Offset(cx, 152f), Offset(cx, 88f), shoulderHalfW = 26f, accent = accent, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 11f, 152f), Offset(cx - 22f, floor - 10f), 16f, 11f, accent)
    drawMuscularLimb(Offset(cx + 11f, 152f), Offset(cx + 22f, floor - 10f), 16f, 11f, accent)
    drawShoe(Offset(cx - 22f, floor - 10f), false); drawShoe(Offset(cx + 22f, floor - 10f), true)

    val ang = lerpF(74f, 4f, t) * (PI / 180.0).toFloat()
    val len = 68f
    val lSh = Offset(cx - 25f, 92f); val rSh = Offset(cx + 25f, 92f)
    val lHand = Offset(lSh.x - cos(ang) * len, lSh.y + sin(ang) * len)
    val rHand = Offset(rSh.x + cos(ang) * len, rSh.y + sin(ang) * len)

    if (guides) {
        drawTrajectoryGuide(Offset(cx - 48f, 152f), Offset(cx - 94f, 96f), accent)
        drawTrajectoryGuide(Offset(cx + 48f, 152f), Offset(cx + 94f, 96f), accent)
    }
    drawMuscularLimb(lSh, lHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(rSh, rHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    drawChromeDumbbell(lHand, 0.9f, accent); drawChromeDumbbell(rHand, 0.9f, accent)
}

// 7. Cable Front Raise
private fun DrawScope.sceneFrontRaise(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(76f, 36f), Offset(76f, floor), 12f)
    drawPulleyWheel(Offset(82f, floor - 24f), 8f, accent)
    val hip = Offset(180f, 146f); val sh = Offset(180f, 82f)
    drawMuscularLimb(hip, Offset(180f, floor - 10f), 19f, 12f, accent)
    drawShoe(Offset(180f, floor - 10f), facingRight = true)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x, sh.y - 24f))

    val ang = lerpF(82f, 2f, t) * (PI / 180.0).toFloat()
    val hand = Offset(sh.x + cos(ang) * 68f, sh.y + sin(ang) * 68f)
    drawCable(listOf(Offset(82f, floor - 24f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(sh.x + 28f, sh.y + 62f), Offset(sh.x + 76f, sh.y + 6f), accent)
    drawMuscularLimb(sh, hand, 13f, 9f, accent, isActive = true, glowIntensity = t)
}

// 8. Tricep Rope Pushdown
private fun DrawScope.sceneTricepPushdown(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(266f, 24f), Offset(266f, floor), 14f)
    drawSteelTube(Offset(210f, 28f), Offset(266f, 28f), 10f)
    drawWeightStack(xLeft = 274f, topY = 72f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    drawPulleyWheel(Offset(210f, 34f), 8f, accent)

    val hip = Offset(146f, 142f); val sh = Offset(152f, 80f)
    drawMuscularLimb(hip, Offset(144f, floor - 10f), 19f, 12f, accent)
    drawShoe(Offset(144f, floor - 10f), facingRight = true)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))

    val elbow = Offset(sh.x + 8f, sh.y + 34f)
    val hand = Offset(elbow.x + lerpF(28f, 34f, t), elbow.y + lerpF(-14f, 38f, t))
    drawCable(listOf(Offset(210f, 34f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(hand.x + 18f, elbow.y - 12f), Offset(hand.x + 18f, elbow.y + 38f), accent)
    drawMuscularLimb(sh, elbow, 15f, 12f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 12f, 9f, accent)
    drawCircle(accent, 6f, hand)
}

// 9. Overhead Tricep Extension
private fun DrawScope.sceneOverheadTricep(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(86f, 26f), Offset(86f, floor), 12f)
    drawPulleyWheel(Offset(92f, 74f), 8f, accent)
    drawWeightStack(xLeft = 42f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)

    val hip = Offset(188f, 146f); val sh = Offset(196f, 84f)
    drawMuscularLimb(hip, Offset(186f, floor - 10f), 19f, 12f, accent)
    drawShoe(Offset(186f, floor - 10f), facingRight = true)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 4f, sh.y - 22f))

    val elbow = Offset(sh.x + 12f, sh.y - 36f)
    val hand = lerpPt(Offset(sh.x - 24f, sh.y - 20f), Offset(sh.x + 48f, sh.y - 54f), t)
    drawCable(listOf(Offset(92f, 74f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(sh.x - 22f, sh.y - 26f), Offset(sh.x + 44f, sh.y - 60f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 9f, accent)
}

// 10. Dip / Tricep Dip Machine
private fun DrawScope.sceneDipMachine(t: Float, accent: androidx.compose.ui.graphics.Color, forTriceps: Boolean, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawSteelTube(Offset(cx - 56f, 90f), Offset(cx - 56f, floor), 12f)
    drawSteelTube(Offset(cx + 56f, 90f), Offset(cx + 56f, floor), 12f)
    drawSteelTube(Offset(cx - 64f, 108f), Offset(cx - 34f, 108f), 9f)
    drawSteelTube(Offset(cx + 34f, 108f), Offset(cx + 64f, 108f), 9f)

    val lift = lerpF(0f, -38f, t)
    val sh = Offset(cx, 114f + lift)
    val hip = Offset(cx, 174f + lift)
    drawTorsoFront(hip, sh, shoulderHalfW = 26f, accent = accent, highlightChest = !forTriceps, glow = t)
    drawAthleticHead(Offset(cx, sh.y - 22f), 13f)
    drawMuscularLimb(Offset(cx - 12f, hip.y), Offset(cx - 18f, hip.y + 42f), 15f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, hip.y), Offset(cx + 18f, hip.y + 42f), 15f, 10f, accent)

    val lEl = Offset(cx - 38f, sh.y + lerpF(-8f, 18f, t))
    val rEl = Offset(cx + 38f, sh.y + lerpF(-8f, 18f, t))
    drawMuscularLimb(Offset(cx - 26f, sh.y), lEl, 13f, 10f, accent, isActive = forTriceps, glowIntensity = t)
    drawMuscularLimb(lEl, Offset(cx - 46f, 108f), 10f, 8f, accent)
    drawMuscularLimb(Offset(cx + 26f, sh.y), rEl, 13f, 10f, accent, isActive = forTriceps, glowIntensity = t)
    drawMuscularLimb(rEl, Offset(cx + 46f, 108f), 10f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(cx + 82f, 120f), Offset(cx + 82f, 74f), accent)
}

// 11. Lat Pulldown / Assisted Pull-up (Rear/Front View)
private fun DrawScope.sceneLatPulldown(t: Float, accent: androidx.compose.ui.graphics.Color, isAssisted: Boolean, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawSteelTube(Offset(cx, 12f), Offset(cx, 38f), 12f)
    drawPulleyWheel(Offset(cx, 28f), 8f, accent)
    drawWeightStack(xLeft = 40f, topY = 72f, bottomY = floor - 4f, liftFraction = t, accent = accent)

    if (!isAssisted) {
        drawLeatherPad(Offset(cx - 32f, floor - 46f), Offset(cx + 32f, floor - 46f), 14f)
        drawLeatherPad(Offset(cx - 38f, floor - 68f), Offset(cx + 38f, floor - 68f), 10f)
    }

    val seatLift = if (isAssisted) lerpF(0f, -34f, t) else 0f
    val hip = Offset(cx, floor - 56f + seatLift)
    val sh = Offset(cx, floor - 122f + seatLift)
    drawTorsoFront(hip, sh, shoulderHalfW = 30f, accent = accent, highlightLats = true, glow = t)
    drawAthleticHead(Offset(cx, sh.y - 24f), 13f)
    drawMuscularLimb(Offset(cx - 18f, hip.y), Offset(cx - 26f, floor - 10f + seatLift), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 18f, hip.y), Offset(cx + 26f, floor - 10f + seatLift), 16f, 10f, accent)

    val barY = if (isAssisted) 48f else lerpF(50f, sh.y + 8f, t)
    drawCable(listOf(Offset(cx, 28f), Offset(cx, barY)), accent)
    drawSteelTube(Offset(cx - 78f, barY), Offset(cx + 78f, barY), 7f)

    val lHand = Offset(cx - 64f, barY)
    val rHand = Offset(cx + 64f, barY)
    val lEl = Offset(lerpF(cx - 50f, cx - 52f, t), lerpF((sh.y + barY) * 0.5f, sh.y + 32f, t))
    val rEl = Offset(lerpF(cx + 50f, cx + 52f, t), lerpF((sh.y + barY) * 0.5f, sh.y + 32f, t))
    if (guides) drawTrajectoryGuide(Offset(cx + 96f, 52f), Offset(cx + 96f, sh.y + 10f), accent)

    drawMuscularLimb(Offset(cx - 28f, sh.y + 2f), lEl, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(lEl, lHand, 11f, 8f, accent)
    drawMuscularLimb(Offset(cx + 28f, sh.y + 2f), rEl, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(rEl, rHand, 11f, 8f, accent)
}

// 12. Seated Cable Row / Chest-Supported Row
private fun DrawScope.sceneSeatedRow(t: Float, accent: androidx.compose.ui.graphics.Color, chestPad: Boolean, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(278f, 38f), Offset(278f, floor), 14f)
    drawWeightStack(xLeft = 286f, topY = 74f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    drawPulleyWheel(Offset(270f, 152f), 8f, accent)
    drawLeatherPad(Offset(78f, floor - 40f), Offset(164f, floor - 40f), 14f)
    if (chestPad) {
        drawLeatherPad(Offset(170f, 116f), Offset(170f, 166f), 14f)
    }

    val hip = Offset(112f, floor - 52f)
    val sh = Offset(lerpF(126f, 102f, t), hip.y - 68f)
    val knee = Offset(182f, floor - 62f)
    val ankle = Offset(234f, floor - 44f)

    drawMuscularLimb(hip, knee, 19f, 14f, accent)
    drawMuscularLimb(knee, ankle, 13f, 9f, accent)
    drawShoe(ankle)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))

    val hand = Offset(lerpF(204f, 136f, t), hip.y - 28f)
    val elbow = Offset(lerpF(sh.x + 38f, sh.x - 24f, t), hip.y - 26f)
    drawCable(listOf(Offset(270f, 152f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(204f, hip.y - 48f), Offset(134f, hip.y - 48f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 8f, accent)
}

// 13. Single-Arm Dumbbell Row
private fun DrawScope.sceneOneArmDbRow(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(96f, 156f), Offset(228f, 156f), 14f)
    drawSteelTube(Offset(112f, 162f), Offset(112f, floor), 9f)
    drawSteelTube(Offset(212f, 162f), Offset(212f, floor), 9f)

    val hip = Offset(134f, 112f); val sh = Offset(202f, 108f)
    drawMuscularLimb(hip, Offset(130f, floor - 10f), 18f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 24f, sh.y - 4f), 12f)
    drawMuscularLimb(sh, Offset(216f, 152f), 11f, 8f, accent)

    val hand = Offset(sh.x - 16f, lerpF(176f, 124f, t))
    val elbow = Offset(sh.x - 28f, lerpF(142f, 86f, t))
    if (guides) drawTrajectoryGuide(Offset(sh.x - 40f, 174f), Offset(sh.x - 40f, 122f), accent)
    drawMuscularLimb(sh, elbow, 14f, 11f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 11f, 9f, accent)
    drawChromeDumbbell(hand, 1.0f, accent)
}

// 14. Back Extension (Hyperextension)
private fun DrawScope.sceneBackExtension(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(110f, floor - 6f), Offset(196f, 134f), 11f)
    drawLeatherPad(Offset(172f, 130f), Offset(202f, 136f), 16f)

    val hip = Offset(180f, 126f)
    val ankle = Offset(112f, floor - 22f)
    val ang = lerpF(62f, -6f, t) * (PI / 180.0).toFloat()
    val sh = Offset(hip.x + cos(ang) * 66f, hip.y + sin(ang) * 66f)
    drawMuscularLimb(hip, ankle, 19f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 20f, sh.y - 6f), 12f)
    if (guides) drawTrajectoryGuide(Offset(230f, 174f), Offset(246f, 114f), accent)
}

// 15. Face Pull
private fun DrawScope.sceneFacePull(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(278f, 24f), Offset(278f, floor), 12f)
    drawPulleyWheel(Offset(272f, 74f), 8f, accent)
    val hip = Offset(146f, 146f); val sh = Offset(152f, 84f)
    drawMuscularLimb(hip, Offset(144f, floor - 10f), 19f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))

    val hand = lerpPt(Offset(226f, 80f), Offset(sh.x + 12f, sh.y - 22f), t)
    val elbow = lerpPt(Offset(188f, 82f), Offset(sh.x - 18f, sh.y - 10f), t)
    drawCable(listOf(Offset(272f, 74f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(224f, 62f), Offset(sh.x + 16f, 52f), accent)
    drawMuscularLimb(sh, elbow, 13f, 10f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 10f, 8f, accent)
}

// 16. Reverse Pec Deck
private fun DrawScope.sceneReversePecDeck(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawLeatherPad(Offset(cx, 92f), Offset(cx, 166f), 40f)
    drawAthleticHead(Offset(cx, 72f), 13f)
    drawTorsoFront(Offset(cx, 162f), Offset(cx, 98f), accent = accent, highlightLats = true, highlightShoulders = true, glow = t)
    drawMuscularLimb(Offset(cx - 12f, 162f), Offset(cx - 24f, floor - 10f), 16f, 10f, accent)
    drawMuscularLimb(Offset(cx + 12f, 162f), Offset(cx + 24f, floor - 10f), 16f, 10f, accent)
    val spread = lerpF(22f, 102f, t)
    val lHand = Offset(cx - spread, 106f); val rHand = Offset(cx + spread, 106f)
    drawMuscularLimb(Offset(cx - 24f, 102f), lHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx + 24f, 102f), rHand, 13f, 9f, accent, isActive = true, glowIntensity = t)
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 32f, 126f), Offset(cx - 98f, 126f), accent)
        drawTrajectoryGuide(Offset(cx + 32f, 126f), Offset(cx + 98f, 126f), accent)
    }
}

// 17. Standing Dumbbell / Cable Bicep Curl
private fun DrawScope.sceneStandingCurl(t: Float, accent: androidx.compose.ui.graphics.Color, isCable: Boolean, guides: Boolean) {
    val floor = 226f
    if (isCable) {
        drawSteelTube(Offset(266f, 38f), Offset(266f, floor), 12f)
        drawPulleyWheel(Offset(260f, floor - 24f), 8f, accent)
    }
    val hip = Offset(164f, 146f); val sh = Offset(162f, 80f)
    drawMuscularLimb(hip, Offset(162f, floor - 10f), 20f, 13f, accent)
    drawShoe(Offset(162f, floor - 10f))
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))

    val elbow = Offset(sh.x + 8f, sh.y + 38f)
    val ang = lerpF(78f, -64f, t) * (PI / 180.0).toFloat()
    val hand = Offset(elbow.x + cos(ang) * 44f, elbow.y + sin(ang) * 44f)
    if (isCable) drawCable(listOf(Offset(260f, floor - 24f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(elbow.x + 36f, elbow.y + 30f), Offset(elbow.x + 42f, elbow.y - 32f), accent)
    drawMuscularLimb(sh, elbow, 15f, 12f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 12f, 9f, accent)
    drawChromeDumbbell(hand, 1.05f, accent)
}

// 18. Preacher Curl Machine
private fun DrawScope.scenePreacherCurl(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(132f, 166f), Offset(132f, floor), 10f)
    drawLeatherPad(Offset(102f, 166f), Offset(152f, 166f), 14f)
    drawSteelTube(Offset(196f, 126f), Offset(196f, floor), 10f)
    drawLeatherPad(Offset(172f, 108f), Offset(214f, 148f), 14f)

    val hip = Offset(124f, 154f); val sh = Offset(146f, 94f)
    drawMuscularLimb(hip, Offset(164f, floor - 10f), 18f, 12f, accent)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 4f, sh.y - 24f))

    val elbow = Offset(192f, 124f)
    val ang = lerpF(28f, -88f, t) * (PI / 180.0).toFloat()
    val hand = Offset(elbow.x + cos(ang) * 44f, elbow.y + sin(ang) * 44f)
    if (guides) drawTrajectoryGuide(Offset(238f, 134f), Offset(208f, 82f), accent)
    drawMuscularLimb(sh, elbow, 15f, 12f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(elbow, hand, 12f, 9f, accent)
    drawCircle(accent, 7f, hand)
}

// 19. Leg Press 45° Machine
private fun DrawScope.sceneLegPress(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    // Angled track rails
    drawSteelTube(Offset(146f, floor - 24f), Offset(286f, 64f), 11f)
    drawLeatherPad(Offset(86f, 128f), Offset(138f, 198f), 18f)
    drawLeatherPad(Offset(132f, 198f), Offset(166f, 192f), 14f)

    val hip = Offset(134f, 184f); val sh = Offset(98f, 136f)
    val foot = lerpPt(Offset(192f, 146f), Offset(248f, 90f), t)
    val knee = lerpPt(Offset(156f, 118f), Offset(192f, 134f), t)

    // Sled plate
    drawLeatherPad(Offset(foot.x - 10f, foot.y - 32f), Offset(foot.x + 28f, foot.y + 12f), 12f)
    drawBarbellPlate(Offset(foot.x + 26f, foot.y - 24f), 14f, accent)

    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x - 14f, sh.y - 22f))
    if (guides) drawTrajectoryGuide(Offset(204f, 162f), Offset(260f, 106f), accent)
    drawMuscularLimb(hip, knee, 22f, 16f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 15f, 11f, accent)
    drawCircle(androidx.compose.ui.graphics.Color(0xFFF4728C), 5.5f, knee)
}

// 20. Hack Squat Machine
private fun DrawScope.sceneHackSquat(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(124f, floor - 16f), Offset(234f, 38f), 11f)
    val slide = lerpF(0f, 44f, t)
    val hip = Offset(162f - slide * 0.55f, 128f + slide)
    val sh = Offset(194f - slide * 0.55f, 76f + slide)
    val foot = Offset(128f, floor - 16f)
    val knee = lerpPt(Offset(152f, 174f), Offset(168f, 156f), t)

    drawLeatherPad(Offset(hip.x + 12f, hip.y), Offset(sh.x + 12f, sh.y), 14f)
    drawTorsoSide(hip, sh, accent, facingRight = false)
    drawAthleticHead(Offset(sh.x - 4f, sh.y - 24f))
    drawMuscularLimb(hip, knee, 21f, 15f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 14f, 10f, accent)
    if (guides) drawTrajectoryGuide(Offset(234f, 82f), Offset(206f, 134f), accent)
}

// 21. Goblet Squat / Smith Machine Squat
private fun DrawScope.sceneSquat(t: Float, accent: androidx.compose.ui.graphics.Color, isSmith: Boolean, guides: Boolean) {
    val floor = 226f
    if (isSmith) {
        drawSteelTube(Offset(180f, 18f), Offset(180f, floor), 8f)
    }
    val foot = Offset(180f, floor - 10f)
    val hip = lerpPt(Offset(180f, 136f), Offset(138f, 178f), t)
    val knee = lerpPt(Offset(182f, 178f), Offset(206f, 174f), t)
    val sh = lerpPt(Offset(182f, 74f), Offset(166f, 118f), t)

    drawMuscularLimb(knee, foot, 14f, 10f, accent)
    drawShoe(foot)
    drawMuscularLimb(hip, knee, 21f, 16f, accent, isActive = true, glowIntensity = t)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 4f, sh.y - 24f))
    if (isSmith) {
        drawBarbellPlate(Offset(sh.x, sh.y + 4f), 17f, accent)
    } else {
        val db = Offset(sh.x + 22f, sh.y + 16f)
        drawMuscularLimb(sh, db, 11f, 8f, accent)
        drawChromeDumbbell(db, 1.0f, accent)
    }
    if (guides) drawTrajectoryGuide(Offset(124f, 118f), Offset(124f, 174f), accent)
}

// 22. Leg Extension Machine
private fun DrawScope.sceneLegExtension(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(124f, 152f), Offset(124f, floor), 10f)
    drawLeatherPad(Offset(96f, 86f), Offset(96f, 156f), 16f)
    drawLeatherPad(Offset(98f, 154f), Offset(168f, 154f), 15f)
    drawWeightStack(xLeft = 42f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)

    val hip = Offset(118f, 142f); val sh = Offset(108f, 84f); val knee = Offset(170f, 142f)
    val ang = lerpF(86f, 4f, t) * (PI / 180.0).toFloat()
    val foot = Offset(knee.x + cos(ang) * 56f, knee.y + sin(ang) * 56f)

    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))
    drawMuscularLimb(hip, knee, 22f, 16f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 15f, 11f, accent)
    drawCircle(accent, 9f, foot) // ankle roller pad
    if (guides) drawTrajectoryGuide(Offset(192f, 200f), Offset(228f, 148f), accent)
}

// 23. Seated Leg Curl Machine
private fun DrawScope.sceneSeatedLegCurl(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(96f, 86f), Offset(96f, 156f), 16f)
    drawLeatherPad(Offset(98f, 154f), Offset(168f, 154f), 15f)
    drawWeightStack(xLeft = 42f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)

    val hip = Offset(118f, 142f); val sh = Offset(108f, 84f); val knee = Offset(170f, 142f)
    val ang = lerpF(10f, 94f, t) * (PI / 180.0).toFloat()
    val foot = Offset(knee.x + cos(ang) * 56f, knee.y + sin(ang) * 56f)

    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))
    drawMuscularLimb(hip, knee, 22f, 16f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 15f, 11f, accent, isActive = true, glowIntensity = t * 0.7f)
    drawCircle(accent, 9f, foot)
    if (guides) drawTrajectoryGuide(Offset(230f, 154f), Offset(192f, 204f), accent)
}

// 24. Lying Leg Curl Machine
private fun DrawScope.sceneLyingLegCurl(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(94f, 146f), Offset(224f, 156f), 16f)
    drawSteelTube(Offset(116f, 156f), Offset(116f, floor), 10f)
    drawSteelTube(Offset(204f, 162f), Offset(204f, floor), 10f)

    val sh = Offset(114f, 134f); val hip = Offset(174f, 142f); val knee = Offset(226f, 150f)
    val ang = lerpF(4f, -92f, t) * (PI / 180.0).toFloat()
    val foot = Offset(knee.x + cos(ang) * 54f, knee.y + sin(ang) * 54f)

    drawTorsoSide(hip, sh, accent, facingRight = false)
    drawAthleticHead(Offset(sh.x - 20f, sh.y - 4f), 12f)
    drawMuscularLimb(hip, knee, 21f, 15f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 14f, 10f, accent)
    drawCircle(accent, 8f, foot)
    if (guides) drawTrajectoryGuide(Offset(284f, 144f), Offset(240f, 94f), accent)
}

// 25. Romanian Deadlift (RDL)
private fun DrawScope.sceneRdl(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val foot = Offset(180f, floor - 10f)
    val knee = Offset(178f, floor - 52f)
    val hip = lerpPt(Offset(180f, 128f), Offset(148f, 134f), t)
    val sh = lerpPt(Offset(180f, 66f), Offset(222f, 114f), t)
    drawMuscularLimb(knee, foot, 14f, 10f, accent)
    drawShoe(foot)
    drawMuscularLimb(hip, knee, 21f, 15f, accent, isActive = true, glowIntensity = t)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = t * 0.6f)
    drawAthleticHead(lerpPt(Offset(sh.x, sh.y - 24f), Offset(sh.x + 20f, sh.y - 8f), t))
    val db = Offset(sh.x - 4f, lerpF(132f, 178f, t))
    drawMuscularLimb(sh, db, 11f, 8f, accent)
    drawChromeDumbbell(db, 1.0f, accent)
    if (guides) drawTrajectoryGuide(Offset(208f, 128f), Offset(208f, 182f), accent)
}

// 26. Hip Thrust Machine
private fun DrawScope.sceneHipThrust(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawLeatherPad(Offset(94f, 146f), Offset(128f, 186f), 16f)
    val sh = Offset(124f, 146f)
    val hip = Offset(176f, lerpF(186f, 146f, t))
    val knee = Offset(226f, 154f)
    val ankle = Offset(232f, floor - 10f)

    drawMuscularLimb(knee, ankle, 14f, 10f, accent)
    drawShoe(ankle)
    drawMuscularLimb(hip, knee, 21f, 16f, accent, isActive = true, glowIntensity = t)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = t)
    drawAthleticHead(Offset(sh.x - 18f, sh.y - 12f), 12f)
    drawBarbellPlate(Offset(hip.x, hip.y - 8f), 15f, accent)
    if (guides) drawTrajectoryGuide(Offset(176f, 200f), Offset(176f, 132f), accent)
}

// 27. Hip Abductor Machine (Front View)
private fun DrawScope.sceneHipAbductor(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    drawLeatherPad(Offset(cx, 96f), Offset(cx, 166f), 36f)
    drawAthleticHead(Offset(cx, 72f), 13f)
    drawTorsoFront(Offset(cx, 162f), Offset(cx, 104f), accent = accent)
    val spread = lerpF(18f, 76f, t)
    drawMuscularLimb(Offset(cx - 12f, 162f), Offset(cx - spread, 198f), 18f, 13f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(Offset(cx + 12f, 162f), Offset(cx + spread, 198f), 18f, 13f, accent, isActive = true, glowIntensity = t)
    drawCircle(accent, 9f, Offset(cx - spread, 196f))
    drawCircle(accent, 9f, Offset(cx + spread, 196f))
    if (guides) {
        drawTrajectoryGuide(Offset(cx - 28f, 216f), Offset(cx - 76f, 216f), accent)
        drawTrajectoryGuide(Offset(cx + 28f, 216f), Offset(cx + 76f, 216f), accent)
    }
}

// 28. Standing Calf Raise Machine
private fun DrawScope.sceneCalfRaise(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    val lift = lerpF(0f, 22f, t)
    drawSteelTube(Offset(146f, floor - 10f), Offset(214f, floor - 10f), 14f)
    val toe = Offset(190f, floor - 16f)
    val ankle = Offset(178f, floor - 22f - lift)
    val knee = Offset(178f, floor - 72f - lift)
    val hip = Offset(178f, floor - 124f - lift)
    val sh = Offset(178f, floor - 178f - lift)
    drawLine(accent, Offset(172f, floor - 16f - lift), toe, 9f, cap = StrokeCap.Round)
    drawMuscularLimb(ankle, knee, 14f, 17f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, hip, 16f, 20f, accent)
    drawTorsoSide(hip, sh, accent)
    drawAthleticHead(Offset(sh.x, sh.y - 22f), 12f)
    if (guides) drawTrajectoryGuide(Offset(228f, floor - 26f), Offset(228f, floor - 68f), accent)
}

// 29. Cable Crunch
private fun DrawScope.sceneCableCrunch(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(76f, 24f), Offset(76f, floor), 12f)
    drawPulleyWheel(Offset(82f, 36f), 8f, accent)
    val knee = Offset(202f, floor - 12f); val hip = Offset(208f, floor - 64f)
    val sh = lerpPt(Offset(192f, floor - 124f), Offset(152f, floor - 74f), t)
    drawMuscularLimb(Offset(244f, floor - 12f), knee, 13f, 10f, accent)
    drawMuscularLimb(knee, hip, 19f, 14f, accent)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = t)
    drawAthleticHead(Offset(sh.x - 16f, sh.y - 16f), 12f)
    val hand = Offset(sh.x - 14f, sh.y + 4f)
    drawCable(listOf(Offset(82f, 36f), hand), accent)
    if (guides) drawTrajectoryGuide(Offset(162f, 92f), Offset(132f, 142f), accent)
}

// 30. Ab Crunch Machine
private fun DrawScope.sceneAbCrunchMachine(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawWeightStack(xLeft = 272f, topY = 82f, bottomY = floor - 4f, liftFraction = t, accent = accent)
    drawLeatherPad(Offset(132f, 160f), Offset(188f, 160f), 14f)
    val hip = Offset(150f, 148f)
    val sh = lerpPt(Offset(136f, 86f), Offset(174f, 118f), t)
    drawMuscularLimb(hip, Offset(204f, floor - 12f), 19f, 12f, accent)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = t)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f), 12f)
    drawCircle(accent, 9f, Offset(sh.x + 12f, sh.y + 4f))
    if (guides) drawTrajectoryGuide(Offset(156f, 76f), Offset(196f, 108f), accent)
}

// 31. Captain's Chair Leg Raise
private fun DrawScope.sceneCaptainLegRaise(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 226f
    drawSteelTube(Offset(124f, 52f), Offset(124f, floor), 12f)
    drawLeatherPad(Offset(138f, 66f), Offset(138f, 134f), 14f)
    val sh = Offset(152f, 74f); val hip = Offset(152f, 132f)
    drawTorsoSide(hip, sh, accent, highlightCore = true, glow = t)
    drawAthleticHead(Offset(sh.x + 2f, sh.y - 22f), 12f)
    val knee = lerpPt(Offset(154f, 178f), Offset(202f, 128f), t)
    val foot = lerpPt(Offset(154f, 214f), Offset(208f, 166f), t)
    drawMuscularLimb(hip, knee, 19f, 14f, accent, isActive = true, glowIntensity = t)
    drawMuscularLimb(knee, foot, 13f, 9f, accent)
    if (guides) drawTrajectoryGuide(Offset(214f, 184f), Offset(214f, 122f), accent)
}

// 32. Forearm Plank & Side Plank (Breathing/Core Bracing Pulse)
private fun DrawScope.scenePlank(t: Float, accent: androidx.compose.ui.graphics.Color, isSide: Boolean, guides: Boolean) {
    val floor = 222f
    // Exercise mat
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val brace = lerpF(0f, -4f, t)

    if (!isSide) {
        val toe = Offset(82f, floor - 14f)
        val knee = Offset(138f, floor - 34f + brace * 0.5f)
        val hip = Offset(188f, floor - 52f + brace)
        val sh = Offset(256f, floor - 56f + brace * 0.6f)
        val elbow = Offset(258f, floor - 16f)
        val hand = Offset(292f, floor - 14f)

        drawMuscularLimb(toe, knee, 11f, 14f, accent)
        drawMuscularLimb(knee, hip, 15f, 19f, accent)
        drawTorsoSide(hip, sh, accent, highlightCore = true, glow = 0.55f + t * 0.45f)
        drawAthleticHead(Offset(sh.x + 22f, sh.y - 4f), 12f)
        drawMuscularLimb(sh, elbow, 13f, 11f, accent, isActive = true, glowIntensity = 0.35f + t * 0.4f)
        drawMuscularLimb(elbow, hand, 10f, 8f, accent)
        if (guides) drawTrajectoryGuide(Offset(144f, floor - 76f), Offset(238f, floor - 76f), accent)
    } else {
        val foot = Offset(86f, floor - 16f)
        val hip = Offset(172f, floor - 58f + lerpF(0f, -12f, t))
        val sh = Offset(246f, floor - 82f + brace * 0.6f)
        val elbow = Offset(246f, floor - 16f)
        val topHand = Offset(202f, floor - 134f + lerpF(0f, -6f, t))

        drawMuscularLimb(foot, hip, 14f, 19f, accent)
        drawTorsoSide(hip, sh, accent, highlightCore = true, glow = 0.6f + t * 0.4f)
        drawAthleticHead(Offset(sh.x + 18f, sh.y - 16f), 12f)
        drawMuscularLimb(sh, elbow, 12f, 10f, accent)
        drawMuscularLimb(elbow, Offset(280f, floor - 14f), 10f, 8f, accent)
        drawMuscularLimb(sh, topHand, 10f, 8f, accent, isActive = true, glowIntensity = 0.4f + t * 0.4f)
        if (guides) drawTrajectoryGuide(Offset(172f, floor - 82f), Offset(172f, floor - 106f), accent)
    }
}

// 33. Standing Stretches (Chest/Shoulder, Quad/Calf, Neck/Traps)
private fun DrawScope.sceneStretchStanding(t: Float, accent: androidx.compose.ui.graphics.Color, mode: String, guides: Boolean) {
    val floor = 226f
    val cx = 180f
    when (mode) {
        "chest" -> {
            drawSteelTube(Offset(118f, 34f), Offset(118f, floor), 10f)
            val hip = Offset(178f, 144f)
            val sh = Offset(lerpF(180f, 196f, t), 80f)
            drawMuscularLimb(hip, Offset(172f, floor - 10f), 19f, 12f, accent)
            drawShoe(Offset(172f, floor - 10f))
            drawTorsoSide(hip, sh, accent, highlightChest = true, glow = 0.4f + t * 0.6f)
            drawAthleticHead(Offset(sh.x + 4f, sh.y - 24f))
            val elbow = Offset(132f, sh.y + 8f)
            drawMuscularLimb(sh, elbow, 13f, 10f, accent, isActive = true, glowIntensity = 0.4f + t * 0.5f)
            drawMuscularLimb(elbow, Offset(122f, sh.y - 26f), 10f, 8f, accent)
            if (guides) drawTrajectoryGuide(Offset(198f, 94f), Offset(228f, 94f), accent)
        }
        "quad" -> {
            val hip = Offset(176f, 134f)
            val sh = Offset(176f, 70f)
            val standFoot = Offset(174f, floor - 10f)
            val bentKnee = Offset(164f, 178f)
            val bentFoot = lerpPt(Offset(124f, 162f), Offset(136f, 136f), t)
            drawMuscularLimb(hip, standFoot, 19f, 12f, accent)
            drawShoe(standFoot)
            drawMuscularLimb(hip, bentKnee, 19f, 14f, accent, isActive = true, glowIntensity = 0.45f + t * 0.55f)
            drawMuscularLimb(bentKnee, bentFoot, 13f, 9f, accent)
            drawTorsoSide(hip, sh, accent)
            drawAthleticHead(Offset(sh.x + 2f, sh.y - 24f))
            drawMuscularLimb(sh, bentFoot, 11f, 8f, accent)
            if (guides) drawTrajectoryGuide(Offset(114f, 172f), Offset(126f, 134f), accent)
        }
        else -> { // neck & traps
            drawAthleticHead(Offset(cx + lerpF(0f, 12f, t), 64f + lerpF(0f, 4f, t)), 14f)
            drawTorsoFront(Offset(cx, 156f), Offset(cx, 92f), shoulderHalfW = 28f, accent = accent, highlightShoulders = true, glow = 0.45f + t * 0.55f)
            drawMuscularLimb(Offset(cx - 12f, 156f), Offset(cx - 22f, floor - 10f), 16f, 10f, accent)
            drawMuscularLimb(Offset(cx + 12f, 156f), Offset(cx + 22f, floor - 10f), 16f, 10f, accent)
            drawMuscularLimb(Offset(cx - 26f, 94f), Offset(cx - 32f, 146f), 12f, 9f, accent)
            drawMuscularLimb(Offset(cx + 26f, 94f), Offset(cx + 12f, 62f), 12f, 9f, accent, isActive = true, glowIntensity = 0.5f + t * 0.4f)
            if (guides) drawTrajectoryGuide(Offset(cx - 2f, 44f), Offset(cx + 22f, 54f), accent)
        }
    }
}

// 34. Floor Back / Lat / Lower-Back Stretches (Child's Pose & Cat-Cow)
private fun DrawScope.sceneStretchFloorBack(t: Float, accent: androidx.compose.ui.graphics.Color, isCatCow: Boolean, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    if (!isCatCow) {
        // Child's pose reaching forward
        val ankle = Offset(86f, floor - 14f)
        val knee = Offset(146f, floor - 16f)
        val hip = lerpPt(Offset(118f, floor - 48f), Offset(104f, floor - 34f), t)
        val sh = lerpPt(Offset(178f, floor - 64f), Offset(198f, floor - 36f), t)
        val hand = Offset(268f, floor - 14f)
        drawMuscularLimb(ankle, knee, 13f, 15f, accent)
        drawMuscularLimb(knee, hip, 18f, 14f, accent)
        drawTorsoSide(hip, sh, accent, highlightBack = true, glow = 0.4f + t * 0.6f)
        drawAthleticHead(Offset(sh.x + 18f, sh.y + 4f), 11f)
        drawMuscularLimb(sh, hand, 12f, 8f, accent, isActive = true, glowIntensity = 0.35f + t * 0.5f)
        if (guides) drawTrajectoryGuide(Offset(186f, floor - 76f), Offset(214f, floor - 46f), accent)
    } else {
        // Cat-Cow spine mobility
        val knee = Offset(128f, floor - 14f)
        val hip = Offset(128f, floor - 68f)
        val hand = Offset(238f, floor - 14f)
        val sh = Offset(234f, floor - 68f)
        val spineMid = Offset(182f, lerpF(floor - 54f, floor - 96f, t))
        drawMuscularLimb(knee, hip, 17f, 14f, accent)
        drawMuscularLimb(hip, spineMid, 17f, 15f, accent, isActive = true, glowIntensity = 0.4f + t * 0.6f)
        drawMuscularLimb(spineMid, sh, 15f, 16f, accent, isActive = true, glowIntensity = 0.4f + t * 0.6f)
        drawMuscularLimb(sh, hand, 12f, 9f, accent)
        drawAthleticHead(Offset(sh.x + 20f, sh.y + lerpF(-8f, 10f, t)), 11f)
        if (guides) drawTrajectoryGuide(Offset(182f, floor - 52f), Offset(182f, floor - 102f), accent)
    }
}

// 35. Floor Seated Hamstring & Hip Stretch
private fun DrawScope.sceneStretchFloorLeg(t: Float, accent: androidx.compose.ui.graphics.Color, guides: Boolean) {
    val floor = 222f
    drawLeatherPad(Offset(46f, floor - 4f), Offset(314f, floor - 4f), 8f)
    val hip = Offset(118f, floor - 18f)
    val knee = Offset(192f, floor - 18f)
    val foot = Offset(260f, floor - 18f)
    val sh = lerpPt(Offset(118f, floor - 82f), Offset(168f, floor - 54f), t)
    val hand = lerpPt(Offset(172f, floor - 54f), Offset(248f, floor - 24f), t)

    drawMuscularLimb(hip, knee, 20f, 15f, accent, isActive = true, glowIntensity = 0.45f + t * 0.55f)
    drawMuscularLimb(knee, foot, 14f, 10f, accent)
    drawTorsoSide(hip, sh, accent, highlightBack = true, glow = 0.3f + t * 0.4f)
    drawAthleticHead(Offset(sh.x + 12f, sh.y - 16f), 11f)
    drawMuscularLimb(sh, hand, 11f, 8f, accent)
    if (guides) drawTrajectoryGuide(Offset(182f, floor - 72f), Offset(244f, floor - 36f), accent)
}
