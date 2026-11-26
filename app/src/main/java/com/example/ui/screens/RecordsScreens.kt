package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 14: Medical Records (4 Tabs)
@Composable
fun MedicalRecordsScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onViewPrescription: (String) -> Unit,
    onViewLabReport: (String) -> Unit,
    onActionFeedback: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Prescriptions", "Lab Reports", "Discharge", "History")

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Medical Records",
                subtitle = "Verified digital health archive",
                onMenuClick = onOpenDrawer
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            ScrollableTabRow(selectedTabIndex = selectedTab, edgePadding = 12.dp) {
                tabs.forEachIndexed { idx, label ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(label) }
                    )
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        items(uiState.prescriptions, key = { it.id }) { rx ->
                            MediCareCard(
                                onClick = { onViewPrescription(rx.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill("Prescription", MediTealSoft, MediTealDark)
                                    Text(rx.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(rx.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${rx.doctorName} • ${rx.department}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text("Diagnosis: ${rx.diagnosis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onViewPrescription(rx.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("View Rx") }
                                    OutlinedButton(
                                        onClick = { onActionFeedback("Downloaded ${rx.id}.pdf (Demo)") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Download")
                                    }
                                }
                            }
                        }
                    }

                    1 -> {
                        items(uiState.labReports, key = { it.id }) { lab ->
                            MediCareCard(
                                onClick = { onViewLabReport(lab.id) },
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatusPill(lab.status, MediSuccessBg, MediSuccess)
                                    Text(lab.testDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(lab.testName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${lab.labName} • Ordered by ${lab.orderedBy}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onViewLabReport(lab.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("View Report") }
                                    OutlinedButton(
                                        onClick = { onActionFeedback("Downloaded ${lab.testName}.pdf (Demo)") },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Download") }
                                }
                            }
                        }
                    }

                    2 -> {
                        items(uiState.dischargeSummaries, key = { it.id }) { ds ->
                            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    StatusPill("Discharge Summary", MediInfoBg, MediInfo)
                                    Text(ds.dischargeDate, style = MaterialTheme.typography.labelSmall)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(ds.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                KeyValueRow("Admission ID", ds.admissionId)
                                KeyValueRow("Doctor", "${ds.doctorName} (${ds.department})")
                                KeyValueRow("Diagnosis", ds.diagnosis)
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(ds.summaryNotes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Follow-Up: ${ds.followUpInstructions}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Spacer(modifier = Modifier.height(10.dp))
                                OutlinedButton(
                                    onClick = { onActionFeedback("Downloaded Discharge Summary ${ds.id}.pdf (Demo)") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Download Summary PDF")
                                }
                            }
                        }
                    }

                    3 -> {
                        items(uiState.medicalHistory, key = { it.id }) { item ->
                            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(item.condition, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                                    StatusPill(item.status, MediTealSoft, MediTealDark)
                                }
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${item.diagnosedDate} • ${item.doctorName}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(item.notes, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

// Screen 15: Prescription Details
@Composable
fun PrescriptionDetailsScreen(
    prescription: Prescription,
    onBack: () -> Unit,
    onActionFeedback: (String) -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Prescription Details", subtitle = prescription.id, onBack = onBack) }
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
            // Hospital Letterhead
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                        contentDescription = "MediCare Hospital Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("MediCare Multi-Speciality Hospital", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTeal)
                        Text("NABH Accredited • Digital e-Prescription", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                KeyValueRow("Doctor", prescription.doctorName, boldValue = true)
                KeyValueRow("Qualification", prescription.doctorQualification)
                KeyValueRow("Department", prescription.department)
                KeyValueRow("Patient", "${prescription.patientName} (${prescription.patientId})")
                KeyValueRow("Date", prescription.date)
            }

            // Diagnosis & Symptoms
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Clinical Assessment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Diagnosis", prescription.diagnosis, boldValue = true)
                KeyValueRow("Symptoms", prescription.symptoms)
            }

            // Medicines List
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Prescribed Medicines (Rx)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                prescription.medicines.forEachIndexed { idx, med ->
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${idx + 1}. ${med.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            StatusPill(med.duration, MediTealSoft, MediTealDark)
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Dosage: ${med.dosage} • ${med.timingNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            ScheduleChip("Morning", med.morning)
                            ScheduleChip("Afternoon", med.afternoon)
                            ScheduleChip("Night", med.night)
                        }
                    }
                    if (idx < prescription.medicines.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            // Lab Tests & Follow-Up
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Recommended Lab Tests & Advice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                prescription.labRecommendations.forEach { test ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Outlined.Biotech, contentDescription = null, tint = MediTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(test, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueRow("Doctor Advice", prescription.advice)
                KeyValueRow("Follow-Up Date", prescription.followUpDate, valueColor = MediTeal, boldValue = true)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { onActionFeedback("Prescription ${prescription.id} saved as PDF (Demo)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("rx_download_pdf_button")
                ) {
                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download PDF")
                }
                OutlinedButton(
                    onClick = { onActionFeedback("Preparing prescription print preview (Demo)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print")
                }
            }
        }
    }
}

@Composable
private fun ScheduleChip(label: String, active: Boolean) {
    StatusPill(
        text = if (active) "$label ✓" else "$label –",
        containerColor = if (active) MediSuccessBg else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (active) MediSuccess else MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// Screen 16: Lab Reports
@Composable
fun LabReportsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onViewReport: (String) -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Lab Reports", subtitle = "${uiState.labReports.size} NABL Diagnostic Reports", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.labReports, key = { it.id }) { report ->
                MediCareCard(
                    onClick = { onViewReport(report.id) },
                    modifier = Modifier.fillMaxWidth().testTag("lab_report_${report.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(report.status, MediSuccessBg, MediSuccess)
                        Text(report.testDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(report.testName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(report.labName, style = MaterialTheme.typography.bodySmall, color = MediTeal)
                    Text("Ordered by ${report.orderedBy} • ${report.parameters.size} parameters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onViewReport(report.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Full Report")
                    }
                }
            }
        }
    }
}

// Screen 17: Lab Report Details
@Composable
fun LabReportDetailsScreen(
    report: LabReport,
    patient: PatientProfile,
    onBack: () -> Unit,
    onDownload: () -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Lab Report Details", subtitle = report.id, onBack = onBack) }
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
                    Text(report.testName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    StatusPill(report.status, MediSuccessBg, MediSuccess)
                }
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueRow("Patient", "${patient.fullName} (${patient.patientId})")
                KeyValueRow("Gender / Blood Group", "${patient.gender} • ${patient.bloodGroup}")
                KeyValueRow("Laboratory", report.labName)
                KeyValueRow("Test Date", report.testDate)
                KeyValueRow("Sample Type", report.sampleType)
                KeyValueRow("Referred By", report.orderedBy)
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Test Parameters & Reference Ranges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                report.parameters.forEachIndexed { idx, param ->
                    val (bg, fg, label) = when (param.flag) {
                        LabResultFlag.NORMAL -> Triple(MediSuccessBg, MediSuccess, "Normal")
                        LabResultFlag.HIGH -> Triple(MediDangerBg, MediDanger, "High")
                        LabResultFlag.LOW -> Triple(MediWarningBg, MediWarning, "Low")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(param.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Ref: ${param.referenceRange} ${param.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${param.result} ${param.unit}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
                            Spacer(modifier = Modifier.height(2.dp))
                            StatusPill(label, bg, fg)
                        }
                    }
                    if (idx < report.parameters.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth(), containerColor = MediTealSoft) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = MediTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Doctor Remarks", style = MaterialTheme.typography.titleSmall, color = MediTealDark, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(report.doctorRemarks, style = MaterialTheme.typography.bodyMedium, color = MediNavy)
            }

            Button(
                onClick = onDownload,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lab_download_report_button")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Verified Lab Report PDF")
            }
        }
    }
}
