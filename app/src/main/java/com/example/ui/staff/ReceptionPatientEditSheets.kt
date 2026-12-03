package com.example.ui.staff

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.KeyValueRow
import com.example.ui.components.MediCareCard
import com.example.ui.components.StatusPill
import com.example.ui.doctor.ConditionBadge
import com.example.ui.theme.*

private val genderOptions = listOf("Male", "Female", "Other")
private val bloodGroupOptions = listOf("O+", "O-", "A+", "A-", "B+", "B-", "AB+", "AB-")
private val consultTypeOptions = listOf("OPD", "Follow-up", "Emergency")

/**
 * Full-info + Edit-All-Parameters BottomSheet for an OPD Patient Record.
 * Tapping a patient opens Complete Info first, with a 1-tap "Edit All Parameters" toggle.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceptionOpdPatientDetailEditSheet(
    patient: DoctorOpdItem,
    departments: List<String>,
    onDismiss: () -> Unit,
    onSave: (DoctorOpdItem) -> Unit,
    onUploadRxForPatient: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isEditMode by remember(patient.appointmentId) { mutableStateOf(false) }

    // Editable fields initialized from live patient record
    var name by remember(patient) { mutableStateOf(patient.patientName) }
    var ageStr by remember(patient) { mutableStateOf(patient.age.toString()) }
    var gender by remember(patient) { mutableStateOf(patient.gender) }
    var bloodGroup by remember(patient) { mutableStateOf(patient.bloodGroup) }
    var phone by remember(patient) { mutableStateOf(patient.phone) }
    var tokenNumber by remember(patient) { mutableStateOf(patient.tokenNumber) }
    var department by remember(patient) { mutableStateOf(patient.department) }
    var date by remember(patient) { mutableStateOf(patient.date) }
    var timeSlot by remember(patient) { mutableStateOf(patient.timeSlot) }
    var consultationType by remember(patient) { mutableStateOf(patient.consultationType) }
    var queueStatus by remember(patient) { mutableStateOf(patient.status) }
    var waitingMinsStr by remember(patient) { mutableStateOf(patient.waitingMins.toString()) }
    var clinicName by remember(patient) { mutableStateOf(patient.clinicName) }
    var reason by remember(patient) { mutableStateOf(patient.reason) }
    var allergies by remember(patient) { mutableStateOf(patient.allergies) }
    var chronicConditions by remember(patient) { mutableStateOf(patient.chronicConditions) }
    var currentMeds by remember(patient) { mutableStateOf(patient.currentMedications) }
    var followUpDate by remember(patient) { mutableStateOf(patient.followUpDate) }
    var lastBp by remember(patient) { mutableStateOf(patient.lastBp) }
    var lastPulse by remember(patient) { mutableStateOf(patient.lastPulse) }
    var lastSpo2 by remember(patient) { mutableStateOf(patient.lastSpo2) }
    var lastTemp by remember(patient) { mutableStateOf(patient.lastTemp) }

    val parsedFee = patient.paymentStatus.filter { it.isDigit() }.ifBlank { "500" }
    var feeStr by remember(patient) { mutableStateOf(parsedFee) }
    var isPaid by remember(patient) { mutableStateOf(patient.paymentStatus.startsWith("Paid", ignoreCase = true)) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Sticky Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatusPill(patient.tokenNumber, MediTealSoft, MediTealDark)
                        Text(
                            text = if (isEditMode) "Edit All Parameters" else "Patient Full Info",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        text = "${patient.patientName} • ${patient.patientId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalButton(
                        onClick = { isEditMode = !isEditMode },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("reception_toggle_edit_opd_btn")
                    ) {
                        Icon(
                            if (isEditMode) Icons.Outlined.Visibility else Icons.Filled.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            if (isEditMode) "View" else "Edit All",
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
            }

            HorizontalDivider()

            // Scrollable Body
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isEditMode) {
                    // --- FULL INFO VIEW MODE ---
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Identity & Contact", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Full Name", patient.patientName, boldValue = true)
                        KeyValueRow("Patient ID", patient.patientId)
                        KeyValueRow("Age & Gender", "${patient.age} yrs • ${patient.gender}")
                        KeyValueRow("Blood Group", patient.bloodGroup, boldValue = true)
                        KeyValueRow("Mobile", patient.phone)
                        KeyValueRow("Clinic", patient.clinicName)
                    }

                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("OPD Queue & Slot Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Token Number", patient.tokenNumber, boldValue = true)
                        KeyValueRow("Department", patient.department)
                        KeyValueRow("Appointment Date", patient.date)
                        KeyValueRow("Time Slot", patient.timeSlot, boldValue = true)
                        KeyValueRow("Visit Type", patient.consultationType)
                        KeyValueRow("Queue Status", patient.status.label, valueColor = MediTeal, boldValue = true)
                        KeyValueRow("Est. Waiting", "${patient.waitingMins} mins")
                        KeyValueRow("Last Visit", patient.lastVisitDate)
                        KeyValueRow("Follow-up Date", patient.followUpDate)
                    }

                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Billing & Payment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        val paid = patient.paymentStatus.startsWith("Paid", ignoreCase = true)
                        KeyValueRow(
                            "OPD Fee Status",
                            patient.paymentStatus,
                            valueColor = if (paid) MediSuccess else MediWarning,
                            boldValue = true
                        )
                    }

                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Clinical Details & Vitals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Chief Complaint", patient.reason, boldValue = true)
                        KeyValueRow("Allergies", patient.allergies, valueColor = MediDanger, boldValue = true)
                        KeyValueRow("Chronic Conditions", patient.chronicConditions)
                        KeyValueRow("Current Medications", patient.currentMedications)
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VitalMiniBox("BP", patient.lastBp, Modifier.weight(1f))
                            VitalMiniBox("Pulse", patient.lastPulse, Modifier.weight(1f))
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            VitalMiniBox("SpO2", patient.lastSpo2, Modifier.weight(1f))
                            VitalMiniBox("Temp", patient.lastTemp, Modifier.weight(1f))
                        }
                    }
                } else {
                    // --- EDIT ALL PARAMETERS FORM ---
                    Text("1. Patient Identity & Contact", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Patient Full Name *") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().testTag("edit_opd_name_input")
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageStr,
                            onValueChange = { ageStr = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Age (yrs)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.35f)
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile Number") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.65f)
                        )
                    }
                    Text("Gender", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        genderOptions.forEach { g ->
                            FilterChip(
                                selected = gender.equals(g, ignoreCase = true),
                                onClick = { gender = g },
                                label = { Text(g, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    Text("Blood Group", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(bloodGroupOptions) { bg ->
                            FilterChip(
                                selected = bloodGroup.equals(bg, ignoreCase = true),
                                onClick = { bloodGroup = bg },
                                label = { Text(bg, maxLines = 1, softWrap = false) }
                            )
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("2. OPD Slot, Queue & Status", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = tokenNumber,
                            onValueChange = { tokenNumber = it },
                            label = { Text("Token #") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.4f)
                        )
                        OutlinedTextField(
                            value = date,
                            onValueChange = { date = it },
                            label = { Text("OPD Date") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.6f)
                        )
                    }
                    OutlinedTextField(
                        value = clinicName,
                        onValueChange = { clinicName = it },
                        label = { Text("Clinic / Hospital Name") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text("Department", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    val deptChoices = remember(departments, department) {
                        (departments + department).distinct().filter { it.isNotBlank() }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(deptChoices) { dept ->
                            FilterChip(
                                selected = department.equals(dept, ignoreCase = true),
                                onClick = { department = dept },
                                label = { Text(dept, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    Text("15-Min Time Slot (till 10:00 PM)", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    val slotChoices = remember(timeSlot) {
                        (listOf(timeSlot) + DemoSeedData.defaultFifteenMinSlots).distinct()
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(slotChoices) { slot ->
                            FilterChip(
                                selected = timeSlot == slot,
                                onClick = { timeSlot = slot },
                                label = { Text(slot, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    Text("Consultation Type", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        consultTypeOptions.forEach { ct ->
                            FilterChip(
                                selected = consultationType.equals(ct, ignoreCase = true),
                                onClick = { consultationType = ct },
                                label = { Text(ct, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    Text("Queue Status", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(QueueStatus.entries) { st ->
                            FilterChip(
                                selected = queueStatus == st,
                                onClick = { queueStatus = st },
                                label = { Text(st.label, maxLines = 1, softWrap = false) }
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = waitingMinsStr,
                            onValueChange = { waitingMinsStr = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Wait (mins)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.45f)
                        )
                        OutlinedTextField(
                            value = followUpDate,
                            onValueChange = { followUpDate = it },
                            label = { Text("Follow-up Date") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.55f)
                        )
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("3. OPD Fee & Payment", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = feeStr,
                            onValueChange = { feeStr = it.filter { c -> c.isDigit() }.take(5) },
                            label = { Text("Fee (INR ₹)") },
                            prefix = { Text("₹ ") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(if (isPaid) "Paid" else "Pending", style = MaterialTheme.typography.labelMedium, color = if (isPaid) MediSuccess else MediWarning, fontWeight = FontWeight.Bold)
                            Switch(checked = isPaid, onCheckedChange = { isPaid = it })
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("4. Clinical Notes & Vitals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(
                        value = reason,
                        onValueChange = { reason = it },
                        label = { Text("Chief Complaint / Reason") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = allergies,
                        onValueChange = { allergies = it },
                        label = { Text("Allergies") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = chronicConditions,
                        onValueChange = { chronicConditions = it },
                        label = { Text("Chronic Conditions") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = currentMeds,
                        onValueChange = { currentMeds = it },
                        label = { Text("Current Medications") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lastBp,
                            onValueChange = { lastBp = it },
                            label = { Text("BP") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lastPulse,
                            onValueChange = { lastPulse = it },
                            label = { Text("Pulse") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = lastSpo2,
                            onValueChange = { lastSpo2 = it },
                            label = { Text("SpO2") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = lastTemp,
                            onValueChange = { lastTemp = it },
                            label = { Text("Temp") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            HorizontalDivider()

            // Sticky Bottom Action Bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isEditMode) {
                    OutlinedButton(
                        onClick = { onUploadRxForPatient(patient.patientName) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier.weight(1.05f).height(48.dp)
                    ) {
                        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Prescription", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                    Button(
                        onClick = { isEditMode = true },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp),
                        modifier = Modifier
                            .weight(1.25f)
                            .height(48.dp)
                            .testTag("reception_edit_all_opd_cta")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text("Edit All Details", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                    }
                } else {
                    OutlinedButton(
                        onClick = { isEditMode = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.9f).height(48.dp)
                    ) {
                        Text("Cancel", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            val feeVal = feeStr.toIntOrNull() ?: 500
                            val paymentText = if (isPaid) "Paid • ₹$feeVal" else "Pending • ₹$feeVal"
                            val updated = patient.copy(
                                patientName = name.trim().ifBlank { patient.patientName },
                                age = ageStr.toIntOrNull() ?: patient.age,
                                gender = gender,
                                bloodGroup = bloodGroup,
                                phone = phone.trim().ifBlank { patient.phone },
                                tokenNumber = tokenNumber.trim().ifBlank { patient.tokenNumber },
                                department = department,
                                date = date.trim().ifBlank { patient.date },
                                timeSlot = timeSlot,
                                consultationType = consultationType,
                                status = queueStatus,
                                waitingMins = waitingMinsStr.toIntOrNull() ?: patient.waitingMins,
                                clinicName = clinicName.trim().ifBlank { patient.clinicName },
                                reason = reason.trim().ifBlank { patient.reason },
                                allergies = allergies.trim().ifBlank { "None" },
                                chronicConditions = chronicConditions.trim(),
                                currentMedications = currentMeds.trim(),
                                followUpDate = followUpDate.trim(),
                                lastBp = lastBp.trim(),
                                lastPulse = lastPulse.trim(),
                                lastSpo2 = lastSpo2.trim(),
                                lastTemp = lastTemp.trim(),
                                paymentStatus = paymentText
                            )
                            onSave(updated)
                            isEditMode = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("reception_save_all_opd_btn")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save All Changes", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

/**
 * Full-info + Edit-All-Parameters BottomSheet for an IPD Admitted Patient Record.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceptionIpdPatientDetailEditSheet(
    patient: IpdPatientCase,
    startInEditMode: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (IpdPatientCase) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var isEditMode by remember(patient.admissionId) { mutableStateOf(startInEditMode) }

    var name by remember(patient) { mutableStateOf(patient.patientName) }
    var ageStr by remember(patient) { mutableStateOf(patient.age.toString()) }
    var gender by remember(patient) { mutableStateOf(patient.gender) }
    var bloodGroup by remember(patient) { mutableStateOf(patient.bloodGroup) }
    var allergies by remember(patient) { mutableStateOf(patient.allergies) }
    var ward by remember(patient) { mutableStateOf(patient.ward) }
    var roomNumber by remember(patient) { mutableStateOf(patient.roomNumber) }
    var bedNumber by remember(patient) { mutableStateOf(patient.bedNumber) }
    var admissionDate by remember(patient) { mutableStateOf(patient.admissionDate) }
    var diagnosis by remember(patient) { mutableStateOf(patient.diagnosis) }
    var assignedDoctor by remember(patient) { mutableStateOf(patient.assignedDoctor) }
    var assignedNurse by remember(patient) { mutableStateOf(patient.assignedNurse) }
    var condition by remember(patient) { mutableStateOf(patient.condition) }
    var treatmentGoals by remember(patient) { mutableStateOf(patient.treatmentGoals) }
    var dietAdvice by remember(patient) { mutableStateOf(patient.dietAdvice) }
    var monitoringPlan by remember(patient) { mutableStateOf(patient.monitoringPlan) }
    var nextReview by remember(patient) { mutableStateOf(patient.nextReview) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.92f)
                .imePadding()
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatusPill("IPD", MediInfoBg, MediInfo)
                        Text(
                            if (isEditMode) "Edit IPD Record" else "IPD Patient Info",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Text(
                        "${patient.patientName} • ${patient.admissionId}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    FilledTonalButton(
                        onClick = { isEditMode = !isEditMode },
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(if (isEditMode) Icons.Outlined.Visibility else Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEditMode) "View" else "Edit All", maxLines = 1, softWrap = false)
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, contentDescription = "Close")
                    }
                }
            }

            HorizontalDivider()

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!isEditMode) {
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text("Patient Identity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                            ConditionBadge(patient.condition)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Full Name", patient.patientName, boldValue = true)
                        KeyValueRow("Patient ID", patient.patientId)
                        KeyValueRow("Age & Gender", "${patient.age} yrs • ${patient.gender}")
                        KeyValueRow("Blood Group", patient.bloodGroup, boldValue = true)
                        KeyValueRow("Allergies", patient.allergies, valueColor = MediDanger, boldValue = true)
                    }
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Admission & Ward Details", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Admission ID", patient.admissionId)
                        KeyValueRow("Ward", patient.ward, boldValue = true)
                        KeyValueRow("Room / Bed", "${patient.roomNumber} / ${patient.bedNumber}")
                        KeyValueRow("Admitted On", patient.admissionDate)
                        KeyValueRow("Assigned Doctor", patient.assignedDoctor)
                        KeyValueRow("Assigned Nurse", patient.assignedNurse)
                        KeyValueRow("Next Review", patient.nextReview)
                    }
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Text("Diagnosis & Care Plan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                        Spacer(modifier = Modifier.height(6.dp))
                        KeyValueRow("Diagnosis", patient.diagnosis, boldValue = true)
                        KeyValueRow("Treatment Goals", patient.treatmentGoals)
                        KeyValueRow("Diet Advice", patient.dietAdvice)
                        KeyValueRow("Monitoring Plan", patient.monitoringPlan)
                    }
                } else {
                    Text("1. Patient Identity", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Patient Name *") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = ageStr,
                            onValueChange = { ageStr = it.filter { c -> c.isDigit() }.take(3) },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.35f)
                        )
                        OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(0.65f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        genderOptions.forEach { g ->
                            FilterChip(selected = gender.equals(g, ignoreCase = true), onClick = { gender = g }, label = { Text(g, maxLines = 1, softWrap = false) })
                        }
                    }
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(bloodGroupOptions) { bg ->
                            FilterChip(selected = bloodGroup.equals(bg, ignoreCase = true), onClick = { bloodGroup = bg }, label = { Text(bg, maxLines = 1, softWrap = false) })
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("2. Ward, Bed & Care Team", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(value = ward, onValueChange = { ward = it }, label = { Text("Ward") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = roomNumber, onValueChange = { roomNumber = it }, label = { Text("Room") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = bedNumber, onValueChange = { bedNumber = it }, label = { Text("Bed") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = admissionDate, onValueChange = { admissionDate = it }, label = { Text("Admission Date") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                        OutlinedTextField(value = nextReview, onValueChange = { nextReview = it }, label = { Text("Next Review") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = assignedDoctor, onValueChange = { assignedDoctor = it }, label = { Text("Assigned Doctor") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = assignedNurse, onValueChange = { assignedNurse = it }, label = { Text("Assigned Nurse") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())

                    Text("Patient Condition", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        PatientCondition.entries.forEach { c ->
                            FilterChip(selected = condition == c, onClick = { condition = c }, label = { Text(c.label, maxLines = 1, softWrap = false) })
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                    Text("3. Diagnosis & Treatment Plan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MediTealDark)
                    OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = treatmentGoals, onValueChange = { treatmentGoals = it }, label = { Text("Treatment Goals") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = dietAdvice, onValueChange = { dietAdvice = it }, label = { Text("Diet Advice") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = monitoringPlan, onValueChange = { monitoringPlan = it }, label = { Text("Monitoring Plan") }, shape = RoundedCornerShape(12.dp), modifier = Modifier.fillMaxWidth())
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (!isEditMode) {
                    Button(
                        onClick = { isEditMode = true },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth().height(48.dp).testTag("reception_edit_all_ipd_cta")
                    ) {
                        Icon(Icons.Filled.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Edit All Parameters", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                } else {
                    OutlinedButton(
                        onClick = { isEditMode = false },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(0.9f).height(48.dp)
                    ) {
                        Text("Cancel", maxLines = 1, softWrap = false)
                    }
                    Button(
                        onClick = {
                            val updated = patient.copy(
                                patientName = name.trim().ifBlank { patient.patientName },
                                age = ageStr.toIntOrNull() ?: patient.age,
                                gender = gender,
                                bloodGroup = bloodGroup,
                                allergies = allergies.trim().ifBlank { "None" },
                                ward = ward.trim().ifBlank { patient.ward },
                                roomNumber = roomNumber.trim().ifBlank { patient.roomNumber },
                                bedNumber = bedNumber.trim().ifBlank { patient.bedNumber },
                                admissionDate = admissionDate.trim().ifBlank { patient.admissionDate },
                                diagnosis = diagnosis.trim().ifBlank { patient.diagnosis },
                                assignedDoctor = assignedDoctor.trim().ifBlank { patient.assignedDoctor },
                                assignedNurse = assignedNurse.trim().ifBlank { patient.assignedNurse },
                                condition = condition,
                                treatmentGoals = treatmentGoals.trim(),
                                dietAdvice = dietAdvice.trim(),
                                monitoringPlan = monitoringPlan.trim(),
                                nextReview = nextReview.trim()
                            )
                            onSave(updated)
                            isEditMode = false
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.weight(1.4f).height(48.dp).testTag("reception_save_all_ipd_btn")
                    ) {
                        Icon(Icons.Filled.Save, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Save All Changes", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

/**
 * Walk-In Patient Registration Sheet for Receptionist Desk.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReceptionAddWalkInSheet(
    onDismiss: () -> Unit,
    onAdd: (
        patientName: String,
        age: Int,
        gender: String,
        mobile: String,
        bloodGroup: String,
        reason: String,
        allergies: String,
        followUpDate: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by remember { mutableStateOf("") }
    var ageStr by remember { mutableStateOf("32") }
    var gender by remember { mutableStateOf("Male") }
    var mobile by remember { mutableStateOf("+91 ") }
    var bloodGroup by remember { mutableStateOf("O+") }
    var reason by remember { mutableStateOf("") }
    var allergies by remember { mutableStateOf("None") }
    var followUp by remember { mutableStateOf("After 7 Days") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Register Walk-In Patient", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                IconButton(onClick = onDismiss) { Icon(Icons.Filled.Close, contentDescription = "Close") }
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Patient Full Name *") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().testTag("reception_walkin_name_input")
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = ageStr,
                    onValueChange = { ageStr = it.filter { c -> c.isDigit() }.take(3) },
                    label = { Text("Age") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.35f)
                )
                OutlinedTextField(
                    value = mobile,
                    onValueChange = { mobile = it },
                    label = { Text("Mobile") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(0.65f)
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                genderOptions.forEach { g ->
                    FilterChip(selected = gender == g, onClick = { gender = g }, label = { Text(g, maxLines = 1, softWrap = false) })
                }
            }
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(bloodGroupOptions) { bg ->
                    FilterChip(selected = bloodGroup == bg, onClick = { bloodGroup = bg }, label = { Text(bg, maxLines = 1, softWrap = false) })
                }
            }
            OutlinedTextField(
                value = reason,
                onValueChange = { reason = it },
                label = { Text("Chief Complaint / Visit Reason") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = allergies, onValueChange = { allergies = it }, label = { Text("Allergies") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
                OutlinedTextField(value = followUp, onValueChange = { followUp = it }, label = { Text("Follow-up") }, singleLine = true, shape = RoundedCornerShape(12.dp), modifier = Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(4.dp))
            Button(
                onClick = {
                    if (name.isNotBlank()) {
                        onAdd(name.trim(), ageStr.toIntOrNull() ?: 30, gender, mobile.trim(), bloodGroup, reason.trim(), allergies.trim(), followUp.trim())
                        onDismiss()
                    }
                },
                enabled = name.isNotBlank(),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("reception_walkin_submit_btn")
            ) {
                Icon(Icons.Filled.PersonAdd, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Generate OPD Token & Add", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}

@Composable
private fun VitalMiniBox(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        color = MediTealSoft.copy(alpha = 0.55f),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MediTealDark, maxLines = 1)
            Text(value.ifBlank { "—" }, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}
