package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 27: Notifications
@Composable
fun NotificationsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit,
    onMarkAllRead: () -> Unit
) {
    var selectedFilter by remember { mutableStateOf<NotificationType?>(null) }

    val filtered = remember(uiState.notifications, selectedFilter) {
        if (selectedFilter == null) uiState.notifications
        else uiState.notifications.filter { it.type == selectedFilter }
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Notifications",
                subtitle = "${uiState.unreadNotificationCount} unread alerts",
                onBack = onBack,
                actions = {
                    if (uiState.unreadNotificationCount > 0) {
                        TextButton(
                            onClick = onMarkAllRead,
                            modifier = Modifier.testTag("mark_all_read_button")
                        ) {
                            Text("Mark all read")
                        }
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
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                item {
                    FilterChip(
                        selected = selectedFilter == null,
                        onClick = { selectedFilter = null },
                        label = { Text("All") }
                    )
                }
                items(NotificationType.entries) { type ->
                    FilterChip(
                        selected = selectedFilter == type,
                        onClick = { selectedFilter = type },
                        label = { Text(type.label) }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView("No Notifications", "You're all caught up in this category.", Icons.Outlined.NotificationsNone)
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { it.id }) { notif ->
                        MediCareCard(
                            onClick = { onMarkRead(notif.id) },
                            containerColor = if (notif.isRead) MaterialTheme.colorScheme.surface else MediTealSoft.copy(alpha = 0.55f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    if (!notif.isRead) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .clip(CircleShape)
                                                .background(MediTeal)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                    }
                                    StatusPill(notif.type.label, MediTealSoft, MediTealDark)
                                }
                                Text(notif.timeAgo, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(notif.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(notif.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }
        }
    }
}

// Screen 33: Help & Support
@Composable
fun HelpSupportScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onCreateTicket: (subject: String, category: String, message: String) -> Unit
) {
    val context = LocalContext.current
    var subject by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Appointments") }
    var message by remember { mutableStateOf("") }
    var errorMsg by remember { mutableStateOf<String?>(null) }
    var expandedFaqIndex by remember { mutableIntStateOf(0) }

    Scaffold(
        topBar = { MediCareTopBar(title = "Help & Support", subtitle = "24x7 Patient Care Desk", onBack = onBack) }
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
            // Hospital Contact Card
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("MediCare Patient Helpdesk", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                KeyValueRow("Hospital Address", "100 Feet Road, Indiranagar, Bengaluru 560038")
                KeyValueRow("Helpline", "+91 80 4120 8800", valueColor = MediTeal, boldValue = true)
                KeyValueRow("Support Email", "care@medicarehospital.in")
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+918041208800")))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Call Support")
                    }
                    OutlinedButton(
                        onClick = {
                            context.startActivity(Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:care@medicarehospital.in")))
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Email")
                    }
                }
            }

            // Create Support Ticket Form
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Create Support Ticket", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("Appointments", "Lab Reports", "IPD Billing", "Account")) { cat ->
                        FilterChip(selected = category == cat, onClick = { category = cat }, label = { Text(cat) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = subject,
                    onValueChange = { subject = it; errorMsg = null },
                    label = { Text("Subject *") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("support_subject_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = message,
                    onValueChange = { message = it; errorMsg = null },
                    label = { Text("Describe your query *") },
                    minLines = 3,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("support_message_input")
                )
                if (errorMsg != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(errorMsg!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
                Spacer(modifier = Modifier.height(12.dp))
                Button(
                    onClick = {
                        when {
                            subject.trim().length < 3 -> errorMsg = "Please enter a brief subject."
                            message.trim().length < 6 -> errorMsg = "Please describe your issue."
                            else -> {
                                onCreateTicket(subject, category, message)
                                subject = ""
                                message = ""
                            }
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_support_ticket_button")
                ) { Text("Submit Support Ticket") }
            }

            if (uiState.supportTickets.isNotEmpty()) {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Your Submitted Tickets", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    uiState.supportTickets.forEachIndexed { idx, tkt ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("${tkt.id} • ${tkt.subject}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                            StatusPill(tkt.status, MediSuccessBg, MediSuccess)
                        }
                        Text("${tkt.category} • ${tkt.createdDate}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        Text(tkt.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (idx < uiState.supportTickets.lastIndex) HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    }
                }
            }

            // FAQs
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Frequently Asked Questions", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                uiState.faqs.forEachIndexed { idx, faq ->
                    val expanded = expandedFaqIndex == idx
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expandedFaqIndex = if (expanded) -1 else idx }
                            .padding(vertical = 8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(faq.question, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            Icon(
                                if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                                contentDescription = null
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = faq.answer,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                    if (idx < uiState.faqs.lastIndex) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        }
    }
}

// Screen 34: Settings
@Composable
fun SettingsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onEditAccount: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
    onPasswordChangedFeedback: () -> Unit,
    onLogout: () -> Unit
) {
    val s = uiState.settings
    var showChangePassword by remember { mutableStateOf(false) }
    var showLogoutDialog by remember { mutableStateOf(false) }
    val languages = listOf("English (India)", "हिन्दी (Hindi)", "ಕನ್ನಡ (Kannada)", "मराठी (Marathi)")

    Scaffold(
        topBar = { MediCareTopBar(title = "Settings", subtitle = "Account & App Preferences", onBack = onBack) }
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
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Account Security", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = onEditAccount,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Edit Patient Account Details") }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedButton(
                    onClick = { showChangePassword = true },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().testTag("settings_change_password_button")
                ) { Text("Change Password") }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Appearance & Notifications", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                SettingToggleRow("Dark Mode", "Switch between clinical light & dark theme", s.darkMode) {
                    onUpdateSettings { st -> st.copy(darkMode = it) }
                }
                SettingToggleRow("Appointment Reminders", "OPD token & slot alerts", s.appointmentAlerts) {
                    onUpdateSettings { st -> st.copy(appointmentAlerts = it) }
                }
                SettingToggleRow("Lab Report Alerts", "Notify when NABL reports are ready", s.labReportAlerts) {
                    onUpdateSettings { st -> st.copy(labReportAlerts = it) }
                }
                SettingToggleRow("Billing & Payment Reminders", "IPD invoice updates & receipts", s.billingAlerts) {
                    onUpdateSettings { st -> st.copy(billingAlerts = it) }
                }
                SettingToggleRow("SMS Updates", "Receive queue status via SMS", s.smsUpdates) {
                    onUpdateSettings { st -> st.copy(smsUpdates = it) }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Language Selection", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                languages.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        row.forEach { lang ->
                            FilterChip(
                                selected = s.language == lang,
                                onClick = { onUpdateSettings { st -> st.copy(language = lang) } },
                                label = { Text(lang, style = MaterialTheme.typography.labelSmall) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Privacy Settings", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                SettingToggleRow(
                    "Share Records with MediCare Doctors",
                    "Allow consulting physicians to view digital history",
                    s.shareRecordsWithDoctors
                ) { onUpdateSettings { st -> st.copy(shareRecordsWithDoctors = it) } }
                SettingToggleRow(
                    "App Privacy Lock (Demo)",
                    "Require verification when reopening MediCare",
                    s.biometricLockDemo
                ) { onUpdateSettings { st -> st.copy(biometricLockDemo = it) } }
            }

            Button(
                onClick = { showLogoutDialog = true },
                colors = ButtonDefaults.buttonColors(containerColor = MediDanger),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("settings_logout_button")
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Logout from MediCare")
            }
        }
    }

    if (showChangePassword) {
        var currentPwd by remember { mutableStateOf("") }
        var newPwd by remember { mutableStateOf("") }
        var pwdError by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showChangePassword = false },
            title = { Text("Change Password") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = currentPwd,
                        onValueChange = { currentPwd = it; pwdError = null },
                        label = { Text("Current Password") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newPwd,
                        onValueChange = { newPwd = it; pwdError = null },
                        label = { Text("New Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true
                    )
                    if (pwdError != null) Text(pwdError!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (newPwd.length < 6) {
                        pwdError = "New password must be at least 6 characters."
                    } else {
                        showChangePassword = false
                        onPasswordChangedFeedback()
                    }
                }) { Text("Update") }
            },
            dismissButton = { TextButton(onClick = { showChangePassword = false }) { Text("Cancel") } }
        )
    }

    if (showLogoutDialog) {
        ConfirmActionDialog(
            title = "Logout?",
            message = "You will be returned to the MediCare Login screen.",
            confirmLabel = "Logout",
            isDestructive = true,
            onDismiss = { showLogoutDialog = false },
            onConfirm = {
                showLogoutDialog = false
                onLogout()
            }
        )
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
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
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

// Screen 35: Emergency Services
@Composable
fun EmergencyServicesScreen(
    uiState: MediCareUiState,
    gpsEnabled: Boolean = true,
    onBack: () -> Unit,
    onRequestAmbulance: (String) -> Unit
) {
    val context = LocalContext.current
    val p = uiState.patientProfile
    var pickupAddress by remember(p.address) { mutableStateOf(p.address) }
    var showAmbulanceDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Emergency Services",
                subtitle = "24x7 Trauma & Cardiac ICU",
                onBack = onBack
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
            Card(
                shape = RoundedCornerShape(22.dp),
                colors = CardDefaults.cardColors(containerColor = MediDanger),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Emergency, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text("24x7 Emergency & Trauma Desk", style = MaterialTheme.typography.titleLarge, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        "Immediate triage, ACLS Cardiac Ambulances, and Level-1 Emergency Physicians on duty round the clock.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.92f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Emergency Hotline: 1066 / +91 80 4120 9999", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(
                            onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1066")))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White, contentColor = MediDanger),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("emergency_call_button")
                        ) {
                            Icon(Icons.Filled.Call, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Call 1066", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { showAmbulanceDialog = true },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.22f), contentColor = Color.White),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f).height(48.dp).testTag("emergency_ambulance_button")
                        ) {
                            Icon(Icons.Filled.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Ambulance")
                        }
                    }
                }
            }

            if (uiState.ambulanceDispatched) {
                Surface(color = MediSuccessBg, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MediSuccess)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            "Demo ALS Ambulance Dispatched • Vehicle KA-01-MC-108 • Est. arrival 8 mins.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MediTealDeep,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Live GPS Ambulance Pickup Location", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Auto-fetch your live GPS coordinates and street address for rapid ALS ambulance dispatch.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))
                AutoFetchAddressField(
                    value = pickupAddress,
                    onValueChange = { pickupAddress = it },
                    label = "Ambulance Pickup Address",
                    enabledByAdmin = gpsEnabled,
                    tagPrefix = "emergency_pickup_address"
                )
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Emergency Department Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Hospital", "MediCare Multi-Speciality Hospital")
                KeyValueRow("ER Location", "Ground Floor, Gate 2 — Direct Ambulance Ramp")
                KeyValueRow("ER Direct Line", "+91 80 4120 9999", valueColor = MediDanger, boldValue = true)
                KeyValueRow("National Ambulance", "108 / 1066")
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Emergency Patient Medical ID", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill("Blood ${p.bloodGroup}", MediDangerBg, MediDanger)
                }
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Patient Name", p.fullName, boldValue = true)
                KeyValueRow("Patient ID", p.patientId)
                KeyValueRow("Known Allergies", p.allergies, valueColor = MediDanger, boldValue = true)
                KeyValueRow("Emergency Contact", p.emergencyContactName)
                KeyValueRow("Contact Mobile", p.emergencyContactPhone, boldValue = true)
                KeyValueRow("Pickup Address", pickupAddress)
            }
        }
    }

    if (showAmbulanceDialog) {
        ConfirmActionDialog(
            title = "Request Emergency Ambulance?",
            message = "Dispatch a MediCare ALS Cardiac Ambulance to:\n$pickupAddress\n\nLive alert will notify the Nurse & Admin Emergency Desk immediately.",
            confirmLabel = "Dispatch Now",
            isDestructive = true,
            onDismiss = { showAmbulanceDialog = false },
            onConfirm = {
                showAmbulanceDialog = false
                onRequestAmbulance(pickupAddress)
            }
        )
    }
}
