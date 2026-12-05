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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.Science
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.RoutineSlot
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.state.toBengaliDigits
import com.example.util.ExportUtils
import java.util.Calendar

private val DAY_LABELS_EN = listOf("Sun", "Mon", "Tue", "Wed", "Thu")
private val DAY_LABELS_BN = listOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ")

@Composable
fun ScheduleScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val cal = remember(uiState.nowMillis) {
        Calendar.getInstance().apply { timeInMillis = uiState.nowMillis }
    }
    val todayIdx = (cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)
    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)

    var viewMode by remember { mutableIntStateOf(0) } // 0 = Day Focus, 1 = Full Week
    var selectedDay by remember(todayIdx) { mutableIntStateOf(if (todayIdx in 0..4) todayIdx else 0) }
    var kindFilter by remember { mutableStateOf("ALL") } // ALL, T, L
    var editingCourse by remember { mutableStateOf<String?>(null) }
    var noteDraft by remember { mutableStateOf("") }

    val courseTitles = remember(uiState.seed.curriculum) {
        uiState.seed.curriculum.flatMap { it.courses }.associate { it.code to it.title }
    }

    val allSlots = uiState.routine.slots
    val todaySlots = remember(allSlots, todayIdx) {
        allSlots.filter { it.day == todayIdx }.sortedBy { parseHm(it.start) }
    }
    val liveSlot = todaySlots.firstOrNull { nowMins in parseHm(it.start) until parseHm(it.end) }
    val nextSlot = todaySlots.firstOrNull { parseHm(it.start) > nowMins }

    val theoryCount = allSlots.count { it.kind == "T" }
    val labCount = allSlots.count { it.kind == "L" }

    val filteredSlots = remember(allSlots, viewMode, selectedDay, kindFilter) {
        allSlots.filter { slot ->
            val matchDay = if (viewMode == 0) slot.day == selectedDay else true
            val matchKind = kindFilter == "ALL" || slot.kind == kindFilter
            matchDay && matchKind
        }.sortedWith(compareBy<RoutineSlot> { it.day }.thenBy { parseHm(it.start) })
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header & Export .ics button
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = uiState.routine.title.ifBlank { uiState.t("Class Routine", "ক্লাস রুটিন") },
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        if (uiState.routine.period.isNotBlank()) {
                            Text(
                                text = uiState.routine.period,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = {
                            ExportUtils.shareIcsSchedule(context, allSlots, courseTitles)
                        },
                        modifier = Modifier.testTag("export_ics_button")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(".ICS")
                    }
                }
            }

            // Live Class Console
            item {
                ElevatedCard(
                    colors = CardDefaults.elevatedCardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = uiState.t("LIVE CLASS CONSOLE", "লাইভ ক্লাস স্ট্যাটাস"),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(6.dp))
                        when {
                            liveSlot != null -> {
                                val startM = parseHm(liveSlot.start)
                                val endM = parseHm(liveSlot.end)
                                val progress = ((nowMins - startM).toFloat() / (endM - startM).coerceAtLeast(1)).coerceIn(0f, 1f)
                                Text(
                                    text = "${liveSlot.courseCode} — ${courseTitles[liveSlot.courseCode].orEmpty()}",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${liveSlot.start}–${liveSlot.end} · ${endM - nowMins}m remaining",
                                    style = MaterialTheme.typography.bodySmall
                                )
                                Spacer(Modifier.height(8.dp))
                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            nextSlot != null -> {
                                val wait = parseHm(nextSlot.start) - nowMins
                                Text(
                                    text = uiState.t(
                                        "Next: ${nextSlot.courseCode} in ${formatDuration(wait)}",
                                        "পরবর্তী: ${nextSlot.courseCode} (${toBengaliDigits(wait.toString())} মি পর)"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${courseTitles[nextSlot.courseCode].orEmpty()} · ${nextSlot.start}–${nextSlot.end}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            else -> {
                                Text(
                                    text = if (todayIdx in 5..6) {
                                        uiState.t("Weekend — No scheduled classes today", "সাপ্তাহিক ছুটি — আজ ক্লাস নেই")
                                    } else {
                                        uiState.t("No more classes today", "আজকের সব ক্লাস সম্পন্ন হয়েছে")
                                    },
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            StatPill("${allSlots.size} slots")
                            StatPill("$theoryCount Theory")
                            StatPill("$labCount Lab")
                        }
                    }
                }
            }

            // View Mode & Kind Filters
            item {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    SegmentedButton(
                        selected = viewMode == 0,
                        onClick = { viewMode = 0 },
                        shape = SegmentedButtonDefaults.itemShape(0, 2),
                        modifier = Modifier.testTag("schedule_day_mode")
                    ) {
                        Text(uiState.t("Day Focus", "দৈনিক"))
                    }
                    SegmentedButton(
                        selected = viewMode == 1,
                        onClick = { viewMode = 1 },
                        shape = SegmentedButtonDefaults.itemShape(1, 2),
                        modifier = Modifier.testTag("schedule_week_mode")
                    ) {
                        Text(uiState.t("Weekly Board", "সাপ্তাহিক"))
                    }
                }
            }

            if (viewMode == 0) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(5) { idx ->
                            FilterChip(
                                selected = selectedDay == idx,
                                onClick = { selectedDay = idx },
                                label = {
                                    Text(
                                        if (idx == todayIdx) "${uiState.t(DAY_LABELS_EN[idx], DAY_LABELS_BN[idx])} •"
                                        else uiState.t(DAY_LABELS_EN[idx], DAY_LABELS_BN[idx])
                                    )
                                },
                                modifier = Modifier.testTag("schedule_day_$idx")
                            )
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = kindFilter == "ALL",
                        onClick = { kindFilter = "ALL" },
                        label = { Text(uiState.t("All", "সব")) }
                    )
                    FilterChip(
                        selected = kindFilter == "T",
                        onClick = { kindFilter = "T" },
                        label = { Text(uiState.t("Theory", "থিওরি")) }
                    )
                    FilterChip(
                        selected = kindFilter == "L",
                        onClick = { kindFilter = "L" },
                        label = { Text(uiState.t("Lab", "ল্যাব")) }
                    )
                }
            }

            if (filteredSlots.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = uiState.t("No classes match the selected filter.", "এই ফিল্টারে কোনো ক্লাস নেই।"),
                            modifier = Modifier.padding(20.dp),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                items(filteredSlots) { slot ->
                    val personalNote = uiState.prefs.scheduleNotes[slot.courseCode].orEmpty()
                    val isLab = slot.kind == "L"
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                editingCourse = slot.courseCode
                                noteDraft = personalNote
                            }
                            .testTag("routine_slot_${slot.courseCode}_${slot.day}")
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isLab) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.primaryContainer,
                                modifier = Modifier.width(86.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = uiState.t(DAY_LABELS_EN.getOrElse(slot.day) { "" }, DAY_LABELS_BN.getOrElse(slot.day) { "" }),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "${slot.start}\n${slot.end}",
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = slot.courseCode,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Surface(
                                        color = if (isLab) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                if (isLab) Icons.Outlined.Science else Icons.Outlined.CalendarMonth,
                                                contentDescription = null,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Spacer(Modifier.width(4.dp))
                                            Text(
                                                text = if (isLab) "Lab" else "Theory",
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        }
                                    }
                                }
                                Text(
                                    text = courseTitles[slot.courseCode].orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (slot.room.isNotBlank() || personalNote.isNotBlank()) {
                                    Spacer(Modifier.height(4.dp))
                                    Text(
                                        text = listOfNotNull(
                                            slot.room.takeIf { it.isNotBlank() }?.let { "Room: $it" },
                                            personalNote.takeIf { it.isNotBlank() }
                                        ).joinToString(" · "),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                            Icon(
                                Icons.Outlined.EditNote,
                                contentDescription = uiState.t("Edit room or note", "রুম বা নোট যোগ করুন"),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    if (editingCourse != null) {
        val code = editingCourse!!
        AlertDialog(
            onDismissRequest = { editingCourse = null },
            title = { Text(uiState.t("Room & Note · $code", "রুম ও নোট · $code")) },
            text = {
                OutlinedTextField(
                    value = noteDraft,
                    onValueChange = { noteDraft = it },
                    label = { Text(uiState.t("Room no. or reminder (synced)", "রুম নম্বর বা নোট")) },
                    placeholder = { Text("e.g. Academic Bldg B, Room 304") },
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.saveScheduleNote(code, noteDraft)
                        editingCourse = null
                    }
                ) {
                    Text(uiState.t("Save", "সংরক্ষণ"))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingCourse = null }) {
                    Text(uiState.t("Cancel", "বাতিল"))
                }
            }
        )
    }
}

@Composable
private fun StatPill(label: String) {
    Surface(
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
