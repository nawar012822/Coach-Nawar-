package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WorkoutDayEntity
import com.example.data.model.arabDayName
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.EnergyAmber
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SuccessMint
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private data class QuickAnchorRole(
    val roleIndex: Int,
    val titleAr: String,
    val subtitleAr: String,
    val accent: Color,
    val isRest: Boolean = false
)

/**
 * Dead-simple one-tap weekly schedule aligner & rotator.
 * Lets the user say "Today (Monday) I'm doing Pull" and immediately aligns the entire
 * 7-day 2-on/1-off cycle (so yesterday=Rest/Push B, today=Pull, tomorrow=Push, then Rest, then Legs),
 * OR shift the existing custom week forward/backward by 1 day at a time.
 */
@Composable
fun WeeklyScheduleAlignerSheet(
    days: List<WorkoutDayEntity>,
    todayDayIndex: Int,
    selectedDayIndex: Int,
    onAlignTwoOnOneOff: (targetDayIndex: Int, anchorRoleIndex: Int) -> Unit,
    onShiftWeek: (deltaDays: Int) -> Unit,
    onOpenDayEditor: () -> Unit,
    onDismiss: () -> Unit
) {
    val orderedDays = days.sortedBy { it.dayIndex }
    val cycle = com.example.data.model.activeCycleLength.coerceAtLeast(1)
    val yesterdayIdx = (todayDayIndex + cycle - 1) % cycle
    val tomorrowIdx = (todayDayIndex + 1) % cycle
    val todayTitle = orderedDays.firstOrNull { it.dayIndex == todayDayIndex }?.titleAr.orEmpty()

    val quickRoles = listOf(
        QuickAnchorRole(0, "دفع وبطن", "بعده سحب ثم راحة", NeonLime),
        QuickAnchorRole(1, "سحب وقطنية", "قبله دفع • بعده راحة ثم رجل", HydrationCyan),
        QuickAnchorRole(2, "يوم راحة", "قبله سحب • بعده رجل", SuccessMint, isRest = true),
        QuickAnchorRole(3, "رجل وبلانك", "قبله راحة • بعده علوي ثم راحة", EnergyAmber),
        QuickAnchorRole(4, "علوي (دفع وسحب)", "قبله رجل • بعده راحة ثم دفع", HydrationCyan)
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(NeonLime.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = null,
                    tint = NeonLime,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column {
                Text(
                    text = "ضبط جدول الأسبوع بضغطة",
                    style = MaterialTheme.typography.titleLarge,
                    color = TextPrimary,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = "النهاردة ${arabDayName(todayDayIndex)} — اختار تمرينك وباقي الأيام هتتظبط لوحدها",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary
                )
            }
        }

        // Section 1: Quick anchor choice for Today
        Text(
            text = "النهاردة (${arabDayName(todayDayIndex)}) عندك إيه؟",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            quickRoles.chunked(2).forEach { pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { role ->
                        val isActive = when {
                            role.isRest -> todayTitle.contains("راحة")
                            role.roleIndex == 0 -> todayTitle.startsWith("دفع")
                            role.roleIndex == 1 -> todayTitle.startsWith("سحب")
                            role.roleIndex == 3 -> todayTitle.startsWith("رجل")
                            role.roleIndex == 4 -> todayTitle.startsWith("علوي")
                            else -> false
                        }
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) role.accent.copy(alpha = 0.18f) else SurfaceElevated,
                            border = BorderStroke(
                                width = if (isActive) 1.5.dp else 1.dp,
                                color = if (isActive) role.accent else BorderSubtle
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onAlignTwoOnOneOff(todayDayIndex, role.roleIndex) }
                                .testTag("align_today_role_${role.roleIndex}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = if (role.isRest) Icons.Default.SelfImprovement else Icons.Default.FitnessCenter,
                                        contentDescription = null,
                                        tint = role.accent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    if (isActive) {
                                        Icon(
                                            imageVector = Icons.Default.CheckCircle,
                                            contentDescription = "مفعّل",
                                            tint = role.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                                Text(
                                    text = role.titleAr,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = role.subtitleAr,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // Section 2: One-tap Shift existing schedule +/- 1 day
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedButton(
                onClick = { onShiftWeek(-1) },
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("shift_week_prev_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.size(6.dp))
                Text("أخّر يوم", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
            }
            OutlinedButton(
                onClick = { onShiftWeek(1) },
                border = BorderStroke(1.dp, BorderSubtle),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("shift_week_next_button")
            ) {
                Text("قدّم يوم", color = TextPrimary, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.size(6.dp))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = null,
                    tint = TextPrimary,
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        HorizontalDivider(color = BorderSubtle)

        // Section 3: Live 7-day preview (clearly marks Yesterday / Today / Tomorrow)
        Text(
            text = "شكل أسبوعك دلوقتي:",
            style = MaterialTheme.typography.titleSmall,
            color = TextPrimary,
            fontWeight = FontWeight.Bold
        )
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            orderedDays.forEach { day ->
                val badge = when (day.dayIndex) {
                    todayDayIndex -> "النهاردة" to NeonLime
                    yesterdayIdx -> "امبارح" to TextSecondary
                    tomorrowIdx -> "بكرة" to HydrationCyan
                    else -> null
                }
                val isToday = day.dayIndex == todayDayIndex
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isToday) NeonLime.copy(alpha = 0.14f) else SurfaceElevated.copy(alpha = 0.7f),
                    border = BorderStroke(
                        width = if (isToday) 1.2.dp else 1.dp,
                        color = if (isToday) NeonLime.copy(alpha = 0.6f) else BorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(if (day.isRestDay) SuccessMint else if (isToday) NeonLime else HydrationCyan)
                            )
                            Text(
                                text = arabDayName(day.dayIndex),
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isToday) NeonLime else TextPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "• ${day.titleAr}",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (day.isRestDay) SuccessMint else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        if (badge != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = badge.second.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = badge.first,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = badge.second,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        } else {
                            Text(
                                text = if (day.isRestDay) "استشفاء" else "تمرين",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                    }
                }
            }
        }

        // Edit individual day exercises button
        Button(
            onClick = {
                onDismiss()
                onOpenDayEditor()
            },
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = NeonLime, contentColor = OnNeonLime),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("open_single_day_editor_from_aligner")
        ) {
            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(Modifier.size(8.dp))
            Text(
                text = "تعديل تمارين يوم ${arabDayName(selectedDayIndex)}",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.ExtraBold
            )
        }
        Spacer(Modifier.height(14.dp))
    }
}
