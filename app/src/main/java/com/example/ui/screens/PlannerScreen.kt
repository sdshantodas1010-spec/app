package com.example.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Pause
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.data.model.AttendanceRecord
import com.example.ui.state.FocusPreset
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.theme.GenesisThemeTokens
import java.util.Locale
import kotlin.math.ceil
import kotlin.math.floor

@Composable
fun PlannerScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val planner = uiState.prefs.planner
    val timer = uiState.focusTimer
    val ext = GenesisThemeTokens.extended

    var showAddTask by remember { mutableStateOf(false) }
    var showAddExam by remember { mutableStateOf(false) }
    var editingAttendanceCourse by remember { mutableStateOf<String?>(null) }

    val routineCourses = remember(uiState.routine.slots, uiState.seed.curriculum) {
        val codes = uiState.routine.slots.map { it.courseCode }.distinct()
        if (codes.isNotEmpty()) codes
        else uiState.seed.curriculum.getOrNull(1)?.courses?.map { it.code }.orEmpty()
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Focus Pomodoro Timer
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                uiState.t("Focus Timer", "ফোকাস টাইমার"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = "${planner.focusCompleted} ${uiState.t("sessions", "সেশন")}",
                                    style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FocusPreset.entries.forEach { preset ->
                                FilterChip(
                                    selected = timer.preset == preset,
                                    onClick = { viewModel.selectFocusPreset(preset) },
                                    label = { Text(uiState.t(preset.labelEn, preset.labelBn)) }
                                )
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        val mins = timer.remainingSeconds / 60
                        val secs = timer.remainingSeconds % 60
                        Text(
                            text = String.format(Locale.US, "%02d:%02d", mins, secs),
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            Button(
                                onClick = viewModel::toggleFocusTimer,
                                modifier = Modifier.testTag("pomodoro_toggle_btn")
                            ) {
                                Icon(
                                    if (timer.isRunning) Icons.Outlined.Pause else Icons.Outlined.PlayArrow,
                                    contentDescription = null
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (timer.isRunning) uiState.t("Pause", "বিরতি") else uiState.t("Start", "শুরু"))
                            }
                            OutlinedButton(
                                onClick = viewModel::resetFocusTimer,
                                modifier = Modifier.testTag("pomodoro_reset_btn")
                            ) {
                                Icon(Icons.Outlined.Refresh, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text(uiState.t("Reset", "রিসেট"))
                            }
                        }
                    }
                }
            }

            // Tasks Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        uiState.t("Study Tasks", "পড়ার তালিকা"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(
                        onClick = { showAddTask = true },
                        modifier = Modifier.testTag("add_task_btn")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(uiState.t("Add Task", "যোগ করুন"))
                    }
                }
            }

            if (planner.tasks.isEmpty()) {
                item {
                    Text(
                        uiState.t("No study tasks yet. Tap Add Task to create one.", "কোনো কাজ যোগ করা হয়নি।"),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(planner.tasks, key = { it.id }) { task ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = task.done,
                                onCheckedChange = { viewModel.toggleTaskDone(task.id) },
                                modifier = Modifier.testTag("task_check_${task.id}")
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = task.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None
                                )
                                val meta = listOfNotNull(
                                    task.course.takeIf { it.isNotBlank() },
                                    task.due.takeIf { it.isNotBlank() },
                                    task.priority
                                ).joinToString(" · ")
                                Text(meta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconButton(onClick = { viewModel.deleteTask(task.id) }) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = uiState.t("Delete task", "মুছুন"))
                            }
                        }
                    }
                }
            }

            // Exams Section
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        uiState.t("Exam Countdowns", "পরীক্ষার সময়সূচি"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    FilledTonalButton(
                        onClick = { showAddExam = true },
                        modifier = Modifier.testTag("add_exam_btn")
                    ) {
                        Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(uiState.t("Add Exam", "যোগ করুন"))
                    }
                }
            }

            items(planner.exams, key = { it.id }) { exam ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(exam.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${exam.course} · ${exam.date}${if (exam.notes.isNotBlank()) " · ${exam.notes}" else ""}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { viewModel.deleteExam(exam.id) }) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = uiState.t("Delete exam", "মুছুন"))
                        }
                    }
                }
            }

            // 75% Attendance Advisor
            item {
                Text(
                    uiState.t("75% Attendance Advisor", "৭৫% উপস্থিতি হিসাব"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            items(routineCourses) { code ->
                val rec = planner.attendance[code] ?: AttendanceRecord(0, 0)
                val pct = if (rec.total > 0) (rec.present * 100.0) / rec.total else 100.0
                val need = if (rec.total > 0 && pct < 75.0) ceil(3.0 * rec.total - 4.0 * rec.present).toInt().coerceAtLeast(0) else 0
                val bunk = if (rec.total > 0 && pct >= 75.0) floor((4.0 * rec.present - 3.0 * rec.total) / 3.0).toInt().coerceAtLeast(0) else 0
                val statusColor = if (pct >= 75.0) ext.success else MaterialTheme.colorScheme.error

                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(56.dp)) {
                            CircularProgressIndicator(
                                progress = { (pct / 100.0).toFloat().coerceIn(0f, 1f) },
                                color = statusColor,
                                modifier = Modifier.size(54.dp)
                            )
                            Text(
                                text = "${pct.toInt()}%",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(code, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(
                                "${rec.present}/${rec.total} ${uiState.t("classes", "ক্লাস")}",
                                style = MaterialTheme.typography.bodySmall
                            )
                            Text(
                                text = when {
                                    rec.total == 0 -> uiState.t("No classes logged yet", "এখনো ক্লাস যোগ হয়নি")
                                    need > 0 -> uiState.t("Attend next $need straight to reach 75%", "৭৫% পেতে টানা $need ক্লাস করুন")
                                    else -> uiState.t("Safe buffer: can miss $bunk class(es)", "আরও $bunk ক্লাস অনুপস্থিত থাকতে পারবেন")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = statusColor
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            FilledTonalButton(
                                onClick = { viewModel.markAttendance(code, attended = true) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.testTag("att_present_$code")
                            ) { Text("+P") }
                            OutlinedButton(
                                onClick = { viewModel.markAttendance(code, attended = false) },
                                contentPadding = PaddingValues(horizontal = 10.dp),
                                modifier = Modifier.testTag("att_absent_$code")
                            ) { Text("+A") }
                            IconButton(onClick = { editingAttendanceCourse = code }) {
                                Icon(Icons.Outlined.Edit, contentDescription = "Edit attendance")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddTask) {
        var title by remember { mutableStateOf("") }
        var course by remember { mutableStateOf("") }
        var due by remember { mutableStateOf("") }
        var priority by remember { mutableStateOf("Normal") }
        AlertDialog(
            onDismissRequest = { showAddTask = false },
            title = { Text(uiState.t("New Study Task", "নতুন কাজের তালিকা")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course code (optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = due, onValueChange = { due = it }, label = { Text("Due date (e.g. 2026-12-10)") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Normal", "High").forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank()) {
                        viewModel.addTask(title, course, due, priority)
                        showAddTask = false
                    }
                }) { Text(uiState.t("Add", "যোগ করুন")) }
            },
            dismissButton = { TextButton(onClick = { showAddTask = false }) { Text(uiState.t("Cancel", "বাতিল")) } }
        )
    }

    if (showAddExam) {
        var title by remember { mutableStateOf("") }
        var course by remember { mutableStateOf("") }
        var date by remember { mutableStateOf("2026-12-15") }
        var notes by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddExam = false },
            title = { Text(uiState.t("Add Exam Countdown", "পরীক্ষা যোগ করুন")) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Exam title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = course, onValueChange = { course = it }, label = { Text("Course code") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = date, onValueChange = { date = it }, label = { Text("Date (yyyy-MM-dd) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Room / syllabus notes") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && date.isNotBlank()) {
                        viewModel.addExam(title, course, date, notes)
                        showAddExam = false
                    }
                }) { Text(uiState.t("Add", "যোগ করুন")) }
            },
            dismissButton = { TextButton(onClick = { showAddExam = false }) { Text(uiState.t("Cancel", "বাতিল")) } }
        )
    }

    if (editingAttendanceCourse != null) {
        val code = editingAttendanceCourse!!
        val rec = planner.attendance[code] ?: AttendanceRecord(0, 0)
        var presentStr by remember { mutableStateOf(rec.present.toString()) }
        var totalStr by remember { mutableStateOf(rec.total.toString()) }
        AlertDialog(
            onDismissRequest = { editingAttendanceCourse = null },
            title = { Text("Edit Attendance · $code") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = presentStr, onValueChange = { presentStr = it }, label = { Text("Present classes") })
                    OutlinedTextField(value = totalStr, onValueChange = { totalStr = it }, label = { Text("Total held classes") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.setAttendanceExact(code, presentStr.toIntOrNull() ?: 0, totalStr.toIntOrNull() ?: 0)
                    editingAttendanceCourse = null
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { editingAttendanceCourse = null }) { Text("Cancel") } }
        )
    }
}
