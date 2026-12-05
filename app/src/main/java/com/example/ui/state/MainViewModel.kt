package com.example.ui.state

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.LocalPrefsSnapshot
import com.example.data.local.PreferencesStore
import com.example.data.model.AttendanceRecord
import com.example.data.model.BusNoticeBanner
import com.example.data.model.CoverMakerState
import com.example.data.model.DnaCardState
import com.example.data.model.ExamHistoryEntry
import com.example.data.model.FundConfig
import com.example.data.model.FundContribution
import com.example.data.model.FundExpense
import com.example.data.model.FundsData
import com.example.data.model.GpaState
import com.example.data.model.HelpSubmissionItem
import com.example.data.model.HubSeedData
import com.example.data.model.NoticeItem
import com.example.data.model.PlannerExam
import com.example.data.model.PlannerState
import com.example.data.model.PlannerTask
import com.example.data.model.RoutineData
import com.example.data.model.SavedSemester
import com.example.data.model.WrongQuestionEntry
import com.example.data.remote.FirebaseHubRepository
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.abs

enum class FocusPreset(val labelEn: String, val labelBn: String, val minutes: Int) {
    STUDY_25("25m Focus", "২৫মি ফোকাস", 25),
    DEEP_50("50m Deep", "৫০মি ডিপ", 50),
    SHORT_BREAK("5m Break", "৫মি বিরতি", 5),
    LONG_BREAK("15m Break", "১৫মি বিরতি", 15)
}

data class FocusTimerUiState(
    val preset: FocusPreset = FocusPreset.STUDY_25,
    val remainingSeconds: Int = 25 * 60,
    val isRunning: Boolean = false
)

data class MainUiState(
    val currentUserId: String = "",
    val userEmail: String = "",
    val userDisplayName: String = "",
    val isAdmin: Boolean = false,
    val seed: HubSeedData = HubSeedData(),
    val prefs: LocalPrefsSnapshot = LocalPrefsSnapshot(),
    val notices: List<NoticeItem> = emptyList(),
    val routine: RoutineData = RoutineData(),
    val busNotice: BusNoticeBanner? = null,
    val funds: FundsData = FundsData(),
    val helpSubmissions: List<HelpSubmissionItem> = emptyList(),
    val focusTimer: FocusTimerUiState = FocusTimerUiState(),
    val nowMillis: Long = System.currentTimeMillis(),
    val syncStatusMessage: String? = null,
    val syncError: String? = null,
    val isSyncing: Boolean = false
) {
    val isBn: Boolean get() = prefs.lang == "bn"
    val unreadNoticeCount: Int
        get() = notices.count { n ->
            val key = n.id.ifBlank { "${n.date}_${n.title}_${n.text}" }
            key !in prefs.seenNoticeIds
        }
}

class MainViewModel(
    private val currentUserId: String,
    private val userEmail: String,
    private val userDisplayName: String,
    private val seedData: HubSeedData,
    private val prefsStore: PreferencesStore,
    private val repository: FirebaseHubRepository
) : ViewModel() {

    private val _focusTimer = MutableStateFlow(FocusTimerUiState())
    private val _nowMillis = MutableStateFlow(System.currentTimeMillis())
    private val _syncMessage = MutableStateFlow<String?>(null)
    private val _syncError = MutableStateFlow<String?>(null)
    private val _isSyncing = MutableStateFlow(false)

    private var timerJob: Job? = null

    private val isAdminUser = userEmail.lowercase(Locale.US) in setOf(
        "sdshantodas1011@gmail.com",
        "202551211051@student.sust.edu"
    )

    private val hubPublicFlow = repository.observeHubPublic()
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "observeHubPublic fallback to bundled seed", fsErr ?: error)
            emit(null)
        }

    private val workspaceFlow = repository.observeStudentWorkspace(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "observeStudentWorkspace error", fsErr ?: error)
            _syncError.value = (fsErr ?: error).localizedMessage
            emit(null)
        }

    private val submissionsFlow = repository.observeMyHelpSubmissions(currentUserId)
        .catch { error ->
            val fsErr = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (fsErr == null && error is CancellationException) throw error
            Log.w(TAG, "observeMyHelpSubmissions error", fsErr ?: error)
            emit(emptyList())
        }

    private val baseDataFlow = combine(
        prefsStore.prefsFlow,
        hubPublicFlow,
        workspaceFlow,
        submissionsFlow
    ) { prefs, hubPublic, cloudWs, submissions ->
        val mergedPlanner = cloudWs?.planner ?: prefs.planner
        val mergedGpa = cloudWs?.gpa ?: prefs.gpa
        val mergedNotes = cloudWs?.scheduleNotes ?: prefs.scheduleNotes
        val effectivePrefs = prefs.copy(
            planner = mergedPlanner,
            gpa = mergedGpa,
            scheduleNotes = mergedNotes
        )
        Quadruple(effectivePrefs, hubPublic, submissions, cloudWs != null)
    }

    val uiState: StateFlow<MainUiState> = combine(
        baseDataFlow,
        _focusTimer,
        _nowMillis,
        _syncMessage,
        _syncError,
        _isSyncing
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        val base = values[0] as Quadruple<LocalPrefsSnapshot, com.example.data.remote.HubPublicLiveState?, List<HelpSubmissionItem>, Boolean>
        val timer = values[1] as FocusTimerUiState
        val now = values[2] as Long
        val syncMsg = values[3] as String?
        val syncErr = values[4] as String?
        val syncing = values[5] as Boolean

        val prefs = base.first
        val hubLive = base.second
        val submissions = base.third

        val activeNotices = (hubLive?.notices?.takeIf { it.isNotEmpty() } ?: seedData.notices)
            .sortedWith(
                compareByDescending<NoticeItem> { it.pinned }
                    .thenByDescending { it.date }
            )
        val activeRoutine = hubLive?.routine?.takeIf { it.slots.isNotEmpty() } ?: seedData.routine
        val activeBusNotice = hubLive?.busNotice ?: seedData.busNotice
        val activeFunds = hubLive?.funds ?: seedData.funds

        MainUiState(
            currentUserId = currentUserId,
            userEmail = userEmail,
            userDisplayName = userDisplayName,
            isAdmin = isAdminUser,
            seed = seedData,
            prefs = prefs,
            notices = activeNotices,
            routine = activeRoutine,
            busNotice = activeBusNotice,
            funds = activeFunds,
            helpSubmissions = submissions,
            focusTimer = timer,
            nowMillis = now,
            syncStatusMessage = syncMsg,
            syncError = syncErr,
            isSyncing = syncing
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = MainUiState(
            currentUserId = currentUserId,
            userEmail = userEmail,
            userDisplayName = userDisplayName,
            isAdmin = isAdminUser,
            seed = seedData,
            notices = seedData.notices,
            routine = seedData.routine,
            busNotice = seedData.busNotice,
            funds = seedData.funds
        )
    )

    init {
        viewModelScope.launch {
            while (true) {
                delay(30_000L)
                _nowMillis.value = System.currentTimeMillis()
            }
        }
    }

    fun toggleTheme() {
        val next = !uiState.value.prefs.isDark
        viewModelScope.launch { prefsStore.setDark(next) }
    }

    fun setLanguage(lang: String) {
        viewModelScope.launch { prefsStore.setLang(lang) }
    }

    fun markAllNoticesRead() {
        val keys = uiState.value.notices.map { n ->
            n.id.ifBlank { "${n.date}_${n.title}_${n.text}" }
        }.toSet()
        viewModelScope.launch {
            prefsStore.setSeenNoticeIds(uiState.value.prefs.seenNoticeIds + keys)
        }
    }

    fun setHomeBusStop(stop: String) {
        viewModelScope.launch { prefsStore.setHomeBusStop(stop) }
    }

    fun togglePinBusTrip(tripId: String) {
        val current = uiState.value.prefs.pinnedBusIds
        val updated = if (tripId in current) {
            current - tripId
        } else {
            (listOf(tripId) + current).distinct().take(3)
        }
        viewModelScope.launch { prefsStore.setPinnedBusIds(updated) }
    }

    fun saveScheduleNote(courseCode: String, note: String) {
        val current = uiState.value.prefs.scheduleNotes.toMutableMap()
        if (note.isBlank()) current.remove(courseCode) else current[courseCode] = note.trim()
        val planner = uiState.value.prefs.planner
        val gpa = uiState.value.prefs.gpa
        viewModelScope.launch {
            prefsStore.setScheduleNotes(current)
            pushWorkspaceToCloud(planner, gpa, current)
        }
    }

    // --- Pomodoro Timer ---
    fun selectFocusPreset(preset: FocusPreset) {
        timerJob?.cancel()
        _focusTimer.value = FocusTimerUiState(
            preset = preset,
            remainingSeconds = preset.minutes * 60,
            isRunning = false
        )
    }

    fun toggleFocusTimer() {
        val cur = _focusTimer.value
        if (cur.isRunning) {
            timerJob?.cancel()
            _focusTimer.update { it.copy(isRunning = false) }
        } else {
            _focusTimer.update { it.copy(isRunning = true) }
            timerJob?.cancel()
            timerJob = viewModelScope.launch {
                while (_focusTimer.value.isRunning && _focusTimer.value.remainingSeconds > 0) {
                    delay(1000L)
                    val next = _focusTimer.value.remainingSeconds - 1
                    _focusTimer.update { it.copy(remainingSeconds = next) }
                    if (next == 0) {
                        _focusTimer.update { it.copy(isRunning = false) }
                        if (_focusTimer.value.preset == FocusPreset.STUDY_25 || _focusTimer.value.preset == FocusPreset.DEEP_50) {
                            incrementFocusSession()
                        }
                    }
                }
            }
        }
    }

    fun resetFocusTimer() {
        timerJob?.cancel()
        val p = _focusTimer.value.preset
        _focusTimer.value = FocusTimerUiState(preset = p, remainingSeconds = p.minutes * 60, isRunning = false)
    }

    private fun incrementFocusSession() {
        val cur = uiState.value.prefs
        val updated = cur.planner.copy(focusCompleted = cur.planner.focusCompleted + 1)
        updatePlannerAndSync(updated)
    }

    // --- Planner CRUD ---
    fun addTask(title: String, course: String, due: String, priority: String) {
        if (title.isBlank()) return
        val task = PlannerTask(
            id = UUID.randomUUID().toString().take(8),
            title = title.trim(),
            course = course.trim(),
            due = due.trim(),
            priority = priority,
            done = false
        )
        val cur = uiState.value.prefs.planner
        updatePlannerAndSync(cur.copy(tasks = listOf(task) + cur.tasks))
    }

    fun toggleTaskDone(taskId: String) {
        val cur = uiState.value.prefs.planner
        val updated = cur.tasks.map { if (it.id == taskId) it.copy(done = !it.done) else it }
        updatePlannerAndSync(cur.copy(tasks = updated))
    }

    fun deleteTask(taskId: String) {
        val cur = uiState.value.prefs.planner
        updatePlannerAndSync(cur.copy(tasks = cur.tasks.filterNot { it.id == taskId }))
    }

    fun addExam(title: String, course: String, dateIso: String, notes: String) {
        if (title.isBlank() || dateIso.isBlank()) return
        val exam = PlannerExam(
            id = UUID.randomUUID().toString().take(8),
            title = title.trim(),
            course = course.trim(),
            date = dateIso.trim(),
            notes = notes.trim()
        )
        val cur = uiState.value.prefs.planner
        updatePlannerAndSync(cur.copy(exams = (cur.exams + exam).sortedBy { it.date }))
    }

    fun deleteExam(examId: String) {
        val cur = uiState.value.prefs.planner
        updatePlannerAndSync(cur.copy(exams = cur.exams.filterNot { it.id == examId }))
    }

    fun markAttendance(courseCode: String, attended: Boolean) {
        val cur = uiState.value.prefs.planner
        val map = cur.attendance.toMutableMap()
        val prev = map[courseCode] ?: AttendanceRecord(0, 0)
        map[courseCode] = AttendanceRecord(
            present = prev.present + if (attended) 1 else 0,
            total = prev.total + 1
        )
        updatePlannerAndSync(cur.copy(attendance = map))
    }

    fun setAttendanceExact(courseCode: String, present: Int, total: Int) {
        val safeTotal = total.coerceAtLeast(0)
        val safePresent = present.coerceIn(0, safeTotal)
        val cur = uiState.value.prefs.planner
        val map = cur.attendance.toMutableMap()
        map[courseCode] = AttendanceRecord(safePresent, safeTotal)
        updatePlannerAndSync(cur.copy(attendance = map))
    }

    private fun updatePlannerAndSync(planner: PlannerState) {
        val gpa = uiState.value.prefs.gpa
        val notes = uiState.value.prefs.scheduleNotes
        viewModelScope.launch {
            prefsStore.setPlanner(planner)
            pushWorkspaceToCloud(planner, gpa, notes)
        }
    }

    // --- GPA / CGPA ---
    fun setCourseGrade(courseCode: String, grade: String) {
        val cur = uiState.value.prefs.gpa
        val grades = cur.grades.toMutableMap()
        if (grade.isBlank()) grades.remove(courseCode) else grades[courseCode] = grade
        val updated = cur.copy(grades = grades)
        updateGpaAndSync(updated)
    }

    fun applyGradePreset(courseCodes: List<String>, grade: String) {
        val cur = uiState.value.prefs.gpa
        val grades = cur.grades.toMutableMap()
        courseCodes.forEach { grades[it] = grade }
        updateGpaAndSync(cur.copy(grades = grades))
    }

    fun clearSemesterGrades(courseCodes: List<String>) {
        val cur = uiState.value.prefs.gpa
        val grades = cur.grades.toMutableMap()
        courseCodes.forEach { grades.remove(it) }
        updateGpaAndSync(cur.copy(grades = grades))
    }

    fun saveSemesterRecord(label: String, sgpa: Double, credits: Double, points: Double) {
        if (credits <= 0.0) return
        val cur = uiState.value.prefs.gpa
        val filtered = cur.saved.filterNot { it.label == label }
        val item = SavedSemester(
            id = UUID.randomUUID().toString().take(8),
            label = label,
            sgpa = sgpa,
            credits = credits,
            points = points
        )
        updateGpaAndSync(cur.copy(saved = filtered + item))
    }

    fun deleteSavedSemester(id: String) {
        val cur = uiState.value.prefs.gpa
        updateGpaAndSync(cur.copy(saved = cur.saved.filterNot { it.id == id }))
    }

    fun updateTargetCgpa(target: Double, remainingCredits: Double) {
        val cur = uiState.value.prefs.gpa
        updateGpaAndSync(
            cur.copy(
                targetCgpa = target.coerceIn(0.0, 4.0),
                remainingCredits = remainingCredits.coerceIn(1.0, 162.0)
            )
        )
    }

    private fun updateGpaAndSync(gpa: GpaState) {
        val planner = uiState.value.prefs.planner
        val notes = uiState.value.prefs.scheduleNotes
        viewModelScope.launch {
            prefsStore.setGpa(gpa)
            pushWorkspaceToCloud(planner, gpa, notes)
        }
    }

    fun syncNow() {
        val p = uiState.value.prefs
        viewModelScope.launch {
            pushWorkspaceToCloud(p.planner, p.gpa, p.scheduleNotes, userInitiated = true)
        }
    }

    private suspend fun pushWorkspaceToCloud(
        planner: PlannerState,
        gpa: GpaState,
        notes: Map<String, String>,
        userInitiated: Boolean = false
    ) {
        if (userInitiated) _isSyncing.value = true
        val res = repository.saveWorkspace(planner, gpa, notes)
        _isSyncing.value = false
        res.onSuccess {
            _syncError.value = null
            if (userInitiated) {
                _syncMessage.value = if (uiState.value.isBn) "ক্লাউডে সিঙ্ক সম্পন্ন হয়েছে" else "Synced to Google Cloud"
            }
        }.onFailure { err ->
            _syncError.value = err.localizedMessage ?: "Sync failed"
        }
    }

    fun clearSyncToast() {
        _syncMessage.value = null
        _syncError.value = null
    }

    // --- Exams & Wrong Notebook ---
    fun recordExamResult(
        title: String,
        mode: String,
        got: Double,
        outOf: Double,
        wrongItems: List<WrongQuestionEntry>
    ) {
        val pct = if (outOf > 0.0) (got / outOf) * 100.0 else 0.0
        val histEntry = ExamHistoryEntry(
            id = UUID.randomUUID().toString().take(8),
            ts = System.currentTimeMillis(),
            mode = mode,
            title = title,
            got = got,
            outOf = outOf,
            pct = pct
        )
        val curWrong = uiState.value.prefs.wrongLog.associateBy { it.key }.toMutableMap()
        for (w in wrongItems) {
            val prev = curWrong[w.key]
            curWrong[w.key] = if (prev != null) {
                prev.copy(streak = 0, attempts = prev.attempts + 1)
            } else w
        }
        val curHist = uiState.value.prefs.examHistory
        viewModelScope.launch {
            prefsStore.setExamHistory(curHist + histEntry)
            prefsStore.setWrongLog(curWrong.values.toList())
        }
    }

    fun markWrongPractice(key: String, correct: Boolean) {
        val list = uiState.value.prefs.wrongLog.mapNotNull { entry ->
            if (entry.key != key) entry
            else {
                val nextStreak = if (correct) entry.streak + 1 else 0
                if (nextStreak >= 2) null
                else entry.copy(streak = nextStreak, attempts = entry.attempts + 1)
            }
        }
        viewModelScope.launch { prefsStore.setWrongLog(list) }
    }

    fun deleteWrongEntry(key: String) {
        val list = uiState.value.prefs.wrongLog.filterNot { it.key == key }
        viewModelScope.launch { prefsStore.setWrongLog(list) }
    }

    fun clearExamHistory() {
        viewModelScope.launch { prefsStore.setExamHistory(emptyList()) }
    }

    // --- Cover Maker & DNA Card ---
    fun updateCoverMaker(transform: (CoverMakerState) -> CoverMakerState) {
        val next = transform(uiState.value.prefs.coverMaker)
        viewModelScope.launch { prefsStore.setCoverMaker(next) }
    }

    fun updateDnaCard(transform: (DnaCardState) -> DnaCardState) {
        val next = transform(uiState.value.prefs.dnaCard)
        viewModelScope.launch { prefsStore.setDnaCard(next) }
    }

    // --- Help Desk ---
    fun submitHelpDesk(
        kind: String,
        title: String,
        body: String,
        courseCode: String,
        contact: String,
        onComplete: (Result<Unit>) -> Unit
    ) {
        viewModelScope.launch {
            val res = repository.submitHelpItem(kind, title, body, courseCode, contact)
            onComplete(res)
        }
    }

    // --- Admin Actions ---
    fun publishAdminNotice(title: String, text: String, cat: String, pinned: Boolean, onDone: (Result<Unit>) -> Unit) {
        if (!isAdminUser) {
            onDone(Result.failure(IllegalStateException("Admin permission required")))
            return
        }
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val item = NoticeItem(
            id = "n_${System.currentTimeMillis()}",
            title = title.trim(),
            text = text.trim(),
            cat = cat,
            date = today,
            pinned = pinned
        )
        val cur = uiState.value
        val updatedNotices = listOf(item) + cur.notices
        viewModelScope.launch {
            val res = repository.publishHubPublicState(updatedNotices, cur.routine, cur.busNotice, cur.funds)
            onDone(res)
        }
    }

    fun publishBusBanner(active: Boolean, title: String, body: String, onDone: (Result<Unit>) -> Unit) {
        if (!isAdminUser) {
            onDone(Result.failure(IllegalStateException("Admin permission required")))
            return
        }
        val nowIso = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())
        val cur = uiState.value
        val banner = BusNoticeBanner(active = active, bannerTitle = title.trim(), bannerBody = body.trim(), updatedAt = nowIso)
        viewModelScope.launch {
            val res = repository.publishHubPublicState(cur.notices, cur.routine, banner, cur.funds)
            onDone(res)
        }
    }

    fun addFundContribution(regNo: String, studentName: String, amount: Long, method: String, trxId: String, note: String, onDone: (Result<Unit>) -> Unit) {
        if (!isAdminUser) {
            onDone(Result.failure(IllegalStateException("Admin permission required")))
            return
        }
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val item = FundContribution(
            id = "c_${System.currentTimeMillis()}",
            regNo = regNo,
            studentName = studentName,
            amount = abs(amount),
            method = method,
            paidDate = today,
            trxId = trxId.trim(),
            note = note.trim()
        )
        val cur = uiState.value
        val nextFunds = cur.funds.copy(contributions = listOf(item) + cur.funds.contributions)
        viewModelScope.launch {
            val res = repository.publishHubPublicState(cur.notices, cur.routine, cur.busNotice, nextFunds)
            onDone(res)
        }
    }

    fun addFundExpense(title: String, category: String, amount: Long, spentBy: String, note: String, onDone: (Result<Unit>) -> Unit) {
        if (!isAdminUser) {
            onDone(Result.failure(IllegalStateException("Admin permission required")))
            return
        }
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val item = FundExpense(
            id = "e_${System.currentTimeMillis()}",
            title = title.trim(),
            category = category,
            amount = abs(amount),
            spentDate = today,
            spentBy = spentBy.trim(),
            note = note.trim()
        )
        val cur = uiState.value
        val nextFunds = cur.funds.copy(expenses = listOf(item) + cur.funds.expenses)
        viewModelScope.launch {
            val res = repository.publishHubPublicState(cur.notices, cur.routine, cur.busNotice, nextFunds)
            onDone(res)
        }
    }

    fun updateFundConfig(config: FundConfig, onDone: (Result<Unit>) -> Unit) {
        if (!isAdminUser) {
            onDone(Result.failure(IllegalStateException("Admin permission required")))
            return
        }
        val cur = uiState.value
        val nextFunds = cur.funds.copy(config = config)
        viewModelScope.launch {
            val res = repository.publishHubPublicState(cur.notices, cur.routine, cur.busNotice, nextFunds)
            onDone(res)
        }
    }

    private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

    private companion object {
        const val TAG = "MainViewModel"
    }
}

fun MainUiState.t(en: String, bn: String): String = if (isBn) bn else en

fun toBengaliDigits(input: String): String {
    val bn = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
    val sb = StringBuilder(input.length)
    for (ch in input) {
        if (ch in '0'..'9') sb.append(bn[ch - '0']) else sb.append(ch)
    }
    return sb.toString()
}
