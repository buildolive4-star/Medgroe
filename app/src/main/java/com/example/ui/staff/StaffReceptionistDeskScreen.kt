package com.example.ui.staff

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.Doctor
import com.example.data.DoctorOpdItem
import com.example.data.IpdPatientCase
import com.example.data.QueueStatus
import com.example.ui.components.*
import com.example.ui.doctor.ConditionBadge
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.util.SearchSuggestionType
import com.example.util.SmartSearchEngine
import com.example.viewmodel.HmsSuiteUiState
import kotlinx.coroutines.launch

/**
 * Reception Front Desk — Redesigned to match Images 4, 5 (Patients Home), Image 6 (Doctors / Fees),
 * and Image 7 (3D Glowing Edit Consultation Fee Dialog).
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
    var showPatientSuggestions by remember { mutableStateOf(false) }
    var recordFilter by remember { mutableStateOf("All") }
    var selectedOpdId by remember { mutableStateOf<String?>(null) }
    var selectedIpdId by remember { mutableStateOf<String?>(null) }
    var showAddWalkIn by remember { mutableStateOf(false) }

    // Fees / Doctors tab state
    var feeSearch by remember { mutableStateOf("") }
    var showDoctorFeeSuggestions by remember { mutableStateOf(false) }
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFDDF0FF), Color(0xFFF3F9FF), Color(0xFFEAF7FF))
                )
            )
    ) {
        // --- 3D GLOSSY HERO HEADER (Images 4, 5, 6) ---
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = GlossSkyBlue)
        ) {
            // Subtle Hospital backdrop image blended softly behind top header
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .matchParentSize()
                    .alpha(0.22f)
            )
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFFD4ECFF).copy(alpha = 0.85f),
                                Color(0xFFEDF7FF).copy(alpha = 0.90f),
                                Color(0xFFF3F9FF)
                            )
                        )
                    )
            )

            // Decorative Hospital Sticker (Patients tab - Image 5) or Doctor Sticker (Fees tab - Image 6)
            Image(
                painter = painterResource(
                    id = if (selectedTab == 1) R.drawable.img_sticker_doctor else R.drawable.img_sticker_hospital
                ),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 6.dp, bottom = 26.dp)
                    .size(width = if (selectedTab == 1) 96.dp else 118.dp, height = 78.dp)
                    .alpha(0.88f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                // Top Row: Circular Glowing Blue Menu Button + Reception Desk Title + Glossy Green "+ Add" Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        if (onBack != null || onOpenDrawer != null) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .shadow(8.dp, CircleShape, spotColor = GlossBrightBlue, ambientColor = GlossSkyBlue)
                                    .clip(CircleShape)
                                    .background(Brush.verticalGradient(listOf(GlossBrightBlue, GlossRoyalBlue)))
                                    .border(1.5.dp, Color.White.copy(alpha = 0.8f), CircleShape)
                                    .clickable { if (onBack != null) onBack() else onOpenDrawer?.invoke() }
                                    .testTag("top_bar_menu_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (onBack != null) Icons.Filled.ArrowBack else Icons.Filled.Menu,
                                    contentDescription = if (onBack != null) "Back" else "Open navigation menu",
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(10.dp))
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = GlossNavy, fontWeight = FontWeight.ExtraBold)) {
                                        append("Reception ")
                                    }
                                    withStyle(SpanStyle(color = GlossGreenDeep, fontWeight = FontWeight.ExtraBold)) {
                                        append("Desk")
                                    }
                                },
                                style = MaterialTheme.typography.headlineSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Patients • Fees • Prescriptions",
                                style = MaterialTheme.typography.bodySmall,
                                color = GlossNavy.copy(alpha = 0.80f),
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(3.dp))
                            Box(
                                modifier = Modifier
                                    .width(74.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(GlossGreenBright, GlossSkyBlue)))
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (showSwitchPortal) {
                            IconButton(
                                onClick = onSwitchPortal,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.85f))
                                    .border(1.dp, GlossSkyBlue.copy(alpha = 0.6f), CircleShape)
                            ) {
                                Icon(Icons.Filled.SwapHoriz, contentDescription = "Switch Portal", tint = GlossRoyalBlue, modifier = Modifier.size(20.dp))
                            }
                        }

                        // Glossy Glowing Green "+ Add" Pill Button (Images 4, 5, 6)
                        Box(
                            modifier = Modifier
                                .shadow(8.dp, RoundedCornerShape(50), spotColor = GlossGreenBright, ambientColor = GlossGreenBright)
                                .clip(RoundedCornerShape(50))
                                .background(
                                    Brush.horizontalGradient(listOf(Color(0xFF9DF89B), GlossGreenBright, GlossGreenDeep))
                                )
                                .border(1.5.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(50))
                                .clickable { showAddWalkIn = true }
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                                .testTag("reception_add_patient_btn")
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.PersonAdd, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Add",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = Color.White,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // 3 Floating 3D Tab Pill Cards (Images 4, 5, 6)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Glossy3DTabCard(
                        label = "Patients",
                        icon = Icons.Filled.Groups,
                        selected = selectedTab == 0,
                        unselectedTint = GlossRoyalBlue,
                        unselectedBg = Color(0xFFDCEEFF),
                        onClick = { selectedTab = 0 },
                        modifier = Modifier.weight(1f).testTag("reception_tab_patients")
                    )
                    Glossy3DTabCard(
                        label = "Fees",
                        icon = Icons.Filled.CurrencyRupee,
                        selected = selectedTab == 1,
                        unselectedTint = GlossGreenDeep,
                        unselectedBg = GlossMintSoft,
                        onClick = { selectedTab = 1 },
                        modifier = Modifier.weight(1f).testTag("reception_tab_fees")
                    )
                    Glossy3DTabCard(
                        label = "Prescription",
                        icon = Icons.Filled.AddPhotoAlternate,
                        selected = selectedTab == 2,
                        unselectedTint = GlossPurpleAccent,
                        unselectedBg = GlossPurpleSoft,
                        onClick = { selectedTab = 2 },
                        modifier = Modifier.weight(1f).testTag("reception_tab_rx_upload")
                    )
                }
            }
        }

        // --- TAB CONTENT ---
        when (selectedTab) {
            0 -> {
                // TAB 0: RECEPTION HOME — PATIENTS DIRECTORY (Matching Images 4 & 5)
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
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (uiState.featureConfig.hospitalNoticeBanner.isNotBlank()) {
                        item { AdminBroadcastBanner(noticeText = uiState.featureConfig.hospitalNoticeBanner) }
                    }

                    // 3 Floating 3D KPI Stat Cards (Image 4)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Reception3DKpiCard(
                                label = "OPD Today",
                                value = "${uiState.opdQueue.size}",
                                mainIcon = Icons.Filled.MedicalServices,
                                miniIcon = Icons.Filled.TrendingUp,
                                accentColor = MediTeal,
                                softBg = Color(0xFFD2F5FA),
                                modifier = Modifier.weight(1f)
                            )
                            Reception3DKpiCard(
                                label = "Waiting",
                                value = "$waitingCount",
                                mainIcon = Icons.Filled.HourglassBottom,
                                miniIcon = Icons.Outlined.Schedule,
                                accentColor = GlossAmberAccent,
                                softBg = GlossAmberSoft,
                                modifier = Modifier.weight(1f)
                            )
                            Reception3DKpiCard(
                                label = "IPD Beds",
                                value = "${uiState.ipdCases.size}",
                                mainIcon = Icons.Filled.Bed,
                                miniIcon = Icons.Outlined.LocalHospital,
                                accentColor = GlossPurpleAccent,
                                softBg = GlossPurpleSoft,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    // Glossy 3D Pill Search Bar with Live Patient Suggestions
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, GlossSkyBlue.copy(alpha = 0.55f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(6.dp, RoundedCornerShape(50), spotColor = GlossSkyBlue.copy(alpha = 0.35f))
                            ) {
                                OutlinedTextField(
                                    value = patientSearch,
                                    onValueChange = {
                                        patientSearch = it
                                        showPatientSuggestions = true
                                    },
                                    placeholder = { Text("Search patient, token, mobile...", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GlossBrightBlue) },
                                    trailingIcon = {
                                        if (patientSearch.isNotBlank() || showPatientSuggestions) {
                                            IconButton(onClick = {
                                                patientSearch = ""
                                                showPatientSuggestions = false
                                            }) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear search", tint = GlossNavy)
                                            }
                                        } else {
                                            Box(
                                                modifier = Modifier
                                                    .padding(end = 8.dp)
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(Color(0xFFE0F2FE)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(Icons.Filled.Tune, contentDescription = null, tint = GlossBrightBlue, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { if (it.isFocused) showPatientSuggestions = true }
                                        .testTag("reception_patient_search")
                                )
                            }

                            AnimatedVisibility(visible = showPatientSuggestions && (filteredOpd.isNotEmpty() || filteredIpd.isNotEmpty())) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, GlossSkyBlue.copy(alpha = 0.55f)),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Suggested Patients",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GlossRoyalBlue,
                                                fontWeight = FontWeight.Bold
                                            )
                                            TextButton(
                                                onClick = { showPatientSuggestions = false },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Text("Close", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        filteredOpd.take(4).forEach { pat ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        showPatientSuggestions = false
                                                        selectedOpdId = pat.appointmentId
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(Icons.Filled.Person, contentDescription = null, tint = GlossGreenDeep, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${pat.tokenNumber} • ${pat.patientName}", style = MaterialTheme.typography.labelLarge, color = GlossNavy, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text("${pat.department} • ${pat.phone}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                StatusPill("OPD", GlossMintSoft, GlossGreenDeep)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Glossy 3D Status Filter Chips with Icons (Image 4)
                    item {
                        val filters = listOf(
                            Triple("All", Icons.Filled.GridView, GlossGreenBright),
                            Triple("Waiting", Icons.Outlined.Schedule, GlossAmberAccent),
                            Triple("In Consult", Icons.Outlined.MedicalServices, GlossBrightBlue),
                            Triple("Done", Icons.Filled.CheckCircle, GlossGreenDeep),
                            Triple("IPD", Icons.Outlined.Bed, GlossPurpleAccent)
                        )
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            items(filters) { (label, icon, accent) ->
                                val selected = recordFilter == label
                                val chipShape = RoundedCornerShape(50)
                                Box(
                                    modifier = Modifier
                                        .shadow(
                                            elevation = if (selected) 7.dp else 2.dp,
                                            shape = chipShape,
                                            spotColor = if (selected) GlossGreenBright else Color(0xFF94A3B8)
                                        )
                                        .clip(chipShape)
                                        .background(
                                            if (selected) Brush.horizontalGradient(listOf(GlossGreenBright, GlossGreenDeep))
                                            else Brush.verticalGradient(listOf(Color.White, Color(0xFFF4F8FC)))
                                        )
                                        .border(
                                            1.dp,
                                            if (selected) Color.White.copy(alpha = 0.85f) else Color(0xFFCBD5E1),
                                            chipShape
                                        )
                                        .clickable { recordFilter = label }
                                        .padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            icon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            label,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White else GlossNavy,
                                            maxLines = 1,
                                            softWrap = false
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Glowing Mint Helper Tip Banner (Image 4)
                    item {
                        Surface(
                            color = GlossMintSoft,
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.dp, GlossGreenBright.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.TouchApp, contentDescription = null, tint = GlossGreenDeep, modifier = Modifier.size(22.dp))
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    "Tap any patient record to view complete info & edit all parameters.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GlossNavy,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GlossGreenDeep)
                            }
                        }
                    }

                    if (filteredOpd.isNotEmpty()) {
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Description, contentDescription = null, tint = GlossRoyalBlue, modifier = Modifier.size(20.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        "OPD Patient Records (${filteredOpd.size})",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = GlossNavy
                                    )
                                }
                                Text(
                                    "View All →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = GlossGreenDeep,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { recordFilter = "All"; patientSearch = "" }
                                )
                            }
                        }

                        itemsIndexed(filteredOpd, key = { _, it -> it.appointmentId }) { idx, apt ->
                            Reception3DOpdPatientCard(
                                apt = apt,
                                index = idx,
                                onClick = { selectedOpdId = apt.appointmentId }
                            )
                        }
                    }

                    if (filteredIpd.isNotEmpty()) {
                        item { SectionHeader("IPD Admitted Records (${filteredIpd.size})") }
                        items(filteredIpd, key = { it.admissionId }) { pt ->
                            MediCareCard(
                                onClick = { selectedIpdId = pt.admissionId },
                                glowColor = GlossPurpleAccent,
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
                                        Text(pt.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = GlossNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text("${pt.ward} • ${pt.roomNumber} / ${pt.bedNumber}", style = MaterialTheme.typography.bodySmall, color = GlossRoyalBlue, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    ConditionBadge(pt.condition)
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text("${pt.diagnosis} • ${pt.assignedDoctor}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("${pt.age}y • ${pt.gender} • ${pt.bloodGroup}", style = MaterialTheme.typography.labelSmall, color = GlossNavy)
                                    ViewAndEditPillButton(onClick = { selectedIpdId = pt.admissionId })
                                }
                            }
                        }
                    }

                    if (filteredOpd.isEmpty() && filteredIpd.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = "No matching patient records",
                                subtitle = "Try clearing filters or add a new walk-in patient.",
                                icon = Icons.Outlined.PersonSearch,
                                actionLabel = "+ Add Walk-In Patient",
                                onAction = { showAddWalkIn = true }
                            )
                        }
                    }
                }
            }

            1 -> {
                // TAB 1: DOCTORS & CONSULTATION FEES (Exact match to Image 6 & Image 7!)
                val fq = feeSearch.trim().lowercase()
                val filteredDoctors = remember(uiState.adminDoctors, fq) {
                    if (fq.isBlank()) uiState.adminDoctors
                    else uiState.adminDoctors.filter {
                        it.name.lowercase().contains(fq) ||
                            it.department.lowercase().contains(fq) ||
                            it.specialization.lowercase().contains(fq) ||
                            it.clinicName.lowercase().contains(fq) ||
                            it.hospitalName.lowercase().contains(fq)
                    }
                }
                val doctorFeeSuggestions = remember(uiState.adminDoctors, feeSearch) {
                    SmartSearchEngine.buildSuggestions(
                        doctors = uiState.adminDoctors,
                        rawQuery = feeSearch,
                        maxSuggestions = 6,
                        includeMedicines = false
                    )
                }

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Glossy Doctor / Clinic Search Bar with Live Autocomplete Suggestions
                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, GlossSkyBlue.copy(alpha = 0.6f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .shadow(6.dp, RoundedCornerShape(50), spotColor = GlossSkyBlue.copy(alpha = 0.35f))
                            ) {
                                OutlinedTextField(
                                    value = feeSearch,
                                    onValueChange = {
                                        feeSearch = it
                                        showDoctorFeeSuggestions = true
                                    },
                                    placeholder = { Text("Search doctor, clinic or specialty...", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis) },
                                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null, tint = GlossBrightBlue) },
                                    trailingIcon = {
                                        if (feeSearch.isNotBlank() || showDoctorFeeSuggestions) {
                                            IconButton(onClick = {
                                                feeSearch = ""
                                                showDoctorFeeSuggestions = false
                                            }) {
                                                Icon(Icons.Filled.Clear, contentDescription = "Clear doctor search", tint = GlossNavy)
                                            }
                                        } else {
                                            Icon(Icons.Filled.Tune, contentDescription = null, tint = GlossRoyalBlue)
                                        }
                                    },
                                    singleLine = true,
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Color.Transparent,
                                        unfocusedBorderColor = Color.Transparent,
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent
                                    ),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .onFocusChanged { if (it.isFocused) showDoctorFeeSuggestions = true }
                                        .testTag("reception_doctor_fee_search")
                                )
                            }

                            AnimatedVisibility(visible = showDoctorFeeSuggestions && doctorFeeSuggestions.isNotEmpty()) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = Color.White,
                                    border = BorderStroke(1.dp, GlossSkyBlue.copy(alpha = 0.55f)),
                                    shadowElevation = 4.dp,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "Suggested Doctors & Clinics",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = GlossRoyalBlue,
                                                fontWeight = FontWeight.Bold
                                            )
                                            TextButton(
                                                onClick = { showDoctorFeeSuggestions = false },
                                                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 0.dp)
                                            ) {
                                                Text("Close", fontSize = 11.5.sp, maxLines = 1, softWrap = false)
                                            }
                                        }
                                        doctorFeeSuggestions.forEach { sug ->
                                            val icon = when (sug.type) {
                                                SearchSuggestionType.DOCTOR -> Icons.Filled.MedicalServices
                                                SearchSuggestionType.CLINIC -> Icons.Filled.Storefront
                                                SearchSuggestionType.HOSPITAL -> Icons.Filled.LocalHospital
                                                else -> Icons.Filled.Category
                                            }
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(10.dp))
                                                    .clickable {
                                                        showDoctorFeeSuggestions = false
                                                        val doc = sug.doctorId?.let { id -> uiState.adminDoctors.find { it.id == id } }
                                                        if (doc != null) {
                                                            editingDoctor = doc
                                                        } else {
                                                            feeSearch = sug.query
                                                        }
                                                    }
                                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(icon, contentDescription = null, tint = GlossRoyalBlue, modifier = Modifier.size(18.dp))
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(sug.title, style = MaterialTheme.typography.labelLarge, color = GlossNavy, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                    Text(sug.subtitle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                }
                                                StatusPill(sug.type.badgeLabel, GlossMintSoft, GlossGreenDeep)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Royal Blue Pill Section Banner: "Doctor Consultation Fees (12)" (Image 6)
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = Color.Transparent,
                                modifier = Modifier
                                    .shadow(8.dp, RoundedCornerShape(50), spotColor = GlossRoyalBlue)
                                    .clip(RoundedCornerShape(50))
                                    .background(Brush.horizontalGradient(listOf(GlossRoyalBlue, GlossBrightBlue)))
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = buildAnnotatedString {
                                            withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                                append("Doctor Consultation Fees ")
                                            }
                                            withStyle(SpanStyle(color = GlossGold, fontWeight = FontWeight.ExtraBold)) {
                                                append("(${filteredDoctors.size})")
                                            }
                                        },
                                        style = MaterialTheme.typography.titleSmall,
                                        maxLines = 1,
                                        softWrap = false
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(2.5.dp)
                                    .background(Brush.horizontalGradient(listOf(GlossSkyBlue, Color.Transparent)))
                            )
                        }
                    }

                    // 3D Doctor Fee Cards (Exact match to Image 6!)
                    itemsIndexed(filteredDoctors, key = { _, it -> it.id }) { idx, doc ->
                        Reception3DDoctorFeeCard(
                            doc = doc,
                            index = idx,
                            onEditFee = { editingDoctor = doc }
                        )
                    }

                    // Today's OPD Queue Visit Fees
                    item { SectionHeader("Today's OPD Visit Fees (${uiState.opdQueue.size})") }
                    items(uiState.opdQueue, key = { it.appointmentId }) { apt ->
                        MediCareCard(modifier = Modifier.fillMaxWidth(), glowColor = GlossSkyBlue) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        StatusPill(apt.tokenNumber, GlossMintSoft, GlossGreenDeep)
                                        Text(apt.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlossNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text("${apt.department} • ${apt.timeSlot}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Spacer(modifier = Modifier.height(4.dp))
                                    val paid = apt.paymentStatus.startsWith("Paid", ignoreCase = true)
                                    StatusPill(
                                        text = apt.paymentStatus,
                                        containerColor = if (paid) GlossLimeChip else GlossAmberSoft,
                                        contentColor = if (paid) GlossGreenDeep else GlossAmberAccent
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Glossy3DGreenButton(
                                    text = "Edit Fee",
                                    icon = Icons.Filled.Edit,
                                    onClick = { editingOpdItem = apt },
                                    modifier = Modifier.testTag("edit_opd_fee_${apt.appointmentId}")
                                )
                            }
                        }
                    }

                    // Bottom Wave Tagline Banner (Image 6: "Better Care... Healthier Tomorrow...")
                    item {
                        Spacer(modifier = Modifier.height(4.dp))
                        MedicalWaveEkgFooter(
                            taglineFirst = "Better Care...",
                            taglineSecond = "Healthier Tomorrow...",
                            showTagline = true
                        )
                    }
                }
            }

            else -> {
                // TAB 2: PRESCRIPTION IMAGE UPLOAD & PDF LIST
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        MediCareCard(modifier = Modifier.fillMaxWidth(), glowColor = GlossPurpleAccent) {
                            Text("Upload Prescription Image", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = GlossNavy)
                            Text(
                                "Select a patient and upload a handwritten or printed prescription photo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            if (uiState.opdQueue.isNotEmpty()) {
                                Text("Quick Select Queue Patient", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, color = GlossNavy)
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
                                label = { Text("Diagnosis / Prescription Label") },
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
                                subtitle = "Capture with Camera or choose from Gallery",
                                currentImagePath = rxImagePath,
                                testTagPrefix = "reception_rx_photo",
                                onImageSaved = { rxImagePath = it },
                                onClearImage = { rxImagePath = "" },
                                onError = onToast
                            )

                            Spacer(modifier = Modifier.height(14.dp))
                            Glossy3DGreenButton(
                                text = "Save Uploaded Prescription",
                                icon = Icons.Filled.CloudUpload,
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
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("reception_save_rx_button")
                            )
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
                                    Text("${rx.patientName} • ${rx.id}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlossNavy, maxLines = 1, overflow = TextOverflow.Ellipsis)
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
                                shape = RoundedCornerShape(12.dp),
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

    // Exact Image 7: 3D Glowing Edit Consultation Fee Modal Dialog!
    editingDoctor?.let { doc ->
        Reception3DEditFeeDialog(
            doctor = doc,
            onDismiss = { editingDoctor = null },
            onSave = { newFee ->
                onUpdateDoctorFee(doc.id, newFee)
                editingDoctor = null
            },
            onError = onToast
        )
    }

    // Edit OPD Visit Fee Dialog
    editingOpdItem?.let { apt ->
        val existingDigits = apt.paymentStatus.filter { it.isDigit() }.ifBlank { uiState.doctorProfile.consultationFeeInr.toString() }
        var feeInput by remember(apt.appointmentId) { mutableStateOf(existingDigits) }
        var isPaid by remember(apt.appointmentId) { mutableStateOf(apt.paymentStatus.startsWith("Paid", ignoreCase = true)) }

        AlertDialog(
            onDismissRequest = { editingOpdItem = null },
            title = { Text("Edit OPD Visit Fee", fontWeight = FontWeight.Bold, color = GlossNavy) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${apt.patientName} (${apt.tokenNumber})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = GlossRoyalBlue)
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
                Glossy3DGreenButton(
                    text = "Update Fee",
                    icon = Icons.Filled.Save,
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
                )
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

/**
 * 3D OPD Patient Record Card matching Images 4 & 5!
 */
@Composable
private fun Reception3DOpdPatientCard(
    apt: DoctorOpdItem,
    index: Int,
    onClick: () -> Unit
) {
    val stripeColor = when (apt.status) {
        QueueStatus.COMPLETED -> GlossGreenBright
        QueueStatus.IN_CONSULTATION -> GlossPurpleAccent
        QueueStatus.WAITING, QueueStatus.CALLED -> if (index % 2 == 0) GlossBrightBlue else GlossAmberAccent
        else -> MediDanger
    }
    val tokenBg = when (index % 4) {
        0 -> GlossMintSoft
        1 -> GlossAmberSoft
        2 -> GlossPurpleSoft
        else -> GlossLimeChip
    }
    val tokenText = when (index % 4) {
        0 -> GlossGreenDeep
        1 -> GlossAmberAccent
        2 -> GlossPurpleAccent
        else -> GlossGreenDeep
    }
    val paid = apt.paymentStatus.startsWith("Paid", ignoreCase = true)
    val avatarRes = when {
        apt.gender.equals("Female", ignoreCase = true) -> R.drawable.img_doctor_female_1795682686867
        index % 2 == 0 -> R.drawable.img_patient_avatar_1795682686994
        else -> R.drawable.img_doctor_male_1795682686374
    }

    MediCareCard(
        onClick = onClick,
        glowColor = stripeColor,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("reception_opd_record_${apt.appointmentId}")
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // Left colored 3D accent stripe (Image 5)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(
                        Brush.verticalGradient(listOf(stripeColor, stripeColor.copy(alpha = 0.55f)))
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Circular Glowing Avatar with live dot (Images 4 & 5)
                Box(modifier = Modifier.size(62.dp)) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = apt.patientName,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .shadow(6.dp, CircleShape, spotColor = stripeColor)
                            .clip(CircleShape)
                            .border(2.dp, stripeColor.copy(alpha = 0.7f), CircleShape)
                    )
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .padding(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .clip(CircleShape)
                                .background(if (paid) GlossGreenBright else GlossAmberAccent)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    // Top Row: Token pill + Status pill
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = tokenBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, tokenText.copy(alpha = 0.35f))
                        ) {
                            Text(
                                text = apt.tokenNumber,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = tokenText,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                maxLines = 1,
                                softWrap = false
                            )
                        }

                        val (stBg, stFg, stIcon) = when (apt.status) {
                            QueueStatus.COMPLETED -> Triple(GlossLimeChip, GlossGreenDeep, Icons.Filled.CheckCircle)
                            QueueStatus.IN_CONSULTATION -> Triple(Color(0xFFDCEEFF), GlossRoyalBlue, Icons.Filled.MedicalServices)
                            QueueStatus.CANCELLED, QueueStatus.SKIPPED -> Triple(MediDangerBg, MediDanger, Icons.Filled.Cancel)
                            else -> Triple(GlossAmberSoft, GlossAmberAccent, Icons.Filled.HourglassBottom)
                        }
                        Surface(
                            color = stBg,
                            shape = RoundedCornerShape(50),
                            border = BorderStroke(0.8.dp, stFg.copy(alpha = 0.35f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            ) {
                                Icon(stIcon, contentDescription = null, tint = stFg, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = apt.status.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = stFg,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    // Patient Name
                    Text(
                        text = apt.patientName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlossNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Age • Gender • Blood • Phone
                    Text(
                        text = "${apt.age}y • ${apt.gender} • ${apt.bloodGroup} • ${apt.phone}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    // Red Heart + Dept • Time • Reason
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = MediDanger, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "${apt.department} • ${apt.timeSlot} • ${apt.reason}",
                            style = MaterialTheme.typography.bodySmall,
                            color = GlossNavy,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.height(2.dp))

                    // Bottom Row: Paid/Fee Pill + Glossy Sky-Blue "View & Edit >" Button
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = if (paid) GlossLimeChip else GlossAmberSoft,
                            shape = RoundedCornerShape(50)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            ) {
                                Icon(
                                    if (paid) Icons.Filled.CheckCircle else Icons.Filled.Payments,
                                    contentDescription = null,
                                    tint = if (paid) GlossGreenDeep else GlossAmberAccent,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = apt.paymentStatus,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (paid) GlossGreenDeep else GlossAmberAccent,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }

                        ViewAndEditPillButton(onClick = onClick)
                    }
                }
            }
        }
    }
}

@Composable
private fun ViewAndEditPillButton(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(50),
        color = Color(0xFFDCEEFF),
        border = BorderStroke(1.dp, GlossBrightBlue.copy(alpha = 0.45f)),
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        ) {
            Icon(Icons.Filled.Edit, contentDescription = null, tint = GlossRoyalBlue, modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "View & Edit",
                style = MaterialTheme.typography.labelSmall,
                color = GlossRoyalBlue,
                fontWeight = FontWeight.ExtraBold,
                maxLines = 1,
                softWrap = false
            )
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = GlossRoyalBlue, modifier = Modifier.size(15.dp))
        }
    }
}

/**
 * 3D Doctor Consultation Fee Card matching Image 6!
 */
@Composable
private fun Reception3DDoctorFeeCard(
    doc: Doctor,
    index: Int,
    onEditFee: () -> Unit
) {
    val stripeColor = when (index % 3) {
        0 -> GlossBrightBlue
        1 -> GlossPurpleAccent
        else -> GlossGreenBright
    }
    val photoBg = when (index % 3) {
        0 -> Color(0xFFCDE9FF)
        1 -> Color(0xFFE7DCFF)
        else -> Color(0xFFC5F7E0)
    }
    val avatarRes = if (isFemaleDoctorName(doc.name)) {
        R.drawable.img_doctor_female_1795682686867
    } else {
        R.drawable.img_doctor_male_1795682686374
    }

    MediCareCard(
        glowColor = stripeColor,
        contentPadding = PaddingValues(0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Min)) {
            // Left colored 3D accent edge (Image 6)
            Box(
                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(Brush.verticalGradient(listOf(stripeColor, stripeColor.copy(alpha = 0.55f))))
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Rounded-square Doctor Portrait inside pastel tile (Image 6)
                Box(
                    modifier = Modifier
                        .size(width = 72.dp, height = 82.dp)
                        .shadow(5.dp, RoundedCornerShape(16.dp), spotColor = stripeColor)
                        .clip(RoundedCornerShape(16.dp))
                        .background(photoBg)
                        .border(1.2.dp, Color.White, RoundedCornerShape(16.dp))
                ) {
                    Image(
                        painter = painterResource(id = avatarRes),
                        contentDescription = doc.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Text(
                        text = doc.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = GlossNavy,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "${doc.specialization} • ${doc.department}",
                        style = MaterialTheme.typography.bodySmall,
                        color = GlossGreenDeep,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = MediDanger, modifier = Modifier.size(13.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = doc.clinicName.ifBlank { doc.hospitalName },
                            style = MaterialTheme.typography.labelSmall,
                            color = GlossNavy.copy(alpha = 0.8f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.dp))

                // Right Column: Lime-Green Fee Badge + Glossy 3D Green "Edit Fee" Button (Image 6)
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        color = GlossLimeChip,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, GlossGreenBright.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "₹${doc.consultationFeeInr}",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = GlossGreenDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                            maxLines = 1,
                            softWrap = false
                        )
                    }

                    Box(
                        modifier = Modifier
                            .shadow(7.dp, RoundedCornerShape(14.dp), spotColor = GlossGreenBright)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Brush.horizontalGradient(listOf(GlossGreenBright, GlossGreenDeep)))
                            .border(1.dp, Color.White.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .clickable(onClick = onEditFee)
                            .padding(horizontal = 12.dp, vertical = 8.dp)
                            .testTag("edit_doctor_fee_${doc.id}")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Edit, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Edit Fee",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}
