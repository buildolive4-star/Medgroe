package com.example.ui.doctor

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import kotlin.random.Random

// Page 1: Doctor Login
@Composable
fun DoctorLoginScreen(
    showSwitchPortal: Boolean = true,
    onLogin: () -> Unit,
    onOtpLogin: () -> Unit,
    onForgotPassword: () -> Unit,
    onSwitchPortal: () -> Unit
) {
    var employeeId by remember { mutableStateOf("DOC-MC-104") }
    var mobile by remember { mutableStateOf("+91 98451 11220") }
    var password by remember { mutableStateOf("doctor123") }
    var rememberMe by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(220.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = "Doctor Portal Header",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            listOf(
                                DocSapphireDeep.copy(0.95f),
                                DocSapphireMid.copy(0.90f),
                                DocEmeraldHero.copy(0.84f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    StatusPill("MediCare Doctor • Executive EMR", DocMintGlow.copy(0.22f), DocMintGlow)
                    if (showSwitchPortal) {
                        TextButton(onClick = onSwitchPortal) {
                            Text("Switch Portal", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Column {
                    Text("Doctor Clinical Suite", style = MaterialTheme.typography.headlineMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Live OPD Queue • Digital EMR • E-Prescription • IPD Rounds", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(0.88f))
                }
            }
        }

        MediCareCard(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .offset(y = (-18).dp)
                .padding(horizontal = 16.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            OutlinedTextField(value = employeeId, onValueChange = { employeeId = it }, label = { Text("Email or Employee ID") }, leadingIcon = { Icon(Icons.Outlined.Badge, null) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = mobile, onValueChange = { mobile = it }, label = { Text("Mobile Number") }, leadingIcon = { Icon(Icons.Outlined.Phone, null) }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(value = password, onValueChange = { password = it }, label = { Text("Password") }, leadingIcon = { Icon(Icons.Outlined.Lock, null) }, visualTransformation = PasswordVisualTransformation(), singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = rememberMe, onCheckedChange = { rememberMe = it })
                    Text("Remember me", style = MaterialTheme.typography.bodySmall)
                }
                TextButton(onClick = onForgotPassword) { Text("Forgot Password?") }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Button(
                onClick = onLogin,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("doctor_login_button")
            ) { Text("Sign In as Dr. Rahul Sharma") }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedButton(
                onClick = onOtpLogin,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) { Text("Login with Mobile OTP (Demo)") }
        }
    }
}

// Page 2: Doctor OTP Verification
@Composable
fun DoctorOtpScreen(
    mobile: String,
    onBack: () -> Unit,
    onVerified: () -> Unit,
    onResend: () -> Unit
) {
    var otp by remember { mutableStateOf("123456") }
    Scaffold(topBar = { MediCareTopBar("Doctor OTP Verification", onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(20.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Verify Doctor Mobile", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(4.dp))
                Text("6-digit demo OTP sent to $mobile (Demo code: 123456)", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(value = otp, onValueChange = { if (it.length <= 6) otp = it }, label = { Text("Enter 6-digit OTP") }, singleLine = true, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = onVerified, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Verify & Setup Profile") }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    TextButton(onClick = onBack) { Text("Change Mobile") }
                    TextButton(onClick = onResend) { Text("Resend OTP") }
                }
            }
        }
    }
}

// Page 3: Doctor Profile Setup
@Composable
fun DoctorProfileSetupScreen(
    profile: DoctorAccountProfile,
    gpsEnabled: Boolean = true,
    onBack: () -> Unit,
    onSave: (DoctorAccountProfile) -> Unit
) {
    var fullName by remember { mutableStateOf(profile.fullName) }
    var qual by remember { mutableStateOf(profile.qualification) }
    var spec by remember { mutableStateOf(profile.specialization) }
    var regNo by remember { mutableStateOf(profile.registrationNumber) }
    var dept by remember { mutableStateOf(profile.department) }
    var fee by remember { mutableStateOf(profile.consultationFeeInr.toString()) }
    var timing by remember { mutableStateOf(profile.opdTiming) }
    var clinicAddress by remember { mutableStateOf(profile.clinicAddress) }

    Scaffold(topBar = { MediCareTopBar("Doctor Profile Setup", onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = fullName, onValueChange = { fullName = it }, label = { Text("Full Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = qual, onValueChange = { qual = it }, label = { Text("Qualification") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = spec, onValueChange = { spec = it }, label = { Text("Specialization") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = regNo, onValueChange = { regNo = it }, label = { Text("Medical Reg. Number") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = dept, onValueChange = { dept = it }, label = { Text("Department") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = fee, onValueChange = { fee = it }, label = { Text("Fee (₹)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = timing, onValueChange = { timing = it }, label = { Text("OPD Timing") }, modifier = Modifier.weight(1.4f))
                }
                Spacer(modifier = Modifier.height(10.dp))
                AutoFetchAddressField(
                    value = clinicAddress,
                    onValueChange = { clinicAddress = it },
                    label = "Clinic / Hospital Address",
                    enabledByAdmin = gpsEnabled,
                    tagPrefix = "doctor_clinic_address"
                )
                Spacer(modifier = Modifier.height(16.dp))
                Button(
                    onClick = {
                        onSave(
                            profile.copy(
                                fullName = fullName,
                                qualification = qual,
                                specialization = spec,
                                registrationNumber = regNo,
                                department = dept,
                                consultationFeeInr = fee.toIntOrNull() ?: profile.consultationFeeInr,
                                opdTiming = timing,
                                clinicAddress = clinicAddress
                            )
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    shape = RoundedCornerShape(14.dp)
                ) { Text("Save & Open Doctor Dashboard") }
            }
        }
    }
}

// Page 4: Bespoke Executive Doctor Clinical Command Center
@Composable
fun DoctorDashboardScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onNavigate: (String) -> Unit,
    onStartNextConsultation: () -> Unit,
    onStartConsultationFor: (String) -> Unit,
    onOpenAppointmentDetails: (String) -> Unit,
    onOpenIpdPatient: (String) -> Unit,
    onCallPatient: (String) -> Unit = {},
    onMarkCompleted: (String) -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val doc = uiState.doctorProfile
    val cfg = uiState.featureConfig
    val isSuper = uiState.isMainAdmin
    var inspectedPatient by remember { mutableStateOf<DoctorOpdItem?>(null) }
    val todayOpd = uiState.opdQueue.filter { it.isToday }
    val waiting = todayOpd.count { it.status == QueueStatus.WAITING || it.status == QueueStatus.CALLED }
    val completed = todayOpd.count { it.status == QueueStatus.COMPLETED }
    val currentToken = todayOpd.firstOrNull { it.status == QueueStatus.IN_CONSULTATION }
    val nextPatient = todayOpd.firstOrNull { it.status == QueueStatus.WAITING }
    val pendingLabs = uiState.labOrders.count { !it.reviewed }
    val criticalIpd = uiState.ipdCases.count { it.condition == PatientCondition.CRITICAL }
    val pulseAnim = rememberInfiniteTransition(label = "opd_live_pulse")
    val liveDotAlpha by pulseAnim.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "live_dot"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Executive Sapphire-Emerald Clinical Hero Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(DocSapphireDeep, DocSapphireMid, DocEmeraldHero)
                        )
                    )
                    .statusBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 18.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            if (onOpenDrawer != null) {
                                IconButton(onClick = onOpenDrawer) {
                                    Icon(Icons.Default.Menu, contentDescription = "Open Doctor Navigation", tint = Color.White)
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                border = BorderStroke(2.dp, DocMintGlow),
                                color = Color.Transparent
                            ) {
                                DoctorAvatar(isFemale = false, contentDescription = doc.fullName, size = 50.dp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "EXECUTIVE CLINICAL SUITE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocMintGlow,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = doc.fullName,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "${doc.department} • ${doc.registrationNumber}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.84f)
                                )
                            }
                        }
                        Row {
                            if (cfg.liveChatEnabled || isSuper) {
                                IconButton(
                                    onClick = { onNavigate(DoctorRoutes.CHAT) },
                                    modifier = Modifier.testTag("doctor_header_chat_btn")
                                ) {
                                    BadgedBox(
                                        badge = {
                                            val chatCount = uiState.chatMessages.size
                                            if (chatCount > 0) {
                                                Badge(containerColor = DocMintGlow, contentColor = DocSapphireDeep) {
                                                    Text(if (chatCount > 9) "9+" else "$chatCount")
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Filled.Forum, contentDescription = "Live Team Chat", tint = Color.White)
                                    }
                                }
                            }
                            IconButton(onClick = { onNavigate(DoctorRoutes.NOTIFICATIONS) }) {
                                Icon(Icons.Outlined.Notifications, contentDescription = "Notifications", tint = Color.White)
                            }
                        }
                    }

                    // Live OPD Status + Cloud Sync Bar
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.14f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(DocMintGlow.copy(alpha = liveDotAlpha))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OPD LIVE • ${doc.shiftStatus}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = DocMintGlow.copy(alpha = 0.2f)
                        ) {
                            Text(
                                text = "Sync Active (${uiState.hospitalSyncEvents.size})",
                                style = MaterialTheme.typography.labelSmall,
                                color = DocMintGlow,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Now Serving Spotlight Card (inside Executive Hero)
                    if (cfg.doctorOpdQueueEnabled || isSuper) {
                        Surface(
                            onClick = { if (currentToken != null) inspectedPatient = currentToken },
                            shape = RoundedCornerShape(20.dp),
                            color = Color.White.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.22f)),
                            modifier = Modifier.fillMaxWidth().testTag("doctor_now_serving_card")
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "NOW SERVING • LIVE QUEUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DocMintGlow,
                                        fontWeight = FontWeight.Bold
                                    )
                                    StatusPill("$waiting Waiting", DocAmberGold.copy(alpha = 0.28f), Color.White)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "${currentToken?.tokenNumber ?: "READY"} — ${currentToken?.patientName ?: "No Active Patient"}",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Next up: ${nextPatient?.let { "${it.tokenNumber} (${it.patientName})" } ?: "All caught up"} • Done today: $completed",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.85f)
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = onStartNextConsultation,
                                        colors = ButtonDefaults.buttonColors(containerColor = DocMintGlow, contentColor = DocSapphireDeep),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f).testTag("doctor_call_next_btn")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, null, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Call Next", fontWeight = FontWeight.Bold)
                                    }
                                    OutlinedButton(
                                        onClick = { onNavigate(DoctorRoutes.OPD_QUEUE) },
                                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Queue Board", fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Live Admin Broadcast Notice
        if (cfg.hospitalNoticeBanner.isNotBlank()) {
            item {
                AdminBroadcastBanner(
                    noticeText = cfg.hospitalNoticeBanner,
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }

        // Executive 2x2 Clinical KPI Tiles
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DoctorExecutiveStatTile(
                        title = "Today's OPD",
                        value = "${todayOpd.size}",
                        subtitle = "$waiting waiting • $completed done",
                        accent = DocEmeraldHero,
                        icon = Icons.Filled.Groups,
                        modifier = Modifier.weight(1f)
                    )
                    DoctorExecutiveStatTile(
                        title = "IPD Inpatients",
                        value = "${uiState.ipdCases.size}",
                        subtitle = "$criticalIpd critical watch",
                        accent = if (criticalIpd > 0) MediDanger else DocIndigoAccent,
                        icon = Icons.Filled.LocalHospital,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    DoctorExecutiveStatTile(
                        title = "Pending Labs",
                        value = "$pendingLabs",
                        subtitle = "Awaiting sign-off",
                        accent = DocAmberGold,
                        icon = Icons.Filled.Biotech,
                        modifier = Modifier.weight(1f)
                    )
                    DoctorExecutiveStatTile(
                        title = "E-Prescriptions",
                        value = "${uiState.doctorPrescriptions.size}",
                        subtitle = "Digital Rx synced",
                        accent = DocSapphireMid,
                        icon = Icons.Filled.EditNote,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // UPFRONT Today's Live OPD Queue (Tap any patient for ALL details + WhatsApp/SMS Alerts)
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader("Live OPD Queue — Tap Patient for Full Info", "Full Queue", { onNavigate(DoctorRoutes.OPD_QUEUE) })
            }
        }
        items(todayOpd.take(4), key = { it.appointmentId }) { apt ->
            val hasAllergy = apt.allergies.isNotBlank() && !apt.allergies.equals("None", ignoreCase = true)
            MediCareCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("dashboard_queue_patient_${apt.appointmentId}"),
                onClick = { inspectedPatient = apt }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${apt.tokenNumber} • ${apt.patientName}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${apt.age}y ${apt.gender} • ${apt.bloodGroup} • ${apt.timeSlot} • ${apt.consultationType}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("BP ${apt.lastBp} • SpO2 ${apt.lastSpo2} • ${apt.reason}", style = MaterialTheme.typography.labelSmall, color = DocSapphireMid, maxLines = 1)
                    }
                    QueueStatusBadge(apt.status)
                }
                if (hasAllergy) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StatusPill("Allergy: ${apt.allergies}", MediDangerBg, MediDanger)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        onClick = { onStartConsultationFor(apt.appointmentId) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DocSapphireDeep),
                        modifier = Modifier.weight(1f)
                    ) { Text("Open EMR") }
                    OutlinedButton(
                        onClick = { inspectedPatient = apt },
                        shape = RoundedCornerShape(10.dp)
                    ) { Text("Full Info & Alert") }
                }
            }
        }

        // 6-Tile Clinical Workstation Grid
        item {
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionHeader("Clinical Workstation")
                val workstation = buildList {
                    if (cfg.doctorOpdQueueEnabled || isSuper) {
                        add(Triple("OPD EMR", Icons.Filled.MedicalInformation, DoctorRoutes.consultation(currentToken?.appointmentId ?: "APT-2026-9041")))
                    }
                    if (cfg.doctorPrescriptionEnabled || isSuper) {
                        add(Triple("E-Rx Studio", Icons.Filled.EditNote, DoctorRoutes.E_PRESCRIPTION))
                    }
                    if (cfg.doctorIpdRoundsEnabled || isSuper) {
                        add(Triple("IPD Rounds", Icons.Filled.FactCheck, DoctorRoutes.DOCTOR_ROUNDS))
                    }
                    if (cfg.doctorLabOrdersEnabled || isSuper) {
                        add(Triple("Lab Review", Icons.Filled.Science, DoctorRoutes.LAB_REVIEW))
                    }
                    if (cfg.doctorNurseOrdersEnabled || isSuper) {
                        add(Triple("Nurse Orders", Icons.Filled.HealthAndSafety, DoctorRoutes.NURSE_INSTRUCTIONS))
                    }
                    if (cfg.liveChatEnabled || isSuper) {
                        add(Triple("Live Chat", Icons.Filled.Forum, DoctorRoutes.CHAT))
                    }
                }
                workstation.chunked(3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { (title, icon, route) ->
                            Surface(
                                onClick = { onNavigate(route) },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                tonalElevation = 2.dp,
                                modifier = Modifier.weight(1f)
                            ) {
                                Column(
                                    modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(40.dp)
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(DocSurfaceTint),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = title, tint = DocSapphireDeep, modifier = Modifier.size(22.dp))
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        repeat(3 - row.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        // Admitted IPD Watchlist
        item {
            Box(modifier = Modifier.padding(horizontal = 16.dp)) {
                SectionHeader("My IPD Watchlist", "All IPD", { onNavigate(DoctorRoutes.IPD_PATIENTS) })
            }
        }
        items(uiState.ipdCases.take(3), key = { it.admissionId }) { ipd ->
            MediCareCard(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                onClick = { onOpenIpdPatient(ipd.admissionId) }
            ) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ipd.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("${ipd.roomNumber} / ${ipd.bedNumber} • ${ipd.diagnosis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    ConditionBadge(ipd.condition)
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { onOpenIpdPatient(ipd.admissionId) }, shape = RoundedCornerShape(10.dp), modifier = Modifier.weight(1f)) { Text("Patient Chart") }
                    Button(
                        onClick = { onNavigate(DoctorRoutes.DOCTOR_ROUNDS) },
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DocEmeraldHero),
                        modifier = Modifier.weight(1f)
                    ) { Text("Start Round") }
                }
            }
        }
    }

    inspectedPatient?.let { patient ->
        PatientQueueFullDetailsSheet(
            patient = patient,
            doctorName = doc.fullName,
            featureConfig = cfg,
            pastConsultations = uiState.consultations.filter { it.patientId == patient.patientId || it.patientName.equals(patient.patientName, ignoreCase = true) },
            patientLabs = uiState.labOrders.filter { it.patientId == patient.patientId || it.patientName.equals(patient.patientName, ignoreCase = true) },
            onDismiss = { inspectedPatient = null },
            onCallPatient = { onCallPatient(patient.appointmentId) },
            onStartConsult = { onStartConsultationFor(patient.appointmentId) },
            onOpenPrescription = { onNavigate(DoctorRoutes.E_PRESCRIPTION) },
            onMarkCompleted = { onMarkCompleted(patient.appointmentId) },
            onToast = onToast
        )
    }
}

@Composable
private fun DoctorExecutiveStatTile(
    title: String,
    value: String,
    subtitle: String,
    accent: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        tonalElevation = 1.dp,
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(title, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.SemiBold)
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium, color = accent, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

// Page 5: My Appointments
@Composable
fun DoctorAppointmentsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onViewDetails: (String) -> Unit,
    onStartConsult: (String) -> Unit,
    onMarkCompleted: (String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var typeFilter by remember { mutableStateOf("All") }
    val list = uiState.opdQueue.filter { item ->
        val tabMatch = when (tab) {
            0 -> item.isToday && item.status != QueueStatus.COMPLETED
            1 -> !item.isToday
            else -> item.status == QueueStatus.COMPLETED
        }
        val typeMatch = typeFilter == "All" || item.consultationType == typeFilter
        tabMatch && typeMatch
    }

    Scaffold(topBar = { MediCareTopBar("Doctor Appointments", "${uiState.opdQueue.size} total", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            TabRow(selectedTabIndex = tab) {
                listOf("Today", "Upcoming", "Completed").forEachIndexed { i, t ->
                    Tab(selected = tab == i, onClick = { tab = i }, text = { Text(t) })
                }
            }
            Row(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("All", "OPD", "Follow-up").forEach { tf ->
                    FilterChip(selected = typeFilter == tf, onClick = { typeFilter = tf }, label = { Text(tf) })
                }
            }
            if (list.isEmpty()) {
                EmptyStateView("No Appointments", "No appointments match the selected filter.")
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(list, key = { it.appointmentId }) { apt ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${apt.patientName} (${apt.tokenNumber})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${apt.patientId} • ${apt.date} • ${apt.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${apt.consultationType} • ${apt.reason}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                }
                                QueueStatusBadge(apt.status)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(onClick = { onViewDetails(apt.appointmentId) }, modifier = Modifier.weight(1f)) { Text("Details") }
                                Button(onClick = { onStartConsult(apt.appointmentId) }, modifier = Modifier.weight(1f)) { Text("Consult") }
                                if (apt.status != QueueStatus.COMPLETED) {
                                    OutlinedButton(onClick = { onMarkCompleted(apt.appointmentId) }) { Text("Done") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Page 6: Appointment Details
@Composable
fun DoctorAppointmentDetailsScreen(
    apt: DoctorOpdItem,
    onBack: () -> Unit,
    onStartConsult: () -> Unit,
    onViewHistory: () -> Unit,
    onRescheduleRequest: () -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Appointment Details", apt.appointmentId, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text(apt.patientName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text("${apt.patientId} • ${apt.age} yrs • ${apt.gender} • Blood ${apt.bloodGroup}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                KeyValueRow("Appointment ID", apt.appointmentId)
                KeyValueRow("Token Number", apt.tokenNumber, valueColor = MediTeal, boldValue = true)
                KeyValueRow("Date & Time", "${apt.date} • ${apt.timeSlot}")
                KeyValueRow("Consultation Type", apt.consultationType)
                KeyValueRow("Reason", apt.reason)
                KeyValueRow("Known Allergies", apt.allergies, valueColor = MediDanger, boldValue = true)
            }
            Button(onClick = onStartConsult, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Start OPD Consultation") }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedButton(onClick = onViewHistory, modifier = Modifier.weight(1f)) { Text("Medical History") }
                OutlinedButton(onClick = onRescheduleRequest, modifier = Modifier.weight(1f)) { Text("Reschedule") }
            }
        }
    }
}

// Page 7: OPD Patient Queue (Tap ANY Patient Card -> Full Clinical Details + WhatsApp/SMS Alerts)
@Composable
fun DoctorOpdQueueScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onCallPatient: (String) -> Unit,
    onStartConsult: (String) -> Unit,
    onSkipPatient: (String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onOpenPrescription: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val today = uiState.opdQueue.filter { it.isToday }
    val cfg = uiState.featureConfig
    var inspectedPatient by remember { mutableStateOf<DoctorOpdItem?>(null) }

    val channelStatus = when {
        cfg.alertWhatsAppEnabled && cfg.alertSmsEnabled -> "WhatsApp + SMS Alerts Active"
        cfg.alertWhatsAppEnabled -> "WhatsApp Alerts Active"
        cfg.alertSmsEnabled -> "SMS Alerts Active"
        else -> "WhatsApp & SMS Paused by Admin"
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Live OPD Patient Queue",
                subtitle = "${today.count { it.status == QueueStatus.WAITING }} waiting • Tap patient for full info",
                onMenuClick = onOpenDrawer
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(
                    color = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) MediTealSoft else MediWarningBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().testTag("doctor_queue_alert_channel_banner")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Icon(
                                imageVector = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) Icons.Filled.NotificationsActive else Icons.Filled.NotificationsOff,
                                contentDescription = null,
                                tint = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) MediTealDark else MediWarning,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = channelStatus,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) MediTealDark else MediNavy,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Click any patient card to view complete vitals, allergies, meds & send token/follow-up alerts",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            items(today, key = { it.appointmentId }) { q ->
                val hasAllergy = q.allergies.isNotBlank() && !q.allergies.equals("None", ignoreCase = true)
                MediCareCard(
                    onClick = { inspectedPatient = q },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("queue_patient_card_${q.appointmentId}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${q.tokenNumber} — ${q.patientName}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "${q.age}y ${q.gender} • Blood ${q.bloodGroup} • ${q.timeSlot} • Wait: ${q.waitingMins} min",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                "BP ${q.lastBp} • Pulse ${q.lastPulse} • SpO2 ${q.lastSpo2}",
                                style = MaterialTheme.typography.labelSmall,
                                color = DocSapphireMid,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = q.reason,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        QueueStatusBadge(q.status)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (hasAllergy) {
                            StatusPill("Allergy: ${q.allergies}", MediDangerBg, MediDanger)
                        } else {
                            StatusPill(q.paymentStatus, MediSuccessBg, MediSuccess)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MediTeal, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Tap for full details", style = MaterialTheme.typography.labelSmall, color = MediTeal, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onCallPatient(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("Call", style = MaterialTheme.typography.labelSmall) }
                        Button(onClick = { onStartConsult(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 10.dp), modifier = Modifier.weight(1f)) { Text("Start Consult", style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { onSkipPatient(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("Skip", style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { onMarkCompleted(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("Done", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }

    inspectedPatient?.let { patient ->
        PatientQueueFullDetailsSheet(
            patient = patient,
            doctorName = uiState.doctorProfile.fullName,
            featureConfig = cfg,
            pastConsultations = uiState.consultations.filter { it.patientId == patient.patientId || it.patientName.equals(patient.patientName, ignoreCase = true) },
            patientLabs = uiState.labOrders.filter { it.patientId == patient.patientId || it.patientName.equals(patient.patientName, ignoreCase = true) },
            onDismiss = { inspectedPatient = null },
            onCallPatient = { onCallPatient(patient.appointmentId) },
            onStartConsult = { onStartConsult(patient.appointmentId) },
            onOpenPrescription = onOpenPrescription,
            onMarkCompleted = { onMarkCompleted(patient.appointmentId) },
            onToast = onToast
        )
    }
}

// Page 8: OPD Consultation EMR
@Composable
fun DoctorConsultationEmrScreen(
    apt: DoctorOpdItem,
    onBack: () -> Unit,
    onSaveConsultation: (ConsultationRecord, Boolean) -> Unit,
    onOpenPrescriptionBuilder: () -> Unit,
    onOpenLabOrders: () -> Unit,
    onOpenHistory: () -> Unit
) {
    var chiefComplaint by remember { mutableStateOf(apt.reason) }
    var symptoms by remember { mutableStateOf("Mild fatigue, occasional palpitations") }
    var duration by remember { mutableStateOf("3 Days • Mild-Moderate") }
    var bp by remember { mutableStateOf("126/80") }
    var pulse by remember { mutableStateOf("76") }
    var temp by remember { mutableStateOf("98.4°F") }
    var rr by remember { mutableStateOf("16/min") }
    var spo2 by remember { mutableStateOf("99%") }
    var weight by remember { mutableStateOf("72 kg") }
    var bloodSugar by remember { mutableStateOf("106 mg/dL") }
    var exam by remember { mutableStateOf("CVS: S1 S2 normal, no murmur. Chest clear bilaterally.") }
    var primaryDx by remember { mutableStateOf("Essential Hypertension — Controlled") }
    var secondaryDx by remember { mutableStateOf("Borderline Dyslipidemia") }
    var treatmentPlan by remember { mutableStateOf("Continue daily antihypertensive, low-salt diet, 30 min cardio.") }
    var followUpDate by remember { mutableStateOf("26 Dec 2026") }

    Scaffold(topBar = { MediCareTopBar("OPD Consultation EMR", "${apt.patientName} (${apt.tokenNumber})", onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Patient Strip
            MediCareCard(containerColor = MediTealSoft, modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(apt.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Text("${apt.patientId} • ${apt.age}y ${apt.gender} • Blood ${apt.bloodGroup}", style = MaterialTheme.typography.bodySmall)
                        Text("Allergies: ${apt.allergies}", style = MaterialTheme.typography.labelSmall, color = MediDanger, fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(onClick = onOpenHistory) { Text("History") }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Symptoms & Chief Complaint", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = chiefComplaint, onValueChange = { chiefComplaint = it }, label = { Text("Chief Complaint") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Symptoms") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = duration, onValueChange = { duration = it }, label = { Text("Duration & Severity") }, modifier = Modifier.fillMaxWidth())
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Patient Vitals", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = bp, onValueChange = { bp = it }, label = { Text("BP (mmHg)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = pulse, onValueChange = { pulse = it }, label = { Text("Pulse") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = spo2, onValueChange = { spo2 = it }, label = { Text("SpO2") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = rr, onValueChange = { rr = it }, label = { Text("Resp") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = weight, onValueChange = { weight = it }, label = { Text("Weight") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = bloodSugar, onValueChange = { bloodSugar = it }, label = { Text("Blood Sugar") }, modifier = Modifier.weight(1f))
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Clinical Exam & Diagnosis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = exam, onValueChange = { exam = it }, label = { Text("General & System Examination") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = primaryDx, onValueChange = { primaryDx = it }, label = { Text("Primary Diagnosis") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = secondaryDx, onValueChange = { secondaryDx = it }, label = { Text("Secondary Diagnosis") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = treatmentPlan, onValueChange = { treatmentPlan = it }, label = { Text("Treatment Plan & Advice") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = followUpDate, onValueChange = { followUpDate = it }, label = { Text("Follow-up Date") }, modifier = Modifier.fillMaxWidth())
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = onOpenPrescriptionBuilder, modifier = Modifier.weight(1f)) { Text("Generate E-Rx") }
                OutlinedButton(onClick = onOpenLabOrders, modifier = Modifier.weight(1f)) { Text("Order Labs") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        onSaveConsultation(
                            ConsultationRecord("CON-${Random.nextInt(800, 999)}", apt.patientId, apt.patientName, "26 Nov 2026", apt.department, chiefComplaint, symptoms, bp, pulse, temp, spo2, primaryDx, secondaryDx, exam, treatmentPlan, followUpDate),
                            false
                        )
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Save Draft") }
                Button(
                    onClick = {
                        onSaveConsultation(
                            ConsultationRecord("CON-${Random.nextInt(800, 999)}", apt.patientId, apt.patientName, "26 Nov 2026", apt.department, chiefComplaint, symptoms, bp, pulse, temp, spo2, primaryDx, secondaryDx, exam, treatmentPlan, followUpDate),
                            true
                        )
                        onBack()
                    },
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Complete Visit") }
            }
        }
    }
}

// Page 9: Patient Medical History
@Composable
fun DoctorPatientHistoryScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Patient Medical History", "Chronological EMR Timeline", onBack = onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Rohan Sharma (PAT-MC-2026-4819)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    KeyValueRow("Allergies", "Penicillin (Mild Rash)", valueColor = MediDanger, boldValue = true)
                    KeyValueRow("Chronic Conditions", "Borderline Dyslipidemia, Mild Vitamin D Insufficiency")
                    KeyValueRow("Surgical History", "Laparoscopic Appendectomy (Mar 2019)")
                    KeyValueRow("Family History", "Father: Essential Hypertension (Type 2 managed)")
                }
            }
            item { SectionHeader("Past Consultations & Diagnoses") }
            items(uiState.consultations, key = { it.id }) { c ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(c.primaryDiagnosis, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(c.date, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    }
                    Text("${c.patientName} • BP ${c.bp} • SpO2 ${c.spo2}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text("Plan: ${c.treatmentPlan}", style = MaterialTheme.typography.bodySmall)
                }
            }
            item { SectionHeader("Recent Lab Orders & Results") }
            items(uiState.labOrders.take(3), key = { it.id }) { lab ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("${lab.testName} (${lab.date})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text(lab.summary, style = MaterialTheme.typography.bodySmall, color = if (lab.isAbnormal) MediDanger else MediSuccess)
                }
            }
        }
    }
}

// Page 10: E-Prescription Builder
@Composable
fun DoctorEPrescriptionScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onSaveAndPreview: (DoctorPrescriptionRecord) -> Unit,
    onToast: (String) -> Unit
) {
    var patientName by remember { mutableStateOf("Rohan Sharma") }
    var diagnosis by remember { mutableStateOf("Controlled Essential Hypertension") }
    var symptoms by remember { mutableStateOf("Routine OPD cardiac review") }
    var labRec by remember { mutableStateOf("Fasting Lipid Profile, HbA1c") }
    var advice by remember { mutableStateOf("Brisk walk 30 mins daily, restrict salt < 2g/day.") }
    var followUp by remember { mutableStateOf("26 Dec 2026") }

    val medicines = remember {
        mutableStateListOf(
            MedicineItem("Telma 40 (Telmisartan)", "40 mg", true, false, false, "After breakfast", "30 Days"),
            MedicineItem("Rosuvas 5", "5 mg", false, false, true, "After dinner", "30 Days")
        )
    }

    var newMedName by remember { mutableStateOf("") }
    var newDosage by remember { mutableStateOf("1 Tab") }
    var newDuration by remember { mutableStateOf("15 Days") }
    var newTiming by remember { mutableStateOf("After food") }
    var mMorning by remember { mutableStateOf(true) }
    var mAfternoon by remember { mutableStateOf(false) }
    var mNight by remember { mutableStateOf(true) }

    Scaffold(topBar = { MediCareTopBar("E-Prescription Builder", uiState.doctorProfile.fullName, onMenuClick = onOpenDrawer) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Patient & Diagnosis", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Primary Diagnosis") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Symptoms / Clinical Notes") }, modifier = Modifier.fillMaxWidth())
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Prescribed Medicines (${medicines.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                medicines.forEachIndexed { idx, med ->
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${idx + 1}. ${med.name} (${med.dosage})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${if (med.morning) "1" else "0"}-${if (med.afternoon) "1" else "0"}-${if (med.night) "1" else "0"} • ${med.timingNote} • ${med.duration}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        }
                        IconButton(onClick = { medicines.removeAt(idx) }) {
                            Icon(Icons.Outlined.Delete, contentDescription = "Remove medicine", tint = MediDanger)
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Text("Add Medicine", style = MaterialTheme.typography.labelLarge)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = newMedName, onValueChange = { newMedName = it }, label = { Text("Medicine Name & Strength") }, placeholder = { Text("e.g., Ecosprin 75mg") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = newDosage, onValueChange = { newDosage = it }, label = { Text("Dosage") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = newDuration, onValueChange = { newDuration = it }, label = { Text("Duration") }, modifier = Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = mMorning, onClick = { mMorning = !mMorning }, label = { Text("Morning") })
                    FilterChip(selected = mAfternoon, onClick = { mAfternoon = !mAfternoon }, label = { Text("Afternoon") })
                    FilterChip(selected = mNight, onClick = { mNight = !mNight }, label = { Text("Night") })
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = newTiming == "Before food", onClick = { newTiming = "Before food" }, label = { Text("Before food") })
                    FilterChip(selected = newTiming == "After food", onClick = { newTiming = "After food" }, label = { Text("After food") })
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = {
                        if (newMedName.isBlank()) {
                            onToast("Enter a medicine name first")
                        } else {
                            medicines.add(MedicineItem(newMedName.trim(), newDosage, mMorning, mAfternoon, mNight, newTiming, newDuration))
                            newMedName = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add Medicine to Rx")
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = labRec, onValueChange = { labRec = it }, label = { Text("Lab Test Recommendations") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = advice, onValueChange = { advice = it }, label = { Text("Clinical Advice") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = followUp, onValueChange = { followUp = it }, label = { Text("Follow-up Date") }, modifier = Modifier.fillMaxWidth())
            }

            Button(
                onClick = {
                    val rx = DoctorPrescriptionRecord(
                        id = "ERX-2026-${Random.nextInt(810, 999)}",
                        patientName = patientName.ifBlank { "Patient" },
                        patientId = "PAT-MC-2026-4819",
                        ageGender = "32 yrs / Male",
                        date = "26 Nov 2026",
                        diagnosis = diagnosis,
                        symptoms = symptoms,
                        medicines = medicines.toList(),
                        labRecommendations = labRec,
                        advice = advice,
                        followUpDate = followUp
                    )
                    onSaveAndPreview(rx)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_preview_erx_button")
            ) { Text("Save & Preview Prescription") }
        }
    }
}

// Page 11: Prescription Preview
@Composable
fun DoctorPrescriptionPreviewScreen(
    rx: DoctorPrescriptionRecord,
    doctor: DoctorAccountProfile,
    onBack: () -> Unit,
    onToast: (String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Prescription Preview", rx.id, onBack = onBack) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                        contentDescription = "Hospital Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.size(44.dp).clip(RoundedCornerShape(10.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(doctor.hospitalName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTeal)
                        Text("${doctor.fullName} • ${doctor.qualification}", style = MaterialTheme.typography.bodySmall)
                        Text("Reg: ${doctor.registrationNumber} • ${doctor.department}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                KeyValueRow("Patient", "${rx.patientName} (${rx.patientId})", boldValue = true)
                KeyValueRow("Date", rx.date)
                KeyValueRow("Diagnosis", rx.diagnosis, boldValue = true)
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("Rx Medicines", style = MaterialTheme.typography.titleSmall, color = MediTeal, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                rx.medicines.forEachIndexed { idx, m ->
                    Text("${idx + 1}. ${m.name} — ${m.dosage}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                    Text("   ${if (m.morning) "Morning " else ""}${if (m.afternoon) "Afternoon " else ""}${if (m.night) "Night" else ""} • ${m.timingNote} • ${m.duration}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(4.dp))
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                KeyValueRow("Lab Advice", rx.labRecommendations)
                KeyValueRow("Instructions", rx.advice)
                KeyValueRow("Follow-up", rx.followUpDate, valueColor = MediTeal, boldValue = true)
                Spacer(modifier = Modifier.height(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Digitally Signed", style = MaterialTheme.typography.labelSmall, color = MediSuccess)
                        Text(doctor.fullName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(doctor.registrationNumber, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = { onToast("Prescription ${rx.id}.pdf downloaded (Demo)") }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Download PDF") }
                OutlinedButton(onClick = { onToast("Sent ${rx.id} to hospital printer (Demo)") }, modifier = Modifier.weight(1f).height(48.dp)) { Text("Print") }
            }
        }
    }
}

@Composable
fun QueueStatusBadge(status: QueueStatus) {
    val (bg, fg) = when (status) {
        QueueStatus.IN_CONSULTATION -> MediTealSoft to MediTealDark
        QueueStatus.WAITING -> MediWarningBg to MediWarning
        QueueStatus.CALLED -> MediInfoBg to MediInfo
        QueueStatus.COMPLETED -> MediSuccessBg to MediSuccess
        QueueStatus.SKIPPED, QueueStatus.CANCELLED -> MediDangerBg to MediDanger
    }
    StatusPill(status.label, bg, fg)
}

@Composable
fun ConditionBadge(condition: PatientCondition) {
    val (bg, fg) = when (condition) {
        PatientCondition.STABLE -> MediSuccessBg to MediSuccess
        PatientCondition.OBSERVATION -> MediWarningBg to MediWarning
        PatientCondition.CRITICAL -> MediDangerBg to MediDanger
    }
    StatusPill(condition.label, bg, fg)
}
