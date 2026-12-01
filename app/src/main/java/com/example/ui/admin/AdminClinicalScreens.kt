package com.example.ui.admin

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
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
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.doctor.ConditionBadge
import com.example.ui.doctor.QueueStatusBadge
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState

// Page 1: Admin Login
@Composable
fun AdminLoginScreen(
    onLogin: () -> Unit,
    onSwitchPortal: () -> Unit
) {
    var email by remember { mutableStateOf("admin@medicarehospital.in") }
    var empId by remember { mutableStateOf("ADM-001") }
    var password by remember { mutableStateOf("admin123") }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).navigationBarsPadding()) {
        Box(modifier = Modifier.fillMaxWidth().height(200.dp)) {
            Image(painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498), contentDescription = "Admin Header", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
            Box(modifier = Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(MediNavy.copy(0.92f), MediTealDark.copy(0.84f)))))
            Column(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(20.dp), verticalArrangement = Arrangement.SpaceBetween) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    StatusPill("MediCare Admin ERP", Color.White.copy(0.2f), Color.White)
                    TextButton(onClick = onSwitchPortal) { Text("Switch Portal", color = Color.White, fontWeight = FontWeight.SemiBold) }
                }
                Column {
                    Text("Hospital Admin Login", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Complete Hospital ERP, Billing, Pharmacy, HR & RBAC Control", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(0.9f))
                }
            }
        }
        MediCareCard(
            modifier = Modifier.fillMaxWidth().widthIn(max = 520.dp).align(Alignment.CenterHorizontally).offset(y = (-18).dp).padding(horizontal = 16.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            OutlinedTextField(value = email, onValueChange = { email = it }, label = { Text("Admin Email") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("Employee ID") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onLogin,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("admin_login_button")
            ) { Text("Sign In to Hospital ERP") }
        }
    }
}

// Page 2: Admin Dashboard
@Composable
fun AdminDashboardScreen(
    uiState: HmsSuiteUiState,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onNavigate: (String) -> Unit
) {
    val occupiedBeds = uiState.hospitalBeds.count { it.status == BedStatus.OCCUPIED }
    val availableBeds = uiState.hospitalBeds.count { it.status == BedStatus.AVAILABLE }
    val todayRevenue = uiState.payments.sumOf { it.amountInr } + 148500
    val totalNurses = uiState.staffDirectory.count { it.designation.contains("Nurse", true) }
    var revTab by remember { mutableIntStateOf(0) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth().statusBarsPadding(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    if (onOpenDrawer != null) {
                        IconButton(onClick = onOpenDrawer) { Icon(Icons.Default.Menu, contentDescription = "Menu") }
                    }
                    Column {
                        Text(
                            text = if (uiState.isMainAdmin) "Main Super Admin" else if (uiState.activeCoAdminName != null) "Co-Admin: ${uiState.activeCoAdminName}" else "Hospital Admin ERP",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text("${uiState.hospitalConfig.hospitalName} • Live Control", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row {
                    if (showSwitchPortal) {
                        IconButton(onClick = onSwitchPortal, modifier = Modifier.testTag("admin_header_switch_portal_btn")) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Hospital Portal", tint = AdminRoyalDeep)
                        }
                    }
                    IconButton(onClick = { onNavigate(AdminRoutes.CHAT) }) { Icon(Icons.Outlined.Forum, contentDescription = "Hospital Live Chat", tint = MediTeal) }
                    IconButton(onClick = { onNavigate(AdminRoutes.NOTIFICATIONS) }) { Icon(Icons.Outlined.Notifications, contentDescription = "Notifications") }
                }
            }
        }

        // Master Super Admin Command Center Banner
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = AdminRoyalDeep),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(
                            text = if (uiState.isMainAdmin) "MASTER CONTROL • buildolive4@gmail.com" else "CO-ADMIN ACCESS",
                            containerColor = AdminGold.copy(alpha = 0.25f),
                            contentColor = Color.White
                        )
                        StatusPill(
                            text = "${uiState.coAdmins.count { it.active }} Active Co-Admins",
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Control All 4 Hospital Panels Live",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Toggle Patient, Doctor & Nurse features ON/OFF, create or suspend Co-Admins, and broadcast notices in real time.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { onNavigate(AdminRoutes.FEATURE_CONTROL) },
                            colors = ButtonDefaults.buttonColors(containerColor = MediAqua, contentColor = AdminRoyalDeep),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("admin_open_feature_control_btn")
                        ) {
                            Icon(Icons.Filled.Tune, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Feature Switches", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onNavigate(AdminRoutes.CO_ADMINS) },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.16f), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier.weight(1f).testTag("admin_open_coadmins_btn")
                        ) {
                            Icon(Icons.Filled.ManageAccounts, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Co-Admins", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 8 KPI Statistics Cards (2x4 grid)
        item {
            val kpis = listOf(
                Triple("Total Patients", "${uiState.adminPatients.size + 1240}", MediTeal),
                Triple("Today's OPD", "${uiState.opdQueue.count { it.isToday }}", MediInfo),
                Triple("Current IPD", "${uiState.ipdCases.size}", MediTealDark),
                Triple("Total Doctors", "${uiState.adminDoctors.size}", MediSuccess),
                Triple("Total Nurses", "$totalNurses", MediInfo),
                Triple("Available Beds", "$availableBeds", MediSuccess),
                Triple("Occupied Beds", "$occupiedBeds", MediWarning),
                Triple("Today's Revenue", formatInr(todayRevenue), MediTeal)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                kpis.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        pair.forEach { (label, value, color) ->
                            MediCareCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(14.dp)) {
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(value, style = MaterialTheme.typography.titleLarge, color = color, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }

        // Revenue Analytics Bar Chart
        item {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Revenue Analytics (₹)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill("OPD & IPD", MediTealSoft, MediTealDark)
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Daily", "Monthly", "OPD", "IPD").forEachIndexed { i, label ->
                        FilterChip(selected = revTab == i, onClick = { revTab = i }, label = { Text(label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                val bars = when (revTab) {
                    0 -> listOf(0.55f, 0.72f, 0.64f, 0.88f, 0.76f, 0.94f)
                    1 -> listOf(0.62f, 0.68f, 0.78f, 0.81f, 0.85f, 0.96f)
                    2 -> listOf(0.48f, 0.60f, 0.52f, 0.74f, 0.68f, 0.79f)
                    else -> listOf(0.70f, 0.82f, 0.76f, 0.90f, 0.84f, 0.98f)
                }
                Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                    val gap = 18f
                    val barW = (size.width - gap * (bars.size + 1)) / bars.size
                    bars.forEachIndexed { idx, frac ->
                        val h = size.height * frac
                        drawRoundRect(
                            color = if (idx == bars.lastIndex) MediTeal else MediAqua.copy(alpha = 0.65f),
                            topLeft = Offset(gap + idx * (barW + gap), size.height - h),
                            size = Size(barW, h),
                            cornerRadius = CornerRadius(12f, 12f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("OPD Rev: ₹64,500", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    Text("IPD Rev: ₹1,02,050", style = MaterialTheme.typography.labelSmall, color = MediTealDark, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bed Occupancy Summary
        item {
            val totalBeds = uiState.hospitalBeds.size.coerceAtLeast(1)
            MediCareCard(onClick = { onNavigate(AdminRoutes.BEDS) }, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Bed Occupancy Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("$occupiedBeds / $totalBeds Occupied", style = MaterialTheme.typography.labelMedium, color = MediTeal)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { occupiedBeds.toFloat() / totalBeds }, modifier = Modifier.fillMaxWidth().height(10.dp), color = MediTeal, trackColor = MediTealSoft)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatusPill("Available: $availableBeds", MediSuccessBg, MediSuccess)
                    StatusPill("Reserved: ${uiState.hospitalBeds.count { it.status == BedStatus.RESERVED }}", MediWarningBg, MediWarning)
                    StatusPill("Maint: ${uiState.hospitalBeds.count { it.status == BedStatus.MAINTENANCE }}", MediDangerBg, MediDanger)
                }
            }
        }

        // Quick ERP Navigation Chips
        item {
            SectionHeader("ERP Modules")
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val quick = listOf(
                    "Patients" to AdminRoutes.PATIENTS,
                    "Doctors" to AdminRoutes.DOCTORS,
                    "OPD Desk" to AdminRoutes.OPD_MGMT,
                    "IPD & Admit" to AdminRoutes.IPD_MGMT,
                    "Pharmacy" to AdminRoutes.PHARMACY,
                    "Laboratory" to AdminRoutes.LABORATORY,
                    "Payroll" to AdminRoutes.PAYROLL,
                    "Reports" to AdminRoutes.REPORTS,
                    "RBAC Matrix" to AdminRoutes.PERMISSIONS,
                    "Audit Logs" to AdminRoutes.AUDIT_LOGS
                )
                items(quick) { (label, route) ->
                    AssistChip(onClick = { onNavigate(route) }, label = { Text(label) })
                }
            }
        }

        // Recent Audit Activities
        item { SectionHeader("Recent Hospital Activities", "Audit Logs", { onNavigate(AdminRoutes.AUDIT_LOGS) }) }
        items(uiState.auditLogs.take(4), key = { it.id }) { log ->
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(log.action, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                    StatusPill(log.module, MediTealSoft, MediTealDark)
                }
                Text("${log.userName} (${log.employeeId}) • ${log.timestamp}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// Pages 3 & 4: Patient Management & Add Patient
@Composable
fun AdminPatientsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onAddPatient: (String, Int, String, String, String, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var showAdd by remember { mutableStateOf(false) }
    val filtered = uiState.adminPatients.filter {
        query.isBlank() || it.fullName.contains(query, true) || it.patientId.contains(query, true)
    }

    Scaffold(
        topBar = { MediCareTopBar("Patient Management", "${uiState.adminPatients.size} registered", onMenuClick = onOpenDrawer) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.PersonAdd, null) }, text = { Text("Add Patient") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Search patient name or ID...") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(14.dp))
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.patientId }) { p ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(p.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                Text("${p.patientId} • ${p.age}y ${p.gender} • Blood ${p.bloodGroup}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text("${p.mobile} • Reg: ${p.registrationDate}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            StatusPill(p.status, MediTealSoft, MediTealDark)
                        }
                    }
                }
                item { Spacer(modifier = Modifier.height(72.dp)) }
            }
        }
    }

    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var age by remember { mutableStateOf("30") }
        var gender by remember { mutableStateOf("Male") }
        var mobile by remember { mutableStateOf("+91 ") }
        var blood by remember { mutableStateOf("O+") }
        var allergies by remember { mutableStateOf("None") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Register New Patient") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") }, singleLine = true)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = age, onValueChange = { age = it }, label = { Text("Age") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = blood, onValueChange = { blood = it }, label = { Text("Blood") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = gender, onValueChange = { gender = it }, label = { Text("Gender") }, singleLine = true)
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") }, singleLine = true)
                    OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, singleLine = true)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddPatient(name, age.toIntOrNull() ?: 30, gender, mobile, blood, allergies)
                        showAdd = false
                    }
                }) { Text("Register & Generate ID") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// Pages 5–9: Doctors, Nurses/Staff, Departments
@Composable
fun AdminDoctorsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAddDoctor: (String, String, String, String, Int, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { MediCareTopBar("Doctor Management", "${uiState.adminDoctors.size} specialists", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Doctor") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.adminDoctors, key = { it.id }) { doc ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(doc.isFemale, doc.name, 52.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${doc.department} • ${doc.qualification}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            Text("Fee: ${formatInr(doc.consultationFeeInr)} • ${doc.availableTime}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill("Active", MediSuccessBg, MediSuccess)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("Dr. ") }
        var qual by remember { mutableStateOf("MBBS, MD") }
        var spec by remember { mutableStateOf("Cardiologist") }
        var dept by remember { mutableStateOf("Cardiology") }
        var fee by remember { mutableStateOf("850") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Hospital Doctor") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Doctor Name *") })
                    OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("Qualification") })
                    OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialization") })
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") })
                    OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("Consultation Fee (₹)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.trim().length > 3) {
                        onAddDoctor(name, qual, spec, dept, fee.toIntOrNull() ?: 800, "09:30 AM – 04:30 PM")
                        showAdd = false
                    }
                }) { Text("Add Doctor") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminStaffDirectoryScreen(
    uiState: HmsSuiteUiState,
    title: String,
    nursesOnly: Boolean,
    onBack: () -> Unit,
    onAddStaff: (String, String, String, String, String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    val list = if (nursesOnly) uiState.staffDirectory.filter { it.designation.contains("Nurse", true) } else uiState.staffDirectory
    Scaffold(
        topBar = { MediCareTopBar(title, "${list.size} staff members", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.PersonAdd, null) }, text = { Text(if (nursesOnly) "Add Nurse" else "Add Staff") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(list, key = { it.employeeId }) { st ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${st.name} (${st.employeeId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${st.designation} • ${st.department}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            Text("Ward: ${st.ward} • Shift: ${st.shift}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(st.attendanceStatus, if (st.attendanceStatus == "Present") MediSuccessBg else MediWarningBg, if (st.attendanceStatus == "Present") MediSuccess else MediWarning)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var desig by remember { mutableStateOf(if (nursesOnly) "Staff Nurse" else "Lab Technician") }
        var dept by remember { mutableStateOf("Cardiology") }
        var ward by remember { mutableStateOf("Cardiac Deluxe Wing") }
        var mobile by remember { mutableStateOf("+91 98450 ") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text(if (nursesOnly) "Add Nurse" else "Add Hospital Staff") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name *") })
                    OutlinedTextField(value = desig, onValueChange = { desig = it }, label = { Text("Designation") })
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") })
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward / Unit") })
                    OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        onAddStaff(name, desig, dept, ward, "Morning (7AM–3PM)", mobile)
                        showAdd = false
                    }
                }) { Text("Save") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminDepartmentsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAddDepartment: (String, String) -> Unit
) {
    var showAdd by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { MediCareTopBar("Departments", "${uiState.departments.size} hospital units", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdd = true }, icon = { Icon(Icons.Filled.Add, null) }, text = { Text("Add Dept") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.departments, key = { it.id }) { d ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("HOD: ${d.headDoctor} • ${d.doctorCount} Doctors • ${d.staffCount} Staff", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill("Active", MediSuccessBg, MediSuccess)
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdd) {
        var name by remember { mutableStateOf("") }
        var hod by remember { mutableStateOf("Dr. ") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("Add Department") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Department Name *") })
                    OutlinedTextField(value = hod, onValueChange = { hod = it }, label = { Text("Head of Department") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) { onAddDepartment(name, hod); showAdd = false }
                }) { Text("Create") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("Cancel") } }
        )
    }
}

// Pages 10–13: OPD, Appointments, IPD Management & Admission
@Composable
fun AdminOpdAppointmentsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onRegisterWalkIn: (String, String, String, String) -> Unit,
    onUpdateStatus: (String, QueueStatus) -> Unit
) {
    var showWalkIn by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { MediCareTopBar("OPD & Appointments", "${uiState.opdQueue.size} registrations", onMenuClick = onOpenDrawer) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showWalkIn = true }, icon = { Icon(Icons.Filled.ConfirmationNumber, null) }, text = { Text("OPD Token") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.opdQueue, key = { it.appointmentId }) { q ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${q.tokenNumber} • ${q.patientName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${q.department} • ${q.date} ${q.timeSlot} • ${q.consultationType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        QueueStatusBadge(q.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateStatus(q.appointmentId, QueueStatus.COMPLETED) }, modifier = Modifier.weight(1f)) { Text("Mark Completed") }
                        OutlinedButton(onClick = { onUpdateStatus(q.appointmentId, QueueStatus.CANCELLED) }) { Text("Cancel") }
                    }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showWalkIn) {
        var pt by remember { mutableStateOf("") }
        var doc by remember { mutableStateOf("Dr. Rahul Sharma") }
        var dept by remember { mutableStateOf("Cardiology") }
        AlertDialog(
            onDismissRequest = { showWalkIn = false },
            title = { Text("Walk-in OPD Registration") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = pt, onValueChange = { pt = it }, label = { Text("Patient Name *") })
                    OutlinedTextField(value = doc, onValueChange = { doc = it }, label = { Text("Doctor") })
                    OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pt.isNotBlank()) { onRegisterWalkIn(pt, doc, dept, "OPD"); showWalkIn = false }
                }) { Text("Generate Token") }
            },
            dismissButton = { TextButton(onClick = { showWalkIn = false }) { Text("Cancel") } }
        )
    }
}

@Composable
fun AdminIpdAdmissionScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAdmitPatient: (String, String, String, String, String, String) -> Unit,
    onDischarge: (String) -> Unit
) {
    var showAdmit by remember { mutableStateOf(false) }
    Scaffold(
        topBar = { MediCareTopBar("IPD & Admissions", "${uiState.ipdCases.size} active admissions", onBack = onBack) },
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = { showAdmit = true }, icon = { Icon(Icons.Filled.LocalHospital, null) }, text = { Text("Admit Patient") }, containerColor = MediTeal, contentColor = Color.White)
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.ipdCases, key = { it.admissionId }) { ipd ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${ipd.patientName} (${ipd.admissionId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${ipd.ward} • ${ipd.roomNumber} / ${ipd.bedNumber}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            Text("${ipd.diagnosis} • ${ipd.assignedDoctor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        ConditionBadge(ipd.condition)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(onClick = { onDischarge(ipd.admissionId) }, modifier = Modifier.fillMaxWidth()) { Text("Process Discharge") }
                }
            }
            item { Spacer(modifier = Modifier.height(72.dp)) }
        }
    }
    if (showAdmit) {
        var pt by remember { mutableStateOf("") }
        var doc by remember { mutableStateOf("Dr. Rahul Sharma") }
        var ward by remember { mutableStateOf("Cardiac Deluxe Wing") }
        var room by remember { mutableStateOf("403") }
        var bed by remember { mutableStateOf("B-01") }
        var dx by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdmit = false },
            title = { Text("Admit IPD Patient") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = pt, onValueChange = { pt = it }, label = { Text("Patient Name *") })
                    OutlinedTextField(value = doc, onValueChange = { doc = it }, label = { Text("Attending Doctor") })
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = room, onValueChange = { room = it }, label = { Text("Room") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bed, onValueChange = { bed = it }, label = { Text("Bed") }, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = dx, onValueChange = { dx = it }, label = { Text("Diagnosis *") })
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (pt.isNotBlank() && dx.isNotBlank()) {
                        onAdmitPatient(pt, doc, ward, room, bed, dx)
                        showAdmit = false
                    }
                }) { Text("Admit & Generate ID") }
            },
            dismissButton = { TextButton(onClick = { showAdmit = false }) { Text("Cancel") } }
        )
    }
}
