package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 18: IPD Dashboard
@Composable
fun IpdDashboardScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onOpenAdmissionDetails: () -> Unit,
    onOpenRoomDetails: () -> Unit,
    onOpenTreatmentTimeline: () -> Unit,
    onOpenIpdBilling: () -> Unit,
    onOpenDischargeSummary: () -> Unit
) {
    val ipd = uiState.ipdAdmission

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "IPD Inpatient Care",
                subtitle = ipd.admissionId,
                onMenuClick = onOpenDrawer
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
            // Active Admission Highlight Banner
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MediTeal),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Active Admission", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                        StatusPill(ipd.status, Color.White.copy(alpha = 0.22f), Color.White)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(ipd.admissionId, style = MaterialTheme.typography.headlineSmall, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(ipd.patientName, style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.92f))
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatusPill("${ipd.roomNumber} • ${ipd.bedNumber}", Color.White, MediTealDark)
                        StatusPill(ipd.department, Color.White.copy(alpha = 0.18f), Color.White)
                    }
                }
            }

            // Key IPD Cards Grid
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    IpdMetricCard("Ward", ipd.wardName, Icons.Outlined.Apartment, Modifier.weight(1f))
                    IpdMetricCard("Admission Date", ipd.admissionDate, Icons.Outlined.CalendarToday, Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    IpdMetricCard("Assigned Doctor", ipd.assignedDoctor, Icons.Outlined.MedicalServices, Modifier.weight(1f))
                    IpdMetricCard("Assigned Nurse", ipd.assignedNurse, Icons.Outlined.HealthAndSafety, Modifier.weight(1f))
                }
            }

            // Quick Links
            SectionHeader(title = "IPD Services & Tracking")
            IpdQuickLinkRow("Admission Details", "Full clinical admission & diagnosis summary", Icons.Outlined.Badge, onOpenAdmissionDetails, "ipd_link_admission")
            IpdQuickLinkRow("Room & Bed Details", "${ipd.roomType} • ${formatInr(ipd.dailyChargeInr)}/day", Icons.Outlined.Bed, onOpenRoomDetails, "ipd_link_room")
            IpdQuickLinkRow("Treatment Timeline", "${uiState.ipdTimeline.size} rounds, labs & procedures logged", Icons.Outlined.Timeline, onOpenTreatmentTimeline, "ipd_link_timeline")
            IpdQuickLinkRow("IPD Billing & Invoices", "Itemized charges & instant demo payment", Icons.Outlined.ReceiptLong, onOpenIpdBilling, "ipd_link_billing")
            IpdQuickLinkRow("Discharge Summary", "View past & upcoming discharge records", Icons.Outlined.Description, onOpenDischargeSummary, "ipd_link_discharge")
        }
    }
}

@Composable
private fun IpdMetricCard(label: String, value: String, icon: ImageVector, modifier: Modifier = Modifier) {
    MediCareCard(modifier = modifier, contentPadding = PaddingValues(14.dp)) {
        Icon(icon, contentDescription = null, tint = MediTeal, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun IpdQuickLinkRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    MediCareCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth().testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MediTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = MediTeal)
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(18.dp))
        }
    }
}

// Screen 19: IPD Admission Details
@Composable
fun IpdAdmissionDetailsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onOpenRoomDetails: () -> Unit,
    onOpenTimeline: () -> Unit
) {
    val ipd = uiState.ipdAdmission
    Scaffold(
        topBar = { MediCareTopBar(title = "IPD Admission Details", subtitle = ipd.admissionId, onBack = onBack) }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Admission Overview", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    StatusPill(ipd.status, MediSuccessBg, MediSuccess)
                }
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueRow("Patient Name", ipd.patientName, boldValue = true)
                KeyValueRow("Admission ID", ipd.admissionId, valueColor = MediTeal, boldValue = true)
                KeyValueRow("Admission Type", ipd.admissionType)
                KeyValueRow("Admission Date", ipd.admissionDate)
                KeyValueRow("Department", ipd.department)
                KeyValueRow("Attending Doctor", ipd.assignedDoctor, boldValue = true)
                KeyValueRow("Assigned Nurse", ipd.assignedNurse)
                KeyValueRow("Diagnosis", ipd.diagnosis)
                KeyValueRow("Ward", ipd.wardName)
                KeyValueRow("Room / Bed", "${ipd.roomNumber} • ${ipd.bedNumber}", boldValue = true)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onOpenRoomDetails,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Room & Bed") }
                Button(
                    onClick = onOpenTimeline,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) { Text("Treatment Timeline") }
            }
        }
    }
}

// Screen 20: Room & Bed Details
@Composable
fun RoomBedDetailsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onOpenBilling: () -> Unit
) {
    val ipd = uiState.ipdAdmission
    Scaffold(
        topBar = { MediCareTopBar(title = "Room & Bed Details", subtitle = "${ipd.roomNumber} • ${ipd.bedNumber}", onBack = onBack) }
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(ipd.roomType, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(ipd.wardName, style = MaterialTheme.typography.bodySmall, color = MediTeal)
                    }
                    StatusPill("${formatInr(ipd.dailyChargeInr)}/day", MediTealSoft, MediTealDark)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                KeyValueRow("Room Number", ipd.roomNumber, boldValue = true)
                KeyValueRow("Bed Number", ipd.bedNumber, boldValue = true)
                KeyValueRow("Ward Name", ipd.wardName)
                KeyValueRow("Room Category", ipd.roomType)
                KeyValueRow("Daily Room Charges", formatInr(ipd.dailyChargeInr), valueColor = MediTeal, boldValue = true)
                KeyValueRow("Admission Date", ipd.admissionDate)
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Included Room Facilities", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                ipd.roomFacilities.forEach { facility ->
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MediSuccess, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(facility, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }

            Button(
                onClick = onOpenBilling,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("View Itemized IPD Billing")
            }
        }
    }
}

// Screen 21: IPD Treatment Timeline
@Composable
fun IpdTreatmentTimelineScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "IPD Treatment Timeline",
                subtitle = uiState.ipdAdmission.admissionId,
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp)
        ) {
            itemsIndexed(uiState.ipdTimeline, key = { _, e -> e.id }) { idx, event ->
                val isLast = idx == uiState.ipdTimeline.lastIndex
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    // Vertical Timeline Rail
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(28.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(if (isLast) MediWarning else MediTeal)
                        )
                        if (!isLast) {
                            Box(
                                modifier = Modifier
                                    .width(2.dp)
                                    .height(118.dp)
                                    .background(MediTeal.copy(alpha = 0.25f))
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    MediCareCard(
                        modifier = Modifier
                            .weight(1f)
                            .padding(bottom = 14.dp),
                        contentPadding = PaddingValues(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = event.category,
                                containerColor = if (isLast) MediWarningBg else MediTealSoft,
                                contentColor = if (isLast) MediWarning else MediTealDark
                            )
                            Text("${event.date} • ${event.time}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(event.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(event.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(14.dp), tint = MediTeal)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(event.staffName, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        }
                    }
                }
            }
        }
    }
}
