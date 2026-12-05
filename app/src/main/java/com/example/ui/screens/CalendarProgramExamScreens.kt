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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.QuizQuestion
import com.example.data.model.WrongQuestionEntry
import com.example.data.static.StaticDatasets
import com.example.ui.navigation.AppRoute
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

private data class CalMonth(val year: Int, val monthZeroBased: Int, val label: String)

private val ACADEMIC_MONTHS = listOf(
    CalMonth(2026, Calendar.NOVEMBER, "Nov 2026"),
    CalMonth(2026, Calendar.DECEMBER, "Dec 2026"),
    CalMonth(2027, Calendar.JANUARY, "Jan 2027"),
    CalMonth(2027, Calendar.FEBRUARY, "Feb 2027"),
    CalMonth(2027, Calendar.MARCH, "Mar 2027"),
    CalMonth(2027, Calendar.APRIL, "Apr 2027"),
    CalMonth(2027, Calendar.MAY, "May 2027"),
    CalMonth(2027, Calendar.JUNE, "Jun 2027")
)

@Composable
fun CalendarTabScreen(uiState: MainUiState) {
    var selectedMonthIdx by remember { mutableIntStateOf(0) }
    val m = ACADEMIC_MONTHS[selectedMonthIdx]

    val monthPrefix = String.format(Locale.US, "%04d-%02d", m.year, m.monthZeroBased + 1)
    val monthEvents = remember(m) {
        StaticDatasets.CALENDAR_EVENTS.filter { ev ->
            ev.startIso.startsWith(monthPrefix) || ev.endIso.startsWith(monthPrefix) ||
                (ev.startIso <= "$monthPrefix-01" && ev.endIso >= "$monthPrefix-28")
        }
    }

    val daysInMonth = remember(m) {
        Calendar.getInstance().apply {
            set(m.year, m.monthZeroBased, 1)
        }.getActualMaximum(Calendar.DAY_OF_MONTH)
    }
    val firstDayOffset = remember(m) {
        Calendar.getInstance().apply {
            set(m.year, m.monthZeroBased, 1)
        }.get(Calendar.DAY_OF_WEEK) - 1 // Sun = 0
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
                    uiState.t("Academic Calendar (2026–2027)", "একাডেমিক ক্যালেন্ডার"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ACADEMIC_MONTHS.size) { idx ->
                        FilterChip(
                            selected = selectedMonthIdx == idx,
                            onClick = { selectedMonthIdx = idx },
                            label = { Text(ACADEMIC_MONTHS[idx].label) }
                        )
                    }
                }
            }
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(modifier = Modifier.fillMaxWidth()) {
                            listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { d ->
                                Text(
                                    d,
                                    modifier = Modifier.weight(1f),
                                    textAlign = TextAlign.Center,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        val totalCells = firstDayOffset + daysInMonth
                        val rows = (totalCells + 6) / 7
                        for (r in 0 until rows) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                for (c in 0 until 7) {
                                    val cellIdx = r * 7 + c
                                    val dayNum = cellIdx - firstDayOffset + 1
                                    if (dayNum in 1..daysInMonth) {
                                        val iso = String.format(Locale.US, "%s-%02d", monthPrefix, dayNum)
                                        val isHoliday = StaticDatasets.CALENDAR_EVENTS.any { iso in it.startIso..it.endIso }
                                        val isWeekend = (c == 5 || c == 6) // Fri/Sat
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            color = when {
                                                isHoliday -> MaterialTheme.colorScheme.tertiaryContainer
                                                isWeekend -> MaterialTheme.colorScheme.surfaceVariant
                                                else -> MaterialTheme.colorScheme.surface
                                            }
                                        ) {
                                            Text(
                                                text = dayNum.toString(),
                                                textAlign = TextAlign.Center,
                                                style = MaterialTheme.typography.bodySmall,
                                                fontWeight = if (isHoliday) FontWeight.Bold else FontWeight.Normal,
                                                modifier = Modifier.padding(vertical = 8.dp)
                                            )
                                        }
                                    } else {
                                        Spacer(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item {
                Text(
                    uiState.t("Holidays & Events", "ছুটি ও গুরুত্বপূর্ণ দিবস"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
            items(if (monthEvents.isNotEmpty()) monthEvents else StaticDatasets.CALENDAR_EVENTS) { ev ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(uiState.t(ev.titleEn, ev.titleBn), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val dateStr = if (ev.startIso == ev.endIso) ev.startIso else "${ev.startIso} → ${ev.endIso}"
                            Text(
                                text = if (ev.moonDependent) "$dateStr · ${uiState.t("Subject to moon sighting", "চাঁদ দেখার উপর নির্ভরশীল")}" else dateStr,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProgramTabScreen(uiState: MainUiState) {
    val prog = uiState.seed.program
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(prog.degree.ifBlank { "B.Sc. (Hons.) in GEB" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("Established ${prog.est} · SUST", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        if (prog.vision.isNotBlank()) {
                            Spacer(Modifier.height(4.dp))
                            Text(uiState.t("Vision", "ভিশন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(prog.vision, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }

            if (prog.credits.isNotEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(uiState.t("Credit Distribution", "ক্রেডিট বিন্যাস"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val total = prog.credits.values.sum().coerceAtLeast(1.0)
                            prog.credits.forEach { (cat, cr) ->
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text(cat, style = MaterialTheme.typography.bodySmall)
                                    Text("$cr cr", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                }
                                LinearProgressIndicator(progress = { (cr / total).toFloat() }, modifier = Modifier.fillMaxWidth())
                            }
                        }
                    }
                }
            }

            if (prog.rules.isNotEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(uiState.t("Academic Rules", "একাডেমিক নিয়মাবলি"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            prog.rules.forEach { pair ->
                                if (pair.size >= 2) {
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(pair[0], style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                                        Text(pair[1], style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                    HorizontalDivider()
                                }
                            }
                        }
                    }
                }
            }

            if (prog.mission.isNotEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(uiState.t("Mission", "মিশন"), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            prog.mission.forEach { m -> Text("• $m", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }

            if (prog.peos.isNotEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("Program Educational Objectives (PEOs)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            prog.peos.forEachIndexed { i, p -> Text("PEO-${i + 1}: $p", style = MaterialTheme.typography.bodySmall) }
                        }
                    }
                }
            }

            if (prog.pos.isNotEmpty()) {
                item {
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Program Outcomes (POs 1–10)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            prog.pos.forEach { po ->
                                if (po.size >= 2) {
                                    Text("${po[0]}: ${po[1]}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExamTabScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onNavigate: (AppRoute) -> Unit
) {
    val questions = remember(uiState.seed.quiz, uiState.seed.curriculum) {
        if (uiState.seed.quiz.isNotEmpty()) uiState.seed.quiz
        else buildFallbackPracticeBank()
    }
    var subMode by remember { mutableIntStateOf(0) } // 0=Practice Quiz, 1=Wrong Notebook, 2=History
    val selectedAnswers = remember { mutableStateMapOf<String, Int>() }
    var submittedScore by remember { mutableStateOf<Pair<Int, Int>?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = subMode == 0, onClick = { subMode = 0 }, label = { Text(uiState.t("Practice Quiz", "মক পরীক্ষা")) })
                    FilterChip(selected = subMode == 1, onClick = { subMode = 1 }, label = { Text("${uiState.t("Wrong Bank", "ভুল নোটবুক")} (${uiState.prefs.wrongLog.size})") })
                    FilterChip(selected = subMode == 2, onClick = { subMode = 2 }, label = { Text("${uiState.t("History", "ফলাফল")} (${uiState.prefs.examHistory.size})") })
                }
            }

            when (subMode) {
                0 -> {
                    if (submittedScore != null) {
                        val (got, total) = submittedScore!!
                        item {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Score: $got / $total (${(got * 100 / total.coerceAtLeast(1))}%)", fontWeight = FontWeight.Bold)
                                    OutlinedButton(onClick = {
                                        selectedAnswers.clear()
                                        submittedScore = null
                                    }) { Text("Retry") }
                                }
                            }
                        }
                    }

                    items(questions, key = { it.id }) { q ->
                        ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(q.course, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(q.q, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                q.options.forEachIndexed { idx, opt ->
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        RadioButton(
                                            selected = selectedAnswers[q.id] == idx,
                                            onClick = { if (submittedScore == null) selectedAnswers[q.id] = idx }
                                        )
                                        Text(opt, style = MaterialTheme.typography.bodyMedium)
                                    }
                                }
                                if (submittedScore != null && q.hint.isNotBlank()) {
                                    Text(
                                        text = "Answer: ${q.options.getOrElse(q.ans) { "" }} · ${q.hint}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                        }
                    }

                    if (submittedScore == null) {
                        item {
                            Button(
                                onClick = {
                                    var score = 0
                                    val wrongs = mutableListOf<WrongQuestionEntry>()
                                    questions.forEach { q ->
                                        val picked = selectedAnswers[q.id]
                                        if (picked == q.ans) {
                                            score++
                                        } else {
                                            wrongs += WrongQuestionEntry(
                                                key = q.id,
                                                course = q.course,
                                                question = q.q,
                                                options = q.options,
                                                correctIndex = q.ans,
                                                hint = q.hint
                                            )
                                        }
                                    }
                                    submittedScore = score to questions.size
                                    viewModel.recordExamResult(
                                        title = "GEB Quick Practice",
                                        mode = "mcq",
                                        got = score.toDouble(),
                                        outOf = questions.size.toDouble(),
                                        wrongItems = wrongs
                                    )
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("submit_exam_btn")
                            ) {
                                Text(uiState.t("Submit Quiz", "জমা দিন"))
                            }
                        }
                    }
                }

                1 -> {
                    if (uiState.prefs.wrongLog.isEmpty()) {
                        item {
                            Text(
                                uiState.t("No wrong questions logged! Mastered questions (2-streak) auto-clear.", "কোনো ভুল প্রশ্ন নেই!"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        items(uiState.prefs.wrongLog, key = { it.key }) { w ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text("${w.course} · Streak ${w.streak}/2", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                    Text(w.question, fontWeight = FontWeight.Bold)
                                    Text("Correct: ${w.options.getOrElse(w.correctIndex) { "" }}", style = MaterialTheme.typography.bodySmall)
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Button(onClick = { viewModel.markWrongPractice(w.key, true) }) { Text("Got It") }
                                        OutlinedButton(onClick = { viewModel.markWrongPractice(w.key, false) }) { Text("Missed") }
                                        OutlinedButton(onClick = { viewModel.deleteWrongEntry(w.key) }) { Text("Remove") }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (uiState.prefs.examHistory.isEmpty()) {
                        item {
                            Text(
                                uiState.t("No completed exams recorded yet.", "এখনো কোনো পরীক্ষার ফলাফল সংরক্ষিত নেই।"),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        item {
                            OutlinedButton(onClick = viewModel::clearExamHistory) {
                                Text(uiState.t("Clear History", "ইতিহাস মুছুন"))
                            }
                        }
                        items(uiState.prefs.examHistory.reversed(), key = { it.id }) { h ->
                            val dateStr = SimpleDateFormat("MMM d, HH:mm", Locale.US).format(h.ts)
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column {
                                        Text(h.title, fontWeight = FontWeight.Bold)
                                        Text(dateStr, style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("${h.got.toInt()}/${h.outOf.toInt()} (${h.pct.toInt()}%)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun buildFallbackPracticeBank(): List<QuizQuestion> = listOf(
    QuizQuestion(
        id = "q_biochem_1",
        course = "GEB 0512 1231",
        q = "Which bond links two monosaccharides in a disaccharide like maltose or sucrose?",
        options = listOf("Peptide bond", "Glycosidic bond", "Phosphodiester bond", "Disulfide bridge"),
        ans = 1,
        hint = "Carbohydrate monomers join via dehydration synthesis forming an O-glycosidic linkage."
    ),
    QuizQuestion(
        id = "q_molbio_1",
        course = "GEB 0512 1211",
        q = "In Chargaff's rules for double-stranded DNA, which ratio always equals 1.0?",
        options = listOf("(A + T) / (G + C)", "(A + G) / (T + C)", "A / G", "G / T"),
        ans = 1,
        hint = "Total purines (A + G) always equal total pyrimidines (T + C) in dsDNA."
    ),
    QuizQuestion(
        id = "q_biochem_2",
        course = "GEB 0512 1231",
        q = "At physiological pH (~7.4), which amino acid side chain acts most effectively as a proton buffer?",
        options = listOf("Alanine", "Valine", "Histidine", "Phenylalanine"),
        ans = 2,
        hint = "Histidine's imidazole ring has a pKa near 6.0, ideal for physiological acid-base catalysis."
    ),
    QuizQuestion(
        id = "q_gen_1",
        course = "GEB 0512 1111",
        q = "Which enzyme synthesizes the RNA primer required to initiate DNA replication?",
        options = listOf("DNA Helicase", "Primase", "DNA Ligase", "Topoisomerase II"),
        ans = 1,
        hint = "DNA polymerases cannot initiate strand synthesis de novo and require a 3'-OH from Primase."
    )
)
