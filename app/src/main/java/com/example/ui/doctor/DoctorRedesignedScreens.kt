package com.example.ui.doctor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.components.AdminBroadcastBanner
import com.example.ui.components.DoctorAvatar
import com.example.ui.theme.*
import com.example.util.SmartSearchEngine
import com.example.viewmodel.HmsSuiteUiState

/**
 * Doctor Default Home / Live OPD Queue Screen
 * Faithfully merges User Reference Images 1 & 2 on top of Image 3 glossy hospital background!
 */
@Composable
fun DoctorOpdQueueScreen(
    uiState: HmsSuiteUiState,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onCallPatient: (String) -> Unit,
    onStartConsult: (String) -> Unit,
    onSkipPatient: (String) -> Unit,
    onMarkCompleted: (String) -> Unit,
    onOpenPrescription: () -> Unit = {},
    onOpenPrescriptionFor: (DoctorOpdItem) -> Unit = { onOpenPrescription() },
    onOpenHistory: (String) -> Unit = {},
    onUpdateFollowUpDate: (String, String) -> Unit = { _, _ -> },
    onAddWalkInPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String,
        lastTemp: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onNavigate: (String) -> Unit = {},
    onStartNextConsultation: () -> Unit = {},
    onToast: (String) -> Unit = {}
) {
    val doc = uiState.doctorProfile
    val today = uiState.opdQueue.filter { it.isToday }.ifEmpty { uiState.opdQueue }
    val waitingCount = today.count { it.status == QueueStatus.WAITING || it.status == QueueStatus.CALLED }
    val completedCount = today.count { it.status == QueueStatus.COMPLETED }
    val currentToken = today.firstOrNull { it.status == QueueStatus.IN_CONSULTATION } ?: today.firstOrNull()
    val nextWaiting = today.firstOrNull { it.status == QueueStatus.WAITING }
    val pendingLabs = uiState.labOrders.count { !it.reviewed }
    val criticalIpd = uiState.ipdCases.count { it.condition == PatientCondition.CRITICAL }

    var inspectedPatient by remember { mutableStateOf<DoctorOpdItem?>(null) }
    var showAddPatientSheet by remember { mutableStateOf(false) }
    var doctorSearchQuery by remember { mutableStateOf("") }
    var showDoctorSuggestions by remember { mutableStateOf(false) }

    val filteredQueue = remember(today, doctorSearchQuery) {
        val q = doctorSearchQuery.trim()
        if (q.isBlank()) today else today.filter {
            it.patientName.contains(q, ignoreCase = true) ||
                it.tokenNumber.contains(q, ignoreCase = true) ||
                it.reason.contains(q, ignoreCase = true)
        }
    }
    val doctorMedSuggestions = remember(doctorSearchQuery) {
        SmartSearchEngine.buildMedicineSuggestions(doctorSearchQuery, maxResults = 4)
    }

    val pulseAnim = rememberInfiniteTransition(label = "doc_home_pulse")
    val liveDotAlpha by pulseAnim.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "doc_home_dot"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Curved Glossy Hero Header (Image 1 + Image 2 Executive Clinical Suite)
        item {
            Doctor3DCurvedHero(showEcg = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Top Row: Hamburger + Doctor Avatar/Shield + Name + Bell + Home/Portal
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenDrawer != null) {
                            Doctor3DCircularIconButton(
                                icon = Icons.Filled.Menu,
                                contentDescription = "Open Doctor Drawer",
                                onClick = onOpenDrawer,
                                modifier = Modifier.testTag("doctor_queue_menu_btn")
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .shadow(10.dp, CircleShape, spotColor = DocCyanBright)
                                .clip(CircleShape)
                                .border(2.dp, DocCyanBright, CircleShape)
                        ) {
                            DoctorAvatar(isFemale = false, contentDescription = doc.fullName, size = 50.dp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "EXECUTIVE CLINICAL SUITE",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = DocMintNeon,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = doc.fullName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f, fill = false)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Filled.Verified,
                                    contentDescription = "Verified",
                                    tint = DocCyanBright,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "${doc.department} • ${doc.registrationNumber}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Doctor3DCircularIconButton(
                            icon = Icons.Filled.Notifications,
                            contentDescription = "Notifications",
                            showRedDot = uiState.notifications.any { !it.isRead },
                            onClick = { onNavigate(DoctorRoutes.NOTIFICATIONS) }
                        )
                        if (showSwitchPortal) {
                            Doctor3DCircularIconButton(
                                icon = Icons.Filled.Home,
                                contentDescription = "Switch Hospital Portal",
                                onClick = onSwitchPortal,
                                modifier = Modifier.testTag("doctor_queue_switch_portal_btn")
                            )
                        }
                    }

                    // Live OPD Status + Sync Active Row (Image 2)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x55042B5E),
                            border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.55f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(DocMintNeon.copy(alpha = liveDotAlpha))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "OPD LIVE • ${doc.shiftStatus}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DocCyanBright.copy(alpha = 0.22f),
                            border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Sync Active (${today.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                                Icon(
                                    Icons.Filled.Sync,
                                    contentDescription = null,
                                    tint = DocMintNeon,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    // NOW SERVING • LIVE QUEUE Glowing Glass Spotlight Card (Exact Image 2!)
                    Surface(
                        onClick = { if (currentToken != null) inspectedPatient = currentToken },
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0x55064E63),
                        border = BorderStroke(1.3.dp, DocCyanBright.copy(alpha = 0.72f)),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("doctor_now_serving_spotlight")
                    ) {
                        Column(
                            modifier = Modifier
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(
                                            Color(0x990A7E8C),
                                            Color(0xAA074B6E)
                                        )
                                    )
                                )
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.MonitorHeart,
                                        contentDescription = null,
                                        tint = DocMintNeon,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = "NOW SERVING • LIVE QUEUE",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DocMintNeon,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                DoctorGlossyStatusPill(
                                    text = "$waitingCount Waiting",
                                    bgColor = Color(0xFFEAB308),
                                    borderColor = Color(0xFFFEF08A),
                                    textColor = Color.White,
                                    icon = Icons.Filled.Schedule
                                )
                            }

                            Text(
                                text = if (currentToken != null) "${currentToken.tokenNumber} – ${currentToken.patientName}" else "Queue Ready",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Text(
                                text = "Next up: ${nextWaiting?.let { "${it.tokenNumber} (${it.patientName})" } ?: "All Clear"} • Done today: $completedCount",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                DoctorGlossyPillButton(
                                    text = "Call Next",
                                    icon = Icons.Filled.PlayArrow,
                                    gradient = listOf(Color(0xFF5EEAD4), Color(0xFF22D3EE)),
                                    textColor = DocHeroDeep,
                                    borderColor = Color.White,
                                    onClick = {
                                        if (nextWaiting != null) {
                                            onCallPatient(nextWaiting.appointmentId)
                                            onStartNextConsultation()
                                        } else {
                                            onToast("No waiting patients left in queue")
                                        }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("doctor_call_next_btn")
                                )
                                DoctorGlossyPillButton(
                                    text = "Queue Board",
                                    icon = Icons.Filled.ListAlt,
                                    gradient = listOf(Color(0x55042B5E), Color(0x77085078)),
                                    textColor = Color.White,
                                    borderColor = DocCyanBright.copy(alpha = 0.8f),
                                    onClick = { onNavigate(DoctorRoutes.APPOINTMENTS) },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        }

        // Optional Live Admin Broadcast Banner
        if (uiState.featureConfig.hospitalNoticeBanner.isNotBlank()) {
            item {
                AdminBroadcastBanner(
                    noticeText = uiState.featureConfig.hospitalNoticeBanner,
                    modifier = Modifier.padding(horizontal = 14.dp)
                )
            }
        }

        // 2. 2×2 Glossy 3D KPI Metric Cards (Exact Image 2!)
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DoctorKpi3DCard(
                        title = "Today's OPD",
                        value = "${today.size}",
                        subtitle = "$waitingCount waiting • $completedCount done",
                        valueColor = DocHeroTeal,
                        badgeBg = Color(0xFFCFFAFE),
                        badgeTint = DocHeroTeal,
                        icon = Icons.Filled.Groups,
                        onClick = { onNavigate(DoctorRoutes.APPOINTMENTS) },
                        modifier = Modifier.weight(1f)
                    )
                    DoctorKpi3DCard(
                        title = "IPD Inpatients",
                        value = "${uiState.ipdCases.size}",
                        subtitle = "$criticalIpd critical watch",
                        valueColor = Color(0xFFDC2626),
                        badgeBg = Color(0xFFFEE2E2),
                        badgeTint = Color(0xFFDC2626),
                        icon = Icons.Filled.LocalHospital,
                        onClick = { onNavigate(DoctorRoutes.DOCTOR_ROUNDS) },
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DoctorKpi3DCard(
                        title = "Pending Labs",
                        value = "$pendingLabs",
                        subtitle = "Awaiting sign-off",
                        valueColor = Color(0xFFD97706),
                        badgeBg = Color(0xFFFEF3C7),
                        badgeTint = Color(0xFFD97706),
                        icon = Icons.Filled.Science,
                        onClick = { onNavigate(DoctorRoutes.LAB_REVIEW) },
                        modifier = Modifier.weight(1f)
                    )
                    DoctorKpi3DCard(
                        title = "E-Prescriptions",
                        value = "${uiState.doctorPrescriptions.size}",
                        subtitle = "Digital prescriptions",
                        valueColor = DocBlueLink,
                        badgeBg = Color(0xFFDBEAFE),
                        badgeTint = DocBlueLink,
                        icon = Icons.Filled.EditNote,
                        onClick = { onNavigate(DoctorRoutes.E_PRESCRIPTION) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 3. Live OPD Queue Section Header + Search Patient / Medicine Suggestions Bar
        item {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                tintColors = listOf(Color(0xF4FFFFFF), Color(0xE8E0F7FF)),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_checkup,
                        contentDescription = "Live OPD Checkup",
                        size = 48.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Live OPD Queue",
                            style = MaterialTheme.typography.titleMedium,
                            color = DocNavyInk,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Tap patient for details, prescription & history",
                            style = MaterialTheme.typography.labelSmall,
                            color = DocSlateText,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    DoctorGlossyPillButton(
                        text = "Add",
                        icon = Icons.Filled.PersonAdd,
                        gradient = listOf(Color(0xFFD1FAE5), Color(0xFFA7F3D0)),
                        textColor = Color(0xFF065F46),
                        borderColor = Color(0xFF34D399),
                        height = 38.dp,
                        onClick = { showAddPatientSheet = true },
                        modifier = Modifier.testTag("doctor_queue_add_patient_top_btn")
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = doctorSearchQuery,
                    onValueChange = {
                        doctorSearchQuery = it
                        showDoctorSuggestions = true
                    },
                    placeholder = {
                        Text(
                            text = "Search patient, token or medicine...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search queue and medicines", tint = DocHeroMid, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (doctorSearchQuery.isNotEmpty() || showDoctorSuggestions) {
                            IconButton(onClick = {
                                doctorSearchQuery = ""
                                showDoctorSuggestions = false
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "Clear search", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White.copy(alpha = 0.92f),
                        focusedBorderColor = DocHeroMid,
                        unfocusedBorderColor = Color(0xFFBAE6FD)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) showDoctorSuggestions = true }
                        .testTag("doctor_opd_search_input")
                )

                AnimatedVisibility(visible = showDoctorSuggestions) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.96f))
                            .border(1.dp, Color(0xFFBAE6FD), RoundedCornerShape(14.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Quick Suggestions (Patients & Medicines)",
                                style = MaterialTheme.typography.labelSmall,
                                color = DocHeroDeep,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(
                                onClick = { showDoctorSuggestions = false },
                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                            ) {
                                Text("Close", fontSize = 11.sp, maxLines = 1, softWrap = false)
                            }
                        }
                        filteredQueue.take(3).forEach { pat ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable {
                                        showDoctorSuggestions = false
                                        inspectedPatient = pat
                                    }
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = DocEmeraldBtnStart, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${pat.tokenNumber} • ${pat.patientName}", style = MaterialTheme.typography.labelMedium, color = DocNavyInk, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(pat.reason, style = MaterialTheme.typography.labelSmall, color = DocSlateText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("Patient", fontSize = 10.sp, color = DocEmeraldBtnStart, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                            }
                        }
                        if (doctorMedSuggestions.isNotEmpty()) {
                            HorizontalDivider(color = Color(0xFFE2E8F0))
                            doctorMedSuggestions.forEach { med ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            showDoctorSuggestions = false
                                            onToast("${med.name}: ${med.defaultDosage} (${med.timingNote}) • ${med.defaultDuration}")
                                            onOpenPrescription()
                                        }
                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Medication, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(med.name, style = MaterialTheme.typography.labelMedium, color = DocNavyInk, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${med.commonUse} • ${med.defaultDosage} • ${med.defaultDuration}", style = MaterialTheme.typography.labelSmall, color = DocSlateText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Text("Medicine", fontSize = 10.sp, color = Color(0xFF7C3AED), fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }
        }

        // 4. Image-1 Glossy 3D Patient Queue Cards
        items(filteredQueue, key = { it.appointmentId }) { q ->
            DoctorImage1QueueCard(
                q = q,
                onClick = { inspectedPatient = q },
                onOpenEmr = { onStartConsult(q.appointmentId) },
                onOpenDetails = { inspectedPatient = q },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
                    .testTag("queue_patient_card_${q.appointmentId}")
            )
        }
    }

    inspectedPatient?.let { patient ->
        val latestPatient = uiState.opdQueue.find { it.appointmentId == patient.appointmentId } ?: patient
        PatientQueueFullDetailsSheet(
            patient = latestPatient,
            doctorName = uiState.doctorProfile.fullName,
            pastConsultations = uiState.consultations.filter {
                it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true)
            },
            pastPrescriptions = uiState.doctorPrescriptions.filter {
                it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true)
            },
            patientLabs = uiState.labOrders.filter {
                it.patientId == latestPatient.patientId || it.patientName.equals(latestPatient.patientName, ignoreCase = true)
            },
            onDismiss = { inspectedPatient = null },
            onCallPatient = { onCallPatient(latestPatient.appointmentId) },
            onStartConsult = { onStartConsult(latestPatient.appointmentId) },
            onOpenPrescription = { onOpenPrescriptionFor(latestPatient) },
            onOpenHistory = { onOpenHistory(latestPatient.patientName) },
            onUpdateFollowUpDate = { newDate ->
                onUpdateFollowUpDate(latestPatient.appointmentId, newDate)
                inspectedPatient = latestPatient.copy(followUpDate = newDate)
            },
            onMarkCompleted = { onMarkCompleted(latestPatient.appointmentId) },
            onToast = onToast
        )
    }

    if (showAddPatientSheet) {
        AddWalkInPatientSheet(
            onDismiss = { showAddPatientSheet = false },
            onAddPatient = { name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp ->
                onAddWalkInPatient(name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp)
                showAddPatientSheet = false
            }
        )
    }
}

@Composable
private fun DoctorKpi3DCard(
    title: String,
    value: String,
    subtitle: String,
    valueColor: Color,
    badgeBg: Color,
    badgeTint: Color,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Doctor3DGlassCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(13.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelMedium,
                    color = DocNavyInk,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium,
                    color = valueColor,
                    fontWeight = FontWeight.ExtraBold
                )
            }
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .shadow(4.dp, CircleShape, spotColor = badgeTint.copy(alpha = 0.35f))
                    .clip(CircleShape)
                    .background(badgeBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = badgeTint, modifier = Modifier.size(21.dp))
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = DocSlateText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = DocSlateText,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun DoctorImage1QueueCard(
    q: DoctorOpdItem,
    onClick: () -> Unit,
    onOpenEmr: () -> Unit,
    onOpenDetails: () -> Unit,
    modifier: Modifier = Modifier
) {
    val hasAllergy = q.allergies.isNotBlank() && !q.allergies.equals("None", ignoreCase = true)
    val tokenDigits = q.tokenNumber.substringAfter("-", q.tokenNumber)
    val (statusLabel, statusBg, statusBorder, statusText, statusIcon) = when (q.status) {
        QueueStatus.IN_CONSULTATION -> Tuple5("In Consultation", DocMintPillBg, DocMintPillBorder, DocMintInk, Icons.Filled.ChatBubble)
        QueueStatus.CALLED -> Tuple5("Called", Color(0xFFDBEAFE), Color(0xFF3B82F6), DocRoyalBtnStart, Icons.Filled.Campaign)
        QueueStatus.COMPLETED -> Tuple5("Completed", Color(0xFFD1FAE5), Color(0xFF10B981), DocMintInk, Icons.Filled.CheckCircle)
        QueueStatus.SKIPPED -> Tuple5("Skipped", DocRosePillBg, DocRosePillBorder, DocRoseInk, Icons.Filled.SkipNext)
        else -> Tuple5("Waiting", DocAmberPillBg, DocAmberPillBorder, DocAmberInk, Icons.Filled.Schedule)
    }

    Doctor3DGlassCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.Top
        ) {
            // Left Cyan-Mint Rounded Token Column (Exact Image 1!)
            Column(
                modifier = Modifier
                    .width(74.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(
                        Brush.verticalGradient(listOf(Color(0xFFCFFAFE), Color(0xFFE0F7FA)))
                    )
                    .border(1.dp, Color(0xFF7DD3FC), RoundedCornerShape(16.dp))
                    .padding(vertical = 8.dp, horizontal = 5.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "OPD",
                    style = MaterialTheme.typography.labelMedium,
                    color = DocHeroDeep,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = tokenDigits,
                    style = MaterialTheme.typography.titleLarge,
                    color = DocNavyInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(6.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(50))
                        .background(
                            Brush.horizontalGradient(
                                if (q.status == QueueStatus.IN_CONSULTATION) listOf(DocEmeraldBtnStart, DocHeroTeal)
                                else listOf(DocHeroMid, DocRoyalBtnStart)
                            )
                        )
                        .padding(horizontal = 4.dp, vertical = 3.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = q.patientName.split(" ").firstOrNull() ?: q.patientName,
                        style = MaterialTheme.typography.labelSmall,
                        fontSize = 9.sp,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Right Details Column
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${q.tokenNumber} • ${q.patientName}",
                        style = MaterialTheme.typography.titleSmall,
                        color = DocNavyInk,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    DoctorGlossyStatusPill(
                        text = statusLabel,
                        bgColor = statusBg,
                        borderColor = statusBorder,
                        textColor = statusText,
                        icon = statusIcon
                    )
                }

                Text(
                    text = "${q.age}y ${q.gender} • ${q.bloodGroup} • ${q.timeSlot}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DocSlateText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "BP ${q.lastBp} • SpO2 ${q.lastSpo2} • ${q.date}",
                    style = MaterialTheme.typography.labelSmall,
                    color = DocHeroMid,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasAllergy) {
                        DoctorGlossyStatusPill(
                            text = "Allergy: ${q.allergies}",
                            bgColor = DocRosePillBg,
                            borderColor = DocRosePillBorder.copy(alpha = 0.55f),
                            textColor = DocRoseInk,
                            icon = Icons.Filled.Error,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                    }
                    DoctorGlossyStatusPill(
                        text = "Follow-up: ${q.followUpDate.ifBlank { "Set" }}",
                        bgColor = DocMintPillBg,
                        borderColor = DocMintPillBorder.copy(alpha = 0.5f),
                        textColor = DocMintInk,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Bottom Two Glossy Buttons: [Open EMR] + [Patient Details] (Exact Image 1!)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            DoctorGlossyPillButton(
                text = "Open EMR",
                icon = Icons.Filled.AssignmentInd,
                gradient = listOf(DocDarkEmrBtn, DocDarkEmrBtnEnd),
                textColor = Color.White,
                height = 40.dp,
                onClick = onOpenEmr,
                modifier = Modifier.weight(1f)
            )
            DoctorGlossyPillButton(
                text = "Patient Details",
                icon = Icons.Filled.Person,
                gradient = listOf(Color(0xFFFFFFFF), Color(0xFFEAF6FF)),
                textColor = DocNavyInk,
                borderColor = Color(0xFF93C5FD),
                height = 40.dp,
                onClick = onOpenDetails,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = DocNavyInk,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

private data class Tuple5<A, B, C, D, E>(val a: A, val b: B, val c: C, val d: D, val e: E)

/**
 * Doctor Command Center Screen (Exact Match to User Reference Images 5 & 7!)
 * Features Executive Doctor Hero, Live OPD Queue + Patient & Diagnosis preview,
 * Prescribed Medicines with Medicine Pack 3D Sticker, Summary Tiles, and 2x3 Clinical Workstation!
 */
@Composable
fun DoctorDashboardScreen(
    uiState: HmsSuiteUiState,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onNavigate: (String) -> Unit,
    onStartNextConsultation: () -> Unit,
    onStartConsultationFor: (String) -> Unit,
    onOpenAppointmentDetails: (String) -> Unit,
    onOpenIpdPatient: (String) -> Unit,
    onCallPatient: (String) -> Unit = {},
    onMarkCompleted: (String) -> Unit = {},
    onAddWalkInPatient: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String,
        lastBp: String,
        lastTemp: String
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _ -> },
    onOpenHistoryFor: (String) -> Unit = { onNavigate(DoctorRoutes.PATIENT_HISTORY) },
    onOpenPrescriptionFor: (DoctorOpdItem) -> Unit = { onNavigate(DoctorRoutes.E_PRESCRIPTION) },
    onUpdateFollowUpDate: (String, String) -> Unit = { _, _ -> },
    onToast: (String) -> Unit = {}
) {
    val doc = uiState.doctorProfile
    val todayOpd = uiState.opdQueue.filter { it.isToday }.ifEmpty { uiState.opdQueue }
    var activePatientId by remember(todayOpd.size) { mutableStateOf(todayOpd.firstOrNull()?.appointmentId ?: "") }
    val activePatient = todayOpd.find { it.appointmentId == activePatientId } ?: todayOpd.firstOrNull()
    val latestRx = uiState.doctorPrescriptions.firstOrNull()
    val patientConsults = activePatient?.let { p ->
        uiState.consultations.filter { it.patientName.equals(p.patientName, ignoreCase = true) }
    } ?: emptyList()
    val patientRxs = activePatient?.let { p ->
        uiState.doctorPrescriptions.filter { it.patientName.equals(p.patientName, ignoreCase = true) }
    } ?: emptyList()
    val patientLabs = activePatient?.let { p ->
        uiState.labOrders.filter { it.patientName.equals(p.patientName, ignoreCase = true) }
    } ?: emptyList()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Curved Doctor Command Hero (Exact Image 5 / Image 7 + Health Care 3D Sticker)
        item {
            Doctor3DCurvedHero(showEcg = true) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (onOpenDrawer != null) {
                            Doctor3DCircularIconButton(
                                icon = Icons.Filled.Menu,
                                contentDescription = "Open Doctor Menu",
                                onClick = onOpenDrawer
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(54.dp)
                                .shadow(10.dp, CircleShape, spotColor = DocCyanBright)
                                .clip(CircleShape)
                                .border(2.dp, DocCyanBright, CircleShape)
                        ) {
                            DoctorAvatar(isFemale = false, contentDescription = doc.fullName, size = 54.dp)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = doc.fullName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${doc.department} • ${doc.registrationNumber}",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Better Care... Healthier Tomorrow...",
                                style = MaterialTheme.typography.labelSmall,
                                fontStyle = FontStyle.Italic,
                                color = DocMintNeon,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Doctor3DSticker(
                            resId = R.drawable.sticker_doc_healthcare,
                            contentDescription = "Health Care Emblem",
                            size = 56.dp
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0x66042B5E),
                            border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.6f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(DocMintNeon)
                                )
                                Text(
                                    text = "OPD LIVE  |  Morning OPD",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DocHeroTeal.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.7f)),
                            onClick = { onNavigate(DoctorRoutes.CHAT) }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Sync Active (${uiState.opdQueue.size + uiState.ipdCases.size})",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Icon(Icons.Filled.Sync, contentDescription = null, tint = DocMintNeon, modifier = Modifier.size(14.dp))
                            }
                        }
                    }
                }
            }
        }

        // 2. OPD Queue Overview Card (Image 5 & 7)
        item {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DocHeroDeep, DocHeroMid)))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Text("OPD Queue", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Surface(
                        onClick = { onNavigate(DoctorRoutes.OPD_QUEUE) },
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text("View All", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    todayOpd.take(3).forEach { q ->
                        val isSelected = q.appointmentId == activePatient?.appointmentId
                        val digits = q.tokenNumber.substringAfter("-", q.tokenNumber)
                        Surface(
                            onClick = { activePatientId = q.appointmentId },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) Color(0xFFE0F7FF) else Color(0xFFF8FBFF),
                            border = BorderStroke(if (isSelected) 1.5.dp else 1.dp, if (isSelected) DocHeroMid else Color(0xFFD5E9F8)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(56.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(0xFFCFFAFE))
                                        .padding(vertical = 6.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text("OPD", fontSize = 9.sp, fontWeight = FontWeight.ExtraBold, color = DocHeroDeep)
                                        Text(digits, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.ExtraBold, color = DocNavyInk)
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${q.tokenNumber} • ${q.patientName}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DocNavyInk,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${q.age}y ${q.gender} • BP ${q.lastBp} • SpO2 ${q.lastSpo2}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DocSlateText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                DoctorGlossyStatusPill(
                                    text = if (q.status == QueueStatus.IN_CONSULTATION) "Active" else q.status.label,
                                    bgColor = if (q.status == QueueStatus.IN_CONSULTATION) DocMintPillBg else DocAmberPillBg,
                                    borderColor = if (q.status == QueueStatus.IN_CONSULTATION) DocMintPillBorder else DocAmberPillBorder,
                                    textColor = if (q.status == QueueStatus.IN_CONSULTATION) DocMintInk else DocAmberInk
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Active Patient & Diagnosis Snapshot Card (Image 5 & 7 + Hospital 3D Sticker)
        activePatient?.let { pat ->
            item {
                Doctor3DGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    onClick = { onStartConsultationFor(pat.appointmentId) },
                    cornerRadius = 22.dp,
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(18.dp))
                                Text("Patient & Diagnosis", style = MaterialTheme.typography.titleSmall, color = DocHeroDeep, fontWeight = FontWeight.ExtraBold)
                            }
                            Text(pat.patientName, style = MaterialTheme.typography.titleMedium, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                            Text("Primary Diagnosis: ${pat.reason}", style = MaterialTheme.typography.bodySmall, color = DocSlateText, maxLines = 2, overflow = TextOverflow.Ellipsis)
                            Text("Follow-up: ${pat.followUpDate.ifBlank { "Schedule in EMR" }}", style = MaterialTheme.typography.labelSmall, color = DocHeroTeal, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Doctor3DSticker(
                            resId = R.drawable.sticker_doc_hospital,
                            contentDescription = "MediCare Hospital",
                            size = 64.dp
                        )
                    }
                }
            }
        }

        // 4. Prescribed Medicines Card (Exact Image 5 & 7 + Medicine Pack 3D Sticker!)
        item {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DocEmeraldBtnStart, DocHeroTeal)))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Filled.Medication, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                        Text(
                            text = "Prescribed Medicines (${latestRx?.medicines?.size ?: 2})",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        onClick = {
                            if (activePatient != null) onOpenPrescriptionFor(activePatient)
                            else onNavigate(DoctorRoutes.E_PRESCRIPTION)
                        },
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "Prescription →",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_medicine_pack,
                        contentDescription = "Prescribed Medicines",
                        size = 76.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val meds = latestRx?.medicines?.take(2) ?: listOf(
                            MedicineItem("Telma 40 (Telmisartan)", "40 mg", true, false, false, "After breakfast", "30 Days"),
                            MedicineItem("Rosuvas 5", "5 mg", false, false, true, "After dinner", "30 Days")
                        )
                        meds.forEachIndexed { idx, m ->
                            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "${idx + 1}. ${m.name} (${m.dosage})",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = DocNavyInk,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color(0xFFE0F2FE),
                                    border = BorderStroke(1.dp, Color(0xFF7DD3FC))
                                ) {
                                    Text(
                                        text = "${if (m.morning) "1" else "0"}-${if (m.afternoon) "1" else "0"}-${if (m.night) "1" else "0"} • ${m.timingNote} • ${m.duration}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DocHeroDeep,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 5. Three History/Rx/Lab Summary Cards (Image 5 & 7)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                CommandMiniModuleCard(
                    title = "Previous Prescriptions (${patientRxs.size})",
                    subtitle = if (patientRxs.isEmpty()) "Tap to open prescription history" else "${patientRxs.first().diagnosis}",
                    headerColors = listOf(Color(0xFF7C3AED), Color(0xFF6366F1)),
                    icon = Icons.Filled.Description,
                    onClick = { onOpenHistoryFor(activePatient?.patientName ?: "Rohan Sharma") },
                    modifier = Modifier.weight(1f)
                )
                CommandMiniModuleCard(
                    title = "Lab Orders & Reports (${patientLabs.size})",
                    subtitle = if (patientLabs.isEmpty()) "${uiState.labOrders.count { !it.reviewed }} pending lab reviews" else patientLabs.first().testName,
                    headerColors = listOf(DocHeroMid, DocHeroTeal),
                    icon = Icons.Filled.Biotech,
                    onClick = { onNavigate(DoctorRoutes.LAB_REVIEW) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 6. Clinical Workstation 2×3 Glossy Grid (Exact Image 5 & 7 + Nurse 3D Sticker!)
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp)
            ) {
                Doctor3DGlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp),
                    tintColors = listOf(Color(0xE8CCFBF1), Color(0xE8DBEAFE)),
                    borderColor = Color(0xFF5EEAD4),
                    cornerRadius = 24.dp,
                    contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 26.dp, bottom = 14.dp)
                ) {
                    val tiles = listOf(
                        Triple("OPD EMR", DoctorRoutes.consultation(activePatient?.appointmentId ?: "APT-2026-9041"), Icons.Filled.MedicalInformation),
                        Triple("Prescription", DoctorRoutes.E_PRESCRIPTION, Icons.Filled.EditNote),
                        Triple("IPD Rounds", DoctorRoutes.DOCTOR_ROUNDS, Icons.Filled.Hotel),
                        Triple("Lab Review", DoctorRoutes.LAB_REVIEW, Icons.Filled.Science),
                        Triple("Nurse Orders", DoctorRoutes.NURSE_INSTRUCTIONS, Icons.Filled.HealthAndSafety),
                        Triple("Live Chat", DoctorRoutes.CHAT, Icons.Filled.Forum)
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        tiles.chunked(3).forEach { rowTiles ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                rowTiles.forEach { (label, route, icon) ->
                                    Surface(
                                        onClick = { onNavigate(route) },
                                        shape = RoundedCornerShape(16.dp),
                                        color = Color.White,
                                        shadowElevation = 6.dp,
                                        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(78.dp)
                                            .testTag("workstation_tile_${label.lowercase().replace(" ", "_")}")
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.Center
                                        ) {
                                            Icon(icon, contentDescription = label, tint = DocHeroMid, modifier = Modifier.size(24.dp))
                                            Spacer(modifier = Modifier.height(5.dp))
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DocNavyInk,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Compact Nurse Coordination Strip with Nurse 3D Sticker inside Workstation
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.85f))
                                .clickable { onNavigate(DoctorRoutes.NURSE_INSTRUCTIONS) }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Doctor3DSticker(
                                resId = R.drawable.sticker_doc_nurse,
                                contentDescription = "Nursing Station",
                                size = 44.dp
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Nursing Station & Ward Care (${uiState.nurseInstructions.size} orders)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = DocNavyInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${patientConsults.size} consultations • ${uiState.ipdCases.size} IPD patients active",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocSlateText,
                                    maxLines = 1
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = DocHeroMid)
                        }
                    }
                }

                // Floating Top Pill Title: "Clinical Workstation" (Exact Image 5 & 7!)
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Transparent,
                    shadowElevation = 8.dp,
                    border = BorderStroke(1.dp, DocCyanBright),
                    modifier = Modifier.align(Alignment.TopCenter)
                ) {
                    Row(
                        modifier = Modifier
                            .background(Brush.horizontalGradient(listOf(DocHeroDeep, DocHeroTeal)))
                            .padding(horizontal = 18.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Filled.MonitorHeart, contentDescription = null, tint = DocMintNeon, modifier = Modifier.size(18.dp))
                        Text(
                            text = "Clinical Workstation",
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CommandMiniModuleCard(
    title: String,
    subtitle: String,
    headerColors: List<Color>,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Doctor3DGlassCard(
        modifier = modifier,
        onClick = onClick,
        cornerRadius = 18.dp,
        contentPadding = PaddingValues(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.horizontalGradient(headerColors))
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Text(
            text = subtitle,
            style = MaterialTheme.typography.labelSmall,
            color = DocSlateText,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(10.dp)
        )
    }
}
