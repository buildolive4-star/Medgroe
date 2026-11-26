package com.example.ui.admin

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState

// Pages 16 & 17: Billing & Payments Management
@Composable
fun AdminBillingPaymentsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onRecordPayment: (String, PaymentMethod) -> Unit,
    onToast: (String) -> Unit
) {
    val totalBilled = uiState.invoices.sumOf { it.totalAmountInr }
    val totalPaid = uiState.invoices.sumOf { it.paidAmountInr }
    val pending = (totalBilled - totalPaid).coerceAtLeast(0)

    Scaffold(topBar = { MediCareTopBar("Billing & Payments ERP", "Hospital Revenue Desk", onMenuClick = onOpenDrawer) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                Card(shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = MediTealDark), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth().padding(18.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column { Text("Total Billed", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f)); Text(formatInr(totalBilled), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold) }
                        Column { Text("Collected", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f)); Text(formatInr(totalPaid), style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold) }
                        Column { Text("Pending", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f)); Text(formatInr(pending), style = MaterialTheme.typography.titleMedium, color = MediWarningBg, fontWeight = FontWeight.Bold) }
                    }
                }
            }
            item { SectionHeader("Hospital Invoices") }
            items(uiState.invoices, key = { it.invoiceId }) { inv ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${inv.invoiceId} • ${inv.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Total: ${formatInr(inv.totalAmountInr)} • Due: ${formatInr(inv.outstandingAmountInr)}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        }
                        StatusPill(if (inv.isPaid) "Paid" else "Due", if (inv.isPaid) MediSuccessBg else MediWarningBg, if (inv.isPaid) MediSuccess else MediWarning)
                    }
                    if (!inv.isPaid) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onRecordPayment(inv.invoiceId, PaymentMethod.UPI) }, modifier = Modifier.weight(1f)) { Text("Record UPI Payment") }
                            OutlinedButton(onClick = { onToast("Printing Invoice ${inv.invoiceId} (Demo)") }) { Text("Print") }
                        }
                    }
                }
            }
            item { SectionHeader("Payment Transactions") }
            items(uiState.payments, key = { it.transactionId }) { pay ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${pay.transactionId} • ${pay.method.label}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${pay.invoiceTitle} • ${pay.date}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(formatInr(pay.amountInr), style = MaterialTheme.typography.titleSmall, color = MediSuccess, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Page 18: Pharmacy Management
@Composable
fun AdminPharmacyScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateStock: (String, Int) -> Unit,
    onAddMedicine: (String, String, String, Int, Int, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val lowStock = uiState.pharmacyStock.count { it.stockQty < 25 }
    val expired = uiState.pharmacyStock.count { it.isExpired }

    Scaffold(
        topBar = { MediCareTopBar("Pharmacy ERP", "Low Stock: $lowStock • Expired: $expired", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Med") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.pharmacyStock, key = { it.id }) { m ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(m.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Batch ${m.batchNumber} • ${m.manufacturer} • Exp: ${m.expiryDate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Stock: ${m.stockQty} units • MRP ${formatInr(m.sellingPriceInr)}", style = MaterialTheme.typography.bodySmall, color = MediTeal, fontWeight = FontWeight.SemiBold)
                        }
                        when {
                            m.isExpired -> StatusPill("Expired", MediDangerBg, MediDanger)
                            m.stockQty < 25 -> StatusPill("Low Stock", MediWarningBg, MediWarning)
                            else -> StatusPill("In Stock", MediSuccessBg, MediSuccess)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateStock(m.id, -5) }, modifier = Modifier.weight(1f)) { Text("Record Sale (-5)") }
                        Button(onClick = { onUpdateStock(m.id, +50) }, modifier = Modifier.weight(1f)) { Text("Restock (+50)") }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var batch by remember { mutableStateOf("MC-2609") }
        var mfr by remember { mutableStateOf("Cipla India") }
        var qty by remember { mutableStateOf("100") }
        var price by remember { mutableStateOf("120") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Pharmacy Medicine") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Medicine Name *") })
                    OutlinedTextField(value = batch, onValueChange = { batch = it }, label = { Text("Batch No") })
                    OutlinedTextField(value = mfr, onValueChange = { mfr = it }, label = { Text("Manufacturer") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Stock") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("MRP (₹)") }, modifier = Modifier.weight(1f))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) { onAddMedicine(name, batch, mfr, qty.toIntOrNull() ?: 50, price.toIntOrNull() ?: 100, "Dec 2028"); showAdd = false }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// Page 19 & 20: Laboratory & Inventory Management
@Composable
fun AdminLaboratoryScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateStatus: (String, String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Laboratory Management", "${uiState.labOrders.size} tests", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.labOrders, key = { it.id }) { lab ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${lab.testName} (${lab.id})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${lab.patientName} • ${lab.doctorName} • ${lab.priority.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(lab.status, MediTealSoft, MediTealDark)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Sample Collected", "Processing", "Completed").forEach { st ->
                            OutlinedButton(onClick = { onUpdateStatus(lab.id, st) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) {
                                Text(st.substringBefore(" "), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminInventoryScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateQty: (String, Int) -> Unit,
    onAddItem: (String, String, Int, String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { MediCareTopBar("Hospital Inventory", "${uiState.inventoryAssets.size} tracked items", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Asset") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.inventoryAssets, key = { it.id }) { item ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(item.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${item.category} • Supplier: ${item.supplier}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Stock: ${item.stockQty} ${item.unit}", style = MaterialTheme.typography.bodySmall, color = MediTeal, fontWeight = FontWeight.Bold)
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            OutlinedButton(onClick = { onUpdateQty(item.id, -1) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("-") }
                            Button(onClick = { onUpdateQty(item.id, +10) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("+10") }
                        }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Medical Supplies") }
        var supplier by remember { mutableStateOf("Medline India") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Inventory Item") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name *") })
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") })
                    OutlinedTextField(value = supplier, onValueChange = { supplier = it }, label = { Text("Supplier") })
                }
            },
            confirmButton = {
                Button(onClick = { if (name.isNotBlank()) { onAddItem(name, cat, 25, "Units", supplier); showAdd = false } }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// Pages 21 & 22: Emergency & Ambulance Fleet
@Composable
fun AdminEmergencyAmbulanceScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateAmbulance: (String, String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Emergency & Ambulance", "${uiState.ambulances.size} fleet vehicles", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item { SectionHeader("Active Emergency Cases") }
            items(uiState.emergencyAlerts, key = { it.id }) { a ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${a.patientName} • ${a.alertType}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusPill(a.status, MediDangerBg, MediDanger)
                    }
                    Text("${a.location} • ${a.time}", style = MaterialTheme.typography.bodySmall)
                }
            }
            item { SectionHeader("Ambulance Fleet Management") }
            items(uiState.ambulances, key = { it.id }) { amb ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${amb.vehicleNumber} (${amb.driverName})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${amb.driverPhone} • ${amb.location}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(
                            amb.status,
                            if (amb.status == "Available") MediSuccessBg else MediWarningBg,
                            if (amb.status == "Available") MediSuccess else MediWarning
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Available", "Dispatched", "Maintenance").forEach { st ->
                            OutlinedButton(onClick = { onUpdateAmbulance(amb.id, st) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 4.dp)) {
                                Text(st, style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Pages 24 & 25: Payroll & Hospital Expenses
@Composable
fun AdminPayrollExpensesScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onMarkPayrollPaid: (String) -> Unit,
    onAddExpense: (String, String, Int, String, String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var showAddExp by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { MediCareTopBar("Payroll & Expenses", "Hospital Finance", onBack = onBack) },
        floatingActionButton = {
            if (tab == 1) {
                ExtendedFloatingActionButton(onClick = { showAddExp = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Expense") }, containerColor = MediTeal, contentColor = Color.White)
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            TabRow(selectedTabIndex = tab) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Salary & Payroll") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Hospital Expenses") })
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (tab == 0) {
                    items(uiState.payrollList, key = { it.id }) { p ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${p.employeeName} (${p.employeeId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${p.department} • Basic ${formatInr(p.basicSalaryInr)} + Allow ${formatInr(p.allowancesInr)}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Net Salary: ${formatInr(p.netSalaryInr)}", style = MaterialTheme.typography.titleSmall, color = MediTeal, fontWeight = FontWeight.Bold)
                                }
                                if (p.paid) {
                                    StatusPill("Paid", MediSuccessBg, MediSuccess)
                                } else {
                                    Button(onClick = { onMarkPayrollPaid(p.id) }) { Text("Mark Paid") }
                                }
                            }
                        }
                    }
                } else {
                    items(uiState.expenses, key = { it.id }) { exp ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(exp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text("${exp.category} • ${exp.date} • ${exp.paymentMethod}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Text(formatInr(exp.amountInr), style = MaterialTheme.typography.titleSmall, color = MediDanger, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }
    if (showAddExp) {
        var title by remember { mutableStateOf("") }
        var cat by remember { mutableStateOf("Maintenance") }
        var amt by remember { mutableStateOf("15000") }
        AlertDialog(
            onDismissRequest = { showAddExp = false },
            title = { Text("Log Hospital Expense") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Expense Title *") })
                    OutlinedTextField(value = cat, onValueChange = { cat = it }, label = { Text("Category") })
                    OutlinedTextField(value = amt, onValueChange = { amt = it }, label = { Text("Amount (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) { onAddExpense(title, cat, amt.toIntOrNull() ?: 5000, "NEFT", "Hospital operational expense"); showAddExp = false }
                }) { Text("Save Expense") }
            },
            dismissButton = { TextButton(onClick = { showAddExp = false }) { Text("Cancel") } }
        )
    }
}

// Pages 26, 28, 29, 30: Reports, RBAC Permissions, Audit Logs, Hospital Settings
@Composable
fun AdminReportsScreen(onBack: () -> Unit, onToast: (String) -> Unit) {
    val reports = listOf(
        "Patient Registration Report" to "1,246 patients registered (+14% MoM)",
        "OPD Consultation Report" to "428 OPD visits this week • Avg wait 14 min",
        "IPD Admission & Discharge Report" to "38 admissions • 34 discharges • ALOS 3.2 days",
        "Doctor Performance Report" to "Top dept: Cardiology (4.9★ avg rating)",
        "Nurse Attendance Report" to "96.4% on-time shift attendance",
        "Revenue & Billing Report" to "Monthly Gross Revenue: ₹48,65,000",
        "Pharmacy Sales & Expiry Report" to "₹6,42,000 sales • 2 low-stock alerts",
        "Laboratory Utilization Report" to "612 NABL panels processed • 98% TAT met",
        "Bed Occupancy Analytics" to "74% average ward occupancy",
        "Hospital Expense Report" to "Total Monthly OpEx: ₹18,20,000"
    )
    Scaffold(topBar = { MediCareTopBar("Reports & Analytics", "Export CSV / Print", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(reports) { (title, summary) ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onToast("Exported $title.csv (Demo)") }, modifier = Modifier.weight(1f)) { Text("Export CSV") }
                        Button(onClick = { onToast("Printing $title (Demo)") }, modifier = Modifier.weight(1f)) { Text("Print PDF") }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminPermissionsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onTogglePerm: (String, String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("User Roles & Permissions", "RBAC Matrix (8 Roles)", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.rolePermissions, key = { it.roleName }) { rp ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text(rp.roleName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        val perms = listOf(
                            Triple("View", "view", rp.canView),
                            Triple("Create", "create", rp.canCreate),
                            Triple("Edit", "edit", rp.canEdit),
                            Triple("Delete", "delete", rp.canDelete),
                            Triple("Approve", "approve", rp.canApprove)
                        )
                        items(perms) { (label, key, enabled) ->
                            FilterChip(selected = enabled, onClick = { onTogglePerm(rp.roleName, key) }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AdminAuditLogsScreen(uiState: HmsSuiteUiState, onBack: () -> Unit) {
    var filter by remember { mutableStateOf("") }
    val list = uiState.auditLogs.filter {
        filter.isBlank() || it.userName.contains(filter, true) || it.module.contains(filter, true) || it.action.contains(filter, true)
    }
    Scaffold(topBar = { MediCareTopBar("System Audit Logs", "${list.size} recorded events", onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = filter, onValueChange = { filter = it }, placeholder = { Text("Filter by user, action, or module...") }, modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(14.dp))
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(list, key = { it.id }) { log ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(log.action, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusPill(log.module, MediTealSoft, MediTealDark)
                        }
                        Text("${log.userName} (${log.employeeId}) • IP: ${log.ipAddress}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        Text(log.timestamp, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
fun AdminHospitalSettingsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onSaveConfig: (HospitalConfig) -> Unit,
    onToggleDark: (Boolean) -> Unit,
    onSwitchPortal: () -> Unit,
    onLogout: () -> Unit
) {
    var name by remember { mutableStateOf(uiState.hospitalConfig.hospitalName) }
    var reg by remember { mutableStateOf(uiState.hospitalConfig.registrationNo) }
    var address by remember { mutableStateOf(uiState.hospitalConfig.address) }
    var phone by remember { mutableStateOf(uiState.hospitalConfig.contactNumber) }
    var email by remember { mutableStateOf(uiState.hospitalConfig.email) }
    var timing by remember { mutableStateOf(uiState.hospitalConfig.opdTiming) }
    var gst by remember { mutableStateOf(uiState.hospitalConfig.gstNumber) }

    Scaffold(topBar = { MediCareTopBar("Hospital Settings", "ERP Configuration", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Dark Mode Theme", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Switch(checked = uiState.darkMode, onCheckedChange = onToggleDark)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Hospital Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = reg, onValueChange = { reg = it }, label = { Text("NABH / Registration No") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                AutoFetchAddressField(
                    value = address,
                    onValueChange = { address = it },
                    label = "Hospital Address",
                    enabledByAdmin = uiState.featureConfig.gpsAutofetchEnabled,
                    tagPrefix = "admin_hospital_address"
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Contact Number") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Email") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = timing, onValueChange = { timing = it }, label = { Text("OPD Timing") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = gst, onValueChange = { gst = it }, label = { Text("GSTIN") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(onClick = { onSaveConfig(HospitalConfig(name, reg, address, phone, email, timing, "INR (₹)", gst)) }, modifier = Modifier.fillMaxWidth()) { Text("Save Hospital Settings") }
            }
            if (uiState.lockedPanel == "ALL") {
                OutlinedButton(onClick = onSwitchPortal, modifier = Modifier.fillMaxWidth()) { Text("Switch Hospital Portal (4-Panel Hub)") }
            }
            Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = MediDanger), modifier = Modifier.fillMaxWidth()) { Text("Sign Out Admin ERP") }
        }
    }
}
