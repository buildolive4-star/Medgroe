package com.example.ui.staff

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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.doctor.ConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import kotlin.random.Random

// Page 1: Staff Login / Sign-Up (Matching Image 1 + Image 2 Doctor Sticker + Image 3 Hospital Sticker)
@Composable
fun StaffLoginScreen(
    showSwitchPortal: Boolean = true,
    onLogin: (StaffRole) -> Unit,
    onOtpLogin: (StaffRole) -> Unit,
    onSwitchPortal: () -> Unit
) {
    var selectedRole by remember { mutableStateOf(StaffRole.HOSPITAL_STAFF) }
    var empId by remember { mutableStateOf("EMP-S-305") }
    var mobile by remember { mutableStateOf("+91 98452 77101") }
    var password by remember { mutableStateOf("staff123") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFE3F3FF), Color(0xFFF3FAFF), Color(0xFFE8FAF2))
                )
            )
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Hero Banner: Patient background + Image 2 Doctor Sticker
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(246.dp)
                .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = GlossSkyBlue)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = "Staff Hospital Background",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                GlossRoyalBlue.copy(alpha = 0.88f),
                                Color(0xFF0582A8).copy(alpha = 0.82f),
                                GlossGreenDeep.copy(alpha = 0.78f)
                            )
                        )
                    )
            )
            // Image 2: 3D Doctor Sticker
            Image(
                painter = painterResource(id = R.drawable.img_sticker_doctor),
                contentDescription = "Doctor Sticker",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 4.dp)
                    .size(164.dp)
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(start = 18.dp, end = 122.dp, top = 14.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill("MediCare Staff", Color.White.copy(0.22f), Color.White)
                    if (showSwitchPortal) {
                        TextButton(onClick = onSwitchPortal, contentPadding = PaddingValues(horizontal = 6.dp)) {
                            Text("Portals", color = GlossGold, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                }
                Column {
                    Text(
                        text = "Reception & Staff",
                        style = MaterialTheme.typography.headlineSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Receptionist • Nurse • Head Nurse",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFCCFBF1)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .offset(y = (-22).dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(
                glowColor = GlossSkyBlue,
                pulseGlow = true,
                contentPadding = PaddingValues(20.dp)
            ) {
                Text("Select Staff Role", style = MaterialTheme.typography.titleSmall, color = GlossNavy, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(StaffRole.entries) { role ->
                        FilterChip(
                            selected = selectedRole == role,
                            onClick = {
                                selectedRole = role
                                empId = when (role) {
                                    StaffRole.NURSE -> "EMP-N-201"
                                    StaffRole.HEAD_NURSE -> "EMP-N-102"
                                    StaffRole.HOSPITAL_STAFF -> "EMP-S-305"
                                }
                            },
                            label = { Text(role.label, style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(value = empId, onValueChange = { empId = it }, label = { Text("Employee ID") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, visualTransformation = PasswordVisualTransformation(), singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(14.dp))
                Spacer(modifier = Modifier.height(16.dp))

                Glossy3DGreenButton(
                    text = "Sign In as ${selectedRole.label}",
                    icon = Icons.Filled.Login,
                    onClick = { onLogin(selectedRole) },
                    showArrowCircle = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("staff_login_button")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(
                    onClick = { onOtpLogin(selectedRole) },
                    shape = RoundedCornerShape(50),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) {
                    Text("Verify with Mobile OTP (Demo)", fontWeight = FontWeight.Bold, color = GlossRoyalBlue)
                }
            }

            // Image 3: 3D Hospital Sticker Banner Card
            MediCareCard(
                containerColor = GlossMintSoft,
                glowColor = GlossGreenBright,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_sticker_hospital),
                        contentDescription = "Hospital Sticker",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.size(width = 104.dp, height = 78.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "MediCare Cloud Hospital Desk",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlossNavy
                        )
                        Text(
                            "Instant patient registration, fee control, prescription upload & ward care.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlossGreenDeep
                        )
                    }
                }
            }
        }

        MedicalWaveEkgFooter(showTagline = false)
    }
}

// Page 2 & 3: Staff OTP & Profile Setup
@Composable
fun StaffOtpSetupScreen(
    role: StaffRole,
    onBack: () -> Unit,
    onComplete: () -> Unit
) {
    var otp by remember { mutableStateOf("123456") }
    var fullName by remember {
        mutableStateOf(
            when (role) {
                StaffRole.NURSE -> "Nurse Priya Nair"
                StaffRole.HEAD_NURSE -> "Sr. Kavita Rao"
                StaffRole.HOSPITAL_STAFF -> "Anil Deshmukh"
            }
        )
    }
    var ward by remember { mutableStateOf("Cardiac Deluxe Wing") }
    var qual by remember { mutableStateOf("B.Sc Nursing, RNRM") }

    Scaffold(topBar = { MediCareTopBar("OTP & Staff Profile Setup", role.label, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = otp, onValueChange = { if (it.length <= 6) otp = it }, label = { Text("6-Digit Demo OTP (123456)") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Assigned Ward / Desk") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(14.dp))
                Button(onClick = onComplete, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Verify & Open Staff Dashboard") }
            }
        }
    }
}

// Page 4: Staff Dashboard
@Composable
fun StaffDashboardScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onNavigate: (String) -> Unit,
    onOpenPatient: (String) -> Unit
) {
    val staffName = when (uiState.staffRole) {
        StaffRole.NURSE -> "Nurse Priya Nair"
        StaffRole.HEAD_NURSE -> "Sr. Kavita Rao (Head Nurse)"
        StaffRole.HOSPITAL_STAFF -> "Anil Deshmukh (Staff)"
    }
    val pendingMeds = uiState.medicationTasks.count { it.status == MedAdminStatus.PENDING }
    val pendingInstr = uiState.nurseInstructions.count { it.status != "Completed" }
    val activeAlerts = uiState.emergencyAlerts.count { it.status != "Resolved" }
    val doneChecklist = uiState.careChecklist.count { it.completed }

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
                    DoctorAvatar(isFemale = uiState.staffRole != StaffRole.HOSPITAL_STAFF, contentDescription = staffName, size = 46.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Good Morning, $staffName", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Text("Cardiac Wing • Morning Shift (7AM–3PM)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Row {
                    if (uiState.featureConfig.liveChatEnabled || uiState.isMainAdmin) {
                        IconButton(onClick = { onNavigate(StaffRoutes.CHAT) }) {
                            Icon(Icons.Filled.Forum, contentDescription = "Live Team Chat", tint = MediTeal)
                        }
                    }
                    IconButton(onClick = { onNavigate(StaffRoutes.EMERGENCY_ALERTS) }) {
                        BadgedBox(badge = { if (activeAlerts > 0) Badge(containerColor = MediDanger) { Text("$activeAlerts") } }) {
                            Icon(Icons.Filled.WarningAmber, contentDescription = "Emergency Alerts", tint = MediDanger)
                        }
                    }
                }
            }
        }

        if (uiState.featureConfig.hospitalNoticeBanner.isNotBlank()) {
            item {
                AdminBroadcastBanner(noticeText = uiState.featureConfig.hospitalNoticeBanner)
            }
        }

        // 6 Statistics Cards
        item {
            val stats = listOf(
                Triple("Assigned Pts", "${uiState.ipdCases.size}", MediTeal),
                Triple("Vitals Due", "2", MediWarning),
                Triple("Meds Pending", "$pendingMeds", MediInfo),
                Triple("Dr. Orders", "$pendingInstr", MediTealDark),
                Triple("Done Tasks", "$doneChecklist", MediSuccess),
                Triple("Alerts", "$activeAlerts", MediDanger)
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                stats.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (label, value, color) ->
                            MediCareCard(modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                                Text(value, style = MaterialTheme.typography.headlineSmall, color = color, fontWeight = FontWeight.Bold)
                                Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }

        // My Duty Card
        item {
            Card(shape = RoundedCornerShape(20.dp), colors = CardDefaults.cardColors(containerColor = MediTeal), modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("My Duty — Morning Shift", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                        StatusPill(if (uiState.staffShiftActive) "On Duty" else "Off Shift", Color.White.copy(0.22f), Color.White)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("07:00 AM – 03:00 PM • Cardiac Deluxe Wing & ICU", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(0.9f))
                    Text("Supervisor: Sr. Kavita Rao (Head Nurse)", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(0.8f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onNavigate(StaffRoutes.VITALS_ENTRY) }, colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MediTealDark), modifier = Modifier.weight(1f)) { Text("Record Vitals", fontWeight = FontWeight.Bold) }
                        OutlinedButton(onClick = { onNavigate(StaffRoutes.BED_MANAGEMENT) }, colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White), modifier = Modifier.weight(1f)) { Text("Bed Map") }
                    }
                }
            }
        }

        // Receptionist Front Desk Banner (Edit Fees & Upload Prescription Image)
        item {
            MediCareCard(
                containerColor = MediTealSoft,
                onClick = { onNavigate(StaffRoutes.RECEPTION_DESK) },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("staff_dashboard_reception_desk_card")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.Desk, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("Receptionist Desk: Fees & Prescriptions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTealDark)
                            Text("Edit doctor/OPD consultation fees & upload prescription photos", style = MaterialTheme.typography.bodySmall, color = MediNavy)
                        }
                    }
                    Button(
                        onClick = { onNavigate(StaffRoutes.RECEPTION_DESK) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Text("Open", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Head Nurse Management Shortcut Banner
        if (uiState.staffRole == StaffRole.HEAD_NURSE) {
            item {
                MediCareCard(containerColor = MediWarningBg, onClick = { onNavigate(StaffRoutes.HEAD_NURSE_HUB) }, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Head Nurse Management Console", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediNavy)
                            Text("Nurse Roster, Ward Assignment, Attendance & Performance", style = MaterialTheme.typography.bodySmall, color = MediMuted)
                        }
                        Icon(Icons.Filled.SupervisorAccount, contentDescription = null, tint = MediWarning)
                    }
                }
            }
        }

        // Quick Module Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val quick = buildList {
                    add("Reception: Fees & Prescriptions" to StaffRoutes.RECEPTION_DESK)
                    if (uiState.featureConfig.liveChatEnabled || uiState.isMainAdmin) {
                        add("Live Team Chat" to StaffRoutes.CHAT)
                    }
                    add("Medication MAR" to StaffRoutes.MEDICATION)
                    add("Dr. Instructions" to StaffRoutes.DOCTOR_INSTRUCTIONS)
                    add("Care Checklist" to StaffRoutes.CARE_CHECKLIST)
                    add("Nursing Notes" to StaffRoutes.NURSING_NOTES)
                    add("Admission Assist" to StaffRoutes.ADMISSION_ASSIST)
                    add("Transfer" to StaffRoutes.PATIENT_TRANSFER)
                    add("Discharge Assist" to StaffRoutes.DISCHARGE_ASSIST)
                }
                items(quick) { (label, route) ->
                    AssistChip(onClick = { onNavigate(route) }, label = { Text(label) })
                }
            }
        }

        // Patient Care Overview
        item { SectionHeader("Assigned Patients", "All Patients", { onNavigate(StaffRoutes.PATIENT_ASSIGNMENT) }) }
        items(uiState.ipdCases, key = { it.admissionId }) { pt ->
            MediCareCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenPatient(pt.admissionId) }) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(pt.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${pt.ward} • ${pt.roomNumber} / ${pt.bedNumber}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        Text("${pt.diagnosis} • ${pt.assignedDoctor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ConditionBadge(pt.condition)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Button(onClick = { onNavigate(StaffRoutes.VITALS_ENTRY) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Vitals", style = MaterialTheme.typography.labelSmall) }
                    OutlinedButton(onClick = { onNavigate(StaffRoutes.MEDICATION) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Meds", style = MaterialTheme.typography.labelSmall) }
                    OutlinedButton(onClick = { onNavigate(StaffRoutes.NURSING_NOTES) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Notes", style = MaterialTheme.typography.labelSmall) }
                }
            }
        }
    }
}

// Pages 5 & 6: My Duty & Shift Schedule
@Composable
fun StaffMyDutyScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onToggleShift: () -> Unit,
    onOpenSchedule: () -> Unit,
    onOpenAttendance: () -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("My Nursing Duty", "Morning Shift", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Current Shift Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill(if (uiState.staffShiftActive) "Active Shift" else "Shift Ended", if (uiState.staffShiftActive) MediSuccessBg else MediWarningBg, if (uiState.staffShiftActive) MediSuccess else MediWarning)
                }
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Shift Timing", "07:00 AM – 03:00 PM (Morning)")
                KeyValueRow("Ward Assignment", "Cardiac Deluxe Wing & ICU")
                KeyValueRow("Supervisor", "Sr. Kavita Rao (Head Nurse)")
                KeyValueRow("Assigned Patients", "${uiState.ipdCases.size} Inpatient Beds")
                KeyValueRow("Check-In / Out", "${uiState.staffCheckedInTime} / ${uiState.staffCheckedOutTime}")
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = onToggleShift,
                    colors = ButtonDefaults.buttonColors(containerColor = if (uiState.staffShiftActive) MediWarning else MediTeal),
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text(if (uiState.staffShiftActive) "End Shift & Handover" else "Start Shift") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onOpenSchedule, modifier = Modifier.weight(1f)) { Text("Weekly Schedule") }
                OutlinedButton(onClick = onOpenAttendance, modifier = Modifier.weight(1f)) { Text("Attendance Log") }
            }
        }
    }
}

@Composable
fun StaffShiftScheduleScreen(uiState: HmsSuiteUiState, onBack: () -> Unit) {
    Scaffold(topBar = { MediCareTopBar("Weekly Shift Schedule", "Mon – Sun Roster", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.staffSchedule, key = { it.day }) { s ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(s.day, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(s.shiftOrOpdTime, style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            Text("${s.wardOrClinic} • Supervisor: Sr. Kavita Rao", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(if (s.isAvailable) "Scheduled" else "Weekly Off", if (s.isAvailable) MediTealSoft else MediWarningBg, if (s.isAvailable) MediTealDark else MediWarning)
                    }
                }
            }
        }
    }
}

// Pages 7, 9, 10: Patient Assignment, IPD Patients & 6-Tab Patient Details
@Composable
fun StaffPatientListScreen(
    uiState: HmsSuiteUiState,
    title: String,
    onOpenDrawer: (() -> Unit)?,
    onOpenDetails: (String) -> Unit,
    onRecordVitals: () -> Unit,
    onMedication: () -> Unit,
    onNotes: () -> Unit
) {
    var filter by remember { mutableStateOf<PatientCondition?>(null) }
    val list = uiState.ipdCases.filter { filter == null || it.condition == filter }

    Scaffold(topBar = { MediCareTopBar(title, "${list.size} patients", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All") }) }
                items(PatientCondition.entries) { c ->
                    FilterChip(selected = filter == c, onClick = { filter = c }, label = { Text(c.label) })
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list, key = { it.admissionId }) { pt ->
                    MediCareCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenDetails(pt.admissionId) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(pt.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${pt.admissionId} • ${pt.ward} (${pt.roomNumber} / ${pt.bedNumber})", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text("${pt.diagnosis} • ${pt.assignedDoctor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            ConditionBadge(pt.condition)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = onRecordVitals, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("Vitals", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(onClick = onMedication, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("Meds", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                            }
                            OutlinedButton(onClick = onNotes, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) {
                                Text("Notes", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffPatientDetailsScreen(
    pt: IpdPatientCase,
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onRecordVitals: () -> Unit,
    onUpdatePatient: (IpdPatientCase) -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(0) }
    var showEditAllSheet by remember { mutableStateOf(false) }
    val tabs = listOf("Overview", "Vitals", "Medication", "Dr. Orders", "Notes", "Timeline")

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = pt.patientName,
                subtitle = "${pt.roomNumber} / ${pt.bedNumber}",
                onBack = onBack,
                actions = {
                    FilledTonalButton(
                        onClick = { showEditAllSheet = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.padding(end = 8.dp).testTag("staff_patient_details_edit_btn")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Edit All", maxLines = 1, softWrap = false)
                    }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            ScrollableTabRow(selectedTabIndex = tab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, t ->
                    Tab(
                        selected = tab == idx,
                        onClick = { tab = idx },
                        text = { Text(t, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) }
                    )
                }
            }
            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                when (tab) {
                    0 -> {
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            KeyValueRow("Patient ID", pt.patientId)
                            KeyValueRow("Admission ID", pt.admissionId)
                            KeyValueRow("Age / Gender / Blood", "${pt.age}y • ${pt.gender} • ${pt.bloodGroup}")
                            KeyValueRow("Ward / Room / Bed", "${pt.ward} • ${pt.roomNumber} / ${pt.bedNumber}")
                            KeyValueRow("Allergies", pt.allergies, valueColor = MediDanger, boldValue = true)
                            KeyValueRow("Diagnosis", pt.diagnosis, boldValue = true)
                            KeyValueRow("Assigned Doctor", pt.assignedDoctor)
                            KeyValueRow("Assigned Nurse", pt.assignedNurse)
                            KeyValueRow("Treatment Goals", pt.treatmentGoals)
                            KeyValueRow("Diet Advice", pt.dietAdvice)
                            KeyValueRow("Monitoring Plan", pt.monitoringPlan)
                            KeyValueRow("Next Review", pt.nextReview)
                        }
                        Button(
                            onClick = { showEditAllSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit All Parameters", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                        }
                    }
                    1 -> {
                        Button(onClick = onRecordVitals, modifier = Modifier.fillMaxWidth()) { Text("+ Record New Vitals") }
                        uiState.vitalsReadings.filter { it.patientId == pt.patientId }.forEach { v ->
                            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                KeyValueRow("Time", "${v.recordedAt} (${v.recordedBy})")
                                KeyValueRow("BP / Pulse / SpO2", "${v.bpSystolic}/${v.bpDiastolic} • ${v.pulse} bpm • ${v.spo2}%", valueColor = if (v.isAbnormal) MediDanger else MediSuccess, boldValue = true)
                                KeyValueRow("Temp / Sugar", "${v.tempF}°F • ${v.bloodSugar} mg/dL")
                            }
                        }
                    }
                    2 -> uiState.medicationTasks.filter { it.patientId == pt.patientId }.forEach { m ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${m.medicineName} (${m.dosage} • ${m.route})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${m.schedulePeriod} ${m.scheduledTime} • Status: ${m.status.label}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        }
                    }
                    3 -> uiState.nurseInstructions.filter { it.patientName == pt.patientName }.forEach { ni ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${ni.category} (${ni.priority.label})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ni.details, style = MaterialTheme.typography.bodySmall)
                            Text("Status: ${ni.status}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        }
                    }
                    4 -> uiState.nursingNotes.filter { it.patientName == pt.patientName }.forEach { nn ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${nn.dateTime} • ${nn.author}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                            Text(nn.observations, style = MaterialTheme.typography.bodySmall)
                            Text("Care: ${nn.careProvided}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    else -> DemoSeedData.ipdTimeline.forEach { ev ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Text("${ev.date} ${ev.time} • ${ev.title}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(ev.description, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    if (showEditAllSheet) {
        ReceptionIpdPatientDetailEditSheet(
            patient = pt,
            startInEditMode = true,
            onDismiss = { showEditAllSheet = false },
            onSave = { updated ->
                onUpdatePatient(updated)
                showEditAllSheet = false
            }
        )
    }
}

// Pages 11 & 12: Patient Vitals & Vitals Entry Form
@Composable
fun StaffVitalsEntryScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSaveVitals: (PatientVitalReading) -> Unit
) {
    var selectedPt by remember { mutableStateOf(uiState.ipdCases.first()) }
    var sys by remember { mutableStateOf("128") }
    var dia by remember { mutableStateOf("82") }
    var pulse by remember { mutableStateOf("78") }
    var temp by remember { mutableStateOf("98.6") }
    var rr by remember { mutableStateOf("16") }
    var spo2 by remember { mutableStateOf("98") }
    var sugar by remember { mutableStateOf("118") }
    var weight by remember { mutableStateOf("72.5") }
    var notes by remember { mutableStateOf("") }

    val sysInt = sys.toIntOrNull() ?: 120
    val spo2Int = spo2.toIntOrNull() ?: 98
    val isWarning = sysInt >= 140 || spo2Int < 95

    Scaffold(topBar = { MediCareTopBar("Record Patient Vitals", selectedPt.patientName, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(uiState.ipdCases) { pt ->
                    FilterChip(selected = selectedPt.admissionId == pt.admissionId, onClick = { selectedPt = pt }, label = { Text(pt.patientName) })
                }
            }
            if (isWarning) {
                Surface(color = MediDangerBg, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, null, tint = MediDanger)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Abnormal Threshold Detected (BP ≥140 or SpO2 <95%) — Alert will notify Doctor!", style = MaterialTheme.typography.bodySmall, color = MediDanger, fontWeight = FontWeight.Bold)
                    }
                }
            }
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sys, onValueChange = { sys = it }, label = { Text("BP Systolic") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = dia, onValueChange = { dia = it }, label = { Text("BP Diastolic") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = pulse, onValueChange = { pulse = it }, label = { Text("Pulse (bpm)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp (°F)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = spo2, onValueChange = { spo2 = it }, label = { Text("SpO2 (%)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rr, onValueChange = { rr = it }, label = { Text("Resp Rate") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = sugar, onValueChange = { sugar = it }, label = { Text("Blood Sugar") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight (kg)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Nursing Observation Notes") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(14.dp))
                Button(
                    onClick = {
                        onSaveVitals(
                            PatientVitalReading(
                                id = "V-${Random.nextInt(100, 999)}",
                                patientId = selectedPt.patientId,
                                patientName = selectedPt.patientName,
                                bpSystolic = sysInt,
                                bpDiastolic = dia.toIntOrNull() ?: 80,
                                pulse = pulse.toIntOrNull() ?: 76,
                                tempF = temp.toFloatOrNull() ?: 98.4f,
                                spo2 = spo2Int,
                                respRate = rr.toIntOrNull() ?: 16,
                                bloodSugar = sugar.toIntOrNull() ?: 110,
                                weightKg = weight.toFloatOrNull() ?: 70f,
                                recordedAt = "26 Nov 2026, Just now",
                                recordedBy = "Nurse Priya Nair",
                                notes = notes
                            )
                        )
                        onBack()
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save Vitals Reading") }
            }
        }
    }
}

// Pages 13 & 14: Medication Administration & Schedule (MAR)
@Composable
fun StaffMedicationScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onUpdateMedStatus: (String, MedAdminStatus, String) -> Unit
) {
    var periodFilter by remember { mutableStateOf("All") }
    val periods = listOf("All", "Morning", "Afternoon", "Evening", "Night")
    val list = uiState.medicationTasks.filter { periodFilter == "All" || it.schedulePeriod == periodFilter }

    Scaffold(topBar = { MediCareTopBar("Medication Administration", "Daily MAR Schedule", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(periods) { p -> FilterChip(selected = periodFilter == p, onClick = { periodFilter = p }, label = { Text(p) }) }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list, key = { it.id }) { m ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(m.medicineName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${m.patientName} • ${m.ward}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text("${m.dosage} • ${m.route} • ${m.schedulePeriod} (${m.scheduledTime})", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(m.instructions, style = MaterialTheme.typography.labelSmall)
                            }
                            StatusPill(
                                m.status.label,
                                if (m.status == MedAdminStatus.GIVEN) MediSuccessBg else if (m.status == MedAdminStatus.PENDING) MediWarningBg else MediDangerBg,
                                if (m.status == MedAdminStatus.GIVEN) MediSuccess else if (m.status == MedAdminStatus.PENDING) MediWarning else MediDanger
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Button(onClick = { onUpdateMedStatus(m.id, MedAdminStatus.GIVEN, "Given on time") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Mark Given", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = { onUpdateMedStatus(m.id, MedAdminStatus.HELD, "Held per clinical check") }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Hold", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = { onUpdateMedStatus(m.id, MedAdminStatus.REFUSED, "Patient refused") }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Refused", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}

// Pages 15 & 16: Doctor Instructions & Nursing Notes
@Composable
fun StaffDoctorInstructionsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateInstruction: (String, String, String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Doctor Instructions", "${uiState.nurseInstructions.size} active orders", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.nurseInstructions, key = { it.id }) { ni ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${ni.patientName} • ${ni.category}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusPill(ni.priority.label, if (ni.priority == PriorityLevel.CRITICAL) MediDangerBg else MediWarningBg, if (ni.priority == PriorityLevel.CRITICAL) MediDanger else MediWarning)
                    }
                    Text("${ni.doctorName} • ${ni.wardRoomBed} • Status: ${ni.status}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ni.details, style = MaterialTheme.typography.bodySmall)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onUpdateInstruction(ni.id, "Acknowledged", "") }, modifier = Modifier.weight(1f)) { Text("Acknowledge") }
                        Button(onClick = { onUpdateInstruction(ni.id, "Completed", "Completed by nursing team") }, modifier = Modifier.weight(1f)) { Text("Mark Done") }
                    }
                }
            }
        }
    }
}

@Composable
fun StaffNursingNotesScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAddNote: (NursingNoteItem) -> Unit
) {
    var patient by remember { mutableStateOf(uiState.ipdCases.first().patientName) }
    var observations by remember { mutableStateOf("") }
    var careProvided by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("Nursing Notes", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Add Shift Nursing Note", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = patient, onValueChange = { patient = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = observations, onValueChange = { observations = it }, label = { Text("Nursing Observations *") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = careProvided, onValueChange = { careProvided = it }, label = { Text("Care Provided & Patient Response") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (observations.isNotBlank()) {
                                onAddNote(NursingNoteItem("NN-${Random.nextInt(10, 999)}", patient, "26 Nov 2026, Just now", PatientCondition.STABLE, observations.trim(), careProvided.ifBlank { "Routine nursing care" }, "Tolerated well", "Nurse Priya Nair"))
                                observations = ""; careProvided = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Submit Nursing Note") }
                }
            }
            items(uiState.nursingNotes, key = { it.id }) { n ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${n.patientName} • ${n.dateTime}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(n.observations, style = MaterialTheme.typography.bodySmall)
                    Text("Care: ${n.careProvided} • By ${n.author}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                }
            }
        }
    }
}
