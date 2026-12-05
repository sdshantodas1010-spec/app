package com.example.data.model

import kotlinx.serialization.Serializable

@Serializable
data class HubSeedData(
    val curriculum: List<SemesterCurriculum> = emptyList(),
    val details: Map<String, CourseDetail> = emptyMap(),
    val program: ProgramInfo = ProgramInfo(),
    val notices: List<NoticeItem> = emptyList(),
    val routine: RoutineData = RoutineData(),
    val resources: List<LibraryResource> = emptyList(),
    val quiz: List<QuizQuestion> = emptyList(),
    val papers: List<ExamPaper> = emptyList(),
    val communityLinks: List<CommunityLink> = emptyList(),
    val funds: FundsData = FundsData(),
    val busNotice: BusNoticeBanner? = null
)

@Serializable
data class SemesterCurriculum(
    val y: Int = 1,
    val s: Int = 1,
    val name: String = "",
    val courses: List<CourseSummary> = emptyList()
)

@Serializable
data class CourseSummary(
    val code: String = "",
    val title: String = "",
    val cat: String = "Core",
    val th: Double = 0.0,
    val lab: Double = 0.0,
    val cr: Double = 0.0,
    val id: String = ""
)

@Serializable
data class CourseDetail(
    val rationale: String = "",
    val objectives: List<String> = emptyList(),
    val contents: List<CourseTopicContent> = emptyList(),
    val cos: List<String> = emptyList(),
    val refs: List<String> = emptyList()
)

@Serializable
data class CourseTopicContent(
    val h: String = "",
    val t: String = ""
)

@Serializable
data class RoutineData(
    val period: String = "",
    val title: String = "",
    val note: String = "",
    val slots: List<RoutineSlot> = emptyList()
)

@Serializable
data class RoutineSlot(
    val day: Int = 0, // 0=Sun, 1=Mon, 2=Tue, 3=Wed, 4=Thu
    val start: String = "",
    val end: String = "",
    val courseCode: String = "",
    val kind: String = "T", // T = Theory, L = Lab
    val room: String = ""
)

@Serializable
data class NoticeItem(
    val id: String = "",
    val title: String = "",
    val text: String = "",
    val cat: String = "সাধারণ",
    val date: String = "",
    val until: String = "",
    val pinned: Boolean = false
)

@Serializable
data class LibraryResource(
    val id: String = "",
    val course: String = "",
    val cat: String = "Lecture", // Lecture, Slide, Book, Handnote, PDF
    val title: String = "",
    val desc: String = "",
    val url: String = "",
    val addedBy: String = "",
    val date: String = ""
)

@Serializable
data class ProgramInfo(
    val degree: String = "",
    val est: Int = 2004,
    val vision: String = "",
    val mission: List<String> = emptyList(),
    val areas: List<String> = emptyList(),
    val rules: List<List<String>> = emptyList(),
    val credits: Map<String, Double> = emptyMap(),
    val peos: List<String> = emptyList(),
    val pos: List<List<String>> = emptyList()
)

@Serializable
data class FundsData(
    val config: FundConfig = FundConfig(),
    val contributions: List<FundContribution> = emptyList(),
    val expenses: List<FundExpense> = emptyList()
)

@Serializable
data class FundConfig(
    val fundTitle: String = "GEB 22nd Batch Fund",
    val semesterLabel: String = "2025–2026 · 1st Year 2nd Semester",
    val totalBatchTarget: Long = 0,
    val targetPerStudent: Long = 0,
    val bkashNumber: String = "01585530833",
    val bkashType: String = "Personal",
    val bkashQrUrl: String = "",
    val nagadNumber: String = "01585530833",
    val nagadType: String = "Personal",
    val nagadQrUrl: String = "",
    val paymentNote: String = "টাকা পাঠানোর সময় রেফারেন্সে আপনার নাম ও রেজিস্ট্রেশন নম্বর উল্লেখ করুন।"
)

@Serializable
data class FundContribution(
    val id: String = "",
    val regNo: String = "",
    val studentName: String = "",
    val amount: Long = 0,
    val method: String = "bKash",
    val paidDate: String = "",
    val trxId: String = "",
    val note: String = ""
)

@Serializable
data class FundExpense(
    val id: String = "",
    val title: String = "",
    val category: String = "অন্যান্য",
    val amount: Long = 0,
    val spentDate: String = "",
    val spentBy: String = "",
    val note: String = "",
    val receiptUrl: String = ""
)

@Serializable
data class CommunityLink(
    val id: String = "",
    val section: String = "groups",
    val title: String = "",
    val description: String = "",
    val url: String = "",
    val buttonLabel: String = "",
    val sortOrder: Int = 0
)

@Serializable
data class BusNoticeBanner(
    val active: Boolean = false,
    val bannerTitle: String = "",
    val bannerBody: String = "",
    val updatedAt: String = ""
)

@Serializable
data class QuizQuestion(
    val id: String = "",
    val course: String = "",
    val type: String = "mcq", // mcq, short, written
    val q: String = "",
    val options: List<String> = emptyList(),
    val ans: Int = 0,
    val accept: List<String> = emptyList(),
    val hint: String = "",
    val marks: Int = 1
)

@Serializable
data class ExamPaper(
    val id: String = "",
    val course: String = "",
    val title: String = "",
    val term: String = "",
    val mins: Int = 30,
    val questionIds: List<String> = emptyList()
)

data class GebStudent(val regNo: String, val name: String)

data class FacultyMember(
    val name: String,
    val role: String,
    val phone: String,
    val email: String,
    val web: String = "https://www.sust.edu/departments/geb",
    val isHead: Boolean = false,
    val counselingHours: String = ""
)

data class BusStopInfo(
    val key: String,
    val bn: String,
    val en: String,
    val landmark: String
)

data class BusStopEta(val stop: String, val minsFromMidnight: Int)

data class BusTrip(
    val id: String,
    val bus: String,
    val driver: String,
    val dir: String, // "to-campus" or "from-campus"
    val minsFromMidnight: Int,
    val timeLabel: String,
    val timeBn: String,
    val campusLeaveNote: String = "",
    val tag: String = "",
    val slotKey: String,
    val stops: List<String>,
    val etas: List<BusStopEta> = emptyList()
)

data class AcademicCalendarEvent(
    val startIso: String,
    val endIso: String,
    val titleBn: String,
    val titleEn: String,
    val moonDependent: Boolean = false
)

data class GalleryPhotoItem(
    val assetFile: String,
    val categoryBn: String,
    val categoryEn: String,
    val title: String
)
