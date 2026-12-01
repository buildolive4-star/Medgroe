package com.example.ui.staff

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.Doctor
import com.example.data.DoctorOpdItem
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.viewmodel.HmsSuiteUiState
import kotlinx.coroutines.launch

/**
 * Receptionist Front Desk:
 * 1) Edit Doctor Consultation Fees & OPD Visit Fees (live synced to Patient & Doctor panels)
 * 2) Upload Scanned / Handwritten Prescription Images & Download/Open PDF
 */
@Composable
fun StaffReceptionistDeskScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onBack: (() -> Unit)? = null,
    onUpdateDoctorFee: (doctorId: String, newFeeInr: Int) -> Unit,
    onUpdateOpdFee: (appointmentId: String, newFeeInr: Int, isPaid: Boolean) -> Unit,
    onUploadPrescriptionImage: (patientName: String, doctorName: String, title: String, notes: String, imagePath: String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Fee editing dialog states
    var editingDoctor by remember { mutableStateOf<Doctor?>(null) }
    var editingOpdItem by remember { mutableStateOf<DoctorOpdItem?>(null) }

    // Rx Upload form state
    var rxPatientName by remember { mutableStateOf(uiState.opdQueue.firstOrNull()?.patientName ?: "Rohan Sharma") }
    var rxDoctorName by remember { mutableStateOf(uiState.doctorProfile.fullName) }
    var rxTitle by remember { mutableStateOf("OPD Clinic Prescription") }
    var rxNotes by remember { mutableStateOf("Uploaded at Reception Front Desk") }
    var rxImagePath by remember { mutableStateOf("") }

    // Real PDF preview dialog
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }
    var generatingPdfId by remember { mutableStateOf<String?>(null) }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Receptionist Desk",
                subtitle = "Edit Fees & Upload Prescriptions",
                onBack = onBack,
                onMenuClick = if (onBack == null) onOpenDrawer else null
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Edit Fees", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.CurrencyRupee, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("reception_tab_fees")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Upload Rx Photo", fontWeight = FontWeight.Bold) },
                    icon = { Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("reception_tab_rx_upload")
                )
            }

            if (selectedTab == 0) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        MediCareCard(
                            containerColor = MediTealSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.EditNote, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(28.dp))
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        "Receptionist Fee Control",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        color = MediTealDark
                                    )
                                    Text(
                                        "Update doctor consultation fees or today's OPD visit charges. Changes reflect immediately in Patient booking.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MediNavy
                                    )
                                }
                            }
                        }
                    }

                    item { SectionHeader("Doctor Consultation Fees (${uiState.adminDoctors.size})") }
                    items(uiState.adminDoctors, key = { it.id }) { doc ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${doc.specialization} • ${doc.department}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                    Text(doc.clinicName.ifBlank { doc.hospitalName }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(horizontalAlignment = Alignment.End) {
                                    StatusPill("₹${doc.consultationFeeInr}", MediSuccessBg, MediSuccess)
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Button(
                                        onClick = { editingDoctor = doc },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("edit_doctor_fee_${doc.id}")
                                    ) {
                                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit Fee", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    item { SectionHeader("Today's OPD Queue Visit Fees (${uiState.opdQueue.size})") }
                    items(uiState.opdQueue, key = { it.appointmentId }) { apt ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(apt.tokenNumber, MediTealSoft, MediTealDark)
                                        Text(apt.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${apt.department} • ${apt.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val paid = apt.paymentStatus.startsWith("Paid", ignoreCase = true)
                                    StatusPill(
                                        text = apt.paymentStatus,
                                        containerColor = if (paid) MediSuccessBg else MediWarningBg,
                                        contentColor = if (paid) MediSuccess else MediWarning
                                    )
                                }
                                OutlinedButton(
                                    onClick = { editingOpdItem = apt },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                    modifier = Modifier.testTag("edit_opd_fee_${apt.appointmentId}")
                                ) {
                                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Edit Fee", style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
            } else {
                // Tab 1: Receptionist Prescription Image Upload + Uploaded Prescriptions List
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Text("Upload Prescription Image (Receptionist)", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                "Select a patient and upload a photo of a handwritten or printed prescription.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (uiState.opdQueue.isNotEmpty()) {
                                Text("Quick Select Queue Patient", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                                Spacer(modifier = Modifier.height(4.dp))
                                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    items(uiState.opdQueue, key = { it.appointmentId }) { q ->
                                        FilterChip(
                                            selected = rxPatientName.equals(q.patientName, ignoreCase = true),
                                            onClick = { rxPatientName = q.patientName },
                                            label = { Text("${q.tokenNumber} • ${q.patientName}", style = MaterialTheme.typography.labelSmall) }
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                            }

                            OutlinedTextField(
                                value = rxPatientName,
                                onValueChange = { rxPatientName = it },
                                label = { Text("Patient Full Name *") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reception_rx_patient_input")
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = rxDoctorName,
                                onValueChange = { rxDoctorName = it },
                                label = { Text("Prescribing Doctor") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = rxTitle,
                                onValueChange = { rxTitle = it },
                                label = { Text("Diagnosis / Rx Label") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            OutlinedTextField(
                                value = rxNotes,
                                onValueChange = { rxNotes = it },
                                label = { Text("Front Desk Notes") },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            PrescriptionImagePickerCard(
                                title = "Prescription Image *",
                                subtitle = "Pick prescription photo from gallery",
                                currentImagePath = rxImagePath,
                                testTagPrefix = "reception_rx_photo",
                                onImageSaved = { rxImagePath = it },
                                onClearImage = { rxImagePath = "" },
                                onError = onToast
                            )

                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = {
                                    if (rxPatientName.isBlank()) {
                                        onToast("Please enter patient name")
                                    } else if (rxImagePath.isBlank()) {
                                        onToast("Please upload a prescription image first")
                                    } else {
                                        onUploadPrescriptionImage(rxPatientName, rxDoctorName, rxTitle, rxNotes, rxImagePath)
                                        rxImagePath = ""
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp)
                                    .testTag("reception_save_rx_button")
                            ) {
                                Icon(Icons.Filled.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Save Uploaded Prescription", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    item { SectionHeader("Uploaded & Digital Prescriptions (${uiState.doctorPrescriptions.size})") }
                    items(uiState.doctorPrescriptions, key = { it.id }) { rx ->
                        MediCareCard(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rx.patientName} • ${rx.id}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(rx.diagnosis, style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                }
                                if (rx.uploadedBy.isNotBlank()) {
                                    StatusPill(rx.uploadedBy, MediTealSoft, MediTealDark)
                                }
                            }
                            if (rx.imagePath.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                LocalPrescriptionImage(
                                    imagePath = rx.imagePath,
                                    contentDescription = "Prescription image for ${rx.patientName}",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(150.dp)
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = {
                                    generatingPdfId = rx.id
                                    scope.launch {
                                        val res = PrescriptionPdfHelper.generateDoctorPrescriptionPdf(context, rx, uiState.doctorProfile)
                                        generatingPdfId = null
                                        res.onSuccess { saved ->
                                            onToast(
                                                if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                                else "PDF ready: ${saved.fileName}"
                                            )
                                            activePdfResult = saved
                                        }.onFailure { err ->
                                            onToast("PDF error: ${err.localizedMessage}")
                                        }
                                    }
                                },
                                enabled = generatingPdfId != rx.id,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (generatingPdfId == rx.id) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Download & Open PDF", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }

    // Edit Doctor Consultation Fee Dialog
    editingDoctor?.let { doc ->
        var feeInput by remember(doc.id) { mutableStateOf(doc.consultationFeeInr.toString()) }
        AlertDialog(
            onDismissRequest = { editingDoctor = null },
            title = { Text("Edit Consultation Fee", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(doc.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    Text("${doc.specialization} • Current: ₹${doc.consultationFeeInr}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    OutlinedTextField(
                        value = feeInput,
                        onValueChange = { feeInput = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("New Fee (INR ₹)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reception_doctor_fee_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(300, 500, 700, 900, 1200, 1500)) { preset ->
                            FilterChip(
                                selected = feeInput == preset.toString(),
                                onClick = { feeInput = preset.toString() },
                                label = { Text("₹$preset") }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = feeInput.toIntOrNull()
                        if (parsed == null || parsed < 50) {
                            onToast("Enter a valid fee (₹50 or more)")
                        } else {
                            onUpdateDoctorFee(doc.id, parsed)
                            editingDoctor = null
                        }
                    },
                    modifier = Modifier.testTag("reception_save_doctor_fee_btn")
                ) {
                    Text("Save Fee")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingDoctor = null }) { Text("Cancel") }
            }
        )
    }

    // Edit OPD Visit Fee Dialog
    editingOpdItem?.let { apt ->
        val existingDigits = apt.paymentStatus.filter { it.isDigit() }.ifBlank { uiState.doctorProfile.consultationFeeInr.toString() }
        var feeInput by remember(apt.appointmentId) { mutableStateOf(existingDigits) }
        var isPaid by remember(apt.appointmentId) { mutableStateOf(apt.paymentStatus.startsWith("Paid", ignoreCase = true)) }

        AlertDialog(
            onDismissRequest = { editingOpdItem = null },
            title = { Text("Edit OPD Visit Fee", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${apt.patientName} (${apt.tokenNumber})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(
                        value = feeInput,
                        onValueChange = { feeInput = it.filter { ch -> ch.isDigit() }.take(5) },
                        label = { Text("OPD Fee Amount (INR ₹)") },
                        prefix = { Text("₹ ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("reception_opd_fee_input")
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(listOf(300, 500, 700, 900, 1200)) { preset ->
                            FilterChip(
                                selected = feeInput == preset.toString(),
                                onClick = { feeInput = preset.toString() },
                                label = { Text("₹$preset") }
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Payment Collected (Paid)", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        Switch(checked = isPaid, onCheckedChange = { isPaid = it })
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val parsed = feeInput.toIntOrNull()
                        if (parsed == null) {
                            onToast("Enter a valid fee amount")
                        } else {
                            onUpdateOpdFee(apt.appointmentId, parsed, isPaid)
                            editingOpdItem = null
                        }
                    },
                    modifier = Modifier.testTag("reception_save_opd_fee_btn")
                ) {
                    Text("Update Fee")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingOpdItem = null }) { Text("Cancel") }
            }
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
