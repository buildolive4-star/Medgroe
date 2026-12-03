package com.example.ui.doctor

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.components.DoctorAvatar
import com.example.ui.components.LocalPrescriptionImage
import com.example.ui.components.PrescriptionUploadSourceDialog
import com.example.ui.components.rememberPrescriptionPhotoPicker
import com.example.ui.theme.*
import com.example.util.SmartSearchEngine
import com.example.viewmodel.HmsSuiteUiState
import kotlin.random.Random

/**
 * Exact Image 4: All-in-One Single-Page E-Prescription Builder!
 * Everything on one cohesive glossy 3D screen: OPD Queue picker, Patient & Diagnosis,
 * Prescribed Medicines (+ quick add), Lab Recommendations, Clinical Advice,
 * Follow-up Schedule chips, Photo Upload CTA, and Save & Preview CTA!
 */
@Composable
fun DoctorEPrescriptionScreen(
    uiState: HmsSuiteUiState,
    initialPatientId: String? = null,
    onOpenDrawer: (() -> Unit)?,
    onSaveAndPreview: (DoctorPrescriptionRecord) -> Unit,
    onToast: (String) -> Unit
) {
    val doc = uiState.doctorProfile
    val queuePatients = uiState.opdQueue
    val preselected = remember(initialPatientId, queuePatients) {
        queuePatients.find { it.appointmentId == initialPatientId || it.patientId == initialPatientId }
            ?: queuePatients.firstOrNull()
    }

    var selectedPatId by remember(preselected?.patientId) { mutableStateOf(preselected?.patientId ?: "PAT-MC-2026-4819") }
    var patientName by remember(preselected?.patientName) { mutableStateOf(preselected?.patientName ?: "Deepak V") }
    var ageGender by remember(preselected) {
        mutableStateOf(
            if (preselected != null) "${preselected.age} yrs / ${preselected.gender}" else "34 yrs / Male"
        )
    }
    var diagnosis by remember(preselected?.reason) {
        mutableStateOf(preselected?.reason?.takeIf { it.isNotBlank() } ?: "Controlled Essential Hypertension")
    }
    var symptoms by remember(preselected?.reason) {
        mutableStateOf(preselected?.reason ?: "OPD Cardiac Follow-up Consultation")
    }
    var labRec by remember { mutableStateOf("Fasting Lipid Profile, HbA1c") }
    var advice by remember { mutableStateOf("Hydrate well, take prescribed dose on time, report any new symptoms.") }
    var followUp by remember(preselected?.followUpDate) {
        mutableStateOf(preselected?.followUpDate?.takeIf { it.isNotBlank() } ?: "26 Dec 2026")
    }

    val medicines = remember {
        mutableStateListOf(
            MedicineItem("Telma 40 (Telmisartan)", "40 mg", true, false, false, "After breakfast", "30 Days"),
            MedicineItem("Rosuvas 5", "5 mg", false, false, true, "After dinner", "30 Days")
        )
    }

    var showAddMedForm by remember { mutableStateOf(false) }
    var medSearchQuery by remember { mutableStateOf("") }
    var showMedSuggestions by remember { mutableStateOf(false) }
    var newMedName by remember { mutableStateOf("") }
    var newDosage by remember { mutableStateOf("1 Tab") }
    var newDuration by remember { mutableStateOf("15 Days") }
    var newTiming by remember { mutableStateOf("After food") }
    var mMorning by remember { mutableStateOf(true) }
    var mAfternoon by remember { mutableStateOf(false) }
    var mNight by remember { mutableStateOf(true) }
    var attachedImagePath by remember { mutableStateOf("") }
    var showUploadSourceDialog by remember { mutableStateOf(false) }

    val quickMedSuggestions = remember(medSearchQuery) {
        SmartSearchEngine.buildMedicineSuggestions(medSearchQuery, maxResults = 6)
    }
    val formMedSuggestions = remember(newMedName) {
        if (newMedName.trim().length >= 1) {
            SmartSearchEngine.buildMedicineSuggestions(newMedName, maxResults = 4)
        } else {
            emptyList()
        }
    }

    val photoPicker = rememberPrescriptionPhotoPicker(
        onImageSaved = { path ->
            attachedImagePath = path
            onToast("Prescription photo attached")
        },
        onError = { err -> onToast(err) }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Curved E-Prescription Builder Hero (Exact Image 4 + Hospital 3D Sticker!)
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
                            contentDescription = "Open Doctor Drawer",
                            onClick = onOpenDrawer
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                    }
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("E-Prescription ")
                                }
                                withStyle(SpanStyle(color = DocCyanBright, fontWeight = FontWeight.ExtraBold)) {
                                    append("Builder")
                                }
                            },
                            fontSize = 20.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Smart • Fast • Digital",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.88f)
                        )
                    }
                    Doctor3DCircularIconButton(
                        icon = Icons.Filled.Notifications,
                        contentDescription = "Alerts",
                        badgeCount = uiState.notifications.count { !it.isRead }.coerceAtLeast(1),
                        onClick = { onToast("All prescription alerts synced") }
                    )
                }

                // Doctor Info + Hospital 3D Sticker Row (Exact Image 4!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .shadow(10.dp, CircleShape, spotColor = DocCyanBright)
                            .clip(CircleShape)
                            .border(2.dp, DocCyanBright, CircleShape)
                    ) {
                        DoctorAvatar(isFemale = false, contentDescription = doc.fullName, size = 56.dp)
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = doc.fullName,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${doc.department} • ${doc.registrationNumber}",
                            style = MaterialTheme.typography.labelSmall,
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
                        resId = R.drawable.sticker_doc_hospital,
                        contentDescription = "MediCare Hospital",
                        size = 64.dp
                    )
                }

                // Status Strip (Exact Image 4)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0x66042B5E),
                        border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.55f))
                    ) {
                        Text(
                            text = "● OPD LIVE  |  On Duty  |  Morning OPD",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = DocHeroTeal.copy(alpha = 0.55f),
                        border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.7f))
                    ) {
                        Text(
                            text = "Sync (${queuePatients.size}) ↻",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        // 2. Quick OPD Queue Selector (Tap any patient -> populates E-Rx instantly!)
        if (queuePatients.isNotEmpty()) {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DocHeroDeep, DocHeroMid)))
                        .padding(horizontal = 14.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                        Icon(Icons.Filled.Groups, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text("OPD Queue • Tap to Select", style = MaterialTheme.typography.labelLarge, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    }
                    Text("${queuePatients.size} active", style = MaterialTheme.typography.labelSmall, color = DocMintNeon, fontWeight = FontWeight.Bold)
                }

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(queuePatients, key = { it.appointmentId }) { q ->
                        val isSel = selectedPatId == q.patientId
                        val digits = q.tokenNumber.substringAfter("-", q.tokenNumber)
                        Surface(
                            onClick = {
                                selectedPatId = q.patientId
                                patientName = q.patientName
                                ageGender = "${q.age} yrs / ${q.gender}"
                                diagnosis = q.reason.ifBlank { "OPD Consultation" }
                                symptoms = "BP ${q.lastBp} • SpO2 ${q.lastSpo2} • ${q.reason}"
                                followUp = q.followUpDate.ifBlank { "After 7 Days" }
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSel) Color(0xFFD8F6FF) else Color(0xFFF7FBFF),
                            border = BorderStroke(if (isSel) 1.6.dp else 1.dp, if (isSel) DocHeroMid else Color(0xFFCCE4F7)),
                            shadowElevation = if (isSel) 6.dp else 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(if (isSel) DocHeroMid else Color(0xFFCFFAFE))
                                        .padding(horizontal = 8.dp, vertical = 5.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "OPD $digits",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (isSel) Color.White else DocHeroDeep,
                                        fontWeight = FontWeight.ExtraBold
                                    )
                                }
                                Column {
                                    Text(
                                        text = q.patientName,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = DocNavyInk,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "BP ${q.lastBp} • ${q.status.label}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 10.sp,
                                        color = DocSlateText,
                                        maxLines = 1
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. Patient & Diagnosis Card (Exact Image 4)
        Doctor3DGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFDBEAFE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Person, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(18.dp))
                }
                Text("Patient & Diagnosis", style = MaterialTheme.typography.titleMedium, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
            }
            Spacer(modifier = Modifier.height(10.dp))
            OutlinedTextField(
                value = patientName,
                onValueChange = { patientName = it },
                label = { Text("Patient Name") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = diagnosis,
                onValueChange = { diagnosis = it },
                label = { Text("Primary Diagnosis") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = symptoms,
                onValueChange = { symptoms = it },
                label = { Text("Symptoms / Clinical Notes") },
                maxLines = 2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // 4. Prescribed Medicines Card (Exact Image 4 + Medicine Pack & Medicine Pill 3D Stickers!)
        Doctor3DGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            cornerRadius = 20.dp,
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
                    Icon(Icons.Filled.Medication, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                    Text(
                        text = "Prescribed Medicines (${medicines.size})",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                Surface(
                    onClick = { showAddMedForm = !showAddMedForm },
                    shape = RoundedCornerShape(50),
                    color = DocMintNeon.copy(alpha = 0.25f),
                    border = BorderStroke(1.dp, DocMintNeon)
                ) {
                    Text(
                        text = if (showAddMedForm) "Close" else "+ Add Med",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Live Medicine Search & Instant Autocomplete Suggestions
                OutlinedTextField(
                    value = medSearchQuery,
                    onValueChange = {
                        medSearchQuery = it
                        showMedSuggestions = true
                    },
                    placeholder = {
                        Text(
                            text = "Search medicine (e.g. Dolo, Telma, Pan 40)...",
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = "Search medicines", tint = DocHeroMid, modifier = Modifier.size(20.dp))
                    },
                    trailingIcon = {
                        if (medSearchQuery.isNotEmpty() || showMedSuggestions) {
                            IconButton(onClick = {
                                medSearchQuery = ""
                                showMedSuggestions = false
                            }) {
                                Icon(Icons.Filled.Close, contentDescription = "Close medicine suggestions", modifier = Modifier.size(18.dp))
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color(0xFFF6FBFF),
                        unfocusedContainerColor = Color(0xFFF6FBFF),
                        focusedBorderColor = DocHeroMid,
                        unfocusedBorderColor = Color(0xFFBAE6FD)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .onFocusChanged { focus -> if (focus.isFocused) showMedSuggestions = true }
                        .testTag("doctor_medicine_search_input")
                )

                AnimatedVisibility(visible = showMedSuggestions && quickMedSuggestions.isNotEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color(0xFFF3F9FF))
                            .border(1.dp, Color(0xFF93C5FD), RoundedCornerShape(14.dp))
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (medSearchQuery.isBlank()) "Suggested Medicines (Tap to Add)" else "Matching Medicines (${quickMedSuggestions.size})",
                            style = MaterialTheme.typography.labelSmall,
                            color = DocHeroDeep,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 4.dp)
                        )
                        quickMedSuggestions.forEach { entry ->
                            Surface(
                                onClick = {
                                    medicines.add(
                                        MedicineItem(
                                            name = entry.name,
                                            dosage = entry.defaultDosage,
                                            morning = entry.morning,
                                            afternoon = entry.afternoon,
                                            night = entry.night,
                                            timingNote = entry.timingNote,
                                            duration = entry.defaultDuration
                                        )
                                    )
                                    medSearchQuery = ""
                                    showMedSuggestions = false
                                    onToast("Added ${entry.name} to prescription")
                                },
                                shape = RoundedCornerShape(12.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("doctor_med_suggestion_${entry.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Filled.Medication, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = entry.name,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = DocNavyInk,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${entry.commonUse} • ${entry.defaultDosage} • ${entry.defaultDuration}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = DocSlateText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFD1FAE5)
                                    ) {
                                        Text(
                                            text = "+ Add",
                                            color = Color(0xFF065F46),
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            maxLines = 1,
                                            softWrap = false,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top
                ) {
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_medicine_pack,
                        contentDescription = "Medicines Pack",
                        size = 72.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        medicines.forEachIndexed { idx, med ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color(0xFFF4FAFF))
                                    .border(1.dp, Color(0xFFD0E9FA), RoundedCornerShape(14.dp))
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "${idx + 1}. ${med.name} (${med.dosage})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = DocNavyInk,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = Color(0xFFE0F2FE),
                                        border = BorderStroke(1.dp, Color(0xFF7DD3FC))
                                    ) {
                                        Text(
                                            text = "${if (med.morning) "1" else "0"}-${if (med.afternoon) "1" else "0"}-${if (med.night) "1" else "0"} • ${med.timingNote} • ${med.duration}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 10.sp,
                                            color = DocHeroDeep,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = { medicines.removeAt(idx) },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Delete, contentDescription = "Remove medicine", tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                if (showAddMedForm) {
                    HorizontalDivider(color = Color(0xFFD5E9F8))
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Doctor3DSticker(
                            resId = R.drawable.sticker_doc_medicine_pill,
                            contentDescription = "Add Medicine",
                            size = 42.dp
                        )
                        Text("Add New Medicine", style = MaterialTheme.typography.labelLarge, color = DocHeroDeep, fontWeight = FontWeight.ExtraBold)
                    }
                    OutlinedTextField(
                        value = newMedName,
                        onValueChange = { newMedName = it },
                        label = { Text("Medicine Name & Strength") },
                        placeholder = { Text("e.g., Ecosprin 75mg") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (formMedSuggestions.isNotEmpty()) {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(formMedSuggestions, key = { it.id }) { suggestion ->
                                SuggestionChip(
                                    onClick = {
                                        newMedName = suggestion.name
                                        newDosage = suggestion.defaultDosage
                                        newDuration = suggestion.defaultDuration
                                        newTiming = suggestion.timingNote
                                        mMorning = suggestion.morning
                                        mAfternoon = suggestion.afternoon
                                        mNight = suggestion.night
                                    },
                                    label = {
                                        Text(
                                            text = suggestion.name,
                                            maxLines = 1,
                                            softWrap = false,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = newDosage, onValueChange = { newDosage = it }, label = { Text("Dosage") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = newDuration, onValueChange = { newDuration = it }, label = { Text("Duration") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = mMorning, onClick = { mMorning = !mMorning }, label = { Text("Morning", maxLines = 1, softWrap = false) })
                        FilterChip(selected = mAfternoon, onClick = { mAfternoon = !mAfternoon }, label = { Text("Afternoon", maxLines = 1, softWrap = false) })
                        FilterChip(selected = mNight, onClick = { mNight = !mNight }, label = { Text("Night", maxLines = 1, softWrap = false) })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        FilterChip(selected = newTiming == "Before food", onClick = { newTiming = "Before food" }, label = { Text("Before food", maxLines = 1, softWrap = false) })
                        FilterChip(selected = newTiming == "After food", onClick = { newTiming = "After food" }, label = { Text("After food", maxLines = 1, softWrap = false) })
                    }
                    DoctorGlossyPillButton(
                        text = "Add to Prescription",
                        icon = Icons.Filled.Add,
                        gradient = listOf(DocHeroMid, DocHeroTeal),
                        onClick = {
                            if (newMedName.isBlank()) {
                                onToast("Enter a medicine name first")
                            } else {
                                medicines.add(MedicineItem(newMedName.trim(), newDosage, mMorning, mAfternoon, mNight, newTiming, newDuration))
                                newMedName = ""
                                showAddMedForm = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 5. Two-Column Lab Recommendations (Purple Header) & Clinical Advice (Emerald Header + Pharmacy Sticker)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Doctor3DGlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(Color(0xFF6D28D9), Color(0xFF7C3AED))))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Science, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Text("Lab Tests", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(
                        value = labRec,
                        onValueChange = { labRec = it },
                        textStyle = MaterialTheme.typography.bodySmall,
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Doctor3DGlassCard(
                modifier = Modifier.weight(1f),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DocEmeraldBtnStart, DocHeroTeal)))
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, tint = DocGoldHighlight, modifier = Modifier.size(16.dp))
                    Text("Clinical Advice", style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1)
                }
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = advice,
                        onValueChange = { advice = it },
                        textStyle = MaterialTheme.typography.bodySmall,
                        minLines = 2,
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // 6. Follow-up Schedule Glossy Cyan Bar + Pharmacy 3D Sticker (Exact Image 4!)
        Doctor3DGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            tintColors = listOf(Color(0xF0CFFAFE), Color(0xF0E0F2FE)),
            borderColor = Color(0xFF38BDF8),
            cornerRadius = 20.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Filled.CalendarMonth, contentDescription = null, tint = DocHeroDeep, modifier = Modifier.size(20.dp))
                    Text("Follow-up Schedule", style = MaterialTheme.typography.titleSmall, color = DocHeroDeep, fontWeight = FontWeight.ExtraBold)
                }
                Doctor3DSticker(
                    resId = R.drawable.sticker_doc_pharmacy,
                    contentDescription = "Pharmacy Sync",
                    size = 40.dp
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(listOf("After 3 Days", "After 7 Days", "After 15 Days", "After 1 Month")) { preset ->
                    val active = followUp.equals(preset, ignoreCase = true)
                    Surface(
                        onClick = { followUp = preset },
                        shape = RoundedCornerShape(50),
                        color = if (active) DocHeroMid else Color.White,
                        border = BorderStroke(1.dp, if (active) Color.White else Color(0xFF93C5FD)),
                        shadowElevation = 2.dp
                    ) {
                        Text(
                            text = preset,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) Color.White else DocNavyInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = followUp,
                onValueChange = { followUp = it },
                label = { Text("Follow-up Date") },
                trailingIcon = { Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = DocEmeraldBtnStart) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Attached Prescription Photo Preview (if user picked an image)
        if (attachedImagePath.isNotBlank()) {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 18.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Attached Prescription Image", style = MaterialTheme.typography.labelLarge, color = DocNavyInk, fontWeight = FontWeight.Bold)
                    TextButton(onClick = { attachedImagePath = "" }) {
                        Text("Remove", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold)
                    }
                }
                LocalPrescriptionImage(
                    imagePath = attachedImagePath,
                    contentDescription = "Attached Prescription Photo",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                )
            }
        }

        // 7. Prescription Photo Attachment Strip (Camera & Gallery directly accessible)
        Doctor3DGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            cornerRadius = 18.dp,
            contentPadding = PaddingValues(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Upload Prescription Photo",
                    style = MaterialTheme.typography.titleSmall,
                    color = DocNavyInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (photoPicker.isProcessing) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = DocHeroMid)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                DoctorGlossyPillButton(
                    text = "Camera",
                    icon = Icons.Filled.PhotoCamera,
                    gradient = listOf(DocHeroMid, DocHeroTeal),
                    height = 44.dp,
                    enabled = !photoPicker.isProcessing,
                    onClick = photoPicker.launchCamera,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doctor_erx_camera_upload_btn")
                )
                DoctorGlossyPillButton(
                    text = "Gallery",
                    icon = Icons.Filled.PhotoLibrary,
                    gradient = listOf(Color.White, Color(0xFFF0F9FF)),
                    textColor = DocHeroDeep,
                    borderColor = Color(0xFF7DD3FC),
                    height = 44.dp,
                    enabled = !photoPicker.isProcessing,
                    onClick = photoPicker.launchGallery,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("doctor_erx_photo_upload_btn")
                )
            }
        }

        // 8. Bottom Side-by-Side Glossy 3D Pill Buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            DoctorGlossyPillButton(
                text = if (attachedImagePath.isBlank()) "Upload Photo" else "Change Photo",
                icon = Icons.Filled.CameraAlt,
                gradient = listOf(DocHeroMid, DocHeroTeal),
                height = 50.dp,
                onClick = { showUploadSourceDialog = true },
                modifier = Modifier
                    .weight(1f)
                    .testTag("doctor_erx_photo_chooser_btn")
            )
            DoctorGlossyPillButton(
                text = "Save & Preview",
                icon = Icons.Filled.Save,
                gradient = listOf(DocDarkEmrBtn, DocEmeraldBtnStart),
                height = 50.dp,
                onClick = {
                    val rx = DoctorPrescriptionRecord(
                        id = "PRES-2026-${Random.nextInt(810, 999)}",
                        patientName = patientName.ifBlank { "Patient" },
                        patientId = selectedPatId,
                        ageGender = ageGender,
                        date = "Today",
                        diagnosis = diagnosis,
                        symptoms = symptoms,
                        medicines = medicines.toList(),
                        labRecommendations = labRec,
                        advice = advice,
                        followUpDate = followUp,
                        imagePath = attachedImagePath,
                        uploadedBy = "Doctor (${uiState.doctorProfile.fullName})"
                    )
                    onSaveAndPreview(rx)
                },
                modifier = Modifier
                    .weight(1f)
                    .testTag("save_preview_erx_button")
            )
        }
    }

    if (showUploadSourceDialog) {
        PrescriptionUploadSourceDialog(
            title = "Upload Prescription Photo",
            onTakePhoto = photoPicker.launchCamera,
            onChooseGallery = photoPicker.launchGallery,
            onDismiss = { showUploadSourceDialog = false }
        )
    }
}

/**
 * Exact Image 6: Previous Medical History Screen!
 * Features deep sapphire-cyan curved header, patient switcher chips,
 * blue-tab Patient Profile Card with glowing avatar + green heart + Patient ID badge,
 * and 3 luminous expandable pastel 3D cards (Mint, Sky Blue, Lavender) featuring our 3D stickers!
 */
@Composable
fun DoctorPatientHistoryScreen(
    uiState: HmsSuiteUiState,
    initialPatientName: String? = null,
    onBack: () -> Unit
) {
    val patientNames = remember(uiState.opdQueue, uiState.consultations, uiState.doctorPrescriptions) {
        (uiState.opdQueue.map { it.patientName } +
            uiState.consultations.map { it.patientName } +
            uiState.doctorPrescriptions.map { it.patientName })
            .distinct()
            .ifEmpty { listOf("Deepak V", "Rohan Sharma") }
    }
    var selectedName by remember(initialPatientName, patientNames) {
        mutableStateOf(
            initialPatientName?.takeIf { it in patientNames } ?: patientNames.first()
        )
    }
    val opdMatch = uiState.opdQueue.find { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientConsultations = uiState.consultations.filter { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientPrescriptions = uiState.doctorPrescriptions.filter { it.patientName.equals(selectedName, ignoreCase = true) }
    val patientLabs = uiState.labOrders.filter { it.patientName.equals(selectedName, ignoreCase = true) }

    var expandConsults by remember(selectedName) { mutableStateOf(patientConsultations.isNotEmpty()) }
    var expandPrescriptions by remember(selectedName) { mutableStateOf(patientPrescriptions.isNotEmpty()) }
    var expandLabs by remember(selectedName) { mutableStateOf(patientLabs.isNotEmpty()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // 1. Curved Sapphire-Cyan Header (Exact Image 6!)
        item {
            Doctor3DCurvedHero(showEcg = true) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Doctor3DCircularIconButton(
                        icon = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        onClick = onBack,
                        containerColor = DocHeroDeep.copy(alpha = 0.6f)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Previous Medical",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "History",
                            style = MaterialTheme.typography.headlineMedium,
                            color = DocCyanBright,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = selectedName,
                            style = MaterialTheme.typography.labelLarge,
                            color = Color.White.copy(alpha = 0.9f),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .shadow(10.dp, RoundedCornerShape(16.dp), spotColor = DocCyanBright)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Brush.linearGradient(listOf(DocHeroMid, DocCyanBright)))
                            .border(1.5.dp, Color.White, RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Filled.Shield, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
                    }
                }
            }
        }

        // Patient Quick Switcher Strip
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(patientNames) { name ->
                    val active = selectedName.equals(name, ignoreCase = true)
                    Surface(
                        onClick = { selectedName = name },
                        shape = RoundedCornerShape(50),
                        color = if (active) DocHeroMid else Color.White.copy(alpha = 0.92f),
                        border = BorderStroke(1.dp, if (active) DocCyanBright else Color(0xFFBAE6FD)),
                        shadowElevation = if (active) 6.dp else 2.dp
                    ) {
                        Text(
                            text = name,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (active) Color.White else DocNavyInk,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                        )
                    }
                }
            }
        }

        // 2. Main Patient Profile Glossy 3D Card (Exact Image 6!)
        item {
            val patientIdStr = opdMatch?.patientId ?: patientConsultations.firstOrNull()?.patientId ?: "SYNC-NMSTMK"
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(0.dp)
            ) {
                // Top Blue Curved Tab Banner
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(listOf(DocHeroDeep, DocHeroMid, DocHeroTeal)))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Filled.Person, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        Text(
                            text = "$selectedName ($patientIdStr)",
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = "Patient Details >",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 10.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }

                // Body: Left Avatar + Patient ID Pill | Right Structured Key-Values
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.width(96.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .shadow(8.dp, CircleShape, spotColor = DocCyanBright)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFFCFFAFE))))
                                    .border(2.5.dp, DocCyanBright, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Person, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(42.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(DocEmeraldBtnStart)
                                    .border(1.5.dp, Color.White, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.Favorite, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Brush.horizontalGradient(listOf(DocHeroMid, DocRoyalBtnStart)))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "ID: ${patientIdStr.take(10)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontSize = 9.sp,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        HistoryKeyRow(
                            icon = Icons.Filled.Warning,
                            iconTint = Color(0xFFEF4444),
                            label = "Allergies",
                            value = opdMatch?.allergies ?: "See EMR",
                            pillBg = DocRosePillBg,
                            pillTextColor = DocRoseInk
                        )
                        HistoryKeyRow(
                            icon = Icons.Filled.MonitorHeart,
                            iconTint = DocHeroMid,
                            label = "Chronic",
                            value = opdMatch?.chronicConditions ?: "Essential Hypertension (Managed)"
                        )
                        HistoryKeyRow(
                            icon = Icons.Filled.Medication,
                            iconTint = DocEmeraldBtnStart,
                            label = "Meds",
                            value = opdMatch?.currentMedications ?: "Telmisartan 40mg OD • Vitamin D3"
                        )
                        HistoryKeyRow(
                            icon = Icons.Filled.CalendarMonth,
                            iconTint = Color(0xFF7C3AED),
                            label = "Follow-up",
                            value = opdMatch?.followUpDate ?: patientConsultations.firstOrNull()?.followUpDate ?: "26 Dec 2026",
                            pillBg = DocMintPillBg,
                            pillTextColor = DocMintInk
                        )
                    }
                }
            }
        }

        // 3. Mint-Green Past Consultations Card (Exact Image 6 + Checkup 3D Sticker!)
        item {
            HistoryCategory3DCard(
                title = "Past Consultations & Diagnoses (${patientConsultations.size})",
                subtitle = if (patientConsultations.isEmpty()) "No prior consultations recorded for $selectedName yet." else "${patientConsultations.first().primaryDiagnosis} • ${patientConsultations.first().date}",
                gradient = listOf(Color(0xFFE8FDF2), Color(0xFFC5F7DB)),
                borderColor = Color(0xFF6EE7B7),
                badgeGradient = listOf(Color(0xFF10B981), Color(0xFF059669)),
                icon = Icons.Filled.MedicalServices,
                stickerRes = R.drawable.sticker_doc_checkup,
                expanded = expandConsults,
                onToggle = { expandConsults = !expandConsults },
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                patientConsultations.forEach { c ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(c.primaryDiagnosis, style = MaterialTheme.typography.labelLarge, color = DocNavyInk, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Text(c.date, style = MaterialTheme.typography.labelSmall, color = DocEmeraldBtnStart, fontWeight = FontWeight.Bold)
                            }
                            Text("BP ${c.bp} • SpO2 ${c.spo2} • Plan: ${c.treatmentPlan}", style = MaterialTheme.typography.bodySmall, color = DocSlateText)
                            Text("Follow-up: ${c.followUpDate}", style = MaterialTheme.typography.labelSmall, color = DocHeroTeal, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // 4. Sky-Blue Previous Prescriptions Card (Exact Image 6 + Medicine Pill 3D Sticker!)
        item {
            HistoryCategory3DCard(
                title = "Previous Prescriptions (${patientPrescriptions.size})",
                subtitle = if (patientPrescriptions.isEmpty()) "No previous E-Prescriptions issued for $selectedName." else "${patientPrescriptions.first().diagnosis} (${patientPrescriptions.first().medicines.size} meds)",
                gradient = listOf(Color(0xFFEBF7FF), Color(0xFFC7E8FF)),
                borderColor = Color(0xFF7DD3FC),
                badgeGradient = listOf(Color(0xFF0EA5E9), Color(0xFF0284C7)),
                icon = Icons.Filled.Description,
                stickerRes = R.drawable.sticker_doc_medicine_pill,
                expanded = expandPrescriptions,
                onToggle = { expandPrescriptions = !expandPrescriptions },
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                patientPrescriptions.forEach { rx ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(rx.diagnosis, style = MaterialTheme.typography.labelLarge, color = DocNavyInk, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                                Text(rx.date, style = MaterialTheme.typography.labelSmall, color = DocHeroMid, fontWeight = FontWeight.Bold)
                            }
                            Text(
                                text = rx.medicines.joinToString("\n") { "• ${it.name} (${it.dosage}) — ${it.timingNote}, ${it.duration}" },
                                style = MaterialTheme.typography.bodySmall,
                                color = DocSlateText
                            )
                        }
                    }
                }
            }
        }

        // 5. Lavender-Purple Lab Orders & Reports Card (Exact Image 6 + Report 3D Sticker!)
        item {
            HistoryCategory3DCard(
                title = "Lab Orders & Reports (${patientLabs.size})",
                subtitle = if (patientLabs.isEmpty()) "No recent lab orders found for $selectedName." else "${patientLabs.first().testName} • ${patientLabs.first().date}",
                gradient = listOf(Color(0xFFF3ECFF), Color(0xFFDDD2FE)),
                borderColor = Color(0xFFC4B5FD),
                badgeGradient = listOf(Color(0xFF9333EA), Color(0xFF6D28D9)),
                icon = Icons.Filled.Science,
                stickerRes = R.drawable.sticker_doc_report,
                expanded = expandLabs,
                onToggle = { expandLabs = !expandLabs },
                modifier = Modifier.padding(horizontal = 14.dp)
            ) {
                patientLabs.forEach { lab ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.9f),
                        border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text("${lab.testName} (${lab.date})", style = MaterialTheme.typography.labelLarge, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                            Text(
                                text = lab.summary,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (lab.isAbnormal) DocRoseInk else DocMintInk,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 6. Glowing ECG Priority Footer (Exact Image 6!)
        item {
            DoctorPriorityFooter(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }
}

@Composable
private fun HistoryKeyRow(
    icon: ImageVector,
    iconTint: Color,
    label: String,
    value: String,
    pillBg: Color? = null,
    pillTextColor: Color = DocNavyInk
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$label:",
            style = MaterialTheme.typography.labelSmall,
            color = DocSlateText,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.width(62.dp),
            maxLines = 1
        )
        if (pillBg != null) {
            Surface(
                shape = RoundedCornerShape(50),
                color = pillBg
            ) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelSmall,
                    color = pillTextColor,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        } else {
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall,
                color = DocNavyInk,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HistoryCategory3DCard(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    borderColor: Color,
    badgeGradient: List<Color>,
    icon: ImageVector,
    stickerRes: Int,
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    expandedContent: @Composable ColumnScope.() -> Unit
) {
    Doctor3DGlassCard(
        modifier = modifier.fillMaxWidth(),
        onClick = onToggle,
        tintColors = gradient,
        borderColor = borderColor,
        cornerRadius = 22.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(6.dp, CircleShape, spotColor = badgeGradient.first().copy(alpha = 0.45f))
                    .clip(CircleShape)
                    .background(Brush.linearGradient(badgeGradient))
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(24.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    color = DocNavyInk,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 2
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = DocSlateText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Doctor3DSticker(resId = stickerRes, contentDescription = title, size = 48.dp)
            Spacer(modifier = Modifier.width(4.dp))
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(DocHeroDeep),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ChevronRight,
                    contentDescription = "Expand",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
        if (expanded) {
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp), content = expandedContent)
        }
    }
}
