package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.theme.CoverPalettes
import com.example.util.ExportUtils

private val COVER_TEMPLATES = listOf(
    "classic-clean" to "Classic Clean",
    "emerald-crest-banner" to "Crest Banner",
    "molecular-hexagon-lab" to "Hexagon Lab",
    "swiss-grid-minimal" to "Swiss Grid",
    "royal-gold-doubleframe" to "Double Frame",
    "modern-split-sidebar" to "Split Sidebar",
    "academic-ribbon-crest" to "Ribbon Crest",
    "lab-blueprint-technical" to "Lab Blueprint",
    "serif-editorial-monograph" to "Serif Monograph",
    "minimal-mono-stripe" to "Mono Stripe"
)

private val COVER_TYPES = listOf("Lab Report", "Assignment", "Project Report")
private val FONT_PAIRS = listOf(
    "serif" to "Academic Serif",
    "modern" to "Modern Sans",
    "technical" to "Lab Mono",
    "editorial" to "Editorial",
    "classic" to "Classic Print"
)

@Composable
fun CoverMakerScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val cm = uiState.prefs.coverMaker
    val palette = CoverPalettes.byId(cm.themePalette)
    val allCourses = remember(uiState.seed.curriculum) {
        uiState.seed.curriculum.flatMap { it.courses }
    }

    var studentMenu by remember { mutableStateOf(false) }
    var teacherMenu by remember { mutableStateOf(false) }
    var courseMenu by remember { mutableStateOf(false) }

    val logoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.updateCoverMaker { it.copy(customLogoUri = uri.toString()) }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        LazyColumn(
            modifier = Modifier
                .widthIn(max = 840.dp)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            uiState.t("Cover Page Studio (A4 PDF)", "কভার পেজ মেকার (A4 PDF)"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            uiState.t("10 academic layouts · 5 palettes · instant PDF share", "১০টি ডিজাইন · ৫টি কালার থিম · সরাসরি PDF"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            val crestBmp: Bitmap? = try {
                                if (cm.customLogoUri.isNotBlank()) {
                                    context.contentResolver.openInputStream(Uri.parse(cm.customLogoUri))?.use {
                                        BitmapFactory.decodeStream(it)
                                    }
                                } else {
                                    BitmapFactory.decodeResource(context.resources, R.drawable.img_sust_crest)
                                }
                            } catch (_: Exception) {
                                BitmapFactory.decodeResource(context.resources, R.drawable.img_sust_crest)
                            }
                            ExportUtils.exportAndShareCoverPdf(
                                context = context,
                                state = cm,
                                crestBitmap = crestBmp,
                                primaryColorInt = palette.primary.toArgb(),
                                secondaryColorInt = palette.secondary.toArgb(),
                                accentWarmInt = palette.accentWarm.toArgb(),
                                pageBgInt = palette.pageBg.toArgb(),
                                cardBgInt = palette.cardBg.toArgb(),
                                isDarkCard = palette.isDarkCard
                            )
                        },
                        modifier = Modifier.testTag("cover_export_pdf_btn")
                    ) {
                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PDF")
                    }
                }
            }

            // Live A4 Preview Card
            item {
                val previewFont = when (cm.fontPair) {
                    "technical" -> FontFamily.Monospace
                    "modern" -> FontFamily.SansSerif
                    else -> FontFamily.Serif
                }
                val isBannerHeader = cm.designId == "emerald-crest-banner" || cm.designId == "molecular-hexagon-lab"
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = palette.pageBg,
                    shadowElevation = 6.dp,
                    border = BorderStroke(2.dp, palette.primary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(595f / 842f)
                ) {
                    Row(modifier = Modifier.fillMaxSize()) {
                        if (cm.designId == "modern-split-sidebar" || cm.designId == "minimal-mono-stripe") {
                            Box(
                                modifier = Modifier
                                    .width(if (cm.designId == "modern-split-sidebar") 26.dp else 10.dp)
                                    .fillMaxHeight()
                                    .background(palette.primary)
                            )
                        }
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .padding(
                                    start = if (cm.bindingShift) 24.dp else 14.dp,
                                    end = 14.dp,
                                    top = 14.dp,
                                    bottom = 14.dp
                                )
                                .border(1.dp, palette.accentWarm, RoundedCornerShape(6.dp)),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            // Top Header
                            Surface(
                                color = if (isBannerHeader) palette.primary else Color.Transparent,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = cm.universityName,
                                        color = if (isBannerHeader) Color.White else palette.primary,
                                        fontFamily = previewFont,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Department of ${cm.department}",
                                        color = if (isBannerHeader) Color.White.copy(alpha = 0.9f) else palette.secondary,
                                        fontFamily = previewFont,
                                        fontSize = 10.sp,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${cm.session} · ${cm.semester}",
                                        color = if (isBannerHeader) Color.White.copy(alpha = 0.8f) else palette.secondary,
                                        fontSize = 9.sp
                                    )
                                }
                            }

                            // Crest
                            if (cm.customLogoUri.isNotBlank()) {
                                AsyncImage(
                                    model = cm.customLogoUri,
                                    contentDescription = stringResource(R.string.cd_sust_crest),
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentScale = ContentScale.Fit
                                )
                            } else {
                                Image(
                                    painter = painterResource(R.drawable.img_sust_crest),
                                    contentDescription = stringResource(R.string.cd_sust_crest),
                                    modifier = Modifier.size(52.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            // Document Type & Course Box
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = cm.coverType.uppercase(),
                                    color = palette.primary,
                                    fontFamily = previewFont,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 18.sp
                                )
                                HorizontalDivider(
                                    color = palette.accentWarm,
                                    thickness = 2.dp,
                                    modifier = Modifier
                                        .width(110.dp)
                                        .padding(vertical = 4.dp)
                                )
                                Surface(
                                    color = palette.cardBg,
                                    border = BorderStroke(1.dp, palette.secondary),
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 6.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = cm.courseCode,
                                            color = palette.secondary,
                                            fontFamily = FontFamily.Monospace,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                        Text(
                                            text = cm.courseName,
                                            color = palette.primary,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.sp,
                                            textAlign = TextAlign.Center
                                        )
                                        Spacer(Modifier.height(4.dp))
                                        val topicLine = if (cm.coverType == "Assignment") {
                                            cm.assignmentName.ifBlank { "Assignment Topic" }
                                        } else {
                                            "Exp ${cm.experimentNo}: ${cm.experimentName.ifBlank { "Experiment Title" }}"
                                        }
                                        Text(topicLine, fontSize = 11.sp, textAlign = TextAlign.Center, color = Color.DarkGray)
                                    }
                                }
                            }

                            // Submitted To / By footer
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("SUBMITTED TO", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                    Text(cm.teacherName.ifBlank { "Instructor" }, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, color = Color.Black)
                                    Text(cm.teacherDesignation, fontSize = 9.sp, color = Color.DarkGray)
                                    if (cm.hasCoTeacher && cm.coTeacherName.isNotBlank()) {
                                        Text("& ${cm.coTeacherName}", fontSize = 9.sp, color = Color.Black)
                                    }
                                }
                                Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                                    Text("SUBMITTED BY", color = palette.primary, fontWeight = FontWeight.Bold, fontSize = 9.sp)
                                    Text(cm.studentName.ifBlank { "Student Name" }, fontWeight = FontWeight.SemiBold, fontSize = 10.sp, color = Color.Black)
                                    Text("Reg: ${cm.registrationNo.ifBlank { "2025512110xx" }}", fontSize = 9.sp, color = Color.DarkGray)
                                    Text("Group: ${cm.group}", fontSize = 9.sp, color = Color.DarkGray)
                                }
                            }
                        }
                    }
                }
            }

            // Design Controls
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(uiState.t("Template & Style", "ডিজাইন ও রঙ"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(COVER_TEMPLATES) { (id, label) ->
                                FilterChip(
                                    selected = cm.designId == id,
                                    onClick = { viewModel.updateCoverMaker { it.copy(designId = id) } },
                                    label = { Text(label) }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(CoverPalettes.ALL) { pal ->
                                FilterChip(
                                    selected = cm.themePalette == pal.id,
                                    onClick = { viewModel.updateCoverMaker { it.copy(themePalette = pal.id) } },
                                    label = { Text(pal.label) }
                                )
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(FONT_PAIRS) { (id, label) ->
                                FilterChip(
                                    selected = cm.fontPair == id,
                                    onClick = { viewModel.updateCoverMaker { it.copy(fontPair = id) } },
                                    label = { Text(label) }
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            COVER_TYPES.forEach { t ->
                                FilterChip(
                                    selected = cm.coverType == t,
                                    onClick = { viewModel.updateCoverMaker { it.copy(coverType = t) } },
                                    label = { Text(t) }
                                )
                            }
                        }
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(uiState.t("Left Binding Margin Shift", "বাইন্ডিং মার্জিন শিফট"))
                            Switch(
                                checked = cm.bindingShift,
                                onCheckedChange = { checked -> viewModel.updateCoverMaker { it.copy(bindingShift = checked) } }
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = {
                                logoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(uiState.t("Custom Crest", "কাস্টম লোগো"))
                            }
                            if (cm.customLogoUri.isNotBlank()) {
                                TextButton(onClick = { viewModel.updateCoverMaker { it.copy(customLogoUri = "") } }) {
                                    Text(uiState.t("Reset Crest", "SUST লোগো"))
                                }
                            }
                        }
                    }
                }
            }

            // Course, Student & Teacher Form Inputs
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(uiState.t("Cover Details", "তথ্য পূরণ করুন"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                        // Quick Pickers
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                OutlinedButton(onClick = { studentMenu = true }) { Text("Pick Student") }
                                DropdownMenu(expanded = studentMenu, onDismissRequest = { studentMenu = false }) {
                                    StaticDatasets.GEB_STUDENTS.forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text("${st.name} (${st.regNo.takeLast(3)})") },
                                            onClick = {
                                                viewModel.updateCoverMaker { it.copy(studentName = st.name, registrationNo = st.regNo) }
                                                studentMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            Box {
                                OutlinedButton(onClick = { courseMenu = true }) { Text("Pick Course") }
                                DropdownMenu(expanded = courseMenu, onDismissRequest = { courseMenu = false }) {
                                    allCourses.take(24).forEach { c ->
                                        DropdownMenuItem(
                                            text = { Text("${c.code} · ${c.title}") },
                                            onClick = {
                                                viewModel.updateCoverMaker { it.copy(courseCode = c.code, courseName = c.title) }
                                                courseMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            Box {
                                OutlinedButton(onClick = { teacherMenu = true }) { Text("Pick Teacher") }
                                DropdownMenu(expanded = teacherMenu, onDismissRequest = { teacherMenu = false }) {
                                    StaticDatasets.TEACHERS.forEach { t ->
                                        DropdownMenuItem(
                                            text = { Text(t.name) },
                                            onClick = {
                                                viewModel.updateCoverMaker { it.copy(teacherName = t.name, teacherDesignation = t.role) }
                                                teacherMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = cm.courseCode,
                            onValueChange = { v -> viewModel.updateCoverMaker { it.copy(courseCode = v) } },
                            label = { Text("Course Code") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = cm.courseName,
                            onValueChange = { v -> viewModel.updateCoverMaker { it.copy(courseName = v) } },
                            label = { Text("Course Title") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        if (cm.coverType == "Assignment") {
                            OutlinedTextField(
                                value = cm.assignmentName,
                                onValueChange = { v -> viewModel.updateCoverMaker { it.copy(assignmentName = v) } },
                                label = { Text("Assignment Topic") },
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cm.assignmentDate,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(assignmentDate = v) } },
                                    label = { Text("Assigned Date") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = cm.assignmentSubmissionDate,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(assignmentSubmissionDate = v) } },
                                    label = { Text("Submission Date") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cm.experimentNo,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(experimentNo = v) } },
                                    label = { Text("Exp No.") },
                                    modifier = Modifier.weight(0.35f)
                                )
                                OutlinedTextField(
                                    value = cm.experimentName,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(experimentName = v) } },
                                    label = { Text("Experiment / Project Name") },
                                    modifier = Modifier.weight(0.65f)
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = cm.experimentDate,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(experimentDate = v) } },
                                    label = { Text("Date Performed") },
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = cm.reportSubmissionDate,
                                    onValueChange = { v -> viewModel.updateCoverMaker { it.copy(reportSubmissionDate = v) } },
                                    label = { Text("Submission Date") },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = cm.studentName,
                            onValueChange = { v -> viewModel.updateCoverMaker { it.copy(studentName = v) } },
                            label = { Text("Student Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = cm.registrationNo,
                                onValueChange = { v -> viewModel.updateCoverMaker { it.copy(registrationNo = v) } },
                                label = { Text("Registration No.") },
                                modifier = Modifier.weight(1f)
                            )
                            OutlinedTextField(
                                value = cm.group,
                                onValueChange = { v -> viewModel.updateCoverMaker { it.copy(group = v) } },
                                label = { Text("Group") },
                                modifier = Modifier.weight(0.5f)
                            )
                        }
                        OutlinedTextField(
                            value = cm.teacherName,
                            onValueChange = { v -> viewModel.updateCoverMaker { it.copy(teacherName = v) } },
                            label = { Text("Teacher Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Include Co-Instructor")
                            Switch(checked = cm.hasCoTeacher, onCheckedChange = { c -> viewModel.updateCoverMaker { it.copy(hasCoTeacher = c) } })
                        }
                        if (cm.hasCoTeacher) {
                            OutlinedTextField(
                                value = cm.coTeacherName,
                                onValueChange = { v -> viewModel.updateCoverMaker { it.copy(coTeacherName = v) } },
                                label = { Text("Co-Instructor Name") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}
