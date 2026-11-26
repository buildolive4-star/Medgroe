package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 5: Patient Dashboard
@Composable
fun PatientDashboardScreen(
    uiState: MediCareUiState,
    noticeBanner: String = "",
    chatEnabled: Boolean = true,
    onOpenDrawer: (() -> Unit)?,
    onOpenNotifications: () -> Unit,
    onOpenLiveChat: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onBookDoctor: () -> Unit,
    onOpenOpdToken: (String) -> Unit,
    onOpenLabReports: () -> Unit,
    onOpenIpdDashboard: () -> Unit,
    onOpenAppointmentDetails: (String) -> Unit,
    onOpenAllAppointments: () -> Unit,
    onOpenPrescription: (String) -> Unit,
    onOpenLabReportDetails: (String) -> Unit,
    onOpenMedicalRecords: () -> Unit,
    onOpenBilling: () -> Unit,
    onOpenEmergency: () -> Unit,
    onPharmacyHint: () -> Unit
) {
    val upcoming = uiState.nextUpcomingAppointment

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header: Welcome back, Patient + Profile photo + Notification icon
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onOpenDrawer != null) {
                        IconButton(
                            onClick = onOpenDrawer,
                            modifier = Modifier.testTag("dashboard_menu_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open MediCare menu")
                        }
                    }
                    PatientAvatar(
                        contentDescription = "Patient profile photo",
                        size = 46.dp,
                        modifier = Modifier
                            .clickable(onClick = onOpenProfile)
                            .testTag("dashboard_profile_avatar")
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = "Welcome back, Patient",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = uiState.patientProfile.fullName,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (chatEnabled) {
                        IconButton(
                            onClick = onOpenLiveChat,
                            modifier = Modifier.testTag("dashboard_live_chat_icon")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Forum,
                                contentDescription = "Live Hospital Chat",
                                tint = MediTeal
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenEmergency,
                        modifier = Modifier.testTag("dashboard_emergency_icon")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(MediDangerBg),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Emergency,
                                contentDescription = "Emergency Services",
                                tint = MediDanger,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier.testTag("dashboard_notifications_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (uiState.unreadNotificationCount > 0) {
                                    Badge(containerColor = MediDanger) {
                                        Text("${uiState.unreadNotificationCount}")
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Notifications,
                                contentDescription = "Notifications"
                            )
                        }
                    }
                }
            }
        }

        if (noticeBanner.isNotBlank()) {
            item {
                AdminBroadcastBanner(noticeText = noticeBanner)
            }
        }

        // Main Banner: "Your Health, Our Priority" + Book Appointment CTA
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    Image(
                        painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                        contentDescription = "MediCare Hospital Care Banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(
                                        MediTealDark.copy(alpha = 0.94f),
                                        MediTeal.copy(alpha = 0.72f),
                                        MediTeal.copy(alpha = 0.28f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            StatusPill(
                                text = "MediCare Multi-Speciality",
                                containerColor = Color.White.copy(alpha = 0.2f),
                                contentColor = Color.White
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Your Health, Our Priority",
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White
                            )
                            Text(
                                text = "Instant doctor slots, live OPD queue & digital care",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.88f)
                            )
                        }
                        Button(
                            onClick = onBookDoctor,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MediTealDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            modifier = Modifier.testTag("banner_book_appointment_button")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book Appointment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Actions (4 crisp tiles)
        item {
            SectionHeader(title = "Quick Actions")
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = "Book Doctor",
                    icon = Icons.Filled.MedicalServices,
                    tint = MediTeal,
                    bg = MediTealSoft,
                    onClick = onBookDoctor,
                    tag = "quick_book_doctor",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "OPD Token",
                    icon = Icons.Filled.ConfirmationNumber,
                    tint = MediInfo,
                    bg = MediInfoBg,
                    onClick = {
                        val targetId = upcoming?.id ?: uiState.appointments.firstOrNull()?.id ?: ""
                        if (targetId.isNotEmpty()) onOpenOpdToken(targetId) else onBookDoctor()
                    },
                    tag = "quick_opd_token",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "Lab Reports",
                    icon = Icons.Filled.Biotech,
                    tint = MediSuccess,
                    bg = MediSuccessBg,
                    onClick = onOpenLabReports,
                    tag = "quick_lab_reports",
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = "IPD Details",
                    icon = Icons.Filled.LocalHospital,
                    tint = MediWarning,
                    bg = MediWarningBg,
                    onClick = onOpenIpdDashboard,
                    tag = "quick_ipd_details",
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Upcoming Appointment Card
        item {
            SectionHeader(
                title = "Upcoming Appointment",
                actionLabel = "View All",
                onActionClick = onOpenAllAppointments
            )
            Spacer(modifier = Modifier.height(8.dp))
            if (upcoming != null) {
                MediCareCard(
                    onClick = { onOpenAppointmentDetails(upcoming.id) },
                    modifier = Modifier.fillMaxWidth().testTag("dashboard_upcoming_card")
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(
                            isFemale = upcoming.doctorIsFemale,
                            contentDescription = upcoming.doctorName,
                            size = 54.dp
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = upcoming.doctorName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = upcoming.doctorSpecialization,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        StatusPill(
                            text = "Confirmed",
                            containerColor = MediSuccessBg,
                            contentColor = MediSuccess
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = MediTeal)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("${upcoming.date} • ${upcoming.timeSlot}", style = MaterialTheme.typography.labelMedium)
                            }
                            StatusPill(
                                text = "Token ${upcoming.tokenNumber}",
                                containerColor = MediTeal,
                                contentColor = Color.White
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(
                            onClick = { onOpenOpdToken(upcoming.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("OPD Token")
                        }
                        Button(
                            onClick = { onOpenAppointmentDetails(upcoming.id) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("View Appointment")
                        }
                    }
                }
            } else {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("No upcoming appointments scheduled.", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(onClick = onBookDoctor) { Text("Book a Doctor") }
                }
            }
        }

        // Health Summary Cards (BP, Heart Rate, Temperature, Blood Sugar)
        item {
            SectionHeader(title = "Health Summary")
            Spacer(modifier = Modifier.height(8.dp))
            val vitalIcons = listOf(
                Icons.Filled.MonitorHeart to MediDanger,
                Icons.Filled.Favorite to MediTeal,
                Icons.Filled.DeviceThermostat to MediWarning,
                Icons.Filled.WaterDrop to MediInfo
            )
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.vitals.chunked(2).forEachIndexed { rowIdx, pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        pair.forEachIndexed { colIdx, vital ->
                            val (icon, tint) = vitalIcons[(rowIdx * 2 + colIdx) % vitalIcons.size]
                            MediCareCard(
                                modifier = Modifier.weight(1f),
                                contentPadding = PaddingValues(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(tint.copy(alpha = 0.12f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
                                    }
                                    StatusPill(
                                        text = vital.status,
                                        containerColor = MediSuccessBg,
                                        contentColor = MediSuccess
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(verticalAlignment = Alignment.Bottom) {
                                    Text(
                                        text = vital.value,
                                        style = MaterialTheme.typography.headlineSmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = vital.unit,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(bottom = 3.dp)
                                    )
                                }
                                Text(
                                    text = vital.label,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        // Recent Medical Records (Prescription, Lab Report, Discharge Summary)
        item {
            SectionHeader(
                title = "Recent Medical Records",
                actionLabel = "All Records",
                onActionClick = onOpenMedicalRecords
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                uiState.prescriptions.firstOrNull()?.let { rx ->
                    RecentRecordRow(
                        title = rx.title,
                        subtitle = "${rx.doctorName} • ${rx.date}",
                        badge = "Prescription",
                        icon = Icons.Outlined.Medication,
                        onClick = { onOpenPrescription(rx.id) }
                    )
                }
                uiState.labReports.firstOrNull()?.let { lab ->
                    RecentRecordRow(
                        title = lab.testName,
                        subtitle = "${lab.labName} • ${lab.testDate}",
                        badge = "Lab Report",
                        icon = Icons.Outlined.Science,
                        onClick = { onOpenLabReportDetails(lab.id) }
                    )
                }
                uiState.dischargeSummaries.firstOrNull()?.let { ds ->
                    RecentRecordRow(
                        title = ds.title,
                        subtitle = "${ds.doctorName} • ${ds.dischargeDate}",
                        badge = "Discharge",
                        icon = Icons.Outlined.Description,
                        onClick = onOpenMedicalRecords
                    )
                }
            }
        }

        // Hospital Services (OPD, IPD, Laboratory, Pharmacy, Emergency)
        item {
            SectionHeader(title = "Hospital Services")
            Spacer(modifier = Modifier.height(8.dp))
            val services = buildList {
                if (chatEnabled) {
                    add(Triple("Live Chat", Icons.Filled.Forum, onOpenLiveChat))
                }
                add(Triple("OPD Clinic", Icons.Filled.MedicalInformation, onBookDoctor))
                add(Triple("IPD Care", Icons.Filled.Hotel, onOpenIpdDashboard))
                add(Triple("Laboratory", Icons.Filled.Biotech, onOpenLabReports))
                add(Triple("Pharmacy", Icons.Filled.LocalPharmacy, onPharmacyHint))
                add(Triple("Billing", Icons.Filled.ReceiptLong, onOpenBilling))
                add(Triple("Emergency", Icons.Filled.LocalShipping, onOpenEmergency))
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(services) { (label, icon, action) ->
                    val isEmergency = label == "Emergency"
                    MediCareCard(
                        onClick = action,
                        containerColor = if (isEmergency) MediDangerBg else MaterialTheme.colorScheme.surface,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier.width(118.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isEmergency) MediDanger.copy(alpha = 0.14f) else MediTealSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = label,
                                tint = if (isEmergency) MediDanger else MediTeal,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (isEmergency) MediDanger else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    onClick: () -> Unit,
    tag: String,
    modifier: Modifier = Modifier
) {
    MediCareCard(
        onClick = onClick,
        contentPadding = PaddingValues(vertical = 14.dp, horizontal = 6.dp),
        modifier = modifier.testTag(tag)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(bg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentRecordRow(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    onClick: () -> Unit
) {
    MediCareCard(
        onClick = onClick,
        contentPadding = PaddingValues(14.dp),
        modifier = Modifier.fillMaxWidth()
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
                Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = badge, containerColor = MediTealSoft, contentColor = MediTeal)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
