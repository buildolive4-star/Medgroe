package com.example.ui.doctor

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import kotlin.random.Random

// Page 12: My IPD Patients
@Composable
fun DoctorIpdPatientsScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onOpenPatient: (String) -> Unit,
    onAddProgressNote: () -> Unit,
    onStartRound: () -> Unit,
    onViewPlan: (String) -> Unit
) {
    var filter by remember { mutableStateOf<PatientCondition?>(null) }
    val list = uiState.ipdCases.filter { filter == null || it.condition == filter }

    Scaffold(topBar = { MediCareTopBar("My IPD Patients", "${uiState.ipdCases.size} admitted", onMenuClick = onOpenDrawer) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background)) {
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item { FilterChip(selected = filter == null, onClick = { filter = null }, label = { Text("All (${uiState.ipdCases.size})") }) }
                items(PatientCondition.entries) { c ->
                    FilterChip(selected = filter == c, onClick = { filter = c }, label = { Text(c.label) })
                }
            }
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                items(list, key = { it.admissionId }) { ipd ->
                    MediCareCard(modifier = Modifier.fillMaxWidth(), onClick = { onOpenPatient(ipd.admissionId) }) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ipd.patientName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text("${ipd.admissionId} • ${ipd.ward} (${ipd.roomNumber} / ${ipd.bedNumber})", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                                Text(ipd.diagnosis, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            ConditionBadge(ipd.condition)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            OutlinedButton(onClick = { onOpenPatient(ipd.admissionId) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Details", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = { onViewPlan(ipd.admissionId) }, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Plan", style = MaterialTheme.typography.labelSmall) }
                            OutlinedButton(onClick = onAddProgressNote, modifier = Modifier.weight(1f), contentPadding = PaddingValues(horizontal = 6.dp)) { Text("Note", style = MaterialTheme.typography.labelSmall) }
                            Button(onClick = onStartRound, contentPadding = PaddingValues(horizontal = 10.dp)) { Text("Round", style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
            }
        }
    }
}

// Page 13: IPD Patient Details
@Composable
fun DoctorIpdPatientDetailsScreen(
    ipd: IpdPatientCase,
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onOpenPlan: () -> Unit,
    onOpenVitals: () -> Unit,
    onOpenDischarge: () -> Unit,
    onOpenNurseInstructions: () -> Unit
) {
    val latestVital = uiState.vitalsReadings.firstOrNull { it.patientId == ipd.patientId }
    Scaffold(topBar = { MediCareTopBar("IPD Patient Details", ipd.admissionId, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(ipd.patientName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                        Text("${ipd.patientId} • ${ipd.age}y ${ipd.gender} • Blood ${ipd.bloodGroup}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                    }
                    ConditionBadge(ipd.condition)
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                KeyValueRow("Ward / Room / Bed", "${ipd.ward} • ${ipd.roomNumber} / ${ipd.bedNumber}", boldValue = true)
                KeyValueRow("Admission Date", ipd.admissionDate)
                KeyValueRow("Diagnosis", ipd.diagnosis)
                KeyValueRow("Assigned Nurse", ipd.assignedNurse)
                KeyValueRow("Allergies", ipd.allergies, valueColor = MediDanger, boldValue = true)
            }
            if (latestVital != null) {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Latest Vitals (${latestVital.recordedAt})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    KeyValueRow("BP / Pulse", "${latestVital.bpSystolic}/${latestVital.bpDiastolic} mmHg • ${latestVital.pulse} bpm")
                    KeyValueRow("SpO2 / Temp", "${latestVital.spo2}% • ${latestVital.tempF}°F")
                    KeyValueRow("Blood Sugar", "${latestVital.bloodSugar} mg/dL")
                }
            }
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Current Treatment Plan", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(ipd.treatmentGoals, style = MaterialTheme.typography.bodySmall)
                Text("Diet: ${ipd.dietAdvice}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenPlan, modifier = Modifier.weight(1f)) { Text("Treatment Plan") }
                OutlinedButton(onClick = onOpenVitals, modifier = Modifier.weight(1f)) { Text("Vitals") }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onOpenNurseInstructions, modifier = Modifier.weight(1f)) { Text("Nurse Orders") }
                Button(onClick = onOpenDischarge, colors = ButtonDefaults.buttonColors(containerColor = MediTealDark), modifier = Modifier.weight(1f)) { Text("Discharge Builder") }
            }
        }
    }
}

// Page 14: Patient Treatment Plan
@Composable
fun DoctorTreatmentPlanScreen(
    ipd: IpdPatientCase,
    onBack: () -> Unit,
    onSavePlan: (String, String, String, String) -> Unit
) {
    var diagnosis by remember { mutableStateOf(ipd.diagnosis) }
    var goals by remember { mutableStateOf(ipd.treatmentGoals) }
    var diet by remember { mutableStateOf(ipd.dietAdvice) }
    var monitoring by remember { mutableStateOf(ipd.monitoringPlan) }
    var procedures by remember { mutableStateOf("Daily 12-lead ECG, Telemetry monitoring") }

    Scaffold(topBar = { MediCareTopBar("Patient Treatment Plan", ipd.patientName, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                OutlinedTextField(value = diagnosis, onValueChange = { diagnosis = it }, label = { Text("Diagnosis") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = goals, onValueChange = { goals = it }, label = { Text("Treatment Goals & Medicine Orders") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = procedures, onValueChange = { procedures = it }, label = { Text("Procedures & Lab Orders") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = diet, onValueChange = { diet = it }, label = { Text("Diet Recommendations") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = monitoring, onValueChange = { monitoring = it }, label = { Text("Monitoring & Follow-up Schedule") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(16.dp))
                Button(onClick = { onSavePlan(diagnosis, goals, diet, monitoring); onBack() }, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) { Text("Save Treatment Plan") }
            }
        }
    }
}

// Page 15: Doctor Progress Notes
@Composable
fun DoctorProgressNotesScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAddNote: (ProgressNoteItem) -> Unit
) {
    val firstCase = uiState.ipdCases.first()
    var selectedCase by remember { mutableStateOf(firstCase) }
    var condition by remember { mutableStateOf(PatientCondition.STABLE) }
    var symptoms by remember { mutableStateOf("") }
    var observations by remember { mutableStateOf("") }
    var nextPlan by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("Doctor Progress Notes", "Daily Clinical Rounds", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Add Progress Note", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(uiState.ipdCases) { c ->
                            FilterChip(selected = selectedCase.admissionId == c.admissionId, onClick = { selectedCase = c }, label = { Text(c.patientName) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PatientCondition.entries.forEach { cond ->
                            FilterChip(selected = condition == cond, onClick = { condition = cond }, label = { Text(cond.label) })
                        }
                    }
                    OutlinedTextField(value = symptoms, onValueChange = { symptoms = it }, label = { Text("Symptoms") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = observations, onValueChange = { observations = it }, label = { Text("Clinical Observations & Treatment Response") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = nextPlan, onValueChange = { nextPlan = it }, label = { Text("Next Treatment Plan / Med Changes") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (observations.isNotBlank()) {
                                onAddNote(
                                    ProgressNoteItem(
                                        id = "PN-${Random.nextInt(200, 999)}",
                                        patientId = selectedCase.patientId,
                                        patientName = selectedCase.patientName,
                                        dateTime = "26 Nov 2026, Just now",
                                        condition = condition,
                                        symptoms = symptoms.ifBlank { "Assessed during ward round" },
                                        observations = observations.trim(),
                                        diagnosisUpdate = selectedCase.diagnosis,
                                        treatmentResponse = "Responding well",
                                        medicineChanges = "Per chart",
                                        nextPlan = nextPlan.ifBlank { "Continue monitoring" },
                                        author = uiState.doctorProfile.fullName
                                    )
                                )
                                symptoms = ""; observations = ""; nextPlan = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Save Progress Note") }
                }
            }
            item { SectionHeader("Previous Progress Notes") }
            items(uiState.progressNotes, key = { it.id }) { n ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(n.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        ConditionBadge(n.condition)
                    }
                    Text("${n.dateTime} • ${n.author}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(n.observations, style = MaterialTheme.typography.bodySmall)
                    Text("Next Plan: ${n.nextPlan}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// DoctorRoundsScreen is now defined in DoctorClinicalOpsRedesignedScreens.kt (Glossy 3D Image 8 Design)

// Page 17: Lab Test Orders
@Composable
fun DoctorLabOrdersScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSubmitOrder: (LabOrderItem) -> Unit
) {
    val categories = listOf("Blood Tests", "Urine Tests", "Biochemistry", "Microbiology", "Imaging", "Other Tests")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var testName by remember { mutableStateOf("") }
    var patientName by remember { mutableStateOf("Rohan Sharma") }
    var priority by remember { mutableStateOf(PriorityLevel.NORMAL) }
    var notes by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("Lab Test Orders", "Order Diagnostics", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Order New Lab / Imaging Test", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { cat ->
                            FilterChip(selected = selectedCategory == cat, onClick = { selectedCategory = cat }, label = { Text(cat) })
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Patient Name") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = testName, onValueChange = { testName = it }, label = { Text("Test Name *") }, placeholder = { Text("e.g., Troponin-I, Chest X-Ray, HbA1c") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriorityLevel.entries.forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label) })
                        }
                    }
                    OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Clinical Notes") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (testName.isNotBlank()) {
                                onSubmitOrder(
                                    LabOrderItem("LAB-ORD-${Random.nextInt(400, 999)}", patientName, "PAT-MC-2026-4819", uiState.doctorProfile.fullName, selectedCategory, testName.trim(), priority, notes, "26 Nov 2026", "Ordered")
                                )
                                testName = ""; notes = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Submit Lab Order") }
                }
            }
            item { SectionHeader("Recent Lab Test Orders") }
            items(uiState.labOrders, key = { it.id }) { ord ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(ord.testName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        StatusPill(ord.status, MediTealSoft, MediTealDark)
                    }
                    Text("${ord.patientName} • ${ord.category} • Priority: ${ord.priority.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

// DoctorLabReportsReviewScreen & DoctorNurseInstructionsScreen are now defined in DoctorClinicalOpsRedesignedScreens.kt (Glossy 3D Image 8 & 9 Designs)

// Page 20: Patient Vitals + Trend Chart
@Composable
fun DoctorPatientVitalsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit
) {
    Scaffold(topBar = { MediCareTopBar("Patient Vitals Monitor", "Live Nursing Telemetry", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding).background(MaterialTheme.colorScheme.background), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Systolic BP Trend (Last Readings)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    val points = uiState.vitalsReadings.map { it.bpSystolic.toFloat() }.reversed().ifEmpty { listOf(120f, 130f) }
                    Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                        val maxV = (points.maxOrNull() ?: 160f).coerceAtLeast(160f)
                        val minV = 90f
                        val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width
                        val path = Path()
                        points.forEachIndexed { idx, v ->
                            val x = idx * stepX
                            val y = size.height - ((v - minV) / (maxV - minV)).coerceIn(0f, 1f) * size.height
                            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
                            drawCircle(color = if (v >= 140f) MediDanger else MediTeal, radius = 9f, center = Offset(x, y))
                        }
                        drawPath(path, color = MediTeal, style = Stroke(width = 5f))
                    }
                }
            }
            items(uiState.vitalsReadings, key = { it.id }) { v ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(v.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusPill(
                            if (v.isAbnormal) "Abnormal Alert" else "Normal",
                            if (v.isAbnormal) MediDangerBg else MediSuccessBg,
                            if (v.isAbnormal) MediDanger else MediSuccess
                        )
                    }
                    Text("${v.recordedAt} • By ${v.recordedBy}", style = MaterialTheme.typography.labelSmall, color = MediTeal)
                    Spacer(modifier = Modifier.height(6.dp))
                    KeyValueRow("BP / Pulse", "${v.bpSystolic}/${v.bpDiastolic} mmHg • ${v.pulse} bpm")
                    KeyValueRow("Temp / SpO2 / RR", "${v.tempF}°F • ${v.spo2}% • ${v.respRate}/min")
                    KeyValueRow("Blood Sugar / Weight", "${v.bloodSugar} mg/dL • ${v.weightKg} kg")
                }
            }
        }
    }
}

// Page 21: Discharge Summary Builder
@Composable
fun DoctorDischargeSummaryScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onGenerate: (String) -> Unit,
    onToast: (String) -> Unit
) {
    val ipd = uiState.ipdCases.first()
    var finalDx by remember { mutableStateOf(ipd.diagnosis) }
    var treatment by remember { mutableStateOf("IV antihypertensive stabilization followed by oral Telmisartan + Amlodipine titration.") }
    var procedures by remember { mutableStateOf("12-Lead ECG, Bedside 2D Echocardiography (LVEF 60%)") }
    var conditionAtDischarge by remember { mutableStateOf("Hemodynamically Stable, Afebrile, BP 124/78 mmHg") }
    var dischargeMeds by remember { mutableStateOf("1. Tab Telmisartan 40mg OD\n2. Tab Amlodipine 5mg OD\n3. Tab Rosuvastatin 10mg HS") }
    var followUp by remember { mutableStateOf("Cardiology OPD after 7 days with home BP log.") }
    var warningSigns by remember { mutableStateOf("Report to ER immediately if chest pain, severe headache, or BP > 160/100.") }
    var showPreview by remember { mutableStateOf(false) }

    Scaffold(topBar = { MediCareTopBar("Discharge Summary Builder", ipd.patientName, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                KeyValueRow("Patient", "${ipd.patientName} (${ipd.admissionId})", boldValue = true)
                KeyValueRow("Admission / Discharge", "${ipd.admissionDate} → 27 Nov 2026")
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = finalDx, onValueChange = { finalDx = it }, label = { Text("Final Diagnosis") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = treatment, onValueChange = { treatment = it }, label = { Text("Treatment Provided") }, minLines = 2, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = procedures, onValueChange = { procedures = it }, label = { Text("Procedures & Investigation Results") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = conditionAtDischarge, onValueChange = { conditionAtDischarge = it }, label = { Text("Condition at Discharge") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = dischargeMeds, onValueChange = { dischargeMeds = it }, label = { Text("Discharge Medications") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = followUp, onValueChange = { followUp = it }, label = { Text("Follow-up & Diet Advice") }, modifier = Modifier.fillMaxWidth())
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(value = warningSigns, onValueChange = { warningSigns = it }, label = { Text("Warning Signs") }, modifier = Modifier.fillMaxWidth())
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { onToast("Discharge draft saved") }, modifier = Modifier.weight(1f)) { Text("Save Draft") }
                OutlinedButton(onClick = { showPreview = true }, modifier = Modifier.weight(1f)) { Text("Preview") }
            }
            Button(
                onClick = {
                    onGenerate("$finalDx | $conditionAtDischarge")
                    showPreview = true
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Generate & Export Discharge PDF") }
        }
    }

    if (showPreview) {
        AlertDialog(
            onDismissRequest = { showPreview = false },
            title = { Text("Discharge Summary — ${ipd.patientName}") },
            text = { Text("Diagnosis: $finalDx\n\nCondition: $conditionAtDischarge\n\nMedications:\n$dischargeMeds\n\nFollow-up: $followUp\n\nWarning Signs: $warningSigns") },
            confirmButton = { Button(onClick = { onToast("Downloaded Discharge_Summary_${ipd.admissionId}.pdf (Demo)"); showPreview = false }) { Text("Download PDF") } },
            dismissButton = { TextButton(onClick = { showPreview = false }) { Text("Close") } }
        )
    }
}

// Pages 22–28: Follow-ups, Schedule, Leave, Consultation History, Notifications, Profile, Settings
// DoctorFollowUpsScreen is now defined in DoctorClinicalOpsRedesignedScreens.kt (Glossy 3D Design)

@Composable
fun DoctorScheduleScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onToggleDay: (String) -> Unit,
    onUpdateDayTiming: (day: String, newWindow: String, totalSlots: Int) -> Unit = { _, _, _ -> },
    onToast: (String) -> Unit
) {
    val timingPresets = remember {
        listOf(
            Triple("09:00 AM – 05:00 PM", "Till 5 PM", 28),
            Triple("09:00 AM – 07:00 PM", "Till 7 PM", 36),
            Triple("09:00 AM – 09:00 PM", "Till 9 PM", 44),
            Triple("09:00 AM – 10:00 PM", "Till 10 PM", 48),
            Triple("05:00 PM – 10:00 PM", "Eve 5–10 PM", 20)
        )
    }

    Scaffold(topBar = { MediCareTopBar("Doctor / Clinic OPD Schedule", "Slots up to 10:00 PM", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            item {
                Surface(
                    color = MediTealSoft,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Schedule, contentDescription = null, tint = MediTealDark, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Adjust your daily clinic OPD hours up to 10:00 PM (15-min slots auto-update for patients).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MediTealDeep,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
            items(uiState.doctorSchedule, key = { it.day }) { d ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(d.day, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text("${d.shiftOrOpdTime} • ${d.wardOrClinic}", style = MaterialTheme.typography.bodySmall, color = MediTeal)
                            if (d.totalSlots > 0) {
                                Text("Booked: ${d.bookedSlots} / ${d.totalSlots} slots (15-min)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                        Switch(checked = d.isAvailable, onCheckedChange = { onToggleDay(d.day) })
                    }
                    if (d.isAvailable) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(timingPresets) { (window, shortLabel, slotCount) ->
                                FilterChip(
                                    selected = d.shiftOrOpdTime.equals(window, ignoreCase = true),
                                    onClick = { onUpdateDayTiming(d.day, window, slotCount) },
                                    label = { Text(shortLabel, style = MaterialTheme.typography.labelSmall, maxLines = 1) }
                                )
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { onToast("OPD availability up to 10:00 PM synced with Patient Booking") },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text("Sync Clinic Availability")
                }
            }
        }
    }
}

@Composable
fun DoctorLeaveManagementScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSubmitLeave: (String, String, String, String) -> Unit
) {
    var leaveType by remember { mutableStateOf("Casual Leave") }
    var startDate by remember { mutableStateOf("10 Dec 2026") }
    var endDate by remember { mutableStateOf("11 Dec 2026") }
    var reason by remember { mutableStateOf("") }

    Scaffold(topBar = { MediCareTopBar("Leave Management", onBack = onBack) }) { padding ->
        LazyColumn(modifier = Modifier.fillMaxSize().padding(padding), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            item {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Apply for Leave", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Casual Leave", "Medical Leave", "Conference").forEach { t ->
                            FilterChip(selected = leaveType == t, onClick = { leaveType = t }, label = { Text(t) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = startDate, onValueChange = { startDate = it }, label = { Text("Start Date") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = endDate, onValueChange = { endDate = it }, label = { Text("End Date") }, modifier = Modifier.weight(1f))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    OutlinedTextField(value = reason, onValueChange = { reason = it }, label = { Text("Reason *") }, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    Button(
                        onClick = {
                            if (reason.isNotBlank()) {
                                onSubmitLeave(leaveType, startDate, endDate, reason.trim())
                                reason = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Submit Leave Request") }
                }
            }
            items(uiState.leaveRequests, key = { it.id }) { lv ->
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${lv.leaveType} (${lv.staffName})", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        StatusPill(lv.status, if (lv.status == "Approved") MediSuccessBg else MediWarningBg, if (lv.status == "Approved") MediSuccess else MediWarning)
                    }
                    Text("${lv.startDate} to ${lv.endDate} • ${lv.reason}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
fun DoctorConsultationHistoryScreen(uiState: HmsSuiteUiState, onBack: () -> Unit) {
    var query by remember { mutableStateOf("") }
    val filtered = uiState.consultations.filter {
        query.isBlank() || it.patientName.contains(query, true) || it.primaryDiagnosis.contains(query, true)
    }
    Scaffold(topBar = { MediCareTopBar("Consultation History", "${filtered.size} completed", onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(value = query, onValueChange = { query = it }, placeholder = { Text("Filter by patient or diagnosis...") }, leadingIcon = { Icon(Icons.Outlined.Search, null) }, modifier = Modifier.fillMaxWidth().padding(16.dp), shape = RoundedCornerShape(14.dp))
            LazyColumn(contentPadding = PaddingValues(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(filtered, key = { it.id }) { c ->
                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(c.patientName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            Text(c.date, style = MaterialTheme.typography.labelSmall, color = MediTeal)
                        }
                        Text("${c.patientId} • ${c.primaryDiagnosis}", style = MaterialTheme.typography.bodySmall)
                        Text(c.treatmentPlan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

// DoctorProfileScreen is now defined in DoctorClinicalOpsRedesignedScreens.kt (Glossy 3D Image 6 Style)

@Composable
fun SuiteSimpleSettingsScreen(
    title: String,
    darkMode: Boolean,
    onBack: () -> Unit,
    onToggleDark: (Boolean) -> Unit,
    onSwitchPortal: () -> Unit,
    onLogout: () -> Unit,
    onToast: (String) -> Unit
) {
    var alerts by remember { mutableStateOf(true) }
    var language by remember { mutableStateOf("English (India)") }
    Scaffold(topBar = { MediCareTopBar(title, onBack = onBack) }) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Dark Mode Theme", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = darkMode, onCheckedChange = onToggleDark)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Clinical Push Notifications", style = MaterialTheme.typography.titleSmall)
                    Switch(checked = alerts, onCheckedChange = { alerts = it })
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text("Language", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("English (India)", "हिन्दी", "ಕನ್ನಡ").forEach { l ->
                        FilterChip(selected = language == l, onClick = { language = l }, label = { Text(l) })
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedButton(onClick = { onToast("Password changed in demo mode") }, modifier = Modifier.fillMaxWidth()) { Text("Change Password") }
            }
            OutlinedButton(onClick = onSwitchPortal, modifier = Modifier.fillMaxWidth()) { Text("Switch Hospital Portal (4-Panel Hub)") }
            Button(onClick = onLogout, colors = ButtonDefaults.buttonColors(containerColor = MediDanger), modifier = Modifier.fillMaxWidth()) { Text("Logout") }
        }
    }
}
