package com.example.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.Gender
import com.example.data.model.UserProfile
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.ErrorRed
import com.example.ui.theme.NeonLime
import com.example.ui.theme.NeonLimeContainer
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.time.LocalDate
import java.time.Period
import java.util.Locale

@Composable
fun OnboardingSetupScreen(
    initialProfile: UserProfile,
    onCompleteSetup: (UserProfile) -> Unit
) {
    val context = LocalContext.current
    var displayName by remember(initialProfile.displayName) { mutableStateOf(initialProfile.displayName) }
    var weightText by remember { mutableStateOf("") }
    var heightText by remember { mutableStateOf("") }
    var birthDateIso by remember { mutableStateOf(initialProfile.birthDateIso) }
    var gender by remember { mutableStateOf(initialProfile.gender) }
    var activityLevel by remember { mutableStateOf(ActivityLevel.MODERATE) }
    var goal by remember { mutableStateOf(FitnessGoal.MAINTAIN) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedWeight = weightText.toDoubleOrNull()?.takeIf { it in 30.0..250.0 }
    val parsedHeight = heightText.toDoubleOrNull()?.takeIf { it in 120.0..230.0 }
    val parsedDob = remember(birthDateIso) {
        birthDateIso.takeIf { it.isNotBlank() }?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
    }
    val computedAge = remember(parsedDob) {
        parsedDob?.takeIf { !it.isAfter(LocalDate.now()) }
            ?.let { Period.between(it, LocalDate.now()).years.coerceIn(10, 120) }
    }

    val previewReady = parsedWeight != null && parsedHeight != null && computedAge != null
    val previewProfile = if (previewReady) {
        initialProfile.copy(
            displayName = displayName.trim().ifBlank { initialProfile.displayName },
            weightKg = parsedWeight,
            heightCm = parsedHeight,
            birthDateIso = birthDateIso,
            age = computedAge,
            gender = gender,
            activityLevel = activityLevel,
            goal = goal
        )
    } else null

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = NeonLime,
        unfocusedBorderColor = BorderSubtle,
        focusedTextColor = TextPrimary,
        unfocusedTextColor = TextPrimary,
        focusedContainerColor = SurfaceElevated,
        unfocusedContainerColor = SurfaceElevated,
        cursorColor = NeonLime
    )

    val openDobPicker = {
        val base = parsedDob ?: LocalDate.of(2000, 1, 1)
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = LocalDate.of(year, month + 1, dayOfMonth)
                if (!picked.isAfter(LocalDate.now())) {
                    birthDateIso = picked.toString()
                    validationError = null
                }
            },
            base.year,
            base.monthValue - 1,
            base.dayOfMonth
        ).apply {
            datePicker.maxDate = System.currentTimeMillis()
        }.show()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding(),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 520.dp)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(NeonLimeContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "إعداد ملفك الشخصي",
                        tint = NeonLime,
                        modifier = Modifier.size(30.dp)
                    )
                }
                Text(
                    text = "خلّي حساباتك على مقاسك أنت",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "دخل بياناتك الحقيقية مرة واحدة بس عشان السعرات والبروتين وسنك يتحسبوا تلقائيًا بدقة ليك.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                    textAlign = TextAlign.Center
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = displayName,
                        onValueChange = { displayName = it.take(80) },
                        label = { Text("اسمك (مثلاً: أحمد)") },
                        singleLine = true,
                        colors = fieldColors,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("onboarding_name_input")
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = weightText,
                            onValueChange = {
                                weightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5)
                                validationError = null
                            },
                            label = { Text("الوزن (كجم)") },
                            placeholder = { Text("78") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_weight_input")
                        )
                        OutlinedTextField(
                            value = heightText,
                            onValueChange = {
                                heightText = it.filter { ch -> ch.isDigit() || ch == '.' }.take(5)
                                validationError = null
                            },
                            label = { Text("الطول (سم)") },
                            placeholder = { Text("176") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            colors = fieldColors,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("onboarding_height_input")
                        )
                    }

                    // Real Birth Date Picker so age auto-updates every birthday forever
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, if (parsedDob != null) NeonLime.copy(alpha = 0.6f) else BorderSubtle),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = openDobPicker)
                            .testTag("onboarding_birthdate_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(Icons.Default.Cake, contentDescription = "تاريخ الميلاد", tint = NeonLime, modifier = Modifier.size(20.dp))
                                Text(
                                    text = if (parsedDob != null) "تاريخ الميلاد: $birthDateIso" else "اختار تاريخ ميلادك (السن يتحدّث تلقائيًا)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (parsedDob != null) TextPrimary else TextMuted
                                )
                            }
                            if (computedAge != null) {
                                Text(
                                    text = "$computedAge سنة",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = NeonLime,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    // Gender
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("النوع", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Gender.entries.forEach { g ->
                                val selected = gender == g
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) NeonLimeContainer else SurfaceElevated,
                                    border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable { gender = g }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = g.labelAr,
                                            style = MaterialTheme.typography.labelLarge,
                                            color = if (selected) NeonLime else TextSecondary,
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Goal
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("هدفك الأساسي", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        FitnessGoal.entries.forEach { g ->
                            val selected = goal == g
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NeonLimeContainer else SurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { goal = g }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = g.labelAr,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (selected) NeonLime else TextPrimary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }

                    // Activity Level
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("مستوى نشاطك الأسبوعي", style = MaterialTheme.typography.labelLarge, color = TextPrimary, fontWeight = FontWeight.Bold)
                        ActivityLevel.entries.forEach { level ->
                            val selected = activityLevel == level
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) NeonLimeContainer else SurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activityLevel = level }
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 14.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Text(
                                        text = level.labelAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (selected) NeonLime else TextPrimary,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Live Calculation Preview (never shows wrong fake defaults!)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = SurfaceCard,
                border = BorderStroke(1.dp, if (previewProfile != null) NeonLime.copy(alpha = 0.45f) else BorderSubtle),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (previewProfile != null) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        SetupStatChip("BMI", String.format(Locale.US, "%.1f", previewProfile.bmi))
                        SetupStatChip("السعرات", "${previewProfile.targetCalories}")
                        SetupStatChip("البروتين", "${previewProfile.targetProteinGrams} جم")
                        SetupStatChip("السن", "${previewProfile.effectiveAge}")
                    }
                } else {
                    Text(
                        text = "كمّل الوزن والطول وتاريخ الميلاد عشان نحسب سعراتك وبروتينك الحقيقيين.",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextMuted,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp)
                    )
                }
            }

            validationError?.let { err ->
                Text(
                    text = err,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRed,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val result = previewProfile
                    if (result == null) {
                        validationError = "من فضلك اكتب وزن صحيح (30–250)، طول (120–230)، واختار تاريخ ميلادك."
                    } else {
                        onCompleteSetup(result)
                    }
                },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("onboarding_complete_button")
            ) {
                Text("ابدأ خطتي الآن", fontWeight = FontWeight.ExtraBold)
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun SetupStatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = NeonLime, fontWeight = FontWeight.ExtraBold)
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
    }
}
