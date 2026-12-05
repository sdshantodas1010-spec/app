package com.example.data.model

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import kotlinx.serialization.Serializable

@Serializable
data class PlannerExam(
    val id: String = "",
    val title: String = "",
    val course: String = "",
    val date: String = "", // yyyy-MM-dd
    val notes: String = ""
)

@Serializable
data class PlannerTask(
    val id: String = "",
    val title: String = "",
    val course: String = "",
    val due: String = "",
    val priority: String = "Normal",
    val done: Boolean = false
)

@Serializable
data class AttendanceRecord(
    val present: Int = 0,
    val total: Int = 0
)

@Serializable
data class PlannerState(
    val exams: List<PlannerExam> = emptyList(),
    val tasks: List<PlannerTask> = emptyList(),
    val attendance: Map<String, AttendanceRecord> = emptyMap(),
    val focusCompleted: Int = 0
)

@Serializable
data class SavedSemester(
    val id: String = "",
    val label: String = "",
    val sgpa: Double = 0.0,
    val credits: Double = 0.0,
    val points: Double = 0.0
)

@Serializable
data class GpaState(
    val grades: Map<String, String> = emptyMap(), // key = courseCode or id, value = "A+", "A", etc.
    val saved: List<SavedSemester> = emptyList(),
    val targetCgpa: Double = 3.75,
    val remainingCredits: Double = 20.0
)

@Serializable
data class WrongQuestionEntry(
    val key: String = "",
    val course: String = "",
    val question: String = "",
    val type: String = "mcq",
    val options: List<String> = emptyList(),
    val correctIndex: Int = 0,
    val acceptKeywords: List<String> = emptyList(),
    val hint: String = "",
    val streak: Int = 0,
    val attempts: Int = 1
)

@Serializable
data class ExamHistoryEntry(
    val id: String = "",
    val ts: Long = 0L,
    val mode: String = "mock",
    val title: String = "",
    val got: Double = 0.0,
    val outOf: Double = 0.0,
    val pct: Double = 0.0
)

@Serializable
data class CoverMakerState(
    val customBatchMode: Boolean = false,
    val session: String = "2025-2026",
    val studentSession: String = "2025-2026",
    val semester: String = "1st Year, 2nd Semester",
    val department: String = "Genetic Engineering and Biotechnology",
    val universityName: String = "Shahjalal University of Science and Technology",
    val courseCode: String = "GEB 0512 1231",
    val courseName: String = "Basic Biochemistry",
    val coverType: String = "Lab Report",
    val studentName: String = "",
    val registrationNo: String = "",
    val group: String = "1",
    val teacherName: String = "Dr Md Abul Kalam Azad",
    val teacherDesignation: String = "Professor",
    val teacherDepartment: String = "Department of Genetic Engineering and Biotechnology",
    val hasCoTeacher: Boolean = false,
    val coTeacherName: String = "",
    val coTeacherDesignation: String = "Lab Instructor",
    val coTeacherDepartment: String = "Department of Genetic Engineering and Biotechnology",
    val experimentNo: String = "01",
    val experimentName: String = "",
    val experimentDate: String = "",
    val reportSubmissionDate: String = "",
    val assignmentName: String = "",
    val assignmentDate: String = "",
    val assignmentSubmissionDate: String = "",
    val designId: String = "classic-clean",
    val themePalette: String = "default",
    val fontPair: String = "serif",
    val density: String = "balanced",
    val bindingShift: Boolean = false,
    val showGuides: Boolean = false,
    val customLogoUri: String = "",
    val customLogoMode: String = "beside"
)

@Serializable
data class DnaCardState(
    val regNo: String = "2025331001",
    val name: String = "SHANTO DAS",
    val bloodGroup: String = "O+",
    val homeDistrict: String = "Sylhet",
    val residence: String = "Modina Market",
    val residenceCustom: String = "",
    val mobile: String = "",
    val photoUri: String = "",
    val aspect: String = "1:1"
)

@Keep
@IgnoreExtraProperties
data class HelpSubmissionItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val kind: String = "notes", // notes, lost_found, feedback
    val title: String = "",
    val body: String = "",
    val courseCode: String = "",
    val contact: String = "",
    val status: String = "open",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Serializable
data class StudentProfile(
    val displayName: String = "",
    val photoUrl: String = "",
    val regNo: String = "",
    val bloodGroup: String = "",
    val homeDistrict: String = "",
    val residence: String = "",
    val phone: String = "",
    val bio: String = "",
    val batch: String = "SUST 36th · GEB 22nd"
)

@Serializable
data class AppReleaseInfo(
    val latestVersionCode: Long = 1L,
    val latestVersionName: String = "1.0",
    val releaseNotes: String = "",
    val downloadUrl: String = "https://github.com/sdshantodas1010-spec/app/releases/download/v1.0-latest/GENESIS-22.apk",
    val mandatory: Boolean = false,
    val source: String = "cloud" // "cloud" or "github"
)

data class MemberProfileSummary(
    val uid: String = "",
    val email: String = "",
    val displayName: String = "",
    val photoUrl: String = "",
    val regNo: String = "",
    val bloodGroup: String = "",
    val homeDistrict: String = "",
    val residence: String = "",
    val phone: String = "",
    val bio: String = "",
    val appVersion: String = "",
    val lastSeenMillis: Long = 0L
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}
