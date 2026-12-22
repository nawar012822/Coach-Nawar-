package com.example.ui.components

import android.content.Context
import coil.ImageLoader
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.disk.DiskCache
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.local.SeedData
import java.io.File
import kotlinx.coroutines.delay

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.rememberCoroutineScope
import com.example.R
import com.example.ai.EgyptianVoiceCoach
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/** Returns a cohesive dark-slate + sky-blue studio anatomical illustration for each exact machine. */
fun exactStudioPhotoForExercise(exerciseId: String): Int? = when (exerciseId) {
    "chest_press_machine" -> R.drawable.img_ex_chest_press_blue_1797770792898
    "dumbbell_bench_press" -> R.drawable.img_ex_dumbbell_bench_1797770776363
    "incline_chest_press" -> R.drawable.img_ex_incline_press_1797770705460
    "pec_deck_fly" -> R.drawable.img_ex_pec_deck_1797770706360
    "shoulder_press_machine" -> R.drawable.img_ex_shoulder_press_1797770704606
    "lateral_raise_dumbbell" -> R.drawable.img_ex_lateral_raise_1797770705440
    "lateral_raise_cable" -> R.drawable.img_ex_cable_lateral_raise_1797770796494
    "tricep_pushdown" -> R.drawable.img_ex_tricep_pushdown_1797770705387
    "overhead_tricep_cable" -> R.drawable.img_ex_overhead_tricep_1797770795667
    "lat_pulldown" -> R.drawable.img_ex_lat_pulldown_blue_1797770793764
    "assisted_pullup" -> R.drawable.img_ex_assisted_pullup_1797770776419
    "seated_cable_row" -> R.drawable.img_ex_seated_cable_row_1797770689616
    "chest_supported_row" -> R.drawable.img_ex_chest_supported_row_1797770722312
    "face_pull" -> R.drawable.img_ex_face_pull_1797770689659
    "reverse_pec_deck" -> R.drawable.img_ex_reverse_pec_deck_1797770776256
    "dumbbell_bicep_curl" -> R.drawable.img_ex_dumbbell_curl_1797770689595
    "preacher_curl_machine" -> R.drawable.img_ex_preacher_curl_1797770775519
    "back_extension" -> R.drawable.img_ex_back_extension_1797770688357
    "leg_press" -> R.drawable.img_ex_leg_press_blue_1797770794209
    "leg_extension" -> R.drawable.img_ex_leg_extension_1797770723249
    "seated_leg_curl" -> R.drawable.img_ex_seated_leg_curl_1797770723301
    "calf_raise_machine" -> R.drawable.img_ex_calf_raise_1797770723141
    "cable_crunch" -> R.drawable.img_ex_cable_crunch_v2_1797770724415
    "ab_crunch_machine" -> R.drawable.img_ex_ab_crunch_machine_1797770794165
    "hanging_leg_raise" -> R.drawable.img_ex_hanging_leg_raise_1797770778027
    "plank_hold" -> R.drawable.img_ex_plank_hold_1797770722290
    "side_plank" -> R.drawable.img_ex_side_plank_1797770776862
    else -> null
}

/**
 * Dedicated Coil loader for Free Exercise DB illustrations.
 *
 * Using filesDir instead of cacheDir keeps downloaded frames across ordinary OS cache cleanup.
 * Both start/end frames are requested when the exercise player opens and remain disk-cached.
 */
private object FreeExerciseDbImageLoader {
    @Volatile
    private var instance: ImageLoader? = null

    fun get(context: Context): ImageLoader {
        instance?.let { return it }
        return synchronized(this) {
            instance ?: run {
                val appContext = context.applicationContext
                ImageLoader.Builder(appContext)
                    .respectCacheHeaders(false)
                    .diskCache {
                        val directory = File(appContext.filesDir, "free_exercise_db_image_cache")
                        if (!directory.exists()) directory.mkdirs()
                        DiskCache.Builder()
                            .directory(directory)
                            .maxSizeBytes(128L * 1024L * 1024L)
                            .build()
                    }
                    .build()
                    .also { instance = it }
            }
        }
    }
}

/**
 * Interactive dual-keyframe coaching player showing HOW to use each gym machine:
 * - Cross-fades smoothly between real START and PEAK studio illustrations when both exist
 * - Draws an animated directional travel path + moving bead showing pull/push vector
 * - Displays interactive numbered pins (1 = grip/start, 2 = exact chest/body target, 3 = posture)
 * - Offers a clickable Start vs Peak frame comparison strip below the stage
 * - Includes built-in offline Arabic voice coaching via Android TextToSpeech
 */
@Composable
fun ExerciseAnimationPlayer(
    exerciseId: String,
    muscleGroupAr: String,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val remoteImageLoader = remember(context) { FreeExerciseDbImageLoader.get(context) }
    val remoteStartUrl = remember(exerciseId) { SeedData.freeExerciseDbImageUrl(exerciseId, 0) }
    val remoteEndUrl = remember(exerciseId) { SeedData.freeExerciseDbImageUrl(exerciseId, 1) }
    val remoteStartRequest = remember(context, remoteStartUrl) {
        remoteStartUrl?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .crossfade(150)
                .build()
        }
    }
    val remoteEndRequest = remember(context, remoteEndUrl) {
        remoteEndUrl?.let { url ->
            ImageRequest.Builder(context)
                .data(url)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .diskCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .crossfade(150)
                .build()
        }
    }
    // Both requests begin together, so the two frames can be cached on the first online visit.
    val remoteStartPainter = rememberAsyncImagePainter(
        model = remoteStartRequest,
        imageLoader = remoteImageLoader
    )
    val remoteEndPainter = rememberAsyncImagePainter(
        model = remoteEndRequest,
        imageLoader = remoteImageLoader
    )
    val remoteStartReady = remoteStartPainter.state is AsyncImagePainter.State.Success
    val remoteEndReady = remoteEndPainter.state is AsyncImagePainter.State.Success
    var showRemoteEndFrame by remember(exerciseId) { mutableStateOf(false) }

    LaunchedEffect(exerciseId, remoteStartUrl, remoteEndUrl) {
        showRemoteEndFrame = false
        if (remoteStartUrl == null || remoteEndUrl == null) return@LaunchedEffect
        while (true) {
            delay(1_200L)
            showRemoteEndFrame = !showRemoteEndFrame
        }
    }

    val remoteFramePainter = when {
        showRemoteEndFrame && remoteEndReady -> remoteEndPainter
        !showRemoteEndFrame && remoteStartReady -> remoteStartPainter
        remoteStartReady -> remoteStartPainter
        remoteEndReady -> remoteEndPainter
        else -> null
    }

    val peakPhoto = remember(exerciseId) { exactStudioPhotoForExercise(exerciseId) }
    val startPhoto = remember(exerciseId) { startStudioPhotoForExercise(exerciseId) }
    val hasDualKeyframes = startPhoto != null && peakPhoto != null
    val setupGuide = remember(exerciseId, muscleGroupAr) {
        setupGuideForExercise(exerciseId, muscleGroupAr)
    }

    var showHotspots by remember(exerciseId) { mutableStateOf(true) }
    var selectedPinNumber by remember(exerciseId) { mutableIntStateOf(2) }
    var useKinematicView by remember(exerciseId) { mutableStateOf(false) }
    var isPlaying by remember(exerciseId) { mutableStateOf(true) }
    var speed by remember(exerciseId) { mutableFloatStateOf(1.0f) }
    var cycleProgress by remember(exerciseId) { mutableFloatStateOf(0f) }
    var repCount by remember(exerciseId) { mutableIntStateOf(1) }

    // Natural Egyptian Arabic Voice Coach (Gemini 3.1 Flash TTS + ar-EG offline fallback)
    val voiceScope = rememberCoroutineScope()
    var isSpeaking by remember(exerciseId) { mutableStateOf(false) }
    var voiceStatusMessage by remember(exerciseId) { mutableStateOf<String?>(null) }
    val voiceCoach = remember(context) { EgyptianVoiceCoach(context) }
    DisposableEffect(voiceCoach, exerciseId) {
        onDispose {
            voiceCoach.stop()
            isSpeaking = false
            voiceStatusMessage = null
        }
    }
    DisposableEffect(Unit) {
        onDispose { voiceCoach.release() }
    }

    LaunchedEffect(isPlaying, speed, exerciseId) {
        if (!isPlaying) return@LaunchedEffect
        var lastNanos = 0L
        while (true) {
            withFrameNanos { nanos ->
                if (lastNanos != 0L) {
                    val deltaSec = (nanos - lastNanos) / 1_000_000_000f
                    val cycleDuration = 3.6f / speed
                    var next = cycleProgress + (deltaSec / cycleDuration)
                    if (next >= 1f) {
                        next -= 1f
                        repCount += 1
                    }
                    cycleProgress = next
                }
                lastNanos = nanos
            }
        }
    }

    // Hold briefly at Start (0..0.14) and Peak (0.46..0.64) so users clearly study both poses
    val t = remember(cycleProgress) { computeDualKeyframeFactor(cycleProgress) }
    val isAtPeak = t >= 0.5f

    val (phaseLabel, phaseColor, breathingCue) = when {
        cycleProgress < 0.14f -> Triple("١. وضع البداية", Color(0xFF38BDF8), "شهيق • جهّز جسمك")
        cycleProgress < 0.46f -> Triple("٢. ${setupGuide.actionAr}", Color(0xFF5B9BFF), "زفير • اطرد النفس")
        cycleProgress < 0.64f -> Triple("٣. نقطة الوصول والعصر", Color(0xFF34D399), "اثبت ثانية واحدة")
        else -> Triple("٤. رجوع بطيء", Color(0xFF38BDF8), "شهيق • تحكّم بالوزن")
    }

    val selectedPin = remember(selectedPinNumber, setupGuide) {
        setupGuide.pins.firstOrNull { it.number == selectedPinNumber } ?: setupGuide.pins.first()
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = SurfaceCard,
            border = BorderStroke(1.2.dp, phaseColor.copy(alpha = 0.5f)),
            shadowElevation = 6.dp
        ) {
            Column {
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .background(Color(0xFF131720))
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                ) {
                    val stageWidth = maxWidth
                    val stageHeight = maxHeight

                    val showingRemoteFrame = !useKinematicView && remoteFramePainter != null

                    if (!showingRemoteFrame) {
                        if (peakPhoto != null && !useKinematicView) {
                        if (hasDualKeyframes) {
                            // Real Start-pose illustration cross-faded cleanly with real Peak-pose illustration
                            Image(
                                painter = painterResource(id = startPhoto),
                                contentDescription = "وضع البداية لتمرين $muscleGroupAr",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = (1f - t).coerceIn(0f, 1f) }
                            )
                            Image(
                                painter = painterResource(id = peakPhoto),
                                contentDescription = "نقطة الوصول والعصر لتمرين $muscleGroupAr",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { alpha = t.coerceIn(0f, 1f) }
                            )
                        } else {
                            // Fallback for exercises that have Peak studio art only (still shows path + pins)
                            Image(
                                painter = painterResource(id = peakPhoto),
                                contentDescription = "شرح استخدام جهاز $muscleGroupAr",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }

                        // Subtle vignette + crisp directional travel path & moving bead
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        Color(0x700D0F14),
                                        Color.Transparent,
                                        Color.Transparent,
                                        Color(0xC20D0F14)
                                    )
                                )
                            )
                            if (showHotspots) {
                                val p = setupGuide.pathGuide
                                val start = Offset(size.width * p.startX, size.height * p.startY)
                                val end = Offset(size.width * p.endX, size.height * p.endY)
                                // Dashed vector guide path
                                drawLine(
                                    color = Color(0xCCFFFFFF),
                                    start = start,
                                    end = end,
                                    strokeWidth = 3.dp.toPx(),
                                    cap = StrokeCap.Round,
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f)
                                )
                                // Crisp arrowhead at the stop target
                                val angle = atan2(end.y - start.y, end.x - start.x)
                                val headLen = 13.dp.toPx()
                                val arrowPath = Path().apply {
                                    moveTo(end.x, end.y)
                                    lineTo(
                                        end.x - headLen * cos(angle - 0.55f),
                                        end.y - headLen * sin(angle - 0.55f)
                                    )
                                    lineTo(
                                        end.x - headLen * cos(angle + 0.55f),
                                        end.y - headLen * sin(angle + 0.55f)
                                    )
                                    close()
                                }
                                drawPath(arrowPath, color = phaseColor)
                                // Moving glowing guide dot synced to t
                                val bead = Offset(
                                    x = start.x + (end.x - start.x) * t,
                                    y = start.y + (end.y - start.y) * t
                                )
                                drawCircle(
                                    color = phaseColor.copy(alpha = 0.35f),
                                    radius = 15.dp.toPx(),
                                    center = bead
                                )
                                drawCircle(
                                    color = phaseColor,
                                    radius = 7.dp.toPx(),
                                    center = bead
                                )
                                drawCircle(
                                    color = Color.White,
                                    radius = 3.dp.toPx(),
                                    center = bead
                                )
                            }
                        }

                        // Interactive Numbered Hotspot Pins directly on the machine image
                        if (showHotspots) {
                            setupGuide.pins.forEach { pin ->
                                val isSelected = pin.number == selectedPinNumber
                                val pinColor = Color(pin.colorHex)
                                val pxOffset = (stageWidth.value * pin.xFraction - 16f).roundToInt()
                                val pyOffset = (stageHeight.value * pin.yFraction - 16f).roundToInt()
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .offset {
                                            IntOffset(
                                                x = (pxOffset * density).roundToInt(),
                                                y = (pyOffset * density).roundToInt()
                                            )
                                        }
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) pinColor else Color(0xD90D0F14))
                                        .border(
                                            width = if (isSelected) 2.dp else 1.5.dp,
                                            color = if (isSelected) Color.White else pinColor,
                                            shape = CircleShape
                                        )
                                        .clickable { selectedPinNumber = pin.number }
                                        .testTag("machine_hotspot_pin_${pin.number}")
                                ) {
                                    Text(
                                        text = "${pin.number}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (isSelected) Color(0xFF0A0D12) else Color.White,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    } else {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            drawStudioBackdrop(showGrid = true)
                            drawMachineExercise(exerciseId, t, phaseColor, showGuides = true)
                        }
                    }

                    }

                    // Keep existing local studio art / Canvas underneath until a remote frame succeeds.
                    if (showingRemoteFrame && remoteFramePainter != null) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(SurfaceCard)
                        ) {
                            Image(
                                painter = remoteFramePainter,
                                contentDescription = "الحركة الحقيقية للتمرين $muscleGroupAr",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(8.dp)
                                    .testTag("free_exercise_db_frame")
                            )
                        }
                    }

                    // Top Status Row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xDF0D0F14),
                            border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.7f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(phaseColor)
                                )
                                Text(
                                    text = phaseLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = phaseColor,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xDF0D0F14),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f))
                        ) {
                            Text(
                                text = "عدّة #$repCount • ${if (isAtPeak) "نهاية" else "بداية"}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }

                    // Bottom Control Pills on Image: Breathing + Pins Toggle + Kinematic Toggle
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xDF0D0F14),
                            border = BorderStroke(1.dp, phaseColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = breathingCue,
                                style = MaterialTheme.typography.labelSmall,
                                color = Color(0xFFF1F5F9),
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (peakPhoto != null && !useKinematicView) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (showHotspots) Color(0xE65B9BFF) else Color(0xDF0D0F14),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.25f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { showHotspots = !showHotspots }
                                        .testTag("toggle_machine_pins")
                                ) {
                                    Text(
                                        text = if (showHotspots) "إخفاء النقاط" else "نقاط الشرح",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = if (showHotspots) Color(0xFF0A0D12) else Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            if (peakPhoto != null) {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xDF0D0F14),
                                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { useKinematicView = !useKinematicView }
                                        .testTag("toggle_player_visual_mode")
                                ) {
                                    Text(
                                        text = if (useKinematicView) "صورة الشخص" else "مخطط هندسي",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = Color(0xFFE2E8F0),
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Selected Hotspot Pin Explanation Banner
                AnimatedVisibility(
                    visible = showHotspots && !useKinematicView,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    val pinColor = Color(selectedPin.colorHex)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(pinColor.copy(alpha = 0.13f))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(pinColor),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${selectedPin.number}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF0A0D12),
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedPin.titleAr,
                                style = MaterialTheme.typography.labelLarge,
                                color = pinColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = selectedPin.detailAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextPrimary
                            )
                        }
                        // Quick pin cycle buttons (1 / 2 / 3)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            setupGuide.pins.forEach { p ->
                                val active = p.number == selectedPinNumber
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(if (active) Color(p.colorHex) else SurfaceElevated)
                                        .clickable { selectedPinNumber = p.number },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${p.number}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) Color(0xFF0A0D12) else TextSecondary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                // Player Control Bar: Scrubber + Play/Pause + Replay + Voice Coach + Speed
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceElevated)
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Slider(
                        value = cycleProgress,
                        onValueChange = {
                            isPlaying = false
                            cycleProgress = it
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = phaseColor,
                            activeTrackColor = phaseColor,
                            inactiveTrackColor = BorderSubtle
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .testTag("exercise_anim_scrubber")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(
                                onClick = { isPlaying = !isPlaying },
                                modifier = Modifier.testTag("exercise_anim_play_pause")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(CircleShape)
                                        .background(NeonLime),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                        contentDescription = if (isPlaying) "إيقاف الحركة" else "تشغيل الحركة",
                                        tint = OnNeonLime,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            IconButton(
                                onClick = {
                                    cycleProgress = 0f
                                    repCount = 1
                                    isPlaying = true
                                },
                                modifier = Modifier.testTag("exercise_anim_replay")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Replay,
                                    contentDescription = "إعادة الحركة",
                                    tint = TextSecondary
                                )
                            }
                            // Natural Egyptian Arabic Voice Coach button
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSpeaking) NeonLime else SurfaceCard,
                                border = BorderStroke(1.dp, if (isSpeaking) NeonLime else BorderSubtle),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        if (isSpeaking) {
                                            voiceCoach.stop()
                                            isSpeaking = false
                                            voiceStatusMessage = null
                                        } else {
                                            voiceScope.launch {
                                                voiceCoach.speak(setupGuide.voiceScriptAr) { playing, status ->
                                                    isSpeaking = playing
                                                    voiceStatusMessage = status
                                                }
                                            }
                                        }
                                    }
                                    .testTag("voice_coach_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isSpeaking) Icons.Default.Stop else Icons.Default.VolumeUp,
                                        contentDescription = "اسمع شرح التمرين",
                                        tint = if (isSpeaking) OnNeonLime else NeonLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isSpeaking) "إيقاف" else "اسمع",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSpeaking) OnNeonLime else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            listOf(0.5f to "بطيء", 1.0f to "عادي", 1.5f to "سريع").forEach { (spd, label) ->
                                val active = speed == spd
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (active) NeonLime else SurfaceCard,
                                    border = BorderStroke(1.dp, if (active) NeonLime else BorderSubtle),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { speed = spd }
                                ) {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (active) OnNeonLime else TextSecondary,
                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (voiceStatusMessage != null) {
                        Text(
                            text = voiceStatusMessage ?: "",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Side-by-Side Keyframe Comparison Strip (Start Pose vs Peak / Stop Target Pose)
        if (hasDualKeyframes) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                KeyframePreviewCard(
                    label = "١. وضع البداية",
                    subtitle = "اضغط لتثبيت اللقطة",
                    drawableRes = startPhoto,
                    isActive = !isAtPeak,
                    accent = Color(0xFF38BDF8),
                    onClick = {
                        isPlaying = false
                        cycleProgress = 0.05f
                        selectedPinNumber = 1
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("keyframe_start_card")
                )
                KeyframePreviewCard(
                    label = "٢. نقطة الوصول والعصر",
                    subtitle = "اضغط لتثبيت اللقطة",
                    drawableRes = peakPhoto,
                    isActive = isAtPeak,
                    accent = Color(0xFF34D399),
                    onClick = {
                        isPlaying = false
                        cycleProgress = 0.54f
                        selectedPinNumber = 2
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("keyframe_peak_card")
                )
            }
        }
    }
}

@Composable
private fun KeyframePreviewCard(
    label: String,
    subtitle: String,
    drawableRes: Int,
    isActive: Boolean,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = if (isActive) 1.8.dp else 1.dp,
            color = if (isActive) accent else BorderSubtle
        )
    ) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(11.dp))
                    .background(Color(0xFF131720))
            ) {
                Image(
                    painter = painterResource(id = drawableRes),
                    contentDescription = label,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isActive) accent else TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = TextSecondary
            )
        }
    }
}

/**
 * Shows the exact matching cohesive studio anatomical illustration with optional subtle living
 * motion (gentle breathing zoom + soft sky-blue sheen), or falls back to the accurate vector
 * diagram for stretches / alternate catalog variations without a dedicated studio illustration.
 */
@Composable
fun ExerciseExactDiagram(
    exerciseId: String,
    contentDescription: String,
    modifier: Modifier = Modifier,
    peakPose: Float = 0.72f,
    showGuides: Boolean = true,
    animateSubtle: Boolean = false
) {
    val exactPhoto = exactStudioPhotoForExercise(exerciseId)
    if (exactPhoto != null) {
        if (animateSubtle) {
            val transition = rememberInfiniteTransition(label = "studio_card_motion_$exerciseId")
            val pulseScale by transition.animateFloat(
                initialValue = 1.0f,
                targetValue = 1.05f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 2800, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "studio_scale"
            )
            val shimmerOffset by transition.animateFloat(
                initialValue = -0.5f,
                targetValue = 1.5f,
                animationSpec = infiniteRepeatable(
                    animation = tween(durationMillis = 3600, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "studio_shimmer"
            )
            Box(
                modifier = modifier
                    .background(Color(0xFF131720))
            ) {
                Image(
                    painter = painterResource(id = exactPhoto),
                    contentDescription = contentDescription,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = pulseScale
                            scaleY = pulseScale
                        }
                )
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val x = size.width * shimmerOffset
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.Transparent,
                                Color(0x1E5B9BFF),
                                Color.Transparent
                            ),
                            start = Offset(x - size.width * 0.35f, 0f),
                            end = Offset(x + size.width * 0.35f, size.height)
                        )
                    )
                }
            }
        } else {
            Image(
                painter = painterResource(id = exactPhoto),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier.background(Color(0xFF131720))
            )
        }
    } else {
        Canvas(modifier = modifier.background(Color(0xFF131720))) {
            drawStudioBackdrop(showGrid = showGuides)
            drawMachineExercise(exerciseId, peakPose, Color(0xFF5B9BFF), showGuides = showGuides)
        }
    }
}

/** Compact card thumbnail matching the EXACT exercise machine + subtle play badge overlay. */
@Composable
fun ExerciseCardThumbnail(
    exerciseId: String,
    nameAr: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(Color(0xFF131720))
            .clickable { onClick() }
    ) {
        ExerciseExactDiagram(
            exerciseId = exerciseId,
            contentDescription = "عرض حركة وشرح $nameAr",
            modifier = Modifier.fillMaxSize(),
            peakPose = 0.78f,
            showGuides = false
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(4.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xCC0D0F14)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}

private fun computeDualKeyframeFactor(cycle: Float): Float {
    val c = cycle.coerceIn(0f, 1f)
    return when {
        c < 0.14f -> 0f
        c < 0.46f -> easeInOut((c - 0.14f) / 0.32f)
        c < 0.64f -> 1f
        else -> 1f - easeInOut((c - 0.64f) / 0.36f)
    }
}

private fun easeInOut(x: Float): Float = (0.5 - 0.5 * cos(x * PI)).toFloat()
