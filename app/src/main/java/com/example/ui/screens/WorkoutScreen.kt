package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Today
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseCatalogEntity
import com.example.data.local.WorkoutDayEntity
import com.example.data.model.CustomSchedulePreset
import com.example.data.model.FocusArea
import com.example.data.model.WorkoutExerciseDetail
import com.example.data.model.arabDayName
import com.example.ui.components.ExerciseExactDiagram
import com.example.ui.components.SectionCard
import com.example.ui.components.WarmupPlateCalculatorSheet
import com.example.analytics.FitnessAnalyticsEngine
import com.example.data.model.SetItemUi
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
import com.example.viewmodel.DayWorkoutSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorkoutScreen(
    days: List<WorkoutDayEntity>,
    activeSplitLabel: String,
    todayDayIndex: Int,
    isTodayOverridden: Boolean,
    selectedDayIndex: Int,
    selectedSummary: DayWorkoutSummary?,
    catalog: List<ExerciseCatalogEntity>,
    defaultRestSeconds: Int,
    onSelectDay: (Int) -> Unit,
    onSetTodayWorkoutDay: (Int) -> Unit,
    onUseAutoTodayDay: () -> Unit,
    onSetRestDuration: (Int) -> Unit,
    onUpdateSet: (Long, String, Int, String, String, Boolean, Boolean) -> Unit,
    onGetAlternatives: (WorkoutExerciseDetail) -> List<ExerciseCatalogEntity>,
    onSwapExercise: (Long, ExerciseCatalogEntity) -> Unit,
    onToggleRestDay: (WorkoutDayEntity) -> Unit,
    onUpdateDayMeta: (WorkoutDayEntity, String, String) -> Unit,
    onAddExerciseToDay: (Int, String, Int, String) -> Unit,
    onRemoveExerciseFromDay: (Long) -> Unit,
    onUpdateExerciseTarget: (Long, Int, String) -> Unit,
    onApplyPreset: (CustomSchedulePreset) -> Unit,
    onApplyFocusedSchedule: (Set<FocusArea>, Int, Boolean, Int) -> Unit,
    onCreateCustomExercise: (Int, String, String, String, Int, String, String) -> Unit,
    onOpenAiPlanBuilder: () -> Unit,
    onAskCoachAboutExercise: (String) -> Unit,
    onApplyOverload: (Long, String, Double, List<SetItemUi>) -> Unit = { _, _, _, _ -> },
    onStartRestTimer: ((Int, String) -> Unit)? = null,
    onAlignTwoOnOneOff: (Int, Int) -> Unit = { _, _ -> },
    onShiftWeek: (Int) -> Unit = {},
    modifier: Modifier = Modifier
) {
    // Track planId for live updates when editing sets/weights inside detail screen
    var activePlanExerciseId by remember { mutableStateOf<Long?>(null) }
    var libraryPreviewExercise by remember { mutableStateOf<WorkoutExerciseDetail?>(null) }
    var swapExercise by remember { mutableStateOf<WorkoutExerciseDetail?>(null) }
    var pendingSwapSelection by remember { mutableStateOf<Pair<WorkoutExerciseDetail, ExerciseCatalogEntity>?>(null) }
    var showScheduleEditor by remember { mutableStateOf(false) }
    var showWeeklyAligner by remember { mutableStateOf(false) }
    var showMachineLibrary by remember { mutableStateOf(false) }
    var showSplitBuilder by remember { mutableStateOf(false) }
    var showCustomExerciseDialog by remember { mutableStateOf(false) }
    var showWarmupCalculator by remember { mutableStateOf(false) }

    val livePlanExercise = activePlanExerciseId?.let { id ->
        selectedSummary?.exercises?.firstOrNull { it.planId == id }
    }
    val activeDetailExercise = livePlanExercise ?: libraryPreviewExercise
    val openedFromLibrary = livePlanExercise == null && libraryPreviewExercise != null

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Clean Header + One-Tap Weekly Schedule Aligner
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeSplitLabel,
                            style = MaterialTheme.typography.headlineSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "النهاردة ${arabDayName(todayDayIndex)} • اضغط أي تمرين لتسجيل مجموعاتك",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = NeonLime.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .height(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showWeeklyAligner = true }
                                .testTag("open_weekly_aligner_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.CalendarMonth, "ترتيب الأسبوع", tint = NeonLime, modifier = Modifier.size(18.dp))
                                Text("رتّب أسبوعك", style = MaterialTheme.typography.labelMedium, color = NeonLime, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                        ) {
                            IconButton(
                                onClick = { showScheduleEditor = true },
                                modifier = Modifier.testTag("edit_schedule_button")
                            ) {
                                Icon(Icons.Default.EditCalendar, "تعديل تمارين اليوم", tint = TextPrimary)
                            }
                        }
                    }
                }
            }

            // Weekly Day Strip (front & center!)
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(days, key = { it.dayIndex }) { day ->
                        val isSelected = day.dayIndex == selectedDayIndex
                        val isToday = day.dayIndex == todayDayIndex
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = when {
                                isSelected -> NeonLime
                                day.isRestDay -> SuccessMint.copy(alpha = 0.08f)
                                else -> SurfaceCard
                            },
                            border = BorderStroke(
                                width = if (isToday && !isSelected) 1.6.dp else 1.dp,
                                color = when {
                                    isSelected -> NeonLime
                                    isToday -> NeonLime.copy(alpha = 0.78f)
                                    day.isRestDay -> SuccessMint.copy(alpha = 0.32f)
                                    else -> BorderSubtle
                                }
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onSelectDay(day.dayIndex) }
                                .testTag("day_chip_${day.dayIndex}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = arabDayName(day.dayIndex),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (isSelected) OnNeonLime else TextPrimary,
                                    fontWeight = if (isSelected || isToday) FontWeight.ExtraBold else FontWeight.Medium
                                )
                                Text(
                                    text = if (day.isRestDay) "راحة" else day.titleAr.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = when {
                                        isSelected -> OnNeonLime.copy(alpha = 0.88f)
                                        day.isRestDay -> SuccessMint
                                        else -> TextMuted
                                    },
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (isToday) {
                                    Text(
                                        text = "اليوم",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSelected) OnNeonLime else NeonLime,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Sleek Compact Quick Tools Strip (single breathable horizontal row instead of 4 tall cards!)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp)
                ) {
                    item {
                        QuickToolPill(
                            icon = Icons.Default.MenuBook,
                            label = "مكتبة الأجهزة (${catalog.size})",
                            accent = NeonLime,
                            onClick = { showMachineLibrary = true },
                            testTag = "open_machine_library_button"
                        )
                    }
                    item {
                        QuickToolPill(
                            icon = Icons.Default.Tune,
                            label = "تخصيص / أنظمة",
                            accent = HydrationCyan,
                            onClick = { showSplitBuilder = true },
                            testTag = "open_split_focus_builder"
                        )
                    }
                    item {
                        QuickToolPill(
                            icon = Icons.Default.AutoAwesome,
                            label = "جدول بالكوتش",
                            accent = NeonLime,
                            onClick = onOpenAiPlanBuilder,
                            testTag = "open_ai_plan_builder_from_workout"
                        )
                    }
                    item {
                        QuickToolPill(
                            icon = Icons.Default.FitnessCenter,
                            label = "حاسبة البار",
                            accent = EnergyAmber,
                            onClick = { showWarmupCalculator = true },
                            testTag = "open_warmup_plate_calculator"
                        )
                    }
                }
            }

            // Selected Day Banner + "Set as Today's Workout" Control
            val summary = selectedSummary
            if (summary != null) {
                val isSelectedToday = summary.day.dayIndex == todayDayIndex
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = summary.day.titleAr,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = summary.day.focusMusclesAr,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary
                                )
                            }
                            if (!summary.day.isRestDay) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (summary.progress >= 1f) SuccessMint.copy(alpha = 0.14f) else SurfaceElevated,
                                    border = BorderStroke(
                                        1.dp,
                                        if (summary.progress >= 1f) SuccessMint.copy(alpha = 0.45f) else BorderSubtle
                                    )
                                ) {
                                    Text(
                                        text = "${summary.completedSets}/${summary.totalSets} مجموعة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (summary.progress >= 1f) SuccessMint else TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }

                        // Pin/Choose Today's Workout Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSelectedToday) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonLime.copy(alpha = 0.12f),
                                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f))
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = null,
                                            tint = NeonLime,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isTodayOverridden) "محدد كتمرين النهاردة" else "تمرين اليوم (تلقائي)",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonLime,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                                if (isTodayOverridden) {
                                    TextButton(onClick = onUseAutoTodayDay) {
                                        Text("رجوع للتلقائي", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                                    }
                                }
                            } else {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = SurfaceCard,
                                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { onSetTodayWorkoutDay(summary.day.dayIndex) }
                                        .testTag("set_as_today_workout_button")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Today,
                                            contentDescription = null,
                                            tint = NeonLime,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "تعيين «${summary.day.titleAr}» كتمرين النهاردة",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeonLime,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Rest Timer Default Duration Selector (clean & compact)
                if (!summary.day.isRestDay) {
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
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(Icons.Default.Timer, null, tint = TextSecondary, modifier = Modifier.size(17.dp))
                                    Text(
                                        text = "وقت الراحة:",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextSecondary
                                    )
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    listOf(30, 60, 90, 120, 180).forEach { sec ->
                                        val active = defaultRestSeconds == sec
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (active) NeonLime else SurfaceElevated,
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(8.dp))
                                                .clickable { onSetRestDuration(sec) }
                                        ) {
                                            Text(
                                                text = if (sec >= 60 && sec % 60 == 0) "${sec / 60}د" else "${sec}ث",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (active) OnNeonLime else TextSecondary,
                                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                if (summary.day.isRestDay) {
                    item {
                        SectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.SelfImprovement,
                                    contentDescription = "يوم راحة",
                                    tint = SuccessMint,
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = "يوم استشفاء وبناء العضلات",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "العضلات بتكبر وقت الراحة والنوم! ركّز اليوم على مشي خفيف 20 دقيقة، إطالات، شرب ماء كفاية، وإكمال البروتين اليومي.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextSecondary
                                )
                            }
                        }
                    }
                    if (summary.exercises.isNotEmpty()) {
                        item {
                            Text(
                                text = "استرتشات استشفاء اختيارية لليوم (${summary.exercises.size})",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                        items(summary.exercises, key = { it.planId }) { exercise ->
                            VisualExerciseCard(
                                exercise = exercise,
                                onClick = {
                                    libraryPreviewExercise = null
                                    activePlanExerciseId = exercise.planId
                                },
                                onOpenSwap = { swapExercise = exercise }
                            )
                        }
                    }
                } else {
                    items(summary.exercises, key = { it.planId }) { exercise ->
                        VisualExerciseCard(
                            exercise = exercise,
                            onClick = {
                                libraryPreviewExercise = null
                                activePlanExerciseId = exercise.planId
                            },
                            onOpenSwap = { swapExercise = exercise }
                        )
                    }
                }
            }

            // Compact Horizontal Machine Discovery Row (moved cleanly below today's workout)
            item {
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "أجهزة وتمارين إضافية",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        TextButton(onClick = { showMachineLibrary = true }) {
                            Text("عرض الكل (${catalog.size})", color = NeonLime, style = MaterialTheme.typography.labelMedium)
                        }
                    }
                    val carouselItems = remember(selectedSummary, catalog) {
                        val todayIds = selectedSummary?.exercises?.map { it.exerciseId }?.toSet().orEmpty()
                        catalog.filter { it.id !in todayIds && !it.id.startsWith("stretch_") }.take(12)
                    }
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(horizontal = 2.dp)
                    ) {
                        items(carouselItems, key = { "carousel_${it.id}" }) { cat ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = SurfaceCard,
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .width(136.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .clickable {
                                        activePlanExerciseId = null
                                        libraryPreviewExercise = cat.toPreviewDetail(selectedDayIndex)
                                    }
                                    .testTag("carousel_machine_${cat.id}")
                            ) {
                                Column(
                                    modifier = Modifier.padding(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(80.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(SurfaceElevated),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        ExerciseExactDiagram(
                                            exerciseId = cat.id,
                                            contentDescription = cat.nameAr,
                                            modifier = Modifier.fillMaxSize(),
                                            peakPose = 0.7f,
                                            showGuides = false,
                                            animateSubtle = false
                                        )
                                    }
                                    Text(
                                        text = cat.equipmentAr,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HydrationCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = cat.nameAr.substringBefore("(").trim(),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(92.dp)) }
        }

        // Browsable Offline Machine Library Overlay
        if (showMachineLibrary && selectedSummary != null) {
            MachineLibraryOverlay(
                catalog = catalog,
                selectedDayTitle = selectedSummary.day.titleAr,
                isRestDay = selectedSummary.day.isRestDay,
                onClose = { showMachineLibrary = false },
                onSelectMachine = { ex ->
                    activePlanExerciseId = null
                    libraryPreviewExercise = ex.toPreviewDetail(selectedSummary.day.dayIndex)
                },
                onAddMachineToDay = { ex ->
                    onAddExerciseToDay(selectedSummary.day.dayIndex, ex.id, 3, "10-12")
                }
            )
        }

        // Full-Screen Unified Exercise Detail & Sets Logging Overlay
        if (activeDetailExercise != null) {
            ExerciseGuideOverlay(
                exercise = activeDetailExercise,
                onClose = {
                    activePlanExerciseId = null
                    libraryPreviewExercise = null
                },
                onOpenSwap = { swapExercise = activeDetailExercise },
                onAskCoach = onAskCoachAboutExercise,
                onUpdateSet = if (!openedFromLibrary) {
                    { setNum, w, r, done, startTimer ->
                        onUpdateSet(
                            activeDetailExercise.planId,
                            activeDetailExercise.nameAr,
                            setNum,
                            w,
                            r,
                            done,
                            startTimer
                        )
                    }
                } else null,
                onAddFromLibrary = if (openedFromLibrary && selectedSummary != null && !selectedSummary.day.isRestDay) {
                    { onAddExerciseToDay(selectedSummary.day.dayIndex, activeDetailExercise.exerciseId, 3, "10-12") }
                } else null,
                onApplyOverload = if (!openedFromLibrary) {
                    { suggestedKg ->
                        onApplyOverload(
                            activeDetailExercise.planId,
                            activeDetailExercise.nameAr,
                            suggestedKg,
                            activeDetailExercise.sets
                        )
                    }
                } else null,
                onStartRestTimer = onStartRestTimer
            )
        }
    }

    // Swap Alternative Bottom Sheet
    val activeSwap = swapExercise
    if (activeSwap != null) {
        ModalBottomSheet(
            onDismissRequest = { swapExercise = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            SwapAlternativeSheetContent(
                sourceExercise = activeSwap,
                alternatives = onGetAlternatives(activeSwap),
                onSelectAlternative = { alt ->
                    val hasLoggedToday = activeSwap.sets.any { it.isCompleted || it.weightKg.isNotBlank() }
                    if (hasLoggedToday) {
                        pendingSwapSelection = activeSwap to alt
                    } else {
                        onSwapExercise(activeSwap.planId, alt)
                        swapExercise = null
                    }
                }
            )
        }
    }

    val pendingSwap = pendingSwapSelection
    if (pendingSwap != null) {
        val (source, alt) = pendingSwap
        AlertDialog(
            onDismissRequest = { pendingSwapSelection = null },
            containerColor = SurfaceElevated,
            title = {
                Text(
                    text = "تأكيد استبدال التمرين",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "عندك مجموعات متسجلة للتمرين ده النهاردة، استبداله هيمسح مجموعات اليوم لهذا التمرين فقط.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSwapExercise(source.planId, alt)
                        pendingSwapSelection = null
                        swapExercise = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                    modifier = Modifier.testTag("confirm_swap_exercise_button")
                ) {
                    Text("استبدال")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingSwapSelection = null }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }

    // Schedule Editor Bottom Sheet
    if (showScheduleEditor && selectedSummary != null) {
        ModalBottomSheet(
            onDismissRequest = { showScheduleEditor = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            ScheduleEditorSheetContent(
                day = selectedSummary.day,
                currentExercises = selectedSummary.exercises,
                catalog = catalog,
                onToggleRest = { onToggleRestDay(selectedSummary.day) },
                onUpdateDayMeta = { t, f ->
                    onUpdateDayMeta(selectedSummary.day, t, f)
                },
                onAddExercise = { exId, sets, reps ->
                    onAddExerciseToDay(selectedSummary.day.dayIndex, exId, sets, reps)
                },
                onRemoveExercise = onRemoveExerciseFromDay,
                onUpdateExerciseTarget = onUpdateExerciseTarget,
                onOpenCustomExercise = {
                    showScheduleEditor = false
                    showCustomExerciseDialog = true
                }
            )
        }
    }

    // One-Tap Weekly Schedule Aligner Sheet
    if (showWeeklyAligner) {
        ModalBottomSheet(
            onDismissRequest = { showWeeklyAligner = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            WeeklyScheduleAlignerSheet(
                days = days,
                todayDayIndex = todayDayIndex,
                selectedDayIndex = selectedDayIndex,
                onAlignTwoOnOneOff = onAlignTwoOnOneOff,
                onShiftWeek = onShiftWeek,
                onOpenDayEditor = { showScheduleEditor = true },
                onDismiss = { showWeeklyAligner = false }
            )
        }
    }

    // Split Presets & Focus Area Builder Sheet
    if (showSplitBuilder) {
        ModalBottomSheet(
            onDismissRequest = { showSplitBuilder = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            SplitAndFocusBuilderSheet(
                activeSplitLabel = activeSplitLabel,
                onApplyPreset = onApplyPreset,
                onApplyFocusedSchedule = onApplyFocusedSchedule,
                onOpenAiBuilder = onOpenAiPlanBuilder,
                onDismiss = { showSplitBuilder = false }
            )
        }
    }

    // Custom Exercise Dialog
    if (showCustomExerciseDialog && selectedSummary != null) {
        CustomExerciseDialog(
            selectedDayTitle = selectedSummary.day.titleAr,
            defaultSets = 3,
            onDismiss = { showCustomExerciseDialog = false },
            onCreate = { name, muscle, equip, sets, reps, notes ->
                onCreateCustomExercise(selectedSummary.day.dayIndex, name, muscle, equip, sets, reps, notes)
            }
        )
    }

    // Standalone Warm-up & Barbell Plate Calculator Sheet
    if (showWarmupCalculator) {
        ModalBottomSheet(
            onDismissRequest = { showWarmupCalculator = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            WarmupPlateCalculatorSheet(
                onStartRestTimer = onStartRestTimer,
                onDismiss = { showWarmupCalculator = false }
            )
        }
    }
}

@Composable
private fun QuickToolPill(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    accent: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = SurfaceCard,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.32f)),
        modifier = Modifier
            .height(48.dp)
            .clip(RoundedCornerShape(50))
            .clickable { onClick() }
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = TextPrimary,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

/**
 * Clean, modern visual exercise card showing the exact machine/exercise illustration.
 * Tapping the card opens the full Exercise Detail & Sets Logging screen.
 */
@Composable
private fun VisualExerciseCard(
    exercise: WorkoutExerciseDetail,
    onClick: () -> Unit,
    onOpenSwap: () -> Unit
) {
    val totalSets = exercise.sets.size.coerceAtLeast(1)
    val completedSets = exercise.sets.count { it.isCompleted }
    val allDone = exercise.sets.isNotEmpty() && completedSets == exercise.sets.size
    val progress = completedSets.toFloat() / totalSets.toFloat()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable { onClick() }
            .testTag("exercise_card_${exercise.planId}"),
        shape = RoundedCornerShape(20.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = if (allDone) 1.2.dp else 1.dp,
            color = if (allDone) SuccessMint.copy(alpha = 0.55f) else BorderSubtle
        ),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Large sharp animated studio machine thumbnail
            Box(
                modifier = Modifier
                    .width(106.dp)
                    .height(86.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF131720))
                    .clickable { onClick() }
            ) {
                ExerciseExactDiagram(
                    exerciseId = exercise.exerciseId,
                    contentDescription = "صورة تمرين ${exercise.nameAr}",
                    modifier = Modifier.fillMaxSize(),
                    peakPose = 0.76f,
                    showGuides = false,
                    animateSubtle = true
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(5.dp)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(
                            if (allDone) SuccessMint else Color(0xCC0D0F14)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (allDone) Icons.Default.CheckCircle else Icons.Default.PlayArrow,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Exercise info + progress
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = exercise.nameAr,
                    style = MaterialTheme.typography.titleMedium,
                    color = if (allDone) SuccessMint else TextPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${exercise.muscleGroupAr} • ${exercise.targetSets}×${exercise.targetReps}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .weight(1f)
                            .height(5.dp)
                            .clip(RoundedCornerShape(50)),
                        color = if (allDone) SuccessMint else NeonLime,
                        trackColor = SurfaceElevated
                    )
                    Text(
                        text = if (allDone) "مكتمل" else "$completedSets/$totalSets",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (allDone) SuccessMint else TextMuted,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                val sug = exercise.overloadSuggestion
                val pr = exercise.personalRecord
                when {
                    sug != null -> Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.TrendingUp, null, tint = NeonLime, modifier = Modifier.size(14.dp))
                        Text(
                            text = "مقترح زيادة لـ ${FitnessAnalyticsEngine.formatKg(sug.suggestedWeightKg)} كجم",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonLime,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    pr != null -> Text(
                        text = "PR: ${FitnessAnalyticsEngine.formatKg(pr.maxWeightKg)} كجم × ${pr.bestRepsAtMax}",
                        style = MaterialTheme.typography.labelSmall,
                        color = EnergyAmber,
                        fontWeight = FontWeight.SemiBold
                    )
                    else -> Text(
                        text = "اضغط لتسجيل الأوزان والمجموعات",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonLime
                    )
                }
            }

            // Quick Swap Icon Button (full 48.dp touch target)
            IconButton(
                onClick = onOpenSwap,
                modifier = Modifier.testTag("swap_exercise_${exercise.planId}")
            ) {
                Icon(
                    imageVector = Icons.Default.SwapHoriz,
                    contentDescription = "بديل التمرين",
                    tint = TextSecondary,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

private fun ExerciseCatalogEntity.toPreviewDetail(dayIndex: Int): WorkoutExerciseDetail =
    WorkoutExerciseDetail(
        planId = -1L,
        dayIndex = dayIndex,
        orderIndex = 0,
        targetSets = 3,
        targetReps = "10-12",
        exerciseId = id,
        nameAr = nameAr,
        muscleGroupAr = muscleGroupAr,
        altGroup = altGroup,
        equipmentAr = equipmentAr,
        difficultyAr = difficultyAr,
        illustrationKey = illustrationKey,
        steps = stepsJoined.split("||").filter { it.isNotBlank() },
        postureTips = postureJoined.split("||").filter { it.isNotBlank() },
        commonMistakes = mistakesJoined.split("||").filter { it.isNotBlank() },
        sets = emptyList()
    )
