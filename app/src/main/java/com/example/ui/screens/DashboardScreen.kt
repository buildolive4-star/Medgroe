package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.Doctor
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.FetchedAddressResult
import com.example.util.LocationAddressHelper
import com.example.util.PatientAlertDispatcher
import com.example.util.SearchSuggestion
import com.example.util.SearchSuggestionType
import com.example.util.SmartSearchEngine
import com.example.viewmodel.MediCareUiState
import kotlinx.coroutines.launch
import java.util.Locale

// Screen 5: Glossy 3D Patient Home Screen (Matches Reference Images 1, 2, 3, 4 & 5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientDashboardScreen(
    uiState: MediCareUiState,
    featureConfig: HospitalFeatureConfig = HospitalFeatureConfig(),
    noticeBanner: String = "",
    chatEnabled: Boolean = true,
    gpsEnabled: Boolean = true,
    showSwitchPortal: Boolean = false,
    onSwitchPortal: () -> Unit = {},
    onOpenDrawer: (() -> Unit)?,
    onOpenNotifications: () -> Unit,
    onOpenLiveChat: () -> Unit = {},
    onOpenProfile: () -> Unit,
    onBookDoctor: () -> Unit,
    onQuickBookDoctor: (String) -> Unit = { onBookDoctor() },
    onSearchDoctorsWithQuery: (String) -> Unit = { onBookDoctor() },
    onSelectDoctorFromSearch: (String) -> Unit = { onBookDoctor() },
    onLocationDetecting: (Boolean) -> Unit = {},
    onLocationDetected: (FetchedAddressResult) -> Unit = {},
    onManualLocationSaved: (FetchedAddressResult) -> Unit = onLocationDetected,
    onLocationDetectionFailed: (String) -> Unit = {},
    onOpenOpdToken: (String) -> Unit,
    onOpenOpdQueue: (String) -> Unit = { onOpenOpdToken(it) },
    onRefreshOpdQueue: (String) -> Unit = {},
    onModifyAppointmentTiming: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenLabReports: () -> Unit,
    onOpenIpdDashboard: () -> Unit,
    onOpenAppointmentDetails: (String) -> Unit,
    onOpenAllAppointments: () -> Unit,
    onOpenPrescription: (String) -> Unit,
    onOpenLabReportDetails: (String) -> Unit,
    onOpenMedicalRecords: () -> Unit,
    onOpenBilling: () -> Unit,
    onOpenEmergency: () -> Unit,
    onPharmacyHint: () -> Unit,
    onActionFeedback: (String) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val upcoming = uiState.nextUpcomingAppointment
    var smartSearchQuery by remember { mutableStateOf("") }
    var showSuggestions by remember { mutableStateOf(false) }
    var autoPromptedLocation by remember { mutableStateOf(false) }
    var showLocationSheet by remember { mutableStateOf(false) }
    var pinOrAreaInput by remember { mutableStateOf("") }
    var pinResolveError by remember { mutableStateOf<String?>(null) }
    var isResolvingPin by remember { mutableStateOf(false) }
    var showAllCategoriesGrid by remember { mutableStateOf(false) }
    var showModifyTimingSheet by remember { mutableStateOf(false) }
    var activeTokenTouchInfo by remember(upcoming?.id, upcoming?.tokenNumber, upcoming?.timeSlot) {
        mutableStateOf<String?>(null)
    }

    fun triggerLocationDetection() {
        if (!gpsEnabled) return
        scope.launch {
            onLocationDetecting(true)
            val result = LocationAddressHelper.fetchCurrentAddress(context)
            result.onSuccess { fetched ->
                onLocationDetected(fetched)
                pinResolveError = null
                showLocationSheet = false
            }.onFailure { err ->
                onLocationDetectionFailed(err.message ?: "GPS unavailable — enter PIN or area")
            }
        }
    }

    fun savePinOrArea(raw: String) {
        scope.launch {
            isResolvingPin = true
            pinResolveError = null
            val res = LocationAddressHelper.resolvePinOrArea(context, raw)
            isResolvingPin = false
            res.onSuccess { fetched ->
                onManualLocationSaved(fetched)
                pinOrAreaInput = fetched.postalCode.ifBlank { fetched.subLocality }
                showLocationSheet = false
                pinResolveError = null
            }.onFailure { err ->
                pinResolveError = err.message ?: "Enter a valid 6-digit PIN or area name"
            }
        }
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerLocationDetection()
        } else {
            onLocationDetectionFailed("Location permission denied — tap location bar to enter PIN")
        }
    }

    LaunchedEffect(gpsEnabled) {
        if (gpsEnabled && uiState.detectedLocation == null && !uiState.isDetectingLocation) {
            if (LocationAddressHelper.hasLocationPermission(context)) {
                triggerLocationDetection()
            } else if (!autoPromptedLocation) {
                autoPromptedLocation = true
                locationPermissionLauncher.launch(
                    arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    )
                )
            }
        }
    }

    val suggestions = remember(uiState.doctors, smartSearchQuery) {
        SmartSearchEngine.buildSuggestions(
            doctors = uiState.doctors,
            rawQuery = smartSearchQuery,
            maxSuggestions = 8,
            includeMedicines = true
        )
    }

    val allDoctorCategories = remember(uiState.doctors) {
        val grouped = uiState.doctors.groupBy { it.department }
        grouped.keys.toList().map { dept ->
            Triple(dept, categoryIconForDepartment(dept), grouped[dept]?.size ?: 0)
        }
    }

    val primaryDoctor: Doctor? = remember(uiState.lastVisitedDoctors, uiState.doctors) {
        uiState.lastVisitedDoctors.firstOrNull()?.first ?: uiState.doctors.firstOrNull()
    }

    val nearbyDoctors = remember(uiState.doctors, uiState.detectedLocation) {
        val loc = uiState.detectedLocation
        if (loc != null) {
            val tokens = listOf(loc.subLocality, loc.city, loc.postalCode)
                .map { it.trim().lowercase() }
                .filter { it.length >= 3 }
            uiState.doctors.map { doc ->
                val rawKm = if (doc.latitude != 0.0 || doc.longitude != 0.0) {
                    LocationAddressHelper.distanceKm(loc.latitude, loc.longitude, doc.latitude, doc.longitude)
                } else 999.0
                val haystack = "${doc.locality} ${doc.clinicName} ${doc.hospitalName}".lowercase()
                val areaMatch = tokens.any { haystack.contains(it) }
                Triple(doc, rawKm, areaMatch)
            }.sortedWith(
                compareByDescending<Triple<Doctor, Double, Boolean>> { it.third }
                    .thenBy { it.second }
                    .thenByDescending { it.first.availableToday }
            ).map { it.first to it.second }
        } else {
            uiState.doctors.sortedByDescending { it.availableToday }.map { it to null }
        }
    }

    val pulseAnim = rememberInfiniteTransition(label = "patient_opd_pulse")
    val liveDotAlpha by pulseAnim.animateFloat(
        initialValue = 0.35f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "patient_live_dot"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. TOP BRAND HEADER (Image 2: Glowing Heart-Plus Logo + Brand + Bell + Avatar + Compact Location Pill)
        item {
            val detected = uiState.detectedLocation
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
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
                                contentDescription = "Open MediCare menu",
                                onClick = onOpenDrawer,
                                modifier = Modifier
                                    .size(40.dp)
                                    .testTag("dashboard_menu_button")
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                        }
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .shadow(8.dp, RoundedCornerShape(13.dp), spotColor = PatientEmeraldBright.copy(alpha = 0.45f))
                                .clip(RoundedCornerShape(13.dp))
                                .background(
                                    Brush.linearGradient(listOf(PatientEmeraldBright, PatientRoyalBlue))
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Favorite,
                                contentDescription = "MediCare",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(9.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = PatientNavy, fontWeight = FontWeight.ExtraBold)) {
                                        append("Medi")
                                    }
                                    withStyle(SpanStyle(color = PatientEmerald, fontWeight = FontWeight.ExtraBold)) {
                                        append("Care")
                                    }
                                },
                                fontSize = 21.sp,
                                lineHeight = 23.sp,
                                maxLines = 1
                            )
                            Text(
                                text = "Live Healthy, Live Better",
                                color = PatientNavy.copy(alpha = 0.72f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    PatientNotificationAndAvatar(
                        unreadCount = uiState.unreadNotificationCount.coerceAtLeast(3),
                        onOpenNotifications = onOpenNotifications,
                        onOpenProfile = onOpenProfile,
                        showSwitchPortal = showSwitchPortal,
                        onSwitchPortal = onSwitchPortal
                    )
                }

                // Compact Interactive Location Pill (GPS Auto-Detect + Manual PIN)
                Surface(
                    onClick = { if (gpsEnabled) showLocationSheet = true },
                    shape = RoundedCornerShape(16.dp),
                    color = Color.White.copy(alpha = 0.86f),
                    border = BorderStroke(1.dp, PatientCyanGlow.copy(alpha = 0.4f)),
                    shadowElevation = 3.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_auto_location_bar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        if (uiState.isDetectingLocation || isResolvingPin) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(15.dp),
                                strokeWidth = 2.dp,
                                color = PatientEmerald
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.LocationOn,
                                contentDescription = "Select location",
                                tint = PatientEmerald,
                                modifier = Modifier.size(17.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = when {
                                uiState.isDetectingLocation -> "Detecting nearby clinics..."
                                detected != null -> "${detected.subLocality.ifBlank { detected.city }} ${if (detected.postalCode.isNotBlank()) "• ${detected.postalCode}" else ""}".trim()
                                else -> "Tap to auto-detect GPS or enter 6-digit PIN"
                            },
                            color = PatientNavy,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Filled.KeyboardArrowDown,
                            contentDescription = "Change area",
                            tint = PatientEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        if (noticeBanner.isNotBlank()) {
            item { AdminBroadcastBanner(noticeText = noticeBanner) }
        }

        // 2. GLOSSY PILL SEARCH BAR (Image 2: Big White Rounded Search Bar + Live Suggestions)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = Color.White.copy(alpha = 0.96f),
                    shadowElevation = 10.dp,
                    border = BorderStroke(1.4.dp, Color.White),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = smartSearchQuery,
                        onValueChange = {
                            smartSearchQuery = it
                            showSuggestions = true
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = PatientNavy,
                            fontWeight = FontWeight.SemiBold
                        ),
                        placeholder = {
                            Text(
                                "Search doctor, clinic, medicine...",
                                color = PatientNavy.copy(alpha = 0.5f),
                                fontSize = 14.5.sp,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "Search doctors",
                                tint = PatientNavy,
                                modifier = Modifier.size(24.dp)
                            )
                        },
                        trailingIcon = {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(end = 6.dp)
                            ) {
                                if (smartSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        smartSearchQuery = ""
                                        showSuggestions = false
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search", tint = PatientNavy)
                                    }
                                }
                                Surface(
                                    onClick = {
                                        showSuggestions = false
                                        onSearchDoctorsWithQuery(smartSearchQuery.trim())
                                    },
                                    shape = CircleShape,
                                    color = PatientEmerald.copy(alpha = 0.14f),
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("patient_smart_search_go_btn")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (smartSearchQuery.isBlank()) Icons.Filled.Search else Icons.AutoMirrored.Filled.ArrowForward,
                                            contentDescription = "Search",
                                            tint = PatientNavy,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(28.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .onFocusChanged { focusState ->
                                if (focusState.isFocused) {
                                    showSuggestions = true
                                }
                            }
                            .testTag("patient_smart_search_input")
                    )
                }

                AnimatedVisibility(visible = showSuggestions) {
                    PatientGlassCard3D(
                        contentPadding = PaddingValues(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("patient_search_suggestions_card")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (smartSearchQuery.isBlank()) {
                                    "Suggested Doctors, Clinics & Medicines"
                                } else {
                                    "Suggestions (${suggestions.size})"
                                },
                                style = MaterialTheme.typography.labelLarge,
                                color = PatientEmeraldDark,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            TextButton(onClick = { showSuggestions = false }) {
                                Text("Close", color = PatientRoyalBlue, maxLines = 1, softWrap = false)
                            }
                        }
                        if (suggestions.isEmpty()) {
                            Text(
                                text = "No exact match — tap arrow to browse all doctors.",
                                style = MaterialTheme.typography.bodySmall,
                                color = PatientNavy.copy(alpha = 0.7f)
                            )
                        } else {
                            suggestions.forEach { suggestion ->
                                SmartSuggestionRow(
                                    suggestion = suggestion,
                                    onClick = {
                                        showSuggestions = false
                                        smartSearchQuery = ""
                                        when {
                                            suggestion.type == SearchSuggestionType.DOCTOR && suggestion.doctorId != null -> {
                                                onSelectDoctorFromSearch(suggestion.doctorId)
                                            }
                                            suggestion.type == SearchSuggestionType.MEDICINE && suggestion.medicineEntry != null -> {
                                                val med = suggestion.medicineEntry
                                                onActionFeedback("${med.name}: ${med.commonUse} (${med.defaultDosage}, ${med.timingNote}). Showing ${med.relatedDepartment} doctors.")
                                                onSearchDoctorsWithQuery(med.relatedDepartment)
                                            }
                                            else -> {
                                                onSearchDoctorsWithQuery(suggestion.query)
                                            }
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. 16:9 AUTO-SLIDING HERO CAROUSEL (Images 3 & 4 + Nano Banana Heart Banner, Left-Side Text & CTA)
        item {
            PatientPromo16x9Carousel(
                onBookAppointment = onBookDoctor,
                onOpenQueue = {
                    val aptId = upcoming?.id ?: uiState.appointments.firstOrNull()?.id
                    if (aptId != null) onOpenOpdToken(aptId) else onBookDoctor()
                },
                onOpenRecords = onOpenMedicalRecords,
                modifier = Modifier.testTag("patient_hero_16_9_carousel")
            )
        }

        // 4. QUICK ACTIONS 4 GLOWING 3D PASTEL TILES (Images 2 & 5)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.MonitorHeart,
                            contentDescription = null,
                            tint = PatientEmeraldBright,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Quick Actions",
                            color = PatientNavy,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        onClick = onBookDoctor,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.85f),
                        border = BorderStroke(1.dp, PatientCyanGlow.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "See All",
                                color = PatientEmeraldDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                tint = PatientEmeraldDark,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PatientQuickActionTile3D(
                        label = "Book\nAppointment",
                        icon = Icons.Filled.CalendarMonth,
                        tint = Color(0xFF1E88E5),
                        gradientStart = Color(0xFFF3F9FF),
                        gradientEnd = PatientSkyTile,
                        borderColor = Color(0xFFB3DCFF),
                        onClick = onBookDoctor,
                        tag = "quick_action_book",
                        modifier = Modifier.weight(1f)
                    )
                    PatientQuickActionTile3D(
                        label = "Lab\nReport",
                        icon = Icons.Filled.Biotech,
                        tint = Color(0xFF7C3AED),
                        gradientStart = Color(0xFFFAF5FF),
                        gradientEnd = PatientLavenderTile,
                        borderColor = Color(0xFFDDD6FE),
                        onClick = onOpenLabReports,
                        tag = "quick_action_lab",
                        modifier = Modifier.weight(1f)
                    )
                    PatientQuickActionTile3D(
                        label = "IPD\nDetails",
                        icon = Icons.Filled.Medication,
                        tint = Color(0xFFEA580C),
                        gradientStart = Color(0xFFFFF8F1),
                        gradientEnd = PatientPeachTile,
                        borderColor = Color(0xFFFED7AA),
                        onClick = onOpenIpdDashboard,
                        tag = "quick_action_ipd",
                        modifier = Modifier.weight(1f)
                    )
                    PatientQuickActionTile3D(
                        label = "Health\nRecords",
                        icon = Icons.Filled.Description,
                        tint = PatientEmerald,
                        gradientStart = Color(0xFFF2FFF8),
                        gradientEnd = PatientMintTile,
                        borderColor = Color(0xFFA7F3D0),
                        onClick = onOpenMedicalRecords,
                        tag = "quick_action_records",
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 5. COMPACT INTERACTIVE LIVE OPD TOKEN & QUEUE CARD (Touch for info, Clinic Map, Wait Time, Modify Timing)
        if (upcoming != null && featureConfig.patientOpdQueueEnabled) {
            item {
                val matchedDoc = uiState.doctors.find { it.id == upcoming.doctorId }
                val patientsAhead = (upcoming.myTokenNumberInt - upcoming.currentServingToken).coerceAtLeast(0)
                val clinicName = matchedDoc?.clinicName?.ifBlank { matchedDoc.hospitalName } ?: upcoming.roomNumber
                PatientGlassCard3D(
                    onClick = {
                        activeTokenTouchInfo = "Token ${upcoming.tokenNumber} • Serving #${upcoming.currentServingToken} • $patientsAhead ahead • Est. wait ~${upcoming.estimatedWaitMins} min"
                    },
                    contentPadding = PaddingValues(14.dp),
                    glowColor = PatientEmeraldBright.copy(alpha = 0.28f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_live_opd_queue_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(PatientEmeraldBright.copy(alpha = liveDotAlpha))
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "LIVE OPD QUEUE",
                                color = PatientEmeraldDark,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.5.sp
                            )
                        }
                        Surface(
                            onClick = { onOpenOpdToken(upcoming.id) },
                            shape = RoundedCornerShape(14.dp),
                            color = PatientMintChip
                        ) {
                            Text(
                                text = "Token ${upcoming.tokenNumber}",
                                color = PatientEmeraldDark,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = upcoming.doctorName,
                                color = PatientNavy,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "${upcoming.date} • ${upcoming.timeSlot} • Wait ~${upcoming.estimatedWaitMins}m",
                                color = PatientNavy.copy(alpha = 0.72f),
                                fontSize = 12.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = PatientSkyTile
                        ) {
                            Text(
                                text = "Now #${upcoming.currentServingToken}",
                                color = PatientRoyalBlue,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                            )
                        }
                    }
                    if (activeTokenTouchInfo != null) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = activeTokenTouchInfo!!,
                            color = PatientEmeraldDark,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(PatientMintChip.copy(alpha = 0.7f))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            onClick = { onOpenOpdToken(upcoming.id) },
                            shape = RoundedCornerShape(12.dp),
                            color = PatientEmerald,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_open_token_pass_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.ConfirmationNumber, null, tint = Color.White, modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Token Pass", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        Surface(
                            onClick = { showModifyTimingSheet = true },
                            shape = RoundedCornerShape(12.dp),
                            color = PatientLavenderTile,
                            border = BorderStroke(1.dp, Color(0xFFD8B4FE)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("dashboard_modify_timing_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Schedule, null, tint = Color(0xFF6D28D9), modifier = Modifier.size(15.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Modify Time", color = Color(0xFF5B21B6), fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                        Surface(
                            onClick = {
                                openClinicDirectionsInMaps(
                                    context = context,
                                    clinicName = clinicName,
                                    locality = matchedDoc?.locality.orEmpty(),
                                    latitude = matchedDoc?.latitude ?: 0.0,
                                    longitude = matchedDoc?.longitude ?: 0.0,
                                    onFeedback = onActionFeedback
                                )
                            },
                            shape = RoundedCornerShape(12.dp),
                            color = PatientSkyTile,
                            border = BorderStroke(1.dp, Color(0xFF93C5FD)),
                            modifier = Modifier.testTag("dashboard_clinic_map_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.Directions, null, tint = PatientRoyalBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text("Map", color = PatientRoyalBlue, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                            }
                        }
                    }
                }
            }
        }

        // 6. HEALTH SUMMARY ROYAL-BLUE 3D GLOWING CARD (Image 2: 98% Arc Gauge + 4 Vitals + Holographic Body)
        item {
            PatientHealthSummaryBlueCard(
                healthScorePercent = 98,
                onViewDetails = onOpenMedicalRecords,
                modifier = Modifier.testTag("patient_health_summary_blue_card")
            )
        }

        // 7. YOUR DOCTOR CARD (Image 2: Last Visited Doctor Upfront + Live Chat + View Profile)
        if (primaryDoctor != null) {
            item {
                PatientGlassCard3D(
                    onClick = { onSelectDoctorFromSearch(primaryDoctor.id) },
                    contentPadding = PaddingValues(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_your_doctor_card")
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(68.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .shadow(6.dp, CircleShape, spotColor = PatientCyanGlow.copy(alpha = 0.4f))
                                        .clip(CircleShape)
                                        .background(Brush.linearGradient(listOf(PatientSkyTile, PatientMintChip)))
                                        .padding(2.dp)
                                ) {
                                    DoctorAvatar(primaryDoctor.isFemale, primaryDoctor.name, 60.dp)
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .offset(x = (-2).dp, y = (-2).dp)
                                        .size(16.dp)
                                        .clip(CircleShape)
                                        .background(PatientEmeraldBright)
                                        .border(2.dp, Color.White, CircleShape)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = Color(0xFFDCFCE7)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        ) {
                                            Icon(Icons.Filled.Favorite, null, tint = PatientEmerald, modifier = Modifier.size(11.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Your Doctor", color = PatientEmeraldDark, fontSize = 10.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = "${primaryDoctor.rating} (${primaryDoctor.reviewCount}+)",
                                            color = PatientNavy.copy(alpha = 0.8f),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = primaryDoctor.name,
                                        color = PatientNavy,
                                        fontSize = 16.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = PatientVerifiedBlue, modifier = Modifier.size(17.dp))
                                }
                                Text(
                                    text = "${primaryDoctor.specialization} • ${formatInr(primaryDoctor.consultationFeeInr)}",
                                    color = PatientNavy.copy(alpha = 0.78f),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                onClick = { if (chatEnabled) onOpenLiveChat() else onQuickBookDoctor(primaryDoctor.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = Color.Transparent,
                                shadowElevation = 6.dp,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Brush.horizontalGradient(listOf(PatientEmeraldBright, PatientEmerald)))
                                    .testTag("your_doctor_live_chat_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Icon(Icons.Filled.ChatBubble, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Live Chat", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                }
                            }
                            Surface(
                                onClick = { onQuickBookDoctor(primaryDoctor.id) },
                                shape = RoundedCornerShape(18.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, PatientRoyalBlue.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(42.dp)
                                    .testTag("your_doctor_view_profile_btn")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp)
                                ) {
                                    Text("Quick Book", color = PatientNavy, fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PatientNavy, modifier = Modifier.size(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // 8. HEALTH VITALS 2x2 SPARKLINE CARDS (Image 5)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, null, tint = PatientEmerald, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Health Vitals",
                            color = PatientNavy,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, PatientCyanGlow.copy(alpha = 0.45f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("This Month", color = PatientNavy, fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                            Icon(Icons.Filled.KeyboardArrowDown, null, tint = PatientNavy, modifier = Modifier.size(16.dp))
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PatientVitalSparklineCard(
                        value = "118/76",
                        unit = "mmHg",
                        label = "Blood Pressure",
                        icon = Icons.Filled.WaterDrop,
                        accentColor = Color(0xFFE11D48),
                        tintBg = PatientRoseTile,
                        sparklinePoints = listOf(0.42f, 0.55f, 0.48f, 0.72f, 0.58f, 0.84f, 0.68f),
                        modifier = Modifier.weight(1f)
                    )
                    PatientVitalSparklineCard(
                        value = "72",
                        unit = "bpm",
                        label = "Heart Rate",
                        icon = Icons.Filled.Favorite,
                        accentColor = PatientEmerald,
                        tintBg = PatientMintTile,
                        sparklinePoints = listOf(0.38f, 0.62f, 0.44f, 0.76f, 0.52f, 0.70f, 0.65f),
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    PatientVitalSparklineCard(
                        value = "98.4",
                        unit = "°F",
                        label = "Temperature",
                        icon = Icons.Filled.Thermostat,
                        accentColor = Color(0xFFEA580C),
                        tintBg = PatientPeachTile,
                        sparklinePoints = listOf(0.5f, 0.62f, 0.55f, 0.78f, 0.6f, 0.68f, 0.62f),
                        modifier = Modifier.weight(1f)
                    )
                    PatientVitalSparklineCard(
                        value = "104",
                        unit = "mg/dL",
                        label = "Blood Sugar",
                        icon = Icons.Filled.Opacity,
                        accentColor = PatientRoyalBlue,
                        tintBg = PatientSkyTile,
                        sparklinePoints = listOf(0.35f, 0.52f, 0.46f, 0.68f, 0.62f, 0.85f, 0.74f),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 9. RECENT MEDICAL RECORDS (Image 2 Horizontal 3-Card Pastel Strip + Image 5 Action Rows)
        item {
            val latestRx = uiState.prescriptions.firstOrNull()
            val latestLab = uiState.labReports.firstOrNull()
            val latestDischarge = uiState.dischargeSummaries.firstOrNull()

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.FolderCopy, null, tint = PatientRoyalBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Recent Medical Records",
                            color = PatientNavy,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        onClick = onOpenMedicalRecords,
                        shape = RoundedCornerShape(16.dp),
                        color = Color.White.copy(alpha = 0.88f),
                        border = BorderStroke(1.dp, PatientCyanGlow.copy(alpha = 0.4f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Text("See All", color = PatientEmeraldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(3.dp))
                            Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = PatientEmeraldDark, modifier = Modifier.size(13.dp))
                        }
                    }
                }

                // Image 2 style 3 pastel mini cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    RecentRecordMiniCard3D(
                        title = "Prescription",
                        date = latestRx?.date ?: "12 Nov 2026",
                        icon = Icons.Filled.Medication,
                        tint = PatientEmerald,
                        bgStart = Color(0xFFE6FFF4),
                        bgEnd = Color(0xFFC2F7E2),
                        onClick = { if (latestRx != null) onOpenPrescription(latestRx.id) else onOpenMedicalRecords() },
                        modifier = Modifier.weight(1f)
                    )
                    RecentRecordMiniCard3D(
                        title = "Lab Report",
                        date = latestLab?.testDate ?: "10 Nov 2026",
                        icon = Icons.Filled.Biotech,
                        tint = Color(0xFF7C3AED),
                        bgStart = Color(0xFFF6EEFF),
                        bgEnd = Color(0xFFE7D6FF),
                        onClick = { if (latestLab != null) onOpenLabReportDetails(latestLab.id) else onOpenLabReports() },
                        modifier = Modifier.weight(1f)
                    )
                    RecentRecordMiniCard3D(
                        title = "Day-Care",
                        date = latestDischarge?.dischargeDate ?: "08 Nov 2026",
                        icon = Icons.Filled.Description,
                        tint = Color(0xFFEA580C),
                        bgStart = Color(0xFFFFF4E6),
                        bgEnd = Color(0xFFFFE3C2),
                        onClick = onOpenMedicalRecords,
                        modifier = Modifier.weight(1f)
                    )
                }

                // Image 5 style detailed record rows with View / Download pills
                if (latestRx != null) {
                    PatientHomeRecordActionRow(
                        title = "Prescription",
                        subtitle = "${latestRx.date} • ${latestRx.doctorName}",
                        actionLabel = "View",
                        isDownload = false,
                        icon = Icons.Filled.Description,
                        iconTint = PatientEmerald,
                        iconBg = PatientMintTile,
                        onClick = { onOpenPrescription(latestRx.id) }
                    )
                }
                if (latestLab != null) {
                    PatientHomeRecordActionRow(
                        title = "Lab Report",
                        subtitle = "${latestLab.testDate} • ${latestLab.testName}",
                        actionLabel = "Download",
                        isDownload = true,
                        icon = Icons.Filled.Biotech,
                        iconTint = Color(0xFF7C3AED),
                        iconBg = PatientLavenderTile,
                        onClick = { onOpenLabReportDetails(latestLab.id) }
                    )
                }
                if (latestDischarge != null) {
                    PatientHomeRecordActionRow(
                        title = "Day-Care Discharge",
                        subtitle = "${latestDischarge.dischargeDate} • ${latestDischarge.doctorName}",
                        actionLabel = "View",
                        isDownload = false,
                        icon = Icons.Filled.LocalHospital,
                        iconTint = Color(0xFFEA580C),
                        iconBg = PatientPeachTile,
                        onClick = onOpenMedicalRecords
                    )
                }
            }
        }

        // 10. ALL DOCTOR CATEGORIES (All 12 Specialties) & NEARBY DOCTORS
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Doctor Specialties (${allDoctorCategories.size})",
                        color = PatientNavy,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold
                    )
                    TextButton(onClick = { showAllCategoriesGrid = !showAllCategoriesGrid }) {
                        Text(
                            text = if (showAllCategoriesGrid) "Collapse" else "Show All",
                            color = PatientRoyalBlue,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                val visibleCategories = if (showAllCategoriesGrid) allDoctorCategories else allDoctorCategories.take(8)
                visibleCategories.chunked(4).forEach { rowCats ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        rowCats.forEach { (dept, icon, _) ->
                            DoctorCategoryIconTile(
                                label = shortCategoryLabel(dept),
                                icon = icon,
                                onClick = { onSearchDoctorsWithQuery(dept) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        repeat(4 - rowCats.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
        }

        // Nearby Doctors Horizontal Strip
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (uiState.detectedLocation != null) "Nearby Doctors • ${uiState.detectedLocation.subLocality.ifBlank { uiState.detectedLocation.city }}"
                        else "Top Available Doctors",
                        color = PatientNavy,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = onBookDoctor) {
                        Text("See All", color = PatientEmeraldDark, fontWeight = FontWeight.Bold)
                    }
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(nearbyDoctors.take(6), key = { it.first.id }) { (doc, distKm) ->
                        PatientGlassCard3D(
                            onClick = { onSelectDoctorFromSearch(doc.id) },
                            contentPadding = PaddingValues(12.dp),
                            modifier = Modifier.width(214.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DoctorAvatar(doc.isFemale, doc.name, 46.dp)
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(doc.name, color = PatientNavy, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(doc.specialization, color = PatientEmeraldDark, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(
                                        text = if (distKm != null && distKm < 500.0) "${String.format(Locale.US, "%.1f", distKm)} km • ${formatInr(doc.consultationFeeInr)}"
                                        else "${doc.locality} • ${formatInr(doc.consultationFeeInr)}",
                                        color = PatientNavy.copy(alpha = 0.65f),
                                        fontSize = 10.5.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            PatientGlossyGreenButton(
                                text = "Quick Book",
                                onClick = { onQuickBookDoctor(doc.id) },
                                trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                                height = 38.dp,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // 11. MANAGE YOUR HEALTH IN ONE PLACE BANNER (Image 5 Bottom Promo Card)
        item {
            val shape = RoundedCornerShape(22.dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .shadow(10.dp, shape, spotColor = PatientEmerald.copy(alpha = 0.3f))
                    .clip(shape)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0xFFD6F9EA), Color(0xFFD8EEFF), Color(0xFFC8F7DF))
                        )
                    )
                    .border(1.4.dp, Color.White, shape)
                    .clickable(onClick = onOpenMedicalRecords)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(6.dp, RoundedCornerShape(14.dp), spotColor = PatientRoyalBlue.copy(alpha = 0.35f))
                        .clip(RoundedCornerShape(14.dp))
                        .background(Brush.linearGradient(listOf(PatientRoyalBlue, PatientEmeraldBright))),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Manage Your Health\nIn One Place",
                        color = PatientNavy,
                        fontSize = 14.sp,
                        lineHeight = 17.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Text(
                        text = "Track. Monitor. Stay Healthy.",
                        color = PatientNavy.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = onOpenAllAppointments,
                    shape = RoundedCornerShape(20.dp),
                    color = PatientNavy,
                    shadowElevation = 6.dp
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    ) {
                        Text("Explore More", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(13.dp))
                    }
                }
            }
        }
    }

    // Location Auto-Detect & Manual 6-Digit PIN Modal Sheet
    if (showLocationSheet) {
        val detected = uiState.detectedLocation
        ModalBottomSheet(
            onDismissRequest = { showLocationSheet = false },
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 18.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Select Clinic Area / PIN", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text(
                            text = detected?.formattedAddress ?: "Auto-detect GPS or save your 6-digit PIN",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(onClick = { showLocationSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Close location sheet")
                    }
                }

                PatientGlossyGreenButton(
                    text = if (uiState.isDetectingLocation) "Detecting Current GPS..." else "Auto-Detect Current GPS",
                    leadingIcon = Icons.Filled.MyLocation,
                    trailingIcon = null,
                    onClick = {
                        if (LocationAddressHelper.hasLocationPermission(context)) {
                            triggerLocationDetection()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_gps_detect_btn")
                )

                HorizontalDivider()

                Text("Or Enter 6-Digit PIN Code / Area Name", style = MaterialTheme.typography.labelLarge, color = PatientEmeraldDark, fontWeight = FontWeight.Bold)
                OutlinedTextField(
                    value = pinOrAreaInput,
                    onValueChange = {
                        pinOrAreaInput = it
                        pinResolveError = null
                    },
                    label = { Text("PIN Code or Locality") },
                    placeholder = { Text("e.g. 411027, 411001, 560038, Pimpri") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("patient_manual_pin_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val quickAreas = listOf(
                        "411027" to "411027 • Pimpri-Chinchwad",
                        "411001" to "411001 • Pune",
                        "560038" to "560038 • Indiranagar",
                        "560034" to "560034 • Koramangala",
                        "400001" to "400001 • Mumbai"
                    )
                    items(quickAreas) { (code, label) ->
                        AssistChip(
                            onClick = {
                                pinOrAreaInput = code
                                savePinOrArea(code)
                            },
                            label = { Text(label, style = MaterialTheme.typography.labelMedium, maxLines = 1) }
                        )
                    }
                }

                if (pinResolveError != null) {
                    Text(pinResolveError!!, style = MaterialTheme.typography.bodySmall, color = MediDanger, fontWeight = FontWeight.Medium)
                }

                OutlinedButton(
                    onClick = { savePinOrArea(pinOrAreaInput) },
                    enabled = !isResolvingPin && pinOrAreaInput.isNotBlank(),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("patient_save_pin_area_btn")
                ) {
                    Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isResolvingPin) "Saving Area..." else "Mark & Save Area", fontWeight = FontWeight.Bold)
                }
            }
        }
    }

    if (showModifyTimingSheet && upcoming != null) {
        val matchedDoc = uiState.doctors.find { it.id == upcoming.doctorId }
        ModifyTimingBottomSheet(
            appointment = upcoming,
            doctor = matchedDoc,
            onDismiss = { showModifyTimingSheet = false },
            onConfirm = { newDate, newSlot ->
                showModifyTimingSheet = false
                onModifyAppointmentTiming(upcoming.id, newDate, newSlot)
            }
        )
    }
}

@Composable
private fun RecentRecordMiniCard3D(
    title: String,
    date: String,
    icon: ImageVector,
    tint: Color,
    bgStart: Color,
    bgEnd: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(18.dp)
    Box(
        modifier = modifier
            .perspective3DCardMotion()
            .shadow(8.dp, shape, ambientColor = tint.copy(alpha = 0.22f), spotColor = tint.copy(alpha = 0.22f))
            .clip(shape)
            .background(Brush.linearGradient(listOf(bgStart, bgEnd)))
            .border(1.2.dp, Color.White, shape)
            .clickable(onClick = onClick)
            .padding(11.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(Color.White.copy(alpha = 0.85f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(title, color = PatientNavy, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = date.removeSuffix(" 2026"),
                    color = PatientNavy.copy(alpha = 0.7f),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(tint),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, null, tint = Color.White, modifier = Modifier.size(13.dp))
                }
            }
        }
    }
}

@Composable
private fun PatientHomeRecordActionRow(
    title: String,
    subtitle: String,
    actionLabel: String,
    isDownload: Boolean,
    icon: ImageVector,
    iconTint: Color,
    iconBg: Color,
    onClick: () -> Unit
) {
    PatientGlassCard3D(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        elevation = 6.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = title, tint = iconTint, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, color = PatientNavy, fontSize = 14.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(subtitle, color = PatientNavy.copy(alpha = 0.68f), fontSize = 11.5.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
                onClick = onClick,
                shape = RoundedCornerShape(18.dp),
                color = Color.White,
                border = BorderStroke(1.2.dp, PatientEmerald.copy(alpha = 0.55f))
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(actionLabel, color = PatientEmeraldDark, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(3.dp))
                    Icon(
                        imageVector = if (isDownload) Icons.Filled.Download else Icons.Filled.ChevronRight,
                        contentDescription = null,
                        tint = PatientEmeraldDark,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorCategoryIconTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    Column(
        modifier = modifier
            .perspective3DCardMotion()
            .shadow(5.dp, shape, spotColor = PatientCyanGlow.copy(alpha = 0.25f))
            .clip(shape)
            .background(Color.White.copy(alpha = 0.92f))
            .border(1.dp, Color.White, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 9.dp)
            .testTag("doctor_category_tile_${label.lowercase().replace(" ", "_")}"),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(Brush.linearGradient(listOf(PatientSkyTile, PatientMintTile))),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = label, tint = PatientRoyalBlue, modifier = Modifier.size(19.dp))
        }
        Text(
            text = label,
            color = PatientNavy,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

private fun categoryIconForDepartment(department: String): ImageVector = when (department.lowercase()) {
    "cardiology" -> Icons.Filled.Favorite
    "general medicine" -> Icons.Filled.MedicalServices
    "orthopedics" -> Icons.Filled.AccessibilityNew
    "pediatrics" -> Icons.Filled.ChildCare
    "dermatology" -> Icons.Filled.FaceRetouchingNatural
    "neurology" -> Icons.Filled.Psychology
    "gynecology" -> Icons.Filled.PregnantWoman
    "ent" -> Icons.Filled.Hearing
    "dentistry" -> Icons.Filled.CleanHands
    "ophthalmology" -> Icons.Filled.Visibility
    "psychiatry" -> Icons.Filled.SelfImprovement
    "pulmonology" -> Icons.Filled.Air
    else -> Icons.Filled.LocalHospital
}

private fun shortCategoryLabel(department: String): String = when (department) {
    "General Medicine" -> "Physician"
    "Ophthalmology" -> "Eye Care"
    "Pulmonology" -> "Chest/Lungs"
    "Dermatology" -> "Skin Care"
    "Orthopedics" -> "Ortho"
    "Gynecology" -> "Gynec"
    else -> department
}

@Composable
internal fun SmartSuggestionRow(
    suggestion: SearchSuggestion,
    onClick: () -> Unit
) {
    val (icon, pillBg, pillFg) = when (suggestion.type) {
        SearchSuggestionType.DOCTOR -> Triple(Icons.Filled.MedicalServices, PatientMintTile, PatientEmeraldDark)
        SearchSuggestionType.CLINIC -> Triple(Icons.Filled.Storefront, PatientSkyTile, PatientRoyalBlue)
        SearchSuggestionType.HOSPITAL -> Triple(Icons.Filled.LocalHospital, MediSuccessBg, MediSuccess)
        SearchSuggestionType.DEPARTMENT -> Triple(Icons.Filled.Category, PatientPeachTile, Color(0xFFC2410C))
        SearchSuggestionType.MEDICINE -> Triple(Icons.Filled.Medication, PatientLavenderTile, Color(0xFF6D28D9))
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp)
            .testTag("search_suggestion_${suggestion.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = pillFg, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(suggestion.title, color = PatientNavy, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(suggestion.subtitle, color = PatientNavy.copy(alpha = 0.65f), style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(modifier = Modifier.width(6.dp))
        StatusPill(text = suggestion.type.badgeLabel, containerColor = pillBg, contentColor = pillFg)
    }
}
