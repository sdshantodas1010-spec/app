package com.example.ui.screens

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
import androidx.compose.material.icons.automirrored.outlined.OpenInNew
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.DirectionsBus
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.util.ExportUtils

@Composable
fun BoardScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    var query by remember { mutableStateOf("") }
    var catFilter by remember { mutableStateOf("All") }
    var showAddNoticeDialog by remember { mutableStateOf(false) }
    var showBusBannerDialog by remember { mutableStateOf(false) }
    var feedbackMsg by remember { mutableStateOf<String?>(null) }

    val categories = listOf("All", "সাধারণ", "পরীক্ষা", "ক্লাস", "ইভেন্ট", "জরুরি")
    val filtered = remember(uiState.notices, query, catFilter) {
        val q = query.trim().lowercase()
        uiState.notices.filter { n ->
            val matchCat = catFilter == "All" || n.cat == catFilter
            val matchQ = q.isBlank() || n.title.lowercase().contains(q) || n.text.lowercase().contains(q)
            matchCat && matchQ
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            uiState.t("Department Notice Board", "নোটিশ বোর্ড"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            uiState.t("${uiState.notices.size} notices posted", "মোট ${uiState.notices.size}টি নোটিশ"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (uiState.unreadNoticeCount > 0) {
                        OutlinedButton(onClick = viewModel::markAllNoticesRead) {
                            Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text(uiState.t("Mark Read", "সব পঠিত"))
                        }
                    }
                }
            }

            if (uiState.isAdmin) {
                item {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { showAddNoticeDialog = true },
                            modifier = Modifier.testTag("admin_publish_notice_btn")
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(uiState.t("Publish Notice", "নতুন নোটিশ"))
                        }
                        FilledTonalButton(
                            onClick = { showBusBannerDialog = true },
                            modifier = Modifier.testTag("admin_bus_banner_btn")
                        ) {
                            Icon(Icons.Outlined.DirectionsBus, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(uiState.t("Bus Alert", "বাস অ্যালার্ট"))
                        }
                    }
                }
            }

            if (!feedbackMsg.isNullOrBlank()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(feedbackMsg.orEmpty(), modifier = Modifier.padding(12.dp))
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(uiState.t("Search notices…", "নোটিশ খুঁজুন…")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(categories) { c ->
                        FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Outlined.Campaign, contentDescription = null, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(uiState.t("No notices match right now.", "কোনো নোটিশ পাওয়া যায়নি।"))
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id.ifBlank { "${it.date}_${it.title}" } }) { n ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(6.dp)
                                ) {
                                    Text(
                                        n.cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (n.pinned) {
                                        Icon(
                                            Icons.Outlined.PushPin,
                                            contentDescription = "Pinned",
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(Modifier.width(4.dp))
                                    }
                                    Text(n.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(n.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(n.text, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    if (showAddNoticeDialog) {
        var title by remember { mutableStateOf("") }
        var text by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("সাধারণ") }
        var pinned by remember { mutableStateOf(false) }
        AlertDialog(
            onDismissRequest = { showAddNoticeDialog = false },
            title = { Text("Publish Notice") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = text, onValueChange = { text = it }, label = { Text("Message *") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories.drop(1)) { c ->
                            FilterChip(selected = cat == c, onClick = { cat = c }, label = { Text(c) })
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = pinned, onCheckedChange = { pinned = it })
                        Text("Pin to top")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (title.isNotBlank() && text.isNotBlank()) {
                        viewModel.publishAdminNotice(title, text, cat, pinned) { res ->
                            feedbackMsg = res.fold(
                                onSuccess = { "Notice published to cloud!" },
                                onFailure = { it.localizedMessage ?: "Failed to publish" }
                            )
                        }
                        showAddNoticeDialog = false
                    }
                }) { Text("Publish") }
            },
            dismissButton = { TextButton(onClick = { showAddNoticeDialog = false }) { Text("Cancel") } }
        )
    }

    if (showBusBannerDialog) {
        var active by remember { mutableStateOf(uiState.busNotice?.active ?: true) }
        var title by remember { mutableStateOf(uiState.busNotice?.bannerTitle.orEmpty()) }
        var body by remember { mutableStateOf(uiState.busNotice?.bannerBody.orEmpty()) }
        AlertDialog(
            onDismissRequest = { showBusBannerDialog = false },
            title = { Text("Bus Service Alert Banner") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("Show Alert Banner")
                        Switch(checked = active, onCheckedChange = { active = it })
                    }
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Alert Headline") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = body, onValueChange = { body = it }, label = { Text("Details (optional)") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.publishBusBanner(active, title, body) { res ->
                        feedbackMsg = res.fold(
                            onSuccess = { "Bus banner updated!" },
                            onFailure = { it.localizedMessage ?: "Failed to update banner" }
                        )
                    }
                    showBusBannerDialog = false
                }) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showBusBannerDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun LibraryScreen(uiState: MainUiState) {
    val context = LocalContext.current
    var query by remember { mutableStateOf("") }
    var catFilter by remember { mutableStateOf("All") }
    val cats = listOf("All", "Lecture", "Slide", "Book", "Handnote", "PDF")

    val filtered = remember(uiState.seed.resources, query, catFilter) {
        val q = query.trim().lowercase()
        uiState.seed.resources.filter { r ->
            val matchCat = catFilter == "All" || r.cat.equals(catFilter, ignoreCase = true)
            val matchQ = q.isBlank() || r.title.lowercase().contains(q) || r.course.lowercase().contains(q) || r.desc.lowercase().contains(q)
            matchCat && matchQ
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
                    uiState.t("Course Library & Notes", "লাইব্রেরি ও নোটস"),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
            }
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(uiState.t("Search slides, books, handnotes…", "স্লাইড, বই বা হ্যান্ডনোট খুঁজুন…")) },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(cats) { c ->
                        FilterChip(selected = catFilter == c, onClick = { catFilter = c }, label = { Text(c) })
                    }
                }
            }
            if (filtered.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.AutoMirrored.Outlined.MenuBook, contentDescription = null, modifier = Modifier.size(36.dp))
                            Spacer(Modifier.height(8.dp))
                            Text(
                                uiState.t(
                                    "No resources uploaded for this filter yet. Share notes via the Community Help Desk!",
                                    "এই বিভাগে এখনো কোনো নোট যোগ হয়নি। কমিউনিটি হেল্প ডেস্ক থেকে নোট শেয়ার করুন!"
                                )
                            )
                        }
                    }
                }
            } else {
                items(filtered, key = { it.id.ifBlank { it.title } }) { res ->
                    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("${res.course} · ${res.cat}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(res.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                if (res.desc.isNotBlank()) Text(res.desc, style = MaterialTheme.typography.bodySmall)
                            }
                            if (res.url.isNotBlank()) {
                                FilledTonalButton(onClick = { ExportUtils.openExternalUrl(context, res.url) }) {
                                    Icon(Icons.AutoMirrored.Outlined.OpenInNew, contentDescription = "Open resource")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
