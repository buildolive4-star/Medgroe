package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.Doctor
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.MediCareUiState

// Screen 6: Doctor Search
@Composable
fun DoctorSearchScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onDoctorClick: (String) -> Unit,
    onBookDoctor: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedDepartment by remember { mutableStateOf("All") }
    var availableTodayOnly by remember { mutableStateOf(false) }
    var sortOption by remember { mutableStateOf("Default") }

    val departments = remember(uiState.doctors) {
        listOf("All") + uiState.doctors.map { it.department }.distinct()
    }

    val filteredDoctors = remember(uiState.doctors, searchQuery, selectedDepartment, availableTodayOnly, sortOption) {
        uiState.doctors
            .filter { doc ->
                val matchesQuery = searchQuery.isBlank() ||
                    doc.name.contains(searchQuery, ignoreCase = true) ||
                    doc.specialization.contains(searchQuery, ignoreCase = true) ||
                    doc.department.contains(searchQuery, ignoreCase = true)
                val matchesDept = selectedDepartment == "All" || doc.department == selectedDepartment
                val matchesToday = !availableTodayOnly || doc.availableToday
                matchesQuery && matchesDept && matchesToday
            }
            .let { list ->
                when (sortOption) {
                    "Experience" -> list.sortedByDescending { it.experienceYears }
                    "Fee: Low to High" -> list.sortedBy { it.consultationFeeInr }
                    else -> list
                }
            }
    }

    Scaffold(
        topBar = {
            MediCareTopBar(
                title = "Find a Doctor",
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
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = { Text("Search doctor name or specialization...") },
                    leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(Icons.Default.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("doctor_search_input")
                )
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
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Profile")
                }
                Button(
                    onClick = onBookNow,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("book_doctor_${doctor.id}")
                ) {
                    Text("Book Now")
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
                    Text("Sample Slots", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(doctor.timeSlots) { slot ->
                            StatusPill(text = slot, containerColor = MediTealSoft, contentColor = MediTealDark)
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
