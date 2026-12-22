package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OndemandVideo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseCatalogEntity
import com.example.data.local.WorkoutDayEntity
import com.example.data.model.WorkoutExerciseDetail
import com.example.ui.components.ExerciseAnimationPlayer
import com.example.ui.components.ExerciseExactDiagram
import com.example.ui.components.SectionCard
import com.example.ui.components.WarmupPlateCalculatorSheet
import com.example.analytics.FitnessAnalyticsEngine
import com.example.analytics.WarmupPlateCalculator
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.ErrorRed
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
 * Full-screen Exercise Detail & Sets Logging overlay.
 * When opened from a workout plan card ([onUpdateSet] != null), displays two clean tabs:
 * 1) "المجموعات والأوزان" (sets, weight, reps, completion checkbox + compact machine diagram)
 * 2) "شرح وحركة الجهاز" (large animated player, diagram, steps, posture, mistakes, YouTube)
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExerciseGuideOverlay(
    exercise: WorkoutExerciseDetail,
    onClose: () -> Unit,
    onOpenSwap: () -> Unit,
    onAskCoach: (String) -> Unit,
    onUpdateSet: ((Int, String, String, Boolean, Boolean) -> Unit)? = null,
    onAddFromLibrary: (() -> Unit)? = null,
    onApplyOverload: ((Double) -> Unit)? = null,
    onStartRestTimer: ((Int, String) -> Unit)? = null
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val hasPlanSets = onUpdateSet != null && exercise.sets.isNotEmpty()
    var activeTab by remember(exercise.exerciseId, hasPlanSets) {
        mutableIntStateOf(if (hasPlanSets) 0 else 1)
    }
    var showAnimatedView by remember(exercise.exerciseId) { mutableStateOf(true) }
    val has3DModel = remember(exercise.exerciseId) {
        com.example.ui.components.hasExercise3DModel(context, exercise.exerciseId)
    }
    var show3D by remember(exercise.exerciseId) { mutableStateOf(has3DModel) }
    var showWarmupCalc by remember(exercise.exerciseId) { mutableStateOf(false) }
    val completedSetsCount = exercise.sets.count { it.isCompleted }

    val initialCalcWeight = remember(exercise.planId, exercise.sets, exercise.overloadSuggestion, exercise.personalRecord) {
        exercise.sets.firstNotNullOfOrNull { it.weightKg.trim().replace(",", ".").toDoubleOrNull()?.takeIf { w -> w > 0.0 } }
            ?: exercise.overloadSuggestion?.suggestedWeightKg
            ?: exercise.personalRecord?.maxWeightKg
            ?: 60.0
    }
    val defaultBarPreset = remember(exercise.equipmentAr, exercise.nameAr) {
        WarmupPlateCalculator.inferDefaultBarPreset(exercise.equipmentAr, exercise.nameAr)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_exercise_detail_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق التفاصيل",
                                tint = TextPrimary
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        Text(
                            text = if (hasPlanSets) "$completedSetsCount/${exercise.sets.size} مجموعات مكتملة" else "دليل الجهاز أوفلاين",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasPlanSets && completedSetsCount == exercise.sets.size) SuccessMint else TextSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Exercise Title & Clean Badges
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = exercise.nameAr,
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        BadgeChip(exercise.muscleGroupAr, NeonLime)
                        BadgeChip(exercise.equipmentAr, HydrationCyan)
                        BadgeChip(exercise.difficultyAr, TextSecondary)
                    }
                    exercise.personalRecord?.let { pr ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = EnergyAmber.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, EnergyAmber.copy(alpha = 0.4f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.EmojiEvents,
                                    contentDescription = "رقمك القياسي",
                                    tint = EnergyAmber,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "أفضل رقم (PR): ${FitnessAnalyticsEngine.formatKg(pr.maxWeightKg)} كجم × ${pr.bestRepsAtMax} عدّة",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = EnergyAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Segmented Tabs when opened from workout plan
            if (hasPlanSets) {
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(0 to "المجموعات والأوزان", 1 to "شرح وحركة الجهاز").forEach { (idx, title) ->
                                val selected = activeTab == idx
                                Surface(
                                    shape = RoundedCornerShape(11.dp),
                                    color = if (selected) NeonLime else Color.Transparent,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(11.dp))
                                        .clickable { activeTab = idx }
                                        .testTag("detail_tab_$idx")
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(vertical = 11.dp)
                                    ) {
                                        Text(
                                            text = title,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) OnNeonLime else TextSecondary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (hasPlanSets && activeTab == 0) {
                // Visual preview header for the exercise
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .clickable { activeTab = 1 }
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(185.dp)
                        ) {
                            ExerciseExactDiagram(
                                exerciseId = exercise.exerciseId,
                                contentDescription = "صورة جهاز ${exercise.nameAr}",
                                modifier = Modifier.fillMaxSize(),
                                peakPose = 0.74f,
                                showGuides = true,
                                animateSubtle = true
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color(0xCC0D0F14),
                                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.16f)),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = "اضغط لعرض الحركة المتحركة والشرح",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }

                // Interactive Sets & Weights Card
                item {
                    SectionCard(
                        borderColor = if (completedSetsCount == exercise.sets.size) SuccessMint.copy(alpha = 0.5f) else BorderSubtle
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "سجّل أوزانك وعداتك",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "الهدف: ${exercise.targetSets} × ${exercise.targetReps}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = NeonLime
                                )
                            }

                            exercise.overloadSuggestion?.let { sug ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = NeonLime.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.42f)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.TrendingUp,
                                            contentDescription = null,
                                            tint = NeonLime,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "اقتراح زيادة الوزن الذكي",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NeonLime,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = sug.reasonAr,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextPrimary
                                            )
                                        }
                                        if (onApplyOverload != null) {
                                            Button(
                                                onClick = { onApplyOverload(sug.suggestedWeightKg) },
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = NeonLime,
                                                    contentColor = OnNeonLime
                                                ),
                                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("apply_overload_button")
                                            ) {
                                                Text("تطبيق", style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("جولة", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(38.dp))
                                Text("الوزن (كجم)", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                                Spacer(Modifier.width(8.dp))
                                Text("العدات", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f))
                                Text("تم", style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.width(48.dp))
                            }

                            exercise.sets.forEach { set ->
                                DetailSetInputRow(
                                    planId = exercise.planId,
                                    set = set,
                                    onUpdate = { w, r, done, startTimer ->
                                        onUpdateSet.invoke(set.setNumber, w, r, done, startTimer)
                                    }
                                )
                            }

                            OutlinedButton(
                                onClick = { showWarmupCalc = true },
                                border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("open_exercise_warmup_calc_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.FitnessCenter,
                                    contentDescription = null,
                                    tint = HydrationCyan,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "حاسبة التسخين وتوزيع طارات البار",
                                    color = HydrationCyan,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Quick Steps Preview inside Sets Tab
                if (exercise.steps.isNotEmpty()) {
                    item {
                        GuideBulletSection(
                            title = "تذكير سريع بالأداء",
                            items = exercise.steps.take(2),
                            accent = NeonLime,
                            numbered = true
                        )
                    }
                }
            } else {
                // Toggle between Live Animated Demo & Static Machine Illustration
                if (has3DModel) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (show3D) NeonLime else SurfaceElevated,
                            border = BorderStroke(1.dp, if (show3D) NeonLime else BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { show3D = true }
                                .testTag("guide_mode_3d")
                        ) {
                            Text(
                                text = "مجسم 3D متحرك (لفّه بصباعك)",
                                modifier = Modifier.padding(vertical = 11.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (show3D) OnNeonLime else TextSecondary
                            )
                        }
                    }
                }
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (showAnimatedView && !show3D) NeonLime else SurfaceElevated,
                            border = BorderStroke(1.dp, if (showAnimatedView && !show3D) NeonLime else BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { show3D = false; showAnimatedView = true }
                                .testTag("guide_mode_animated")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = null,
                                    tint = if (showAnimatedView && !show3D) OnNeonLime else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "عرض متحرك",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (showAnimatedView && !show3D) OnNeonLime else TextSecondary
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (!showAnimatedView && !show3D) NeonLime else SurfaceElevated,
                            border = BorderStroke(1.dp, if (!showAnimatedView && !show3D) NeonLime else BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .clickable { show3D = false; showAnimatedView = false }
                                .testTag("guide_mode_illustration")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 11.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Image,
                                    contentDescription = null,
                                    tint = if (!showAnimatedView && !show3D) OnNeonLime else TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = "صورة ثابتة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (!showAnimatedView && !show3D) OnNeonLime else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Player or Static Machine Illustration
                item {
                    if (has3DModel && show3D) {
                        com.example.ui.components.Exercise3DViewer(exerciseId = exercise.exerciseId)
                    } else if (showAnimatedView) {
                        ExerciseAnimationPlayer(
                            exerciseId = exercise.exerciseId,
                            muscleGroupAr = exercise.muscleGroupAr
                        )
                    } else {
                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            ExerciseExactDiagram(
                                exerciseId = exercise.exerciseId,
                                contentDescription = "رسم توضيحي لتمرين ${exercise.nameAr}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(275.dp),
                                peakPose = 0.72f,
                                showGuides = true,
                                animateSubtle = true
                            )
                        }
                    }
                }

                // Optional Online YouTube Tutorial Search Button
                item {
                    OutlinedButton(
                        onClick = {
                            val query = Uri.encode("${exercise.nameAr} شرح تمرين gym tutorial")
                            val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://www.youtube.com/results?search_query=$query"))
                            runCatching { context.startActivity(intent) }
                        },
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("guide_youtube_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OndemandVideo,
                            contentDescription = null,
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "مشاهدة فيديو عملي على YouTube (عند توفر نت)",
                            color = TextPrimary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }

                // Machine Setup & Exact Stop-Target Card (Grip, Seat, Chest/Body Stop Target, Tempo)
                item {
                    val setupGuide = remember(exercise.exerciseId, exercise.muscleGroupAr) {
                        com.example.ui.components.setupGuideForExercise(exercise.exerciseId, exercise.muscleGroupAr)
                    }
                    MachineSetupCard(setupGuide = setupGuide)
                }

                // Quick Pre-Set Readiness Checklist
                item {
                    PreSetReadinessChecklist(exerciseId = exercise.exerciseId)
                }

                // Steps
                item {
                    GuideBulletSection(
                        title = "خطوات استخدام الجهاز والأداء",
                        items = exercise.steps,
                        accent = NeonLime,
                        numbered = true
                    )
                }

                // Proper Posture
                item {
                    GuideBulletSection(
                        title = "الوضعية الصحيحة للجسم",
                        items = exercise.postureTips,
                        accent = SuccessMint,
                        numbered = false
                    )
                }

                // Common Mistakes
                item {
                    GuideBulletSection(
                        title = "أخطاء شائعة تجنّبها",
                        items = exercise.commonMistakes,
                        accent = ErrorRed,
                        numbered = false,
                        isWarning = true
                    )
                }
            }

            // Action Buttons
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 104.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (onAddFromLibrary != null) {
                        Button(
                            onClick = {
                                onAddFromLibrary()
                                onClose()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonLime),
                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("إضافة لليوم")
                        }
                    } else {
                        Button(
                            onClick = {
                                onClose()
                                onOpenSwap()
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = TextPrimary),
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Icon(Icons.Default.SwapHoriz, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("بديل التمرين")
                        }
                    }
                    Button(
                        onClick = {
                            onClose()
                            onAskCoach("إزاي ألعب تمرين ${exercise.nameAr} صح وبدون ما أوجع مفاصلي؟")
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text("اسأل الكوتش")
                    }
                }
            }
        }

        if (showWarmupCalc) {
            ModalBottomSheet(
                onDismissRequest = { showWarmupCalc = false },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                containerColor = SurfaceCard
            ) {
                WarmupPlateCalculatorSheet(
                    exerciseTitleAr = exercise.nameAr,
                    initialTargetWeightKg = initialCalcWeight,
                    initialBarPreset = defaultBarPreset,
                    onStartRestTimer = onStartRestTimer,
                    onDismiss = { showWarmupCalc = false }
                )
            }
        }
    }
}

@Composable
private fun DetailSetInputRow(
    planId: Long,
    set: com.example.data.model.SetItemUi,
    onUpdate: (String, String, Boolean, Boolean) -> Unit
) {
    var weight by remember(planId, set.setNumber, set.weightKg) { mutableStateOf(set.weightKg) }
    var reps by remember(planId, set.setNumber, set.reps) { mutableStateOf(set.reps) }

    LaunchedEffect(weight, reps, planId, set.setNumber) {
        if (weight == set.weightKg && reps == set.reps) return@LaunchedEffect
        delay(350L)
        onUpdate(weight, reps, set.isCompleted, false)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(if (set.isCompleted) SuccessMint.copy(alpha = 0.10f) else SurfaceElevated.copy(alpha = 0.65f))
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.width(36.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "#${set.setNumber}",
                    style = MaterialTheme.typography.labelLarge,
                    color = if (set.isCompleted) SuccessMint else NeonLime,
                    fontWeight = FontWeight.Bold
                )
                if (set.isPr) {
                    Text(
                        text = "PR",
                        style = MaterialTheme.typography.labelSmall,
                        color = EnergyAmber,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            OutlinedTextField(
                value = weight,
                onValueChange = { raw ->
                    val normalized = raw.replace(',', '.').filter { it.isDigit() || it == '.' }
                    weight = normalized
                },
                placeholder = { Text(set.prevWeightKg ?: "0", style = MaterialTheme.typography.bodySmall, color = TextMuted) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal
                ),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            OutlinedTextField(
                value = reps,
                onValueChange = { raw ->
                    val clean = raw.filter(Char::isDigit)
                    reps = clean
                },
                placeholder = { Text(set.prevReps ?: "10", style = MaterialTheme.typography.bodySmall, color = TextMuted) },
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
                    keyboardType = androidx.compose.ui.text.input.KeyboardType.Number
                ),
                singleLine = true,
                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary, fontWeight = FontWeight.Bold),
                colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceCard,
                    unfocusedContainerColor = SurfaceCard
                ),
                modifier = Modifier.weight(1f)
            )
            androidx.compose.material3.Checkbox(
                checked = set.isCompleted,
                onCheckedChange = { checked ->
                    onUpdate(weight, reps, checked, checked)
                },
                colors = androidx.compose.material3.CheckboxDefaults.colors(
                    checkedColor = SuccessMint,
                    checkmarkColor = Color.White,
                    uncheckedColor = TextSecondary
                ),
                modifier = Modifier.testTag("set_checkbox_${planId}_${set.setNumber}")
            )
        }
        if (set.prevWeightKg != null || set.prevReps != null) {
            Text(
                text = "المرة اللي فاتت: ${set.prevWeightKg ?: "—"} كجم × ${set.prevReps ?: "—"} عدّة",
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                modifier = Modifier.padding(start = 40.dp)
            )
        }
    }
}

@Composable
private fun BadgeChip(label: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.35f))
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = color,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun MachineSetupCard(setupGuide: com.example.ui.components.ExerciseSetupGuide) {
    SectionCard(borderColor = NeonLime.copy(alpha = 0.35f)) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "إعدادات الجهاز ونقطة الوصول بالضبط",
                style = MaterialTheme.typography.titleMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )

            SetupInfoRow(
                badge = "نقطة الوصول",
                text = setupGuide.stopTargetAr,
                accent = NeonLime,
                highlighted = true
            )
            SetupInfoRow(
                badge = "القبضة / المسكة",
                text = setupGuide.gripAr,
                accent = HydrationCyan
            )
            SetupInfoRow(
                badge = "ضبط المقعد / البكرة",
                text = setupGuide.seatSetupAr,
                accent = SuccessMint
            )
            SetupInfoRow(
                badge = "الإيقاع (Tempo)",
                text = setupGuide.tempoAr,
                accent = TextSecondary
            )
        }
    }
}

@Composable
private fun SetupInfoRow(
    badge: String,
    text: String,
    accent: Color,
    highlighted: Boolean = false
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (highlighted) accent.copy(alpha = 0.12f) else SurfaceElevated.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, if (highlighted) accent.copy(alpha = 0.45f) else BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = badge,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = TextPrimary
            )
        }
    }
}

@Composable
private fun PreSetReadinessChecklist(exerciseId: String) {
    var checked1 by remember(exerciseId) { mutableStateOf(false) }
    var checked2 by remember(exerciseId) { mutableStateOf(false) }
    var checked3 by remember(exerciseId) { mutableStateOf(false) }
    val allReady = checked1 && checked2 && checked3

    SectionCard(borderColor = if (allReady) SuccessMint.copy(alpha = 0.5f) else BorderSubtle) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "فحص الجاهزية قبل أول عدة",
                    style = MaterialTheme.typography.titleSmall,
                    color = if (allReady) SuccessMint else TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (allReady) {
                    Text(
                        text = "جاهز تمام",
                        style = MaterialTheme.typography.labelSmall,
                        color = SuccessMint,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            ReadinessCheckRow("ضبّطت ارتفاع الكرسي والمساند على جسمي", checked1) { checked1 = it }
            ReadinessCheckRow("جرّبت المسكة بوزن خفيف وتأكدت من نقطة الوصول", checked2) { checked2 = it }
            ReadinessCheckRow("مثبّت ضهري وكتفي وجاهز أبدأ بدون مرجحة", checked3) { checked3 = it }
        }
    }
}

@Composable
private fun ReadinessCheckRow(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = androidx.compose.material3.CheckboxDefaults.colors(
                checkedColor = SuccessMint,
                checkmarkColor = Color.White,
                uncheckedColor = TextSecondary
            )
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = if (checked) SuccessMint else TextSecondary
        )
    }
}

@Composable
private fun GuideBulletSection(
    title: String,
    items: List<String>,
    accent: Color,
    numbered: Boolean,
    isWarning: Boolean = false
) {
    SectionCard(borderColor = accent.copy(alpha = 0.25f)) {
        Column(
            modifier = Modifier.padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = if (isWarning) Icons.Default.Warning else Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = accent
                )
            }
            items.forEachIndexed { idx, line ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(accent.copy(alpha = 0.16f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (numbered) "${idx + 1}" else "•",
                            style = MaterialTheme.typography.labelMedium,
                            color = accent,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = line,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun SwapAlternativeSheetContent(
    sourceExercise: WorkoutExerciseDetail,
    alternatives: List<ExerciseCatalogEntity>,
    onSelectAlternative: (ExerciseCatalogEntity) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "بدائل لنفس العضلة (${sourceExercise.muscleGroupAr})",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        Text(
            text = "لو جهاز «${sourceExercise.equipmentAr}» مزدحم الآن، اختر بديلًا فوريًا:",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        if (alternatives.isEmpty()) {
            Text(
                text = "لا توجد بدائل إضافية لنفس الفئة في الكتالوج المحلي حاليًا.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        } else {
            alternatives.forEach { alt ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectAlternative(alt) }
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ExerciseExactDiagram(
                            exerciseId = alt.id,
                            contentDescription = "صورة جهاز ${alt.nameAr}",
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(12.dp)),
                            peakPose = 0.78f,
                            showGuides = false
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = alt.nameAr,
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "${alt.equipmentAr} • ${alt.difficultyAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonLime
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.SwapHoriz,
                            contentDescription = "استبدال",
                            tint = NeonLime
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

private data class WorkoutDayPresetOption(
    val titleAr: String,
    val focusMusclesAr: String
)

private val workoutDayPresetOptions = listOf(
    WorkoutDayPresetOption("سحب وقطنية", "ظهر • كتف خلفي • بايسبس • قطنية • استرتش"),
    WorkoutDayPresetOption("دفع وبطن", "صدر • كتف أمامي وجانبي • ترايسبس • بطن • استرتش"),
    WorkoutDayPresetOption("رجل وبلانك", "أمامية • خلفية • سمانة • بلانك • استرتش"),
    WorkoutDayPresetOption("صدر وتراي", "صدر علوي وأوسط • ترايسبس • استرتش"),
    WorkoutDayPresetOption("ظهر وباي", "ظهر عريض وسميك • بايسبس • استرتش"),
    WorkoutDayPresetOption("كتف وذراع", "كتف أمامي وجانبي وخلفي • باي وتراي"),
    WorkoutDayPresetOption("جزء علوي", "صدر • ظهر • كتف • ذراع"),
    WorkoutDayPresetOption("جزء سفلي", "أرجل أمامية وخلفية • جلوتس • سمانة"),
    WorkoutDayPresetOption("بطن وكارديو", "بطن علوية وسفلية • بلانك • كارديو واسترتش")
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ScheduleEditorSheetContent(
    day: WorkoutDayEntity,
    currentExercises: List<WorkoutExerciseDetail>,
    catalog: List<ExerciseCatalogEntity>,
    onToggleRest: () -> Unit,
    onUpdateDayMeta: (String, String) -> Unit,
    onAddExercise: (String, Int, String) -> Unit,
    onRemoveExercise: (Long) -> Unit,
    onUpdateExerciseTarget: (Long, Int, String) -> Unit = { _, _, _ -> },
    onOpenCustomExercise: () -> Unit = {}
) {
    val initialMatchIndex = remember(day.dayIndex, day.titleAr) {
        workoutDayPresetOptions.indexOfFirst { it.titleAr == day.titleAr.trim() }
    }
    var selectedPresetIndex by remember(day.dayIndex, day.titleAr) {
        mutableIntStateOf(if (initialMatchIndex >= 0) initialMatchIndex else -1)
    }
    var isCustomInput by remember(day.dayIndex, day.titleAr) {
        mutableStateOf(initialMatchIndex < 0 && !day.isRestDay)
    }
    var title by remember(day) { mutableStateOf(day.titleAr) }
    var focus by remember(day) { mutableStateOf(day.focusMusclesAr) }
    var showCatalogPicker by remember { mutableStateOf(false) }
    var selectedSets by remember { mutableIntStateOf(3) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "تعديل جدول اليوم",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("اعتبار هذا اليوم يوم راحة", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
            Switch(
                checked = day.isRestDay,
                onCheckedChange = { onToggleRest() },
                colors = SwitchDefaults.colors(checkedThumbColor = OnNeonLime, checkedTrackColor = NeonLime)
            )
        }

        if (!day.isRestDay) {
            Text(
                text = "اختر نوع تمرين اليوم:",
                style = MaterialTheme.typography.titleSmall,
                color = TextSecondary
            )

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                workoutDayPresetOptions.forEachIndexed { idx, preset ->
                    val selected = !isCustomInput && selectedPresetIndex == idx
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) NeonLime else SurfaceElevated,
                        border = BorderStroke(
                            width = 1.dp,
                            color = if (selected) NeonLime else BorderSubtle
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                isCustomInput = false
                                selectedPresetIndex = idx
                                title = preset.titleAr
                                focus = preset.focusMusclesAr
                            }
                            .testTag("day_preset_option_$idx")
                    ) {
                        Text(
                            text = preset.titleAr,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) OnNeonLime else TextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                        )
                    }
                }

                // Final option: Write custom name & muscles manually
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isCustomInput) NeonLime else SurfaceElevated,
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isCustomInput) NeonLime else NeonLime.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable {
                            isCustomInput = true
                            selectedPresetIndex = -1
                        }
                        .testTag("day_preset_option_custom")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "كتابة اسم مخصص",
                            tint = if (isCustomInput) OnNeonLime else NeonLime,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "أخرى (أكتب أنا)",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isCustomInput) OnNeonLime else NeonLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            if (isCustomInput) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("اسم اليوم (مثلاً: دفع A)") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_day_title_input")
                )
                OutlinedTextField(
                    value = focus,
                    onValueChange = { focus = it },
                    label = { Text("العضلات المستهدفة") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("custom_day_focus_input")
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = SurfaceElevated.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = "المحدد: $title",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLime,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = focus,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Button(
                onClick = { onUpdateDayMeta(title.trim().ifEmpty { day.titleAr }, focus.trim().ifEmpty { day.focusMusclesAr }) },
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_day_meta_button")
            ) {
                Text("حفظ عنوان اليوم", fontWeight = FontWeight.Bold)
            }
        }

        if (!day.isRestDay) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "التمارين (${currentExercises.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary,
                    modifier = Modifier.weight(1f)
                )
                Button(
                    onClick = onOpenCustomExercise,
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = HydrationCyan),
                    border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.45f))
                ) {
                    Text("مخصص +")
                }
                Button(
                    onClick = { showCatalogPicker = !showCatalogPicker },
                    colors = ButtonDefaults.buttonColors(containerColor = SurfaceElevated, contentColor = NeonLime),
                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.4f))
                ) {
                    Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(if (showCatalogPicker) "إخفاء" else "إضافة")
                }
            }

            if (showCatalogPicker) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("عدد المجموعات:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                    listOf(2, 3, 4, 5).forEach { s ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (selectedSets == s) NeonLime else SurfaceElevated,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { selectedSets = s }
                        ) {
                            Text(
                                text = "$s",
                                color = if (selectedSets == s) OnNeonLime else TextPrimary,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                LazyColumn(
                    modifier = Modifier.height(190.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(catalog, key = { it.id }) { ex ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable {
                                    onAddExercise(ex.id, selectedSets, "10-12")
                                    showCatalogPicker = false
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ExerciseExactDiagram(
                                    exerciseId = ex.id,
                                    contentDescription = "جهاز ${ex.nameAr}",
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(10.dp)),
                                    peakPose = 0.76f,
                                    showGuides = false
                                )
                                Spacer(Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(ex.nameAr, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("${ex.muscleGroupAr} • ${ex.equipmentAr}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                Icon(Icons.Default.Add, contentDescription = "إضافة", tint = NeonLime)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.height(180.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(currentExercises, key = { it.planId }) { item ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceElevated,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.nameAr, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                                    Text("${item.targetSets} مجموعات × ${item.targetReps}", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                                }
                                // Quick sets stepper (- / +)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (item.targetSets > 1) {
                                                onUpdateExerciseTarget(item.planId, item.targetSets - 1, item.targetReps)
                                            }
                                        }
                                    ) {
                                        Text("-", style = MaterialTheme.typography.titleLarge, color = NeonLime)
                                    }
                                    Text("${item.targetSets}", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                                    IconButton(
                                        onClick = {
                                            if (item.targetSets < 6) {
                                                onUpdateExerciseTarget(item.planId, item.targetSets + 1, item.targetReps)
                                            }
                                        }
                                    ) {
                                        Text("+", style = MaterialTheme.typography.titleLarge, color = NeonLime)
                                    }
                                }
                                IconButton(onClick = { onRemoveExercise(item.planId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "حذف التمرين", tint = ErrorRed)
                                }
                            }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}
