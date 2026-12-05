package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.CoverMakerState
import com.example.data.model.DnaCardState
import com.example.data.model.ExamHistoryEntry
import com.example.data.model.GpaState
import com.example.data.model.PlannerState
import com.example.data.model.StudentProfile
import com.example.data.model.WrongQuestionEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json

private val Context.dataStore by preferencesDataStore(name = "genesis22_prefs")

data class LocalPrefsSnapshot(
    val isDark: Boolean = false,
    val lang: String = "en",
    val homeBusStop: String = "",
    val pinnedBusIds: List<String> = emptyList(),
    val seenNoticeIds: Set<String> = emptySet(),
    val scheduleNotes: Map<String, String> = emptyMap(),
    val planner: PlannerState = PlannerState(),
    val gpa: GpaState = GpaState(),
    val wrongLog: List<WrongQuestionEntry> = emptyList(),
    val examHistory: List<ExamHistoryEntry> = emptyList(),
    val coverMaker: CoverMakerState = CoverMakerState(),
    val dnaCard: DnaCardState = DnaCardState(),
    val profile: StudentProfile = StudentProfile()
)

class PreferencesStore(context: Context) {
    private val appContext = context.applicationContext
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private object Keys {
        val DARK = booleanPreferencesKey("dark_theme")
        val LANG = stringPreferencesKey("lang")
        val HOME_STOP = stringPreferencesKey("home_bus_stop")
        val PINNED_BUS = stringPreferencesKey("pinned_bus_ids")
        val SEEN_NOTICES = stringPreferencesKey("seen_notices")
        val SCHEDULE_NOTES = stringPreferencesKey("schedule_notes")
        val PLANNER = stringPreferencesKey("planner_state")
        val GPA = stringPreferencesKey("gpa_state")
        val WRONG_LOG = stringPreferencesKey("wrong_log")
        val EXAM_HIST = stringPreferencesKey("exam_history")
        val COVER_MAKER = stringPreferencesKey("cover_maker")
        val DNA_CARD = stringPreferencesKey("dna_card")
        val PROFILE = stringPreferencesKey("student_profile")
    }

    val prefsFlow: Flow<LocalPrefsSnapshot> = appContext.dataStore.data.map { p ->
        LocalPrefsSnapshot(
            isDark = p[Keys.DARK] ?: false,
            lang = p[Keys.LANG] ?: "en",
            homeBusStop = p[Keys.HOME_STOP] ?: "",
            pinnedBusIds = decodeOrDefault(p[Keys.PINNED_BUS], emptyList()),
            seenNoticeIds = decodeOrDefault<List<String>>(p[Keys.SEEN_NOTICES], emptyList()).toSet(),
            scheduleNotes = decodeOrDefault(p[Keys.SCHEDULE_NOTES], emptyMap()),
            planner = decodeOrDefault(p[Keys.PLANNER], PlannerState()),
            gpa = decodeOrDefault(p[Keys.GPA], GpaState()),
            wrongLog = decodeOrDefault(p[Keys.WRONG_LOG], emptyList()),
            examHistory = decodeOrDefault(p[Keys.EXAM_HIST], emptyList()),
            coverMaker = decodeOrDefault(p[Keys.COVER_MAKER], CoverMakerState()),
            dnaCard = decodeOrDefault(p[Keys.DNA_CARD], DnaCardState()),
            profile = decodeOrDefault(p[Keys.PROFILE], StudentProfile())
        )
    }

    suspend fun setDark(dark: Boolean) {
        appContext.dataStore.edit { it[Keys.DARK] = dark }
    }

    suspend fun setLang(lang: String) {
        appContext.dataStore.edit { it[Keys.LANG] = if (lang == "bn") "bn" else "en" }
    }

    suspend fun setHomeBusStop(stop: String) {
        appContext.dataStore.edit { it[Keys.HOME_STOP] = stop }
    }

    suspend fun setPinnedBusIds(ids: List<String>) {
        appContext.dataStore.edit { it[Keys.PINNED_BUS] = json.encodeToString(ids.take(3)) }
    }

    suspend fun setSeenNoticeIds(ids: Set<String>) {
        appContext.dataStore.edit { it[Keys.SEEN_NOTICES] = json.encodeToString(ids.toList()) }
    }

    suspend fun setScheduleNotes(notes: Map<String, String>) {
        appContext.dataStore.edit { it[Keys.SCHEDULE_NOTES] = json.encodeToString(notes) }
    }

    suspend fun setPlanner(state: PlannerState) {
        appContext.dataStore.edit { it[Keys.PLANNER] = json.encodeToString(state) }
    }

    suspend fun setGpa(state: GpaState) {
        appContext.dataStore.edit { it[Keys.GPA] = json.encodeToString(state) }
    }

    suspend fun setWrongLog(entries: List<WrongQuestionEntry>) {
        appContext.dataStore.edit { it[Keys.WRONG_LOG] = json.encodeToString(entries) }
    }

    suspend fun setExamHistory(entries: List<ExamHistoryEntry>) {
        appContext.dataStore.edit { it[Keys.EXAM_HIST] = json.encodeToString(entries) }
    }

    suspend fun setCoverMaker(state: CoverMakerState) {
        appContext.dataStore.edit { it[Keys.COVER_MAKER] = json.encodeToString(state) }
    }

    suspend fun setDnaCard(state: DnaCardState) {
        appContext.dataStore.edit { it[Keys.DNA_CARD] = json.encodeToString(state) }
    }

    suspend fun setProfile(profile: StudentProfile) {
        appContext.dataStore.edit { it[Keys.PROFILE] = json.encodeToString(profile) }
    }

    private inline fun <reified T> decodeOrDefault(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return try {
            json.decodeFromString<T>(raw)
        } catch (_: Exception) {
            fallback
        }
    }
}
