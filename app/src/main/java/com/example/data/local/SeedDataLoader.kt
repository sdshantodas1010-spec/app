package com.example.data.local

import android.content.Context
import com.example.data.model.BusNoticeBanner
import com.example.data.model.CommunityLink
import com.example.data.model.CourseDetail
import com.example.data.model.CourseSummary
import com.example.data.model.CourseTopicContent
import com.example.data.model.ExamPaper
import com.example.data.model.FundConfig
import com.example.data.model.FundContribution
import com.example.data.model.FundExpense
import com.example.data.model.FundsData
import com.example.data.model.HubSeedData
import com.example.data.model.LibraryResource
import com.example.data.model.NoticeItem
import com.example.data.model.ProgramInfo
import com.example.data.model.QuizQuestion
import com.example.data.model.RoutineData
import com.example.data.model.RoutineSlot
import com.example.data.model.SemesterCurriculum
import org.json.JSONArray
import org.json.JSONObject

object SeedDataLoader {
    fun load(context: Context): HubSeedData {
        return try {
            val raw = context.assets.open("data.json").bufferedReader().use { it.readText() }
            val root = JSONObject(raw)
            HubSeedData(
                curriculum = parseCurriculum(root.optJSONArray("curriculum")),
                details = parseDetails(root.optJSONObject("details")),
                program = parseProgram(root.optJSONObject("program")),
                notices = parseNotices(root.optJSONArray("notices")),
                routine = parseRoutine(root.optJSONObject("routine")),
                resources = parseResources(root.optJSONArray("resources")),
                quiz = parseQuiz(root.optJSONArray("quiz")),
                papers = parsePapers(root.optJSONArray("papers")),
                communityLinks = parseCommunityLinks(root.opt("communityLinks")),
                funds = parseFunds(root.optJSONObject("funds")),
                busNotice = parseBusNotice(root.optJSONObject("busNotice"))
            )
        } catch (_: Exception) {
            HubSeedData()
        }
    }

    private fun parseCurriculum(arr: JSONArray?): List<SemesterCurriculum> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val cArr = o.optJSONArray("courses")
                val courses = buildList {
                    if (cArr != null) {
                        for (j in 0 until cArr.length()) {
                            val c = cArr.optJSONObject(j) ?: continue
                            add(
                                CourseSummary(
                                    code = c.optString("code"),
                                    title = c.optString("title"),
                                    cat = c.optString("cat", "Core"),
                                    th = c.optDouble("th", 0.0),
                                    lab = c.optDouble("lab", 0.0),
                                    cr = c.optDouble("cr", 0.0),
                                    id = c.optString("id")
                                )
                            )
                        }
                    }
                }
                add(
                    SemesterCurriculum(
                        y = o.optInt("y", 1),
                        s = o.optInt("s", 1),
                        name = o.optString("name"),
                        courses = courses
                    )
                )
            }
        }
    }

    private fun parseDetails(obj: JSONObject?): Map<String, CourseDetail> {
        if (obj == null) return emptyMap()
        val out = linkedMapOf<String, CourseDetail>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val d = obj.optJSONObject(k) ?: continue
            val contentsArr = d.optJSONArray("contents")
            val contents = buildList {
                if (contentsArr != null) {
                    for (i in 0 until contentsArr.length()) {
                        val c = contentsArr.optJSONObject(i) ?: continue
                        add(CourseTopicContent(h = c.optString("h"), t = c.optString("t")))
                    }
                }
            }
            out[k] = CourseDetail(
                rationale = d.optString("rationale"),
                objectives = d.optJSONArray("objectives").toStringList(),
                contents = contents,
                cos = d.optJSONArray("cos").toStringList(),
                refs = d.optJSONArray("refs").toStringList()
            )
        }
        return out
    }

    private fun parseProgram(obj: JSONObject?): ProgramInfo {
        if (obj == null) return ProgramInfo()
        val rulesArr = obj.optJSONArray("rules")
        val rules = buildList {
            if (rulesArr != null) {
                for (i in 0 until rulesArr.length()) {
                    val row = rulesArr.optJSONArray(i) ?: continue
                    add(row.toStringList())
                }
            }
        }
        val posArr = obj.optJSONArray("pos")
        val pos = buildList {
            if (posArr != null) {
                for (i in 0 until posArr.length()) {
                    val row = posArr.optJSONArray(i)
                    if (row != null) add(row.toStringList())
                    else {
                        val s = posArr.optString(i)
                        if (s.isNotBlank()) add(listOf(s))
                    }
                }
            }
        }
        val creditsObj = obj.optJSONObject("credits")
        val credits = linkedMapOf<String, Double>()
        if (creditsObj != null) {
            val keys = creditsObj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                credits[k] = creditsObj.optDouble(k, 0.0)
            }
        }
        return ProgramInfo(
            degree = obj.optString("degree"),
            est = obj.optInt("est", 2004),
            vision = obj.optString("vision"),
            mission = obj.optJSONArray("mission").toStringList(),
            areas = obj.optJSONArray("areas").toStringList(),
            rules = rules,
            credits = credits,
            peos = obj.optJSONArray("peos").toStringList(),
            pos = pos
        )
    }

    private fun parseNotices(arr: JSONArray?): List<NoticeItem> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    NoticeItem(
                        id = o.optString("id", "n_$i"),
                        title = o.optString("title"),
                        text = o.optString("text"),
                        cat = o.optString("cat", "সাধারণ"),
                        date = o.optString("date"),
                        until = o.optString("until"),
                        pinned = o.optBoolean("pinned", false)
                    )
                )
            }
        }
    }

    private fun parseRoutine(obj: JSONObject?): RoutineData {
        if (obj == null) return RoutineData()
        val slotsArr = obj.optJSONArray("slots")
        val slots = buildList {
            if (slotsArr != null) {
                for (i in 0 until slotsArr.length()) {
                    val row = slotsArr.optJSONArray(i)
                    if (row != null && row.length() >= 5) {
                        add(
                            RoutineSlot(
                                day = row.optInt(0, 0),
                                start = row.optString(1),
                                end = row.optString(2),
                                courseCode = row.optString(3),
                                kind = row.optString(4, "T"),
                                room = if (row.length() > 5) row.optString(5) else ""
                            )
                        )
                    } else {
                        val slotObj = slotsArr.optJSONObject(i)
                        if (slotObj != null) {
                            add(
                                RoutineSlot(
                                    day = slotObj.optInt("day", 0),
                                    start = slotObj.optString("start"),
                                    end = slotObj.optString("end"),
                                    courseCode = slotObj.optString("courseCode"),
                                    kind = slotObj.optString("kind", "T"),
                                    room = slotObj.optString("room")
                                )
                            )
                        }
                    }
                }
            }
        }
        return RoutineData(
            period = obj.optString("period"),
            title = obj.optString("title"),
            note = obj.optString("note"),
            slots = slots
        )
    }

    private fun parseResources(arr: JSONArray?): List<LibraryResource> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    LibraryResource(
                        id = o.optString("id", "res_$i"),
                        course = o.optString("course"),
                        cat = o.optString("cat", "Lecture"),
                        title = o.optString("title"),
                        desc = o.optString("desc"),
                        url = o.optString("url"),
                        addedBy = o.optString("addedBy"),
                        date = o.optString("date")
                    )
                )
            }
        }
    }

    private fun parseQuiz(arr: JSONArray?): List<QuizQuestion> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    QuizQuestion(
                        id = o.optString("id", "q_$i"),
                        course = o.optString("course"),
                        type = o.optString("type", "mcq"),
                        q = o.optString("q"),
                        options = o.optJSONArray("options").toStringList(),
                        ans = o.optInt("ans", 0),
                        accept = o.optJSONArray("accept").toStringList(),
                        hint = o.optString("hint"),
                        marks = o.optInt("marks", 1)
                    )
                )
            }
        }
    }

    private fun parsePapers(arr: JSONArray?): List<ExamPaper> {
        if (arr == null) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                add(
                    ExamPaper(
                        id = o.optString("id", "p_$i"),
                        course = o.optString("course"),
                        title = o.optString("title"),
                        term = o.optString("term"),
                        mins = o.optInt("mins", 30),
                        questionIds = o.optJSONArray("questionIds").toStringList()
                    )
                )
            }
        }
    }

    private fun parseCommunityLinks(raw: Any?): List<CommunityLink> {
        val list = mutableListOf<CommunityLink>()
        when (raw) {
            is JSONArray -> {
                for (i in 0 until raw.length()) {
                    raw.optJSONObject(i)?.toCommunityLink()?.let(list::add)
                }
            }
            is JSONObject -> {
                val keys = raw.keys()
                while (keys.hasNext()) {
                    raw.optJSONObject(keys.next())?.toCommunityLink()?.let(list::add)
                }
            }
        }
        return list.sortedBy { it.sortOrder }
    }

    private fun JSONObject.toCommunityLink(): CommunityLink = CommunityLink(
        id = optString("id"),
        section = optString("section", "groups"),
        title = optString("title"),
        description = optString("description"),
        url = optString("url"),
        buttonLabel = optString("buttonLabel"),
        sortOrder = optInt("sortOrder", 0)
    )

    private fun parseFunds(obj: JSONObject?): FundsData {
        if (obj == null) return FundsData()
        val cfgObj = obj.optJSONObject("config")
        val cfg = if (cfgObj != null) {
            FundConfig(
                fundTitle = cfgObj.optString("fundTitle", "GEB 22nd Batch Fund"),
                semesterLabel = cfgObj.optString("semesterLabel"),
                totalBatchTarget = cfgObj.optLong("totalBatchTarget", 0L),
                targetPerStudent = cfgObj.optLong("targetPerStudent", 0L),
                bkashNumber = cfgObj.optString("bkashNumber", "01585530833"),
                bkashType = cfgObj.optString("bkashType", "Personal"),
                bkashQrUrl = cfgObj.optString("bkashQrUrl"),
                nagadNumber = cfgObj.optString("nagadNumber", "01585530833"),
                nagadType = cfgObj.optString("nagadType", "Personal"),
                nagadQrUrl = cfgObj.optString("nagadQrUrl"),
                paymentNote = cfgObj.optString("paymentNote")
            )
        } else FundConfig()

        val contribsArr = obj.optJSONArray("contributions")
        val contribs = buildList {
            if (contribsArr != null) {
                for (i in 0 until contribsArr.length()) {
                    val o = contribsArr.optJSONObject(i) ?: continue
                    add(
                        FundContribution(
                            id = o.optString("id"),
                            regNo = o.optString("regNo"),
                            studentName = o.optString("studentName"),
                            amount = o.optLong("amount", 0L),
                            method = o.optString("method", "bKash"),
                            paidDate = o.optString("paidDate"),
                            trxId = o.optString("trxId"),
                            note = o.optString("note")
                        )
                    )
                }
            }
        }
        val expArr = obj.optJSONArray("expenses")
        val expenses = buildList {
            if (expArr != null) {
                for (i in 0 until expArr.length()) {
                    val o = expArr.optJSONObject(i) ?: continue
                    add(
                        FundExpense(
                            id = o.optString("id"),
                            title = o.optString("title"),
                            category = o.optString("category", "অন্যান্য"),
                            amount = o.optLong("amount", 0L),
                            spentDate = o.optString("spentDate"),
                            spentBy = o.optString("spentBy"),
                            note = o.optString("note"),
                            receiptUrl = o.optString("receiptUrl")
                        )
                    )
                }
            }
        }
        return FundsData(config = cfg, contributions = contribs, expenses = expenses)
    }

    private fun parseBusNotice(obj: JSONObject?): BusNoticeBanner? {
        if (obj == null) return null
        return BusNoticeBanner(
            active = obj.optBoolean("active", false),
            bannerTitle = obj.optString("bannerTitle"),
            bannerBody = obj.optString("bannerBody"),
            updatedAt = obj.optString("updatedAt")
        )
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null) return emptyList()
        return buildList {
            for (i in 0 until length()) {
                add(optString(i))
            }
        }
    }
}
