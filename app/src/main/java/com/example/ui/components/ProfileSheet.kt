package com.example.ui.components

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Cake
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.auth.deleteLocalAvatarIfAny
import com.example.auth.saveLocalAvatar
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
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.util.Locale

@Composable
fun ProfileSheet(
    userProfile: UserProfile,
    isSyncedWithCloud: Boolean,
    onSaveProfile: (UserProfile) -> Unit,
    onSignOut: () -> Unit,
    onDismiss: () -> Unit,
    onError: (String) -> Unit,
    onExportBackup: (Uri) -> Unit = {},
    onImportBackup: (Uri) -> Unit = {},
    onDeleteAccount: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showDeleteConfirmDialog by remember { mutableStateOf(false) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) onExportBackup(uri)
    }

    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportBackup(uri)
    }

    var displayName by remember(userProfile.displayName) { mutableStateOf(userProfile.displayName) }
    var weightText by remember(userProfile.weightKg) { mutableStateOf(formatNum(userProfile.weightKg)) }
    var heightText by remember(userProfile.heightCm) { mutableStateOf(formatNum(userProfile.heightCm)) }
    var birthDateIso by remember(userProfile.birthDateIso) { mutableStateOf(userProfile.birthDateIso) }
    var fallbackAgeText by remember(userProfile.age) { mutableStateOf(userProfile.effectiveAge.toString()) }
    var gender by remember(userProfile.gender) { mutableStateOf(userProfile.gender) }
    var activityLevel by remember(userProfile.activityLevel) { mutableStateOf(userProfile.activityLevel) }
    var goal by remember(userProfile.goal) { mutableStateOf(userProfile.goal) }
    var waterGoalText by remember(userProfile.waterGoalCups) { mutableStateOf(userProfile.waterGoalCups.toString()) }
    var localAvatarPath by remember(userProfile.localAvatarPath) { mutableStateOf(userProfile.localAvatarPath) }
    var isSavingPhoto by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            isSavingPhoto = true
            scope.launch {
                saveLocalAvatar(context, uri, localAvatarPath)
                    .onSuccess { newPath ->
                        localAvatarPath = newPath
                    }
                    .onFailure { err ->
                        onError(err.localizedMessage ?: "تعذّر حفظ الصورة الشخصية.")
                    }
                isSavingPhoto = false
            }
        }
    }

    val previewWeight = weightText.replace(',', '.').toDoubleOrNull()?.coerceIn(20.0, 300.0)
        ?: userProfile.weightKg
    val previewHeight = heightText.replace(',', '.').toDoubleOrNull()?.coerceIn(100.0, 250.0)
        ?: userProfile.heightCm
    val previewAge = fallbackAgeText.toIntOrNull()?.coerceIn(10, 120) ?: userProfile.effectiveAge
    val previewWater = waterGoalText.toIntOrNull()?.coerceIn(1, 40) ?: userProfile.waterGoalCups

    val previewProfile = userProfile.copy(
        displayName = displayName.trim().take(80),
        weightKg = previewWeight,
        heightCm = previewHeight,
        birthDateIso = birthDateIso,
        age = previewAge,
        gender = gender,
        activityLevel = activityLevel,
        goal = goal,
        waterGoalCups = previewWater,
        localAvatarPath = localAvatarPath
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header + Cloud Badge
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "الملف الشخصي",
                    style = MaterialTheme.typography.headlineSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (userProfile.email.isNotBlank()) {
                    Text(
                        text = userProfile.email,
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary
                    )
                }
            }
            if (isSyncedWithCloud) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = SuccessMint.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, SuccessMint.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CloudDone,
                            contentDescription = "متزامن سحابيًا",
                            tint = SuccessMint,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "محفوظ بحسابك",
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessMint
                        )
                    }
                }
            }
        }

        // Custom Avatar Picker
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .clickable {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }
                        .testTag("profile_avatar_picker")
                ) {
                    UserAvatar(
                        displayName = previewProfile.displayName,
                        localAvatarPath = localAvatarPath,
                        photoUrl = userProfile.photoUrl,
                        size = 76.dp
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(NeonLime),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "تغيير الصورة",
                            tint = OnNeonLime,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = previewProfile.displayName.ifBlank { "اختر اسمك وصورتك" },
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(
                            onClick = {
                                photoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isSavingPhoto,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(if (isSavingPhoto) "جاري الحفظ..." else "صورة خاصة")
                        }
                        if (!localAvatarPath.isNullOrBlank()) {
                            TextButton(
                                onClick = {
                                    deleteLocalAvatarIfAny(context, localAvatarPath)
                                    localAvatarPath = null
                                },
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الصورة", tint = ErrorRed)
                            }
                        }
                    }
                }
            }
        }

        // Name
        OutlinedTextField(
            value = displayName,
            onValueChange = { displayName = it.take(80) },
            label = { Text("الاسم") },
            singleLine = true,
            shape = RoundedCornerShape(14.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = NeonLime,
                unfocusedBorderColor = BorderSubtle,
                focusedContainerColor = BgObsidian,
                unfocusedContainerColor = BgObsidian
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("profile_name_input")
        )

        // Weight + Height
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it },
                label = { Text("الوزن (كجم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = BgObsidian,
                    unfocusedContainerColor = BgObsidian
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_weight_input")
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it },
                label = { Text("الطول (سم)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = BgObsidian,
                    unfocusedContainerColor = BgObsidian
                ),
                modifier = Modifier
                    .weight(1f)
                    .testTag("profile_height_input")
            )
        }

        // Date of Birth picker -> auto computed age
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = BgObsidian,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .clickable {
                    val current = runCatching { LocalDate.parse(birthDateIso) }
                        .getOrElse { LocalDate.now().minusYears(previewAge.toLong()) }
                    DatePickerDialog(
                        context,
                        { _, year, month, day ->
                            val picked = LocalDate.of(year, month + 1, day)
                            if (!picked.isAfter(LocalDate.now())) {
                                birthDateIso = picked.toString()
                                val computed = java.time.Period.between(picked, LocalDate.now()).years
                                    .coerceIn(10, 120)
                                fallbackAgeText = computed.toString()
                            }
                        },
                        current.year,
                        current.monthValue - 1,
                        current.dayOfMonth
                    ).apply {
                        datePicker.maxDate = System.currentTimeMillis()
                    }.show()
                }
                .testTag("profile_birthdate_picker")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Default.Cake, null, tint = NeonLime, modifier = Modifier.size(20.dp))
                    Column {
                        Text(
                            text = "تاريخ الميلاد",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                        Text(
                            text = birthDateIso.ifBlank { "اضغط لتحديد تاريخ ميلادك" },
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Surface(shape = RoundedCornerShape(50), color = NeonLimeContainer) {
                    Text(
                        text = "${previewProfile.effectiveAge} سنة",
                        style = MaterialTheme.typography.labelMedium,
                        color = NeonLime,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Gender + Water Goal
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Gender.entries.forEach { option ->
                FilterChip(
                    selected = gender == option,
                    onClick = { gender = option },
                    label = { Text(option.labelAr) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = NeonLimeContainer,
                        selectedLabelColor = NeonLime
                    ),
                    modifier = Modifier.height(48.dp)
                )
            }
            OutlinedTextField(
                value = waterGoalText,
                onValueChange = { waterGoalText = it.filter(Char::isDigit).take(2) },
                label = { Text("أكواب ماء") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NeonLime,
                    unfocusedBorderColor = BorderSubtle,
                    focusedContainerColor = BgObsidian,
                    unfocusedContainerColor = BgObsidian
                ),
                modifier = Modifier.weight(1f)
            )
        }

        // Goal Chips
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "هدفك الحالي",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FitnessGoal.entries.forEach { option ->
                    FilterChip(
                        selected = goal == option,
                        onClick = { goal = option },
                        label = {
                            Text(
                                text = option.labelAr.substringBefore(" "),
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NeonLimeContainer,
                            selectedLabelColor = NeonLime
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    )
                }
            }
        }

        // Activity Level
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "مستوى النشاط الأسبوعي",
                style = MaterialTheme.typography.labelLarge,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            ActivityLevel.entries.forEach { level ->
                val selected = activityLevel == level
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) NeonLimeContainer else BgObsidian,
                    border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { activityLevel = level }
                ) {
                    Text(
                        text = level.labelAr,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (selected) NeonLime else TextPrimary,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
                    )
                }
            }
        }

        // Live Stats Summary
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                StatMini("BMI", String.format(Locale.US, "%.1f", previewProfile.bmi))
                StatMini("السعرات", "${previewProfile.targetCalories}")
                StatMini("البروتين", "${previewProfile.targetProteinGrams} جم")
                StatMini("BMR", "${previewProfile.bmr}")
            }
        }

        // Save button
        Button(
            onClick = {
                onSaveProfile(previewProfile)
                onDismiss()
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonLime,
                contentColor = OnNeonLime
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .testTag("profile_save_button")
        ) {
            Icon(Icons.Default.Save, null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("حفظ بياناتي وتحديث الحسابات", fontWeight = FontWeight.ExtraBold)
        }

        // Local JSON Backup & Restore (SAF - zero storage permissions)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "نسخة احتياطية لبياناتك (JSON)",
                    style = MaterialTheme.typography.titleSmall,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "صدّر كل التمارين والأوزان والوجبات والرسائل لملف واحد على جهازك أو Drive، واستورده في أي وقت على أي موبايل.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            val fileName = "nawar_coach_backup_${LocalDate.now()}.json"
                            exportLauncher.launch(fileName)
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_export_backup_button")
                    ) {
                        Icon(Icons.Default.Download, contentDescription = "تصدير نسخة احتياطية", tint = NeonLime, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("تصدير", color = NeonLime, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = { importLauncher.launch(arrayOf("application/json", "*/*")) },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("profile_import_backup_button")
                    ) {
                        Icon(Icons.Default.UploadFile, contentDescription = "استيراد نسخة احتياطية", tint = TextPrimary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("استيراد", color = TextPrimary, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Sign out button
        OutlinedButton(
            onClick = {
                onSignOut()
                onDismiss()
            },
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, ErrorRed.copy(alpha = 0.5f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("profile_sign_out_button")
        ) {
            Icon(Icons.AutoMirrored.Filled.Logout, null, tint = ErrorRed, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("تسجيل الخروج من حساب Google", color = ErrorRed)
        }

        // Delete account & all data button (with confirmation)
        TextButton(
            onClick = { showDeleteConfirmDialog = true },
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .height(48.dp)
                .testTag("profile_delete_account_button")
        ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "حذف الحساب والبيانات", tint = ErrorRed.copy(alpha = 0.8f), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text("حذف الحساب وكل بياناتي نهائيًا", color = ErrorRed.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
        }

        Spacer(Modifier.height(14.dp))
    }

    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            containerColor = SurfaceElevated,
            title = {
                Text("حذف الحساب والبيانات؟", color = ErrorRed, fontWeight = FontWeight.ExtraBold)
            },
            text = {
                Text(
                    "هيمسح ملفك الشخصي من السحابة وكل التمارين والأوزان والوجبات وسجل الوزن والرسائل من الموبايل نهائيًا. يُفضّل تصدير نسخة احتياطية الأول. متأكد؟",
                    color = TextSecondary,
                    style = MaterialTheme.typography.bodySmall
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirmDialog = false
                        onDeleteAccount()
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ErrorRed, contentColor = TextPrimary),
                    modifier = Modifier.testTag("confirm_delete_account_button")
                ) {
                    Text("نعم، احذف نهائيًا", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirmDialog = false }) {
                    Text("إلغاء", color = TextPrimary)
                }
            }
        )
    }
}

@Composable
private fun StatMini(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleMedium, color = NeonLime, fontWeight = FontWeight.ExtraBold)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
    }
}

private fun formatNum(value: Double): String {
    return if (value == value.toLong().toDouble()) value.toLong().toString()
    else String.format(Locale.US, "%.1f", value)
}
