package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.Apps
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.EventNote
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.SupportAgent
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.static.StaticDatasets
import com.example.ui.navigation.AcademicTab
import com.example.ui.navigation.AppRoute
import com.example.ui.navigation.PrimaryNavItem
import com.example.ui.state.MainUiState
import com.example.ui.state.t

private data class MoreMenuItem(
    val route: AppRoute,
    val icon: ImageVector,
    val en: String,
    val bn: String
)

private data class GlobalSearchHit(
    val category: String,
    val title: String,
    val subtitle: String,
    val route: AppRoute
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenesisAppScaffold(
    uiState: MainUiState,
    currentRouteName: String,
    widthSizeClass: WindowWidthSizeClass,
    onNavigate: (AppRoute) -> Unit,
    onToggleTheme: () -> Unit,
    onSetLang: (String) -> Unit,
    onMarkAllNoticesRead: () -> Unit,
    onClearSyncToast: () -> Unit,
    content: @Composable (PaddingValues) -> Unit
) {
    var showMoreSheet by remember { mutableStateOf(false) }
    var showNoticesSheet by remember { mutableStateOf(false) }
    var showSearchDialog by remember { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState.syncStatusMessage, uiState.syncError) {
        val msg = uiState.syncError ?: uiState.syncStatusMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            onClearSyncToast()
        }
    }

    val isCompact = widthSizeClass == WindowWidthSizeClass.Compact
    val isHome = currentRouteName.contains("Home")
    val isSchedule = currentRouteName.contains("Schedule")
    val isBus = currentRouteName.contains("Bus")
    val isAcademic = currentRouteName.contains("Academic")
    val isMoreActive = !isHome && !isSchedule && !isBus && !isAcademic

    val moreItems = remember {
        listOf(
            MoreMenuItem(AppRoute.Profile, Icons.Outlined.AccountCircle, "My Profile", "আমার প্রোফাইল"),
            MoreMenuItem(AppRoute.Board, Icons.Outlined.Campaign, "Notices", "নোটিশ বোর্ড"),
            MoreMenuItem(AppRoute.Library, Icons.AutoMirrored.Outlined.MenuBook, "Library", "লাইব্রেরি"),
            MoreMenuItem(AppRoute.CoverMaker, Icons.Outlined.Description, "Cover Maker", "কভার পেজ"),
            MoreMenuItem(AppRoute.DnaCard, Icons.Outlined.Badge, "DNA ID Card", "ডিএনএ কার্ড"),
            MoreMenuItem(AppRoute.Funds, Icons.Outlined.AccountBalanceWallet, "Batch Funds", "ব্যাচ ফান্ড"),
            MoreMenuItem(AppRoute.Teachers, Icons.Outlined.Groups, "Faculty", "শিক্ষকবৃন্দ"),
            MoreMenuItem(AppRoute.Community, Icons.Outlined.SupportAgent, "Community", "কমিউনিটি"),
            MoreMenuItem(AppRoute.Gallery, Icons.Outlined.PhotoLibrary, "Gallery", "গ্যালারি"),
            MoreMenuItem(AppRoute.Settings, Icons.Outlined.Settings, "Settings", "সেটিংস")
        )
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (!isCompact) {
            NavigationRail(
                modifier = Modifier.fillMaxHeight(),
                header = {
                    Image(
                        painter = painterResource(R.drawable.img_genesis_avatar),
                        contentDescription = stringResource(R.string.cd_app_logo),
                        modifier = Modifier
                            .padding(top = 12.dp)
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onNavigate(AppRoute.Home) },
                        contentScale = ContentScale.Crop
                    )
                }
            ) {
                PrimaryNavItem.entries.forEach { item ->
                    val selected = when (item) {
                        PrimaryNavItem.HOME -> isHome
                        PrimaryNavItem.SCHEDULE -> isSchedule
                        PrimaryNavItem.BUS -> isBus
                        PrimaryNavItem.ACADEMIC -> isAcademic
                    }
                    NavigationRailItem(
                        selected = selected,
                        onClick = { onNavigate(item.route) },
                        icon = { Icon(navIconFor(item), contentDescription = item.en) },
                        label = { Text(uiState.t(item.en, item.bn), maxLines = 1) },
                        modifier = Modifier.testTag("rail_${item.name.lowercase()}")
                    )
                }
                NavigationRailItem(
                    selected = isMoreActive,
                    onClick = { showMoreSheet = true },
                    icon = { Icon(Icons.Outlined.Apps, contentDescription = "More tools") },
                    label = { Text(uiState.t("More", "আরও")) },
                    modifier = Modifier.testTag("rail_more")
                )
            }
        }

        Scaffold(
            modifier = Modifier.weight(1f),
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { onNavigate(AppRoute.Home) }
                                .padding(vertical = 4.dp, horizontal = 2.dp)
                                .testTag("brand_home_button")
                        ) {
                            Image(
                                painter = painterResource(R.drawable.img_genesis_avatar),
                                contentDescription = stringResource(R.string.cd_app_logo),
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(8.dp)),
                                contentScale = ContentScale.Crop
                            )
                            Spacer(Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = stringResource(R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                                Text(
                                    text = "SUST GEB · 22nd",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1
                                )
                            }
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = { showSearchDialog = true },
                            modifier = Modifier.testTag("top_search_button")
                        ) {
                            Icon(
                                Icons.Outlined.Search,
                                contentDescription = stringResource(R.string.cd_search)
                            )
                        }
                        IconButton(
                            onClick = { showNoticesSheet = true },
                            modifier = Modifier.testTag("top_notices_button")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.unreadNoticeCount > 0) {
                                        Badge {
                                            Text(uiState.unreadNoticeCount.coerceAtMost(99).toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    Icons.Outlined.Notifications,
                                    contentDescription = stringResource(R.string.cd_notifications)
                                )
                            }
                        }
                        TextButton(
                            onClick = { onSetLang(if (uiState.isBn) "en" else "bn") },
                            modifier = Modifier.testTag("top_lang_toggle")
                        ) {
                            Text(
                                text = if (uiState.isBn) "EN" else "বাং",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("top_theme_toggle")
                        ) {
                            Icon(
                                imageVector = if (uiState.prefs.isDark) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = uiState.t("Switch theme", "থিম বদলান")
                            )
                        }
                        IconButton(
                            onClick = { onNavigate(AppRoute.Profile) },
                            modifier = Modifier.testTag("top_profile_avatar_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (uiState.appUpdate.updateAvailable) {
                                        Badge()
                                    }
                                }
                            ) {
                                val prof = uiState.effectiveProfile
                                StudentAvatar(
                                    photoUrl = prof.photoUrl,
                                    displayName = prof.displayName,
                                    size = 30.dp
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                if (isCompact) {
                    NavigationBar {
                        PrimaryNavItem.entries.forEach { item ->
                            val selected = when (item) {
                                PrimaryNavItem.HOME -> isHome
                                PrimaryNavItem.SCHEDULE -> isSchedule
                                PrimaryNavItem.BUS -> isBus
                                PrimaryNavItem.ACADEMIC -> isAcademic
                            }
                            NavigationBarItem(
                                selected = selected,
                                onClick = { onNavigate(item.route) },
                                icon = { Icon(navIconFor(item), contentDescription = item.en) },
                                label = {
                                    Text(
                                        uiState.t(item.en, item.bn),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                },
                                modifier = Modifier.testTag("nav_${item.name.lowercase()}")
                            )
                        }
                        NavigationBarItem(
                            selected = isMoreActive,
                            onClick = { showMoreSheet = true },
                            icon = { Icon(Icons.Outlined.Apps, contentDescription = "More tools") },
                            label = { Text(uiState.t("More", "আরও"), maxLines = 1) },
                            modifier = Modifier.testTag("nav_more")
                        )
                    }
                }
            },
            content = content
        )
    }

    if (showMoreSheet) {
        ModalBottomSheet(
            onDismissRequest = { showMoreSheet = false }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = uiState.t("Workspace & Batch Tools", "সব টুল ও সেবাসমূহ"),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = uiState.userEmail.ifBlank { "GENESIS 22 Student" },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(16.dp))
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(minSize = 96.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.height(320.dp)
                ) {
                    items(moreItems) { item ->
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable {
                                    showMoreSheet = false
                                    onNavigate(item.route)
                                }
                                .testTag("more_${item.en.lowercase().replace(" ", "_")}")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = CircleShape,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            item.icon,
                                            contentDescription = item.en,
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = uiState.t(item.en, item.bn),
                                    style = MaterialTheme.typography.labelMedium,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showNoticesSheet) {
        ModalBottomSheet(onDismissRequest = { showNoticesSheet = false }) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = uiState.t("Notice Board", "নোটিশ বোর্ড"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        if (uiState.unreadNoticeCount > 0) {
                            TextButton(onClick = onMarkAllNoticesRead) {
                                Text(uiState.t("Mark all read", "সব পঠিত"))
                            }
                        }
                        FilledTonalButton(
                            onClick = {
                                showNoticesSheet = false
                                onNavigate(AppRoute.Board)
                            }
                        ) {
                            Text(uiState.t("Open Board", "বোর্ড খুলুন"))
                        }
                    }
                }
                Spacer(Modifier.height(10.dp))
                if (uiState.notices.isEmpty()) {
                    Text(
                        text = uiState.t("No notices posted yet.", "এখনও কোনো নোটিশ নেই।"),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 24.dp)
                    )
                } else {
                    LazyColumn(modifier = Modifier.height(300.dp)) {
                        items(uiState.notices.take(12)) { n ->
                            ListItem(
                                headlineContent = { Text(n.title, fontWeight = FontWeight.SemiBold) },
                                supportingContent = {
                                    Text(
                                        "${n.cat} · ${n.date}\n${n.text}",
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            )
                            HorizontalDivider()
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }
    }

    if (showSearchDialog) {
        GlobalSearchDialog(
            uiState = uiState,
            onDismiss = { showSearchDialog = false },
            onSelect = { route ->
                showSearchDialog = false
                onNavigate(route)
            }
        )
    }
}

private fun navIconFor(item: PrimaryNavItem): ImageVector = when (item) {
    PrimaryNavItem.HOME -> Icons.Outlined.Home
    PrimaryNavItem.SCHEDULE -> Icons.Outlined.Schedule
    PrimaryNavItem.BUS -> Icons.Outlined.DirectionsBus
    PrimaryNavItem.ACADEMIC -> Icons.Outlined.School
}

@Composable
private fun GlobalSearchDialog(
    uiState: MainUiState,
    onDismiss: () -> Unit,
    onSelect: (AppRoute) -> Unit
) {
    var query by remember { mutableStateOf("") }

    val results = remember(query, uiState.seed, uiState.notices) {
        val q = query.trim().lowercase()
        val items = mutableListOf<GlobalSearchHit>()

        // Quick tools
        val tools = listOf(
            GlobalSearchHit("Tool", "My Profile & Update Checker", "Auto Google profile, admin members & APK updates", AppRoute.Profile),
            GlobalSearchHit("Tool", "Course Syllabus", "1-1 to 4-2 OBE Curriculum", AppRoute.Academic(AcademicTab.SYLLABUS.key)),
            GlobalSearchHit("Tool", "Study Planner & Attendance", "Pomodoro, tasks, 75% advisor", AppRoute.Academic(AcademicTab.PLANNER.key)),
            GlobalSearchHit("Tool", "GPA / CGPA Calculator", "SUST grading scale & trend", AppRoute.Academic(AcademicTab.GPA.key)),
            GlobalSearchHit("Tool", "Academic Calendar", "Nov 2026 - Jun 2027 holidays", AppRoute.Academic(AcademicTab.CALENDAR.key)),
            GlobalSearchHit("Tool", "Exam Simulator", "Quiz, mock paper, wrong bank", AppRoute.Academic(AcademicTab.EXAM.key)),
            GlobalSearchHit("Tool", "Cover Page Maker", "A4 PDF generator (10 styles)", AppRoute.CoverMaker),
            GlobalSearchHit("Tool", "DNA ID Card Studio", "Genetic sequence ID & QR", AppRoute.DnaCard),
            GlobalSearchHit("Tool", "Batch Funds Ledger", "bKash/Nagad & expenses", AppRoute.Funds),
            GlobalSearchHit("Tool", "Faculty & Staff Directory", "24 teachers, advisors, officer", AppRoute.Teachers),
            GlobalSearchHit("Tool", "SUST Bus Tracker", "36 trips across 22 stops", AppRoute.Bus)
        )
        items += tools

        // Courses
        uiState.seed.curriculum.forEach { sem ->
            sem.courses.forEach { c ->
                items += GlobalSearchHit("Course · ${sem.name}", "${c.code} — ${c.title}", "${c.cr} cr · ${c.cat}", AppRoute.Academic(AcademicTab.SYLLABUS.key))
            }
        }

        // Teachers
        StaticDatasets.TEACHERS.forEach { t ->
            items += GlobalSearchHit("Faculty", t.name, "${t.role} · ${t.phone}", AppRoute.Teachers)
        }

        // Bus stops
        StaticDatasets.BUS_STOPS.values.forEach { stop ->
            items += GlobalSearchHit("Bus Stop", "${stop.en} (${stop.bn})", stop.landmark, AppRoute.Bus)
        }

        // Notices
        uiState.notices.forEach { n ->
            items += GlobalSearchHit("Notice · ${n.date}", n.title, n.text, AppRoute.Board)
        }

        if (q.isBlank()) items.take(12)
        else items.filter {
            it.title.lowercase().contains(q) ||
                it.subtitle.lowercase().contains(q) ||
                it.category.lowercase().contains(q)
        }.take(25)
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.94f)
                .fillMaxHeight(0.8f),
            shape = RoundedCornerShape(22.dp),
            tonalElevation = 6.dp
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = uiState.t("Quick Search", "দ্রুত খুঁজুন"),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    TextButton(onClick = onDismiss) {
                        Text(uiState.t("Close", "বন্ধ"))
                    }
                }
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("global_search_input")
                )
                Spacer(Modifier.height(10.dp))
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(results) { hit ->
                        ListItem(
                            headlineContent = { Text(hit.title, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            supportingContent = { Text("${hit.category} · ${hit.subtitle}", maxLines = 2, overflow = TextOverflow.Ellipsis) },
                            leadingContent = {
                                val icon = when {
                                    hit.category.startsWith("Course") -> Icons.Outlined.School
                                    hit.category.startsWith("Faculty") -> Icons.Outlined.Groups
                                    hit.category.startsWith("Bus") -> Icons.Outlined.DirectionsBus
                                    hit.category.startsWith("Notice") -> Icons.Outlined.Campaign
                                    else -> Icons.Outlined.Calculate
                                }
                                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                            },
                            modifier = Modifier.clickable { onSelect(hit.route) }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }
}
