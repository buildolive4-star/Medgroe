package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PatientAlertDispatcher
import com.example.viewmodel.MediCareUiState

// Screen 8: Glossy 3D Single-Page Quick Book Appointment (Matches Reference Image 7)
@Composable
fun AppointmentBookingScreen(
    uiState: MediCareUiState,
    initialDoctorId: String,
    onBack: () -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenProfile: () -> Unit = {},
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
    var expandAllSlots by remember { mutableStateOf(false) }

    val filteredSlots = remember(allSlots, sessionFilter) {
        when (sessionFilter) {
            "Morning" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Morning" }
            "Afternoon" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Afternoon" }
            "Evening" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Evening" }
            else -> allSlots
        }.ifEmpty { allSlots }
    }
    var selectedSlot by remember(selectedDoctor.id) { mutableStateOf(allSlots.first()) }
    LaunchedEffect(filteredSlots) {
        if (selectedSlot !in filteredSlots && filteredSlots.isNotEmpty()) {
            selectedSlot = filteredSlots.first()
        }
    }

    // Auto-detect OPD vs Follow-up from patient's historical visits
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
    val autoConsultationType = if (historicalVisitDate != null) ConsultationType.FOLLOW_UP else ConsultationType.OPD
    val canBook = patientName.trim().isNotEmpty() && !uiState.isLoading
    val displayedSlots = if (expandAllSlots || filteredSlots.size <= 6) filteredSlots else filteredSlots.take(6)

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color.Transparent, Color.White.copy(alpha = 0.92f), Color.White.copy(alpha = 0.98f))
                        )
                    )
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Appointment Summary Glass Card (Image 7)
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFEBFBF3),
                    border = BorderStroke(1.2.dp, PatientEmeraldBright.copy(alpha = 0.35f)),
                    shadowElevation = 6.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(PatientMintChip),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.EventAvailable, null, tint = PatientEmeraldDark, modifier = Modifier.size(22.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Appointment Summary",
                                color = PatientEmeraldDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$selectedDate • $selectedSlot",
                                color = PatientNavy,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${selectedDoctor.name} • ${autoConsultationType.label}",
                                color = PatientNavy.copy(alpha = 0.72f),
                                fontSize = 11.5.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Box(
                            modifier = Modifier
                                .width(1.dp)
                                .height(36.dp)
                                .background(PatientEmerald.copy(alpha = 0.25f))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = formatInr(selectedDoctor.consultationFeeInr),
                                color = PatientEmeraldDark,
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "Consultation Fee",
                                color = PatientNavy.copy(alpha = 0.7f),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Glowing Green Book Appointment Pill Button
                PatientGlossyGreenButton(
                    text = "Book Appointment",
                    leadingIcon = Icons.Filled.EventAvailable,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    enabled = canBook,
                    isLoading = uiState.isLoading,
                    height = 56.dp,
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("booking_next_or_confirm_button")
                )
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Header (Image 7)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    PatientHeaderCircleButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Quick Book Appointment",
                            color = PatientNavy,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Consult with ${selectedDoctor.name}",
                                color = PatientNavy.copy(alpha = 0.72f),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Icon(Icons.Filled.MonitorHeart, null, tint = PatientEmeraldBright, modifier = Modifier.size(16.dp))
                        }
                    }
                }
                PatientNotificationAndAvatar(
                    unreadCount = uiState.unreadNotificationCount.coerceAtLeast(3),
                    onOpenNotifications = onOpenNotifications,
                    onOpenProfile = onOpenProfile
                )
            }

            // 2. Floating 3D Doctor Card with Rating & Auto-Detected Follow-up Badge (Image 7)
            PatientGlassCard3D(
                contentPadding = PaddingValues(14.dp),
                glowColor = PatientCyanGlow.copy(alpha = 0.35f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(modifier = Modifier.size(72.dp)) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .shadow(6.dp, CircleShape, spotColor = PatientCyanGlow.copy(alpha = 0.4f))
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PatientCyanGlow, Color.White)))
                                .padding(2.5.dp)
                        ) {
                            DoctorAvatar(selectedDoctor.isFemale, selectedDoctor.name, 63.dp)
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(22.dp)
                                .clip(CircleShape)
                                .background(PatientEmeraldBright)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = selectedDoctor.name,
                                color = PatientNavy,
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = PatientVerifiedBlue, modifier = Modifier.size(17.dp))
                        }
                        Text(
                            text = "${selectedDoctor.specialization} • ${selectedDoctor.clinicName.ifBlank { selectedDoctor.hospitalName }}",
                            color = PatientNavy.copy(alpha = 0.78f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, null, tint = PatientRoyalBlue, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = selectedDoctor.locality.ifBlank { "MediCare Main Campus" },
                                color = PatientNavy.copy(alpha = 0.75f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PatientSkyTile,
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Icon(Icons.Filled.CalendarMonth, null, tint = PatientRoyalBlue, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = if (historicalVisitDate != null) "Follow-up • Last visit: $historicalVisitDate"
                                    else "First Visit • Auto-detected",
                                    color = PatientRoyalBlue,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .shadow(6.dp, CircleShape, spotColor = PatientCyanGlow)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(PatientCyanGlow, PatientRoyalBlue))),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.MonitorHeart, null, tint = Color.White, modifier = Modifier.size(21.dp))
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color.White,
                            shadowElevation = 4.dp,
                            border = BorderStroke(1.dp, Color(0xFFFDE68A))
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, null, tint = Color(0xFFF59E0B), modifier = Modifier.size(13.dp))
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("${selectedDoctor.rating}", color = PatientNavy, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                }
                                Text("(${selectedDoctor.reviewCount}+)", color = PatientNavy.copy(alpha = 0.65f), fontSize = 9.5.sp)
                            }
                        }
                    }
                }
            }

            // 3. Patient Name Card with Glossy Quick Pills (Image 7)
            PatientGlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Groups, null, tint = PatientNavy, modifier = Modifier.size(21.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Patient Name", color = PatientNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = patientName,
                    onValueChange = { typed ->
                        patientName = typed
                        val match = patientChoices.firstOrNull { it.first.equals(typed.trim(), ignoreCase = true) }
                        patientRelation = match?.second ?: "Guest"
                    },
                    placeholder = { Text("Enter patient full name") },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null, tint = PatientEmerald) },
                    trailingIcon = {
                        if (patientName.isNotEmpty()) {
                            IconButton(onClick = { patientName = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear name", tint = PatientNavy)
                            }
                        }
                    },
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = PatientNavy, fontWeight = FontWeight.Bold),
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF8FAFC),
                        unfocusedContainerColor = Color(0xFFF8FAFC),
                        focusedBorderColor = PatientEmerald,
                        unfocusedBorderColor = Color(0xFFD8E6F8)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 54.dp)
                        .testTag("booking_patient_name_input")
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(patientChoices) { (name, relation) ->
                        val isSelected = patientName.equals(name, ignoreCase = true)
                        val pillShape = RoundedCornerShape(22.dp)
                        Row(
                            modifier = Modifier
                                .shadow(if (isSelected) 6.dp else 2.dp, pillShape, spotColor = PatientEmerald.copy(alpha = 0.35f))
                                .clip(pillShape)
                                .background(
                                    if (isSelected) Brush.horizontalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark))
                                    else Brush.horizontalGradient(listOf(Color.White, Color(0xFFF8FBFF)))
                                )
                                .border(1.dp, if (isSelected) Color.White.copy(alpha = 0.5f) else Color(0xFFD6E4F7), pillShape)
                                .clickable {
                                    patientName = name
                                    patientRelation = relation
                                }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("booking_patient_chip_${relation.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (relation == "Self") Icons.Filled.Person else Icons.Filled.Groups,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PatientNavy,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (relation == "Self") "$name (Self)" else name,
                                color = if (isSelected) Color.White else PatientNavy,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            // 4. Select Date 3D Card (Image 7)
            PatientGlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.CalendarMonth, null, tint = PatientRoyalBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Select Date", color = PatientNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                    }
                    Text(
                        text = "$selectedDate >",
                        color = PatientEmeraldDark,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(dateOptions) { (dayLabel, fullDate) ->
                        val isSelected = selectedDate == fullDate
                        val shortDate = fullDate.removeSuffix(" 2026")
                        val tileShape = RoundedCornerShape(18.dp)
                        Box(
                            modifier = Modifier
                                .padding(top = 6.dp)
                                .testTag("booking_date_${shortDate.replace(" ", "_").lowercase()}")
                        ) {
                            Column(
                                modifier = Modifier
                                    .widthIn(min = 82.dp)
                                    .shadow(
                                        elevation = if (isSelected) 10.dp else 4.dp,
                                        shape = tileShape,
                                        spotColor = if (isSelected) PatientEmerald.copy(alpha = 0.45f) else PatientRoyalBlue.copy(alpha = 0.14f)
                                    )
                                    .clip(tileShape)
                                    .background(
                                        if (isSelected) Brush.verticalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark))
                                        else Brush.verticalGradient(listOf(Color.White, Color(0xFFF3F8FF)))
                                    )
                                    .border(
                                        width = 1.2.dp,
                                        color = if (isSelected) Color.White.copy(alpha = 0.6f) else Color(0xFFD9E7FA),
                                        shape = tileShape
                                    )
                                    .clickable { selectedDate = fullDate }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = dayLabel,
                                    color = if (isSelected) Color.White.copy(alpha = 0.92f) else PatientNavy.copy(alpha = 0.72f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Text(
                                    text = shortDate,
                                    color = if (isSelected) Color.White else PatientNavy,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            if (isSelected) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .offset(x = 4.dp, y = (-6).dp)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(PatientEmeraldBright)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                        }
                    }
                }
            }

            // 5. Select Time Slot 3D Card (15-min intervals till 10:00 PM, 2-Column Pill Grid — Image 7)
            PatientGlassCard3D(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.Schedule, null, tint = PatientNavy, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text("Select Time Slot", color = PatientNavy, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                        Text(
                            text = "15-min intervals (till 10:00 PM) • ${filteredSlots.size} slots",
                            color = PatientNavy.copy(alpha = 0.68f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val sessions = listOf(
                        "All" to "All",
                        "Morning" to "Morning",
                        "Afternoon" to "Afternoon",
                        "Evening" to "Evening (5–10 PM)"
                    )
                    items(sessions) { (key, label) ->
                        val active = sessionFilter == key
                        Surface(
                            onClick = { sessionFilter = key },
                            shape = RoundedCornerShape(16.dp),
                            color = if (active) PatientMintChip else Color(0xFFF3F8FF),
                            border = BorderStroke(1.dp, if (active) PatientEmerald else Color(0xFFD6E4F7))
                        ) {
                            Text(
                                text = label,
                                color = if (active) PatientEmeraldDark else PatientNavy,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))

                displayedSlots.chunked(2).forEach { rowSlots ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        rowSlots.forEach { slot ->
                            val isSelected = selectedSlot == slot
                            val slotShape = RoundedCornerShape(24.dp)
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 46.dp)
                                    .shadow(if (isSelected) 8.dp else 2.dp, slotShape, spotColor = PatientEmerald.copy(alpha = 0.35f))
                                    .clip(slotShape)
                                    .background(
                                        if (isSelected) Brush.horizontalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark))
                                        else Brush.horizontalGradient(listOf(Color.White, Color(0xFFF8FBFF)))
                                    )
                                    .border(1.2.dp, if (isSelected) Color.White.copy(alpha = 0.55f) else Color(0xFFD5E4F7), slotShape)
                                    .clickable { selectedSlot = slot }
                                    .padding(horizontal = 10.dp, vertical = 10.dp)
                                    .testTag("booking_slot_${slot.replace(" ", "_").replace(":", "")}"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = slot,
                                    color = if (isSelected) Color.White else PatientNavy,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (isSelected) {
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .size(18.dp)
                                            .clip(CircleShape)
                                            .background(Color.White),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Check, null, tint = PatientEmeraldDark, modifier = Modifier.size(12.dp))
                                    }
                                }
                            }
                        }
                        if (rowSlots.size == 1) Spacer(modifier = Modifier.weight(1f))
                    }
                }

                if (filteredSlots.size > 6) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { expandAllSlots = !expandAllSlots }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (expandAllSlots) "Show Fewer Slots" else "More Slots (${filteredSlots.size - 6} more till 10 PM)",
                            color = PatientNavy,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = if (expandAllSlots) Icons.Filled.KeyboardArrowUp else Icons.Filled.KeyboardArrowDown,
                            contentDescription = null,
                            tint = PatientNavy,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(6.dp))
        }
    }
}

// Screen 9: Glossy 3D Appointment Confirmation (Matches Reference Image 8)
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
    val context = LocalContext.current
    var bounceStarted by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { bounceStarted = true }
    val checkScale by animateFloatAsState(
        targetValue = if (bounceStarted) 1f else 0.35f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "confirm_check_bounce"
    )

    val confirmAlertMessage = remember(appointment) {
        PatientAlertDispatcher.buildTokenAlertMessage(
            patientName = appointment.patientName,
            tokenNumber = appointment.tokenNumber,
            doctorName = appointment.doctorName,
            clinicOrHospital = appointment.roomNumber,
            date = appointment.date,
            timeSlot = appointment.timeSlot,
            estimatedWaitMins = appointment.estimatedWaitMins
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 520.dp)
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Animated Glowing Green Check + Confetti Burst (Image 8)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    val pieces = listOf(
                        Triple(Offset(cx - 108f, cy - 32f), Color(0xFF2563EB), 24f),
                        Triple(Offset(cx - 78f, cy - 48f), Color(0xFFF97316), -20f),
                        Triple(Offset(cx - 120f, cy + 18f), Color(0xFF22C55E), 35f),
                        Triple(Offset(cx - 88f, cy + 42f), Color(0xFFEAB308), -15f),
                        Triple(Offset(cx + 82f, cy - 42f), Color(0xFF84CC16), 28f),
                        Triple(Offset(cx + 114f, cy - 18f), Color(0xFF2563EB), -30f),
                        Triple(Offset(cx + 96f, cy + 32f), Color(0xFFF97316), 18f),
                        Triple(Offset(cx + 68f, cy + 46f), Color(0xFF38BDF8), -22f)
                    )
                    pieces.forEach { (pos, color, deg) ->
                        rotate(degrees = deg, pivot = pos) {
                            drawRect(color = color, topLeft = pos, size = Size(14f, 8f))
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(92.dp)
                        .scale(checkScale)
                        .clip(CircleShape)
                        .background(PatientEmeraldBright.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(14.dp, CircleShape, spotColor = PatientEmeraldBright)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(listOf(Color(0xFF34D399), PatientEmerald, PatientEmeraldDark)))
                            .border(3.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Check, contentDescription = "Confirmed", tint = Color.White, modifier = Modifier.size(42.dp))
                    }
                }
            }

            Text(
                text = "Appointment Confirmed!",
                color = PatientEmeraldDark,
                fontSize = 26.sp,
                fontWeight = FontWeight.ExtraBold,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Your digital OPD token has been issued\nand saved locally.",
                color = PatientNavy.copy(alpha = 0.78f),
                fontSize = 13.5.sp,
                lineHeight = 18.sp,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))

            // 3D Confirmation Ticket Card with Curved Green Top-Right Ribbon (Image 8)
            val ticketShape = RoundedCornerShape(24.dp)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(14.dp, ticketShape, ambientColor = PatientCyanGlow.copy(alpha = 0.3f), spotColor = PatientRoyalBlue.copy(alpha = 0.22f))
                    .clip(ticketShape)
                    .background(Color.White.copy(alpha = 0.96f))
                    .border(1.4.dp, Color.White, ticketShape)
            ) {
                // Top-right green Confirmed ribbon
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .clip(RoundedCornerShape(bottomStart = 24.dp, topEnd = 24.dp))
                        .background(Brush.horizontalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark)))
                        .padding(horizontal = 16.dp, vertical = 9.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(18.dp)
                                .clip(CircleShape)
                                .background(Color.White),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Check, null, tint = PatientEmeraldDark, modifier = Modifier.size(12.dp))
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Confirmed", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Token Header Row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 6.dp, end = 104.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(PatientSkyTile),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ConfirmationNumber, null, tint = PatientRoyalBlue, modifier = Modifier.size(28.dp))
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text("OPD Token Number", color = PatientNavy.copy(alpha = 0.68f), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = PatientMintChip.copy(alpha = 0.65f)
                            ) {
                                Text(
                                    text = appointment.tokenNumber,
                                    color = PatientNavy,
                                    fontSize = 23.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    // 2-Column Icon Detail Grid (Image 8)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ConfirmationDetailCell(
                            icon = Icons.Filled.Badge,
                            iconTint = PatientEmerald,
                            iconBg = PatientMintTile,
                            label = "Appointment ID",
                            value = appointment.id,
                            modifier = Modifier.weight(1f)
                        )
                        ConfirmationDetailCell(
                            icon = Icons.Filled.Person,
                            iconTint = PatientEmerald,
                            iconBg = PatientMintTile,
                            label = "Patient",
                            value = "${appointment.patientName} (${appointment.patientRelation})",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ConfirmationDetailCell(
                            icon = Icons.Filled.MedicalServices,
                            iconTint = PatientEmeraldDark,
                            iconBg = PatientSkyTile,
                            label = "Doctor",
                            value = appointment.doctorName,
                            modifier = Modifier.weight(1f)
                        )
                        ConfirmationDetailCell(
                            icon = Icons.Filled.CalendarMonth,
                            iconTint = PatientEmeraldDark,
                            iconBg = PatientMintTile,
                            label = "Date & Time",
                            value = "${appointment.date}\n${appointment.timeSlot}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    ConfirmationDetailCell(
                        icon = Icons.Filled.Star,
                        iconTint = Color(0xFFF59E0B),
                        iconBg = Color(0xFFFEF3C7),
                        label = "Specialization",
                        value = appointment.doctorSpecialization,
                        modifier = Modifier.fillMaxWidth()
                    )

                    HorizontalDivider(color = Color(0xFFE2E8F0))

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        ConfirmationDetailCell(
                            icon = Icons.Filled.MeetingRoom,
                            iconTint = PatientRoyalBlue,
                            iconBg = PatientSkyTile,
                            label = "Room",
                            value = appointment.roomNumber,
                            modifier = Modifier.weight(1f)
                        )
                        ConfirmationDetailCell(
                            icon = Icons.Filled.Payments,
                            iconTint = PatientEmeraldDark,
                            iconBg = PatientMintTile,
                            label = "Fee",
                            value = formatInr(appointment.feeInr),
                            valueColor = PatientEmeraldDark,
                            isLargeValue = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Side-by-Side Glossy WhatsApp Token & SMS Token Pills (Image 8)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    onClick = {
                        PatientAlertDispatcher.launchWhatsApp(context, patientPhone, confirmAlertMessage, featureConfig)
                            .onSuccess { onActionFeedback(it) }
                            .onFailure { onActionFeedback(it.message ?: "WhatsApp not installed") }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFD6FBE8),
                    border = BorderStroke(1.2.dp, Color(0xFF6EE7B7)),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_token_whatsapp_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Filled.Chat, null, tint = PatientEmeraldDark, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("WhatsApp Token", color = PatientEmeraldDark, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
                Surface(
                    onClick = {
                        PatientAlertDispatcher.launchSms(context, patientPhone, confirmAlertMessage, featureConfig)
                            .onSuccess { onActionFeedback(it) }
                            .onFailure { onActionFeedback(it.message ?: "No SMS app found") }
                    },
                    shape = RoundedCornerShape(18.dp),
                    color = Color(0xFFE3F2FF),
                    border = BorderStroke(1.2.dp, Color(0xFF93C5FD)),
                    shadowElevation = 5.dp,
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("confirm_token_sms_btn")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 10.dp)
                    ) {
                        Icon(Icons.Filled.Sms, null, tint = PatientRoyalBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("SMS Token", color = PatientRoyalBlue, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Dark-Emerald View Digital OPD Token CTA (Image 8)
            PatientGlossyGreenButton(
                text = "View Digital OPD Token",
                leadingIcon = Icons.Filled.ConfirmationNumber,
                trailingIcon = Icons.Filled.ChevronRight,
                darkStyle = true,
                height = 54.dp,
                onClick = onViewOpdToken,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirmation_view_token_button")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Outlined Go to My Appointments Button
            Surface(
                onClick = onGoToAppointments,
                shape = RoundedCornerShape(24.dp),
                color = Color.White.copy(alpha = 0.92f),
                border = BorderStroke(1.4.dp, PatientEmeraldDark.copy(alpha = 0.6f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Filled.Home, null, tint = PatientEmeraldDark, modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Go to My Appointments", color = PatientNavy, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Soft Pill Back to Dashboard
            Surface(
                onClick = onGoDashboard,
                shape = RoundedCornerShape(22.dp),
                color = Color.White.copy(alpha = 0.8f),
                border = BorderStroke(1.dp, Color.White),
                modifier = Modifier.height(42.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(CircleShape)
                            .background(PatientEmerald)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Back to Dashboard", color = PatientNavy, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Bottom Decorative Wave Footer with Hospital Sticker (Image 8)
        PatientMedicalWaveFooter(showHospitalSticker = true)
    }
}

@Composable
private fun ConfirmationDetailCell(
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: Color = PatientNavy,
    isLargeValue: Boolean = false
) {
    Row(modifier = modifier, verticalAlignment = Alignment.Top) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(iconBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(label, color = PatientNavy.copy(alpha = 0.65f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
            Text(
                text = value,
                color = valueColor,
                fontSize = if (isLargeValue) 19.sp else 13.sp,
                lineHeight = if (isLargeValue) 22.sp else 16.5.sp,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}

// Screen 10: Glossy 3D My Appointments / Visits Screen (Matches Reference Image 6)
@Composable
fun MyAppointmentsScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onBookNew: () -> Unit,
    onViewDetails: (String) -> Unit,
    onOpenToken: (String) -> Unit,
    onReschedule: (String, String, String) -> Unit,
    onCancel: (String) -> Unit,
    onOpenNotifications: () -> Unit = {},
    onOpenProfile: () -> Unit = {}
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var cancelTarget by remember { mutableStateOf<Appointment?>(null) }
    var rescheduleTarget by remember { mutableStateOf<Appointment?>(null) }

    val tabs = listOf(
        Triple("Upcoming", AppointmentStatus.UPCOMING, Triple(Icons.Filled.CalendarMonth, PatientRoyalBlue, PatientSkyTile)),
        Triple("Completed", AppointmentStatus.COMPLETED, Triple(Icons.Filled.CheckCircle, PatientEmerald, PatientMintTile)),
        Triple("Cancelled", AppointmentStatus.CANCELLED, Triple(Icons.Filled.Cancel, Color(0xFFEF4444), PatientRoseTile))
    )
    val filtered = uiState.appointments.filter { it.status == tabs[selectedTab].second }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Transparent),
            contentPadding = PaddingValues(bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Curved Blue-Teal-Green Hero Top Header (Image 6)
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(Color(0xFFC5F0FF), Color(0xFF47C5E8), Color(0xFF0A85B5), Color(0xFF0E9F72))
                            )
                        )
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                if (onOpenDrawer != null) {
                                    PatientHeaderCircleButton(
                                        icon = Icons.Default.Menu,
                                        contentDescription = "Open menu",
                                        onClick = onOpenDrawer
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = PatientNavy, fontWeight = FontWeight.ExtraBold)) {
                                                append("My ")
                                            }
                                            withStyle(SpanStyle(color = PatientEmeraldDark, fontWeight = FontWeight.ExtraBold)) {
                                                append("Appointments")
                                            }
                                        },
                                        fontSize = 21.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Manage your appointments easily",
                                        color = PatientNavy.copy(alpha = 0.8f),
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1
                                    )
                                }
                            }
                            PatientNotificationAndAvatar(
                                unreadCount = uiState.unreadNotificationCount.coerceAtLeast(3),
                                onOpenNotifications = onOpenNotifications,
                                onOpenProfile = onOpenProfile
                            )
                        }

                        // Hero Illustration Row: 3D Calendar-Clock + "Your Health Our Priority" + Neon Heart-EKG
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_calendar_clock_3d),
                                contentDescription = "Appointments Calendar",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(84.dp)
                                    .shadow(10.dp, RoundedCornerShape(22.dp), spotColor = PatientRoyalBlue)
                                    .clip(RoundedCornerShape(22.dp))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), RoundedCornerShape(22.dp))
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Your Health",
                                    color = Color.White,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = "Our Priority",
                                    color = PatientGoldYellow,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(86.dp)
                                        .height(3.dp)
                                        .clip(CircleShape)
                                        .background(PatientGoldYellow)
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .shadow(12.dp, CircleShape, spotColor = PatientCyanGlow)
                                    .clip(CircleShape)
                                    .background(Color(0xFF0A4B8C).copy(alpha = 0.55f))
                                    .border(2.dp, PatientCyanGlow, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.MonitorHeart, null, tint = Color(0xFF7DD3FC), modifier = Modifier.size(32.dp))
                            }
                        }
                    }
                }
            }

            // 2. Three Floating Glossy Stat/Filter Cards (Upcoming / Completed / Cancelled — Image 6)
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    tabs.forEachIndexed { idx, (label, status, visuals) ->
                        val (icon, accent, tintBg) = visuals
                        val count = uiState.appointments.count { it.status == status }
                        val selected = selectedTab == idx
                        val cardShape = RoundedCornerShape(18.dp)
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .shadow(
                                    elevation = if (selected) 10.dp else 5.dp,
                                    shape = cardShape,
                                    spotColor = accent.copy(alpha = 0.3f)
                                )
                                .clip(cardShape)
                                .background(
                                    Brush.verticalGradient(listOf(Color.White, tintBg))
                                )
                                .border(
                                    width = if (selected) 1.6.dp else 1.dp,
                                    color = if (selected) accent else Color.White,
                                    shape = cardShape
                                )
                                .clickable { selectedTab = idx }
                                .padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(accent.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "$count",
                                    color = PatientNavy,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(3.dp))
                            Text(
                                text = label,
                                color = if (selected) accent else PatientNavy.copy(alpha = 0.82f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                            Spacer(modifier = Modifier.height(5.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(0.7f)
                                    .height(3.dp)
                                    .clip(CircleShape)
                                    .background(if (selected) accent else Color.Transparent)
                            )
                        }
                    }
                }
            }

            // 3. Glossy 3D Appointment Cards (Matches Image 6)
            if (filtered.isEmpty()) {
                item {
                    Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                        EmptyStateView(
                            title = "No ${tabs[selectedTab].first} Appointments",
                            subtitle = "Book a specialist consultation at MediCare anytime.",
                            icon = Icons.Outlined.EventBusy,
                            actionLabel = "Find a Doctor",
                            onAction = onBookNew
                        )
                    }
                }
            } else {
                items(filtered, key = { it.id }) { apt ->
                    val (statusBg, statusFg) = when (apt.status) {
                        AppointmentStatus.UPCOMING -> PatientMintChip to PatientEmeraldDark
                        AppointmentStatus.COMPLETED -> PatientSkyTile to PatientRoyalBlue
                        AppointmentStatus.CANCELLED -> PatientRoseTile to Color(0xFFDC2626)
                    }
                    PatientGlassCard3D(
                        onClick = { onViewDetails(apt.id) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        // Top Row: 3 Blue Accent Dots + Status Pill
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                repeat(3) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(PatientRoyalBlue.copy(alpha = 0.65f))
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = statusBg,
                                border = BorderStroke(1.dp, statusFg.copy(alpha = 0.2f))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = when (apt.status) {
                                            AppointmentStatus.UPCOMING -> Icons.Filled.Schedule
                                            AppointmentStatus.COMPLETED -> Icons.Filled.CheckCircle
                                            AppointmentStatus.CANCELLED -> Icons.Filled.Cancel
                                        },
                                        contentDescription = null,
                                        tint = statusFg,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = apt.status.name.lowercase().replaceFirstChar { it.uppercase() },
                                        color = statusFg,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))

                        // Doctor Portrait + Details Column
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.width(84.dp)
                            ) {
                                Box(modifier = Modifier.size(76.dp)) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .shadow(6.dp, RoundedCornerShape(18.dp), spotColor = PatientCyanGlow.copy(alpha = 0.35f))
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(PatientSkyTile)
                                            .border(2.dp, Color.White, RoundedCornerShape(18.dp))
                                    ) {
                                        DoctorAvatar(apt.doctorIsFemale, apt.doctorName, 72.dp)
                                    }
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .size(15.dp)
                                            .clip(CircleShape)
                                            .background(PatientEmeraldBright)
                                            .border(2.dp, Color.White, CircleShape)
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = PatientSkyTile
                                ) {
                                    Text(
                                        text = apt.doctorSpecialization,
                                        color = PatientNavy,
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = apt.doctorName,
                                        color = PatientNavy,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = PatientVerifiedBlue, modifier = Modifier.size(17.dp))
                                }
                                Text(
                                    text = apt.doctorSpecialization,
                                    color = PatientNavy.copy(alpha = 0.72f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Badge, null, tint = PatientNavy, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(apt.id, color = PatientNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Person, null, tint = PatientNavy, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = PatientNavy.copy(alpha = 0.75f), fontWeight = FontWeight.Medium)) {
                                                append("Patient: ")
                                            }
                                            withStyle(SpanStyle(color = PatientEmeraldDark, fontWeight = FontWeight.ExtraBold)) {
                                                append(apt.patientName)
                                            }
                                        },
                                        fontSize = 12.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 4.dp),
                                    color = Color(0xFFE2E8F0)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.CalendarToday, null, tint = PatientNavy, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(apt.date, color = PatientNavy, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Outlined.Schedule, null, tint = PatientNavy, modifier = Modifier.size(13.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(apt.timeSlot, color = PatientNavy, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3 Pastel Glossy Action Pills: Details / Reschedule / Cancel (Image 6)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            PastelAppointmentActionPill(
                                label = "Details",
                                icon = Icons.Filled.Description,
                                bg = PatientSkyTile,
                                border = Color(0xFF93C5FD),
                                fg = PatientRoyalBlue,
                                onClick = { onViewDetails(apt.id) },
                                modifier = Modifier.weight(1f)
                            )
                            if (apt.status == AppointmentStatus.UPCOMING) {
                                PastelAppointmentActionPill(
                                    label = "Reschedule",
                                    icon = Icons.Filled.Sync,
                                    bg = PatientLavenderTile,
                                    border = Color(0xFFD8B4FE),
                                    fg = Color(0xFF5B21B6),
                                    onClick = { rescheduleTarget = apt },
                                    modifier = Modifier.weight(1.15f)
                                )
                                PastelAppointmentActionPill(
                                    label = "Cancel",
                                    icon = Icons.Filled.Cancel,
                                    bg = PatientRoseTile,
                                    border = Color(0xFFFCA5A5),
                                    fg = Color(0xFFDC2626),
                                    onClick = { cancelTarget = apt },
                                    modifier = Modifier.weight(0.95f)
                                )
                            } else {
                                PastelAppointmentActionPill(
                                    label = "Token Slip",
                                    icon = Icons.Filled.ConfirmationNumber,
                                    bg = PatientMintTile,
                                    border = Color(0xFF6EE7B7),
                                    fg = PatientEmeraldDark,
                                    onClick = { onOpenToken(apt.id) },
                                    modifier = Modifier.weight(1.2f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Floating Dark-Emerald "+ Book New Appointment >" Pill CTA above Bottom Bar (Image 6)
        PatientGlossyGreenButton(
            text = "Book New Appointment",
            leadingIcon = Icons.Filled.AddCircle,
            trailingIcon = Icons.Filled.ChevronRight,
            darkStyle = true,
            height = 52.dp,
            onClick = onBookNew,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(horizontal = 28.dp, vertical = 14.dp)
                .fillMaxWidth()
                .testTag("appointments_book_fab")
        )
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
        val matchedDoc = uiState.doctors.find { it.id == apt.doctorId }
        ModifyTimingBottomSheet(
            appointment = apt,
            doctor = matchedDoc,
            onDismiss = { rescheduleTarget = null },
            onConfirm = { newDate, newSlot ->
                onReschedule(apt.id, newDate, newSlot)
                rescheduleTarget = null
            }
        )
    }
}

@Composable
private fun PastelAppointmentActionPill(
    label: String,
    icon: ImageVector,
    bg: Color,
    border: Color,
    fg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = bg,
        border = BorderStroke(1.dp, border),
        shadowElevation = 3.dp,
        modifier = modifier.height(38.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                color = fg,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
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

// Screen 12: Digital OPD Token (Compact + Every Touch Gives Info + Clinic Map + Waiting Period + Modify Timing)
@Composable
fun OpdTokenScreen(
    appointment: Appointment,
    patientId: String,
    doctor: Doctor? = null,
    patientPhone: String = "",
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    onBack: () -> Unit,
    onViewQueueStatus: () -> Unit,
    onModifyTiming: (String, String) -> Unit = { _, _ -> },
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val patientsAhead = (appointment.myTokenNumberInt - appointment.currentServingToken).coerceAtLeast(0)
    val clinicName = doctor?.clinicName?.ifBlank { doctor.hospitalName } ?: appointment.roomNumber
    val locality = doctor?.locality.orEmpty()
    var showModifySheet by remember { mutableStateOf(false) }
    var touchInfoBanner by remember(appointment.tokenNumber, appointment.timeSlot) {
        mutableStateOf<String?>(null)
    }

    Scaffold(
        topBar = { MediCareTopBar(title = "OPD Token Pass", subtitle = appointment.doctorName, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Compact Interactive Token Card (Every touch gives live info)
            Card(
                shape = RoundedCornerShape(20.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp)
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MediTeal)
                            .clickable {
                                touchInfoBanner = "Token ${appointment.tokenNumber}: Now serving OPD-${appointment.currentServingToken} ($patientsAhead ahead). Estimated waiting period ~${appointment.estimatedWaitMins} mins at ${appointment.roomNumber}."
                            }
                            .padding(vertical = 14.dp, horizontal = 16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = "MEDICARE OPD PASS • TAP FOR INFO",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = appointment.tokenNumber,
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            StatusPill(
                                text = if (patientsAhead == 0) "Your Turn Now • ${appointment.roomNumber}"
                                else "Wait ~${appointment.estimatedWaitMins} mins • $patientsAhead ahead • Serving OPD-${appointment.currentServingToken}",
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                        }
                    }

                    if (touchInfoBanner != null) {
                        Surface(
                            color = MediTealSoft,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = touchInfoBanner!!,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MediTealDeep,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier.clickable {
                                touchInfoBanner = "Show this QR at reception kiosk (${appointment.roomNumber}) for instant check-in. Booking ID: ${appointment.id}."
                            }
                        ) {
                            DeterministicQrCode(seedText = "${appointment.id}_${appointment.tokenNumber}", sizeDp = 140.dp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Tap QR or details for check-in info",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    touchInfoBanner = "Scheduled for ${appointment.patientName} with ${appointment.doctorName} (${appointment.doctorDepartment}) on ${appointment.date} at ${appointment.timeSlot}."
                                }
                        ) {
                            KeyValueRow("Patient Name", appointment.patientName, boldValue = true)
                            KeyValueRow("Patient ID", patientId)
                            KeyValueRow("Doctor", appointment.doctorName, boldValue = true)
                            KeyValueRow("Department", appointment.doctorDepartment)
                            KeyValueRow("Date & Time", "${appointment.date} • ${appointment.timeSlot}", boldValue = true)
                            KeyValueRow("OPD Room", appointment.roomNumber)
                            KeyValueRow("Waiting Period", "~${appointment.estimatedWaitMins} mins ($patientsAhead ahead)", valueColor = MediTealDark, boldValue = true)
                        }
                    }
                }
            }

            // Clinic Location Map + Waiting Period Card right on Token Screen
            ClinicLocationAndWaitCard(
                appointment = appointment,
                doctor = doctor,
                onOpenMap = {
                    openClinicDirectionsInMaps(
                        context = context,
                        clinicName = clinicName,
                        locality = locality,
                        latitude = doctor?.latitude ?: 0.0,
                        longitude = doctor?.longitude ?: 0.0,
                        onFeedback = onActionFeedback
                    )
                },
                modifier = Modifier.widthIn(max = 460.dp)
            )

            // Modify Timing (Adjusts Queue on the Fly) & Live Queue
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { showModifySheet = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("opd_token_modify_timing_btn")
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Modify Time", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                Button(
                    onClick = onViewQueueStatus,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("opd_view_queue_button")
                ) {
                    Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Live Queue", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 460.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onActionFeedback("OPD Token ${appointment.tokenNumber} saved to Downloads") },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Download, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = { onActionFeedback("Sending ${appointment.tokenNumber} to OPD printer") },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Outlined.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Print Token", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }

            val tokenShareMsg = PatientAlertDispatcher.buildTokenAlertMessage(
                patientName = appointment.patientName,
                tokenNumber = appointment.tokenNumber,
                doctorName = appointment.doctorName,
                clinicOrHospital = clinicName,
                date = appointment.date,
                timeSlot = appointment.timeSlot,
                estimatedWaitMins = appointment.estimatedWaitMins
            )
            PatientAlertActionRow(
                featureConfig = featureConfig,
                recipientPhone = patientPhone,
                messageText = tokenShareMsg,
                whatsAppLabel = "WhatsApp",
                smsLabel = "SMS Token",
                tagPrefix = "opd_token_pass",
                onFeedback = onActionFeedback,
                modifier = Modifier.widthIn(max = 460.dp)
            )
        }
    }

    if (showModifySheet) {
        ModifyTimingBottomSheet(
            appointment = appointment,
            doctor = doctor,
            onDismiss = { showModifySheet = false },
            onConfirm = { newDate, newSlot ->
                showModifySheet = false
                onModifyTiming(newDate, newSlot)
            }
        )
    }
}

// Screen 13: OPD Queue Status (Clean Live Status + Clinic Map + Modify Timing — NO "Simulate Next" Button)
@Composable
fun OpdQueueStatusScreen(
    appointment: Appointment,
    doctor: Doctor? = null,
    patientPhone: String = "",
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    onActionFeedback: (String) -> Unit = {},
    onBack: () -> Unit,
    onRefreshQueue: () -> Unit,
    onModifyTiming: (String, String) -> Unit = { _, _ -> }
) {
    val context = LocalContext.current
    val patientsAhead = (appointment.myTokenNumberInt - appointment.currentServingToken).coerceAtLeast(0)
    val progress = if (patientsAhead == 0) 1f else (1f - (patientsAhead / 8f)).coerceIn(0.2f, 0.95f)
    val clinicName = doctor?.clinicName?.ifBlank { doctor.hospitalName } ?: appointment.roomNumber
    val locality = doctor?.locality.orEmpty()
    var showModifySheet by remember { mutableStateOf(false) }
    var queueInfoNote by remember(appointment.tokenNumber, appointment.currentServingToken) {
        mutableStateOf<String?>(null)
    }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        queueInfoNote = "Currently consulting OPD-${appointment.currentServingToken} inside ${appointment.roomNumber}. Your token ${appointment.tokenNumber} has $patientsAhead ahead (~${appointment.estimatedWaitMins} mins wait)."
                    }
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Currently Serving", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "OPD-${appointment.currentServingToken}",
                            style = MaterialTheme.typography.headlineLarge,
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
                Spacer(modifier = Modifier.height(12.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(50)),
                    color = MediTeal,
                    trackColor = MediTealSoft
                )
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        if (patientsAhead == 0) "It's your turn! Proceed to ${appointment.roomNumber}"
                        else "$patientsAhead patient(s) ahead of you",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (patientsAhead == 0) MediSuccess else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "~${appointment.estimatedWaitMins} mins",
                        style = MaterialTheme.typography.titleSmall,
                        color = MediTeal,
                        fontWeight = FontWeight.Bold
                    )
                }
                if (queueInfoNote != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(color = MediTealSoft, shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = queueInfoNote!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MediTealDeep,
                            modifier = Modifier.padding(10.dp)
                        )
                    }
                }
            }

            // Clinic Location Map & Waiting Period Card
            ClinicLocationAndWaitCard(
                appointment = appointment,
                doctor = doctor,
                onOpenMap = {
                    openClinicDirectionsInMaps(
                        context = context,
                        clinicName = clinicName,
                        locality = locality,
                        latitude = doctor?.latitude ?: 0.0,
                        longitude = doctor?.longitude ?: 0.0,
                        onFeedback = onActionFeedback
                    )
                }
            )

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Queue Details", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Doctor", appointment.doctorName, boldValue = true)
                KeyValueRow("Department", appointment.doctorDepartment)
                KeyValueRow("Clinic / Hospital", clinicName)
                KeyValueRow("Consultation Room", appointment.roomNumber)
                KeyValueRow("Scheduled Slot", "${appointment.date} • ${appointment.timeSlot}", boldValue = true)
                KeyValueRow("Waiting Period", "~${appointment.estimatedWaitMins} mins", valueColor = MediTealDark, boldValue = true)
                KeyValueRow("Queue Feed", "Live Clinic Display Sync")
            }

            // Modify Timing (On-the-fly queue adjustment) + Refresh Live Status (NO "Simulate Next Token Advance")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = { showModifySheet = true },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("queue_modify_timing_btn")
                ) {
                    Icon(Icons.Filled.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Modify Timing", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = onRefreshQueue,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 50.dp)
                        .testTag("queue_sync_status_btn")
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Refresh Status", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }

            val queueShareMsg = PatientAlertDispatcher.buildTokenAlertMessage(
                patientName = appointment.patientName,
                tokenNumber = appointment.tokenNumber,
                doctorName = appointment.doctorName,
                clinicOrHospital = clinicName,
                date = appointment.date,
                timeSlot = appointment.timeSlot,
                estimatedWaitMins = appointment.estimatedWaitMins
            )
            PatientAlertActionRow(
                featureConfig = featureConfig,
                recipientPhone = patientPhone,
                messageText = queueShareMsg,
                whatsAppLabel = "WhatsApp Queue",
                smsLabel = "SMS Queue",
                tagPrefix = "opd_queue_status",
                onFeedback = onActionFeedback
            )
        }
    }

    if (showModifySheet) {
        ModifyTimingBottomSheet(
            appointment = appointment,
            doctor = doctor,
            onDismiss = { showModifySheet = false },
            onConfirm = { newDate, newSlot ->
                showModifySheet = false
                onModifyTiming(newDate, newSlot)
            }
        )
    }
}
