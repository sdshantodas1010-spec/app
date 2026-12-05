package com.example.ui.screens

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import java.util.Locale

@Composable
fun GpaScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val semesters = uiState.seed.curriculum
    val gpa = uiState.prefs.gpa
    val gradePointsMap = remember { StaticDatasets.SUST_GRADING_SCALE.toMap() }
    var selectedSemIdx by remember { mutableIntStateOf(1) }
    val safeIdx = selectedSemIdx.coerceIn(0, (semesters.size - 1).coerceAtLeast(0))
    val currentSem = semesters.getOrNull(safeIdx)

    // Current Semester SGPA calculation
    val semStats = remember(currentSem, gpa.grades) {
        var totalCr = 0.0
        var totalPts = 0.0
        currentSem?.courses?.forEach { c ->
            val letter = gpa.grades[c.code]
            val gp = if (letter != null) gradePointsMap[letter] else null
            if (gp != null) {
                totalCr += c.cr
                totalPts += gp * c.cr
            }
        }
        val sgpa = if (totalCr > 0.0) totalPts / totalCr else 0.0
        Triple(sgpa, totalCr, totalPts)
    }

    // Cumulative CGPA from saved semesters
    val savedCredits = gpa.saved.sumOf { it.credits }
    val savedPoints = gpa.saved.sumOf { it.points }
    val cgpa = if (savedCredits > 0.0) savedPoints / savedCredits else semStats.first

    var targetInput by remember(gpa.targetCgpa) { mutableStateOf(String.format(Locale.US, "%.2f", gpa.targetCgpa)) }
    var remCreditsInput by remember(gpa.remainingCredits) { mutableStateOf(gpa.remainingCredits.toInt().toString()) }

    val targetVal = targetInput.toDoubleOrNull() ?: gpa.targetCgpa
    val remVal = (remCreditsInput.toDoubleOrNull() ?: gpa.remainingCredits).coerceAtLeast(1.0)
    val earnedCr = if (savedCredits > 0.0) savedCredits else semStats.second
    val earnedPts = if (savedCredits > 0.0) savedPoints else semStats.third
    val neededSgpa = ((targetVal * (earnedCr + remVal)) - earnedPts) / remVal

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Text(
                    text = uiState.t("SUST GPA & CGPA Calculator", "GPA এবং CGPA হিসাব"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            // Summary KPI Card
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(uiState.t("Cumulative CGPA", "মোট CGPA"), style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = String.format(Locale.US, "%.2f", cgpa),
                                    style = MaterialTheme.typography.displaySmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(uiState.t("Current SGPA", "চলমান SGPA"), style = MaterialTheme.typography.labelMedium)
                                Text(
                                    text = String.format(Locale.US, "%.2f", semStats.first),
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        val creditProgress = (earnedCr / 162.0).toFloat().coerceIn(0f, 1f)
                        LinearProgressIndicator(progress = { creditProgress }, modifier = Modifier.fillMaxWidth())
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${String.format(Locale.US, "%.1f", earnedCr)} / 162.0 credits graded",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            // SGPA Trend Canvas if >= 2 saved semesters
            if (gpa.saved.size >= 2) {
                item {
                    val lineColor = MaterialTheme.colorScheme.primary
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(uiState.t("SGPA Trend", "SGPA গ্রাফ"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(120.dp)
                            ) {
                                val pts = gpa.saved
                                val path = Path()
                                pts.forEachIndexed { idx, s ->
                                    val x = if (pts.size == 1) size.width / 2f else (idx.toFloat() / (pts.size - 1)) * (size.width - 32f) + 16f
                                    val yNorm = ((s.sgpa - 2.0) / 2.0).toFloat().coerceIn(0f, 1f)
                                    val y = size.height - 16f - yNorm * (size.height - 32f)
                                    if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                                    drawCircle(color = lineColor, radius = 6f, center = Offset(x, y))
                                }
                                drawPath(path = path, color = lineColor, style = Stroke(width = 4f))
                            }
                        }
                    }
                }
            }

            // Semester Tabs
            if (semesters.isNotEmpty()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        itemsIndexed(semesters) { idx, sem ->
                            FilterChip(
                                selected = safeIdx == idx,
                                onClick = { selectedSemIdx = idx },
                                label = { Text("${sem.y}-${sem.s}") }
                            )
                        }
                    }
                }
            }

            // Preset buttons + Save Semester
            if (currentSem != null) {
                val semCodes = currentSem.courses.map { it.code }
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        OutlinedButton(onClick = { viewModel.applyGradePreset(semCodes, "A+") }) { Text("All A+") }
                        OutlinedButton(onClick = { viewModel.applyGradePreset(semCodes, "A") }) { Text("All A") }
                        OutlinedButton(onClick = { viewModel.clearSemesterGrades(semCodes) }) { Text(uiState.t("Clear", "মুছুন")) }
                        Spacer(Modifier.weight(1f))
                        Button(
                            onClick = {
                                viewModel.saveSemesterRecord(
                                    label = "${currentSem.y}-${currentSem.s}",
                                    sgpa = semStats.first,
                                    credits = semStats.second,
                                    points = semStats.third
                                )
                            },
                            enabled = semStats.second > 0.0,
                            modifier = Modifier.testTag("save_semester_gpa_btn")
                        ) {
                            Text(uiState.t("Save", "সেভ"))
                        }
                    }
                }

                items(currentSem.courses, key = { it.code }) { course ->
                    var menuOpen by remember { mutableStateOf(false) }
                    val selectedGrade = gpa.grades[course.code].orEmpty()
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${course.code} (${course.cr} cr)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(course.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                            }
                            Box {
                                OutlinedButton(
                                    onClick = { menuOpen = true },
                                    modifier = Modifier.testTag("grade_picker_${course.code}")
                                ) {
                                    Text(selectedGrade.ifBlank { "Grade" })
                                }
                                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                                    DropdownMenuItem(
                                        text = { Text("— Clear —") },
                                        onClick = {
                                            viewModel.setCourseGrade(course.code, "")
                                            menuOpen = false
                                        }
                                    )
                                    StaticDatasets.SUST_GRADING_SCALE.forEach { (letter, pts) ->
                                        DropdownMenuItem(
                                            text = { Text("$letter (${String.format(Locale.US, "%.2f", pts)})") },
                                            onClick = {
                                                viewModel.setCourseGrade(course.code, letter)
                                                menuOpen = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Saved Semesters
            if (gpa.saved.isNotEmpty()) {
                item {
                    Text(uiState.t("Saved Semesters", "সংরক্ষিত সেমিস্টার"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(gpa.saved, key = { it.id }) { s ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Semester ${s.label}", fontWeight = FontWeight.Bold)
                                Text("SGPA ${String.format(Locale.US, "%.2f", s.sgpa)} · ${s.credits} credits", style = MaterialTheme.typography.bodySmall)
                            }
                            IconButton(onClick = { viewModel.deleteSavedSemester(s.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Delete saved semester")
                            }
                        }
                    }
                }
            }

            // Target CGPA Predictor
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(uiState.t("Target CGPA Planner", "টার্গেট CGPA পরিকল্পনা"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            OutlinedTextField(
                                value = targetInput,
                                onValueChange = { targetInput = it },
                                label = { Text("Target CGPA") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = remCreditsInput,
                                onValueChange = { remCreditsInput = it },
                                label = { Text("Remaining Credits") },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val reqText = when {
                                neededSgpa > 4.0 -> uiState.t("Requires ${String.format(Locale.US, "%.2f", neededSgpa)} (> 4.00 cap)", "৪.০০-এর বেশি প্রয়োজন (${String.format(Locale.US, "%.2f", neededSgpa)})")
                                neededSgpa <= 0.0 -> uiState.t("Already achieved!", "টার্গেট ইতোমধ্যে পূরণ হয়েছে!")
                                else -> uiState.t("Need avg ${String.format(Locale.US, "%.2f", neededSgpa)} SGPA", "গড়ে ${String.format(Locale.US, "%.2f", neededSgpa)} SGPA প্রয়োজন")
                            }
                            Text(reqText, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                            OutlinedButton(onClick = { viewModel.updateTargetCgpa(targetVal, remVal) }) {
                                Text(uiState.t("Save Goal", "লক্ষ্য সেভ"))
                            }
                        }
                    }
                }
            }
        }
    }
}
