package com.example.ui.doctor

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.*
import com.example.data.firebase.HospitalFeatureConfig
import com.example.ui.components.KeyValueRow
import com.example.ui.components.MediCareCard
import com.example.ui.components.PatientAlertActionRow
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.util.PatientAlertDispatcher

/**
 * Full-information clinical sheet shown immediately when a Doctor clicks ANY patient
 * in the OPD Queue or Doctor Dashboard Live Queue.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PatientQueueFullDetailsSheet(
    patient: DoctorOpdItem,
    doctorName: String,
    featureConfig: HospitalFeatureConfig,
    pastConsultations: List<ConsultationRecord>,
    patientLabs: List<LabOrderItem>,
    onDismiss: () -> Unit,
    onCallPatient: () -> Unit,
    onStartConsult: () -> Unit,
    onOpenPrescription: () -> Unit,
    onMarkCompleted: () -> Unit,
    onToast: (String) -> Unit
) {
    val context = LocalContext.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val hasAllergy = patient.allergies.isNotBlank() && !patient.allergies.equals("None", ignoreCase = true)

    val tokenAlertText = PatientAlertDispatcher.buildQueueCallMessage(
        patientName = patient.patientName,
        tokenNumber = patient.tokenNumber,
        doctorName = doctorName,
        roomOrClinic = patient.clinicName.ifBlank { patient.department }
    )
    val followUpAlertText = PatientAlertDispatcher.buildFollowUpReminderMessage(
        patientName = patient.patientName,
        doctorName = doctorName,
        followUpDate = patient.followUpDate.ifBlank { "next week" },
        clinicOrHospital = patient.clinicName.ifBlank { "MediCare Hospital" },
        notes = patient.reason
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        modifier = Modifier.testTag("patient_queue_full_details_sheet")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. Header Identity Card
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(DocSapphireDeep),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = patient.patientName.split(" ").mapNotNull { it.firstOrNull() }.take(2).joinToString("").uppercase(),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = patient.patientName,
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "${patient.patientId} • ${patient.age} yrs • ${patient.gender} • Blood ${patient.bloodGroup}",
                            style = MaterialTheme.typography.bodySmall,
                            color = DocSapphireMid,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            StatusPill("Token ${patient.tokenNumber}", DocSapphireDeep, Color.White)
                            QueueStatusBadge(patient.status)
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
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Call, contentDescription = null, tint = MediTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(patient.phone, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.SemiBold)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        StatusPill(
                            text = patient.paymentStatus,
                            containerColor = if (patient.paymentStatus.startsWith("Paid", ignoreCase = true)) MediSuccessBg else MediWarningBg,
                            contentColor = if (patient.paymentStatus.startsWith("Paid", ignoreCase = true)) MediSuccess else MediWarning
                        )
                        IconButton(
                            onClick = {
                                try {
                                    val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${patient.phone.filter { it.isDigit() || it == '+' }}"))
                                    context.startActivity(dial)
                                } catch (_: Exception) {
                                    onToast("Dialer unavailable on device")
                                }
                            },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(Icons.Filled.Phone, contentDescription = "Call patient", tint = MediTeal, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            // 2. Allergy Safety Strip
            Surface(
                color = if (hasAllergy) MediDangerBg else MediSuccessBg,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, if (hasAllergy) MediDanger.copy(alpha = 0.4f) else MediSuccess.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (hasAllergy) Icons.Filled.WarningAmber else Icons.Filled.VerifiedUser,
                        contentDescription = null,
                        tint = if (hasAllergy) MediDanger else MediSuccess,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = if (hasAllergy) "KNOWN ALLERGY ALERT" else "Allergy Check Clear",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasAllergy) MediDanger else MediSuccess,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (hasAllergy) patient.allergies else "No known drug or food allergies reported",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // 3. Latest Recorded Vitals (4-tile grid)
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(14.dp)) {
                Text("Latest Recorded Vitals", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VitalMiniTile("BP", patient.lastBp, MediDanger, Modifier.weight(1f))
                    VitalMiniTile("Pulse", patient.lastPulse, MediTeal, Modifier.weight(1f))
                }
                Spacer(modifier = Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    VitalMiniTile("SpO2", patient.lastSpo2, MediSuccess, Modifier.weight(1f))
                    VitalMiniTile("Temp", patient.lastTemp, MediWarning, Modifier.weight(1f))
                }
            }

            // 4. Complete Visit, Chronic Conditions & Medication Info
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Text("Complete Visit & Clinical Profile", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Chief Complaint", patient.reason, boldValue = true)
                KeyValueRow("Appointment ID", patient.appointmentId)
                KeyValueRow("Clinic / OPD Room", patient.clinicName)
                KeyValueRow("Scheduled Slot", "${patient.date} • ${patient.timeSlot}")
                KeyValueRow("Visit Type", "${patient.consultationType} • Wait: ${patient.waitingMins} mins")
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                KeyValueRow("Chronic Conditions", patient.chronicConditions)
                KeyValueRow("Current Medications", patient.currentMedications)
                KeyValueRow("Last Visit", patient.lastVisitDate)
                KeyValueRow("Next Follow-Up", patient.followUpDate, valueColor = MediTeal, boldValue = true)
            }

            // 5. Past Consultations & Lab Summaries (if any)
            if (pastConsultations.isNotEmpty() || patientLabs.isNotEmpty()) {
                MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                    Text("Recent Clinical History & Labs", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))
                    pastConsultations.take(2).forEach { rec ->
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("${rec.date} • ${rec.primaryDiagnosis}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(rec.treatmentPlan, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    patientLabs.take(2).forEach { lab ->
                        Surface(
                            color = if (lab.isAbnormal) MediDangerBg.copy(alpha = 0.6f) else MediInfoBg.copy(alpha = 0.6f),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp)
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text("Lab: ${lab.testName} (${lab.status})", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                                Text(lab.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }

            // 6. Admin-Controlled WhatsApp & SMS Alerts (Token Call + Follow-Up Reminder)
            MediCareCard(modifier = Modifier.fillMaxWidth(), contentPadding = PaddingValues(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Send Token & Follow-Up Alerts", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    val badgeText = when {
                        featureConfig.alertWhatsAppEnabled && featureConfig.alertSmsEnabled -> "WhatsApp + SMS"
                        featureConfig.alertWhatsAppEnabled -> "WhatsApp"
                        featureConfig.alertSmsEnabled -> "SMS Only"
                        else -> "Paused"
                    }
                    StatusPill(
                        text = badgeText,
                        containerColor = if (featureConfig.alertWhatsAppEnabled || featureConfig.alertSmsEnabled) MediTealSoft else MediWarningBg,
                        contentColor = if (featureConfig.alertWhatsAppEnabled || featureConfig.alertSmsEnabled) MediTealDark else MediWarning
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    "Channels are live-controlled by Hospital Admin. Tap below to send token alert or follow-up reminder.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(10.dp))

                Text("OPD Token / Call Alert", style = MaterialTheme.typography.labelMedium, color = MediTealDark, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                PatientAlertActionRow(
                    featureConfig = featureConfig,
                    recipientPhone = patient.phone,
                    messageText = tokenAlertText,
                    whatsAppLabel = "WhatsApp Token",
                    smsLabel = "SMS Token",
                    tagPrefix = "sheet_token",
                    onFeedback = onToast
                )

                if (featureConfig.autoSendFollowUpReminders && (featureConfig.alertWhatsAppEnabled || featureConfig.alertSmsEnabled)) {
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Follow-Up Reminder (${patient.followUpDate})", style = MaterialTheme.typography.labelMedium, color = DocSapphireMid, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(6.dp))
                    PatientAlertActionRow(
                        featureConfig = featureConfig,
                        recipientPhone = patient.phone,
                        messageText = followUpAlertText,
                        whatsAppLabel = "WhatsApp Follow-Up",
                        smsLabel = "SMS Follow-Up",
                        tagPrefix = "sheet_followup",
                        onFeedback = onToast
                    )
                }
            }

            // 7. Direct Clinical Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onCallPatient()
                        onDismiss()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(48.dp).testTag("sheet_call_token_btn")
                ) {
                    Icon(Icons.Filled.Campaign, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Call Token", style = MaterialTheme.typography.labelMedium)
                }
                Button(
                    onClick = {
                        onDismiss()
                        onStartConsult()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = DocSapphireDeep),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1.3f).height(48.dp).testTag("sheet_start_consult_btn")
                ) {
                    Icon(Icons.Filled.MedicalInformation, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Start EMR Consult", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilledTonalButton(
                    onClick = {
                        onDismiss()
                        onOpenPrescription()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(Icons.Outlined.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Write E-Rx")
                }
                FilledTonalButton(
                    onClick = {
                        onMarkCompleted()
                        onDismiss()
                    },
                    colors = ButtonDefaults.filledTonalButtonColors(containerColor = MediSuccessBg, contentColor = MediSuccess),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.weight(1f).height(46.dp)
                ) {
                    Icon(Icons.Filled.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Mark Done")
                }
            }
        }
    }
}

@Composable
private fun VitalMiniTile(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        color = accent.copy(alpha = 0.09f),
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(2.dp))
            Text(value, style = MaterialTheme.typography.titleSmall, color = accent, fontWeight = FontWeight.Bold)
        }
    }
}
