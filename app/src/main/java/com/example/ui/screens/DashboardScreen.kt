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
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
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

// Screen 5: Patient Queue-First Dashboard (Compact Location Header + Big Search + All Doctor Categories + Compact Interactive Token Card)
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
    var selectedInlineToken by remember(upcoming?.id, upcoming?.tokenNumber) {
        mutableStateOf<Int?>(null)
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
            maxSuggestions = 6
        )
    }

    val allDoctorCategories = remember(uiState.doctors) {
        val grouped = uiState.doctors.groupBy { it.department }
        grouped.keys.toList().map { dept ->
            Triple(dept, categoryIconForDepartment(dept), grouped[dept]?.size ?: 0)
        }
    }

    val lastVisitedDoctors = remember(uiState.appointments, uiState.recentlyVisitedDoctorIds, uiState.doctors) {
        uiState.lastVisitedDoctors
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
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Compact Space-Saving Top Bar (Amazon Now / BookMyShow Style: Location Selector + Profile & Alerts)
        item {
            val detected = uiState.detectedLocation
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(top = 2.dp),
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
                            modifier = Modifier
                                .size(42.dp)
                                .testTag("dashboard_menu_button")
                        ) {
                            Icon(Icons.Default.Menu, contentDescription = "Open MediCare menu")
                        }
                    }
                    Surface(
                        onClick = { if (gpsEnabled) showLocationSheet = true },
                        shape = RoundedCornerShape(14.dp),
                        color = Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("patient_auto_location_bar")
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(MediTealSoft),
                                contentAlignment = Alignment.Center
                            ) {
                                if (uiState.isDetectingLocation || isResolvingPin) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = MediTeal
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.LocationOn,
                                        contentDescription = "Select location",
                                        tint = MediTeal,
                                        modifier = Modifier.size(19.dp)
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = when {
                                            uiState.isDetectingLocation -> "Detecting area..."
                                            detected != null -> detected.subLocality.ifBlank { detected.city }.ifBlank { detected.shortLocalityLabel }
                                            else -> "Set Area / PIN"
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.KeyboardArrowDown,
                                        contentDescription = "Change area",
                                        tint = MediTeal,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Text(
                                    text = when {
                                        detected != null && detected.postalCode.isNotBlank() ->
                                            "${detected.postalCode} • ${detected.city.ifBlank { "Saved Area" }}"
                                        detected != null -> detected.formattedAddress
                                        else -> "Tap for GPS or 6-digit PIN"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    if (showSwitchPortal) {
                        IconButton(
                            onClick = onSwitchPortal,
                            modifier = Modifier
                                .size(40.dp)
                                .testTag("patient_header_switch_portal_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "Switch Hospital Portal",
                                tint = MediTealDark,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onOpenNotifications,
                        modifier = Modifier
                            .size(40.dp)
                            .testTag("dashboard_notifications_button")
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
                                contentDescription = "Notifications",
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                    PatientAvatar(
                        contentDescription = "Patient profile",
                        size = 38.dp,
                        modifier = Modifier
                            .padding(start = 2.dp)
                            .clickable(onClick = onOpenProfile)
                            .testTag("dashboard_profile_avatar")
                    )
                }
            }
        }

        if (noticeBanner.isNotBlank()) {
            item {
                AdminBroadcastBanner(noticeText = noticeBanner)
            }
        }

        // 2. HIGH-VISIBILITY UPFRONT PATIENT SEARCH BAR
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.5.dp, MediTeal),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = smartSearchQuery,
                        onValueChange = {
                            smartSearchQuery = it
                            showSuggestions = true
                        },
                        textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                        placeholder = {
                            Text(
                                "Search doctor, specialty, clinic...",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        },
                        leadingIcon = {
                            Icon(
                                Icons.Filled.Search,
                                contentDescription = "Search doctors",
                                tint = MediTeal,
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
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                                Button(
                                    onClick = {
                                        val q = smartSearchQuery.trim()
                                        showSuggestions = false
                                        onSearchDoctorsWithQuery(q)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = MediTeal),
                                    modifier = Modifier
                                        .heightIn(min = 40.dp)
                                        .testTag("patient_smart_search_go_btn")
                                ) {
                                    Text(
                                        "Search",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(18.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent,
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 56.dp)
                            .testTag("patient_smart_search_input")
                    )
                }

                // Live Autocomplete Suggestions Dropdown Card
                AnimatedVisibility(visible = showSuggestions || smartSearchQuery.isNotBlank()) {
                    Card(
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MediTeal.copy(alpha = 0.35f)),
                        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("patient_search_suggestions_card")
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (smartSearchQuery.isBlank()) "Popular Doctors, Clinics & Hospitals"
                                    else "Suggestions (${suggestions.size})",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MediTealDark,
                                    fontWeight = FontWeight.Bold
                                )
                                TextButton(
                                    onClick = {
                                        val q = smartSearchQuery.trim()
                                        showSuggestions = false
                                        onSearchDoctorsWithQuery(q)
                                    },
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                                ) {
                                    Text("View All", style = MaterialTheme.typography.labelSmall, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (suggestions.isEmpty()) {
                                Text(
                                    text = "No matching doctor, clinic, or hospital found for \"$smartSearchQuery\".",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(vertical = 8.dp)
                                )
                            } else {
                                suggestions.forEachIndexed { idx, suggestion ->
                                    SmartSuggestionRow(
                                        suggestion = suggestion,
                                        onClick = {
                                            showSuggestions = false
                                            if (suggestion.doctorId != null) {
                                                onSelectDoctorFromSearch(suggestion.doctorId)
                                            } else {
                                                onSearchDoctorsWithQuery(suggestion.query)
                                            }
                                        }
                                    )
                                    if (idx < suggestions.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // 2B. ALL DOCTOR CATEGORIES (Amazon Now / BookMyShow Icon Strip + Expandable All Categories Grid)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Doctor Categories (${allDoctorCategories.size})",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    TextButton(
                        onClick = { showAllCategoriesGrid = !showAllCategoriesGrid },
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.testTag("toggle_all_categories_btn")
                    ) {
                        Text(
                            text = if (showAllCategoriesGrid) "Show Strip" else "See All (${allDoctorCategories.size}) ›",
                            style = MaterialTheme.typography.labelMedium,
                            color = MediTeal,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1
                        )
                    }
                }

                if (showAllCategoriesGrid) {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_doctor_categories_grid")
                    ) {
                        allDoctorCategories.chunked(4).forEach { rowCats ->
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
                                repeat(4 - rowCats.size) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("all_doctor_categories_strip")
                    ) {
                        items(allDoctorCategories, key = { it.first }) { (dept, icon, _) ->
                            DoctorCategoryIconTile(
                                label = shortCategoryLabel(dept),
                                icon = icon,
                                onClick = { onSearchDoctorsWithQuery(dept) },
                                modifier = Modifier.width(74.dp)
                            )
                        }
                    }
                }
            }
        }

        // 3. COMPACT, INTERACTIVE OPD TOKEN CARD (Reduced Size + Every Touch Gives Info + Clinic Map + Wait Period + Modify Timing)
        item {
            if (upcoming != null) {
                val patientsAhead = (upcoming.myTokenNumberInt - upcoming.currentServingToken).coerceAtLeast(0)
                val progress = if (patientsAhead == 0) 1f else (1f - (patientsAhead / 8f)).coerceIn(0.22f, 0.95f)
                val matchedDoc = uiState.doctors.find { it.id == upcoming.doctorId }
                val clinicOrHospital = matchedDoc?.clinicName?.takeIf { it.isNotBlank() }
                    ?: matchedDoc?.hospitalName
                    ?: "MediCare Multi-Speciality Hospital"
                val clinicLocality = matchedDoc?.locality.orEmpty()

                val tokenAlertMessage = PatientAlertDispatcher.buildTokenAlertMessage(
                    patientName = upcoming.patientName,
                    tokenNumber = upcoming.tokenNumber,
                    doctorName = upcoming.doctorName,
                    clinicOrHospital = clinicOrHospital,
                    date = upcoming.date,
                    timeSlot = upcoming.timeSlot,
                    estimatedWaitMins = upcoming.estimatedWaitMins
                )

                Card(
                    shape = RoundedCornerShape(20.dp),
                    elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .perspective3DCardMotion()
                        .surface3DBevelAndGlow(
                            cornerRadius = 20.dp,
                            glowColor = MediAqua,
                            pulseGlow = true
                        )
                        .testTag("upfront_opd_queue_card")
                ) {
                    Column {
                        // Compact Top Teal Header (Tapping anywhere gives live token & clinic info!)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    Brush.linearGradient(
                                        listOf(MediTealDeep, MediTealDark, MediTeal)
                                    )
                                )
                                .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = MediAqua)
                                .clickable {
                                    activeTokenTouchInfo = if (activeTokenTouchInfo == null) {
                                        "${upcoming.tokenNumber} • ${upcoming.doctorName} • $clinicOrHospital • ${upcoming.date}, ${upcoming.timeSlot} • Est. wait ~${upcoming.estimatedWaitMins} min ($patientsAhead ahead) • ${upcoming.roomNumber}"
                                    } else null
                                }
                                .padding(horizontal = 14.dp, vertical = 12.dp)
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                // Row 1: Live Badge + Waiting Period Pill + Refresh
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = Color.White.copy(alpha = 0.16f)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(7.dp)
                                                        .clip(CircleShape)
                                                        .background(DocMintGlow.copy(alpha = liveDotAlpha))
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    "OPD TOKEN",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = DocMintGlow.copy(alpha = 0.22f)
                                        ) {
                                            Text(
                                                text = if (patientsAhead == 0) "Your Turn!" else "Wait ~${upcoming.estimatedWaitMins} min",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DocMintGlow,
                                                fontWeight = FontWeight.ExtraBold,
                                                maxLines = 1,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = {
                                            onRefreshOpdQueue(upcoming.id)
                                            activeTokenTouchInfo = "Queue synced • Now serving OPD-${upcoming.currentServingToken}, your token is ${upcoming.tokenNumber}."
                                        },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("dashboard_refresh_queue_btn")
                                    ) {
                                        Icon(
                                            Icons.Default.Refresh,
                                            contentDescription = "Refresh Queue",
                                            tint = Color.White,
                                            modifier = Modifier.size(19.dp)
                                        )
                                    }
                                }

                                // Row 2: Compact Token # + Now Serving + Ahead count
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                activeTokenTouchInfo = "Your Token ${upcoming.tokenNumber} (${upcoming.date} • ${upcoming.timeSlot}) • ${upcoming.roomNumber}. Tap 'Token Info' for QR Pass."
                                            }
                                    ) {
                                        Text(
                                            text = upcoming.tokenNumber,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = if (patientsAhead == 0) "Proceed to ${upcoming.roomNumber}"
                                            else "$patientsAhead ahead • ${upcoming.roomNumber}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White.copy(alpha = 0.88f),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        onClick = {
                                            activeTokenTouchInfo = "Currently serving OPD-${upcoming.currentServingToken} inside ${upcoming.roomNumber}. Average time ~4 mins per patient."
                                        },
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            horizontalAlignment = Alignment.End
                                        ) {
                                            Text(
                                                "NOW SERVING",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = DocMintGlow,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                            Text(
                                                "OPD-${upcoming.currentServingToken}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }

                                LinearProgressIndicator(
                                    progress = { progress },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(50)),
                                    color = DocMintGlow,
                                    trackColor = Color.White.copy(alpha = 0.22f)
                                )

                                // Compact Interactive Queue Lineup (Tapping ANY token pill shows its exact status & wait info!)
                                val queueTokens = remember(upcoming.currentServingToken, upcoming.myTokenNumberInt) {
                                    val start = upcoming.currentServingToken
                                    val end = maxOf(upcoming.myTokenNumberInt, start + 3).coerceAtMost(start + 4)
                                    (start..end).toList()
                                }
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("default_live_queue_lineup")
                                ) {
                                    items(queueTokens) { tok ->
                                        val isNow = tok == upcoming.currentServingToken
                                        val isMine = tok == upcoming.myTokenNumberInt
                                        val isSelectedChip = selectedInlineToken == tok
                                        val diffFromNow = (tok - upcoming.currentServingToken).coerceAtLeast(0)
                                        Surface(
                                            onClick = {
                                                selectedInlineToken = tok
                                                activeTokenTouchInfo = when {
                                                    isNow -> "Token #$tok (NOW): Currently consulting ${upcoming.doctorName} in ${upcoming.roomNumber}."
                                                    isMine -> "Token #$tok (YOU): $diffFromNow ahead • Est. wait ~${upcoming.estimatedWaitMins} min • Slot ${upcoming.timeSlot}."
                                                    else -> "Token #$tok (WAITING): Position #$diffFromNow in queue • Est. turn in ~${diffFromNow * 4} mins."
                                                }
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            border = if (isSelectedChip) BorderStroke(1.5.dp, Color.White) else null,
                                            color = when {
                                                isMine -> DocMintGlow
                                                isNow -> Color.White
                                                else -> Color.White.copy(alpha = 0.16f)
                                            }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = "#$tok",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = if (isMine || isNow) MediTealDeep else Color.White,
                                                    maxLines = 1
                                                )
                                                Text(
                                                    text = when {
                                                        isMine -> "YOU"
                                                        isNow -> "NOW"
                                                        else -> "WAIT"
                                                    },
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isMine || isNow) MediTealDark else Color.White.copy(alpha = 0.85f),
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                // Interactive Info Callout shown whenever user taps anywhere on the OPD token!
                                AnimatedVisibility(visible = activeTokenTouchInfo != null) {
                                    Surface(
                                        color = Color.White.copy(alpha = 0.16f),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                Icons.Filled.Info,
                                                contentDescription = null,
                                                tint = DocMintGlow,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = activeTokenTouchInfo.orEmpty(),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White,
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Compact White Body: Doctor + Clinic + Non-Clipped Action Buttons (Map, Modify, Queue, Token)
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { onOpenOpdToken(upcoming.id) }
                            ) {
                                DoctorAvatar(
                                    isFemale = upcoming.doctorIsFemale,
                                    contentDescription = upcoming.doctorName,
                                    size = 42.dp
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${upcoming.doctorName} • ${upcoming.doctorSpecialization}",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "$clinicOrHospital • ${upcoming.date}, ${upcoming.timeSlot}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.Filled.ChevronRight,
                                    contentDescription = "Open Token Details",
                                    tint = MediTeal
                                )
                            }

                            // Row 1: Live Queue & Token Pass (Zero Clipping — heightIn + tight padding + single-line ellipsis)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { onOpenOpdQueue(upcoming.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 46.dp)
                                        .testTag("upfront_live_queue_button")
                                ) {
                                    Icon(Icons.Filled.Groups, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Live Queue",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { onOpenOpdToken(upcoming.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 46.dp)
                                        .testTag("upfront_token_pass_button")
                                ) {
                                    Icon(Icons.Outlined.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Token Pass",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Row 2: Clinic Map Directions & Modify Timing (Adjusts Queue On the Fly!)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                FilledTonalButton(
                                    onClick = {
                                        openClinicDirectionsInMaps(
                                            context = context,
                                            clinicName = clinicOrHospital,
                                            locality = clinicLocality,
                                            latitude = matchedDoc?.latitude ?: 0.0,
                                            longitude = matchedDoc?.longitude ?: 0.0,
                                            onFeedback = onActionFeedback
                                        )
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.filledTonalButtonColors(
                                        containerColor = MediTealSoft,
                                        contentColor = MediTealDeep
                                    ),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 46.dp)
                                        .testTag("dashboard_token_map_btn")
                                ) {
                                    Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Clinic Map",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                OutlinedButton(
                                    onClick = { showModifyTimingSheet = true },
                                    shape = RoundedCornerShape(12.dp),
                                    border = BorderStroke(1.dp, MediTeal.copy(alpha = 0.5f)),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 46.dp)
                                        .testTag("dashboard_modify_timing_btn")
                                ) {
                                    Icon(Icons.Filled.Schedule, contentDescription = null, tint = MediTeal, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = "Modify Time",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MediTealDark,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // Admin-Controlled WhatsApp & SMS Token/Reminder Share Bar
                            PatientAlertActionRow(
                                featureConfig = featureConfig,
                                recipientPhone = uiState.patientProfile.mobile,
                                messageText = tokenAlertMessage,
                                whatsAppLabel = "WhatsApp",
                                smsLabel = "SMS Alert",
                                tagPrefix = "dashboard_opd",
                                onFeedback = onActionFeedback
                            )
                        }
                    }
                }
            } else {
                MediCareCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upfront_opd_queue_card"),
                    contentPadding = PaddingValues(14.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(MediTealSoft),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, tint = MediTeal)
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Instant OPD Token & Live Queue", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text("Book any doctor (slots till 10 PM) to track your live token & clinic map here.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = onBookDoctor,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Book OPD Appointment", fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }

        // 3B. UPFRONT LAST VISITED DOCTORS & CLINICS
        if (lastVisitedDoctors.isNotEmpty()) {
            item {
                SectionHeader(
                    title = "Last Visited",
                    actionLabel = "All Visits",
                    onActionClick = onOpenAllAppointments
                )
                Spacer(modifier = Modifier.height(10.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.testTag("upfront_last_visited_row")
                ) {
                    items(lastVisitedDoctors, key = { it.first.id }) { (doctor, visitLabel) ->
                        MediCareCard(
                            onClick = { onSelectDoctorFromSearch(doctor.id) },
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier
                                .width(276.dp)
                                .testTag("last_visited_card_${doctor.id}")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                DoctorAvatar(
                                    isFemale = doctor.isFemale,
                                    contentDescription = doctor.name,
                                    size = 52.dp
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    StatusPill(
                                        text = visitLabel,
                                        containerColor = MediTealSoft,
                                        contentColor = MediTealDark
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = doctor.name,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = doctor.specialization,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MediTeal,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = doctor.clinicName.ifBlank { doctor.hospitalName },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(
                                    onClick = { onQuickBookDoctor(doctor.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("last_visited_rebook_${doctor.id}")
                                ) {
                                    Icon(Icons.Filled.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Rebook", fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onSelectDoctorFromSearch(doctor.id) },
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.height(48.dp)
                                ) {
                                    Text("Details")
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3C. UPFRONT NEARBY & SUGGESTED DOCTORS (AUTO-DETECTED / SAVED AREA)
        item {
            val detected = uiState.detectedLocation
            SectionHeader(
                title = if (detected != null) "Nearby & Suggested Doctors" else "Nearby Doctors & Clinics",
                actionLabel = "See All",
                onActionClick = onBookDoctor
            )
            if (detected != null) {
                Text(
                    text = "Showing doctors closest to ${detected.shortLocalityLabel}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MediTealDark,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = 2.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Column(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.testTag("upfront_nearby_doctors_list")
            ) {
                nearbyDoctors.take(4).forEach { (doctor, distanceKm) ->
                    val distanceBadge = when {
                        distanceKm != null && distanceKm <= 50.0 ->
                            String.format(Locale.US, "%.1f km • %s", distanceKm.coerceAtLeast(0.3), doctor.locality.ifBlank { "Clinic" })
                        detected != null ->
                            "Suggested • ${doctor.locality.ifBlank { detected.city }}"
                        doctor.locality.isNotBlank() -> doctor.locality
                        else -> "MediCare Clinic"
                    }
                    MediCareCard(
                        onClick = { onSelectDoctorFromSearch(doctor.id) },
                        contentPadding = PaddingValues(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("nearby_doctor_card_${doctor.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            DoctorAvatar(
                                isFemale = doctor.isFemale,
                                contentDescription = doctor.name,
                                size = 54.dp
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    StatusPill(
                                        text = distanceBadge,
                                        containerColor = MediInfoBg,
                                        contentColor = MediInfo
                                    )
                                    StatusPill(
                                        text = "${doctor.liveQueueCount} in queue",
                                        containerColor = if (doctor.availableToday) MediSuccessBg else MediWarningBg,
                                        contentColor = if (doctor.availableToday) MediSuccess else MediWarning
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = doctor.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${doctor.specialization} • ₹${doctor.consultationFeeInr}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MediTealDark,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = doctor.clinicName.ifBlank { doctor.hospitalName },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Button(
                                onClick = { onQuickBookDoctor(doctor.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("nearby_join_queue_${doctor.id}")
                            ) {
                                Icon(Icons.Filled.ConfirmationNumber, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Join Queue • Book", fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = { onSelectDoctorFromSearch(doctor.id) },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Text("Profile")
                            }
                        }
                    }
                }
            }
        }

        // 4. Quick Actions (4 crisp tiles)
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

        // 5. Promotional Hospital Care Banner
        item {
            Card(
                shape = RoundedCornerShape(22.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(152.dp)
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
                                        MediTeal.copy(alpha = 0.25f)
                                    )
                                )
                            )
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(18.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Your Health, Our Priority",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Multi-clinic OPD slots, live tokens & WhatsApp reminders",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                        Button(
                            onClick = onBookDoctor,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = MediTealDark
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("banner_book_appointment_button")
                        ) {
                            Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Book Appointment", fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 6. Health Summary Cards (BP, Heart Rate, Temperature, Blood Sugar)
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

        // 7. Recent Medical Records (Prescription, Lab Report, Discharge Summary)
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

        // 8. Hospital Services (OPD, IPD, Laboratory, Pharmacy, Emergency)
        item {
            SectionHeader(
                title = "Hospital Services",
                actionLabel = "Visits",
                onActionClick = onOpenAllAppointments
            )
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
                        Text(
                            text = "Select Clinic Area / PIN",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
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

                Button(
                    onClick = {
                        if (LocationAddressHelper.hasLocationPermission(context)) {
                            triggerLocationDetection()
                        } else {
                            locationPermissionLauncher.launch(
                                arrayOf(
                                    Manifest.permission.ACCESS_FINE_LOCATION,
                                    Manifest.permission.ACCESS_COARSE_LOCATION
                                )
                            )
                        }
                    },
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("patient_gps_detect_btn")
                ) {
                    Icon(Icons.Filled.MyLocation, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (uiState.isDetectingLocation) "Detecting Current GPS..." else "Auto-Detect Current GPS",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                HorizontalDivider()

                Text(
                    text = "Or Enter 6-Digit PIN Code / Area Name",
                    style = MaterialTheme.typography.labelLarge,
                    color = MediTealDark,
                    fontWeight = FontWeight.Bold
                )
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
                    Text(
                        text = pinResolveError!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = MediDanger,
                        fontWeight = FontWeight.Medium
                    )
                }

                OutlinedButton(
                    onClick = { savePinOrArea(pinOrAreaInput) },
                    enabled = !isResolvingPin && pinOrAreaInput.isNotBlank(),
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 50.dp)
                        .testTag("patient_save_pin_area_btn")
                ) {
                    Icon(Icons.Filled.BookmarkAdded, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isResolvingPin) "Saving Area..." else "Mark & Save Area",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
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
private fun DoctorCategoryIconTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
        modifier = modifier.testTag("doctor_category_tile_${label.lowercase().replace(" ", "_")}")
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MediTealSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = MediTealDark,
                    modifier = Modifier.size(21.dp)
                )
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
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
        SearchSuggestionType.DOCTOR -> Triple(Icons.Filled.MedicalServices, MediTealSoft, MediTealDark)
        SearchSuggestionType.CLINIC -> Triple(Icons.Filled.Storefront, MediInfoBg, MediInfo)
        SearchSuggestionType.HOSPITAL -> Triple(Icons.Filled.LocalHospital, MediSuccessBg, MediSuccess)
        SearchSuggestionType.DEPARTMENT -> Triple(Icons.Filled.Category, MediWarningBg, MediWarning)
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag("search_suggestion_${suggestion.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(pillBg),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = pillFg, modifier = Modifier.size(18.dp))
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = suggestion.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = suggestion.subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        StatusPill(text = suggestion.type.badgeLabel, containerColor = pillBg, contentColor = pillFg)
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
