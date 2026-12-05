package com.example.ui.screens

import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material.icons.outlined.Receipt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.GebStudent
import com.example.data.static.StaticDatasets
import com.example.ui.state.MainUiState
import com.example.ui.state.MainViewModel
import com.example.ui.state.t
import com.example.ui.theme.GenesisThemeTokens
import com.example.util.QrGenerator

@Composable
fun FundsScreen(
    uiState: MainUiState,
    viewModel: MainViewModel
) {
    val clipboard = LocalClipboardManager.current
    val ext = GenesisThemeTokens.extended
    val funds = uiState.funds
    val cfg = funds.config

    val totalCollected = remember(funds.contributions) { funds.contributions.sumOf { it.amount } }
    val totalSpent = remember(funds.expenses) { funds.expenses.sumOf { it.amount } }
    val balance = totalCollected - totalSpent
    val batchTarget = if (cfg.totalBatchTarget > 0) cfg.totalBatchTarget else cfg.targetPerStudent * StaticDatasets.GEB_STUDENTS.size

    var activeTab by remember { mutableIntStateOf(0) } // 0=Ledger, 1=Expenses, 2=Activity
    var statusFilter by remember { mutableStateOf("All") } // All, Paid, Partial, Due
    var query by remember { mutableStateOf("") }
    var selectedStudent by remember { mutableStateOf<GebStudent?>(null) }
    var showQrDialog by remember { mutableStateOf(false) }
    var showAddDeposit by remember { mutableStateOf(false) }
    var showAddExpense by remember { mutableStateOf(false) }
    var showConfigDialog by remember { mutableStateOf(false) }
    var statusBanner by remember { mutableStateOf<String?>(null) }

    val contribByReg = remember(funds.contributions) {
        funds.contributions.groupBy { it.regNo }
    }

    val filteredStudents = remember(StaticDatasets.GEB_STUDENTS, contribByReg, cfg.targetPerStudent, statusFilter, query) {
        val q = query.trim().lowercase()
        StaticDatasets.GEB_STUDENTS.filter { st ->
            val paid = contribByReg[st.regNo].orEmpty().sumOf { it.amount }
            val status = when {
                cfg.targetPerStudent <= 0 -> if (paid > 0) "Paid" else "Due"
                paid >= cfg.targetPerStudent -> "Paid"
                paid > 0 -> "Partial"
                else -> "Due"
            }
            val matchStatus = statusFilter == "All" || status == statusFilter
            val matchQ = q.isBlank() || st.name.lowercase().contains(q) || st.regNo.contains(q)
            matchStatus && matchQ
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
                        Text(cfg.fundTitle, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Text(cfg.semesterLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(
                        onClick = { showQrDialog = true },
                        modifier = Modifier.testTag("funds_pay_qr_btn")
                    ) {
                        Icon(Icons.Outlined.QrCode2, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(uiState.t("Pay / QR", "পেমেন্ট QR"))
                    }
                }
            }

            if (!statusBanner.isNullOrBlank()) {
                item {
                    Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(statusBanner.orEmpty(), modifier = Modifier.padding(12.dp))
                    }
                }
            }

            // KPI Summary Card
            item {
                ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            FundKpi("Collected", "৳$totalCollected")
                            FundKpi("Spent", "৳$totalSpent")
                            FundKpi("Balance", "৳$balance")
                        }
                        if (batchTarget > 0) {
                            val prog = (totalCollected.toFloat() / batchTarget.toFloat()).coerceIn(0f, 1f)
                            LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth())
                            Text(
                                "Target ৳$batchTarget (${(prog * 100).toInt()}%)",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            // Admin toolbar
            if (uiState.isAdmin) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        item {
                            Button(onClick = { showAddDeposit = true }) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Deposit")
                            }
                        }
                        item {
                            FilledTonalButton(onClick = { showAddExpense = true }) {
                                Icon(Icons.Outlined.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Expense")
                            }
                        }
                        item {
                            OutlinedButton(onClick = { showConfigDialog = true }) {
                                Icon(Icons.Outlined.Settings, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Fund Config")
                            }
                        }
                    }
                }
            }

            // Tabs
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = activeTab == 0, onClick = { activeTab = 0 }, label = { Text(uiState.t("Student Ledger", "শিক্ষার্থী তালিকা")) })
                    FilterChip(selected = activeTab == 1, onClick = { activeTab = 1 }, label = { Text("${uiState.t("Expenses", "খরচ")} (${funds.expenses.size})") })
                    FilterChip(selected = activeTab == 2, onClick = { activeTab = 2 }, label = { Text(uiState.t("Activity", "লেনদেন")) })
                }
            }

            when (activeTab) {
                0 -> {
                    item {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { query = it },
                            placeholder = { Text(uiState.t("Search student or Reg. No…", "নাম বা রেজি নম্বর খুঁজুন…")) },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("All", "Paid", "Partial", "Due").forEach { s ->
                                FilterChip(selected = statusFilter == s, onClick = { statusFilter = s }, label = { Text(s) })
                            }
                        }
                    }
                    items(filteredStudents, key = { it.regNo }) { student ->
                        val items = contribByReg[student.regNo].orEmpty()
                        val paid = items.sumOf { it.amount }
                        val status = when {
                            cfg.targetPerStudent <= 0 -> if (paid > 0) "Paid" else "Due"
                            paid >= cfg.targetPerStudent -> "Paid"
                            paid > 0 -> "Partial"
                            else -> "Due"
                        }
                        ElevatedCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedStudent = student }
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(student.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(student.regNo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("৳$paid", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Surface(
                                        color = when (status) {
                                            "Paid" -> MaterialTheme.colorScheme.secondaryContainer
                                            "Partial" -> MaterialTheme.colorScheme.tertiaryContainer
                                            else -> MaterialTheme.colorScheme.surfaceVariant
                                        },
                                        shape = RoundedCornerShape(6.dp)
                                    ) {
                                        Text(status, style = MaterialTheme.typography.labelSmall, modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp))
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    if (funds.expenses.isEmpty()) {
                        item { Text(uiState.t("No expenses logged yet.", "এখনো কোনো খরচ যোগ হয়নি।"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        items(funds.expenses, key = { it.id }) { e ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(e.title, fontWeight = FontWeight.Bold)
                                        Text("${e.category} · ${e.spentDate} · ${e.spentBy}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("-৳${e.amount}", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                else -> {
                    if (funds.contributions.isEmpty()) {
                        item { Text(uiState.t("No deposits recorded yet.", "এখনো কোনো জমা রেকর্ড নেই।"), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                    } else {
                        items(funds.contributions, key = { it.id }) { c ->
                            ElevatedCard(modifier = Modifier.fillMaxWidth()) {
                                Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(c.studentName, fontWeight = FontWeight.Bold)
                                        Text("${c.regNo} · ${c.method} · ${c.paidDate}", style = MaterialTheme.typography.bodySmall)
                                    }
                                    Text("+৳${c.amount}", style = MaterialTheme.typography.titleMedium, color = ext.success, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showQrDialog) {
        val qrBmp = remember(cfg.bkashNumber) {
            QrGenerator.generateBitmap("bKash:${cfg.bkashNumber}|Nagad:${cfg.nagadNumber}|GEB22", 340)
        }
        AlertDialog(
            onDismissRequest = { showQrDialog = false },
            title = { Text("Batch Fund Payment") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Image(
                        bitmap = qrBmp.asImageBitmap(),
                        contentDescription = stringResource(R.string.cd_qr_code),
                        modifier = Modifier.size(180.dp)
                    )
                    Surface(color = ext.bkashPink.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("bKash (${cfg.bkashType})", style = MaterialTheme.typography.labelMedium, color = ext.bkashPink, fontWeight = FontWeight.Bold)
                                Text(cfg.bkashNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { clipboard.setText(AnnotatedString(cfg.bkashNumber)) }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy bKash number")
                            }
                        }
                    }
                    Surface(color = ext.nagadOrange.copy(alpha = 0.12f), shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text("Nagad (${cfg.nagadType})", style = MaterialTheme.typography.labelMedium, color = ext.nagadOrange, fontWeight = FontWeight.Bold)
                                Text(cfg.nagadNumber, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                            IconButton(onClick = { clipboard.setText(AnnotatedString(cfg.nagadNumber)) }) {
                                Icon(Icons.Outlined.ContentCopy, contentDescription = "Copy Nagad number")
                            }
                        }
                    }
                    if (cfg.paymentNote.isNotBlank()) {
                        Text(cfg.paymentNote, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showQrDialog = false }) { Text("Done") } }
        )
    }

    if (selectedStudent != null) {
        val st = selectedStudent!!
        val list = contribByReg[st.regNo].orEmpty()
        AlertDialog(
            onDismissRequest = { selectedStudent = null },
            icon = { Icon(Icons.Outlined.Receipt, contentDescription = null) },
            title = { Text(st.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Reg. No: ${st.regNo}", style = MaterialTheme.typography.labelMedium)
                    Text("Total Paid: ৳${list.sumOf { it.amount }}", fontWeight = FontWeight.Bold)
                    if (list.isEmpty()) {
                        Text("No contributions recorded yet.", style = MaterialTheme.typography.bodySmall)
                    } else {
                        list.forEach { c ->
                            Text("• ৳${c.amount} via ${c.method} (${c.paidDate}) ${c.trxId}", style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            },
            confirmButton = { TextButton(onClick = { selectedStudent = null }) { Text("Close") } }
        )
    }

    if (showAddDeposit) {
        var selectedIdx by remember { mutableIntStateOf(0) }
        var amountStr by remember { mutableStateOf("") }
        var method by remember { mutableStateOf("bKash") }
        var trx by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        val st = StaticDatasets.GEB_STUDENTS[selectedIdx]
        AlertDialog(
            onDismissRequest = { showAddDeposit = false },
            title = { Text("Add Fund Deposit") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Text("${st.name} (${st.regNo.takeLast(3)})", modifier = Modifier.weight(1f), fontWeight = FontWeight.Medium)
                        TextButton(onClick = { selectedIdx = (selectedIdx + 1) % StaticDatasets.GEB_STUDENTS.size }) { Text("Next") }
                    }
                    OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount (৳) *") }, modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("bKash", "Nagad", "Cash").forEach { m ->
                            FilterChip(selected = method == m, onClick = { method = m }, label = { Text(m) })
                        }
                    }
                    OutlinedTextField(value = trx, onValueChange = { trx = it }, label = { Text("TrxID (optional)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (amt > 0) {
                        viewModel.addFundContribution(st.regNo, st.name, amt, method, trx, note) { res ->
                            statusBanner = res.fold(onSuccess = { "Deposit recorded!" }, onFailure = { it.localizedMessage ?: "Error" })
                        }
                        showAddDeposit = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddDeposit = false }) { Text("Cancel") } }
        )
    }

    if (showAddExpense) {
        var title by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("ইভেন্ট") }
        var amountStr by remember { mutableStateOf("") }
        var spentBy by remember { mutableStateOf("") }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAddExpense = false },
            title = { Text("Add Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense title *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = amountStr, onValueChange = { amountStr = it }, label = { Text("Amount (৳) *") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = spentBy, onValueChange = { spentBy = it }, label = { Text("Spent by") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Note") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val amt = amountStr.toLongOrNull() ?: 0L
                    if (title.isNotBlank() && amt > 0) {
                        viewModel.addFundExpense(title, category, amt, spentBy, note) { res ->
                            statusBanner = res.fold(onSuccess = { "Expense recorded!" }, onFailure = { it.localizedMessage ?: "Error" })
                        }
                        showAddExpense = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAddExpense = false }) { Text("Cancel") } }
        )
    }

    if (showConfigDialog) {
        var title by remember { mutableStateOf(cfg.fundTitle) }
        var perStudent by remember { mutableStateOf(cfg.targetPerStudent.toString()) }
        var bkash by remember { mutableStateOf(cfg.bkashNumber) }
        var nagad by remember { mutableStateOf(cfg.nagadNumber) }
        AlertDialog(
            onDismissRequest = { showConfigDialog = false },
            title = { Text("Fund Settings") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Fund Title") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = perStudent, onValueChange = { perStudent = it }, label = { Text("Per-Student Target (৳)") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = bkash, onValueChange = { bkash = it }, label = { Text("bKash Number") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = nagad, onValueChange = { nagad = it }, label = { Text("Nagad Number") }, modifier = Modifier.fillMaxWidth())
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.updateFundConfig(
                        cfg.copy(
                            fundTitle = title.trim(),
                            targetPerStudent = perStudent.toLongOrNull() ?: 0L,
                            bkashNumber = bkash.trim(),
                            nagadNumber = nagad.trim()
                        )
                    ) { res ->
                        statusBanner = res.fold(onSuccess = { "Fund config updated!" }, onFailure = { it.localizedMessage ?: "Error" })
                    }
                    showConfigDialog = false
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showConfigDialog = false }) { Text("Cancel") } }
        )
    }
}

@Composable
private fun FundKpi(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
    }
}
