package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PatientAlertDispatcher
import com.example.viewmodel.MediCareUiState

// Screen 8: Single-Page Instant Appointment Booking (Name + Date + 15-Min Time Slot + Book)
@Composable
fun AppointmentBookingScreen(
    uiState: MediCareUiState,
    initialDoctorId: String,
    onBack: () -> Unit,
    onConfirmBooking: (
        doctor: Doctor,
        patientName: String,
        relation: String,
        type: ConsultationType,
        date: String,
        slot: String,
        reason: String
    ) -> Unit
) {
    val selectedDoctor = uiState.doctors.find { it.id == initialDoctorId } ?: uiState.doctors.first()
    val allSlots = remember(selectedDoctor) {
        selectedDoctor.timeSlots.ifEmpty { DemoSeedData.defaultFifteenMinSlots }
    }

    val patientChoices = remember(uiState.patientProfile, uiState.familyMembers) {
        listOf(uiState.patientProfile.fullName to "Self") +
            uiState.familyMembers.map { it.name to it.relation }
    }
    var patientName by remember(uiState.patientProfile.fullName) {
        mutableStateOf(uiState.patientProfile.fullName)
    }
    var patientRelation by remember { mutableStateOf("Self") }

    val dateOptions = remember {
        listOf(
            "Today" to "28 Nov 2026",
            "Sun" to "29 Nov 2026",
            "Mon" to "30 Nov 2026",
            "Tue" to "01 Dec 2026",
            "Wed" to "02 Dec 2026",
            "Thu" to "03 Dec 2026"
        )
    }
    var selectedDate by remember { mutableStateOf(dateOptions.first().second) }
    var sessionFilter by remember { mutableStateOf("All") }

    val filteredSlots = remember(allSlots, sessionFilter) {
        when (sessionFilter) {
            "Morning" -> allSlots.filter { it.endsWith("AM") }
            "Afternoon" -> allSlots.filter { it.endsWith("PM") }
            else -> allSlots
        }.ifEmpty { allSlots }
    }
    var selectedSlot by remember(selectedDoctor.id) { mutableStateOf(allSlots.first()) }
    LaunchedEffect(filteredSlots) {
        if (selectedSlot !in filteredSlots && filteredSlots.isNotEmpty()) {
            selectedSlot = filteredSlots.first()
        }
    }

    // Auto-detect OPD vs Follow-up from patient's historical visits (never ask the user)
    val historicalVisitDate = remember(
        selectedDoctor.id,
        selectedDoctor.name,
        patientName,
        uiState.appointments,
        uiState.prescriptions,
        uiState.medicalHistory
    ) {
        val cleanName = patientName.trim()
        val pastApt = uiState.appointments.firstOrNull { apt ->
            apt.doctorId == selectedDoctor.id &&
                apt.status != AppointmentStatus.CANCELLED &&
                (cleanName.isBlank() || apt.patientName.equals(cleanName, ignoreCase = true))
        }
        val pastRx = uiState.prescriptions.firstOrNull { rx ->
            rx.doctorName.equals(selectedDoctor.name, ignoreCase = true) &&
                (cleanName.isBlank() || rx.patientName.equals(cleanName, ignoreCase = true))
        }
        val pastHistory = if (cleanName.equals(uiState.patientProfile.fullName, ignoreCase = true)) {
            uiState.medicalHistory.firstOrNull { it.doctorName.equals(selectedDoctor.name, ignoreCase = true) }
        } else null

        pastApt?.date ?: pastRx?.date ?: pastHistory?.diagnosedDate
    }
    val autoConsultationType = if (historicalVisitDate != null) {
        ConsultationType.FOLLOW_UP
    } else {
        ConsultationType.OPD
    }

    val canBook = patientName.trim().isNotEmpty() && !uiState.isLoading

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Quick Book Appointment",
                subtitle = "${selectedDoctor.name} • ${selectedDoctor.specialization}",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(
                shadowElevation = 10.dp,
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$selectedDate • $selectedSlot",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${patientName.trim().ifBlank { "Enter patient name" }} • ${autoConsultationType.label}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                        Text(
                            text = formatInr(selectedDoctor.consultationFeeInr),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MediTeal
                        )
                    }
                    Button(
                        onClick = {
                            val cleanName = patientName.trim().ifBlank { uiState.patientProfile.fullName }
                            val autoReason = if (autoConsultationType == ConsultationType.FOLLOW_UP) {
                                "Follow-up consultation (Previous visit: $historicalVisitDate)"
                            } else {
                                "OPD consultation"
                            }
                            onConfirmBooking(
                                selectedDoctor,
                                cleanName,
                                patientRelation,
                                autoConsultationType,
                                selectedDate,
                                selectedSlot,
                                autoReason
                            )
                        },
                        enabled = canBook,
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MediTeal,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .testTag("booking_next_or_confirm_button")
                    ) {
                        if (uiState.isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(22.dp),
                                color = Color.White,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Book Appointment",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Compact Doctor Info + Auto-Detected Visit Badge
            MediCareCard(contentPadding = PaddingValues(14.dp), modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DoctorAvatar(selectedDoctor.isFemale, selectedDoctor.name, 56.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedDoctor.name,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${selectedDoctor.specialization} • ${selectedDoctor.clinicName.ifBlank { selectedDoctor.hospitalName }}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (historicalVisitDate != null) {
                                    "Follow-up • Last visit $historicalVisitDate"
                                } else {
                                    "First Visit • Auto-detected"
                                },
                                containerColor = if (historicalVisitDate != null) MediInfoBg else MediTealSoft,
                                contentColor = if (historicalVisitDate != null) MediInfo else MediTealDark
                            )
                        }
                    }
                }
            }

            // 2. Patient Name (Direct Input + 1-Tap Family Chips)
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Text(
                    text = "Patient Name",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { typed ->
                        patientName = typed
                        val match = patientChoices.firstOrNull { it.first.equals(typed.trim(), ignoreCase = true) }
                        patientRelation = match?.second ?: "Guest"
                    },
                    placeholder = { Text("Enter patient full name") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = MediTeal) },
                    trailingIcon = {
                        if (patientName.isNotEmpty()) {
                            IconButton(onClick = { patientName = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear name")
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .testTag("booking_patient_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(patientChoices) { (name, relation) ->
                        val isSelected = patientName.equals(name, ignoreCase = true)
                        FilterChip(
                            selected = isSelected,
                            onClick = {
                                patientName = name
                                patientRelation = relation
                            },
                            label = {
                                Text(
                                    text = "$name ($relation)",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MediTealSoft,
                                selectedLabelColor = MediTealDark
                            ),
                            modifier = Modifier.testTag("booking_patient_chip_${relation.lowercase()}")
                        )
                    }
                }
            }

            // 3. Date & 15-Min Time Slot (Together on Same Page)
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Select Date",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = selectedDate,
                        style = MaterialTheme.typography.labelLarge,
                        color = MediTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(dateOptions) { (dayLabel, fullDate) ->
                        val isSelected = selectedDate == fullDate
                        val shortDate = fullDate.removeSuffix(" 2026")
                        Surface(
                            onClick = { selectedDate = fullDate },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) MediTeal else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                            border = if (isSelected) null else BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .widthIn(min = 84.dp)
                                .testTag("booking_date_${shortDate.replace(" ", "_").lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (isSelected) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = shortDate,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(modifier = Modifier.padding(vertical = 16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Select Time Slot",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "15-minute intervals • ${filteredSlots.size} slots",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("All", "Morning", "Afternoon").forEach { session ->
                        FilterChip(
                            selected = sessionFilter == session,
                            onClick = { sessionFilter = session },
                            label = { Text(session, style = MaterialTheme.typography.labelLarge) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MediTealSoft,
                                selectedLabelColor = MediTealDark
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                filteredSlots.chunked(2).forEach { rowSlots ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            val isSelected = selectedSlot == slot
                            Surface(
                                onClick = { selectedSlot = slot },
                                shape = RoundedCornerShape(12.dp),
                                color = if (isSelected) MediTeal else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(
                                    width = if (isSelected) 2.dp else 1.dp,
                                    color = if (isSelected) MediTeal else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 50.dp)
                                    .testTag("booking_slot_${slot.replace(" ", "_").replace(":", "")}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp)
                                ) {
                                    Text(
                                        text = slot,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                        if (rowSlots.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

// Screen 9: Appointment Confirmation
@Composable
fun AppointmentConfirmationScreen(
    appointment: Appointment,
    patientPhone: String = "",
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    onActionFeedback: (String) -> Unit = {},
    onViewOpdToken: () -> Unit,
    onGoToAppointments: () -> Unit,
    onGoDashboard: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .clip(CircleShape)
                .background(MediSuccessBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.CheckCircle, contentDescription = "Confirmed", tint = MediSuccess, modifier = Modifier.size(48.dp))
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text("Appointment Confirmed!", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            "Your digital OPD token has been issued and saved locally.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(20.dp))

        MediCareCard(modifier = Modifier.fillMaxWidth().widthIn(max = 500.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("OPD Token Number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(appointment.tokenNumber, style = MaterialTheme.typography.headlineMedium, color = MediTeal, fontWeight = FontWeight.Bold)
                }
                StatusPill("Confirmed", MediSuccessBg, MediSuccess)
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
            KeyValueRow("Appointment ID", appointment.id, boldValue = true)
            KeyValueRow("Doctor", appointment.doctorName)
            KeyValueRow("Specialization", appointment.doctorSpecialization)
            KeyValueRow("Patient", "${appointment.patientName} (${appointment.patientRelation})")
            KeyValueRow("Date & Time", "${appointment.date} • ${appointment.timeSlot}")
            KeyValueRow("Room", appointment.roomNumber)
            KeyValueRow("Fee", formatInr(appointment.feeInr), valueColor = MediTeal, boldValue = true)
        }

        Spacer(modifier = Modifier.height(14.dp))
        val confirmAlertMessage = PatientAlertDispatcher.buildTokenAlertMessage(
            patientName = appointment.patientName,
            tokenNumber = appointment.tokenNumber,
            doctorName = appointment.doctorName,
            clinicOrHospital = appointment.roomNumber,
            date = appointment.date,
            timeSlot = appointment.timeSlot,
            estimatedWaitMins = appointment.estimatedWaitMins
        )
        PatientAlertActionRow(
            featureConfig = featureConfig,
            recipientPhone = patientPhone,
            messageText = confirmAlertMessage,
            whatsAppLabel = "WhatsApp Token",
            smsLabel = "SMS Token",
            tagPrefix = "confirm_token",
            onFeedback = onActionFeedback,
            modifier = Modifier.widthIn(max = 500.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))
        Button(
            onClick = onViewOpdToken,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(52.dp).testTag("confirmation_view_token_button")
        ) {
            Icon(Icons.Filled.ConfirmationNumber, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("View Digital OPD Token")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
            onClick = onGoToAppointments,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp)
        ) {
            Text("Go to My Appointments")
        }
        TextButton(onClick = onGoDashboard) {
            Text("Back to Dashboard")
        }
    }
}

// Screen 10: My Appointments (Upcoming / Completed / Cancelled)
@Composable
fun MyAppointmentsScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onBookNew: () -> Unit,
    onViewDetails: (String) -> Unit,
    onOpenToken: (String) -> Unit,
    onReschedule: (String, String, String) -> Unit,
    onCancel: (String) -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var cancelTarget by remember { mutableStateOf<Appointment?>(null) }
    var rescheduleTarget by remember { mutableStateOf<Appointment?>(null) }

    val tabs = listOf(
        "Upcoming" to AppointmentStatus.UPCOMING,
        "Completed" to AppointmentStatus.COMPLETED,
        "Cancelled" to AppointmentStatus.CANCELLED
    )
    val filtered = uiState.appointments.filter { it.status == tabs[selectedTab].second }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "My Appointments",
                subtitle = "${uiState.appointments.size} total visits",
                onMenuClick = onOpenDrawer
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onBookNew,
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Book New") },
                containerColor = MediTeal,
                contentColor = Color.White,
                modifier = Modifier.testTag("appointments_book_fab")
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
                tabs.forEachIndexed { idx, (label, status) ->
                    val count = uiState.appointments.count { it.status == status }
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text("$label ($count)") }
                    )
                }
            }

            if (filtered.isEmpty()) {
                EmptyStateView(
                    title = "No ${tabs[selectedTab].first} Appointments",
                    subtitle = "Book a specialist consultation at MediCare anytime.",
                    icon = Icons.Outlined.EventBusy,
                    actionLabel = "Find a Doctor",
                    onAction = onBookNew
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filtered, key = { it.id }) { apt ->
                        MediCareCard(
                            onClick = { onViewDetails(apt.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DoctorAvatar(apt.doctorIsFemale, apt.doctorName, 54.dp)
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(apt.doctorName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                    Text("${apt.doctorSpecialization} • ${apt.id}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("Patient: ${apt.patientName}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                                }
                                val (bg, fg) = when (apt.status) {
                                    AppointmentStatus.UPCOMING -> MediSuccessBg to MediSuccess
                                    AppointmentStatus.COMPLETED -> MediInfoBg to MediInfo
                                    AppointmentStatus.CANCELLED -> MediDangerBg to MediDanger
                                }
                                StatusPill(apt.status.name.lowercase().replaceFirstChar { it.uppercase() }, bg, fg)
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("${apt.date} • ${apt.timeSlot}", style = MaterialTheme.typography.labelMedium)
                                StatusPill("Token ${apt.tokenNumber}", MediTealSoft, MediTealDark)
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onViewDetails(apt.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                    modifier = Modifier.weight(1f)
                                ) { Text("Details", style = MaterialTheme.typography.labelMedium) }

                                if (apt.status == AppointmentStatus.UPCOMING) {
                                    OutlinedButton(
                                        onClick = { rescheduleTarget = apt },
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Reschedule", style = MaterialTheme.typography.labelMedium) }

                                    Button(
                                        onClick = { cancelTarget = apt },
                                        colors = ButtonDefaults.buttonColors(containerColor = MediDangerBg, contentColor = MediDanger),
                                        shape = RoundedCornerShape(10.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Cancel", style = MaterialTheme.typography.labelMedium) }
                                } else if (apt.status == AppointmentStatus.COMPLETED) {
                                    Button(
                                        onClick = { onOpenToken(apt.id) },
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) { Text("Token Slip") }
                                }
                            }
                        }
                    }
                    item { Spacer(modifier = Modifier.height(72.dp)) }
                }
            }
        }
    }

    cancelTarget?.let { apt ->
        ConfirmActionDialog(
            title = "Cancel Appointment?",
            message = "Are you sure you want to cancel ${apt.id} with ${apt.doctorName} on ${apt.date}?",
            confirmLabel = "Yes, Cancel",
            isDestructive = true,
            onDismiss = { cancelTarget = null },
            onConfirm = {
                onCancel(apt.id)
                cancelTarget = null
            }
        )
    }

    rescheduleTarget?.let { apt ->
        RescheduleAppointmentDialog(
            appointment = apt,
            onDismiss = { rescheduleTarget = null },
            onConfirm = { newDate, newSlot ->
                onReschedule(apt.id, newDate, newSlot)
                rescheduleTarget = null
            }
        )
    }
}

@Composable
private fun RescheduleAppointmentDialog(
    appointment: Appointment,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    val dates = listOf("28 Nov 2026", "29 Nov 2026", "30 Nov 2026", "01 Dec 2026", "02 Dec 2026")
    val slots = DemoSeedData.defaultFifteenMinSlots
    var chosenDate by remember { mutableStateOf(dates.first()) }
    var chosenSlot by remember { mutableStateOf(slots.first()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Reschedule ${appointment.tokenNumber}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Select a new date:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(dates) { d ->
                        FilterChip(selected = chosenDate == d, onClick = { chosenDate = d }, label = { Text(d) })
                    }
                }
                Text("Select a 15-min time slot:", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(slots) { s ->
                        FilterChip(selected = chosenSlot == s, onClick = { chosenSlot = s }, label = { Text(s) })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(chosenDate, chosenSlot) }) { Text("Confirm Reschedule") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}

// Screen 11: Appointment Details
@Composable
fun AppointmentDetailsScreen(
    appointment: Appointment,
    onBack: () -> Unit,
    onViewOpdToken: () -> Unit,
    onViewQueueStatus: () -> Unit,
    onCancelAppointment: () -> Unit
) {
    var showCancelConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { MediCareTopBar(title = "Appointment Details", subtitle = appointment.id, onBack = onBack) }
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
                Row(verticalAlignment = Alignment.CenterVertically) {
                    DoctorAvatar(appointment.doctorIsFemale, appointment.doctorName, 64.dp)
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(appointment.doctorName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(appointment.doctorSpecialization, style = MaterialTheme.typography.bodyMedium, color = MediTeal)
                        Text(appointment.roomNumber, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Visit Information", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Appointment ID", appointment.id, boldValue = true)
                KeyValueRow("OPD Token", appointment.tokenNumber, valueColor = MediTeal, boldValue = true)
                KeyValueRow("Patient", "${appointment.patientName} (${appointment.patientRelation})")
                KeyValueRow("Consultation Type", appointment.consultationType.label)
                KeyValueRow("Date", appointment.date)
                KeyValueRow("Time Slot", appointment.timeSlot)
                KeyValueRow("Status", appointment.status.name)
                KeyValueRow("Reason for Visit", appointment.reason)
                KeyValueRow("Consultation Fee", formatInr(appointment.feeInr), valueColor = MediTeal, boldValue = true)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = onViewOpdToken,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Digital OPD Token") }
                OutlinedButton(
                    onClick = onViewQueueStatus,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(50.dp)
                ) { Text("Queue Status") }
            }

            if (appointment.status == AppointmentStatus.UPCOMING) {
                OutlinedButton(
                    onClick = { showCancelConfirm = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MediDanger),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp)
                ) { Text("Cancel Appointment") }
            }
        }
    }

    if (showCancelConfirm) {
        ConfirmActionDialog(
            title = "Cancel Appointment?",
            message = "Cancel appointment ${appointment.id} with ${appointment.doctorName}?",
            confirmLabel = "Cancel Appointment",
            isDestructive = true,
            onDismiss = { showCancelConfirm = false },
            onConfirm = {
                showCancelConfirm = false
                onCancelAppointment()
                onBack()
            }
        )
    }
}

// Screen 12: Digital OPD Token
@Composable
fun OpdTokenScreen(
    appointment: Appointment,
    patientId: String,
    patientPhone: String = "",
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    onBack: () -> Unit,
    onViewQueueStatus: () -> Unit,
    onActionFeedback: (String) -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Digital OPD Token", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                shape = RoundedCornerShape(24.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MediTeal)
                            .padding(vertical = 22.dp, horizontal = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("MEDICARE HOSPITAL • OPD PASS", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = appointment.tokenNumber,
                                style = MaterialTheme.typography.displaySmall,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusPill(
                                text = "Est. Waiting Time: ${appointment.estimatedWaitMins} mins",
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        DeterministicQrCode(seedText = "${appointment.id}_${appointment.tokenNumber}")
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "Scan at OPD Reception Kiosk",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 14.dp))
                        KeyValueRow("Patient Name", appointment.patientName, boldValue = true)
                        KeyValueRow("Patient ID", patientId)
                        KeyValueRow("Doctor", appointment.doctorName, boldValue = true)
                        KeyValueRow("Department", appointment.doctorDepartment)
                        KeyValueRow("Date & Time", "${appointment.date} • ${appointment.timeSlot}")
                        KeyValueRow("OPD Location", appointment.roomNumber)
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onActionFeedback("OPD Token ${appointment.tokenNumber} saved to Downloads (Demo)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download")
                }
                OutlinedButton(
                    onClick = { onActionFeedback("Sending ${appointment.tokenNumber} to hospital thermal printer (Demo)") },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print Token")
                }
            }

            val tokenShareMsg = PatientAlertDispatcher.buildTokenAlertMessage(
                patientName = appointment.patientName,
                tokenNumber = appointment.tokenNumber,
                doctorName = appointment.doctorName,
                clinicOrHospital = appointment.roomNumber,
                date = appointment.date,
                timeSlot = appointment.timeSlot,
                estimatedWaitMins = appointment.estimatedWaitMins
            )
            PatientAlertActionRow(
                featureConfig = featureConfig,
                recipientPhone = patientPhone,
                messageText = tokenShareMsg,
                whatsAppLabel = "Send on WhatsApp",
                smsLabel = "Send via SMS",
                tagPrefix = "opd_token_pass",
                onFeedback = onActionFeedback,
                modifier = Modifier.widthIn(max = 460.dp)
            )

            Button(
                onClick = onViewQueueStatus,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
                    .height(52.dp)
                    .testTag("opd_view_queue_button")
            ) {
                Icon(Icons.Filled.Groups, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("View Live OPD Queue Status")
            }
        }
    }
}

// Screen 13: OPD Queue Status
@Composable
fun OpdQueueStatusScreen(
    appointment: Appointment,
    patientPhone: String = "",
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    onActionFeedback: (String) -> Unit = {},
    onBack: () -> Unit,
    onRefreshQueue: () -> Unit
) {
    val patientsAhead = (appointment.myTokenNumberInt - appointment.currentServingToken).coerceAtLeast(0)
    val progress = if (patientsAhead == 0) 1f else (1f - (patientsAhead / 8f)).coerceIn(0.2f, 0.95f)

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "OPD Queue Status",
                subtitle = appointment.doctorName,
                onBack = onBack,
                actions = {
                    IconButton(onClick = onRefreshQueue, modifier = Modifier.testTag("queue_refresh_button")) {
                        Icon(Icons.Default.Refresh, contentDescription = "Refresh Queue")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Currently Serving", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "OPD-${appointment.currentServingToken}",
                            style = MaterialTheme.typography.displaySmall,
                            color = MediSuccess,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Your Token", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            appointment.tokenNumber,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MediTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MediTeal,
                    trackColor = MediTealSoft
                )
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        if (patientsAhead == 0) "It's your turn! Proceed to ${appointment.roomNumber}"
                        else "$patientsAhead patient(s) ahead of you",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (patientsAhead == 0) MediSuccess else MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        "~${appointment.estimatedWaitMins} mins",
                        style = MaterialTheme.typography.titleSmall,
                        color = MediTeal
                    )
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Queue Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Doctor", appointment.doctorName)
                KeyValueRow("Department", appointment.doctorDepartment)
                KeyValueRow("Consultation Room", appointment.roomNumber)
                KeyValueRow("Scheduled Slot", "${appointment.date} • ${appointment.timeSlot}")
                KeyValueRow("Queue Feed", "Live Clinic Display Sync")
            }

            val queueShareMsg = PatientAlertDispatcher.buildTokenAlertMessage(
                patientName = appointment.patientName,
                tokenNumber = appointment.tokenNumber,
                doctorName = appointment.doctorName,
                clinicOrHospital = appointment.roomNumber,
                date = appointment.date,
                timeSlot = appointment.timeSlot,
                estimatedWaitMins = appointment.estimatedWaitMins
            )
            PatientAlertActionRow(
                featureConfig = featureConfig,
                recipientPhone = patientPhone,
                messageText = queueShareMsg,
                whatsAppLabel = "WhatsApp Queue Update",
                smsLabel = "SMS Queue Update",
                tagPrefix = "opd_queue_status",
                onFeedback = onActionFeedback
            )

            Button(
                onClick = onRefreshQueue,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Simulate Next Token Advance")
            }
        }
    }
}
