package com.example.ui.screens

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CourseSummary
import com.example.ui.state.MainUiState
import com.example.ui.state.t

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SyllabusScreen(uiState: MainUiState) {
    val semesters = uiState.seed.curriculum
    var selectedSemIndex by remember { mutableIntStateOf(1) } // Default 1-2 current batch semester
    var categoryFilter by remember { mutableStateOf("ALL") } // ALL, Core, GED, Lab
    var query by remember { mutableStateOf("") }
    var selectedCourse by remember { mutableStateOf<CourseSummary?>(null) }

    val safeIndex = selectedSemIndex.coerceIn(0, (semesters.size - 1).coerceAtLeast(0))
    val currentSemester = semesters.getOrNull(safeIndex)

    val filteredCourses = remember(semesters, safeIndex, categoryFilter, query) {
        val base = if (query.isNotBlank()) {
            semesters.flatMap { it.courses }
        } else {
            currentSemester?.courses.orEmpty()
        }
        val q = query.trim().lowercase()
        base.filter { c ->
            val matchCat = when (categoryFilter) {
                "Core" -> c.cat.equals("Core", ignoreCase = true)
                "GED" -> c.cat.equals("GED", ignoreCase = true)
                "Lab" -> c.lab > 0.0 || c.title.contains("Lab", ignoreCase = true) || c.title.contains("Practical", ignoreCase = true)
                else -> true
            }
            val matchQ = q.isBlank() || c.code.lowercase().contains(q) || c.title.lowercase().contains(q)
            matchCat && matchQ
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = uiState.t("OBE Curriculum & Syllabus", "সিলেবাস ও কোর্স গাইড"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = uiState.t(
                        "${semesters.sumOf { it.courses.size }} courses across 8 semesters · 162 credits",
                        "৮ সেমিস্টারে মোট ${semesters.sumOf { it.courses.size }}টি কোর্স · ১৬২ ক্রেডিট"
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(uiState.t("Search all 75 courses by code or title…", "কোর্স কোড বা নাম লিখুন…")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("syllabus_search_input")
                )
            }

            if (query.isBlank() && semesters.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(semesters) { idx, sem ->
                            FilterChip(
                                selected = safeIndex == idx,
                                onClick = { selectedSemIndex = idx },
                                label = { Text("${sem.y}-${sem.s}") },
                                modifier = Modifier.testTag("syllabus_sem_${sem.y}_${sem.s}")
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ALL" to "All", "Core" to "Core", "GED" to "GED", "Lab" to "Lab").forEach { (k, label) ->
                        FilterChip(
                            selected = categoryFilter == k,
                            onClick = { categoryFilter = k },
                            label = { Text(label) }
                        )
                    }
                }
            }

            if (currentSemester != null && query.isBlank()) {
                val totalCr = currentSemester.courses.sumOf { it.cr }
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "${currentSemester.name} · ${currentSemester.courses.size} courses · $totalCr credits",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }

            items(filteredCourses, key = { "${it.code}_${it.id}" }) { course ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedCourse = course }
                        .testTag("course_card_${course.code}")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = course.code,
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Surface(
                                    color = if (course.cat.equals("Core", true)) {
                                        MaterialTheme.colorScheme.secondaryContainer
                                    } else {
                                        MaterialTheme.colorScheme.tertiaryContainer
                                    },
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = course.cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        text = "${course.cr} cr",
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = course.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Theory: ${course.th}h · Lab: ${course.lab}h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (selectedCourse != null) {
        val c = selectedCourse!!
        val detail = uiState.seed.details[c.id] ?: uiState.seed.details[c.code]
        val timings = uiState.routine.slots.filter { it.courseCode == c.code }
        val dayNames = listOf("Sun", "Mon", "Tue", "Wed", "Thu")

        ModalBottomSheet(onDismissRequest = { selectedCourse = null }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(c.code, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                Text(c.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                Text(
                    "${c.cat} · ${c.cr} Credits (Theory ${c.th}h · Lab ${c.lab}h)",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                if (timings.isNotEmpty()) {
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                uiState.t("Class Schedule", "ক্লাসের সময়"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold
                            )
                            timings.forEach { slot ->
                                Text(
                                    "${dayNames.getOrElse(slot.day) { "" }} ${slot.start}–${slot.end} (${if (slot.kind == "L") "Lab" else "Theory"})",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (detail != null) {
                    if (detail.rationale.isNotBlank()) {
                        DetailSection(uiState.t("Course Rationale", "কোর্সের উদ্দেশ্য ও পটভূমি"), listOf(detail.rationale))
                    }
                    if (detail.objectives.isNotEmpty()) {
                        DetailSection(uiState.t("Objectives", "লক্ষ্যসমূহ"), detail.objectives.mapIndexed { i, s -> "${i + 1}. $s" })
                    }
                    if (detail.contents.isNotEmpty()) {
                        Text(
                            uiState.t("Syllabus Contents", "পাঠ্যসূচি"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        detail.contents.forEach { topic ->
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    if (topic.h.isNotBlank()) {
                                        Text(topic.h, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                    }
                                    Text(topic.t, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                    if (detail.cos.isNotEmpty()) {
                        DetailSection("Course Outcomes (COs)", detail.cos.mapIndexed { i, s -> "CO${i + 1}: $s" })
                    }
                    if (detail.refs.isNotEmpty()) {
                        DetailSection(uiState.t("Recommended References", "সহায়ক বই"), detail.refs.map { "• $it" })
                    }
                } else {
                    HorizontalDivider()
                    Text(
                        uiState.t(
                            "Detailed OBE topic breakdown is available in the printed GEB department handbook.",
                            "বিস্তারিত টপিক বিভাগে সংরক্ষিত হ্যান্ডবুকে পাওয়া যাবে।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun DetailSection(title: String, lines: List<String>) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        lines.forEach { line ->
            Text(line, style = MaterialTheme.typography.bodySmall)
        }
    }
}
