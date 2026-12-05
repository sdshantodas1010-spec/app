package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AdminPanelSettings
import androidx.compose.material.icons.outlined.Badge
import androidx.compose.material.icons.outlined.Bloodtype
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.CloudDone
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationCity
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.RocketLaunch
import androidx.compose.material.icons.outlined.Save
import androidx.compose.material.icons.outlined.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.model.MemberProfileSummary
import com.example.data.model.StudentProfile
import com.example.data.static.StaticDatasets
import com.example.ui.navigation.AppRoute
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.state.toBengaliDigits
import com.example.ui.theme.GenesisThemeTokens
import com.example.util.AppUpdateChecker
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.sin

private val BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")

@Composable
internal fun StudentAvatar(
    photoUrl: String,
    displayName: String,
    size: Dp = 44.dp,
    borderColor: Color = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
) {
    val initials = remember(displayName) {
        displayName.trim()
            .split(Regex("\\s+"))
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifBlank { "G" }
    }
    var loadFailed by remember(photoUrl) { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, borderColor, CircleShape)
            .background(
                Brush.linearGradient(
                    listOf(
                        MaterialTheme.colorScheme.primaryContainer,
                        MaterialTheme.colorScheme.secondaryContainer
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = initials,
            style = if (size >= 64.dp) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer
        )
        if (photoUrl.isNotBlank() && !loadFailed) {
            AsyncImage(
                model = photoUrl,
                contentDescription = "Profile photo of $displayName",
                contentScale = ContentScale.Crop,
                onError = { loadFailed = true },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onNavigate: (AppRoute) -> Unit
) {
    val ext = GenesisThemeTokens.extended
    val activeProfile = uiState.effectiveProfile

    var isEditing by remember { mutableStateOf(false) }
    var draftName by remember(activeProfile.displayName) { mutableStateOf(activeProfile.displayName) }
    var draftReg by remember(activeProfile.regNo) { mutableStateOf(activeProfile.regNo) }
    var draftBlood by remember(activeProfile.bloodGroup) { mutableStateOf(activeProfile.bloodGroup) }
    var draftDistrict by remember(activeProfile.homeDistrict) { mutableStateOf(activeProfile.homeDistrict) }
    var draftResidence by remember(activeProfile.residence) { mutableStateOf(activeProfile.residence) }
    var draftPhone by remember(activeProfile.phone) { mutableStateOf(activeProfile.phone) }
    var draftBio by remember(activeProfile.bio) { mutableStateOf(activeProfile.bio) }
    var syncStudioCards by remember { mutableStateOf(true) }
    var showBatchMatcher by remember { mutableStateOf(false) }

    // Keep drafts aligned when profile loads from cloud before editing starts
    LaunchedEffect(activeProfile) {
        if (!isEditing) {
            draftName = activeProfile.displayName
            draftReg = activeProfile.regNo
            draftBlood = activeProfile.bloodGroup
            draftDistrict = activeProfile.homeDistrict
            draftResidence = activeProfile.residence
            draftPhone = activeProfile.phone
            draftBio = activeProfile.bio
        }
    }

    // Profile completion calculation
    val filledCount = remember(activeProfile) {
        listOf(
            activeProfile.displayName,
            activeProfile.regNo,
            activeProfile.bloodGroup,
            activeProfile.homeDistrict,
            activeProfile.residence,
            activeProfile.phone
        ).count { it.isNotBlank() }
    }
    val completionPct = filledCount / 6f

    // Academic summary stats from local/cloud state
    val totalCreditsDone = remember(uiState.prefs.gpa.saved) {
        uiState.prefs.gpa.saved.sumOf { it.credits }
    }
    val currentCgpa = remember(uiState.prefs.gpa.saved) {
        val pts = uiState.prefs.gpa.saved.sumOf { it.points }
        if (totalCreditsDone > 0.0) pts / totalCreditsDone else 0.0
    }
    val attAvg = remember(uiState.prefs.planner.attendance) {
        val vals = uiState.prefs.planner.attendance.values.filter { it.total > 0 }
        if (vals.isEmpty()) null
        else {
            val present = vals.sumOf { it.present }
            val total = vals.sumOf { it.total }
            (present * 100f) / total
        }
    }
    val completedTasks = remember(uiState.prefs.planner.tasks) {
        uiState.prefs.planner.tasks.count { it.done }
    }

    // Admin Release Publisher state
    var relCodeText by remember { mutableStateOf((uiState.appUpdate.installedCode + 1).toString()) }
    var relVersionName by remember { mutableStateOf("1.${uiState.appUpdate.installedCode}") }
    var relNotes by remember { mutableStateOf("") }
    var relUrl by remember {
        mutableStateOf(
            uiState.cloudAppRelease?.downloadUrl?.ifBlank { AppUpdateChecker.DEFAULT_APK_URL }
                ?: AppUpdateChecker.DEFAULT_APK_URL
        )
    }
    var relMandatory by remember { mutableStateOf(false) }
    var publishingRelease by remember { mutableStateOf(false) }
    var memberQuery by remember { mutableStateOf("") }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Ultra Pro Hero Profile Header Card
            item {
                ElevatedCard(
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_hero_card")
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    listOf(ext.heroStart, ext.heroEnd)
                                )
                            )
                    ) {
                        // DNA decorative strand
                        Canvas(
                            modifier = Modifier
                                .matchParentSize()
                        ) {
                            val startX = size.width * 0.86f
                            val steps = 14
                            for (i in 0 until steps) {
                                val tNorm = i / steps.toFloat()
                                val y = 20f + tNorm * (size.height - 40f)
                                val offset = sin(tNorm * 6.28f * 1.4f) * 18f
                                drawCircle(
                                    color = ext.baseA.copy(alpha = 0.28f),
                                    radius = 3.5f,
                                    center = Offset(startX + offset, y)
                                )
                                drawCircle(
                                    color = ext.baseG.copy(alpha = 0.28f),
                                    radius = 3.5f,
                                    center = Offset(startX - offset, y)
                                )
                                drawLine(
                                    color = Color.White.copy(alpha = 0.12f),
                                    start = Offset(startX + offset, y),
                                    end = Offset(startX - offset, y),
                                    strokeWidth = 1.4f
                                )
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StudentAvatar(
                                    photoUrl = activeProfile.photoUrl,
                                    displayName = activeProfile.displayName,
                                    size = 76.dp,
                                    borderColor = Color.White.copy(alpha = 0.75f)
                                )
                                Spacer(Modifier.width(16.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            color = Color.White.copy(alpha = 0.16f),
                                            shape = RoundedCornerShape(50)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                            ) {
                                                Icon(
                                                    Icons.Outlined.CloudDone,
                                                    contentDescription = null,
                                                    tint = ext.baseA,
                                                    modifier = Modifier.size(13.dp)
                                                )
                                                Spacer(Modifier.width(4.dp))
                                                Text(
                                                    text = uiState.t("Auto-Synced", "অটো সিঙ্কড"),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        if (uiState.isAdmin) {
                                            Surface(
                                                color = ext.accentGold.copy(alpha = 0.3f),
                                                shape = RoundedCornerShape(50)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                ) {
                                                    Icon(
                                                        Icons.Outlined.Verified,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(13.dp)
                                                    )
                                                    Spacer(Modifier.width(4.dp))
                                                    Text(
                                                        text = "ADMIN",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color.White
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Spacer(Modifier.height(6.dp))
                                    Text(
                                        text = activeProfile.displayName,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = uiState.userEmail,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (activeProfile.regNo.isNotBlank()) {
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Reg: ${activeProfile.regNo} · ${activeProfile.batch}",
                                            style = MaterialTheme.typography.labelMedium,
                                            color = ext.baseA,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }
                            }

                            if (activeProfile.bio.isNotBlank()) {
                                Text(
                                    text = activeProfile.bio,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.9f)
                                )
                            }

                            // Profile completeness bar
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = uiState.t(
                                            "Student Identity Completeness",
                                            "প্রোফাইল সম্পূর্ণতা"
                                        ),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.82f)
                                    )
                                    Text(
                                        text = "${(completionPct * 100).toInt()}%",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = ext.baseA
                                    )
                                }
                                LinearProgressIndicator(
                                    progress = { completionPct },
                                    color = ext.baseA,
                                    trackColor = Color.White.copy(alpha = 0.18f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50))
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Button(
                                    onClick = { isEditing = !isEditing },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_toggle_edit_btn")
                                ) {
                                    Icon(
                                        imageVector = if (isEditing) Icons.Outlined.CheckCircle else Icons.Outlined.Edit,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (isEditing) uiState.t("Close Editor", "এডিটর বন্ধ")
                                        else uiState.t("Edit Profile", "প্রোফাইল এডিট")
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(AppRoute.DnaCard) },
                                    modifier = Modifier.testTag("profile_open_dna_card_btn")
                                ) {
                                    Icon(
                                        Icons.Outlined.Badge,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("DNA Card", color = Color.White)
                                }
                            }
                        }
                    }
                }
            }

            // 2. Academic & Activity Bento Snapshot
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    ProfileStatTile(
                        title = uiState.t("CGPA", "CGPA"),
                        value = if (totalCreditsDone > 0.0) String.format(Locale.US, "%.2f", currentCgpa) else "—",
                        sub = uiState.t(
                            "${uiState.prefs.gpa.saved.size} sem saved",
                            "${toBengaliDigits(uiState.prefs.gpa.saved.size.toString())} সেমিস্টার"
                        ),
                        accent = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatTile(
                        title = uiState.t("Attendance", "উপস্থিতি"),
                        value = attAvg?.let { "${it.toInt()}%" } ?: "—",
                        sub = uiState.t(
                            "${uiState.prefs.planner.attendance.size} courses",
                            "${toBengaliDigits(uiState.prefs.planner.attendance.size.toString())} কোর্স"
                        ),
                        accent = ext.accentCyan,
                        modifier = Modifier.weight(1f)
                    )
                    ProfileStatTile(
                        title = uiState.t("Focus & Tasks", "ফোকাস ও কাজ"),
                        value = "${uiState.prefs.planner.focusCompleted}",
                        sub = uiState.t(
                            "$completedTasks tasks done",
                            "${toBengaliDigits(completedTasks.toString())} কাজ শেষ"
                        ),
                        accent = ext.accentViolet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 3. Editable Profile Form OR Clean Identity Summary Card
            item {
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("profile_details_card")
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = uiState.t("Student Profile Details", "শিক্ষার্থীর তথ্য"),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            if (isEditing) {
                                TextButton(
                                    onClick = { showBatchMatcher = !showBatchMatcher },
                                    modifier = Modifier.testTag("profile_batch_lookup_toggle")
                                ) {
                                    Text(uiState.t("Match GEB 22nd Roll", "ব্যাচ তালিকা থেকে নিন"))
                                }
                            }
                        }

                        if (isEditing) {
                            if (showBatchMatcher) {
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Text(
                                            text = uiState.t("Tap your name to auto-fill Reg No:", "আপনার নামে ট্যাপ করুন:"),
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            StaticDatasets.GEB_STUDENTS.take(16).forEach { st ->
                                                FilterChip(
                                                    selected = draftReg == st.regNo,
                                                    onClick = {
                                                        draftReg = st.regNo
                                                        if (draftName.isBlank() || draftName == uiState.userDisplayName) {
                                                            draftName = st.name
                                                        }
                                                        showBatchMatcher = false
                                                    },
                                                    label = {
                                                        Text(
                                                            "${st.regNo.takeLast(3)} · ${st.name.split(" ").first()}",
                                                            maxLines = 1
                                                        )
                                                    }
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            OutlinedTextField(
                                value = draftName,
                                onValueChange = { draftName = it },
                                label = { Text(uiState.t("Full Name", "পুরো নাম")) },
                                leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_name_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = draftReg,
                                    onValueChange = { draftReg = it },
                                    label = { Text(uiState.t("Registration No", "রেজিস্ট্রেশন নম্বর")) },
                                    placeholder = { Text("2025512110xx") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_reg_input")
                                )
                                OutlinedTextField(
                                    value = draftPhone,
                                    onValueChange = { draftPhone = it },
                                    label = { Text(uiState.t("Phone", "মোবাইল")) },
                                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_phone_input")
                                )
                            }

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = uiState.t("Blood Group", "রক্তের গ্রুপ"),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    BLOOD_GROUPS.forEach { bg ->
                                        FilterChip(
                                            selected = draftBlood == bg,
                                            onClick = { draftBlood = if (draftBlood == bg) "" else bg },
                                            label = { Text(bg) },
                                            modifier = Modifier.testTag("profile_blood_${bg.lowercase()}")
                                        )
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = draftDistrict,
                                    onValueChange = { draftDistrict = it },
                                    label = { Text(uiState.t("Home District", "নিজ জেলা")) },
                                    leadingIcon = { Icon(Icons.Outlined.LocationCity, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_district_input")
                                )
                                OutlinedTextField(
                                    value = draftResidence,
                                    onValueChange = { draftResidence = it },
                                    label = { Text(uiState.t("Hall / Residence", "হল / আবাস")) },
                                    leadingIcon = { Icon(Icons.Outlined.Home, contentDescription = null) },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("profile_residence_input")
                                )
                            }

                            OutlinedTextField(
                                value = draftBio,
                                onValueChange = { draftBio = it.take(280) },
                                label = { Text(uiState.t("Short Bio / Research Interest", "পরিচিতি / গবেষণা আগ্রহ")) },
                                minLines = 2,
                                maxLines = 3,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_bio_input")
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = uiState.t("Auto-fill Cover Maker & DNA Card", "কভার পেজ ও ডিএনএ কার্ডে সিঙ্ক করুন"),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Text(
                                        text = uiState.t("Updates your name, reg no, blood & contact across studio tools", "নাম ও রোল অটোমেটিক কভার ও কার্ডে বসিয়ে দেবে"),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = syncStudioCards,
                                    onCheckedChange = { syncStudioCards = it }
                                )
                            }

                            Button(
                                onClick = {
                                    viewModel.saveProfile(
                                        updated = activeProfile.copy(
                                            displayName = draftName,
                                            regNo = draftReg,
                                            bloodGroup = draftBlood,
                                            homeDistrict = draftDistrict,
                                            residence = draftResidence,
                                            phone = draftPhone,
                                            bio = draftBio
                                        ),
                                        syncToStudioCards = syncStudioCards
                                    ) { res ->
                                        if (res.isSuccess) isEditing = false
                                    }
                                },
                                enabled = !uiState.isSyncing,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_save_btn")
                            ) {
                                if (uiState.isSyncing) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                                    Spacer(Modifier.width(8.dp))
                                } else {
                                    Icon(Icons.Outlined.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(8.dp))
                                }
                                Text(uiState.t("Save & Sync Cloud Profile", "সেভ ও ক্লাউড সিঙ্ক করুন"))
                            }
                        } else {
                            ProfileInfoRow(Icons.Outlined.Badge, uiState.t("Registration No", "রেজিস্ট্রেশন"), activeProfile.regNo.ifBlank { uiState.t("Not set — tap Edit", "সেট করা নেই") })
                            ProfileInfoRow(Icons.Outlined.Bloodtype, uiState.t("Blood Group", "রক্তের গ্রুপ"), activeProfile.bloodGroup.ifBlank { "—" })
                            ProfileInfoRow(Icons.Outlined.LocationCity, uiState.t("Home District", "নিজ জেলা"), activeProfile.homeDistrict.ifBlank { "—" })
                            ProfileInfoRow(Icons.Outlined.Home, uiState.t("Residence / Hall", "হল / আবাস"), activeProfile.residence.ifBlank { "—" })
                            ProfileInfoRow(Icons.Outlined.Phone, uiState.t("Phone", "মোবাইল"), activeProfile.phone.ifBlank { "—" })
                            HorizontalDivider()
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onNavigate(AppRoute.CoverMaker) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text(uiState.t("Cover Maker", "কভার মেকার"))
                                }
                                OutlinedButton(
                                    onClick = { onNavigate(AppRoute.Settings) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text(uiState.t("App Settings", "সেটিংস"))
                                }
                            }
                        }
                    }
                }
            }

            // 4. App Update Checker Card
            item {
                AppUpdateCheckerCard(
                    uiState = uiState,
                    onCheckUpdates = { viewModel.checkForAppUpdates(manual = true) },
                    onOpenUpdateDialog = { viewModel.openUpdateDialogAgain() }
                )
            }

            // 5. ADMIN ONLY: Developer Console (Registered Members + Live Update Broadcaster)
            if (uiState.isAdmin) {
                item {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_release_publisher_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Outlined.RocketLaunch,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = uiState.t("Admin · Push Live App Update Notice", "অ্যাডমিন · লাইভ অ্যাপ আপডেট পাঠান"),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = uiState.t(
                                    "Publish an update alert to all batchmates immediately via Cloud, in addition to automatic GitHub Release detection.",
                                    "গিটহাব রিলিজের পাশাপাশি সব ব্যবহারকারীকে তাৎক্ষণিক অ্যাপ আপডেট নোটিশ পাঠান।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OutlinedTextField(
                                    value = relCodeText,
                                    onValueChange = { relCodeText = it.filter { ch -> ch.isDigit() } },
                                    label = { Text("Version Code") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = relVersionName,
                                    onValueChange = { relVersionName = it },
                                    label = { Text("Version Name") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            OutlinedTextField(
                                value = relUrl,
                                onValueChange = { relUrl = it },
                                label = { Text("Direct APK URL") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = relNotes,
                                onValueChange = { relNotes = it },
                                label = { Text("Release Notes") },
                                placeholder = { Text("What's new in this update…") },
                                minLines = 2,
                                maxLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Mandatory update dialog", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = relMandatory, onCheckedChange = { relMandatory = it })
                            }
                            Button(
                                onClick = {
                                    val code = relCodeText.toLongOrNull() ?: (uiState.appUpdate.installedCode + 1L)
                                    publishingRelease = true
                                    viewModel.publishAppRelease(
                                        versionCode = code,
                                        versionName = relVersionName,
                                        releaseNotes = relNotes,
                                        downloadUrl = relUrl,
                                        mandatory = relMandatory
                                    ) {
                                        publishingRelease = false
                                    }
                                },
                                enabled = !publishingRelease,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_publish_release_btn")
                            ) {
                                Text(
                                    if (publishingRelease) "Publishing…"
                                    else uiState.t("Broadcast Update to All Devices", "সবার ফোনে আপডেট নোটিশ পাঠান")
                                )
                            }
                        }
                    }
                }

                item {
                    ElevatedCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_members_directory_header")
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Outlined.AdminPanelSettings,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.width(8.dp))
                                    Text(
                                        text = uiState.t("Developer · Signed-In Members", "সাইন-ইন করা মেম্বার তালিকা"),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(
                                            Icons.Outlined.Groups,
                                            contentDescription = null,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            text = "${uiState.memberProfiles.size}",
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = memberQuery,
                                onValueChange = { memberQuery = it },
                                label = { Text(uiState.t("Filter by name, email or roll", "নাম, ইমেইল বা রোল খুঁজুন")) },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("admin_members_search_input")
                            )
                        }
                    }
                }

                val filteredMembers = uiState.memberProfiles.filter { m ->
                    val q = memberQuery.trim().lowercase(Locale.US)
                    q.isBlank() ||
                        m.displayName.lowercase(Locale.US).contains(q) ||
                        m.email.lowercase(Locale.US).contains(q) ||
                        m.regNo.lowercase(Locale.US).contains(q)
                }

                if (filteredMembers.isEmpty()) {
                    item {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = uiState.t(
                                    "No registered member profiles match right now. Anyone who signs in with Google automatically appears here.",
                                    "এখনও কোনো মেম্বার পাওয়া যায়নি। কেউ Google দিয়ে সাইন-ইন করলেই অটোমেটিক এখানে চলে আসবে।"
                                ),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredMembers, key = { it.uid }) { member ->
                        MemberDirectoryCard(member = member)
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatTile(
    title: String,
    value: String,
    sub: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    ElevatedCard(modifier = modifier) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = accent,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = sub,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(12.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(110.dp)
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun MemberDirectoryCard(member: MemberProfileSummary) {
    val lastSeenLabel = remember(member.lastSeenMillis) {
        if (member.lastSeenMillis <= 0L) "Just synced"
        else SimpleDateFormat("dd MMM, hh:mm a", Locale.US).format(Date(member.lastSeenMillis))
    }
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            StudentAvatar(
                photoUrl = member.photoUrl,
                displayName = member.displayName.ifBlank { member.email },
                size = 46.dp
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = member.displayName.ifBlank { member.email },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = member.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metaParts = listOfNotNull(
                    member.regNo.takeIf { it.isNotBlank() }?.let { "Reg: $it" },
                    member.bloodGroup.takeIf { it.isNotBlank() },
                    member.appVersion.takeIf { it.isNotBlank() },
                    lastSeenLabel
                )
                Text(
                    text = metaParts.joinToString(" · "),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
