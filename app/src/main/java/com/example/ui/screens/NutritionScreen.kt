package com.example.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.MealImageUtils
import com.example.data.local.MealEntryEntity
import com.example.data.local.SeedData
import com.example.data.model.ActivityLevel
import com.example.data.model.FitnessGoal
import com.example.data.model.Gender
import com.example.data.model.MealScanUiState
import com.example.data.model.MealType
import com.example.data.model.ParsedMealScan
import com.example.data.model.PresetFoodItem
import com.example.data.model.UserProfile
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.SectionCard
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
import com.example.ui.theme.VitalCoral

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NutritionScreen(
    userProfile: UserProfile,
    meals: List<MealEntryEntity>,
    waterCups: Int,
    mealScanState: MealScanUiState = MealScanUiState.Idle,
    onSaveProfile: (UserProfile) -> Unit,
    onAddWaterCups: (Int) -> Unit,
    onAddPresetFood: (PresetFoodItem, MealType) -> Unit,
    onAddCustomMeal: (String, MealType, Int, Int, Int, Int) -> Unit,
    onDeleteMeal: (Long) -> Unit,
    onAnalyzeMealPhoto: (Bitmap) -> Unit = {},
    onSaveScannedMeal: (ParsedMealScan, MealType) -> Unit = { _, _ -> },
    onResetMealScan: () -> Unit = {},
    onImageError: (String) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var showCalculator by remember { mutableStateOf(false) }
    var showPresetPicker by remember { mutableStateOf(false) }
    var showCustomMealDialog by remember { mutableStateOf(false) }
    var showScanSourceDialog by remember { mutableStateOf(false) }

    // Zero-permission Photo Picker (Google Play Policy compliant)
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                val scaled = withContext(Dispatchers.IO) {
                    runCatching { MealImageUtils.decodeScaledBitmapFromUri(context, uri) }.getOrNull()
                }
                if (scaled != null) {
                    onAnalyzeMealPhoto(scaled)
                } else {
                    onImageError("تعذّر قراءة صورة الوجبة، جرّب صورة أخرى.")
                }
            }
        }
    }

    // Direct camera preview capture (zero CAMERA permission required)
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            onAnalyzeMealPhoto(MealImageUtils.scaleDownIfNeeded(bitmap))
        }
    }

    val totalCal = meals.sumOf { it.calories }
    val totalPro = meals.sumOf { it.proteinG }
    val totalCarbs = meals.sumOf { it.carbsG }
    val totalFat = meals.sumOf { it.fatG }

    val remainingCal = (userProfile.targetCalories - totalCal).coerceAtLeast(0)
    val remainingPro = (userProfile.targetProteinGrams - totalPro).coerceAtLeast(0)
    val calProgress = (totalCal.toFloat() / userProfile.targetCalories.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterProgress = (waterCups.toFloat() / userProfile.waterGoalCups.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Column {
                    Text(
                        text = "السعرات والماء والتغذية",
                        style = MaterialTheme.typography.headlineMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "الهدف الحالي: ${userProfile.goal.labelAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = NeonLime
                    )
                }
            }

            // Daily Calories & Macros Dashboard
            item {
                SectionCard(borderColor = EnergyAmber.copy(alpha = 0.3f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            CircularProgressRing(
                                progress = calProgress,
                                color = EnergyAmber,
                                strokeWidth = 10.dp,
                                size = 108.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text(
                                        text = String.format("%,d", remainingCal),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = EnergyAmber,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "متبقي",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "المستهلك $totalCal / ${userProfile.targetCalories} سعرة",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary
                                )
                                MacroProgressBar(
                                    label = "بروتين (متبقي ${remainingPro}جم)",
                                    value = totalPro,
                                    target = userProfile.targetProteinGrams,
                                    color = NeonLime
                                )
                                MacroProgressBar(
                                    label = "كاربوهيدرات",
                                    value = totalCarbs,
                                    target = userProfile.targetCarbsGrams,
                                    color = HydrationCyan
                                )
                                MacroProgressBar(
                                    label = "دهون صحية",
                                    value = totalFat,
                                    target = userProfile.targetFatGrams,
                                    color = VitalCoral
                                )
                            }
                        }
                    }
                }
            }

            // One-Tap Water Counter Card
            item {
                SectionCard(borderColor = HydrationCyan.copy(alpha = 0.35f)) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape)
                                        .background(HydrationCyan.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.WaterDrop, null, tint = HydrationCyan)
                                }
                                Column {
                                    Text("متابعة شرب الماء", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "${waterCups * 250} مل من أصل ${userProfile.waterGoalCups * 250} مل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = HydrationCyan
                                    )
                                }
                            }
                            Text(
                                text = "$waterCups/${userProfile.waterGoalCups}",
                                style = MaterialTheme.typography.displayMedium,
                                color = HydrationCyan,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }

                        LinearProgressIndicator(
                            progress = { waterProgress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(10.dp)
                                .clip(RoundedCornerShape(50)),
                            color = HydrationCyan,
                            trackColor = SurfaceElevated
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onAddWaterCups(-1) },
                                border = BorderStroke(1.dp, BorderSubtle),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("water_minus_one")
                            ) {
                                Icon(Icons.Default.Remove, contentDescription = "نقص كوب ماء", tint = TextSecondary)
                            }
                            Button(
                                onClick = { onAddWaterCups(1) },
                                colors = ButtonDefaults.buttonColors(containerColor = HydrationCyan, contentColor = BgObsidian),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("water_plus_one")
                            ) {
                                Icon(Icons.Default.Add, null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("كوب (250 مل)")
                            }
                            OutlinedButton(
                                onClick = { onAddWaterCups(2) },
                                border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("water_plus_two")
                            ) {
                                Text("+500 مل", color = HydrationCyan)
                            }
                        }
                    }
                }
            }

            // Expandable BMR / TDEE Calculator Card
            item {
                SectionCard {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { showCalculator = !showCalculator }
                                .padding(vertical = 4.dp)
                                .testTag("toggle_bmr_calculator"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Calculate, null, tint = NeonLime)
                                Column {
                                    Text("حاسبة السعرات (BMR / TDEE)", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                                    Text(
                                        text = "الأساسي ${userProfile.bmr} • اليومي ${userProfile.tdee} سعرة",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                            }
                            Icon(
                                imageVector = if (showCalculator) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = "فتح أو إغلاق الحاسبة",
                                tint = NeonLime
                            )
                        }

                        AnimatedVisibility(visible = showCalculator) {
                            BmrCalculatorForm(
                                initial = userProfile,
                                onSave = { updated ->
                                    onSaveProfile(updated)
                                    showCalculator = false
                                }
                            )
                        }
                    }
                }
            }

            // Meal Logging Actions + AI Vision Meal Photo Scanner
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = NeonLime.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable { showScanSourceDialog = true }
                            .testTag("ai_scan_meal_button")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(NeonLime),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CameraAlt,
                                    contentDescription = "تصوير الوجبة",
                                    tint = OnNeonLime,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Text(
                                        text = "تحليل وجبة بالصورة",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = NeonLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                                Text(
                                    text = "صوّر طبقك أو اختاره من المعرض لحساب السعرات والبروتين تلقائيًا",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = { showPresetPicker = true },
                            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_preset_foods_button")
                        ) {
                            Icon(Icons.Default.Restaurant, null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("أكلات جاهزة")
                        }
                        OutlinedButton(
                            onClick = { showCustomMealDialog = true },
                            border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.5f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("open_custom_meal_button")
                        ) {
                            Icon(Icons.Default.Add, null, tint = NeonLime, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("وجبة يدوية", color = NeonLime)
                        }
                    }
                }
            }

            // Meals Header
            item {
                Text(
                    text = "وجبات اليوم (${meals.size})",
                    style = MaterialTheme.typography.titleMedium,
                    color = TextPrimary
                )
            }

            if (meals.isEmpty()) {
                item {
                    SectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Default.Restaurant, null, tint = TextMuted, modifier = Modifier.size(34.dp))
                            Text("لسه مسجلتش وجبات النهاردة", style = MaterialTheme.typography.titleMedium, color = TextSecondary)
                            Text("اختار بسرعة من قائمة الأكلات المصرية أو أضف وجبتك يدويًا.", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                    }
                }
            } else {
                items(meals, key = { it.id }) { meal ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = SurfaceCard,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = meal.nameAr,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${meal.mealType} • بروتين ${meal.proteinG}جم • كارب ${meal.carbsG}جم • دهون ${meal.fatG}جم",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary
                                )
                            }
                            Text(
                                text = "${meal.calories} س",
                                style = MaterialTheme.typography.titleMedium,
                                color = EnergyAmber,
                                fontWeight = FontWeight.Bold
                            )
                            IconButton(onClick = { onDeleteMeal(meal.id) }) {
                                Icon(Icons.Default.Delete, contentDescription = "حذف الوجبة", tint = ErrorRed)
                            }
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(80.dp)) }
        }
    }

    if (showPresetPicker) {
        ModalBottomSheet(
            onDismissRequest = { showPresetPicker = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            PresetFoodPickerSheet(
                onSelect = { food, type ->
                    onAddPresetFood(food, type)
                    showPresetPicker = false
                }
            )
        }
    }

    if (showCustomMealDialog) {
        CustomMealDialog(
            onDismiss = { showCustomMealDialog = false },
            onSave = { name, type, cal, pro, carb, fat ->
                onAddCustomMeal(name, type, cal, pro, carb, fat)
                showCustomMealDialog = false
            }
        )
    }

    if (showScanSourceDialog) {
        AlertDialog(
            onDismissRequest = { showScanSourceDialog = false },
            containerColor = SurfaceElevated,
            title = {
                Text("تحليل وجبة بالصورة", style = MaterialTheme.typography.titleLarge, color = TextPrimary)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "اختار طريقة إضافة صورة الوجبة وهنقدّرلك السعرات والماكروز فورًا:",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                    Button(
                        onClick = {
                            showScanSourceDialog = false
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scan_from_gallery_button")
                    ) {
                        Icon(Icons.Default.PhotoLibrary, null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("اختيار صورة من المعرض")
                    }
                    OutlinedButton(
                        onClick = {
                            showScanSourceDialog = false
                            runCatching { cameraLauncher.launch(null) }
                        },
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("scan_from_camera_button")
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = NeonLime, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("تصوير مباشر بالكاميرا", color = NeonLime)
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showScanSourceDialog = false }) {
                    Text("إلغاء", color = TextSecondary)
                }
            }
        )
    }

    if (mealScanState !is MealScanUiState.Idle) {
        ModalBottomSheet(
            onDismissRequest = onResetMealScan,
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            MealScanResultSheetContent(
                state = mealScanState,
                onSave = onSaveScannedMeal,
                onRetry = {
                    onResetMealScan()
                    showScanSourceDialog = true
                },
                onDismiss = onResetMealScan
            )
        }
    }
}

@Composable
private fun MealScanResultSheetContent(
    state: MealScanUiState,
    onSave: (ParsedMealScan, MealType) -> Unit,
    onRetry: () -> Unit,
    onDismiss: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (state) {
            MealScanUiState.Idle -> Unit
            MealScanUiState.Analyzing -> {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    CircularProgressIndicator(color = NeonLime, strokeWidth = 3.dp)
                    Text(
                        text = "Nawar كوتش بيحلّل طبقك...",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "جاري تقدير السعرات والبروتين والكارب والدهون من الصورة",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary
                    )
                }
            }
            is MealScanUiState.Error -> {
                Text(
                    text = "مقدرناش نحلل الصورة",
                    style = MaterialTheme.typography.titleLarge,
                    color = ErrorRed,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = state.message,
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = onRetry,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("تجربة صورة تانية") }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) { Text("إغلاق", color = TextSecondary) }
                }
            }
            is MealScanUiState.Preview -> {
                val meal = state.meal
                var name by remember(meal) { mutableStateOf(meal.mealNameAr) }
                var portion by remember(meal) { mutableStateOf(meal.estimatedPortionAr) }
                var cal by remember(meal) { mutableStateOf(meal.calories.toString()) }
                var pro by remember(meal) { mutableStateOf(meal.proteinG.toString()) }
                var carb by remember(meal) { mutableStateOf(meal.carbsG.toString()) }
                var fat by remember(meal) { mutableStateOf(meal.fatG.toString()) }
                var type by remember(meal) { mutableStateOf(MealType.LUNCH) }

                Text(
                    text = "نتيجة تحليل الوجبة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                if (meal.coachTipAr.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NeonLime.copy(alpha = 0.12f),
                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.35f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = meal.coachTipAr,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextPrimary,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الوجبة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = portion,
                    onValueChange = { portion = it },
                    label = { Text("تقدير الكمية") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealType.entries.forEach { t ->
                        val active = type == t
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (active) NeonLime else SurfaceElevated,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { type = t }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 9.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = t.labelAr.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (active) OnNeonLime else TextSecondary
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = cal,
                        onValueChange = { cal = it.filter(Char::isDigit) },
                        label = { Text("سعرات") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pro,
                        onValueChange = { pro = it.filter(Char::isDigit) },
                        label = { Text("بروتين جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carb,
                        onValueChange = { carb = it.filter(Char::isDigit) },
                        label = { Text("كارب جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = { Text("دهون جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            onSave(
                                ParsedMealScan(
                                    mealNameAr = name.ifBlank { meal.mealNameAr },
                                    estimatedPortionAr = portion,
                                    calories = cal.toIntOrNull() ?: meal.calories,
                                    proteinG = pro.toIntOrNull() ?: meal.proteinG,
                                    carbsG = carb.toIntOrNull() ?: meal.carbsG,
                                    fatG = fat.toIntOrNull() ?: meal.fatG,
                                    coachTipAr = meal.coachTipAr
                                ),
                                type
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("save_scanned_meal_button")
                    ) { Text("حفظ في وجبات اليوم") }
                    OutlinedButton(
                        onClick = onDismiss,
                        border = BorderStroke(1.dp, BorderSubtle),
                        modifier = Modifier.height(48.dp)
                    ) { Text("إلغاء", color = TextSecondary) }
                }
            }
        }
        Spacer(Modifier.height(14.dp))
    }
}

@Composable
private fun MacroProgressBar(
    label: String,
    value: Int,
    target: Int,
    color: Color
) {
    val progress = (value.toFloat() / target.coerceAtLeast(1)).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
            Text("${value}/${target} جم", style = MaterialTheme.typography.labelSmall, color = color, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = color,
            trackColor = SurfaceElevated
        )
    }
}

@Composable
private fun BmrCalculatorForm(
    initial: UserProfile,
    onSave: (UserProfile) -> Unit
) {
    var weightText by remember { mutableStateOf(initial.weightKg.toInt().toString()) }
    var heightText by remember { mutableStateOf(initial.heightCm.toInt().toString()) }
    var ageText by remember { mutableStateOf(initial.age.toString()) }
    var gender by remember { mutableStateOf(initial.gender) }
    var activity by remember { mutableStateOf(initial.activityLevel) }
    var goal by remember { mutableStateOf(initial.goal) }

    val preview = UserProfile(
        weightKg = weightText.toDoubleOrNull()?.coerceIn(30.0, 250.0) ?: initial.weightKg,
        heightCm = heightText.toDoubleOrNull()?.coerceIn(120.0, 230.0) ?: initial.heightCm,
        age = ageText.toIntOrNull()?.coerceIn(12, 100) ?: initial.age,
        gender = gender,
        activityLevel = activity,
        goal = goal,
        waterGoalCups = initial.waterGoalCups,
        defaultRestSeconds = initial.defaultRestSeconds
    )

    Column(
        modifier = Modifier.padding(top = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(
                value = weightText,
                onValueChange = { weightText = it.filter(Char::isDigit) },
                label = { Text("الوزن كجم") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = heightText,
                onValueChange = { heightText = it.filter(Char::isDigit) },
                label = { Text("الطول سم") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = ageText,
                onValueChange = { ageText = it.filter(Char::isDigit) },
                label = { Text("العمر") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }

        // Gender
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Gender.entries.forEach { g ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (gender == g) NeonLime else SurfaceElevated,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { gender = g }
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp), contentAlignment = Alignment.Center) {
                        Text(g.labelAr, color = if (gender == g) OnNeonLime else TextSecondary, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        // Goal
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FitnessGoal.entries.forEach { g ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (goal == g) EnergyAmber else SurfaceElevated,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { goal = g }
                ) {
                    Box(modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = g.labelAr.substringBefore(" "),
                            color = if (goal == g) BgObsidian else TextSecondary,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }

        // Activity
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("مستوى النشاط:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            ActivityLevel.entries.forEach { act ->
                val active = activity == act
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (active) SuccessMint.copy(alpha = 0.16f) else SurfaceElevated,
                    border = BorderStroke(1.dp, if (active) SuccessMint else BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { activity = act }
                ) {
                    Text(
                        text = act.labelAr,
                        color = if (active) SuccessMint else TextPrimary,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        }

        Surface(shape = RoundedCornerShape(14.dp), color = SurfaceElevated) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("الهدف المحسوب:", style = MaterialTheme.typography.labelLarge, color = TextSecondary)
                Text(
                    text = "${preview.targetCalories} سعرة • ${preview.targetProteinGrams} جم بروتين",
                    style = MaterialTheme.typography.labelLarge,
                    color = NeonLime
                )
            }
        }

        Button(
            onClick = { onSave(preview) },
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("save_bmr_profile_button")
        ) {
            Text("اعتماد الخطة وحفظها")
        }
    }
}

@Composable
private fun PresetFoodPickerSheet(
    onSelect: (PresetFoodItem, MealType) -> Unit
) {
    var selectedType by remember { mutableStateOf(MealType.LUNCH) }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("أكلات مصرية وعربية جاهزة", style = MaterialTheme.typography.headlineMedium, color = TextPrimary)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            MealType.entries.forEach { t ->
                val active = selectedType == t
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (active) NeonLime else SurfaceElevated,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(50))
                        .clickable { selectedType = t }
                ) {
                    Text(
                        text = t.labelAr.substringBefore(" "),
                        color = if (active) OnNeonLime else TextSecondary,
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    )
                }
            }
        }
        LazyColumn(
            modifier = Modifier.height(340.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(SeedData.egyptianPresetFoods) { food ->
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceElevated,
                    border = BorderStroke(1.dp, BorderSubtle),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelect(food, selectedType) }
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(food.nameAr, style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                            Text(
                                text = "${food.servingLabel} • بروتين ${food.proteinG}جم • كارب ${food.carbsG}جم",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "+ ${food.calories} س",
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonLime
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(16.dp))
    }
}

@Composable
private fun CustomMealDialog(
    onDismiss: () -> Unit,
    onSave: (String, MealType, Int, Int, Int, Int) -> Unit
) {
    var name by remember { mutableStateOf("") }
    var calories by remember { mutableStateOf("") }
    var protein by remember { mutableStateOf("") }
    var carbs by remember { mutableStateOf("") }
    var fat by remember { mutableStateOf("") }
    var type by remember { mutableStateOf(MealType.LUNCH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = { Text("إضافة وجبة يدوية", style = MaterialTheme.typography.titleLarge, color = TextPrimary) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("اسم الوجبة") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MealType.entries.forEach { t ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (type == t) NeonLime else SurfaceCard,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { type = t }
                        ) {
                            Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = t.labelAr.substringBefore(" "),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (type == t) OnNeonLime else TextSecondary
                                )
                            }
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = calories,
                        onValueChange = { calories = it.filter(Char::isDigit) },
                        label = { Text("سعرات") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = protein,
                        onValueChange = { protein = it.filter(Char::isDigit) },
                        label = { Text("بروتين جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = carbs,
                        onValueChange = { carbs = it.filter(Char::isDigit) },
                        label = { Text("كارب جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = fat,
                        onValueChange = { fat = it.filter(Char::isDigit) },
                        label = { Text("دهون جم") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onSave(
                            name,
                            type,
                            calories.toIntOrNull() ?: 0,
                            protein.toIntOrNull() ?: 0,
                            carbs.toIntOrNull() ?: 0,
                            fat.toIntOrNull() ?: 0
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime)
            ) { Text("إضافة") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}
