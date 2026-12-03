package com.example.ui.admin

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.firebase.CoAdminAccount
import com.example.data.firebase.HospitalFeatureConfig
import com.example.data.firebase.MAIN_ADMIN_EMAIL
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState

// Upgraded Admin & Co-Admin Access Gate
@Composable
fun AdminCoAdminLoginScreen(
    uiState: HmsSuiteUiState,
    showSwitchPortal: Boolean,
    onMainAdminEnter: () -> Unit,
    onCoAdminLogin: (name: String, password: String, onError: (String) -> Unit) -> Unit,
    onSwitchPortal: () -> Unit
) {
    var coAdminName by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        Box(modifier = Modifier.fillMaxWidth().height(230.dp)) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = "Admin Control Header",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(AdminRoyalDeep.copy(0.94f), AdminRoyalIndigo.copy(0.86f))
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
                    StatusPill("MediCare Admin Control", AdminGold.copy(0.28f), Color.White)
                    if (showSwitchPortal) {
                        TextButton(onClick = onSwitchPortal) {
                            Text("Switch Portal", color = Color.White, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                Column {
                    Text(
                        text = if (uiState.isMainAdmin) "Main Super Admin Verified" else "Admin & Co-Admin Access",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (uiState.isMainAdmin) {
                            "Signed in as $MAIN_ADMIN_EMAIL • Master Control across all 4 Panels"
                        } else {
                            "Enter your Co-Admin Name & Password assigned by Main Admin ($MAIN_ADMIN_EMAIL)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .align(Alignment.CenterHorizontally)
                .offset(y = (-20).dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (uiState.adminSuspendedNotice != null) {
                Surface(
                    color = MediDangerBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Block, contentDescription = null, tint = MediDanger)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = uiState.adminSuspendedNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = MediDanger,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            if (uiState.isMainAdmin) {
                MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .clip(CircleShape)
                                .background(AdminGoldSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = AdminGold, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill("MAIN SUPER ADMIN", AdminGoldSoft, AdminGold)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(MAIN_ADMIN_EMAIL, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("Full control over Feature Switches, Co-Admins & Live Chat", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onMainAdminEnter,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("main_admin_enter_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Master Admin Control Center", fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(20.dp)) {
                    Text("Admin ERP & Control Center", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Open Hospital Admin Control Center directly for review, or sign in below with your Co-Admin credentials.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = onMainAdminEnter,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = AdminRoyalDeep),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("admin_direct_enter_button")
                    ) {
                        Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Open Admin Dashboard", fontWeight = FontWeight.Bold)
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                    Text("Admin / Co-Admin Login", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        color = MediTealSoft,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Admin ID: admin@medicare.in   •   Password: admin123",
                            style = MaterialTheme.typography.labelMedium,
                            color = MediTealDark,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = coAdminName,
                        onValueChange = { coAdminName = it; errorMsg = null },
                        label = { Text("Admin ID / Email or Co-Admin Name") },
                        placeholder = { Text("admin@medicare.in") },
                        leadingIcon = { Icon(Icons.Outlined.Badge, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coadmin_login_name_input")
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it; errorMsg = null },
                        label = { Text("Admin Password *") },
                        placeholder = { Text("admin123") },
                        leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                        trailingIcon = {
                            IconButton(onClick = { showPassword = !showPassword }) {
                                Icon(
                                    imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                    contentDescription = "Toggle password visibility"
                                )
                            }
                        },
                        visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("coadmin_login_password_input")
                    )
                    if (errorMsg != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(errorMsg!!, color = MediDanger, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    OutlinedButton(
                        onClick = {
                            if (password.length < 4) {
                                errorMsg = "Please enter your Co-Admin password (min 4 chars)."
                            } else {
                                onCoAdminLogin(coAdminName, password) { err -> errorMsg = err }
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("coadmin_login_submit_button")
                    ) {
                        Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Sign In as Co-Admin", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// Super Admin Master Feature Control Matrix (Controls ALL 4 Panels Live!)
@Composable
fun AdminFeatureControlScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSaveFeatureConfig: (HospitalFeatureConfig) -> Unit
) {
    val canEdit = uiState.isMainAdmin
    var cfg by remember(uiState.featureConfig) { mutableStateOf(uiState.featureConfig) }
    var noticeDraft by remember(uiState.featureConfig.hospitalNoticeBanner) {
        mutableStateOf(uiState.featureConfig.hospitalNoticeBanner)
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Master Feature Control",
                subtitle = if (canEdit) "Main Admin Live Switches" else "Read-Only (Main Admin Only)",
                onBack = onBack,
                actions = {
                    if (canEdit) {
                        TextButton(
                            onClick = {
                                val allOn = HospitalFeatureConfig(
                                    hospitalNoticeBanner = noticeDraft,
                                    updatedByEmail = MAIN_ADMIN_EMAIL
                                )
                                cfg = allOn
                                onSaveFeatureConfig(allOn)
                            }
                        ) { Text("Reset All ON") }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            if (!canEdit) {
                Surface(color = MediWarningBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = MediWarning)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Only Main Super Admin ($MAIN_ADMIN_EMAIL) can turn panel features ON or OFF.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MediNavy,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Live Hospital Broadcast Notice Composer
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, tint = AdminGold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Live Hospital Broadcast Banner", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Any notice typed here appears immediately on Patient, Doctor & Nurse dashboards.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = noticeDraft,
                    onValueChange = { noticeDraft = it },
                    enabled = canEdit,
                    label = { Text("Hospital-Wide Announcement") },
                    placeholder = { Text("e.g., OPD Wing B closed for sanitization 2-3 PM") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("admin_broadcast_input")
                )
                if (canEdit) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val next = cfg.copy(hospitalNoticeBanner = noticeDraft.trim())
                                cfg = next
                                onSaveFeatureConfig(next)
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).testTag("admin_broadcast_save_btn")
                        ) { Text("Push Live Notice") }
                        OutlinedButton(
                            onClick = {
                                noticeDraft = ""
                                val next = cfg.copy(hospitalNoticeBanner = "")
                                cfg = next
                                onSaveFeatureConfig(next)
                            },
                            shape = RoundedCornerShape(12.dp)
                        ) { Text("Clear") }
                    }
                }
            }

            // Patient Alert & Messaging Channel Controls (Admin Controlled: WhatsApp / SMS / In-App)
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                val channelSummary = when {
                    cfg.alertWhatsAppEnabled && cfg.alertSmsEnabled -> "WhatsApp + SMS Active"
                    cfg.alertWhatsAppEnabled -> "WhatsApp Only"
                    cfg.alertSmsEnabled -> "SMS Only"
                    else -> "External Alerts Paused"
                }
                val pillBg = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) MediSuccessBg else MediWarningBg
                val pillFg = if (cfg.alertWhatsAppEnabled || cfg.alertSmsEnabled) MediSuccess else MediWarning
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                        Icon(Icons.Filled.NotificationsActive, contentDescription = null, tint = MediTeal)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Patient Alerts & Messaging",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    StatusPill(channelSummary, pillBg, pillFg)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Control whether OPD Token numbers, Queue calls, Reminders, and Follow-Ups are sent via WhatsApp, SMS, or In-App notifications across all panels.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                FeatureToggleRow(
                    title = "WhatsApp Alerts (Tokens & Follow-Ups)",
                    subtitle = "Enable WhatsApp token updates, queue alerts & follow-up reminders",
                    checked = cfg.alertWhatsAppEnabled,
                    enabled = canEdit,
                    switchTestTag = "admin_toggle_whatsapp"
                ) {
                    val next = cfg.copy(alertWhatsAppEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow(
                    title = "SMS / Text Message Alerts",
                    subtitle = "Enable SMS dispatch for token numbers, reminders & follow-ups",
                    checked = cfg.alertSmsEnabled,
                    enabled = canEdit,
                    switchTestTag = "admin_toggle_sms"
                ) {
                    val next = cfg.copy(alertSmsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow(
                    title = "In-App Queue & Reminder Alerts",
                    subtitle = "Push live token and follow-up banners inside MediCare app",
                    checked = cfg.alertInAppEnabled,
                    enabled = canEdit,
                    switchTestTag = "admin_toggle_inapp"
                ) {
                    val next = cfg.copy(alertInAppEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                FeatureToggleRow(
                    title = "Auto-Prompt Token Alert on Call",
                    subtitle = "Prompt Doctor/Desk to notify patient when OPD token is called",
                    checked = cfg.autoSendTokenAlert,
                    enabled = canEdit,
                    switchTestTag = "admin_toggle_token_alert"
                ) {
                    val next = cfg.copy(autoSendTokenAlert = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow(
                    title = "Follow-Up & Appointment Reminders",
                    subtitle = "Allow sending scheduled follow-up reminders via enabled channels",
                    checked = cfg.autoSendFollowUpReminders,
                    enabled = canEdit,
                    switchTestTag = "admin_toggle_followup_alert"
                ) {
                    val next = cfg.copy(autoSendFollowUpReminders = it); cfg = next; onSaveFeatureConfig(next)
                }
            }

            // 1. Panel Master Kill Switches & Shared Modules
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Master Panel & Global Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                FeatureToggleRow("Patient Panel Access", "Master ON/OFF for Patient APK & Portal", cfg.patientPanelEnabled, canEdit) {
                    val next = cfg.copy(patientPanelEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Doctor Panel Access", "Master ON/OFF for Doctor EMR APK & Portal", cfg.doctorPanelEnabled, canEdit) {
                    val next = cfg.copy(doctorPanelEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Nurse & Staff Panel Access", "Master ON/OFF for Nurse/Staff APK & Portal", cfg.staffPanelEnabled, canEdit) {
                    val next = cfg.copy(staffPanelEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                FeatureToggleRow("Multi-Panel Live Chat", "Real-time chat across Patient, Doctor, Nurse & Admin", cfg.liveChatEnabled, canEdit) {
                    val next = cfg.copy(liveChatEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Auto-Fetch GPS Address", "One-tap live GPS address autofill in profiles & emergency", cfg.gpsAutofetchEnabled, canEdit) {
                    val next = cfg.copy(gpsAutofetchEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
            }

            // 2. Patient Panel Features
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Patient Panel Features", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill("Patient APK", MediTealSoft, MediTealDark)
                }
                Spacer(modifier = Modifier.height(8.dp))
                FeatureToggleRow("Doctor Search & Booking", "Allow patients to search doctors & book appointments", cfg.patientBookingEnabled, canEdit) {
                    val next = cfg.copy(patientBookingEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("OPD Token & Live Queue", "Digital token card and live queue tracking", cfg.patientOpdQueueEnabled, canEdit) {
                    val next = cfg.copy(patientOpdQueueEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Medical Records & Prescriptions", "Prescriptions & discharge summaries", cfg.patientRecordsEnabled, canEdit) {
                    val next = cfg.copy(patientRecordsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Lab Reports", "Pathology & diagnostic lab reports viewer", cfg.patientLabReportsEnabled, canEdit) {
                    val next = cfg.copy(patientLabReportsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("IPD Inpatient Care", "Room, bed & inpatient treatment timeline", cfg.patientIpdEnabled, canEdit) {
                    val next = cfg.copy(patientIpdEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Billing & Payments", "Invoices, UPI/card payment & receipt history", cfg.patientBillingEnabled, canEdit) {
                    val next = cfg.copy(patientBillingEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Family & Health Vault", "Family profiles and document uploads", cfg.patientFamilyEnabled, canEdit) {
                    val next = cfg.copy(patientFamilyEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Emergency & Ambulance", "24x7 SOS hotline & GPS ambulance dispatch", cfg.patientEmergencyEnabled, canEdit) {
                    val next = cfg.copy(patientEmergencyEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
            }

            // 3. Doctor Panel Features
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Doctor Panel Features", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill("Doctor APK", DocIndigoSoft, DocIndigoAccent)
                }
                Spacer(modifier = Modifier.height(8.dp))
                FeatureToggleRow("OPD Queue & EMR Consult", "Live token calling & clinical EMR notes", cfg.doctorOpdQueueEnabled, canEdit) {
                    val next = cfg.copy(doctorOpdQueueEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("E-Prescription Builder", "Create & issue digital e-prescriptions", cfg.doctorPrescriptionEnabled, canEdit) {
                    val next = cfg.copy(doctorPrescriptionEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("IPD Rounds & Treatment Plan", "Ward rounds, progress notes & discharge summary", cfg.doctorIpdRoundsEnabled, canEdit) {
                    val next = cfg.copy(doctorIpdRoundsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Lab Orders & Reviews", "Order diagnostic tests & sign off lab reports", cfg.doctorLabOrdersEnabled, canEdit) {
                    val next = cfg.copy(doctorLabOrdersEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Nurse Instructions", "Send live orders to nursing stations", cfg.doctorNurseOrdersEnabled, canEdit) {
                    val next = cfg.copy(doctorNurseOrdersEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Schedule & Leave Mgmt", "OPD availability calendar & leave requests", cfg.doctorScheduleLeaveEnabled, canEdit) {
                    val next = cfg.copy(doctorScheduleLeaveEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
            }

            // 4. Nurse & Staff Panel Features
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Nurse & Staff Panel Features", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill("Nurse APK", MediSuccessBg, MediSuccess)
                }
                Spacer(modifier = Modifier.height(8.dp))
                FeatureToggleRow("Vitals Entry & Monitoring", "Record BP, SpO2, Pulse, Temp & auto-alerts", cfg.staffVitalsEnabled, canEdit) {
                    val next = cfg.copy(staffVitalsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Medication MAR", "Administer scheduled doses & log status", cfg.staffMedicationEnabled, canEdit) {
                    val next = cfg.copy(staffMedicationEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Ward & Bed Map", "Visual bed availability, cleaning & transfers", cfg.staffBedManagementEnabled, canEdit) {
                    val next = cfg.copy(staffBedManagementEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Emergency Alerts", "Code Blue & abnormal vitals response desk", cfg.staffEmergencyAlertsEnabled, canEdit) {
                    val next = cfg.copy(staffEmergencyAlertsEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
                FeatureToggleRow("Head Nurse Console", "Ward nurse shift & roster assignments", cfg.staffHeadNurseEnabled, canEdit) {
                    val next = cfg.copy(staffHeadNurseEnabled = it); cfg = next; onSaveFeatureConfig(next)
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun FeatureToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    enabled: Boolean,
    switchTestTag: String? = null,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            enabled = enabled,
            modifier = if (switchTestTag != null) Modifier.testTag(switchTestTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = MediTeal
            )
        )
    }
}

// Co-Admin Manager (Create with Name + Password, Suspend/Reactivate, Reset Password, or Remove)
@Composable
fun AdminCoAdminManagerScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onCreateCoAdmin: (name: String, password: String, roleLabel: String) -> Unit,
    onToggleSuspend: (coAdminId: String, suspend: Boolean, name: String) -> Unit,
    onResetPassword: (coAdminId: String, newPassword: String, name: String) -> Unit,
    onDeleteCoAdmin: (coAdminId: String, name: String) -> Unit
) {
    val isMainAdmin = uiState.isMainAdmin
    var newName by remember { mutableStateOf("") }
    var newPassword by remember { mutableStateOf("") }
    var showNewPwd by remember { mutableStateOf(false) }
    var selectedRole by remember { mutableStateOf("Co-Admin") }
    var formError by remember { mutableStateOf<String?>(null) }

    var deleteTarget by remember { mutableStateOf<CoAdminAccount?>(null) }
    var resetTarget by remember { mutableStateOf<CoAdminAccount?>(null) }
    var resetPwdInput by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Co-Admin Manager",
                subtitle = "${uiState.coAdmins.size} Co-Admins • Main Admin Control",
                onBack = onBack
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
            // Main Admin Owner Card
            item {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = AdminRoyalDeep),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .clip(CircleShape)
                                .background(AdminGold.copy(alpha = 0.25f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Shield, contentDescription = null, tint = AdminGold, modifier = Modifier.size(26.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            StatusPill("MAIN SUPER ADMIN", AdminGold.copy(alpha = 0.25f), Color.White)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(MAIN_ADMIN_EMAIL, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                "Full authority to create, suspend, change password, or permanently remove Co-Admins.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                        }
                    }
                }
            }

            // Create Co-Admin Form (Only for Main Admin)
            if (isMainAdmin) {
                item {
                    MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(18.dp)) {
                        Text("Add New Co-Admin", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Sirf Name aur Password daal kar Save karein — Co-Admin isi password se Admin Panel khol sakta hai.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newName,
                            onValueChange = { newName = it; formError = null },
                            label = { Text("Co-Admin Name *") },
                            placeholder = { Text("e.g., Vikash Kumar") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("new_coadmin_name_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = newPassword,
                            onValueChange = { newPassword = it; formError = null },
                            label = { Text("Login Password *") },
                            placeholder = { Text("Min 4 characters") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showNewPwd = !showNewPwd }) {
                                    Icon(
                                        if (showNewPwd) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = "Show password"
                                    )
                                }
                            },
                            visualTransformation = if (showNewPwd) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("new_coadmin_password_input")
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(listOf("Co-Admin", "Operations Head", "Billing Admin", "Night Manager")) { role ->
                                FilterChip(
                                    selected = selectedRole == role,
                                    onClick = { selectedRole = role },
                                    label = { Text(role) }
                                )
                            }
                        }
                        if (formError != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(formError!!, color = MediDanger, style = MaterialTheme.typography.bodySmall)
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Button(
                            onClick = {
                                when {
                                    newName.trim().length < 2 -> formError = "Enter a valid Co-Admin name (min 2 chars)."
                                    newPassword.length < 4 -> formError = "Password must be at least 4 characters."
                                    else -> {
                                        onCreateCoAdmin(newName.trim(), newPassword, selectedRole)
                                        newName = ""
                                        newPassword = ""
                                    }
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("save_coadmin_button")
                        ) {
                            Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Save Co-Admin", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            } else {
                item {
                    Surface(color = MediWarningBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Lock, contentDescription = null, tint = MediWarning)
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                "Only Main Admin ($MAIN_ADMIN_EMAIL) can add, suspend, or remove Co-Admins.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MediNavy
                            )
                        }
                    }
                }
            }

            item {
                SectionHeader("Registered Co-Admins (${uiState.coAdmins.size})")
            }

            if (uiState.coAdmins.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Co-Admins Yet",
                        subtitle = "Create a Co-Admin above using Name & Password. Passwords are stored securely with salted encryption.",
                        icon = Icons.Outlined.ManageAccounts
                    )
                }
            } else {
                items(uiState.coAdmins, key = { it.id }) { coAdmin ->
                    MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(if (coAdmin.active) MediTealSoft else MediDangerBg),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = coAdmin.name.take(2).uppercase(),
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (coAdmin.active) MediTealDark else MediDanger,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(coAdmin.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${coAdmin.roleLabel} • Encrypted Password", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            StatusPill(
                                text = if (coAdmin.active) "ACTIVE" else "SUSPENDED",
                                containerColor = if (coAdmin.active) MediSuccessBg else MediDangerBg,
                                contentColor = if (coAdmin.active) MediSuccess else MediDanger
                            )
                        }
                        if (isMainAdmin) {
                            Spacer(modifier = Modifier.height(12.dp))
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = { onToggleSuspend(coAdmin.id, coAdmin.active, coAdmin.name) },
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = if (coAdmin.active) MediWarningBg else MediSuccessBg,
                                        contentColor = if (coAdmin.active) MediWarning else MediSuccess
                                    ),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(
                                        if (coAdmin.active) Icons.Filled.PauseCircle else Icons.Filled.PlayCircle,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (coAdmin.active) "Suspend" else "Activate", style = MaterialTheme.typography.labelMedium)
                                }
                                OutlinedButton(
                                    onClick = {
                                        resetTarget = coAdmin
                                        resetPwdInput = ""
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Outlined.Key, contentDescription = "Reset password", modifier = Modifier.size(16.dp))
                                }
                                OutlinedButton(
                                    onClick = { deleteTarget = coAdmin },
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MediDanger),
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove co-admin", modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remove", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (deleteTarget != null) {
        ConfirmActionDialog(
            title = "Remove Co-Admin?",
            message = "Permanently remove '${deleteTarget!!.name}'? They will immediately lose Admin Panel access.",
            confirmLabel = "Remove Permanently",
            isDestructive = true,
            onDismiss = { deleteTarget = null },
            onConfirm = {
                val t = deleteTarget!!
                deleteTarget = null
                onDeleteCoAdmin(t.id, t.name)
            }
        )
    }

    if (resetTarget != null) {
        AlertDialog(
            onDismissRequest = { resetTarget = null },
            title = { Text("Change Password for ${resetTarget!!.name}") },
            text = {
                OutlinedTextField(
                    value = resetPwdInput,
                    onValueChange = { resetPwdInput = it },
                    label = { Text("New Password (min 4 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (resetPwdInput.length >= 4) {
                            onResetPassword(resetTarget!!.id, resetPwdInput, resetTarget!!.name)
                            resetTarget = null
                        }
                    }
                ) { Text("Update Password") }
            },
            dismissButton = {
                TextButton(onClick = { resetTarget = null }) { Text("Cancel") }
            }
        )
    }
}
