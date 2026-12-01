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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.viewmodel.MediCareUiState
import kotlinx.coroutines.launch

// Screen 14: Medical Records (4 Tabs + Prescription Image Upload + Real PDF Download/Open)
@Composable
fun MedicalRecordsScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onViewPrescription: (String) -> Unit,
    onViewLabReport: (String) -> Unit,
    onUploadPrescriptionImage: (title: String, doctorName: String, notes: String, imagePath: String) -> Unit = { _, _, _, _ -> },
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf("Prescriptions", "Lab Reports", "Discharge", "History")

    var showUploadDialog by remember { mutableStateOf(false) }
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }
    var generatingPdfId by remember { mutableStateOf<String?>(null) }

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
                        item {
                            MediCareCard(
                                containerColor = MediTealSoft,
                                onClick = { showUploadDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("patient_open_rx_upload_card")
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                        Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(28.dp))
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Column {
                                            Text("Upload Prescription Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTealDark)
                                            Text("Attach paper or clinic prescription photo to your records", style = MaterialTheme.typography.bodySmall, color = MediNavy)
                                        }
                                    }
                                    Button(
                                        onClick = { showUploadDialog = true },
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier.testTag("patient_upload_rx_button")
                                    ) {
                                        Text("Upload", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }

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
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        StatusPill("Prescription", MediTealSoft, MediTealDark)
                                        if (rx.imagePath.isNotBlank()) {
                                            StatusPill("Photo Attached", MediSuccessBg, MediSuccess)
                                        }
                                    }
                                    Text(rx.date, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(rx.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${rx.doctorName} • ${rx.department}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text("Diagnosis: ${rx.diagnosis}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                if (rx.imagePath.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(8.dp))
                                    LocalPrescriptionImage(
                                        imagePath = rx.imagePath,
                                        contentDescription = "Prescription photo for ${rx.title}",
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(140.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Button(
                                        onClick = { onViewPrescription(rx.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("View Rx") }
                                    OutlinedButton(
                                        onClick = {
                                            generatingPdfId = rx.id
                                            scope.launch {
                                                val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, rx)
                                                generatingPdfId = null
                                                res.onSuccess { saved ->
                                                    onActionFeedback(
                                                        if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                                        else "PDF ready: ${saved.fileName}"
                                                    )
                                                    activePdfResult = saved
                                                }.onFailure { err ->
                                                    onActionFeedback("PDF error: ${err.localizedMessage ?: "Failed to generate PDF"}")
                                                }
                                            }
                                        },
                                        enabled = generatingPdfId != rx.id,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        if (generatingPdfId == rx.id) {
                                            CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                        } else {
                                            Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("PDF")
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
                                        onClick = { onActionFeedback("Opening ${lab.testName} report details") ; onViewLabReport(lab.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Open") }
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
                                    onClick = { onActionFeedback("Discharge Summary ${ds.id} ready") },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Save Summary")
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

    if (showUploadDialog) {
        PatientPrescriptionUploadDialog(
            onDismiss = { showUploadDialog = false },
            onSave = { title, doctorName, notes, imagePath ->
                onUploadPrescriptionImage(title, doctorName, notes, imagePath)
                showUploadDialog = false
            },
            onError = onActionFeedback
        )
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
private fun PatientPrescriptionUploadDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, doctorName: String, notes: String, imagePath: String) -> Unit,
    onError: (String) -> Unit
) {
    var title by remember { mutableStateOf("OPD Prescription Photo") }
    var doctorName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var pickedImagePath by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Prescription Image", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Prescription Title / Diagnosis") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("Doctor Name (Optional)") },
                    placeholder = { Text("e.g., Dr. Ananya Deshmukh") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Medicine Details") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                PrescriptionImagePickerCard(
                    title = "Prescription Photo *",
                    subtitle = "Select a photo from your gallery",
                    currentImagePath = pickedImagePath,
                    testTagPrefix = "patient_rx_dialog_picker",
                    onImageSaved = { pickedImagePath = it },
                    onClearImage = { pickedImagePath = "" },
                    onError = onError
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pickedImagePath.isBlank()) {
                        onError("Please select a prescription image first")
                    } else {
                        onSave(title, doctorName, notes, pickedImagePath)
                    }
                },
                modifier = Modifier.testTag("patient_save_uploaded_rx_btn")
            ) {
                Text("Save Prescription")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// Screen 15: Prescription Details (Real PDF Generation/Open + Prescription Image Upload)
@Composable
fun PrescriptionDetailsScreen(
    prescription: Prescription,
    onBack: () -> Unit,
    onAttachPrescriptionImage: (String) -> Unit = {},
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }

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
                if (prescription.uploadedBy.isNotBlank()) {
                    KeyValueRow("Uploaded By", prescription.uploadedBy, valueColor = MediTealDark, boldValue = true)
                }
            }

            // Attached / Uploadable Prescription Image
            PrescriptionImagePickerCard(
                title = if (prescription.imagePath.isBlank()) "Attach Prescription Photo" else "Uploaded Prescription Photo",
                subtitle = "Upload or replace a scanned / handwritten prescription image (included in PDF)",
                currentImagePath = prescription.imagePath,
                testTagPrefix = "patient_rx_detail_image",
                onImageSaved = onAttachPrescriptionImage,
                onError = onActionFeedback
            )

            // Diagnosis & Symptoms
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Clinical Assessment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Diagnosis", prescription.diagnosis, boldValue = true)
                KeyValueRow("Symptoms", prescription.symptoms)
            }

            // Medicines List
            if (prescription.medicines.isNotEmpty()) {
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
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, prescription)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                onActionFeedback(
                                    if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                    else "PDF generated: ${saved.fileName}"
                                )
                                activePdfResult = saved
                            }.onFailure { err ->
                                onActionFeedback("Could not create PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp).testTag("rx_download_pdf_button")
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
                            val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, prescription)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                PrescriptionPdfHelper.sharePdfExternally(context, saved.shareUri, saved.fileName)
                            }.onFailure { err ->
                                onActionFeedback("Could not share PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(0.85f).height(50.dp).testTag("rx_share_print_pdf_button")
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
