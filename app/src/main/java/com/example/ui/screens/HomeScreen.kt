package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.EventAvailable
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.static.StaticDatasets
import com.example.ui.navigation.AcademicTab
import com.example.ui.navigation.AppRoute
import com.example.ui.state.MainUiState
import com.example.ui.state.t
import com.example.ui.state.toBengaliDigits
import com.example.ui.theme.GenesisThemeTokens
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlin.math.sin

private data class WorkspaceShortcut(
    val icon: ImageVector,
    val en: String,
    val bn: String,
    val subEn: String,
    val subBn: String,
    val route: AppRoute
)

@Composable
fun HomeScreen(
    uiState: MainUiState,
    onNavigate: (AppRoute) -> Unit,
    onOpenUpdateDialog: () -> Unit = {}
) {
    val ext = GenesisThemeTokens.extended
    val cal = remember(uiState.nowMillis) {
        Calendar.getInstance().apply { timeInMillis = uiState.nowMillis }
    }
    val dayIdx = cal.get(Calendar.DAY_OF_WEEK) - 1 // 0=Sun..4=Thu, 5=Fri, 6=Sat
    val nowMins = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
    val todayIso = remember(uiState.nowMillis) {
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(cal.time)
    }

    val courseTitles = remember(uiState.seed.curriculum) {
        uiState.seed.curriculum.flatMap { it.courses }.associate { it.code to it.title }
    }

    // Live Class Status
    val todayClasses = remember(uiState.routine.slots, dayIdx) {
        uiState.routine.slots
            .filter { it.day == dayIdx }
            .sortedBy { parseHm(it.start) }
    }
    val liveClass = todayClasses.firstOrNull { nowMins in parseHm(it.start) until parseHm(it.end) }
    val nextClass = todayClasses.firstOrNull { parseHm(it.start) > nowMins }

    // Next Bus from home stop or Campus
    val homeStop = uiState.prefs.homeBusStop
    val nextToCampus = remember(nowMins, homeStop) {
        StaticDatasets.BUS_TRIPS.filter { trip ->
            trip.dir == "to-campus" && (homeStop.isBlank() || trip.etas.any { it.stop == homeStop })
        }.mapNotNull { trip ->
            val eta = if (homeStop.isBlank()) trip.minsFromMidnight
            else trip.etas.firstOrNull { it.stop == homeStop }?.minsFromMidnight ?: return@mapNotNull null
            if (eta >= nowMins) trip to eta else null
        }.minByOrNull { it.second }
    }
    val nextFromCampus = remember(nowMins, homeStop) {
        StaticDatasets.BUS_TRIPS.filter { trip ->
            trip.dir == "from-campus" && (homeStop.isBlank() || trip.etas.any { it.stop == homeStop })
        }.mapNotNull { trip ->
            if (trip.minsFromMidnight >= nowMins) trip to trip.minsFromMidnight else null
        }.minByOrNull { it.second }
    }

    val pendingTasks = uiState.prefs.planner.tasks.count { !it.done }
    val upcomingExams = uiState.prefs.planner.exams.filter { it.date >= todayIso }
    val latestNotice = uiState.notices.firstOrNull()
    val upcomingHolidays = remember(todayIso) {
        StaticDatasets.CALENDAR_EVENTS.filter { it.endIso >= todayIso }.take(4)
    }

    val shortcuts = remember {
        listOf(
            WorkspaceShortcut(Icons.Outlined.School, "Syllabus", "সিলেবাস", "1-1 to 4-2 OBE", "৮ সেমিস্টার", AppRoute.Academic(AcademicTab.SYLLABUS.key)),
            WorkspaceShortcut(Icons.Outlined.Schedule, "Routine", "রুটিন", "Live class board", "লাইভ ক্লাস বোর্ড", AppRoute.Schedule),
            WorkspaceShortcut(Icons.Outlined.DirectionsBus, "SUST Bus", "বাস সময়সূচি", "22 stops & ETAs", "২২ স্টপ ও সময়", AppRoute.Bus),
            WorkspaceShortcut(Icons.Outlined.EventAvailable, "Planner", "স্টাডি প্ল্যানার", "Timer & 75% calc", "টাইমার ও উপস্থিতি", AppRoute.Academic(AcademicTab.PLANNER.key)),
            WorkspaceShortcut(Icons.Outlined.Description, "Cover Maker", "কভার পেজ", "10 A4 PDF styles", "১০টি A4 ডিজাইন", AppRoute.CoverMaker),
            WorkspaceShortcut(Icons.Outlined.Badge, "DNA Card", "ডিএনএ কার্ড", "Sequence + QR ID", "জিনোম আইডি ও QR", AppRoute.DnaCard),
            WorkspaceShortcut(Icons.Outlined.AccountBalanceWallet, "Funds", "ব্যাচ ফান্ড", "Collection & ledger", "হিসাব ও রসিদ", AppRoute.Funds),
            WorkspaceShortcut(Icons.Outlined.Groups, "Faculty", "শিক্ষকবৃন্দ", "24 teachers & staff", "২৪ শিক্ষক ও উপদেষ্টা", AppRoute.Teachers),
            GlobalShortcutOrNull()
        ).filterNotNull()
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // App Update Banner if newer release detected
            if (uiState.appUpdate.updateAvailable) {
                item {
                    HomeUpdateBanner(
                        uiState = uiState,
                        onOpenDialog = onOpenUpdateDialog
                    )
                }
            }

            // Auto-created Student Profile Welcome Strip
            item {
                val prof = uiState.effectiveProfile
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppRoute.Profile) }
                        .testTag("home_profile_strip")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StudentAvatar(
                            photoUrl = prof.photoUrl,
                            displayName = prof.displayName,
                            size = 44.dp
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = prof.displayName,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (prof.regNo.isNotBlank()) {
                                    "Reg: ${prof.regNo} · ${prof.bloodGroup.ifBlank { prof.batch }}"
                                } else {
                                    uiState.t(
                                        "Profile active via Google · Tap to add roll & blood group",
                                        "প্রোফাইল তৈরি হয়েছে · রোল ও তথ্য যোগ করতে ট্যাপ করুন"
                                    )
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(Modifier.width(8.dp))
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = uiState.t("Profile", "প্রোফাইল"),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Bus Alert if active
            val busBanner = uiState.busNotice
            if (busBanner != null && busBanner.active && busBanner.bannerTitle.isNotBlank()) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onNavigate(AppRoute.Bus) }
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Outlined.WarningAmber,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onTertiaryContainer
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = busBanner.bannerTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                if (busBanner.bannerBody.isNotBlank()) {
                                    Text(
                                        text = busBanner.bannerBody,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onTertiaryContainer
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hero Banner Card
            item {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
                ) {
                    Box(modifier = Modifier.fillMaxWidth()) {
                        Image(
                            painter = painterResource(R.drawable.img_hero_banner),
                            contentDescription = stringResource(R.string.cd_hero_banner),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp),
                            contentScale = ContentScale.Crop
                        )
                        // Dark teal gradient scrim for legible contrast
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            ext.heroStart.copy(alpha = 0.45f),
                                            ext.heroStart.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        // Subtle DNA double helix decorative strand on right edge
                        Canvas(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(230.dp)
                        ) {
                            val startX = size.width * 0.82f
                            val steps = 16
                            for (i in 0 until steps) {
                                val tNorm = i / steps.toFloat()
                                val y = 24f + tNorm * (size.height - 48f)
                                val offset = sin(tNorm * 6.28f * 1.5f) * 20f
                                drawCircle(
                                    color = ext.baseA.copy(alpha = 0.25f),
                                    radius = 3.5f,
                                    center = Offset(startX + offset, y)
                                )
                                drawCircle(
                                    color = ext.baseG.copy(alpha = 0.25f),
                                    radius = 3.5f,
                                    center = Offset(startX - offset, y)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.10f),
                                    start = Offset(startX + offset, y),
                                    end = Offset(startX - offset, y),
                                    strokeWidth = 1.5f
                                )
                            }
                        }
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp)
                                .align(Alignment.BottomStart)
                        ) {
                            Surface(
                                color = Color.White.copy(alpha = 0.16f),
                                shape = RoundedCornerShape(50)
                            ) {
                                Text(
                                    text = uiState.t("SUST 36th · GEB 22nd Batch", "শাবিপ্রবি ৩৬তম · জিইবি ২২তম ব্যাচ"),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(
                                text = uiState.t(
                                    "GENESIS 22 Student Hub",
                                    "জেনেসিস ২২ স্টুডেন্ট হাব"
                                ),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = uiState.t(
                                    "Department of Genetic Engineering & Biotechnology",
                                    "জেনেটিক ইঞ্জিনিয়ারিং অ্যান্ড বায়োটেকনোলজি বিভাগ"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                            Spacer(Modifier.height(14.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onNavigate(AppRoute.Academic(AcademicTab.SYLLABUS.key)) },
                                    modifier = Modifier.testTag("hero_syllabus_btn")
                                ) {
                                    Text(uiState.t("Syllabus", "সিলেবাস"))
                                }
                                FilledTonalButton(
                                    onClick = { onNavigate(AppRoute.Bus) },
                                    modifier = Modifier.testTag("hero_bus_btn")
                                ) {
                                    Text(uiState.t("Live Bus", "লাইভ বাস"))
                                }
                            }
                        }
                    }
                }
            }

            // Today at a glance Bento Grid
            item {
                Text(
                    text = uiState.t("Today at a glance", "আজকের সারসংক্ষেপ"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Next / Live Class Card
                        ElevatedCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(AppRoute.Schedule) }
                                .testTag("home_class_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = when {
                                            liveClass != null -> uiState.t("LIVE NOW", "চলমান ক্লাস")
                                            nextClass != null -> uiState.t("NEXT CLASS", "পরবর্তী ক্লাস")
                                            else -> uiState.t("TODAY'S CLASS", "আজকের ক্লাস")
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.primary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                val shown = liveClass ?: nextClass
                                if (shown != null) {
                                    Text(
                                        text = shown.courseCode,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = courseTitles[shown.courseCode].orEmpty(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    val diff = if (liveClass != null) parseHm(liveClass.end) - nowMins else parseHm(shown.start) - nowMins
                                    val timeInfo = if (liveClass != null) {
                                        uiState.t("${diff}m left · ${shown.start}–${shown.end}", "${toBengaliDigits(diff.toString())}মি বাকি")
                                    } else {
                                        uiState.t("In ${formatDuration(diff)} · ${shown.start}", "${shown.start}-এ শুরু")
                                    }
                                    Text(
                                        text = timeInfo,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                } else {
                                    Text(
                                        text = if (dayIdx == 5 || dayIdx == 6) {
                                            uiState.t("Weekend", "সাপ্তাহিক ছুটি")
                                        } else {
                                            uiState.t("All classes done", "আজকের ক্লাস শেষ")
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = uiState.t("Tap for weekly routine", "সাপ্তাহিক রুটিন দেখুন"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        // Next Bus Card
                        ElevatedCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(AppRoute.Bus) }
                                .testTag("home_bus_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.DirectionsBus,
                                        contentDescription = null,
                                        tint = ext.accentCyan,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = uiState.t("NEXT SUST BUS", "পরবর্তী বাস"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.accentCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                val busPick = nextToCampus ?: nextFromCampus
                                if (busPick != null) {
                                    val (trip, etaMins) = busPick
                                    val wait = (etaMins - nowMins).coerceAtLeast(0)
                                    Text(
                                        text = formatHm12(etaMins),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (trip.dir == "to-campus") {
                                            uiState.t(
                                                "To Campus (${homeStop.ifBlank { "City" }})",
                                                "ক্যাম্পাসমুখী (${homeStop.ifBlank { "শহর" }})"
                                            )
                                        } else {
                                            uiState.t("From Campus", "ক্যাম্পাস থেকে")
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = uiState.t("In ${formatDuration(wait)}", "${toBengaliDigits(wait.toString())} মিনিট পর"),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ext.accentCyan
                                    )
                                } else {
                                    Text(
                                        text = uiState.t("No trips left today", "আজ আর ট্রিপ নেই"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = uiState.t("First bus 8:25 AM", "প্রথম বাস সকাল ৮:২৫"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Exams & Tasks Card
                        ElevatedCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(AppRoute.Academic(AcademicTab.PLANNER.key)) }
                                .testTag("home_planner_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.EventAvailable,
                                        contentDescription = null,
                                        tint = ext.accentViolet,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = uiState.t("EXAMS & TASKS", "পরীক্ষা ও কাজ"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.accentViolet,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = uiState.t(
                                        "$pendingTasks pending tasks",
                                        "${toBengaliDigits(pendingTasks.toString())}টি বাকি কাজ"
                                    ),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = upcomingExams.firstOrNull()?.let {
                                        "${it.course} · ${it.date}"
                                    } ?: uiState.t("No upcoming exams logged", "কোনো পরীক্ষা যোগ করা নেই"),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        // Latest Notice Card
                        ElevatedCard(
                            modifier = Modifier
                                .weight(1f)
                                .clickable { onNavigate(AppRoute.Board) }
                                .testTag("home_notice_card")
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.Campaign,
                                        contentDescription = null,
                                        tint = ext.accentSignal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = uiState.t("LATEST NOTICE", "সর্বশেষ নোটিশ"),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ext.accentSignal,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(Modifier.height(8.dp))
                                if (latestNotice != null) {
                                    Text(
                                        text = latestNotice.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = latestNotice.text,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                } else {
                                    Text(
                                        text = uiState.t("Board clear", "কোনো জরুরি নোটিশ নেই"),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = uiState.t("Tap to view board", "নোটিশ বোর্ড দেখুন"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Workspace Index Shortcuts
            item {
                Text(
                    text = uiState.t("Workspace Tools", "ওয়ার্কস্পেস টুলস"),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    shortcuts.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            pair.forEach { sc ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    tonalElevation = 1.dp,
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onNavigate(sc.route) }
                                        .testTag("home_shortcut_${sc.en.lowercase().replace(" ", "_")}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(14.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.size(40.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    sc.icon,
                                                    contentDescription = sc.en,
                                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = uiState.t(sc.en, sc.bn),
                                                style = MaterialTheme.typography.titleSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = uiState.t(sc.subEn, sc.subBn),
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                            if (pair.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }

            // Upcoming Academic Holidays strip
            if (upcomingHolidays.isNotEmpty()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = uiState.t("Upcoming Academic Holidays", "আসন্ন একাডেমিক ছুটি"),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = uiState.t("Full Calendar", "ক্যালেন্ডার"),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .clickable { onNavigate(AppRoute.Academic(AcademicTab.CALENDAR.key)) }
                                .padding(4.dp)
                        )
                    }
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(upcomingHolidays) { ev ->
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.55f),
                                modifier = Modifier
                                    .width(220.dp)
                                    .clickable { onNavigate(AppRoute.Academic(AcademicTab.CALENDAR.key)) }
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Outlined.CalendarMonth,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.secondary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = if (ev.startIso == ev.endIso) ev.startIso else "${ev.startIso} → ${ev.endIso}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.secondary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = uiState.t(ev.titleEn, ev.titleBn),
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun GlobalShortcutOrNull(): WorkspaceShortcut =
    WorkspaceShortcut(
        Icons.Outlined.PhotoLibrary,
        "Gallery",
        "ব্যাচ গ্যালারি",
        "11 batch memories",
        "১১টি স্মৃতিচারণ ছবি",
        AppRoute.Gallery
    )

internal fun parseHm(hm: String): Int {
    val parts = hm.split(":")
    val h = parts.getOrNull(0)?.toIntOrNull() ?: 0
    val m = parts.getOrNull(1)?.toIntOrNull() ?: 0
    return h * 60 + m
}

internal fun formatDuration(totalMins: Int): String {
    val m = totalMins.coerceAtLeast(0)
    val h = m / 60
    val rem = m % 60
    return when {
        h > 0 && rem > 0 -> "${h}h ${rem}m"
        h > 0 -> "${h}h"
        else -> "${rem}m"
    }
}

internal fun formatHm12(minsFromMidnight: Int): String {
    val h24 = (minsFromMidnight / 60) % 24
    val m = minsFromMidnight % 60
    val ampm = if (h24 >= 12) "PM" else "AM"
    val h12 = when {
        h24 == 0 -> 12
        h24 > 12 -> h24 - 12
        else -> h24
    }
    return String.format(Locale.US, "%d:%02d %s", h12, m, ampm)
}
