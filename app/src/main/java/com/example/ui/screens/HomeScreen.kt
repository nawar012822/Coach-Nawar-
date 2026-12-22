package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Watch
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
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.WorkoutDayEntity
import com.example.data.model.HealthMetrics
import com.example.data.model.HealthSyncStatus
import com.example.data.model.ReminderSettings
import com.example.data.model.UserProfile
import com.example.data.model.arabDayName
import com.example.ui.components.CircularProgressRing
import com.example.ui.components.HomeRecoveryPreviewCard
import com.example.ui.components.MetricMiniTile
import com.example.ui.components.SectionCard
import com.example.ui.components.UserAvatar
import com.example.ui.theme.BgObsidian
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
import com.example.ui.theme.VitalCoral
import com.example.viewmodel.DayWorkoutSummary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    days: List<WorkoutDayEntity>,
    todayDayIndex: Int,
    isTodayOverridden: Boolean,
    darkTheme: Boolean,
    todaySummary: DayWorkoutSummary?,
    healthMetrics: HealthMetrics,
    isRefreshingHealth: Boolean,
    userProfile: UserProfile,
    consumedCalories: Int,
    consumedProtein: Int,
    waterCups: Int,
    reminders: ReminderSettings,
    overallRecoveryPercent: Int = 100,
    readyMuscles: List<String> = emptyList(),
    fatiguedCount: Int = 0,
    onToggleTheme: () -> Unit,
    onOpenProfile: () -> Unit = {},
    onSetTodayWorkoutDay: (Int) -> Unit,
    onUseAutoTodayDay: () -> Unit,
    onAlignTwoOnOneOff: (Int, Int) -> Unit = { _, _ -> },
    onShiftWeek: (Int) -> Unit = {},
    onRequestHealthPermissions: () -> Unit,
    onOpenHealthSettings: () -> Unit,
    onRefreshHealth: () -> Unit,
    onSaveManualHealth: (Long, Int, Int) -> Unit,
    onAddWaterCup: () -> Unit,
    onOpenWorkoutTab: () -> Unit,
    onOpenProgressTab: () -> Unit = {},
    onOpenNutritionTab: () -> Unit,
    onOpenAiCoachTab: () -> Unit,
    onSaveReminders: (ReminderSettings) -> Unit,
    onTestNotification: () -> Unit,
    onSendMotivationNow: () -> Unit = {},
    onRequestNotificationPermission: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showManualDialog by remember { mutableStateOf(false) }
    var showRemindersSheet by remember { mutableStateOf(false) }
    var showTodayPickerSheet by remember { mutableStateOf(false) }
    var showWeeklyAlignerSheet by remember { mutableStateOf(false) }
    var showWatchGuideSheet by remember { mutableStateOf(false) }

    val remainingCalories = (userProfile.targetCalories - consumedCalories).coerceAtLeast(0)
    val calorieProgress = (consumedCalories.toFloat() / userProfile.targetCalories.coerceAtLeast(1)).coerceIn(0f, 1f)
    val waterProgress = (waterCups.toFloat() / userProfile.waterGoalCups.coerceAtLeast(1)).coerceIn(0f, 1f)

    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 680.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top greeting bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { onOpenProfile() }
                            .testTag("open_profile_header_button")
                    ) {
                        UserAvatar(
                            displayName = userProfile.displayName,
                            localAvatarPath = userProfile.localAvatarPath,
                            photoUrl = userProfile.photoUrl,
                            size = 48.dp
                        )
                        Column {
                            Text(
                                text = "أهلاً يا ${userProfile.firstNameOrDefault} • ${arabDayName(todayDayIndex)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonLime,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Nawar كوتش",
                                style = MaterialTheme.typography.headlineMedium,
                                color = TextPrimary,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Surface(
                            shape = CircleShape,
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            IconButton(
                                onClick = onToggleTheme,
                                modifier = Modifier.testTag("toggle_theme_button")
                            ) {
                                Icon(
                                    imageVector = if (darkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                    contentDescription = if (darkTheme) "تفعيل الوضع الفاتح" else "تفعيل الوضع الداكن",
                                    tint = TextPrimary
                                )
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = SurfaceCard,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            IconButton(
                                onClick = {
                                    onRequestNotificationPermission()
                                    showRemindersSheet = true
                                },
                                modifier = Modifier.testTag("open_reminders_button")
                            ) {
                                Icon(
                                    imageVector = if (reminders.workoutEnabled || reminders.waterEnabled || reminders.mealEnabled) {
                                        Icons.Default.NotificationsActive
                                    } else {
                                        Icons.Default.Notifications
                                    },
                                    contentDescription = "إعدادات التنبيهات المحلية",
                                    tint = NeonLime
                                )
                            }
                        }
                    }
                }
            }

            // Hero Today Workout Summary Card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(26.dp))
                        .clickable { onOpenWorkoutTab() }
                        .testTag("home_today_summary_card"),
                    shape = RoundedCornerShape(26.dp),
                    color = SurfaceCard,
                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.25f))
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_gym_1797767909134),
                            contentDescription = "خلفية صالة الجيم",
                            contentScale = ContentScale.Crop,
                            alpha = 0.42f,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(204.dp)
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(204.dp)
                                .background(
                                    Brush.verticalGradient(
                                        listOf(
                                            Color(0x660B0E14),
                                            Color(0xEB0B0E14)
                                        )
                                    )
                                )
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(204.dp)
                                .padding(18.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = NeonLime.copy(alpha = 0.20f),
                                    border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.55f))
                                ) {
                                    Text(
                                        text = when {
                                            todaySummary?.day?.isRestDay == true -> "اليوم: راحة واستشفاء"
                                            isTodayOverridden -> "تمرين اليوم (محدد يدويًا)"
                                            else -> "تمرين النهاردة"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFE2EEFF),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }
                                Text(
                                    text = todaySummary?.day?.titleAr ?: "سحب وقطنية",
                                    style = MaterialTheme.typography.displayMedium,
                                    color = Color(0xFFF8FAFC),
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = todaySummary?.day?.focusMusclesAr ?: "صدر • كتف • ترايسبس • بطن",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color(0xFFCBD5E1),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(Modifier.height(4.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onOpenWorkoutTab,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = NeonLime,
                                            contentColor = OnNeonLime
                                        ),
                                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("start_workout_cta")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.FitnessCenter,
                                            contentDescription = null,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(5.dp))
                                        Text(
                                            text = if ((todaySummary?.completedSets ?: 0) > 0) "استكمال" else "ابدأ",
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                    OutlinedButton(
                                        onClick = { showTodayPickerSheet = true },
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("change_today_workout_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "تغيير",
                                            color = Color.White,
                                            style = MaterialTheme.typography.labelLarge
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            val isRestToday = todaySummary?.day?.isRestDay == true
                            CircularProgressRing(
                                progress = if (isRestToday) 1f else (todaySummary?.progress ?: 0f),
                                color = if (isRestToday) SuccessMint else NeonLime,
                                trackColor = Color.White.copy(alpha = 0.16f),
                                strokeWidth = 9.dp,
                                size = 94.dp
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    if (isRestToday) {
                                        Text(
                                            text = "استشفاء",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if ((todaySummary?.totalSets ?: 0) > 0) {
                                                "إطالات ${todaySummary?.completedSets ?: 0}/${todaySummary?.totalSets ?: 0}"
                                            } else {
                                                "يوم راحة"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    } else {
                                        Text(
                                            text = "${((todaySummary?.progress ?: 0f) * 100).toInt()}%",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = "${todaySummary?.completedSets ?: 0}/${todaySummary?.totalSets ?: 0}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color(0xFFCBD5E1)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Muscle Recovery Readiness Preview Card
            item {
                HomeRecoveryPreviewCard(
                    overallPercent = overallRecoveryPercent,
                    readyMuscles = readyMuscles,
                    fatiguedCount = fatiguedCount,
                    onOpenProgressTab = onOpenProgressTab
                )
            }

            // Oraimo Smartwatch & Health Connect Card
            item {
                SectionCard(
                    borderColor = when (healthMetrics.status) {
                        HealthSyncStatus.CONNECTED_SYNCED -> SuccessMint.copy(alpha = 0.45f)
                        HealthSyncStatus.MANUAL_FALLBACK -> HydrationCyan.copy(alpha = 0.35f)
                        else -> BorderSubtle
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(HydrationCyan.copy(alpha = 0.14f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Watch,
                                        contentDescription = "ساعة Oraimo Watch 6 (OSW-807)",
                                        tint = HydrationCyan,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Oraimo Watch 6 (OSW-807)",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    val badgeColor = when {
                                        healthMetrics.status == HealthSyncStatus.CONNECTED_SYNCED -> SuccessMint
                                        healthMetrics.isManual -> HydrationCyan
                                        else -> EnergyAmber
                                    }
                                    val badgeLabel = when {
                                        healthMetrics.status == HealthSyncStatus.CONNECTED_SYNCED -> "متصل تلقائيًا"
                                        healthMetrics.isManual -> "إدخال يدوي احتياطي"
                                        healthMetrics.status == HealthSyncStatus.NEEDS_PERMISSION -> "يحتاج صلاحية قراءة"
                                        healthMetrics.status == HealthSyncStatus.CONNECTED_NO_DATA -> "لا توجد بيانات اليوم"
                                        else -> "Health Connect غير متاح"
                                    }
                                    Text(
                                        text = "$badgeLabel • ${healthMetrics.lastSyncedLabel}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = badgeColor
                                    )
                                }
                            }
                            IconButton(
                                onClick = onRefreshHealth,
                                modifier = Modifier.testTag("sync_health_button")
                            ) {
                                if (isRefreshingHealth) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = NeonLime,
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.Refresh,
                                        contentDescription = "تحديث البيانات الصحية",
                                        tint = TextSecondary
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            MetricMiniTile(
                                label = "الخطوات",
                                value = if (healthMetrics.steps > 0) String.format("%,d", healthMetrics.steps) else "0",
                                unit = "خطوة",
                                accent = NeonLime,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.DirectionsWalk,
                                        contentDescription = null,
                                        tint = NeonLime,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            MetricMiniTile(
                                label = "المحروق",
                                value = healthMetrics.caloriesBurned.toString(),
                                unit = "سعرة",
                                accent = EnergyAmber,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.LocalFireDepartment,
                                        contentDescription = null,
                                        tint = EnergyAmber,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                            MetricMiniTile(
                                label = "النبض",
                                value = if (healthMetrics.heartRateBpm > 0) healthMetrics.heartRateBpm.toString() else "--",
                                unit = "BPM",
                                accent = VitalCoral,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Default.Favorite,
                                        contentDescription = null,
                                        tint = VitalCoral,
                                        modifier = Modifier.size(16.dp)
                                    )
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (healthMetrics.statusMessageAr.isNotBlank()) {
                            Text(
                                text = healthMetrics.statusMessageAr,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            text = "ملحوظة: الحرق النشط للمتابعة فقط ولا يُضاف فوق هدف السعرات اليومي لتجنّب الحساب المزدوج.",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            if (healthMetrics.status == HealthSyncStatus.NEEDS_PERMISSION) {
                                Button(
                                    onClick = onRequestHealthPermissions,
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = NeonLime,
                                        contentColor = OnNeonLime
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("grant_health_permission_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Sync,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("ربط Health Connect", style = MaterialTheme.typography.labelLarge)
                                }
                            } else if (healthMetrics.status == HealthSyncStatus.UNAVAILABLE_UPDATE_REQUIRED ||
                                healthMetrics.status == HealthSyncStatus.UNAVAILABLE_NOT_INSTALLED
                            ) {
                                OutlinedButton(
                                    onClick = onOpenHealthSettings,
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("إعداد Health Connect", color = TextPrimary)
                                }
                            }

                            OutlinedButton(
                                onClick = { showManualDialog = true },
                                border = BorderStroke(1.dp, HydrationCyan.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("manual_health_entry_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = HydrationCyan,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text("إدخال يدوي", color = HydrationCyan, style = MaterialTheme.typography.labelLarge)
                            }
                        }

                        OutlinedButton(
                            onClick = { showWatchGuideSheet = true },
                            border = BorderStroke(1.dp, BorderSubtle),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("open_oraimo_watch6_guide")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Watch,
                                contentDescription = null,
                                tint = TextSecondary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "طريقة ربط Oraimo Watch 6 (OSW-807) وإشعاراتها",
                                color = TextPrimary,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }

            // Calories & Water Today Summary
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Remaining Calories Card
                    SectionCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenNutritionTab() }
                            .testTag("home_calories_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Restaurant,
                                    contentDescription = null,
                                    tint = EnergyAmber,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = "السعرات المتبقية",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = TextPrimary
                                )
                            }
                            Text(
                                text = String.format("%,d", remainingCalories),
                                style = MaterialTheme.typography.displayMedium,
                                color = EnergyAmber,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "أكلت $consumedCalories من ${userProfile.targetCalories} • بروتين ${consumedProtein}جم",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            LinearProgressIndicator(
                                progress = { calorieProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = EnergyAmber,
                                trackColor = SurfaceElevated
                            )
                        }
                    }

                    // Water Intake Quick Card
                    SectionCard(
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.WaterDrop,
                                        contentDescription = null,
                                        tint = HydrationCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "الماء اليوم",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = TextPrimary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "$waterCups/${userProfile.waterGoalCups}",
                                        style = MaterialTheme.typography.displayMedium,
                                        color = HydrationCyan,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                    Text(
                                        text = "${waterCups * 250} مل",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TextSecondary
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = HydrationCyan,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { onAddWaterCup() }
                                        .testTag("home_add_water_cup")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = "إضافة كوب ماء",
                                            tint = BgObsidian,
                                            modifier = Modifier.size(24.dp)
                                        )
                                    }
                                }
                            }
                            LinearProgressIndicator(
                                progress = { waterProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = HydrationCyan,
                                trackColor = SurfaceElevated
                            )
                        }
                    }
                }
            }

            // Quick AI Coach CTA Banner
            item {
                SectionCard(
                    modifier = Modifier
                        .clickable { onOpenAiCoachTab() }
                        .testTag("home_ai_coach_card"),
                    borderColor = NeonLime.copy(alpha = 0.28f),
                    backgroundColor = SurfaceElevated
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Text(
                                text = "محتار في جهاز أو أكلة في الجيم؟",
                                style = MaterialTheme.typography.titleMedium,
                                color = TextPrimary
                            )
                            Text(
                                text = "اسأل الكوتش الذكي باللهجة المصرية وهيرد عليك فورًا!",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(NeonLime),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "فتح الكوتش الذكي",
                                tint = OnNeonLime
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(76.dp)) }
        }
    }

    if (showManualDialog) {
        ManualHealthDialog(
            initialSteps = healthMetrics.steps,
            initialCalories = healthMetrics.caloriesBurned,
            initialHeartRate = healthMetrics.heartRateBpm,
            onDismiss = { showManualDialog = false },
            onSave = { s, c, hr ->
                onSaveManualHealth(s, c, hr)
                showManualDialog = false
            }
        )
    }

    if (showRemindersSheet) {
        ModalBottomSheet(
            onDismissRequest = { showRemindersSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            RemindersSheetContent(
                settings = reminders,
                onSave = { updated ->
                    onSaveReminders(updated)
                    showRemindersSheet = false
                },
                onTestNotification = onTestNotification,
                onSendMotivationNow = onSendMotivationNow
            )
        }
    }

    if (showTodayPickerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showTodayPickerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            SelectTodayWorkoutSheet(
                days = days,
                activeTodayDayIndex = todayDayIndex,
                isTodayOverridden = isTodayOverridden,
                onSelectDay = { idx ->
                    onSetTodayWorkoutDay(idx)
                    showTodayPickerSheet = false
                },
                onUseAuto = {
                    onUseAutoTodayDay()
                    showTodayPickerSheet = false
                },
                onOpenWeeklyAligner = {
                    showTodayPickerSheet = false
                    showWeeklyAlignerSheet = true
                }
            )
        }
    }

    if (showWeeklyAlignerSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWeeklyAlignerSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            WeeklyScheduleAlignerSheet(
                days = days,
                todayDayIndex = todayDayIndex,
                selectedDayIndex = todayDayIndex,
                onAlignTwoOnOneOff = onAlignTwoOnOneOff,
                onShiftWeek = onShiftWeek,
                onOpenDayEditor = onOpenWorkoutTab,
                onDismiss = { showWeeklyAlignerSheet = false }
            )
        }
    }

    if (showWatchGuideSheet) {
        ModalBottomSheet(
            onDismissRequest = { showWatchGuideSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = SurfaceCard
        ) {
            OraimoWatch6SetupSheet(
                onOpenHealthSettings = {
                    showWatchGuideSheet = false
                    onOpenHealthSettings()
                },
                onRequestPermissions = {
                    showWatchGuideSheet = false
                    onRequestHealthPermissions()
                },
                onDismiss = { showWatchGuideSheet = false }
            )
        }
    }
}

@Composable
private fun SelectTodayWorkoutSheet(
    days: List<WorkoutDayEntity>,
    activeTodayDayIndex: Int,
    isTodayOverridden: Boolean,
    onSelectDay: (Int) -> Unit,
    onUseAuto: () -> Unit,
    onOpenWeeklyAligner: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(
            text = "حدد تمرين النهاردة",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary,
            fontWeight = FontWeight.ExtraBold
        )
        Text(
            text = "عايز تظبط الأسبوع كله بضغطة (مثلاً النهاردة سحب وبكرة راحة)؟ استخدم الزر اللي تحت.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Button(
            onClick = onOpenWeeklyAligner,
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_weekly_aligner_from_home")
        ) {
            Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("ضبط ترتيب الأسبوع كله بضغطة", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.ExtraBold)
        }

        days.forEach { day ->
            val selected = day.dayIndex == activeTodayDayIndex
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (selected) NeonLime.copy(alpha = 0.14f) else SurfaceElevated,
                border = BorderStroke(1.dp, if (selected) NeonLime else BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .clickable { onSelectDay(day.dayIndex) }
                    .testTag("pick_today_day_${day.dayIndex}")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${arabDayName(day.dayIndex)} • ${day.titleAr}",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) NeonLime else TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (day.isRestDay) "راحة واستشفاء" else day.focusMusclesAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    if (selected) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "محدد",
                            tint = NeonLime
                        )
                    }
                }
            }
        }

        if (isTodayOverridden) {
            OutlinedButton(
                onClick = onUseAuto,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("الرجوع للتلقائي حسب يوم الأسبوع", color = TextPrimary)
            }
        }
        Spacer(Modifier.height(18.dp))
    }
}

@Composable
private fun ManualHealthDialog(
    initialSteps: Long,
    initialCalories: Int,
    initialHeartRate: Int,
    onDismiss: () -> Unit,
    onSave: (Long, Int, Int) -> Unit
) {
    var stepsText by remember { mutableStateOf(if (initialSteps > 0) initialSteps.toString() else "") }
    var caloriesText by remember { mutableStateOf(if (initialCalories > 0) initialCalories.toString() else "") }
    var hrText by remember { mutableStateOf(if (initialHeartRate > 0) initialHeartRate.toString() else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceElevated,
        title = {
            Text(
                text = "إدخال قراءات Oraimo Watch 6 يدويًا",
                style = MaterialTheme.typography.titleLarge,
                color = TextPrimary
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "استخدم هذه الخانات الاحتياطية إذا لم تتم مزامنة Health Connect بعد.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
                OutlinedTextField(
                    value = stepsText,
                    onValueChange = { stepsText = it.filter(Char::isDigit) },
                    label = { Text("عدد الخطوات") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = caloriesText,
                    onValueChange = { caloriesText = it.filter(Char::isDigit) },
                    label = { Text("السعرات المحروقة") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = hrText,
                    onValueChange = { hrText = it.filter(Char::isDigit) },
                    label = { Text("معدل ضربات القلب (BPM)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        stepsText.toLongOrNull() ?: 0L,
                        caloriesText.toIntOrNull() ?: 0,
                        hrText.toIntOrNull() ?: 0
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime)
            ) {
                Text("حفظ")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("إلغاء", color = TextSecondary) }
        }
    )
}

@Composable
private fun RemindersSheetContent(
    settings: ReminderSettings,
    onSave: (ReminderSettings) -> Unit,
    onTestNotification: () -> Unit,
    onSendMotivationNow: () -> Unit
) {
    var workoutEnabled by remember(settings) { mutableStateOf(settings.workoutEnabled) }
    var workoutHour by remember(settings) { mutableIntStateOf(settings.workoutHour) }
    var waterEnabled by remember(settings) { mutableStateOf(settings.waterEnabled) }
    var mealEnabled by remember(settings) { mutableStateOf(settings.mealEnabled) }
    var motivationEnabled by remember(settings) { mutableStateOf(settings.motivationEnabled) }
    var motivationIntervalHours by remember(settings) { mutableIntStateOf(settings.motivationIntervalHours) }
    var preWorkoutMotivationEnabled by remember(settings) { mutableStateOf(settings.preWorkoutMotivationEnabled) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "التنبيهات والتشجيع (Oraimo Watch 6)",
            style = MaterialTheme.typography.headlineMedium,
            color = TextPrimary
        )
        Text(
            text = "تصلك التنبيهات والرسائل التشجيعية على هاتفك وتنعكس تلقائيًا على ساعة Oraimo Watch 6 عند تفعيل إشعارات التطبيق في oraimo health.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        // Workout toggle + hour picker
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceElevated
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("موعد التمرين اليومي", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "الساعة ${String.format("%02d:00", workoutHour)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonLime
                        )
                    }
                    Switch(
                        checked = workoutEnabled,
                        onCheckedChange = { workoutEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = OnNeonLime, checkedTrackColor = NeonLime)
                    )
                }
                if (workoutEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(7, 16, 18, 20, 22).forEach { hr ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (workoutHour == hr) NeonLime else SurfaceCard,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { workoutHour = hr }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "$hr:00",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (workoutHour == hr) OnNeonLime else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("تشجيع قبل الجيم بـ 45 دقيقة", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                            Text("تجهيز الشنطة والماء والحماس قبل معادك", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        }
                        Switch(
                            checked = preWorkoutMotivationEnabled,
                            onCheckedChange = { preWorkoutMotivationEnabled = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = OnNeonLime, checkedTrackColor = NeonLime)
                        )
                    }
                }
            }
        }

        // Periodic motivational messages toggle + interval picker
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceElevated
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("رسائل تشجيعية دورية", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                        Text(
                            text = "كل $motivationIntervalHours ساعات (من 9 ص إلى 11 م بدون تكرار)",
                            style = MaterialTheme.typography.bodySmall,
                            color = EnergyAmber
                        )
                    }
                    Switch(
                        checked = motivationEnabled,
                        onCheckedChange = { motivationEnabled = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = BgObsidian, checkedTrackColor = EnergyAmber)
                    )
                }
                if (motivationEnabled) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(3, 4, 6).forEach { hrs ->
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (motivationIntervalHours == hrs) EnergyAmber else SurfaceCard,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { motivationIntervalHours = hrs }
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "كل $hrs س",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (motivationIntervalHours == hrs) BgObsidian else TextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Water toggle
        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceElevated) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("شرب الماء كل ساعتين", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("تذكير لطيف للترطيب المستمر", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(
                    checked = waterEnabled,
                    onCheckedChange = { waterEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = BgObsidian, checkedTrackColor = HydrationCyan)
                )
            }
        }

        // Meals toggle
        Surface(shape = RoundedCornerShape(16.dp), color = SurfaceElevated) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("مواعيد الوجبات", style = MaterialTheme.typography.titleMedium, color = TextPrimary)
                    Text("فطار 9ص • غداء 2م • عشاء 9م", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
                Switch(
                    checked = mealEnabled,
                    onCheckedChange = { mealEnabled = it },
                    colors = SwitchDefaults.colors(checkedThumbColor = BgObsidian, checkedTrackColor = EnergyAmber)
                )
            }
        }

        OutlinedButton(
            onClick = onSendMotivationNow,
            border = BorderStroke(1.dp, EnergyAmber.copy(alpha = 0.6f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("send_motivation_now_button")
        ) {
            Text("ابعتلي رسالة تشجيعية الآن", color = EnergyAmber)
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onTestNotification,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("إشعار تجريبي", color = TextPrimary)
            }
            Button(
                onClick = {
                    onSave(
                        settings.copy(
                            workoutEnabled = workoutEnabled,
                            workoutHour = workoutHour,
                            waterEnabled = waterEnabled,
                            mealEnabled = mealEnabled,
                            motivationEnabled = motivationEnabled,
                            motivationIntervalHours = motivationIntervalHours,
                            preWorkoutMotivationEnabled = preWorkoutMotivationEnabled
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("save_reminders_button")
            ) {
                Text("حفظ وتفعيل")
            }
        }
        Spacer(Modifier.height(20.dp))
    }
}

@Composable
private fun OraimoWatch6SetupSheet(
    onOpenHealthSettings: () -> Unit,
    onRequestPermissions: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(HydrationCyan.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Watch, contentDescription = null, tint = HydrationCyan, modifier = Modifier.size(24.dp))
            }
            Column {
                Text(
                    text = "ربط Oraimo Watch 6",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "موديل OSW-807 • شاشة 2.04\" HD • نبض وأكسجين الدم",
                    style = MaterialTheme.typography.labelSmall,
                    color = HydrationCyan
                )
            }
        }

        WatchStepCard(
            step = "1",
            title = "الاقتران عبر تطبيق oraimo health",
            detail = "حمّل تطبيق oraimo health من Google Play وافتح Bluetooth واربط الساعة من جوه التطبيق نفسه (Add Device)، مش من إعدادات البلوتوث مباشرة."
        )
        WatchStepCard(
            step = "2",
            title = "تفعيل إشعارات Nawar كوتش على الساعة",
            detail = "جوه oraimo health ادخل على إعدادات الجهاز ← Notifications ← فعّل إشعارات «Nawar كوتش» عشان تنبيهات التمرين والماء والأكل توصلك على الساعة."
        )
        WatchStepCard(
            step = "3",
            title = "مزامنة الخطوات والسعرات والنبض",
            detail = "فعّل مشاركة البيانات مع Health Connect لو متاحة في إصدار oraimo health عندك. ولو مش ظاهرة، تقدر تستخدم تطبيق وسيط مثل Health Sync أو تسجّل القراءات يدويًا هنا."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse("market://search?q=oraimo+health")
                    ).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) }
                    runCatching { context.startActivity(intent) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = HydrationCyan, contentColor = BgObsidian),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("تطبيق oraimo health", style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = onOpenHealthSettings,
                border = BorderStroke(1.dp, BorderSubtle),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
            ) {
                Text("Health Connect", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
            }
        }

        Button(
            onClick = onRequestPermissions,
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
        ) {
            Text("منح صلاحية قراءة البيانات الصحية")
        }

        TextButton(
            onClick = onDismiss,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            Text("تمام، فهمت", color = TextSecondary)
        }
        Spacer(Modifier.height(10.dp))
    }
}

@Composable
private fun WatchStepCard(step: String, title: String, detail: String) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = SurfaceElevated,
        border = BorderStroke(1.dp, BorderSubtle),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(NeonLime.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(step, style = MaterialTheme.typography.labelMedium, color = NeonLime, fontWeight = FontWeight.Bold)
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = TextPrimary, fontWeight = FontWeight.Bold)
                Text(detail, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
        }
    }
}

