package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.BusTrip
import com.example.data.model.CoverMakerState
import com.example.data.model.RoutineSlot
import com.example.data.static.StaticDatasets
import java.io.File
import java.io.FileOutputStream

object ExportUtils {

    private fun cacheExportsDir(context: Context): File {
        val dir = File(context.cacheDir, "exports")
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun shareText(context: Context, title: String, body: String) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, title)
            putExtra(Intent.EXTRA_TEXT, body)
        }
        context.startActivity(Intent.createChooser(intent, title))
    }

    fun openExternalUrl(context: Context, url: String) {
        val clean = url.trim()
        if (clean.isBlank()) return
        try {
            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(clean))
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "No app available to open link", Toast.LENGTH_SHORT).show()
        }
    }

    fun shareIcsSchedule(context: Context, slots: List<RoutineSlot>, courseTitles: Map<String, String>) {
        val dayCodes = listOf("SU", "MO", "TU", "WE", "TH")
        val sb = StringBuilder()
        sb.appendLine("BEGIN:VCALENDAR")
        sb.appendLine("VERSION:2.0")
        sb.appendLine("PRODID:-//GENESIS 22//GEB SUST//EN")
        slots.forEachIndexed { idx, slot ->
            val dayCode = dayCodes.getOrElse(slot.day) { "SU" }
            val startClean = slot.start.replace(":", "") + "00"
            val endClean = slot.end.replace(":", "") + "00"
            // Start date aligned to Nov 2026 week (Sunday 2026-11-01 + slot.day)
            val dayOfMonth = (1 + slot.day).toString().padStart(2, '0')
            val title = courseTitles[slot.courseCode] ?: slot.courseCode
            sb.appendLine("BEGIN:VEVENT")
            sb.appendLine("UID:geb22-$idx@sust.edu")
            sb.appendLine("DTSTART;TZID=Asia/Dhaka:202611${dayOfMonth}T$startClean")
            sb.appendLine("DTEND;TZID=Asia/Dhaka:202611${dayOfMonth}T$endClean")
            sb.appendLine("RRULE:FREQ=WEEKLY;BYDAY=$dayCode")
            sb.appendLine("SUMMARY:${slot.courseCode} - $title (${if (slot.kind == "L") "Lab" else "Theory"})")
            if (slot.room.isNotBlank()) sb.appendLine("LOCATION:${slot.room}")
            sb.appendLine("END:VEVENT")
        }
        sb.appendLine("END:VCALENDAR")

        val file = File(cacheExportsDir(context), "geb_class_routine.ics")
        file.writeText(sb.toString())
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/calendar"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Export Routine (.ics)"))
    }

    fun shareBitmapPng(context: Context, bitmap: Bitmap, filename: String, chooserTitle: String) {
        val file = File(cacheExportsDir(context), filename)
        FileOutputStream(file).use { out ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, chooserTitle))
    }

    fun exportAndShareBusSchedulePng(context: Context, trips: List<BusTrip>, homeStop: String) {
        val w = 1080
        val h = 1520
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(Color.parseColor("#F8FAFC"))

        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B2F2D") }
        canvas.drawRect(0f, 0f, w.toFloat(), 210f, headerPaint)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 46f
            typeface = Typeface.DEFAULT_BOLD
        }
        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#99F6E4")
            textSize = 26f
        }
        canvas.drawText("SUST Student Bus Schedule", 52f, 92f, titlePaint)
        canvas.drawText(
            if (homeStop.isNotBlank()) "GENESIS 22 · Stop: $homeStop" else "GENESIS 22 · GEB SUST",
            52f,
            148f,
            subPaint
        )

        val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CBD5E1")
            style = Paint.Style.STROKE
            strokeWidth = 2f
        }
        val timePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F766E")
            textSize = 32f
            typeface = Typeface.DEFAULT_BOLD
        }
        val routePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#0F172A")
            textSize = 24f
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 20f
        }

        var y = 246f
        for (trip in trips.take(10)) {
            val rect = RectF(44f, y, (w - 44).toFloat(), y + 114f)
            canvas.drawRoundRect(rect, 18f, 18f, cardPaint)
            canvas.drawRoundRect(rect, 18f, 18f, borderPaint)
            canvas.drawText(trip.timeLabel, 68f, y + 44f, timePaint)
            val dirLabel = if (trip.dir == "to-campus") "To Campus" else "From Campus"
            canvas.drawText("$dirLabel · ${trip.bus}", 245f, y + 42f, metaPaint)
            val routeText = trip.stops.joinToString(" → ") { s -> StaticDatasets.BUS_STOPS[s]?.en ?: s }
            canvas.drawText(
                if (routeText.length > 68) routeText.take(65) + "…" else routeText,
                68f,
                y + 88f,
                routePaint
            )
            y += 126f
        }
        shareBitmapPng(context, bmp, "sust_bus_schedule.png", "Share SUST Bus Schedule")
    }

    fun exportAndShareCoverPdf(
        context: Context,
        state: CoverMakerState,
        crestBitmap: Bitmap?,
        primaryColorInt: Int,
        secondaryColorInt: Int,
        accentWarmInt: Int,
        pageBgInt: Int,
        cardBgInt: Int,
        isDarkCard: Boolean
    ) {
        // A4 at 72 DPI: 595 x 842 points
        val pdf = PdfDocument()
        val pageInfo = PdfDocument.PageInfo.Builder(595, 842, 1).create()
        val page = pdf.startPage(pageInfo)
        val c = page.canvas

        c.drawColor(pageBgInt)

        val shiftX = if (state.bindingShift) 28f else 0f
        val left = 42f + shiftX
        val right = 595f - 42f
        val centerX = (left + right) / 2f

        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColorInt
            style = Paint.Style.STROKE
            strokeWidth = 2.2f
        }
        c.drawRoundRect(RectF(24f + shiftX, 24f, 571f, 818f), 12f, 12f, borderPaint)
        borderPaint.strokeWidth = 0.8f
        borderPaint.color = accentWarmInt
        c.drawRoundRect(RectF(30f + shiftX, 30f, 565f, 812f), 8f, 8f, borderPaint)

        // Header banner for certain designs
        if (state.designId == "emerald-crest-banner" || state.designId == "molecular-hexagon-lab") {
            val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = primaryColorInt }
            c.drawRect(30f + shiftX, 30f, 565f, 145f, fill)
        }

        val headerTextColor = if (state.designId == "emerald-crest-banner" || state.designId == "molecular-hexagon-lab") Color.WHITE else primaryColorInt
        val uniPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = headerTextColor
            textAlign = Paint.Align.CENTER
            textSize = 18.5f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        val deptPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = if (headerTextColor == Color.WHITE) Color.parseColor("#E2E8F0") else secondaryColorInt
            textAlign = Paint.Align.CENTER
            textSize = 14f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }

        c.drawText(state.universityName.ifBlank { "Shahjalal University of Science and Technology" }, centerX, 76f, uniPaint)
        val deptLine = if (state.department.startsWith("Department of", ignoreCase = true)) state.department else "Department of ${state.department}"
        c.drawText(deptLine, centerX, 102f, deptPaint)
        deptPaint.textSize = 11.5f
        c.drawText("Session: ${state.session} · ${state.semester}", centerX, 124f, deptPaint)

        var y = 175f
        if (crestBitmap != null) {
            val crestSize = 76
            val dst = RectF(centerX - crestSize / 2f, y, centerX + crestSize / 2f, y + crestSize)
            c.drawBitmap(crestBitmap, null, dst, null)
            y += crestSize + 24f
        }

        val typePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColorInt
            textAlign = Paint.Align.CENTER
            textSize = 27f
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
        }
        c.drawText(state.coverType.uppercase(), centerX, y, typePaint)
        y += 14f
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentWarmInt
            strokeWidth = 2f
        }
        c.drawLine(centerX - 95f, y, centerX + 95f, y, linePaint)
        y += 30f

        // Course & Topic Box
        val boxRect = RectF(left, y, right, y + 170f)
        val boxFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardBgInt }
        val boxBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = secondaryColorInt
            style = Paint.Style.STROKE
            strokeWidth = 1.4f
        }
        c.drawRoundRect(boxRect, 12f, 12f, boxFill)
        c.drawRoundRect(boxRect, 12f, 12f, boxBorder)

        val cardTextColor = if (isDarkCard) Color.WHITE else Color.parseColor("#0F172A")
        val cardSubColor = if (isDarkCard) Color.parseColor("#CBD5E1") else secondaryColorInt

        val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardSubColor
            textAlign = Paint.Align.CENTER
            textSize = 14f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        c.drawText(state.courseCode, centerX, y + 32f, codePaint)

        val coursePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardTextColor
            textAlign = Paint.Align.CENTER
            textSize = 17.5f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        c.drawText(state.courseName.take(48), centerX, y + 60f, coursePaint)

        val topicLabel = if (state.coverType == "Assignment") "Topic: ${state.assignmentName}" else "Experiment ${state.experimentNo}: ${state.experimentName}"
        val topicPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardTextColor
            textAlign = Paint.Align.CENTER
            textSize = 13.5f
        }
        c.drawText(topicLabel.take(58), centerX, y + 102f, topicPaint)

        val datesText = if (state.coverType == "Assignment") {
            "Assigned: ${state.assignmentDate.ifBlank { "—" }}   |   Submitted: ${state.assignmentSubmissionDate.ifBlank { "—" }}"
        } else {
            "Performed: ${state.experimentDate.ifBlank { "—" }}   |   Submitted: ${state.reportSubmissionDate.ifBlank { "—" }}"
        }
        val datePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardSubColor
            textAlign = Paint.Align.CENTER
            textSize = 11.5f
        }
        c.drawText(datesText, centerX, y + 138f, datePaint)

        // Submitted To & Submitted By columns
        val colY = 585f
        val midX = centerX
        val colPaintTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = primaryColorInt
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
        }
        val colPaintBody = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#1E293B")
            textSize = 12f
        }
        val colPaintMuted = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#475569")
            textSize = 11f
        }

        // Left: Submitted To
        c.drawText("SUBMITTED TO", left + 8f, colY, colPaintTitle)
        c.drawText(state.teacherName.ifBlank { "Course Instructor" }, left + 8f, colY + 24f, colPaintBody)
        c.drawText(state.teacherDesignation, left + 8f, colY + 42f, colPaintMuted)
        c.drawText(state.teacherDepartment.take(36), left + 8f, colY + 58f, colPaintMuted)
        if (state.hasCoTeacher && state.coTeacherName.isNotBlank()) {
            c.drawText("& ${state.coTeacherName}", left + 8f, colY + 84f, colPaintBody)
            c.drawText(state.coTeacherDesignation, left + 8f, colY + 100f, colPaintMuted)
        }

        // Right: Submitted By
        c.drawText("SUBMITTED BY", midX + 16f, colY, colPaintTitle)
        c.drawText(state.studentName.ifBlank { "Student Name" }, midX + 16f, colY + 24f, colPaintBody)
        c.drawText("Reg. No: ${state.registrationNo.ifBlank { "—" }}", midX + 16f, colY + 42f, colPaintMuted)
        c.drawText("Group: ${state.group.ifBlank { "No" }}", midX + 16f, colY + 58f, colPaintMuted)
        c.drawText("Session: ${state.studentSession}", midX + 16f, colY + 74f, colPaintMuted)

        pdf.finishPage(page)

        val safeCode = state.courseCode.replace(Regex("[^a-zA-Z0-9]+"), "").ifBlank { "GENESIS" }
        val file = File(cacheExportsDir(context), "${safeCode}_Cover.pdf")
        FileOutputStream(file).use { pdf.writeTo(it) }
        pdf.close()

        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share Cover Page PDF"))
    }
}
