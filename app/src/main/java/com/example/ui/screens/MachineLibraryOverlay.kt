package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.ExerciseCatalogEntity
import com.example.ui.components.ExerciseCardThumbnail
import com.example.ui.components.SectionCard
import com.example.ui.theme.BgObsidian
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.HydrationCyan
import com.example.ui.theme.NeonLime
import com.example.ui.theme.OnNeonLime
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceElevated
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

/**
 * Full-screen searchable & filterable offline Gym Machine & Exercise Library
 * displaying every catalog machine with its exact matching diagram/animation thumbnail.
 */
@Composable
fun MachineLibraryOverlay(
    catalog: List<ExerciseCatalogEntity>,
    selectedDayTitle: String,
    isRestDay: Boolean,
    onClose: () -> Unit,
    onSelectMachine: (ExerciseCatalogEntity) -> Unit,
    onAddMachineToDay: (ExerciseCatalogEntity) -> Unit
) {
    BackHandler { onClose() }

    var searchQuery by remember { mutableStateOf("") }
    var selectedMuscleFilter by remember { mutableStateOf("الكل") }

    val filterGroups = remember {
        listOf(
            "الكل",
            "الصدر",
            "الظهر",
            "الأكتاف",
            "البايسبس",
            "الترايسبس",
            "الأفخاذ الأمامية",
            "الأفخاذ الخلفية",
            "الجلوتس",
            "السمانة",
            "البطن والبلانك",
            "استرتشات"
        )
    }

    val filteredMachines by remember(catalog, searchQuery, selectedMuscleFilter) {
        derivedStateOf {
            val q = searchQuery.trim().lowercase()
            catalog.filter { ex ->
                val matchesMuscle = when (selectedMuscleFilter) {
                    "الكل" -> true
                    "الصدر" -> ex.muscleGroupAr.contains("الصدر")
                    "الأكتاف" -> ex.muscleGroupAr.contains("أكتاف") || ex.muscleGroupAr.contains("الكتف")
                    "الظهر" -> ex.muscleGroupAr.contains("الظهر")
                    "الأفخاذ الخلفية" -> ex.muscleGroupAr.contains("الخلفية")
                    "الجلوتس" -> ex.muscleGroupAr.contains("الجلوتس")
                    "البطن والبلانك" -> ex.muscleGroupAr.contains("البطن") || ex.muscleGroupAr.contains("الكور") || ex.nameAr.contains("بلانك")
                    "استرتشات" -> ex.muscleGroupAr.contains("استرتش") || ex.muscleGroupAr.contains("مرونة")
                    else -> ex.muscleGroupAr == selectedMuscleFilter
                }
                val matchesQuery = q.isEmpty() ||
                    ex.nameAr.lowercase().contains(q) ||
                    ex.equipmentAr.lowercase().contains(q) ||
                    ex.muscleGroupAr.lowercase().contains(q)
                matchesMuscle && matchesQuery
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BgObsidian)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Sticky Header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(SurfaceCard)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "مكتبة الأجهزة والتمارين (${catalog.size})",
                            style = MaterialTheme.typography.titleLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "كل جهاز برسْمه وحركته الخاصة • يعمل أوفلاين",
                            style = MaterialTheme.typography.bodySmall,
                            color = NeonLime
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = SurfaceElevated,
                        border = BorderStroke(1.dp, BorderSubtle)
                    ) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier.testTag("close_machine_library_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "إغلاق المكتبة",
                                tint = TextPrimary
                            )
                        }
                    }
                }

                // Search Field
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = "ابحث باسم الجهاز أو التمرين (مثال: هاك، كابل، صدر)...",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextMuted
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Default.Search, contentDescription = null, tint = NeonLime)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "مسح البحث", tint = TextSecondary)
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = NeonLime,
                        unfocusedBorderColor = BorderSubtle,
                        focusedContainerColor = SurfaceElevated,
                        unfocusedContainerColor = SurfaceElevated
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("machine_library_search_input")
                )

                // Muscle Filter Chips
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(filterGroups) { group ->
                        val active = selectedMuscleFilter == group
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = if (active) NeonLime else SurfaceElevated,
                            border = BorderStroke(1.dp, if (active) NeonLime else BorderSubtle),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { selectedMuscleFilter = group }
                                .testTag("library_filter_$group")
                        ) {
                            Text(
                                text = group,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (active) OnNeonLime else TextSecondary,
                                fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Results List
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text(
                        text = "النتائج: ${filteredMachines.size} جهاز وتمرين",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextMuted
                    )
                }

                if (filteredMachines.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "لا توجد أجهزة مطابقة لبحثك حاليًا.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = TextSecondary
                            )
                        }
                    }
                } else {
                    items(filteredMachines, key = { it.id }) { ex ->
                        SectionCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onSelectMachine(ex) }
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ExerciseCardThumbnail(
                                    exerciseId = ex.id,
                                    nameAr = ex.nameAr,
                                    onClick = { onSelectMachine(ex) }
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Text(
                                        text = ex.nameAr,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${ex.muscleGroupAr} • ${ex.difficultyAr}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonLime
                                    )
                                    Text(
                                        text = ex.equipmentAr,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = HydrationCyan,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                if (!isRestDay) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = NeonLime.copy(alpha = 0.14f),
                                        border = BorderStroke(1.dp, NeonLime.copy(alpha = 0.45f)),
                                        modifier = Modifier
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable { onAddMachineToDay(ex) }
                                            .testTag("add_library_machine_${ex.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = "إضافة إلى $selectedDayTitle",
                                                tint = NeonLime,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = "إضافة",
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
                }
            }
        }
    }
}
