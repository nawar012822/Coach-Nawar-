package com.example.ui.components

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope

/**
 * Data-driven side-view athlete rig.
 * كل تمرين له وضع بداية (a) ووضع نهاية (b) خاصين به، والرسم بيتحرك بينهم حسب t (0..1).
 * إضافة تمرين جديد = إضافة سطر بيانات هنا + سطر في ExtraExerciseSeed، من غير كود رسم جديد.
 */
private data class RigPose(
    val hip: Offset,
    val shoulder: Offset,
    val knee: Offset,
    val ankle: Offset,
    val elbow: Offset,
    val wrist: Offset
)

private enum class RigProp { NONE, BARBELL, DUMBBELL }
private enum class RigFocus { CHEST, BACK, CORE, LEGS, SHOULDER }

private data class RigSpec(
    val a: RigPose,
    val b: RigPose,
    val focus: RigFocus,
    val prop: RigProp = RigProp.NONE,
    val propDy: Float = 0f,
    val mat: Boolean = false,
    val barFrom: Offset? = null,
    val barTo: Offset? = null,
    val guideFromHip: Boolean = false
)

private fun pose(
    hx: Float, hy: Float, sx: Float, sy: Float, kx: Float, ky: Float,
    ax: Float, ay: Float, ex: Float, ey: Float, wx: Float, wy: Float
) = RigPose(Offset(hx, hy), Offset(sx, sy), Offset(kx, ky), Offset(ax, ay), Offset(ex, ey), Offset(wx, wy))

private val standingTop = pose(184f, 130f, 184f, 66f, 188f, 178f, 182f, 222f, 188f, 104f, 190f, 142f)

private val rigSpecs: Map<String, RigSpec> = mapOf(
    "barbell_back_squat" to RigSpec(
        a = pose(180f, 130f, 178f, 66f, 182f, 178f, 180f, 222f, 166f, 84f, 164f, 66f),
        b = pose(158f, 172f, 196f, 108f, 216f, 174f, 178f, 222f, 182f, 124f, 188f, 102f),
        focus = RigFocus.LEGS, prop = RigProp.BARBELL, guideFromHip = true
    ),
    "conventional_deadlift" to RigSpec(
        a = pose(150f, 152f, 206f, 114f, 198f, 178f, 180f, 222f, 208f, 150f, 208f, 184f),
        b = standingTop,
        focus = RigFocus.BACK, prop = RigProp.BARBELL, propDy = 12f
    ),
    "barbell_rdl" to RigSpec(
        a = standingTop,
        b = pose(136f, 142f, 206f, 118f, 182f, 176f, 176f, 222f, 210f, 150f, 212f, 176f),
        focus = RigFocus.LEGS, prop = RigProp.BARBELL, propDy = 12f, guideFromHip = true
    ),
    "pull_up" to RigSpec(
        a = pose(186f, 150f, 188f, 92f, 196f, 192f, 184f, 214f, 192f, 66f, 190f, 38f),
        b = pose(188f, 124f, 188f, 66f, 198f, 166f, 186f, 198f, 172f, 82f, 190f, 38f),
        focus = RigFocus.BACK,
        barFrom = Offset(130f, 36f), barTo = Offset(250f, 36f)
    ),
    "push_up" to RigSpec(
        a = pose(160f, 186f, 250f, 164f, 112f, 204f, 66f, 222f, 252f, 194f, 252f, 222f),
        b = pose(160f, 212f, 250f, 206f, 112f, 218f, 66f, 223f, 226f, 206f, 252f, 222f),
        focus = RigFocus.CHEST, mat = true
    ),
    "parallel_bar_dip" to RigSpec(
        a = pose(176f, 138f, 182f, 70f, 192f, 178f, 176f, 200f, 181f, 96f, 180f, 120f),
        b = pose(178f, 166f, 184f, 100f, 196f, 200f, 178f, 222f, 156f, 106f, 180f, 120f),
        focus = RigFocus.CHEST,
        barFrom = Offset(150f, 120f), barTo = Offset(212f, 120f)
    ),
    "barbell_overhead_press" to RigSpec(
        a = pose(180f, 130f, 180f, 66f, 182f, 178f, 180f, 222f, 194f, 92f, 188f, 66f),
        b = pose(180f, 130f, 180f, 66f, 182f, 178f, 180f, 222f, 184f, 40f, 184f, 12f),
        focus = RigFocus.SHOULDER, prop = RigProp.BARBELL
    ),
    "glute_bridge" to RigSpec(
        a = pose(180f, 212f, 104f, 214f, 222f, 168f, 238f, 222f, 140f, 216f, 174f, 218f),
        b = pose(176f, 166f, 104f, 212f, 222f, 168f, 238f, 222f, 140f, 216f, 174f, 218f),
        focus = RigFocus.LEGS, mat = true, guideFromHip = true
    ),
    "floor_crunch" to RigSpec(
        a = pose(190f, 212f, 120f, 206f, 236f, 168f, 262f, 222f, 112f, 180f, 100f, 194f),
        b = pose(190f, 212f, 146f, 160f, 236f, 168f, 262f, 222f, 150f, 134f, 134f, 150f),
        focus = RigFocus.CORE, mat = true
    ),
    "standing_calf_raise_bw" to RigSpec(
        a = pose(180f, 128f, 178f, 64f, 182f, 176f, 180f, 222f, 180f, 98f, 180f, 132f),
        b = pose(180f, 114f, 178f, 50f, 183f, 162f, 184f, 208f, 180f, 84f, 180f, 118f),
        focus = RigFocus.LEGS, guideFromHip = true
    ),
    "dumbbell_shrug" to RigSpec(
        a = pose(180f, 130f, 178f, 68f, 182f, 178f, 180f, 222f, 182f, 102f, 182f, 140f),
        b = pose(180f, 130f, 178f, 58f, 182f, 178f, 180f, 222f, 182f, 94f, 182f, 130f),
        focus = RigFocus.SHOULDER, prop = RigProp.DUMBBELL, propDy = 10f
    ),
    "bodyweight_squat" to RigSpec(
        a = pose(180f, 130f, 178f, 66f, 182f, 178f, 180f, 222f, 196f, 80f, 214f, 82f),
        b = pose(158f, 172f, 190f, 112f, 216f, 174f, 178f, 222f, 206f, 118f, 224f, 116f),
        focus = RigFocus.LEGS, guideFromHip = true
    )
)

fun hasRigScene(exerciseId: String): Boolean = rigSpecs.containsKey(exerciseId)

/** يرسم تمرين من الـ rig. لو الـ id مش موجود بيرجع false عشان الكود المستدعي يتصرف. */
fun DrawScope.drawRigExercise(exerciseId: String, t: Float, accent: Color, guides: Boolean): Boolean {
    val spec = rigSpecs[exerciseId] ?: return false
    val floor = 226f

    if (spec.mat) {
        drawLeatherPad(Offset(40f, floor + 4f), Offset(320f, floor + 4f), 8f)
    } else {
        drawSteelTube(Offset(40f, floor + 8f), Offset(320f, floor + 8f), 4f)
    }
    if (spec.barFrom != null && spec.barTo != null) {
        drawSteelTube(spec.barFrom, spec.barTo, 7f)
    }

    val hip = lerpPt(spec.a.hip, spec.b.hip, t)
    val shoulder = lerpPt(spec.a.shoulder, spec.b.shoulder, t)
    val knee = lerpPt(spec.a.knee, spec.b.knee, t)
    val ankle = lerpPt(spec.a.ankle, spec.b.ankle, t)
    val elbow = lerpPt(spec.a.elbow, spec.b.elbow, t)
    val wrist = lerpPt(spec.a.wrist, spec.b.wrist, t)

    val legsOn = spec.focus == RigFocus.LEGS
    val armsOn = spec.focus == RigFocus.CHEST || spec.focus == RigFocus.BACK || spec.focus == RigFocus.SHOULDER
    val glow = 0.35f + 0.55f * t

    drawMuscularLimb(hip, knee, 20f, 15f, accent, isActive = legsOn, glowIntensity = glow)
    drawMuscularLimb(knee, ankle, 14f, 10f, accent)
    drawShoe(ankle)

    drawTorsoSide(
        hip, shoulder, accent,
        highlightChest = spec.focus == RigFocus.CHEST || spec.focus == RigFocus.SHOULDER,
        highlightBack = spec.focus == RigFocus.BACK,
        highlightCore = spec.focus == RigFocus.CORE,
        glow = glow
    )

    val torso = shoulder - hip
    val len = torso.getDistance().coerceAtLeast(1f)
    drawAthleticHead(shoulder + torso * (26f / len))

    drawMuscularLimb(shoulder, elbow, 13f, 11f, accent, isActive = armsOn, glowIntensity = glow)
    drawMuscularLimb(elbow, wrist, 10f, 8f, accent)

    val propCenter = Offset(wrist.x, wrist.y + spec.propDy)
    when (spec.prop) {
        RigProp.BARBELL -> drawBarbellPlate(propCenter, 17f, accent)
        RigProp.DUMBBELL -> drawChromeDumbbell(propCenter, 1f, accent)
        RigProp.NONE -> Unit
    }

    if (guides) {
        if (spec.guideFromHip) {
            drawTrajectoryGuide(spec.a.hip, spec.b.hip, accent)
        } else {
            drawTrajectoryGuide(spec.a.wrist, spec.b.wrist, accent)
        }
    }
    return true
}

/** رسم محايد لأي id غير معروف بدل ما يظهر شرح تمرين تاني غلط. */
fun DrawScope.drawNeutralStanding(accent: Color) {
    val pose = standingTop
    drawSteelTube(Offset(40f, 234f), Offset(320f, 234f), 4f)
    drawMuscularLimb(pose.hip, pose.knee, 20f, 15f, accent)
    drawMuscularLimb(pose.knee, pose.ankle, 14f, 10f, accent)
    drawShoe(pose.ankle)
    drawTorsoSide(pose.hip, pose.shoulder, accent, glow = 0.3f)
    drawAthleticHead(Offset(pose.shoulder.x, pose.shoulder.y - 26f))
    drawMuscularLimb(pose.shoulder, pose.elbow, 13f, 11f, accent)
    drawMuscularLimb(pose.elbow, pose.wrist, 10f, 8f, accent)
}
