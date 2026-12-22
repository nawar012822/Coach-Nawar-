package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.model.AiGeneratedPlan
import com.example.data.model.AiPlanUiState
import com.example.data.model.CustomSchedulePreset
import com.example.data.model.FitnessGoal
import com.example.data.model.FocusArea
import com.example.data.model.UserProfile
import com.example.data.model.arabDayName
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.ErrorRedContainer
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SplitAndFocusBuilderSheet(
    activeSplitLabel: String,
    onApplyPreset: (CustomSchedulePreset) -> Unit,
    onApplyFocusedSchedule: (Set<FocusArea>, Int, Boolean, Int) -> Unit,
    onOpenAiBuilder: () -> Unit,
    onDismiss: () -> Unit
) {
    var selectedAreas by remember {
        mutableStateOf(setOf(FocusArea.CHEST, FocusArea.BACK_LOWER_BACK, FocusArea.LEGS, FocusArea.ABS_PLANK))
    }
    var trainingDays by remember { mutableIntStateOf(4) }
    var preferredSets by remember { mutableIntStateOf(3) }
    var includeStretches by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "تخصيص الجدول والتركيز",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "الجدول الحالي: $activeSplitLabel",
            style = MaterialTheme.typography.bodySmall,
            color = NeonLime
        )

        // Ready-made splits
        Text(
            text = "أنظمة جاهزة (بضغطة واحدة)",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        CustomSchedulePreset.entries.forEach { preset ->
            val isCurrent = activeSplitLabel.contains(preset.labelAr.take(10))
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isCurrent) NeonLime.copy(alpha = 0.14f) else SurfaceElevated,
                border = BorderStroke(1.dp, if (isCurrent) NeonLime else BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable {
                        onApplyPreset(preset)
                        onDismiss()
                    }
                    .testTag("preset_split_${preset.name}")
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isCurrent) Icons.Default.CheckCircle else Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = if (isCurrent) NeonLime else TextSecondary
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(preset.labelAr, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(preset.subtitleAr, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    }
                    Text(
                        text = if (isCurrent) "مفعّل" else "تطبيق",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonLime
                    )
                }
            }
        }

        HorizontalDivider(color = BorderSubtle)

        // Focus Areas Builder
        Text(
            text = "التركيز على مناطق محددة",
            style = MaterialTheme.typography.titleMedium,
            color = TextPrimary
        )
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FocusArea.entries.forEach { area ->
                val selected = area in selectedAreas
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (selected) NeonLime else SurfaceElevated,
                    border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            selectedAreas = if (selected) selectedAreas - area else selectedAreas + area
                        }
                        .testTag("focus_area_chip_${area.name}")
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp)) {
                        Text(
                            text = area.labelAr,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (selected) OnNeonLime else TextPrimary,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                }
            }
        }

        // Training days & preferred sets row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("أيام اللعب بالأسبوع:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(3, 4, 5, 6).forEach { d ->
                    val active = trainingDays == d
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) HydrationCyan else SurfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { trainingDays = d }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$d",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (active) OnNeonLime else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("عدد المجموعات لكل تمرين:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(2, 3, 4).forEach { s ->
                    val active = preferredSets == s
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) NeonLime else SurfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { preferredSets = s }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = "$s",
                                style = MaterialTheme.typography.titleMedium,
                                color = if (active) OnNeonLime else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.SelfImprovement, null, tint = SuccessMint, modifier = Modifier.size(20.dp))
                Text("إضافة استرتشات بنهاية كل يوم", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            }
            Switch(
                checked = includeStretches,
                onCheckedChange = { includeStretches = it },
                colors = SwitchDefaults.colors(checkedThumbColor = OnNeonLime, checkedTrackColor = NeonLime)
            )
        }

        Button(
            onClick = {
                onApplyFocusedSchedule(selectedAreas, trainingDays, includeStretches, preferredSets)
                onDismiss()
            },
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("apply_focused_schedule_button")
        ) {
            Text("تطبيق جدول التركيز المخصص", fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = {
                onDismiss()
                onOpenAiBuilder()
            },
            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("switch_to_ai_plan_builder")
        ) {
            Icon(Icons.Default.AutoAwesome, null, tint = NeonLime, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("أو خلّي الكوتش يصمملك جدول بحساب وزنك وطولك", color = NeonLime)
        }

        Spacer(Modifier.height(16.dp))
    }
}

@Composable
fun CustomExerciseDialog(
    selectedDayTitle: String,
    defaultSets: Int = 3,
    onDismiss: () -> Unit,
    onCreate: (name: String, muscle: String, equipment: String, sets: Int, reps: String, notes: String) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var muscle by remember { mutableStateOf("البطن والكور") }
    var equipment by remember { mutableStateOf("وزن الجسم / جهاز") }
    var sets by remember { mutableIntStateOf(defaultSets) }
    var reps by remember { mutableStateOf("10-12") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceCard,
        title = {
            Text("إضافة تمرين مخصص لـ $selectedDayTitle", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم التمرين") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = muscle,
                    onValueChange = { muscle = it },
                    label = { Text("المنطقة / العضلة المستهدفة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = equipment,
                    onValueChange = { equipment = it },
                    label = { Text("الجهاز أو الأداة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("المجموعات:", color = TextSecondary)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(2, 3, 4).forEach { s ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (sets == s) NeonLime else SurfaceElevated,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { sets = s }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$s",
                                        color = if (sets == s) OnNeonLime else TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = reps,
                    onValueChange = { reps = it },
                    label = { Text("العدات أو المدة (مثال: 10-12 أو 45ث)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("ملاحظات الأداء (اختياري)") },
                    maxLines = 2,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onCreate(name, muscle.ifBlank { "تمرين مخصص" }, equipment.ifBlank { "حر" }, sets, reps.ifBlank { "10-12" }, notes)
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime)
            ) {
                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("حفظ وإضافة")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("إلغاء", color = TextSecondary)
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AiPlanBuilderSheet(
    userProfile: UserProfile,
    planState: AiPlanUiState,
    onGenerate: (
        weightKg: Double,
        heightCm: Double,
        goal: FitnessGoal,
        splitPatternAr: String,
        focusAreas: Set<FocusArea>,
        preferredSets: Int,
        includeStretches: Boolean,
        customRequest: String
    ) -> Unit,
    onApplyPlan: (AiGeneratedPlan, Double, Double, FitnessGoal) -> Unit,
    onReset: () -> Unit,
    onDismiss: () -> Unit
) {
    var weightText by remember(userProfile.weightKg) { mutableStateOf(userProfile.weightKg.toInt().toString()) }
    var heightText by remember(userProfile.heightCm) { mutableStateOf(userProfile.heightCm.toInt().toString()) }
    var selectedGoal by remember(userProfile.goal) { mutableStateOf(userProfile.goal) }
    var splitChoice by remember { mutableStateOf("يومين لعب ويوم راحة (دفع+بطن / سحب+قطنية / راحة / رجل+بلانك)") }
    var selectedAreas by remember {
        mutableStateOf(setOf(FocusArea.ABS_PLANK, FocusArea.BACK_LOWER_BACK, FocusArea.STRETCHES))
    }
    var preferredSets by remember { mutableIntStateOf(3) }
    var includeStretches by remember { mutableStateOf(true) }
    var customRequest by remember { mutableStateOf("") }

    val w = weightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: userProfile.weightKg
    val h = heightText.toDoubleOrNull()?.coerceIn(120.0, 230.0) ?: userProfile.heightCm
    val previewProfile = remember(w, h, selectedGoal, userProfile) {
        userProfile.copy(weightKg = w, heightCm = h, goal = selectedGoal)
    }

    val splitOptions = listOf(
        "يومين لعب ويوم راحة (دفع+بطن / سحب+قطنية / راحة / رجل+بلانك)",
        "4 أيام بالأسبوع (علوي / سفلي)",
        "3 أيام بالأسبوع (فول بودي)",
        "دفع / سحب / أرجل (PPL)"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Psychology, null, tint = NeonLime, modifier = Modifier.size(26.dp))
            Text(
                text = "الكوتش يصمم جدولك بحساب وزنك وطولك",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold
            )
        }

        // Body stats & Live BMI preview
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("الوزن (كجم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it.filter { c -> c.isDigit() || c == '.' } },
                label = { Text("الطول (سم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = SurfaceElevated,
                    unfocusedContainerColor = SurfaceElevated
                ),
                modifier = Modifier.weight(1f)
            )
        }

        Surface(
            shape = RoundedCornerShape(14.dp),
            color = NeonLime.copy(alpha = 0.1f),
            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "BMI: ${String.format(Locale.US, "%.1f", previewProfile.bmi)} (${previewProfile.bmiCategoryAr})",
                        style = MaterialTheme.typography.labelLarge,
                        color = NeonLime,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "السعرات المقترحة: ${previewProfile.targetCalories} سعرة • بروتين: ${previewProfile.targetProteinGrams} جم",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
        }

        // Preview State
        if (planState is AiPlanUiState.Preview) {
            val plan = planState.plan
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = SurfaceElevated,
                border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(plan.planTitleAr, style = MaterialTheme.typography.titleLarge, color = NeonLime, fontWeight = FontWeight.ExtraBold)
                    Text(plan.coachSummaryAr, style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    if (plan.bmiNoteAr.isNotBlank()) {
                        Text("مؤشر الجسم: ${plan.bmiNoteAr}", style = MaterialTheme.typography.bodySmall, color = HydrationCyan)
                    }
                    if (plan.calorieAdviceAr.isNotBlank()) {
                        Text("السعرات: ${plan.calorieAdviceAr}", style = MaterialTheme.typography.bodySmall, color = SuccessMint)
                    }
                    HorizontalDivider(color = BorderSubtle, modifier = Modifier.padding(vertical = 4.dp))
                    plan.days.forEach { d ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceCard)
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "${arabDayName(d.dayIndex)}: ${d.titleAr}",
                                style = MaterialTheme.typography.titleSmall,
                                color = if (d.isRestDay) SuccessMint else NeonLime,
                                fontWeight = FontWeight.Bold
                            )
                            if (d.isRestDay) {
                                Text("راحة واستشفاء ومشي خفيف", style = MaterialTheme.typography.labelSmall, color = TextMuted)
                            } else {
                                d.exercises.forEach { ex ->
                                    Text(
                                        text = "• ${ex.displayNameAr} — ${ex.sets}×${ex.reps}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextPrimary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(
                    onClick = onReset,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Text("تعديل الطلب", color = TextPrimary)
                }
                Button(
                    onClick = {
                        onApplyPlan(plan, w, h, selectedGoal)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                    modifier = Modifier
                        .weight(1.3f)
                        .height(50.dp)
                        .testTag("apply_ai_generated_plan_button")
                ) {
                    Text("اعتماد الجدول", fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(16.dp))
            return@Column
        }

        // Goal Chips
        Text("الهدف:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FitnessGoal.entries.forEach { goal ->
                val active = selectedGoal == goal
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) NeonLime else SurfaceElevated,
                    border = BorderStroke(1.dp, if (active) NeonLime else BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedGoal = goal }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(goal.labelAr, style = MaterialTheme.typography.labelMedium, color = if (active) OnNeonLime else TextPrimary)
                    }
                }
            }
        }

        // Split Pattern
        Text("نظام الأيام:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            splitOptions.forEach { opt ->
                val active = splitChoice == opt
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (active) HydrationCyan.copy(alpha = 0.16f) else SurfaceElevated,
                    border = BorderStroke(1.dp, if (active) HydrationCyan else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { splitChoice = opt }
                ) {
                    Text(
                        text = opt,
                        style = MaterialTheme.typography.labelMedium,
                        color = if (active) HydrationCyan else TextPrimary,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        // Focus Areas
        Text("مناطق التركيز:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FocusArea.entries.forEach { area ->
                val active = area in selectedAreas
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) NeonLime else SurfaceElevated,
                    border = BorderStroke(1.dp, if (active) NeonLime else BorderSubtle),
                    modifier = Modifier
                        .heightIn(min = 44.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable {
                            selectedAreas = if (active) selectedAreas - area else selectedAreas + area
                        }
                ) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp)) {
                        Text(area.labelAr, style = MaterialTheme.typography.labelMedium, color = if (active) OnNeonLime else TextPrimary)
                    }
                }
            }
        }

        // Preferred Sets (defaults to 3!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("عدد المجموعات لكل تمرين:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(2, 3, 4).forEach { s ->
                    val active = preferredSets == s
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (active) NeonLime else SurfaceElevated,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { preferredSets = s }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text("$s", color = if (active) OnNeonLime else TextPrimary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("تضمين استرتشات بكل يوم تمرين", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
            Switch(
                checked = includeStretches,
                onCheckedChange = { includeStretches = it },
                colors = SwitchDefaults.colors(checkedThumbColor = OnNeonLime, checkedTrackColor = NeonLime)
            )
        }

        OutlinedTextField(
            value = customRequest,
            onValueChange = { customRequest = it },
            label = { Text("طلب إضافي للكوتش (اختياري)") },
            placeholder = { Text("مثال: ركز على القطنية والبلانك، أو تجنب تمارين الضغط على الركبة") },
            maxLines = 3,
            modifier = Modifier.fillMaxWidth()
        )

        if (planState is AiPlanUiState.Error) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = ErrorRedContainer,
                border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(planState.message, style = MaterialTheme.typography.bodySmall, color = TextPrimary, modifier = Modifier.padding(12.dp))
            }
        }

        Button(
            onClick = {
                onGenerate(w, h, selectedGoal, splitChoice, selectedAreas, preferredSets, includeStretches, customRequest)
            },
            enabled = planState !is AiPlanUiState.Generating,
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("generate_ai_plan_button")
        ) {
            if (planState is AiPlanUiState.Generating) {
                CircularProgressIndicator(color = OnNeonLime, strokeWidth = 2.dp, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("الكوتش بيحسب وزنك وطولك وبيصمم الجدول...")
            } else {
                Icon(Icons.Default.AutoAwesome, null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(6.dp))
                Text("صمّم جدولي الآن بالذكاء الاصطناعي", fontWeight = FontWeight.Bold)
            }
        }

        Spacer(Modifier.height(18.dp))
    }
}
