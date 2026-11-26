package com.example.ui.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.doctor.ConditionBadge
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState

// Pages 17 & 18: Patient Care Checklist & Monitoring
@Composable
fun StaffCareChecklistScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onToggleTask: (String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Patient Care Checklist", "${uiState.careChecklist.count { it.completed }}/${uiState.careChecklist.size} completed", onMenuClick = onOpenDrawer) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items(uiState.careChecklist, key = { it.id }) { task ->
                MediCareCard(onClick = { onToggleTask(task.id) }, modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = task.completed, onCheckedChange = { onToggleTask(task.id) })
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(task.taskName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${task.patientName} • Due ${task.dueTime} • ${task.assignedNurse}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(if (task.completed) "Done" else "Pending", if (task.completed) MediSuccessBg else MediWarningBg, if (task.completed) MediSuccess else MediWarning)
                    }
                }
            }
        }
    }
}

@Composable
fun StaffPatientMonitoringScreen(uiState: HmsSuiteUiState, onBack: () -> Unit, onRecordVitals: () -> Unit) {
    Scaffold(topBar = { MediCareTopBar("Patient Monitoring", "Continuous Ward Surveillance", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.ipdCases, key = { it.admissionId }) { pt ->
                val v = uiState.vitalsReadings.firstOrNull { it.patientId == pt.patientId }
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(pt.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${pt.ward} • ${pt.roomNumber} / ${pt.bedNumber}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        }
                        ConditionBadge(pt.condition)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("Monitoring Plan", pt.monitoringPlan)
                    if (v != null) {
                        KeyValueRow("Latest Vitals", "BP ${v.bpSystolic}/${v.bpDiastolic} • SpO2 ${v.spo2}% • Pulse ${v.pulse}", valueColor = if (v.isAbnormal) MediDanger else MediSuccess, boldValue = true)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onRecordVitals, modifier = Modifier.fillMaxWidth()) { Text("Update Vitals Check") }
                }
            }
        }
    }
}

// Pages 8 & 20: Ward Management & Interactive Visual Bed Map
@Composable
fun StaffWardBedManagementScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateBedStatus: (String, BedStatus) -> Unit
) {
    var selectedBed by remember { mutableStateOf<HospitalBedItem?>(null) }
    val occupied = uiState.hospitalBeds.count { it.status == BedStatus.OCCUPIED }
    val available = uiState.hospitalBeds.count { it.status == BedStatus.AVAILABLE }

    Scaffold(topBar = { MediCareTopBar("Ward & Bed Management", "$available Available • $occupied Occupied", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Live Bed Occupancy Map", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Tap any bed card below to update status (Available / Occupied / Reserved / Cleaning / Maintenance).", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            items(uiState.hospitalBeds.chunked(2)) { pair ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    pair.forEach { bed ->
                        val (bg, fg) = when (bed.status) {
                            BedStatus.AVAILABLE -> MediSuccessBg to MediSuccess
                            BedStatus.OCCUPIED -> MediInfoBg to MediInfo
                            BedStatus.RESERVED -> MediWarningBg to MediWarning
                            BedStatus.CLEANING -> MediTealSoft to MediTealDark
                            BedStatus.MAINTENANCE -> MediDangerBg to MediDanger
                        }
                        MediCareCard(onClick = { selectedBed = bed }, containerColor = bg, modifier = Modifier.weight(1f), contentPadding = PaddingValues(12.dp)) {
                            StatusPill(bed.status.label, Color.White, fg)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text("${bed.roomNumber} • ${bed.bedNumber}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediNavy)
                            Text(bed.ward, style = MaterialTheme.typography.labelSmall, color = MediMuted)
                            Text(bed.patientName.ifBlank { bed.bedType }, style = MaterialTheme.typography.bodySmall, color = fg, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    if (pair.size == 1) Spacer(modifier = Modifier.weight(1f))
                }
            }
        }
    }

    selectedBed?.let { bed ->
        AlertDialog(
            onDismissRequest = { selectedBed = null },
            title = { Text("Update ${bed.roomNumber} / ${bed.bedNumber}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("${bed.ward} • Current: ${bed.status.label}")
                    BedStatus.entries.forEach { st ->
                        OutlinedButton(
                            onClick = {
                                onUpdateBedStatus(bed.id, st)
                                selectedBed = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Set ${st.label}") }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { selectedBed = null }) { Text("Close") } }
        )
    }
}

// Pages 19, 21, 22: Admission Assistance, Patient Transfer, Discharge Assistance
@Composable
fun StaffChecklistFlowScreen(
    title: String,
    subtitle: String,
    checklist: Map<String, Boolean>,
    onBack: () -> Unit,
    onToggle: (String) -> Unit
) {
    val done = checklist.values.count { it }
    val statusLabel = when {
        done == 0 -> "Pending"
        done == checklist.size -> "Completed"
        else -> "In Progress ($done/${checklist.size})"
    }
    Scaffold(topBar = { MediCareTopBar(title, subtitle, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Suresh Sharma (IPD-2026-884)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill(statusLabel, if (done == checklist.size) MediSuccessBg else MediWarningBg, if (done == checklist.size) MediSuccess else MediWarning)
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(progress = { if (checklist.isEmpty()) 0f else done.toFloat() / checklist.size }, modifier = Modifier.fillMaxWidth().height(8.dp))
            }
            checklist.forEach { (label, checked) ->
                MediCareCard(onClick = { onToggle(label) }, modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = checked, onCheckedChange = { onToggle(label) })
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun StaffPatientTransferScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSubmitTransfer: (String, String, String, String) -> Unit,
    onConfirmTransfer: (String) -> Unit
) {
    var patient by remember { mutableStateOf("Meenakshi Iyer") }
    var fromLoc by remember { mutableStateOf("Cardiac ICU • ICU-2 / Bed 04") }
    var toLoc by remember { mutableStateOf("Cardiac Deluxe Wing • 402 / B-01") }
    var reason by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("Patient Transfer", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("New Bed / Ward Transfer Request", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = patient, onValueChange = { patient = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = fromLoc, onValueChange = { fromLoc = it }, label = { Text("Current Ward / Room / Bed") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = toLoc, onValueChange = { toLoc = it }, label = { Text("Destination Ward / Room / Bed") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Transfer Reason *") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (reason.isNotBlank()) {
                                onSubmitTransfer(patient, fromLoc, toLoc, reason.trim())
                                reason = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Submit Transfer Request") }
                }
            }
            items(uiState.transferRequests, key = { it.id }) { t ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${t.patientName} (${t.id})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusPill(t.status, if (t.status == "Transferred") MediSuccessBg else MediWarningBg, if (t.status == "Transferred") MediSuccess else MediWarning)
                    }
                    Text("From: ${t.fromLocation}\nTo: ${t.toLocation}", style = MaterialTheme.typography.bodySmall)
                    Text("Reason: ${t.reason} • Dr. Approved: ${if (t.doctorApproved) "Yes" else "Pending"}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    if (t.status != "Transferred") {
                        Spacer(modifier = Modifier.height(8.dp))
                        Button(onClick = { onConfirmTransfer(t.id) }, modifier = Modifier.fillMaxWidth()) { Text("Confirm Bed Transfer") }
                    }
                }
            }
        }
    }
}

// Pages 23, 24, 26: Attendance, Duty Roster, Emergency Alerts
@Composable
fun StaffAttendanceRosterScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onCheckInOut: (Boolean) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Attendance & Duty Roster", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("My Today's Attendance", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    KeyValueRow("Check-In Time", uiState.staffCheckedInTime, valueColor = MediSuccess, boldValue = true)
                    KeyValueRow("Check-Out Time", uiState.staffCheckedOutTime)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Button(onClick = { onCheckInOut(true) }, modifier = Modifier.weight(1f)) { Text("Check In") }
                        OutlinedButton(onClick = { onCheckInOut(false) }, modifier = Modifier.weight(1f)) { Text("Check Out") }
                    }
                }
            }
            item { SectionHeader("Department Duty Roster") }
            items(uiState.staffDirectory, key = { it.employeeId }) { st ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${st.name} (${st.employeeId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${st.designation} • ${st.ward}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            Text("Shift: ${st.shift} • In: ${st.checkIn}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill(st.attendanceStatus, if (st.attendanceStatus == "Present") MediSuccessBg else MediWarningBg, if (st.attendanceStatus == "Present") MediSuccess else MediWarning)
                    }
                }
            }
        }
    }
}

@Composable
fun StaffEmergencyAlertsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateAlert: (String, String, String) -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Emergency Alerts", "${uiState.emergencyAlerts.count { it.status != "Resolved" }} active", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            items(uiState.emergencyAlerts, key = { it.id }) { a ->
                MediCareCard(
                    containerColor = if (a.priority == PriorityLevel.CRITICAL && a.status != "Resolved") MediDangerBg else MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${a.patientName} (${a.time})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusPill("${a.priority.label} • ${a.status}", if (a.status == "Resolved") MediSuccessBg else MediDangerBg, if (a.status == "Resolved") MediSuccess else MediDanger)
                    }
                    Text("${a.alertType}\n${a.location}", style = MaterialTheme.typography.bodySmall)
                    if (a.responseNote.isNotBlank()) Text("Response: ${a.responseNote}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { onUpdateAlert(a.id, "Acknowledged", "Nurse at bedside") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Acknowledge", style = MaterialTheme.typography.labelSmall) }
                        OutlinedButton(onClick = { onUpdateAlert(a.id, "Doctor Notified", "Paged Dr. Rahul Sharma") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Notify Dr.", style = MaterialTheme.typography.labelSmall) }
                        Button(onClick = { onUpdateAlert(a.id, "Resolved", "Patient stabilized") }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Resolve", style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }
    }
}

// Head Nurse / Nursing Manager Management Suite
@Composable
fun HeadNurseManagementScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAssignWardShift: (String, String, String) -> Unit
) {
    var assignTarget by remember { mutableStateOf<StaffMemberItem?>(null) }
    val nurses = uiState.staffDirectory.filter { it.designation.contains("Nurse", ignoreCase = true) }

    Scaffold(topBar = { MediCareTopBar("Head Nurse Console", "Roster, Assignments & Performance", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(containerColor = MediTealSoft, modifier = Modifier.fillMaxWidth()) {
                    Text("Nursing Team Performance Summary", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTealDark)
                    KeyValueRow("Active Nurses On Duty", "${nurses.size} / ${nurses.size}", boldValue = true)
                    KeyValueRow("Task Completion Rate", "94% (Shift Average)", valueColor = MediSuccess, boldValue = true)
                    KeyValueRow("On-Time Attendance", "96% This Month")
                }
            }
            item { SectionHeader("Nurse Ward & Shift Assignments") }
            items(nurses, key = { it.employeeId }) { n ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("${n.name} (${n.employeeId})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("${n.qualification} • ${n.department}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("Ward: ${n.ward} • Shift: ${n.shift}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                        }
                        OutlinedButton(onClick = { assignTarget = n }) { Text("Reassign") }
                    }
                }
            }
        }
    }

    assignTarget?.let { nurse ->
        var ward by remember { mutableStateOf(nurse.ward) }
        var shift by remember { mutableStateOf(nurse.shift) }
        AlertDialog(
            onDismissRequest = { assignTarget = null },
            title = { Text("Assign ${nurse.name}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward") })
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Morning (7AM–3PM)", "Evening (3PM–11PM)", "Night (11PM–7AM)").forEach { s ->
                            FilterChip(selected = shift == s, onClick = { shift = s }, label = { Text(s.substringBefore(" ")) })
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    onAssignWardShift(nurse.employeeId, ward, shift)
                    assignTarget = null
                }) { Text("Save Assignment") }
            },
            dismissButton = { TextButton(onClick = { assignTarget = null }) { Text("Cancel") } }
        )
    }
}

// Page 28: Staff Profile with Role Switcher
@Composable
fun StaffProfileScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onSwitchRole: (StaffRole) -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchPortal: () -> Unit,
    onLogout: () -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Staff Profile", uiState.staffRole.label, onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Switch Staff Role (Live Demo)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StaffRole.entries.forEach { role ->
                        FilterChip(selected = uiState.staffRole == role, onClick = { onSwitchRole(role) }, label = { Text(role.label, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                KeyValueRow("Employee ID", if (uiState.staffRole == StaffRole.HEAD_NURSE) "EMP-N-102" else if (uiState.staffRole == StaffRole.NURSE) "EMP-N-201" else "EMP-S-305", boldValue = true)
                KeyValueRow("Designation", uiState.staffRole.label)
                KeyValueRow("Department", "Cardiology & Critical Care")
                KeyValueRow("Assigned Ward", "Cardiac Deluxe Wing & ICU")
                KeyValueRow("Mobile", "+91 98452 77101")
                KeyValueRow("Email", "staff@medicarehospital.in")
            }
            OutlinedButton(onClick = onOpenSettings, modifier = Modifier.fillMaxWidth()) { Text("Staff Settings") }
            OutlinedButton(onClick = onSwitchPortal, modifier = Modifier.fillMaxWidth()) { Text("Switch Hospital Portal (4-Panel Hub)") }
            Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = MediDanger), modifier = Modifier.fillMaxWidth()) { Text("Sign Out") }
        }
    }
}
