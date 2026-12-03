package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Doctor
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.SmartSearchEngine
import com.example.viewmodel.MediCareUiState

// Screen 6: Doctor Search
@Composable
fun DoctorSearchScreen(
    uiState: MediCareUiState,
    initialQuery: String = "",
    onBack: () -> Unit,
    onDoctorClick: (String) -> Unit,
    onBookDoctor: (String) -> Unit
) {
    val departments = remember(uiState.doctors) {
        listOf("All") + uiState.doctors.map { it.department }.distinct()
    }
    val initialMatchedDept = remember(initialQuery, departments) {
        departments.firstOrNull { it != "All" && it.equals(initialQuery.trim(), ignoreCase = true) }
    }
    var searchQuery by remember(initialQuery, initialMatchedDept) {
        mutableStateOf(if (initialMatchedDept != null) "" else initialQuery)
    }
    var showSuggestions by remember { mutableStateOf(false) }
    var selectedDepartment by remember(initialMatchedDept) {
        mutableStateOf(initialMatchedDept ?: "All")
    }
    var availableTodayOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf("Default") }

    val suggestions = remember(uiState.doctors, searchQuery) {
        SmartSearchEngine.buildSuggestions(
            doctors = uiState.doctors,
            rawQuery = searchQuery,
            maxSuggestions = 8,
            includeMedicines = true
        )
    }

    val filteredDoctors = remember(uiState.doctors, searchQuery, selectedDepartment, availableTodayOnly, sortOption, uiState.detectedLocation) {
        val base = SmartSearchEngine.filterDoctors(
            doctors = uiState.doctors,
            query = searchQuery,
            selectedDepartment = selectedDepartment,
            availableTodayOnly = availableTodayOnly,
            sortOption = sortOption
        )
        val loc = uiState.detectedLocation
        if (sortOption == "Default" && loc != null) {
            val tokens = listOf(loc.subLocality, loc.city, loc.postalCode)
                .map { it.trim().lowercase() }
                .filter { it.length >= 3 }
            base.sortedWith(
                compareByDescending<Doctor> { doc ->
                    val haystack = "${doc.locality} ${doc.clinicName} ${doc.hospitalName}".lowercase()
                    tokens.any { haystack.contains(it) }
                }.thenBy { doc ->
                    if (doc.latitude != 0.0 || doc.longitude != 0.0) {
                        com.example.util.LocationAddressHelper.distanceKm(loc.latitude, loc.longitude, doc.latitude, doc.longitude)
                    } else 999.0
                }
            )
        } else {
            base
        }
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Find Doctor, Clinic or Hospital",
                subtitle = "${filteredDoctors.size} MediCare Specialists",
                onBack = onBack
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (uiState.detectedLocation != null) {
                        Surface(
                            color = MediTealSoft,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Filled.MyLocation, contentDescription = null, tint = MediTeal, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "Nearby & suggested doctors for ${uiState.detectedLocation.shortLocalityLabel}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MediTealDark,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 4.dp,
                        border = BorderStroke(2.dp, MediTeal),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = {
                                searchQuery = it
                                showSuggestions = true
                            },
                            textStyle = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
                            placeholder = {
                                Text(
                                    "Search doctor, clinic, hospital, medicine...",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = MediTeal,
                                    modifier = Modifier.size(26.dp)
                                )
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = {
                                        searchQuery = ""
                                        showSuggestions = false
                                    }) {
                                        Icon(Icons.Default.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(20.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 60.dp)
                                .onFocusChanged { focus ->
                                    if (focus.isFocused) showSuggestions = true
                                }
                                .testTag("doctor_search_input")
                        )
                    }

                    AnimatedVisibility(visible = showSuggestions && suggestions.isNotEmpty()) {
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MediTeal.copy(alpha = 0.3f)),
                            modifier = Modifier.fillMaxWidth().testTag("doctor_search_suggestions_card")
                        ) {
                            Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (searchQuery.isBlank()) {
                                            "Suggested Doctors, Clinics & Medicines"
                                        } else {
                                            "Suggestions (${suggestions.size})"
                                        },
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MediTealDark,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f)
                                    )
                                    TextButton(onClick = { showSuggestions = false }) {
                                        Text("Close", maxLines = 1, softWrap = false)
                                    }
                                }
                                suggestions.forEachIndexed { idx, suggestion ->
                                    SmartSuggestionRow(
                                        suggestion = suggestion,
                                        onClick = {
                                            showSuggestions = false
                                            if (suggestion.doctorId != null) {
                                                onDoctorClick(suggestion.doctorId)
                                            } else {
                                                searchQuery = suggestion.query
                                            }
                                        }
                                    )
                                    if (idx < suggestions.lastIndex) {
                                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Department filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(departments) { dept ->
                        FilterChip(
                            selected = selectedDepartment == dept,
                            onClick = { selectedDepartment = dept },
                            label = { Text(dept) }
                        )
                    }
                }
            }

            // Available Today + Sort Options
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        FilterChip(
                            selected = availableTodayOnly,
                            onClick = { availableTodayOnly = !availableTodayOnly },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.EventAvailable,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            label = { Text("Available Today") },
                            modifier = Modifier.testTag("filter_available_today")
                        )
                    }
                    item {
                        FilterChip(
                            selected = sortOption == "Experience",
                            onClick = { sortOption = if (sortOption == "Experience") "Default" else "Experience" },
                            leadingIcon = { Icon(Icons.Outlined.WorkspacePremium, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Sort: Experience") }
                        )
                    }
                    item {
                        FilterChip(
                            selected = sortOption == "Fee: Low to High",
                            onClick = { sortOption = if (sortOption == "Fee: Low to High") "Default" else "Fee: Low to High" },
                            leadingIcon = { Icon(Icons.Outlined.CurrencyRupee, contentDescription = null, modifier = Modifier.size(16.dp)) },
                            label = { Text("Sort: Fee") }
                        )
                    }
                }
            }

            if (filteredDoctors.isEmpty()) {
                item {
                    EmptyStateView(
                        title = "No Doctors Found",
                        subtitle = "Try clearing your filters or searching another specialization.",
                        icon = Icons.Outlined.PersonSearch,
                        actionLabel = "Reset Filters",
                        onAction = {
                            searchQuery = ""
                            selectedDepartment = "All"
                            availableTodayOnly = false
                            sortOption = "Default"
                        }
                    )
                }
            } else {
                items(filteredDoctors, key = { it.id }) { doctor ->
                    DoctorListingCard(
                        doctor = doctor,
                        onViewDetails = { onDoctorClick(doctor.id) },
                        onBookNow = { onBookDoctor(doctor.id) }
                    )
                }
            }
        }
    }
}

@Composable
private fun DoctorListingCard(
    doctor: Doctor,
    onViewDetails: () -> Unit,
    onBookNow: () -> Unit
) {
    MediCareCard(
        onClick = onViewDetails,
        modifier = Modifier.fillMaxWidth().testTag("doctor_card_${doctor.id}")
    ) {
        Row(verticalAlignment = Alignment.Top) {
            DoctorAvatar(
                isFemale = doctor.isFemale,
                contentDescription = doctor.name,
                size = 64.dp
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(doctor.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = MediWarning, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(2.dp))
                        Text("${doctor.rating}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                    }
                }
                Text(
                    text = "${doctor.specialization} • ${doctor.experienceYears} yrs exp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MediTeal,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = doctor.qualification,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (doctor.clinicName.isNotBlank()) {
                    Spacer(modifier = Modifier.height(3.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(14.dp), tint = MediTealDark)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = doctor.clinicName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MediTealDark,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.LocalHospital, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = doctor.hospitalName,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatusPill(
                        text = if (doctor.availableToday) "Available Today" else "Next Slot Tomorrow",
                        containerColor = if (doctor.availableToday) MediSuccessBg else MediWarningBg,
                        contentColor = if (doctor.availableToday) MediSuccess else MediWarning
                    )
                    Text(
                        text = doctor.availableTime,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(12.dp))
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
        Spacer(modifier = Modifier.height(10.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text("Consultation Fee", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    text = formatInr(doctor.consultationFeeInr),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MediTeal
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = onViewDetails,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Text("Profile", maxLines = 1, softWrap = false)
                }
                Button(
                    onClick = onBookNow,
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    modifier = Modifier.testTag("book_doctor_${doctor.id}")
                ) {
                    Text("Book Now", maxLines = 1, softWrap = false)
                }
            }
        }
    }
}

// Screen 7: Doctor Details
@Composable
fun DoctorDetailsScreen(
    doctor: Doctor,
    onBack: () -> Unit,
    onBookAppointment: () -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Doctor Profile", onBack = onBack) },
        bottomBar = {
            Surface(
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("OPD Consultation", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            text = formatInr(doctor.consultationFeeInr),
                            style = MaterialTheme.typography.titleLarge,
                            color = MediTeal,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Button(
                        onClick = onBookAppointment,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("doctor_details_book_button")
                    ) {
                        Icon(Icons.Filled.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Book Appointment")
                    }
                }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        DoctorAvatar(
                            isFemale = doctor.isFemale,
                            contentDescription = doctor.name,
                            size = 80.dp
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(doctor.name, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                            Text(doctor.specialization, style = MaterialTheme.typography.titleSmall, color = MediTeal)
                            Text(doctor.qualification, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (doctor.clinicName.isNotBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(15.dp), tint = MediTealDark)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(doctor.clinicName, style = MaterialTheme.typography.bodySmall, color = MediTealDark, fontWeight = FontWeight.Medium)
                                }
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, modifier = Modifier.size(15.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(doctor.hospitalName, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DoctorStatChip("Experience", "${doctor.experienceYears}+ Years", Modifier.weight(1f))
                        DoctorStatChip("Rating", "${doctor.rating} (${doctor.reviewCount})", Modifier.weight(1f))
                        DoctorStatChip("Fee", formatInr(doctor.consultationFeeInr), Modifier.weight(1f))
                    }
                }
            }

            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Availability", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    KeyValueRow("Department", doctor.department)
                    KeyValueRow("OPD Timings", doctor.availableTime)
                    KeyValueRow(
                        "Today's Status",
                        if (doctor.availableToday) "Available for OPD Booking" else "Next Available Tomorrow",
                        valueColor = if (doctor.availableToday) MediSuccess else MediWarning,
                        boldValue = true
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("15-Min Available Slots (Tap to Book)", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(doctor.timeSlots.take(10)) { slot ->
                            Surface(
                                onClick = onBookAppointment,
                                shape = RoundedCornerShape(10.dp),
                                color = MediTealSoft
                            ) {
                                Text(
                                    text = slot,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MediTealDark,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                )
                            }
                        }
                    }
                }
            }

            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("About Doctor", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(doctor.about, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(14.dp))
                    Text("Services & Procedures", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    doctor.services.forEach { svc ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(vertical = 3.dp)
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MediTeal, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(svc, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }

            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Patient Reviews (${doctor.reviews.size})", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    doctor.reviews.forEachIndexed { idx, review ->
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(review.patientName, style = MaterialTheme.typography.titleSmall)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Star, contentDescription = null, tint = MediWarning, modifier = Modifier.size(14.dp))
                                    Text(" ${review.rating} • ${review.date}", style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(review.comment, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (idx < doctor.reviews.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DoctorStatChip(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        color = MediTealSoft,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.titleSmall, color = MediTealDark, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MediMuted)
        }
    }
}
