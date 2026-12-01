package com.example.ui.components

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.Appointment
import com.example.data.DemoSeedData
import com.example.data.Doctor
import com.example.ui.theme.*

/**
 * Launches Google Maps turn-by-turn / pin view for a clinic or hospital location.
 */
fun openClinicDirectionsInMaps(
    context: Context,
    clinicName: String,
    locality: String,
    latitude: Double,
    longitude: Double,
    onFeedback: (String) -> Unit
) {
    val label = buildString {
        append(clinicName.ifBlank { "MediCare Clinic" })
        if (locality.isNotBlank() && !clinicName.contains(locality, ignoreCase = true)) {
            append(", ")
            append(locality)
        }
    }
    val encodedLabel = Uri.encode(label)
    val navUri = if (latitude != 0.0 || longitude != 0.0) {
        Uri.parse("geo:$latitude,$longitude?q=$latitude,$longitude($encodedLabel)")
    } else {
        Uri.parse("geo:0,0?q=$encodedLabel")
    }
    val mapIntent = Intent(Intent.ACTION_VIEW, navUri).apply {
        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    try {
        context.startActivity(mapIntent)
        onFeedback("Opening directions to $label")
    } catch (_: Exception) {
        val webUri = if (latitude != 0.0 || longitude != 0.0) {
            Uri.parse("https://www.google.com/maps/dir/?api=1&destination=$latitude,$longitude")
        } else {
            Uri.parse("https://www.google.com/maps/search/?api=1&query=$encodedLabel")
        }
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, webUri).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            )
            onFeedback("Opening clinic map in browser")
        } catch (_: Exception) {
            onFeedback("Unable to launch Maps for $label")
        }
    }
}

/**
 * Compact Clinic Location + Waiting Period + Google Maps Directions Card
 * used on OPD Token and Live Queue screens.
 */
@Composable
fun ClinicLocationAndWaitCard(
    appointment: Appointment,
    doctor: Doctor?,
    onOpenMap: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clinicTitle = doctor?.clinicName?.ifBlank { doctor.hospitalName } ?: appointment.roomNumber
    val locality = doctor?.locality?.ifBlank { "Clinic OPD Wing" } ?: "MediCare Hospital Campus"
    val patientsAhead = (appointment.myTokenNumberInt - appointment.currentServingToken).coerceAtLeast(0)

    MediCareCard(
        modifier = modifier
            .fillMaxWidth()
            .testTag("clinic_map_wait_card"),
        contentPadding = PaddingValues(14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MediTealSoft,
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.LocationOn,
                        contentDescription = "Clinic location",
                        tint = MediTeal,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = clinicTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$locality • ${appointment.roomNumber}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Schedule,
                        contentDescription = null,
                        tint = MediTealDark,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = if (patientsAhead == 0) {
                            "Waiting Period: Now Serving • Proceed to Room"
                        } else {
                            "Waiting Period: ~${appointment.estimatedWaitMins} mins ($patientsAhead ahead)"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = MediTealDark,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(10.dp))
        Button(
            onClick = onOpenMap,
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MediTeal, contentColor = Color.White),
            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .testTag("clinic_directions_map_btn")
        ) {
            Icon(Icons.Filled.Directions, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Directions to Clinic (Google Maps)",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Interactive ModalBottomSheet to Modify OPD Timing (15-min slots up to 10:00 PM)
 * with live queue recalculation notice.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ModifyTimingBottomSheet(
    appointment: Appointment,
    doctor: Doctor?,
    onDismiss: () -> Unit,
    onConfirm: (newDate: String, newSlot: String) -> Unit
) {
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
    val allSlots = remember(doctor) {
        doctor?.timeSlots?.ifEmpty { DemoSeedData.defaultFifteenMinSlots }
            ?: DemoSeedData.defaultFifteenMinSlots
    }
    var selectedDate by remember(appointment.date) {
        mutableStateOf(
            dateOptions.firstOrNull { it.second == appointment.date }?.second
                ?: dateOptions.first().second
        )
    }
    var sessionFilter by remember { mutableStateOf("All") }
    val filteredSlots = remember(allSlots, sessionFilter) {
        when (sessionFilter) {
            "Morning" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Morning" }
            "Afternoon" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Afternoon" }
            "Evening" -> allSlots.filter { DemoSeedData.slotSessionOf(it) == "Evening" }
            else -> allSlots
        }.ifEmpty { allSlots }
    }
    var selectedSlot by remember(appointment.timeSlot) {
        mutableStateOf(
            if (appointment.timeSlot in allSlots) appointment.timeSlot else allSlots.first()
        )
    }
    LaunchedEffect(filteredSlots) {
        if (selectedSlot !in filteredSlots && filteredSlots.isNotEmpty()) {
            selectedSlot = filteredSlots.first()
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp)
                .padding(bottom = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Modify Appointment Timing",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${appointment.doctorName} • Current: ${appointment.tokenNumber}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MediTealDark,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close timing modifier")
                }
            }

            Surface(
                color = MediTealSoft,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = MediTealDark,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "OPD slots available till 10:00 PM. Queue token & waiting period adjust automatically on the fly.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MediTealDeep,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            Text(
                text = "Select Date",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(dateOptions) { (dayLabel, fullDate) ->
                    val isSelected = selectedDate == fullDate
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedDate = fullDate },
                        label = {
                            Text(
                                text = "$dayLabel • ${fullDate.removeSuffix(" 2026")}",
                                maxLines = 1
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MediTeal,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            Text(
                text = "Select 15-Min Slot (Till 10:00 PM)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val sessions = listOf(
                    "All" to "All (${allSlots.size})",
                    "Morning" to "Morning",
                    "Afternoon" to "Afternoon",
                    "Evening" to "Evening (5–10 PM)"
                )
                items(sessions) { (key, label) ->
                    FilterChip(
                        selected = sessionFilter == key,
                        onClick = { sessionFilter = key },
                        label = { Text(label, maxLines = 1) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MediTealSoft,
                            selectedLabelColor = MediTealDark
                        )
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                filteredSlots.chunked(2).forEach { rowSlots ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                                    .heightIn(min = 48.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
                                ) {
                                    Text(
                                        text = slot,
                                        style = MaterialTheme.typography.labelMedium,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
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

            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = { onConfirm(selectedDate, selectedSlot) },
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MediTeal, contentColor = Color.White),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .testTag("confirm_modify_timing_btn")
            ) {
                Icon(Icons.Filled.EventRepeat, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Update Timing & Adjust Queue",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
