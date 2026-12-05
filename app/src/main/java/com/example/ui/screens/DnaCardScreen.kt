package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.FlipCameraAndroid
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.theme.GenesisThemeTokens
import com.example.util.ExportUtils
import com.example.util.QrGenerator
import java.nio.charset.StandardCharsets

private val BLOOD_GROUPS = listOf("A+", "A-", "B+", "B-", "O+", "O-", "AB+", "AB-")

@Composable
fun DnaCardScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val context = LocalContext.current
    val ext = GenesisThemeTokens.extended
    val card = uiState.prefs.dnaCard

    var flipped by remember { mutableStateOf(false) }
    val rotation by animateFloatAsState(
        targetValue = if (flipped) 180f else 0f,
        animationSpec = tween(durationMillis = 480),
        label = "dna_flip"
    )

    var studentMenu by remember { mutableStateOf(false) }
    var districtMenu by remember { mutableStateOf(false) }
    var resMenu by remember { mutableStateOf(false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) viewModel.updateDnaCard { it.copy(photoUri = uri.toString()) }
    }

    val effectiveResidence = if (card.residence == "__CUSTOM__") card.residenceCustom.ifBlank { "Sylhet" } else card.residence
    val dnaSequence = remember(card.name, card.regNo, card.bloodGroup) {
        encodeTextToDna("${card.regNo}|${card.name}|${card.bloodGroup}")
    }
    val gcPercent = remember(dnaSequence) {
        if (dnaSequence.isEmpty()) 0
        else (dnaSequence.count { it == 'G' || it == 'C' } * 100) / dnaSequence.length
    }
    val qrBmp = remember(card.regNo, card.name, card.bloodGroup) {
        QrGenerator.generateBitmap("GEB22|${card.regNo}|${card.name}|${card.bloodGroup}", 320)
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
                            uiState.t("GEB DNA Identity Card", "GEB ডিএনএ আইডি কার্ড"),
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            uiState.t("Tap card to flip · UV gel band & QR encoded", "কার্ডে ট্যাপ করে উল্টান · QR ও DNA সিকোয়েন্স"),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Button(
                        onClick = {
                            val bmp = renderDnaCardBitmap(
                                regNo = card.regNo,
                                name = card.name,
                                bloodGroup = card.bloodGroup,
                                district = card.homeDistrict,
                                residence = effectiveResidence,
                                mobile = card.mobile,
                                dnaSeq = dnaSequence,
                                gcPct = gcPercent,
                                isBanner = card.aspect != "1:1",
                                bgCol = ext.dnaBgDark.toArgb(),
                                laneCol = ext.dnaLane.toArgb(),
                                baseACol = ext.baseA.toArgb(),
                                baseTCol = ext.baseT.toArgb(),
                                baseGCol = ext.baseG.toArgb(),
                                baseCCol = ext.baseC.toArgb(),
                                goldCol = ext.accentGold.toArgb()
                            )
                            ExportUtils.shareBitmapPng(context, bmp, "GENESIS22_${card.regNo}_DNA_Card.png", "Share DNA ID Card")
                        },
                        modifier = Modifier.testTag("dna_export_png_btn")
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("PNG")
                    }
                }
            }

            // 3D Flippable Card
            item {
                val aspect = if (card.aspect == "1:1") 1.15f else 1.75f
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(aspect)
                        .graphicsLayer {
                            rotationY = rotation
                            cameraDistance = 12f * density
                        }
                        .clip(RoundedCornerShape(22.dp))
                        .clickable { flipped = !flipped }
                        .testTag("dna_card_preview")
                ) {
                    if (rotation <= 90f) {
                        // Front Face
                        Surface(
                            color = ext.dnaBgDark,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text("GENESIS 22 · SUST GEB", color = ext.accentGold, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                        Text("DNA IDENTITY BARCODE", color = ext.baseA, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Surface(color = ext.dnaLane, shape = RoundedCornerShape(8.dp)) {
                                        Text(
                                            text = "Blood ${card.bloodGroup}",
                                            color = ext.baseT,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                        )
                                    }
                                }

                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                                    if (card.photoUri.isNotBlank()) {
                                        AsyncImage(
                                            model = card.photoUri,
                                            contentDescription = card.name,
                                            modifier = Modifier
                                                .size(64.dp)
                                                .clip(CircleShape),
                                            contentScale = ContentScale.Crop
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(card.name.ifBlank { "STUDENT NAME" }, color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                                        Text("Reg. No: ${card.regNo}", color = ext.baseG, fontFamily = FontFamily.Monospace, fontSize = 13.sp)
                                        Text("${card.homeDistrict} · $effectiveResidence", color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 12.sp)
                                        if (card.mobile.isNotBlank()) {
                                            Text("Mob: ${card.mobile}", color = androidx.compose.ui.graphics.Color.LightGray, fontSize = 12.sp)
                                        }
                                    }
                                }

                                // Electrophoresis UV Gel Band Visualizer
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Canvas(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(48.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(ext.dnaLane)
                                    ) {
                                        val count = dnaSequence.length.coerceAtMost(64)
                                        if (count > 0) {
                                            val colW = size.width / count
                                            for (i in 0 until count) {
                                                val base = dnaSequence[i]
                                                val bandColor = when (base) {
                                                    'A' -> ext.baseA
                                                    'T' -> ext.baseT
                                                    'G' -> ext.baseG
                                                    else -> ext.baseC
                                                }
                                                val laneY = when (base) {
                                                    'A' -> size.height * 0.14f
                                                    'T' -> size.height * 0.36f
                                                    'G' -> size.height * 0.58f
                                                    else -> size.height * 0.80f
                                                }
                                                drawRect(
                                                    color = bandColor,
                                                    topLeft = Offset(i * colW + 1f, laneY),
                                                    size = Size((colW - 2f).coerceAtLeast(2f), 5f)
                                                )
                                            }
                                        }
                                    }
                                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                        Text(
                                            text = "5'-${dnaSequence.take(22)}...-3'",
                                            color = ext.baseA,
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 10.sp
                                        )
                                        Text("GC: $gcPercent%", color = ext.accentGold, fontFamily = FontFamily.Monospace, fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    } else {
                        // Back Face (un-mirror with rotationY = 180f)
                        Surface(
                            color = ext.dnaBgDark,
                            shape = RoundedCornerShape(22.dp),
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer { rotationY = 180f }
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Text("VERIFICATION QR · GENESIS 22", color = ext.accentGold, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                Spacer(Modifier.height(10.dp))
                                Image(
                                    bitmap = qrBmp.asImageBitmap(),
                                    contentDescription = stringResource(R.string.cd_qr_code),
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                )
                                Spacer(Modifier.height(10.dp))
                                Text("${card.name} · ${card.regNo}", color = androidx.compose.ui.graphics.Color.White, style = MaterialTheme.typography.bodySmall)
                                Text("Tap card to flip back", color = ext.baseG, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { flipped = !flipped }) {
                        Icon(Icons.Outlined.FlipCameraAndroid, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(uiState.t("Flip Card", "কার্ড ঘোরান"))
                    }
                    FilterChip(
                        selected = card.aspect == "1:1",
                        onClick = { viewModel.updateDnaCard { it.copy(aspect = "1:1") } },
                        label = { Text("Square Card") }
                    )
                    FilterChip(
                        selected = card.aspect != "1:1",
                        onClick = { viewModel.updateDnaCard { it.copy(aspect = "1500x500") } },
                        label = { Text("Wide Banner") }
                    )
                }
            }

            // Form inputs
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box {
                                OutlinedButton(onClick = { studentMenu = true }) { Text("Select Batch Student") }
                                DropdownMenu(expanded = studentMenu, onDismissRequest = { studentMenu = false }) {
                                    StaticDatasets.GEB_STUDENTS.forEach { st ->
                                        DropdownMenuItem(
                                            text = { Text("${st.name} (${st.regNo.takeLast(3)})") },
                                            onClick = {
                                                viewModel.updateDnaCard { it.copy(name = st.name, regNo = st.regNo) }
                                                studentMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                            OutlinedButton(onClick = {
                                photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                            }) {
                                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Photo")
                            }
                        }

                        OutlinedTextField(
                            value = card.name,
                            onValueChange = { v -> viewModel.updateDnaCard { it.copy(name = v) } },
                            label = { Text("Student Name") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedTextField(
                            value = card.regNo,
                            onValueChange = { v -> viewModel.updateDnaCard { it.copy(regNo = v) } },
                            label = { Text("Registration No.") },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Text("Blood Group", style = MaterialTheme.typography.labelMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BLOOD_GROUPS.take(4).forEach { bg ->
                                FilterChip(selected = card.bloodGroup == bg, onClick = { viewModel.updateDnaCard { it.copy(bloodGroup = bg) } }, label = { Text(bg) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            BLOOD_GROUPS.drop(4).forEach { bg ->
                                FilterChip(selected = card.bloodGroup == bg, onClick = { viewModel.updateDnaCard { it.copy(bloodGroup = bg) } }, label = { Text(bg) })
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(onClick = { districtMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("District: ${card.homeDistrict}")
                                }
                                DropdownMenu(expanded = districtMenu, onDismissRequest = { districtMenu = false }) {
                                    StaticDatasets.BD_DISTRICTS.forEach { d ->
                                        DropdownMenuItem(text = { Text(d) }, onClick = {
                                            viewModel.updateDnaCard { it.copy(homeDistrict = d) }
                                            districtMenu = false
                                        })
                                    }
                                }
                            }
                            Box(modifier = Modifier.weight(1f)) {
                                OutlinedButton(onClick = { resMenu = true }, modifier = Modifier.fillMaxWidth()) {
                                    Text("Stay: $effectiveResidence")
                                }
                                DropdownMenu(expanded = resMenu, onDismissRequest = { resMenu = false }) {
                                    StaticDatasets.SYLHET_RESIDENCES.forEach { r ->
                                        DropdownMenuItem(
                                            text = { Text(if (r == "__CUSTOM__") "Custom Address…" else r) },
                                            onClick = {
                                                viewModel.updateDnaCard { it.copy(residence = r) }
                                                resMenu = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                        if (card.residence == "__CUSTOM__") {
                            OutlinedTextField(
                                value = card.residenceCustom,
                                onValueChange = { v -> viewModel.updateDnaCard { it.copy(residenceCustom = v) } },
                                label = { Text("Custom Sylhet Residence") },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        OutlinedTextField(
                            value = card.mobile,
                            onValueChange = { v -> viewModel.updateDnaCard { it.copy(mobile = v) } },
                            label = { Text("Mobile (optional)") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }
        }
    }
}

private fun encodeTextToDna(input: String): String {
    val bytes = input.toByteArray(StandardCharsets.UTF_8)
    val bases = charArrayOf('A', 'C', 'G', 'T')
    val sb = StringBuilder(bytes.size * 4)
    for (b in bytes) {
        val v = b.toInt() and 0xFF
        sb.append(bases[(v ushr 6) and 3])
        sb.append(bases[(v ushr 4) and 3])
        sb.append(bases[(v ushr 2) and 3])
        sb.append(bases[v and 3])
    }
    return sb.toString()
}

private fun renderDnaCardBitmap(
    regNo: String,
    name: String,
    bloodGroup: String,
    district: String,
    residence: String,
    mobile: String,
    dnaSeq: String,
    gcPct: Int,
    isBanner: Boolean,
    bgCol: Int,
    laneCol: Int,
    baseACol: Int,
    baseTCol: Int,
    baseGCol: Int,
    baseCCol: Int,
    goldCol: Int
): Bitmap {
    val w = if (isBanner) 1500 else 1080
    val h = if (isBanner) 500 else 1080
    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    canvas.drawColor(bgCol)

    val pad = 64f
    val borderP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = goldCol
        style = Paint.Style.STROKE
        strokeWidth = 4f
    }
    canvas.drawRoundRect(RectF(28f, 28f, w - 28f, h - 28f), 32f, 32f, borderP)

    val titleP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = goldCol
        textSize = 34f
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText("GENESIS 22 · SUST GEB · DNA ID CARD", pad, 95f, titleP)

    val nameP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = android.graphics.Color.WHITE
        textSize = 52f
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText(name, pad, 190f, nameP)

    val metaP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = baseGCol
        textSize = 32f
        typeface = Typeface.MONOSPACE
    }
    canvas.drawText("Reg: $regNo   |   Blood: $bloodGroup", pad, 245f, metaP)
    metaP.color = android.graphics.Color.LTGRAY
    metaP.typeface = Typeface.DEFAULT
    canvas.drawText("$district · $residence${if (mobile.isNotBlank()) " · $mobile" else ""}", pad, 295f, metaP)

    val gelTop = h - 170f
    val gelBottom = h - 75f
    val gelBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = laneCol }
    canvas.drawRoundRect(RectF(pad, gelTop, w - pad, gelBottom), 14f, 14f, gelBg)

    val count = dnaSeq.length.coerceAtMost(72)
    if (count > 0) {
        val colW = (w - 2 * pad) / count
        val bandP = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until count) {
            val ch = dnaSeq[i]
            bandP.color = when (ch) {
                'A' -> baseACol
                'T' -> baseTCol
                'G' -> baseGCol
                else -> baseCCol
            }
            val laneY = gelTop + when (ch) {
                'A' -> 12f
                'T' -> 34f
                'G' -> 56f
                else -> 76f
            }
            canvas.drawRect(pad + i * colW + 2f, laneY, pad + (i + 1) * colW - 2f, laneY + 8f, bandP)
        }
    }

    val seqP = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = baseACol
        textSize = 22f
        typeface = Typeface.MONOSPACE
    }
    canvas.drawText("5'-${dnaSeq.take(36)}...-3'   GC: $gcPct%", pad, h - 42f, seqP)
    return bmp
}
