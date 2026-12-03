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
import androidx.compose.ui.text.style.TextOverflow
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

// DoctorDashboardScreen is now defined in DoctorRedesignedScreens.kt (Glossy 3D Image 5 & 7 Design)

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

// DoctorOpdQueueScreen is now defined in DoctorRedesignedScreens.kt (Glossy 3D Image 1 & 2 Design)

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
            Text("Patient gets an instant OPD token and appears immediately in Queue, Details, Prescription & History.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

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
                OutlinedButton(
                    onClick = onOpenPrescriptionBuilder,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1.15f)
                ) {
                    Text("Write Prescription", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onOpenLabOrders,
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(0.85f)
                ) {
                    Text("Order Labs", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = {
                        onSaveConsultation(
                            ConsultationRecord("CON-${Random.nextInt(800, 999)}", apt.patientId, apt.patientName, "26 Nov 2026", apt.department, chiefComplaint, symptoms, bp, pulse, temp, spo2, primaryDx, secondaryDx, exam, treatmentPlan, followUpDate),
                            false
                        )
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Save Draft", maxLines = 1, softWrap = false) }
                Button(
                    onClick = {
                        onSaveConsultation(
                            ConsultationRecord("CON-${Random.nextInt(800, 999)}", apt.patientId, apt.patientName, "26 Nov 2026", apt.department, chiefComplaint, symptoms, bp, pulse, temp, spo2, primaryDx, secondaryDx, exam, treatmentPlan, followUpDate),
                            true
                        )
                        onBack()
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Complete Visit", maxLines = 1, softWrap = false) }
            }
        }
    }
}

// DoctorPatientHistoryScreen & DoctorEPrescriptionScreen are now defined in DoctorErxHistoryScreens.kt (Glossy 3D Image 4 & 6 Designs)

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
                Text("Prescribed Medicines", style = MaterialTheme.typography.titleSmall, color = MediTeal, fontWeight = FontWeight.Bold)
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
                title = if (rx.imagePath.isBlank()) "Attach Prescription Photo" else "Attached Prescription Photo",
                subtitle = "Capture with Camera or choose from Gallery (embedded in PDF)",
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
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1.2f).height(50.dp).testTag("doctor_rx_download_pdf_btn")
                ) {
                    if (isGeneratingPdf) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download PDF", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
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
