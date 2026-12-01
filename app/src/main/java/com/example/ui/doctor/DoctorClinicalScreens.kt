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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.viewmodel.HmsSuiteUiState
import kotlinx.coroutines.launch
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
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onNavigate: (String) -> Unit,
    onStartNextConsultation: () -> Unit,
    onStartConsultationFor: (String) -> Unit,
    onOpenAppointmentDetails: (String) -> Unit,
    onOpenIpdPatient: (String) -> Unit,
    onCallPatient: (String) -> Unit = {},
    onMarkCompleted: (String) -> Unit = {},
    onAddWalkInPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String,
        lastTemp: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onOpenHistoryFor: (String) -> Unit = { onNavigate(DoctorRoutes.PATIENT_HISTORY) },
    onOpenPrescriptionFor: (DoctorOpdItem) -> Unit = { onNavigate(DoctorRoutes.E_PRESCRIPTION) },
    onUpdateFollowUpDate: (String, String) -> Unit = { _, _ -> },
    onToast: (String) -> Unit = {}
) {
    val doc = uiState.doctorProfile
    val cfg = uiState.featureConfig
    val isSuper = uiState.isMainAdmin
    var inspectedPatient by remember { mutableStateOf<DoctorOpdItem?>(null) }
    var showAddWalkInSheet by remember { mutableStateOf(false) }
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
                            if (showSwitchPortal) {
                                IconButton(
                                    onClick = onSwitchPortal,
                                    modifier = Modifier.testTag("doctor_header_switch_portal_btn")
                                ) {
                                    Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Hospital Portal", tint = Color.White)
                                }
                            }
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

        // UPFRONT Today's Live OPD Queue (Tap any patient for Details, Prescription, Medical History & Follow-up)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Live OPD Queue", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap patient for details, Rx, history & follow-up", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(
                        onClick = { showAddWalkInSheet = true },
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier.height(36.dp).testTag("dashboard_add_patient_btn")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                    TextButton(onClick = { onNavigate(DoctorRoutes.OPD_QUEUE) }) {
                        Text("Queue")
                    }
                }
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
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (hasAllergy) {
                        StatusPill("Allergy: ${apt.allergies}", MediDangerBg, MediDanger)
                    }
                    StatusPill("Follow-up: ${apt.followUpDate.ifBlank { "Set Date" }}", MediTealSoft, MediTealDark)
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
                    ) { Text("Patient Details") }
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
        val latestPatient = uiState.opdQueue.find { it.appointmentId == patient.appointmentId } ?: patient
        PatientQueueFullDetailsSheet(
            patient = latestPatient,
            doctorName = doc.fullName,
            pastConsultations = uiState.consultations.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            pastPrescriptions = uiState.doctorPrescriptions.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            patientLabs = uiState.labOrders.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            onDismiss = { inspectedPatient = null },
            onCallPatient = { onCallPatient(latestPatient.appointmentId) },
            onStartConsult = { onStartConsultationFor(latestPatient.appointmentId) },
            onOpenPrescription = { onOpenPrescriptionFor(latestPatient) },
            onOpenHistory = { onOpenHistoryFor(latestPatient.patientName) },
            onUpdateFollowUpDate = { newDate ->
                onUpdateFollowUpDate(latestPatient.appointmentId, newDate)
                inspectedPatient = latestPatient.copy(followUpDate = newDate)
            },
            onMarkCompleted = { onMarkCompleted(latestPatient.appointmentId) },
            onToast = onToast
        )
    }

    if (showAddWalkInSheet) {
        AddWalkInPatientSheet(
            onDismiss = { showAddWalkInSheet = false },
            onAddPatient = { name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp ->
                onAddWalkInPatient(name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp)
                showAddWalkInSheet = false
            }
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

// Page 7: OPD Patient Queue (Tap ANY Patient -> Details, Rx, History, Follow-up Date + On-The-Fly Add Patient)
@Composable
fun DoctorOpdQueueScreen(
    uiState: HmsSuiteUiState,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onCallPatient: (String) -> Unit,
    onStartConsult: (String) -> Unit,
    onSkipPatient: (String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onOpenPrescription: () -> Unit = {},
    onOpenPrescriptionFor: (DoctorOpdItem) -> Unit = { onOpenPrescription() },
    onOpenHistory: (String) -> Unit = {},
    onUpdateFollowUpDate: (String, String) -> Unit = { _, _ -> },
    onAddWalkInPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String,
        lastTemp: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onToast: (String) -> Unit = {}
) {
    val today = uiState.opdQueue.filter { it.isToday }
    var inspectedPatient by remember { mutableStateOf<DoctorOpdItem?>(null) }
    var showAddPatientSheet by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Live OPD Patient Queue",
                subtitle = "${today.count { it.status == QueueStatus.WAITING }} waiting • Tap patient for details & Rx",
                onMenuClick = onOpenDrawer,
                actions = {
                    if (showSwitchPortal) {
                        IconButton(
                            onClick = onSwitchPortal,
                            modifier = Modifier.testTag("doctor_queue_switch_portal_btn")
                        ) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Hospital Portal", tint = MediTealDark)
                        }
                    }
                    TextButton(
                        onClick = { showAddPatientSheet = true },
                        modifier = Modifier.testTag("doctor_queue_add_patient_top_btn")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Patient", fontWeight = FontWeight.Bold)
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddPatientSheet = true },
                containerColor = DocSapphireDeep,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.PersonAdd, contentDescription = null) },
                text = { Text("Add Patient", fontWeight = FontWeight.Bold) },
                modifier = Modifier.testTag("doctor_add_patient_fab")
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 88.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            if (hasAllergy) {
                                StatusPill("Allergy: ${q.allergies}", MediDangerBg, MediDanger)
                            } else {
                                StatusPill("Follow-up: ${q.followUpDate.ifBlank { "Set Date" }}", MediTealSoft, MediTealDark)
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Info, contentDescription = null, tint = MediTeal, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Details, Rx & History", style = MaterialTheme.typography.labelSmall, color = MediTeal, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onOpenHistory(q.patientName) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("History", style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { onOpenPrescriptionFor(q) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("E-Rx", style = MaterialTheme.typography.labelSmall) }
                        Button(onClick = { onStartConsult(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 10.dp), modifier = Modifier.weight(1f)) { Text("Consult", style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { onMarkCompleted(q.appointmentId) }, contentPadding = PaddingValues(horizontal = 8.dp)) { Text("Done", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }

    inspectedPatient?.let { patient ->
        val latestPatient = uiState.opdQueue.find { it.appointmentId == patient.appointmentId } ?: patient
        PatientQueueFullDetailsSheet(
            patient = latestPatient,
            doctorName = uiState.doctorProfile.fullName,
            pastConsultations = uiState.consultations.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            pastPrescriptions = uiState.doctorPrescriptions.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            patientLabs = uiState.labOrders.filter { it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true) },
            onDismiss = { inspectedPatient = null },
            onCallPatient = { onCallPatient(latestPatient.appointmentId) },
            onStartConsult = { onStartConsult(latestPatient.appointmentId) },
            onOpenPrescription = { onOpenPrescriptionFor(latestPatient) },
            onOpenHistory = { onOpenHistory(latestPatient.patientName) },
            onUpdateFollowUpDate = { newDate ->
                onUpdateFollowUpDate(latestPatient.appointmentId, newDate)
                inspectedPatient = latestPatient.copy(followUpDate = newDate)
            },
            onMarkCompleted = { onMarkCompleted(latestPatient.appointmentId) },
            onToast = onToast
        )
    }

    if (showAddPatientSheet) {
        AddWalkInPatientSheet(
            onDismiss = { showAddPatientSheet = false },
            onAddPatient = { name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp ->
                onAddWalkInPatient(name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp)
                showAddPatientSheet = false
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWalkInPatientSheet(
    onDismiss: () -> Unit,
    onAddPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String,
        lastTemp: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var ageText by remember { mutableStateOf("32") }
    var gender by remember { mutableStateOf("Male") }
    var mobile by remember { mutableStateOf("") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var reason by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("None") }
    var followUpDate by remember { mutableStateOf("After 7 Days") }
    var bp by remember { mutableStateOf("120/80 mmHg") }
    var temp by remember { mutableStateOf("98.4°F") }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.testTag("add_walkin_patient_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("Add Walk-In Patient to Queue", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = DocSapphireDeep)
            Text("Patient gets an instant OPD token and appears immediately in Queue, Details, E-Rx & History.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; errorMsg = null },
                label = { Text("Patient Full Name *") },
                placeholder = { Text("e.g., Suresh Patil") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("walkin_patient_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ageText,
                    onValueChange = { ageText = it.filter { ch -> ch.isDigit() }.take(3) },
                    label = { Text("Age") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.9f)
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile") },
                    placeholder = { Text("+91 98...") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.4f)
                )
            }
            Text("Gender", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Male", "Female", "Other").forEach { g ->
                    FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g) })
                }
            }
            Text("Blood Group", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("O+", "A+", "B+", "AB+", "O-", "A-", "B-")) { bg ->
                    FilterChip(selected = bloodGroup == bg, onClick = { bloodGroup = bg }, label = { Text(bg) })
                }
            }
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it; errorMsg = null },
                label = { Text("Chief Complaint / Symptoms *") },
                placeholder = { Text("e.g., Fever & cough since 2 days") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("walkin_patient_reason_input")
            )
            OutlinedTextField(
                value = allergies,
                onValueChange = { allergies = it },
                label = { Text("Known Allergies") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = bp, onValueChange = { bp = it }, label = { Text("BP") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                OutlinedTextField(value = temp, onValueChange = { temp = it }, label = { Text("Temp") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
            }
            Text("Follow-up Date", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("After 3 Days", "After 7 Days", "After 15 Days", "After 1 Month")) { f ->
                    FilterChip(selected = followUpDate == f, onClick = { followUpDate = f }, label = { Text(f, style = MaterialTheme.typography.labelSmall) })
                }
            }
            OutlinedTextField(
                value = followUpDate,
                onValueChange = { followUpDate = it },
                label = { Text("Follow-up Schedule") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            if (errorMsg != null) {
                Text(errorMsg!!, color = MediDanger, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            }
            Button(
                onClick = {
                    if (name.isBlank()) {
                        errorMsg = "Please enter patient's full name"
                    } else {
                        onAddPatient(
                            name,
                            ageText.toIntOrNull() ?: 32,
                            gender,
                            mobile,
                            bloodGroup,
                            reason.ifBlank { "OPD Consultation" },
                            allergies,
                            followUpDate,
                            bp,
                            temp
                        )
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DocSapphireDeep),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("walkin_patient_submit_btn")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Patient & Issue Token", fontWeight = FontWeight.Bold)
            }
        }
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

// Page 9: Previous Medical History (Dynamic Patient Selector + Consultations + Past E-Rx + Labs)
@Composable
fun DoctorPatientHistoryScreen(
    uiState: HmsSuiteUiState,
    initialPatientName: String? = null,
    onBack: () -> Unit
) {
    val patientNames = remember(uiState.opdQueue, uiState.consultations, uiState.doctorPrescriptions) {
        (uiState.opdQueue.map { it.patientName } +
            uiState.consultations.map { it.patientName } +
            uiState.doctorPrescriptions.map { it.patientName })
            .distinct()
            .ifEmpty { listOf("Rohan Sharma") }
    }
    var selectedName by remember(initialPatientName, patientNames) {
        mutableStateOf(
            initialPatientName?.takeIf { it in patientNames } ?: patientNames.first()
        )
    }
    val opdMatch = uiState.opdQueue.find { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientConsultations = uiState.consultations.filter { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientPrescriptions = uiState.doctorPrescriptions.filter { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientLabs = uiState.labOrders.filter { it.patientName.equals(selectedName, ignoreCase = true) }

    Scaffold(topBar = { MediCareTopBar("Previous Medical History", selectedName, onBack = onBack) }) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(patientNames) { name ->
                        FilterChip(
                            selected = selectedName.equals(name, ignoreCase = true),
                            onClick = { selectedName = name },
                            label = { Text(name) }
                        )
                    }
                }
            }
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "$selectedName (${opdMatch?.patientId ?: patientConsultations.firstOrNull()?.patientId ?: "PAT-OPD"})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    KeyValueRow("Allergies", opdMatch?.allergies ?: "Penicillin (Mild Rash)", valueColor = MediDanger, boldValue = true)
                    KeyValueRow("Chronic Conditions", opdMatch?.chronicConditions ?: "Borderline Dyslipidemia, Routine Follow-up")
                    KeyValueRow("Current Medications", opdMatch?.currentMedications ?: "Per latest E-Rx")
                    KeyValueRow("Follow-up Date", opdMatch?.followUpDate ?: patientConsultations.firstOrNull()?.followUpDate ?: "Not Set", valueColor = MediTeal, boldValue = true)
                }
            }
            item { SectionHeader("Past Consultations & Diagnoses (${patientConsultations.size})") }
            if (patientConsultations.isEmpty()) {
                item {
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No prior consultations recorded for $selectedName yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(patientConsultations, key = { it.id }) { c ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.primaryDiagnosis, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(c.date, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        }
                        Text("${c.patientName} • BP ${c.bp} • SpO2 ${c.spo2}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("Plan: ${c.treatmentPlan}", style = MaterialTheme.typography.bodySmall)
                        Text("Follow-up: ${c.followUpDate}", style = MaterialTheme.typography.labelSmall, color = MediTealDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item { SectionHeader("Previous Prescriptions (${patientPrescriptions.size})") }
            if (patientPrescriptions.isEmpty()) {
                item {
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No previous E-Prescriptions issued for $selectedName.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(patientPrescriptions, key = { it.id }) { rx ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(rx.diagnosis, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(rx.date, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        }
                        Text(
                            text = rx.medicines.joinToString("\n") { "• ${it.name} (${it.dosage}) — ${it.timingNote}, ${it.duration}" },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text("Follow-up: ${rx.followUpDate}", style = MaterialTheme.typography.labelSmall, color = MediTealDark, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
            item { SectionHeader("Lab Orders & Reports (${patientLabs.size})") }
            if (patientLabs.isEmpty()) {
                item {
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("No recent lab orders found for $selectedName.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            } else {
                items(patientLabs, key = { it.id }) { lab ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("${lab.testName} (${lab.date})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text(lab.summary, style = MaterialTheme.typography.bodySmall, color = if (lab.isAbnormal) MediDanger else MediSuccess)
                    }
                }
            }
        }
    }
}

// Page 10: E-Prescription Builder
@Composable
fun DoctorEPrescriptionScreen(
    uiState: HmsSuiteUiState,
    initialPatientId: String? = null,
    onOpenDrawer: (() -> Unit)?,
    onSaveAndPreview: (DoctorPrescriptionRecord) -> Unit,
    onToast: (String) -> Unit
) {
    val queuePatients = uiState.opdQueue
    val preselected = remember(initialPatientId, queuePatients) {
        queuePatients.find { it.appointmentId == initialPatientId || it.patientId == initialPatientId }
            ?: queuePatients.firstOrNull()
    }
    var selectedPatId by remember(preselected?.patientId) { mutableStateOf(preselected?.patientId ?: "PAT-MC-2026-4819") }
    var patientName by remember(preselected?.patientName) { mutableStateOf(preselected?.patientName ?: "Rohan Sharma") }
    var ageGender by remember(preselected) {
        mutableStateOf(
            if (preselected != null) "${preselected.age} yrs / ${preselected.gender}" else "32 yrs / Male"
        )
    }
    var diagnosis by remember(preselected?.reason) {
        mutableStateOf(preselected?.reason?.takeIf { it.isNotBlank() } ?: "Controlled Essential Hypertension")
    }
    var symptoms by remember(preselected?.reason) {
        mutableStateOf(preselected?.reason ?: "Routine OPD cardiac review")
    }
    var labRec by remember { mutableStateOf("Fasting Lipid Profile, HbA1c") }
    var advice by remember { mutableStateOf("Hydrate well, take prescribed dose on time, report any new symptoms.") }
    var followUp by remember(preselected?.followUpDate) {
        mutableStateOf(preselected?.followUpDate?.takeIf { it.isNotBlank() } ?: "After 7 Days")
    }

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
    var attachedImagePath by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("E-Prescription Builder", uiState.doctorProfile.fullName, onMenuClick = onOpenDrawer) }) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background).verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (queuePatients.isNotEmpty()) {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Select Patient from Queue", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, color = DocSapphireDeep)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(queuePatients, key = { it.appointmentId }) { q ->
                            FilterChip(
                                selected = selectedPatId == q.patientId,
                                onClick = {
                                    selectedPatId = q.patientId
                                    patientName = q.patientName
                                    ageGender = "${q.age} yrs / ${q.gender}"
                                    diagnosis = q.reason
                                    symptoms = q.reason
                                    followUp = q.followUpDate.ifBlank { "After 7 Days" }
                                },
                                label = { Text("${q.tokenNumber} • ${q.patientName}") }
                            )
                        }
                    }
                }
            }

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
                Text("Follow-up Date", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("After 3 Days", "After 7 Days", "After 15 Days", "After 1 Month")) { preset ->
                        FilterChip(
                            selected = followUp.equals(preset, ignoreCase = true),
                            onClick = { followUp = preset },
                            label = { Text(preset, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = followUp, onValueChange = { followUp = it }, label = { Text("Follow-up Date") }, modifier = Modifier.fillMaxWidth())
            }

            PrescriptionImagePickerCard(
                title = "Upload Prescription Image (Optional)",
                subtitle = "Attach handwritten or scanned prescription photo alongside digital E-Rx",
                currentImagePath = attachedImagePath,
                testTagPrefix = "doctor_erx_photo",
                onImageSaved = { attachedImagePath = it },
                onClearImage = { attachedImagePath = "" },
                onError = onToast
            )

            Button(
                onClick = {
                    val rx = DoctorPrescriptionRecord(
                        id = "ERX-2026-${Random.nextInt(810, 999)}",
                        patientName = patientName.ifBlank { "Patient" },
                        patientId = selectedPatId,
                        ageGender = ageGender,
                        date = "Today",
                        diagnosis = diagnosis,
                        symptoms = symptoms,
                        medicines = medicines.toList(),
                        labRecommendations = labRec,
                        advice = advice,
                        followUpDate = followUp,
                        imagePath = attachedImagePath,
                        uploadedBy = "Doctor (${uiState.doctorProfile.fullName})"
                    )
                    onSaveAndPreview(rx)
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_preview_erx_button")
            ) { Text("Save & Preview Prescription") }
        }
    }
}

// Page 11: Prescription Preview (Real PDF Download/Open + Image Attachment)
@Composable
fun DoctorPrescriptionPreviewScreen(
    rx: DoctorPrescriptionRecord,
    doctor: DoctorAccountProfile,
    onBack: () -> Unit,
    onAttachImage: (String) -> Unit = {},
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }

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
                if (rx.uploadedBy.isNotBlank()) {
                    KeyValueRow("Uploaded By", rx.uploadedBy, valueColor = MediTealDark, boldValue = true)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                Text("Rx Medicines", style = MaterialTheme.typography.titleSmall, color = MediTeal, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                if (rx.medicines.isEmpty()) {
                    Text("Handwritten / uploaded prescription photo attached below.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    rx.medicines.forEachIndexed { idx, m ->
                        Text("${idx + 1}. ${m.name} — ${m.dosage}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                        Text("   ${if (m.morning) "Morning " else ""}${if (m.afternoon) "Afternoon " else ""}${if (m.night) "Night" else ""} • ${m.timingNote} • ${m.duration}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(4.dp))
                    }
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

            PrescriptionImagePickerCard(
                title = if (rx.imagePath.isBlank()) "Attach Handwritten Rx Photo" else "Attached Prescription Photo",
                subtitle = "Photo will automatically be embedded in the generated PDF",
                currentImagePath = rx.imagePath,
                testTagPrefix = "doctor_rx_preview_photo",
                onImageSaved = onAttachImage,
                onError = onToast
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            val res = PrescriptionPdfHelper.generateDoctorPrescriptionPdf(context, rx, doctor)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                onToast(
                                    if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                    else "PDF generated: ${saved.fileName}"
                                )
                                activePdfResult = saved
                            }.onFailure { err ->
                                onToast("Could not create PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    modifier = Modifier.weight(1f).height(50.dp).testTag("doctor_rx_download_pdf_btn")
                ) {
                    if (isGeneratingPdf) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download & Open PDF", fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            val res = PrescriptionPdfHelper.generateDoctorPrescriptionPdf(context, rx, doctor)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                PrescriptionPdfHelper.sharePdfExternally(context, saved.shareUri, saved.fileName)
                            }.onFailure { err ->
                                onToast("Could not share PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    modifier = Modifier.weight(0.85f).height(50.dp).testTag("doctor_rx_share_pdf_btn")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Share / Print")
                }
            }
        }
    }

    activePdfResult?.let { savedPdf ->
        InAppPdfViewerDialog(
            pdfResult = savedPdf,
            onOpenExternal = {
                val opened = PrescriptionPdfHelper.tryOpenPdfExternally(context, savedPdf.shareUri)
                if (!opened) {
                    PrescriptionPdfHelper.sharePdfExternally(context, savedPdf.shareUri, savedPdf.fileName)
                }
            },
            onShare = {
                PrescriptionPdfHelper.sharePdfExternally(context, savedPdf.shareUri, savedPdf.fileName)
            },
            onDismiss = { activePdfResult = null }
        )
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
