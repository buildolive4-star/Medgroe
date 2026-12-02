package com.example.ui.staff

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Doctor
import com.example.data.DoctorOpdItem
import com.example.data.IpdPatientCase
import com.example.data.QueueStatus
import com.example.ui.components.*
import com.example.ui.doctor.ConditionBadge
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.viewmodel.HmsSuiteUiState
import kotlinx.coroutines.launch

/**
 * Reception Front Desk (Default Landing Panel for Staff/Reception):
 * Tab 0: Patients — Searchable OPD & IPD Patient Records; click any record -> Full Info -> Edit All Parameters + Walk-in Add
 * Tab 1: Fees — Edit Doctor Consultation Fees & Today's OPD Visit Fees
 * Tab 2: Rx Photo — Upload Scanned/Handwritten Prescription Photos & Download/Open PDF
 */
@Composable
fun StaffReceptionistDeskScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onBack: (() -> Unit)? = null,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onUpdateOpdPatient: (DoctorOpdItem) -> Unit,
    onUpdateIpdPatient: (IpdPatientCase) -> Unit,
    onAddWalkInPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String
    ) -> Unit,
    onUpdateDoctorFee: (doctorId: String, newFeeInr: Int) -> Unit,
    onUpdateOpdFee: (appointmentId: String, newFeeInr: Int, isPaid: Boolean) -> Unit,
    onUploadPrescriptionImage: (patientName: String, doctorName: String, title: String, notes: String, imagePath: String) -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }

    // Patients tab state
    var patientSearch by remember { mutableStateOf("") }
    var recordFilter by remember { mutableStateOf("All") }
    var selectedOpdId by remember { mutableStateOf<String?>(null) }
    var selectedIpdId by remember { mutableStateOf<String?>(null) }
    var showAddWalkIn by remember { mutableStateOf(false) }

    // Fees tab state
    var feeSearch by remember { mutableStateOf("") }
    var editingDoctor by remember { mutableStateOf<Doctor?>(null) }
    var editingOpdItem by remember { mutableStateOf<DoctorOpdItem?>(null) }

    // Rx Upload form state
    var rxPatientName by remember { mutableStateOf(uiState.opdQueue.firstOrNull()?.patientName ?: "Rohan Sharma") }
    var rxDoctorName by remember { mutableStateOf(uiState.doctorProfile.fullName) }
    var rxTitle by remember { mutableStateOf("OPD Clinic Prescription") }
    var rxNotes by remember { mutableStateOf("Uploaded at Reception Front Desk") }
    var rxImagePath by remember { mutableStateOf("") }

    // PDF viewer state
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }
    var generatingPdfId by remember { mutableStateOf<String?>(null) }

    val departments = remember(uiState.adminDoctors) {
        uiState.adminDoctors.map { it.department }.distinct()
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Reception Desk",
                subtitle = "Patients • Fees • Prescriptions",
                onBack = onBack,
                onMenuClick = if (onBack == null) onOpenDrawer else null,
                actions = {
                    FilledTonalButton(
                        onClick = { showAddWalkIn = true },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier
                            .padding(end = 6.dp)
                            .testTag("reception_add_patient_btn")
                    ) {
                        Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add", maxLines = 1, softWrap = false)
                    }
                    if (showSwitchPortal) {
                        IconButton(onClick = onSwitchPortal) {
                            Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Portal", tint = MediTeal)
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
            TabRow(selectedTabIndex = selectedTab) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = {
                        Text(
                            "Patients",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = { Icon(Icons.Filled.Badge, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("reception_tab_patients")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = {
                        Text(
                            "Fees",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = { Icon(Icons.Filled.CurrencyRupee, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("reception_tab_fees")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = {
                        Text(
                            "Rx Photo",
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    icon = { Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.testTag("reception_tab_rx_upload")
                )
            }

            when (selectedTab) {
                0 -> {
                    // TAB 0: RECEPTION PATIENTS DIRECTORY (CLICK RECORD -> FULL INFO -> EDIT ALL PARAMETERS)
                    val query = patientSearch.trim().lowercase()
                    val filteredOpd = remember(uiState.opdQueue, query, recordFilter) {
                        if (recordFilter == "IPD") emptyList()
                        else uiState.opdQueue.filter { item ->
                            val matchesFilter = when (recordFilter) {
                                "Waiting" -> item.status == QueueStatus.WAITING || item.status == QueueStatus.CALLED
                                "In Consult" -> item.status == QueueStatus.IN_CONSULTATION
                                "Done" -> item.status == QueueStatus.COMPLETED
                                else -> true
                            }
                            val matchesQuery = query.isBlank() ||
                                item.patientName.lowercase().contains(query) ||
                                item.tokenNumber.lowercase().contains(query) ||
                                item.phone.lowercase().contains(query) ||
                                item.department.lowercase().contains(query) ||
                                item.patientId.lowercase().contains(query)
                            matchesFilter && matchesQuery
                        }
                    }
                    val filteredIpd = remember(uiState.ipdCases, query, recordFilter) {
                        if (recordFilter != "All" && recordFilter != "IPD") emptyList()
                        else uiState.ipdCases.filter { pt ->
                            query.isBlank() ||
                                pt.patientName.lowercase().contains(query) ||
                                pt.admissionId.lowercase().contains(query) ||
                                pt.ward.lowercase().contains(query) ||
                                pt.diagnosis.lowercase().contains(query)
                        }
                    }

                    val waitingCount = uiState.opdQueue.count { it.status == QueueStatus.WAITING || it.status == QueueStatus.CALLED }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (uiState.featureConfig.hospitalNoticeBanner.isNotBlank()) {
                            item { AdminBroadcastBanner(noticeText = uiState.featureConfig.hospitalNoticeBanner) }
                        }

                        // Compact KPI Row
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                ReceptionKpiCard("OPD Today", "${uiState.opdQueue.size}", MediTeal, Modifier.weight(1f))
                                ReceptionKpiCard("Waiting", "$waitingCount", MediWarning, Modifier.weight(1f))
                                ReceptionKpiCard("IPD Beds", "${uiState.ipdCases.size}", MediInfo, Modifier.weight(1f))
                            }
                        }

                        // Search Bar
                        item {
                            OutlinedTextField(
                                value = patientSearch,
                                onValueChange = { patientSearch = it },
                                placeholder = { Text("Search patient, token, mobile, ward...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                trailingIcon = {
                                    if (patientSearch.isNotBlank()) {
                                        IconButton(onClick = { patientSearch = "" }) {
                                            Icon(Icons.Filled.Clear, contentDescription = "Clear search")
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().testTag("reception_patient_search")
                            )
                        }

                        // Status Filter Chips
                        item {
                            val filters = listOf("All", "Waiting", "In Consult", "Done", "IPD")
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(filters) { f ->
                                    FilterChip(
                                        selected = recordFilter == f,
                                        onClick = { recordFilter = f },
                                        label = { Text(f, maxLines = 1, softWrap = false) }
                                    )
                                }
                            }
                        }

                        // Helper Tip
                        item {
                            Surface(
                                color = MediTealSoft,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Outlined.TouchApp, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        "Tap any patient record to view complete info & edit all parameters.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MediTealDark,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }

                        if (filteredOpd.isNotEmpty()) {
                            item { SectionHeader("OPD Patient Records (${filteredOpd.size})") }
                            items(filteredOpd, key = { it.appointmentId }) { apt ->
                                val paid = apt.paymentStatus.startsWith("Paid", ignoreCase = true)
                                MediCareCard(
                                    onClick = { selectedOpdId = apt.appointmentId },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reception_opd_record_${apt.appointmentId}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            StatusPill(apt.tokenNumber, MediTealSoft, MediTealDark)
                                            Text(
                                                apt.patientName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        StatusPill(
                                            text = apt.status.label,
                                            containerColor = when (apt.status) {
                                                QueueStatus.COMPLETED -> MediSuccessBg
                                                QueueStatus.IN_CONSULTATION -> MediInfoBg
                                                QueueStatus.CANCELLED, QueueStatus.SKIPPED -> MediDangerBg
                                                else -> MediWarningBg
                                            },
                                            contentColor = when (apt.status) {
                                                QueueStatus.COMPLETED -> MediSuccess
                                                QueueStatus.IN_CONSULTATION -> MediInfo
                                                QueueStatus.CANCELLED, QueueStatus.SKIPPED -> MediDanger
                                                else -> MediWarning
                                            }
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        "${apt.age}y • ${apt.gender} • ${apt.bloodGroup} • ${apt.phone}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        "${apt.department} • ${apt.timeSlot} • ${apt.reason}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MediTealDark,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        StatusPill(
                                            text = apt.paymentStatus,
                                            containerColor = if (paid) MediSuccessBg else MediWarningBg,
                                            contentColor = if (paid) MediSuccess else MediWarning
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "View & Edit",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MediTeal,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MediTeal, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredIpd.isNotEmpty()) {
                            item { SectionHeader("IPD Admitted Records (${filteredIpd.size})") }
                            items(filteredIpd, key = { it.admissionId }) { pt ->
                                MediCareCard(
                                    onClick = { selectedIpdId = pt.admissionId },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("reception_ipd_record_${pt.admissionId}")
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                pt.patientName,
                                                style = MaterialTheme.typography.titleMedium,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                "${pt.ward} • ${pt.roomNumber} / ${pt.bedNumber}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MediTeal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        ConditionBadge(pt.condition)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        "${pt.diagnosis} • ${pt.assignedDoctor}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            "${pt.age}y • ${pt.gender} • ${pt.bloodGroup}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                "View & Edit",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MediTeal,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                softWrap = false
                                            )
                                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = MediTeal, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }

                        if (filteredOpd.isEmpty() && filteredIpd.isEmpty()) {
                            item {
                                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                    Text("No matching patient records found.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 1: FEE CONTROL
                    val fq = feeSearch.trim().lowercase()
                    val filteredDoctors = remember(uiState.adminDoctors, fq) {
                        if (fq.isBlank()) uiState.adminDoctors
                        else uiState.adminDoctors.filter {
                            it.name.lowercase().contains(fq) ||
                                it.department.lowercase().contains(fq) ||
                                it.specialization.lowercase().contains(fq)
                        }
                    }

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            OutlinedTextField(
                                value = feeSearch,
                                onValueChange = { feeSearch = it },
                                placeholder = { Text("Search doctor or department...", maxLines = 1, overflow = TextOverflow.Ellipsis) },
                                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }

                        item { SectionHeader("Doctor Consultation Fees (${filteredDoctors.size})") }
                        items(filteredDoctors, key = { it.id }) { doc ->
                            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(doc.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${doc.specialization} • ${doc.department}", style = MaterialTheme.typography.bodySmall, color = MediTeal, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(doc.clinicName.ifBlank { doc.hospitalName }, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(horizontalAlignment = Alignment.End) {
                                        StatusPill("₹${doc.consultationFeeInr}", MediSuccessBg, MediSuccess)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Button(
                                            onClick = { editingDoctor = doc },
                                            shape = RoundedCornerShape(10.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                            modifier = Modifier.testTag("edit_doctor_fee_${doc.id}")
                                        ) {
                                            Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit Fee", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                        }
                                    }
                                }
                            }
                        }

                        item { SectionHeader("Today's OPD Visit Fees (${uiState.opdQueue.size})") }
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
                                            Text(apt.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text("${apt.department} • ${apt.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val paid = apt.paymentStatus.startsWith("Paid", ignoreCase = true)
                                        StatusPill(
                                            text = apt.paymentStatus,
                                            containerColor = if (paid) MediSuccessBg else MediWarningBg,
                                            contentColor = if (paid) MediSuccess else MediWarning
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    OutlinedButton(
                                        onClick = { editingOpdItem = apt },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.testTag("edit_opd_fee_${apt.appointmentId}")
                                    ) {
                                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Edit Fee", style = MaterialTheme.typography.labelMedium, maxLines = 1, softWrap = false)
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // TAB 2: PRESCRIPTION IMAGE UPLOAD & PDF LIST
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                Text("Upload Prescription Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    "Select a patient and upload a handwritten or printed prescription photo.",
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
                                                label = { Text("${q.tokenNumber} • ${q.patientName}", style = MaterialTheme.typography.labelSmall, maxLines = 1, softWrap = false) }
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
                                    Text("Save Uploaded Prescription", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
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
                                        Text("${rx.patientName} • ${rx.id}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(rx.diagnosis, style = MaterialTheme.typography.bodySmall, color = MediTeal, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                        modifier = Modifier.fillMaxWidth().height(150.dp)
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
                                    Text("Download & Open PDF", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // OPD Patient Full Info & Edit All Parameters BottomSheet
    selectedOpdId?.let { opdId ->
        val liveItem = uiState.opdQueue.find { it.appointmentId == opdId }
        if (liveItem != null) {
            ReceptionOpdPatientDetailEditSheet(
                patient = liveItem,
                departments = departments,
                onDismiss = { selectedOpdId = null },
                onSave = { updated -> onUpdateOpdPatient(updated) },
                onUploadRxForPatient = { patName ->
                    rxPatientName = patName
                    selectedOpdId = null
                    selectedTab = 2
                }
            )
        }
    }

    // IPD Patient Full Info & Edit All Parameters BottomSheet
    selectedIpdId?.let { ipdId ->
        val liveCase = uiState.ipdCases.find { it.admissionId == ipdId }
        if (liveCase != null) {
            ReceptionIpdPatientDetailEditSheet(
                patient = liveCase,
                onDismiss = { selectedIpdId = null },
                onSave = { updated -> onUpdateIpdPatient(updated) }
            )
        }
    }

    // Walk-In Add Patient Sheet
    if (showAddWalkIn) {
        ReceptionAddWalkInSheet(
            onDismiss = { showAddWalkIn = false },
            onAdd = onAddWalkInPatient
        )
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
                                label = { Text("₹$preset", maxLines = 1, softWrap = false) }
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
                ) { Text("Save Fee") }
            },
            dismissButton = { TextButton(onClick = { editingDoctor = null }) { Text("Cancel") } }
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
                                label = { Text("₹$preset", maxLines = 1, softWrap = false) }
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
                ) { Text("Update Fee") }
            },
            dismissButton = { TextButton(onClick = { editingOpdItem = null }) { Text("Cancel") } }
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
private fun ReceptionKpiCard(
    label: String,
    value: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    MediCareCard(modifier = modifier, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)) {
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = accent, maxLines = 1)
        Text(
            label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis
        )
    }
}
