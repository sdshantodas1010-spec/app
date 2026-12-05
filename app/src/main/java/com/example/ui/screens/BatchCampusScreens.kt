package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.automirrored.outlined.Send
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudSync
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sms
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.credentials.CredentialManager
import coil.compose.AsyncImage
import com.example.auth.signOutWithCleanup
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.util.ExportUtils

@Composable
fun TeachersScreen(uiState: MainUiState) {
    val context = LocalContext.current
    var activeTab by remember { mutableIntStateOf(0) } // 0=Teachers, 1=Officers, 2=Advisors
    var query by remember { mutableStateOf("") }

    val dataset = when (activeTab) {
        0 -> StaticDatasets.TEACHERS
        1 -> StaticDatasets.OFFICERS
        else -> StaticDatasets.ADVISORS
    }
    val filtered = remember(dataset, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) dataset
        else dataset.filter {
            it.name.lowercase().contains(q) || it.role.lowercase().contains(q) || it.email.lowercase().contains(q)
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    uiState.t("GEB Faculty & Staff Directory", "শিক্ষক ও কর্মকর্তা তালিকা"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text("Teachers (${StaticDatasets.TEACHERS.size})") })
                    FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("Officers (${StaticDatasets.OFFICERS.size})") })
                    FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text("Advisors (${StaticDatasets.ADVISORS.size})") })
                }
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(uiState.t("Search by name, designation or email…", "নাম, পদবি বা ইমেইল খুঁজুন…")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            items(filtered, key = { "${it.name}_${it.role}" }) { f ->
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(f.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(f.role, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                            }
                            if (f.isHead) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text("Head", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
                                }
                            }
                        }
                        if (f.counselingHours.isNotBlank()) {
                            Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(8.dp)) {
                                Text("Counseling: ${f.counselingHours}", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                            }
                        }
                        Text("${f.phone} · ${f.email}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalButton(
                                onClick = {
                                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${f.phone}")))
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) {
                                Icon(Icons.Outlined.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Call")
                            }
                            OutlinedButton(
                                onClick = {
                                    val digits = f.phone.filter { it.isDigit() }
                                    val wa = if (digits.startsWith("880")) digits else if (digits.startsWith("0")) "88$digits" else "880$digits"
                                    ExportUtils.openExternalUrl(context, "https://wa.me/$wa")
                                },
                                contentPadding = PaddingValues(horizontal = 12.dp)
                            ) { Text("WhatsApp") }
                            IconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${f.phone}")))
                            }) {
                                Icon(Icons.Outlined.Sms, contentDescription = "SMS ${f.name}")
                            }
                            IconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${f.email}")))
                            }) {
                                Icon(Icons.Outlined.Email, contentDescription = "Email ${f.name}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommunityScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    var kind by remember { mutableStateOf("notes") } // notes, lost_found, feedback
    var title by remember { mutableStateOf("") }
    var body by remember { mutableStateOf("") }
    var courseCode by remember { mutableStateOf("") }
    var contact by remember { mutableStateOf("") }
    var statusMessage by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    uiState.t("Community & Help Desk", "কমিউনিটি ও হেল্প ডেস্ক"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.seed.communityLinks.isNotEmpty()) {
                item {
                    Text(uiState.t("Official Batch Links", "অফিসিয়াল ব্যাচ লিংক"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(uiState.seed.communityLinks) { link ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(link.title, fontWeight = FontWeight.Bold)
                                if (link.description.isNotBlank()) Text(link.description, style = MaterialTheme.typography.bodySmall)
                            }
                            FilledTonalButton(onClick = { ExportUtils.openExternalUrl(context, link.url) }) {
                                Text(link.buttonLabel.ifBlank { "Open" })
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(uiState.t("Student Help Desk", "স্টুডেন্ট হেল্প ডেস্ক"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = kind == "notes", onClick = { kind = "notes" }, label = { Text("Share Notes") })
                            FilterChip(selected = kind == "lost_found", onClick = { kind = "lost_found" }, label = { Text("Lost & Found") })
                            FilterChip(selected = kind == "feedback", onClick = { kind = "feedback" }, label = { Text("Feedback") })
                        }
                        OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth())
                        if (kind == "notes") {
                            OutlinedTextField(value = courseCode, onValueChange = { courseCode = it }, label = { Text("Course Code (e.g. GEB 0512 1231)") }, modifier = Modifier.fillMaxWidth())
                        }
                        OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details / Drive Link *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(value = contact, onValueChange = { contact = it }, label = { Text("Your Name or Phone (optional)") }, modifier = Modifier.fillMaxWidth())
                        if (!statusMessage.isNullOrBlank()) {
                            Text(statusMessage.orEmpty(), color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
                        }
                        Button(
                            onClick = {
                                viewModel.submitHelpDesk(kind, title, body, courseCode, contact) { res ->
                                    statusMessage = res.fold(
                                        onSuccess = {
                                            title = ""
                                            body = ""
                                            courseCode = ""
                                            "Submitted to Firestore successfully!"
                                        },
                                        onFailure = { it.localizedMessage ?: "Submission failed" }
                                    )
                                }
                            },
                            enabled = title.isNotBlank() && body.isNotBlank(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("help_desk_submit_btn")
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(uiState.t("Submit", "পাঠান"))
                        }
                    }
                }
            }

            if (uiState.helpSubmissions.isNotEmpty()) {
                item {
                    Text(uiState.t("Your Submissions", "আপনার জমা দেওয়া তথ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                items(uiState.helpSubmissions, key = { it.id }) { sub ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text("${sub.kind.uppercase()} · ${sub.status}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(sub.title, fontWeight = FontWeight.Bold)
                            Text(sub.body, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryScreen(uiState: MainUiState) {
    var catFilter by remember { mutableStateOf("All") }
    var lightboxIdx by remember { mutableStateOf<Int?>(null) }

    val categories = listOf("All", "Field Trip", "Class & Lab", "Football", "Batch")
    val filtered = remember(catFilter) {
        if (catFilter == "All") StaticDatasets.GALLERY_PHOTOS
        else StaticDatasets.GALLERY_PHOTOS.filter { it.categoryEn == catFilter }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            uiState.t("GENESIS 22 Batch Gallery", "ব্যাচ গ্যালারি"),
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold
        )
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(categories) { c ->
                FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
            }
        }
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 156.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            itemsIndexed(filtered, key = { _, p -> p.assetFile }) { idx, photo ->
                ElevatedCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { lightboxIdx = idx }
                ) {
                    Column {
                        AsyncImage(
                            model = "file:///android_asset/gallery/${photo.assetFile}",
                            contentDescription = photo.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f)
                        )
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(uiState.t(photo.categoryEn, photo.categoryBn), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(photo.title, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                        }
                    }
                }
            }
        }
    }

    if (lightboxIdx != null) {
        val pagerState = rememberPagerState(initialPage = lightboxIdx!!, pageCount = { filtered.size })
        Dialog(
            onDismissRequest = { lightboxIdx = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
                Box(modifier = Modifier.fillMaxSize()) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        val item = filtered[page]
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            AsyncImage(
                                model = "file:///android_asset/gallery/${item.assetFile}",
                                contentDescription = item.title,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(Modifier.height(12.dp))
                            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(uiState.t(item.categoryEn, item.categoryBn), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    IconButton(
                        onClick = { lightboxIdx = null },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                    ) {
                        Icon(Icons.Outlined.Close, contentDescription = "Close gallery lightbox")
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    uiState: MainUiState,
    viewModel: MainViewModel,
    onOpenProfile: () -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }
    val prof = uiState.effectiveProfile

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 720.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(uiState.t("Settings & Account", "সেটিংস ও অ্যাকাউন্ট"), style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(uiState.t("Appearance & Language", "থিম ও ভাষা"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(uiState.t("Dark Mode", "ডার্ক মোড"))
                            Switch(checked = uiState.prefs.isDark, onCheckedChange = { viewModel.toggleTheme() })
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(uiState.t("Language", "ভাষা"))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                FilterChip(selected = !uiState.isBn, onClick = { viewModel.setLanguage("en") }, label = { Text("English") })
                                FilterChip(selected = uiState.isBn, onClick = { viewModel.setLanguage("bn") }, label = { Text("বাংলা") })
                            }
                        }
                    }
                }
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(uiState.t("Google Cloud Account", "গুগল ক্লাউড অ্যাকাউন্ট"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            StudentAvatar(
                                photoUrl = prof.photoUrl,
                                displayName = prof.displayName,
                                size = 48.dp
                            )
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(prof.displayName, fontWeight = FontWeight.SemiBold)
                                Text(uiState.userEmail, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            if (uiState.isAdmin) {
                                Surface(color = MaterialTheme.colorScheme.primaryContainer, shape = RoundedCornerShape(6.dp)) {
                                    Text("Admin", style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                                }
                            }
                        }
                        FilledTonalButton(
                            onClick = onOpenProfile,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("settings_open_profile_btn")
                        ) {
                            Text(uiState.t("Open Full Profile & Directory", "প্রোফাইল ও মেম্বার ডিরেক্টরি খুলুন"))
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = viewModel::syncNow,
                                enabled = !uiState.isSyncing,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_sync_now_btn")
                            ) {
                                Icon(Icons.Outlined.CloudSync, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (uiState.isSyncing) "Syncing…" else uiState.t("Sync Now", "এখনই সিঙ্ক"))
                            }
                            OutlinedButton(
                                onClick = {
                                    signOutWithCleanup(credentialManager = credentialManager, scope = scope)
                                },
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_sign_out_btn")
                            ) {
                                Icon(Icons.AutoMirrored.Outlined.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(uiState.t("Sign Out", "সাইন আউট"))
                            }
                        }
                    }
                }
            }

            item {
                AppUpdateCheckerCard(
                    uiState = uiState,
                    onCheckUpdates = { viewModel.checkForAppUpdates(manual = true) },
                    onOpenUpdateDialog = { viewModel.openUpdateDialogAgain() }
                )
            }

            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("GENESIS 22 · Native Android v${uiState.appUpdate.installedName}", fontWeight = FontWeight.Bold)
                        Text(
                            "Genetic Engineering and Biotechnology (GEB), SUST 36th Batch · 22nd Batch Hub. Offline-first curriculum, bus schedule & tools bundled.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}
