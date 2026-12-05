package com.example.data.remote

import android.content.Context
import com.example.R
import com.example.data.model.AppReleaseInfo
import com.example.data.model.AttendanceRecord
import com.example.data.model.BusNoticeBanner
import com.example.data.model.FundConfig
import com.example.data.model.FundContribution
import com.example.data.model.FundExpense
import com.example.data.model.FundsData
import com.example.data.model.GpaState
import com.example.data.model.HelpSubmissionItem
import com.example.data.model.MemberProfileSummary
import com.example.data.model.NoticeItem
import com.example.data.model.PlannerExam
import com.example.data.model.PlannerState
import com.example.data.model.PlannerTask
import com.example.data.model.RoutineData
import com.example.data.model.RoutineSlot
import com.example.data.model.SavedSemester
import com.example.data.model.StudentProfile
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

data class CloudWorkspaceData(
    val planner: PlannerState? = null,
    val gpa: GpaState? = null,
    val scheduleNotes: Map<String, String>? = null,
    val profile: StudentProfile? = null,
    val photoUrl: String = "",
    val updatedAtMillis: Long = 0L
)

data class HubPublicLiveState(
    val notices: List<NoticeItem> = emptyList(),
    val routine: RoutineData? = null,
    val busNotice: BusNoticeBanner? = null,
    val funds: FundsData? = null,
    val appRelease: AppReleaseInfo? = null
)

class FirebaseHubRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(): String =
        auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")

    fun observeStudentWorkspace(userId: String): Flow<CloudWorkspaceData?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val docRef = db.collection("students").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap -> parseWorkspaceSnapshot(snap) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeHubPublic(): Flow<HubPublicLiveState?> = flow {
        val uid = requireUserId()
        val docRef = db.collection("hub_public").document("live_state")
        emitAll(
            docRef.snapshots()
                .map { snap -> parseHubPublicSnapshot(snap) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeMyHelpSubmissions(userId: String): Flow<List<HelpSubmissionItem>> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val path = "help_submissions"
        emitAll(
            db.collection(path)
                .whereEqualTo("userId", userId)
                .snapshots()
                .map { qs ->
                    qs.toObjects(
                        HelpSubmissionItem::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt?.seconds ?: 0L }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    fun observeMemberProfile(userId: String): Flow<MemberProfileSummary?> = flow {
        val uid = requireUserId()
        check(uid == userId) { "Signed-in user mismatch" }
        val docRef = db.collection("member_profiles").document(userId)
        emitAll(
            docRef.snapshots()
                .map { snap -> parseMemberProfileSnapshot(snap) }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.GET, docRef.path)
                    }
                    throw error
                }
        )
    }

    fun observeAllMemberProfiles(): Flow<List<MemberProfileSummary>> = flow {
        val uid = requireUserId()
        val path = "member_profiles"
        emitAll(
            db.collection(path)
                .snapshots()
                .map { qs ->
                    qs.documents.mapNotNull { parseMemberProfileSnapshot(it) }
                        .sortedByDescending { it.lastSeenMillis }
                }
                .catch { error ->
                    val fsErr = generateSequence(error) { it.cause }
                        .filterIsInstance<FirebaseFirestoreException>()
                        .firstOrNull()
                    if (fsErr == null && error is CancellationException) throw error
                    if (auth.currentUser?.uid == uid) {
                        handleFirestoreError(fsErr ?: error, OperationType.LIST, path)
                    }
                    throw error
                }
        )
    }

    suspend fun ensureAndSyncMemberProfile(
        profile: StudentProfile,
        appVersionLabel: String
    ): Result<MemberProfileSummary> {
        var path = "member_profiles"
        return try {
            val user = auth.currentUser
                ?: error("User must be signed in with Google before syncing profile.")
            val uid = user.uid
            val email = (user.email ?: "").take(200)
            val resolvedName = profile.displayName.trim()
                .ifBlank { user.displayName.orEmpty().trim() }
                .ifBlank { email.substringBefore("@") }
                .ifBlank { "GENESIS 22 Student" }
                .take(120)
            val resolvedPhoto = profile.photoUrl.trim()
                .ifBlank { user.photoUrl?.toString().orEmpty() }
                .take(600)

            val docRef = db.collection("member_profiles").document(uid)
            path = docRef.path
            val snap = docRef.get().await()

            val commonFields = linkedMapOf<String, Any?>(
                "uid" to uid,
                "email" to email,
                "displayName" to resolvedName,
                "photoUrl" to resolvedPhoto,
                "regNo" to profile.regNo.trim().take(40),
                "bloodGroup" to profile.bloodGroup.trim().take(10),
                "homeDistrict" to profile.homeDistrict.trim().take(60),
                "residence" to profile.residence.trim().take(80),
                "phone" to profile.phone.trim().take(30),
                "bio" to profile.bio.trim().take(280),
                "appVersion" to appVersionLabel.trim().take(40),
                "lastSeenAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )

            if (snap.exists()) {
                docRef.update(commonFields).await()
            } else {
                commonFields["createdAt"] = FieldValue.serverTimestamp()
                docRef.set(commonFields).await()
            }

            Result.success(
                MemberProfileSummary(
                    uid = uid,
                    email = email,
                    displayName = resolvedName,
                    photoUrl = resolvedPhoto,
                    regNo = profile.regNo.trim().take(40),
                    bloodGroup = profile.bloodGroup.trim().take(10),
                    homeDistrict = profile.homeDistrict.trim().take(60),
                    residence = profile.residence.trim().take(80),
                    phone = profile.phone.trim().take(30),
                    bio = profile.bio.trim().take(280),
                    appVersion = appVersionLabel.trim().take(40),
                    lastSeenMillis = System.currentTimeMillis()
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun saveWorkspace(
        planner: PlannerState,
        gpa: GpaState,
        scheduleNotes: Map<String, String>,
        profile: StudentProfile? = null
    ): Result<Unit> {
        var path = "students"
        return try {
            val user = auth.currentUser
                ?: error("User must be signed in with Google before saving workspace.")
            val uid = user.uid
            val email = user.email ?: ""
            val displayName = profile?.displayName?.trim()?.ifBlank { null }?.take(120)
                ?: user.displayName?.take(120)
            val photoUrl = profile?.photoUrl?.trim()?.ifBlank { null }?.take(600)
                ?: user.photoUrl?.toString()?.take(600)
            val docRef = db.collection("students").document(uid)
            path = docRef.path

            val plannerMap = mapOf(
                "exams" to planner.exams.take(100).map { e ->
                    mapOf(
                        "id" to e.id,
                        "title" to e.title,
                        "course" to e.course,
                        "date" to e.date,
                        "notes" to e.notes
                    )
                },
                "tasks" to planner.tasks.take(200).map { t ->
                    mapOf(
                        "id" to t.id,
                        "title" to t.title,
                        "course" to t.course,
                        "due" to t.due,
                        "priority" to t.priority,
                        "done" to t.done
                    )
                },
                "att" to planner.attendance.entries.take(60).associate { (k, v) ->
                    k to mapOf("present" to v.present, "total" to v.total)
                },
                "focus" to mapOf("completed" to planner.focusCompleted)
            )

            val gpaMap = mapOf(
                "grades" to gpa.grades.entries.take(160).associate { it.key to it.value },
                "saved" to gpa.saved.take(16).map { s ->
                    mapOf(
                        "id" to s.id,
                        "label" to s.label,
                        "sgpa" to s.sgpa,
                        "credits" to s.credits,
                        "points" to s.points
                    )
                },
                "target" to mapOf(
                    "targetCgpa" to gpa.targetCgpa,
                    "remainingCredits" to gpa.remainingCredits
                )
            )

            val profileMap = profile?.let { prof ->
                mapOf(
                    "displayName" to prof.displayName.trim().take(120),
                    "photoUrl" to prof.photoUrl.trim().take(600),
                    "regNo" to prof.regNo.trim().take(40),
                    "bloodGroup" to prof.bloodGroup.trim().take(10),
                    "homeDistrict" to prof.homeDistrict.trim().take(60),
                    "residence" to prof.residence.trim().take(80),
                    "phone" to prof.phone.trim().take(30),
                    "bio" to prof.bio.trim().take(280),
                    "batch" to prof.batch.trim().take(60)
                )
            }

            val safeNotes = scheduleNotes.entries.take(60).associate { it.key to it.value }
            val snap = docRef.get().await()

            if (snap.exists()) {
                val updatePayload = linkedMapOf<String, Any?>(
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "profile" to profileMap,
                    "planner" to plannerMap,
                    "gpa" to gpaMap,
                    "scheduleNotes" to safeNotes,
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.update(updatePayload).await()
            } else {
                val createPayload = linkedMapOf<String, Any?>(
                    "uid" to uid,
                    "email" to email,
                    "displayName" to displayName,
                    "photoUrl" to photoUrl,
                    "profile" to profileMap,
                    "planner" to plannerMap,
                    "gpa" to gpaMap,
                    "scheduleNotes" to safeNotes,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                ).filterValues { it != null }
                docRef.set(createPayload).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    suspend fun submitHelpItem(
        kind: String,
        title: String,
        body: String,
        courseCode: String,
        contact: String
    ): Result<Unit> {
        var path = "help_submissions"
        return try {
            val uid = requireUserId()
            val cleanTitle = title.trim().take(140)
            val cleanBody = body.trim().take(1500)
            require(cleanTitle.length >= 2) { "Title must be at least 2 characters" }
            require(cleanBody.length >= 2) { "Details must be at least 2 characters" }
            require(kind in setOf("notes", "lost_found", "feedback")) { "Invalid submission kind" }

            val docRef = db.collection("help_submissions").document()
            path = docRef.path
            val payload = linkedMapOf<String, Any?>(
                "userId" to uid,
                "kind" to kind,
                "title" to cleanTitle,
                "body" to cleanBody,
                "courseCode" to courseCode.trim().take(40).ifBlank { null },
                "contact" to contact.trim().take(120).ifBlank { null },
                "status" to "open",
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun publishHubPublicState(
        notices: List<NoticeItem>,
        routine: RoutineData?,
        busNotice: BusNoticeBanner?,
        funds: FundsData?,
        appRelease: AppReleaseInfo? = null
    ): Result<Unit> {
        val path = "hub_public/live_state"
        return try {
            val uid = requireUserId()
            val docRef = db.document(path)
            val noticeList = notices.take(60).map { n ->
                mapOf(
                    "id" to n.id,
                    "title" to n.title,
                    "text" to n.text,
                    "cat" to n.cat,
                    "date" to n.date,
                    "until" to n.until,
                    "pinned" to n.pinned
                )
            }
            val routineMap = routine?.let { r ->
                mapOf(
                    "period" to r.period,
                    "title" to r.title,
                    "note" to r.note,
                    "slots" to r.slots.map { s ->
                        mapOf(
                            "day" to s.day,
                            "start" to s.start,
                            "end" to s.end,
                            "courseCode" to s.courseCode,
                            "kind" to s.kind,
                            "room" to s.room
                        )
                    }
                )
            }
            val busNoticeMap = busNotice?.let { b ->
                mapOf(
                    "active" to b.active,
                    "bannerTitle" to b.bannerTitle,
                    "bannerBody" to b.bannerBody,
                    "updatedAt" to b.updatedAt
                )
            }
            val fundsMap = funds?.let { f ->
                mapOf(
                    "config" to mapOf(
                        "fundTitle" to f.config.fundTitle,
                        "semesterLabel" to f.config.semesterLabel,
                        "totalBatchTarget" to f.config.totalBatchTarget,
                        "targetPerStudent" to f.config.targetPerStudent,
                        "bkashNumber" to f.config.bkashNumber,
                        "bkashType" to f.config.bkashType,
                        "nagadNumber" to f.config.nagadNumber,
                        "nagadType" to f.config.nagadType,
                        "paymentNote" to f.config.paymentNote
                    ),
                    "contributions" to f.contributions.map { c ->
                        mapOf(
                            "id" to c.id,
                            "regNo" to c.regNo,
                            "studentName" to c.studentName,
                            "amount" to c.amount,
                            "method" to c.method,
                            "paidDate" to c.paidDate,
                            "trxId" to c.trxId,
                            "note" to c.note
                        )
                    },
                    "expenses" to f.expenses.map { e ->
                        mapOf(
                            "id" to e.id,
                            "title" to e.title,
                            "category" to e.category,
                            "amount" to e.amount,
                            "spentDate" to e.spentDate,
                            "spentBy" to e.spentBy,
                            "note" to e.note,
                            "receiptUrl" to e.receiptUrl
                        )
                    }
                )
            }

            val releaseMap = appRelease?.let { rel ->
                mapOf(
                    "latestVersionCode" to rel.latestVersionCode,
                    "latestVersionName" to rel.latestVersionName.trim().take(32),
                    "releaseNotes" to rel.releaseNotes.trim().take(600),
                    "downloadUrl" to rel.downloadUrl.trim().take(400),
                    "mandatory" to rel.mandatory,
                    "source" to rel.source.trim().take(24)
                )
            }

            val payload = linkedMapOf<String, Any?>(
                "notices" to noticeList,
                "routine" to routineMap,
                "busNotice" to busNoticeMap,
                "funds" to fundsMap,
                "appRelease" to releaseMap,
                "updatedByUid" to uid,
                "updatedAt" to FieldValue.serverTimestamp()
            ).filterValues { it != null }

            docRef.set(payload).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseWorkspaceSnapshot(snap: DocumentSnapshot): CloudWorkspaceData? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null

        val plannerRaw = data["planner"] as? Map<String, Any?>
        val planner = plannerRaw?.let { p ->
            val examsList = (p["exams"] as? List<*>)?.mapNotNull { item ->
                val m = item as? Map<String, Any?> ?: return@mapNotNull null
                PlannerExam(
                    id = m["id"] as? String ?: "",
                    title = m["title"] as? String ?: "",
                    course = m["course"] as? String ?: "",
                    date = m["date"] as? String ?: "",
                    notes = m["notes"] as? String ?: ""
                )
            } ?: emptyList()

            val tasksList = (p["tasks"] as? List<*>)?.mapNotNull { item ->
                val m = item as? Map<String, Any?> ?: return@mapNotNull null
                PlannerTask(
                    id = m["id"] as? String ?: "",
                    title = m["title"] as? String ?: "",
                    course = m["course"] as? String ?: "",
                    due = m["due"] as? String ?: "",
                    priority = m["priority"] as? String ?: "Normal",
                    done = m["done"] as? Boolean ?: false
                )
            } ?: emptyList()

            val attMap = (p["att"] as? Map<String, Any?>)?.mapNotNull { (k, v) ->
                val m = v as? Map<String, Any?> ?: return@mapNotNull null
                k to AttendanceRecord(
                    present = (m["present"] as? Number)?.toInt() ?: 0,
                    total = (m["total"] as? Number)?.toInt() ?: 0
                )
            }?.toMap() ?: emptyMap()

            val focusMap = p["focus"] as? Map<String, Any?>
            val completed = (focusMap?.get("completed") as? Number)?.toInt() ?: 0

            PlannerState(
                exams = examsList,
                tasks = tasksList,
                attendance = attMap,
                focusCompleted = completed
            )
        }

        val gpaRaw = data["gpa"] as? Map<String, Any?>
        val gpa = gpaRaw?.let { g ->
            val gradesMap = (g["grades"] as? Map<String, Any?>)?.mapNotNull { (k, v) ->
                val s = v as? String ?: return@mapNotNull null
                k to s
            }?.toMap() ?: emptyMap()

            val savedList = (g["saved"] as? List<*>)?.mapNotNull { item ->
                val m = item as? Map<String, Any?> ?: return@mapNotNull null
                SavedSemester(
                    id = m["id"] as? String ?: "",
                    label = m["label"] as? String ?: "",
                    sgpa = (m["sgpa"] as? Number)?.toDouble() ?: 0.0,
                    credits = (m["credits"] as? Number)?.toDouble() ?: 0.0,
                    points = (m["points"] as? Number)?.toDouble() ?: 0.0
                )
            } ?: emptyList()

            val targetMap = g["target"] as? Map<String, Any?>
            GpaState(
                grades = gradesMap,
                saved = savedList,
                targetCgpa = (targetMap?.get("targetCgpa") as? Number)?.toDouble() ?: 3.75,
                remainingCredits = (targetMap?.get("remainingCredits") as? Number)?.toDouble() ?: 20.0
            )
        }

        val notes = (data["scheduleNotes"] as? Map<String, Any?>)?.mapNotNull { (k, v) ->
            val s = v as? String ?: return@mapNotNull null
            k to s
        }?.toMap()

        val profileMap = data["profile"] as? Map<String, Any?>
        val profile = profileMap?.let { p ->
            StudentProfile(
                displayName = p["displayName"] as? String ?: (data["displayName"] as? String ?: ""),
                photoUrl = p["photoUrl"] as? String ?: (data["photoUrl"] as? String ?: ""),
                regNo = p["regNo"] as? String ?: "",
                bloodGroup = p["bloodGroup"] as? String ?: "",
                homeDistrict = p["homeDistrict"] as? String ?: "",
                residence = p["residence"] as? String ?: "",
                phone = p["phone"] as? String ?: "",
                bio = p["bio"] as? String ?: "",
                batch = p["batch"] as? String ?: "SUST 36th · GEB 22nd"
            )
        }

        val ts = snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return CloudWorkspaceData(
            planner = planner,
            gpa = gpa,
            scheduleNotes = notes,
            profile = profile,
            photoUrl = data["photoUrl"] as? String ?: "",
            updatedAtMillis = (ts?.seconds ?: 0L) * 1000L
        )
    }

    private fun parseMemberProfileSnapshot(snap: DocumentSnapshot): MemberProfileSummary? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null
        val lastSeenTs = snap.getTimestamp("lastSeenAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
            ?: snap.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return MemberProfileSummary(
            uid = data["uid"] as? String ?: snap.id,
            email = data["email"] as? String ?: "",
            displayName = data["displayName"] as? String ?: "",
            photoUrl = data["photoUrl"] as? String ?: "",
            regNo = data["regNo"] as? String ?: "",
            bloodGroup = data["bloodGroup"] as? String ?: "",
            homeDistrict = data["homeDistrict"] as? String ?: "",
            residence = data["residence"] as? String ?: "",
            phone = data["phone"] as? String ?: "",
            bio = data["bio"] as? String ?: "",
            appVersion = data["appVersion"] as? String ?: "",
            lastSeenMillis = (lastSeenTs?.seconds ?: 0L) * 1000L
        )
    }

    @Suppress("UNCHECKED_CAST")
    private fun parseHubPublicSnapshot(snap: DocumentSnapshot): HubPublicLiveState? {
        if (!snap.exists()) return null
        val data = snap.data ?: return null

        val notices = (data["notices"] as? List<*>)?.mapNotNull { item ->
            val m = item as? Map<String, Any?> ?: return@mapNotNull null
            NoticeItem(
                id = m["id"] as? String ?: "",
                title = m["title"] as? String ?: "",
                text = m["text"] as? String ?: "",
                cat = m["cat"] as? String ?: "সাধারণ",
                date = m["date"] as? String ?: "",
                until = m["until"] as? String ?: "",
                pinned = m["pinned"] as? Boolean ?: false
            )
        } ?: emptyList()

        val routineMap = data["routine"] as? Map<String, Any?>
        val routine = routineMap?.let { r ->
            val slots = (r["slots"] as? List<*>)?.mapNotNull { row ->
                when (row) {
                    is Map<*, *> -> RoutineSlot(
                        day = (row["day"] as? Number)?.toInt() ?: 0,
                        start = row["start"] as? String ?: "",
                        end = row["end"] as? String ?: "",
                        courseCode = row["courseCode"] as? String ?: "",
                        kind = row["kind"] as? String ?: "T",
                        room = row["room"] as? String ?: ""
                    )
                    is List<*> -> if (row.size >= 5) {
                        RoutineSlot(
                            day = (row[0] as? Number)?.toInt() ?: 0,
                            start = row[1] as? String ?: "",
                            end = row[2] as? String ?: "",
                            courseCode = row[3] as? String ?: "",
                            kind = row[4] as? String ?: "T",
                            room = if (row.size > 5) row[5] as? String ?: "" else ""
                        )
                    } else null
                    else -> null
                }
            } ?: emptyList()
            RoutineData(
                period = r["period"] as? String ?: "",
                title = r["title"] as? String ?: "",
                note = r["note"] as? String ?: "",
                slots = slots
            )
        }

        val busMap = data["busNotice"] as? Map<String, Any?>
        val busNotice = busMap?.let { b ->
            BusNoticeBanner(
                active = b["active"] as? Boolean ?: false,
                bannerTitle = b["bannerTitle"] as? String ?: "",
                bannerBody = b["bannerBody"] as? String ?: "",
                updatedAt = b["updatedAt"] as? String ?: ""
            )
        }

        val fundsMap = data["funds"] as? Map<String, Any?>
        val funds = fundsMap?.let { f ->
            val cfgMap = f["config"] as? Map<String, Any?>
            val cfg = if (cfgMap != null) {
                FundConfig(
                    fundTitle = cfgMap["fundTitle"] as? String ?: "GEB 22nd Batch Fund",
                    semesterLabel = cfgMap["semesterLabel"] as? String ?: "",
                    totalBatchTarget = (cfgMap["totalBatchTarget"] as? Number)?.toLong() ?: 0L,
                    targetPerStudent = (cfgMap["targetPerStudent"] as? Number)?.toLong() ?: 0L,
                    bkashNumber = cfgMap["bkashNumber"] as? String ?: "01585530833",
                    bkashType = cfgMap["bkashType"] as? String ?: "Personal",
                    nagadNumber = cfgMap["nagadNumber"] as? String ?: "01585530833",
                    nagadType = cfgMap["nagadType"] as? String ?: "Personal",
                    paymentNote = cfgMap["paymentNote"] as? String ?: ""
                )
            } else FundConfig()

            val contribs = (f["contributions"] as? List<*>)?.mapNotNull { cItem ->
                val m = cItem as? Map<String, Any?> ?: return@mapNotNull null
                FundContribution(
                    id = m["id"] as? String ?: "",
                    regNo = m["regNo"] as? String ?: "",
                    studentName = m["studentName"] as? String ?: "",
                    amount = (m["amount"] as? Number)?.toLong() ?: 0L,
                    method = m["method"] as? String ?: "bKash",
                    paidDate = m["paidDate"] as? String ?: "",
                    trxId = m["trxId"] as? String ?: "",
                    note = m["note"] as? String ?: ""
                )
            } ?: emptyList()

            val expenses = (f["expenses"] as? List<*>)?.mapNotNull { eItem ->
                val m = eItem as? Map<String, Any?> ?: return@mapNotNull null
                FundExpense(
                    id = m["id"] as? String ?: "",
                    title = m["title"] as? String ?: "",
                    category = m["category"] as? String ?: "অন্যান্য",
                    amount = (m["amount"] as? Number)?.toLong() ?: 0L,
                    spentDate = m["spentDate"] as? String ?: "",
                    spentBy = m["spentBy"] as? String ?: "",
                    note = m["note"] as? String ?: "",
                    receiptUrl = m["receiptUrl"] as? String ?: ""
                )
            } ?: emptyList()

            FundsData(config = cfg, contributions = contribs, expenses = expenses)
        }

        val releaseMap = data["appRelease"] as? Map<String, Any?>
        val appRelease = releaseMap?.let { r ->
            AppReleaseInfo(
                latestVersionCode = (r["latestVersionCode"] as? Number)?.toLong() ?: 1L,
                latestVersionName = r["latestVersionName"] as? String ?: "1.0",
                releaseNotes = r["releaseNotes"] as? String ?: "",
                downloadUrl = r["downloadUrl"] as? String
                    ?: "https://github.com/sdshantodas1010-spec/app/releases/download/v1.0-latest/GENESIS-22.apk",
                mandatory = r["mandatory"] as? Boolean ?: false,
                source = r["source"] as? String ?: "cloud"
            )
        }

        return HubPublicLiveState(
            notices = notices,
            routine = routine,
            busNotice = busNotice,
            funds = funds,
            appRelease = appRelease
        )
    }
}
