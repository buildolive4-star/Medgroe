package com.example.ui.screens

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.util.PrescriptionPdfHelper
import com.example.util.SavedPdfResult
import com.example.viewmodel.MediCareUiState
import kotlinx.coroutines.launch

// Screen 14: Glossy 3D Medical Records Archive (Matches Reference Image 9)
@Composable
fun MedicalRecordsScreen(
    uiState: MediCareUiState,
    onOpenDrawer: (() -> Unit)?,
    onViewPrescription: (String) -> Unit,
    onViewLabReport: (String) -> Unit,
    onUploadPrescriptionImage: (title: String, doctorName: String, notes: String, imagePath: String) -> Unit = { _, _, _, _ -> },
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var selectedTab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        Triple("Prescriptions", Icons.Filled.Medication, PatientEmerald),
        Triple("Lab Reports", Icons.Filled.Biotech, PatientRoyalBlue),
        Triple("Discharge", Icons.Filled.Description, PatientEmeraldDark),
        Triple("History", Icons.Filled.History, Color(0xFF7C3AED))
    )

    var showUploadDialog by remember { mutableStateOf(false) }
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }
    var generatingPdfId by remember { mutableStateOf<String?>(null) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // 1. Top Header (Image 9: Circle Button + "Medical Records / Your Health Records Archive" + EKG Heart-Plus Emblem)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 10.dp),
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
                            contentDescription = "Open menu",
                            onClick = onOpenDrawer
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Medical Records",
                            color = PatientNavy,
                            fontSize = 23.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Your Health Records Archive",
                            color = PatientNavy.copy(alpha = 0.72f),
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MonitorHeart,
                        contentDescription = null,
                        tint = PatientEmeraldBright,
                        modifier = Modifier.size(28.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .shadow(10.dp, CircleShape, spotColor = PatientEmeraldBright.copy(alpha = 0.6f))
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(PatientEmeraldBright, PatientEmeraldDark)))
                            .border(2.dp, Color.White, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = "Health Archive",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }

        // 2. Floating Glossy Pill Filter Tabs (Prescriptions / Lab Reports / Discharge / History — Image 9)
        item {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                itemsIndexed(tabs) { idx, (label, icon, accent) ->
                    val selected = selectedTab == idx
                    val pillShape = RoundedCornerShape(24.dp)
                    Row(
                        modifier = Modifier
                            .shadow(
                                elevation = if (selected) 9.dp else 4.dp,
                                shape = pillShape,
                                spotColor = if (selected) PatientEmerald.copy(alpha = 0.45f) else PatientRoyalBlue.copy(alpha = 0.14f)
                            )
                            .clip(pillShape)
                            .background(
                                if (selected) Brush.horizontalGradient(listOf(PatientEmeraldBright, PatientEmeraldDark))
                                else Brush.horizontalGradient(listOf(Color.White.copy(alpha = 0.96f), Color(0xFFF3F8FF)))
                            )
                            .border(1.2.dp, if (selected) Color.White.copy(alpha = 0.6f) else Color.White, pillShape)
                            .clickable { selectedTab = idx }
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else accent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = label,
                            color = if (selected) Color.White else PatientNavy,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                    }
                }
            }
        }

        when (selectedTab) {
            0 -> {
                // 3. Dashed-Border Mint-Aqua Upload Prescription Image Card (Image 9 + Nano Banana 3D Folder)
                item {
                    val cardShape = RoundedCornerShape(22.dp)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .shadow(10.dp, cardShape, spotColor = PatientEmerald.copy(alpha = 0.25f))
                            .clip(cardShape)
                            .background(
                                Brush.linearGradient(
                                    listOf(Color(0xFFE9FFF7), Color(0xFFD6F7F2), Color(0xFFC5F4E6))
                                )
                            )
                            .drawBehind {
                                drawRoundRect(
                                    color = PatientEmerald.copy(alpha = 0.45f),
                                    cornerRadius = CornerRadius(22.dp.toPx(), 22.dp.toPx()),
                                    style = Stroke(
                                        width = 1.6.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                                    )
                                )
                            }
                            .clickable { showUploadDialog = true }
                            .padding(14.dp)
                            .testTag("patient_open_rx_upload_card")
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_rx_folder_upload_3d),
                                    contentDescription = "Upload Prescription",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(66.dp)
                                        .shadow(6.dp, RoundedCornerShape(16.dp), spotColor = PatientRoyalBlue.copy(alpha = 0.35f))
                                        .clip(RoundedCornerShape(16.dp))
                                        .border(1.2.dp, Color.White, RoundedCornerShape(16.dp))
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "Upload Prescription Image",
                                        color = PatientEmeraldDark,
                                        fontSize = 16.5.sp,
                                        lineHeight = 20.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "Use Camera or Gallery to attach prescription photo directly to your health archive",
                                        color = PatientNavy.copy(alpha = 0.78f),
                                        fontSize = 12.5.sp,
                                        lineHeight = 16.5.sp,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            PatientGlossyGreenButton(
                                text = "Upload Prescription Photo",
                                leadingIcon = Icons.Filled.FileUpload,
                                trailingIcon = null,
                                darkStyle = true,
                                height = 46.dp,
                                onClick = { showUploadDialog = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("patient_upload_rx_button")
                            )
                        }
                    }
                }

                // 4. Glossy 3D Prescription Cards (Image 9)
                items(uiState.prescriptions, key = { it.id }) { rx ->
                    PatientGlassCard3D(
                        onClick = { onViewPrescription(rx.id) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = PatientMintChip
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    ) {
                                        Icon(Icons.Filled.MedicalServices, null, tint = PatientEmeraldDark, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text("Prescription", color = PatientEmeraldDark, fontSize = 12.sp, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                                if (rx.imagePath.isNotBlank()) {
                                    Surface(shape = RoundedCornerShape(16.dp), color = PatientSkyTile) {
                                        Text(
                                            text = "Photo",
                                            color = PatientRoyalBlue,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFF1F5F9),
                                border = BorderStroke(1.dp, Color.White)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                ) {
                                    Icon(Icons.Filled.CalendarMonth, null, tint = PatientRoyalBlue, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(rx.date, color = PatientNavy, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3D Rx Document Icon + Title / Doctor / Diagnosis
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(modifier = Modifier.size(66.dp)) {
                                Box(
                                    modifier = Modifier
                                        .size(60.dp)
                                        .shadow(5.dp, RoundedCornerShape(16.dp), spotColor = PatientRoyalBlue.copy(alpha = 0.25f))
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(Brush.verticalGradient(listOf(Color(0xFFF3F6FF), Color(0xFFE0EAFF))))
                                        .border(1.2.dp, Color.White, RoundedCornerShape(16.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Icon(
                                            imageVector = Icons.Filled.Description,
                                            contentDescription = "Prescription Document",
                                            tint = PatientRoyalBlue,
                                            modifier = Modifier.size(28.dp)
                                        )
                                        Spacer(modifier = Modifier.height(2.dp))
                                        Box(
                                            modifier = Modifier
                                                .width(26.dp)
                                                .height(3.dp)
                                                .clip(CircleShape)
                                                .background(PatientRoyalBlue.copy(alpha = 0.35f))
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(PatientEmeraldBright)
                                        .border(2.dp, Color.White, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Filled.Check, null, tint = Color.White, modifier = Modifier.size(13.dp))
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Text(
                                    text = rx.title,
                                    color = PatientNavy,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = rx.doctorName,
                                        color = PatientEmeraldDark,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier.weight(1f, fill = false)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Icon(Icons.Filled.Verified, contentDescription = "Verified", tint = PatientVerifiedBlue, modifier = Modifier.size(15.dp))
                                }
                                Text(
                                    text = "Diagnosis: ${rx.diagnosis}",
                                    color = PatientNavy.copy(alpha = 0.72f),
                                    fontSize = 12.sp,
                                    lineHeight = 16.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = PatientNavy, modifier = Modifier.size(22.dp))
                        }

                        if (rx.imagePath.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            LocalPrescriptionImage(
                                imagePath = rx.imagePath,
                                contentDescription = "Prescription photo for ${rx.title}",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(140.dp)
                                    .clip(RoundedCornerShape(14.dp))
                            )
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // Bottom 2 Buttons: Dark-Emerald View Prescription + Crisp White Outlined PDF
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PatientGlossyGreenButton(
                                text = "View Prescription",
                                leadingIcon = Icons.Filled.Visibility,
                                trailingIcon = null,
                                darkStyle = true,
                                height = 44.dp,
                                onClick = { onViewPrescription(rx.id) },
                                modifier = Modifier.weight(1.38f)
                            )
                            Surface(
                                onClick = {
                                    if (generatingPdfId != rx.id) {
                                        generatingPdfId = rx.id
                                        scope.launch {
                                            val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, rx)
                                            generatingPdfId = null
                                            res.onSuccess { saved ->
                                                onActionFeedback(
                                                    if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                                    else "PDF ready: ${saved.fileName}"
                                                )
                                                activePdfResult = saved
                                            }.onFailure { err ->
                                                onActionFeedback("PDF error: ${err.localizedMessage ?: "Failed to generate PDF"}")
                                            }
                                        }
                                    }
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, Color(0xFFCBD5E1)),
                                shadowElevation = 3.dp,
                                modifier = Modifier
                                    .weight(0.62f)
                                    .height(44.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center,
                                    modifier = Modifier.padding(horizontal = 8.dp)
                                ) {
                                    if (generatingPdfId == rx.id) {
                                        CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = Color(0xFFEF4444))
                                    } else {
                                        Icon(Icons.Filled.PictureAsPdf, contentDescription = null, tint = Color(0xFFEF4444), modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text("PDF", color = PatientNavy, fontSize = 13.5.sp, fontWeight = FontWeight.ExtraBold, maxLines = 1, softWrap = false)
                                }
                            }
                        }
                    }
                }
            }

            1 -> {
                items(uiState.labReports, key = { it.id }) { lab ->
                    PatientGlassCard3D(
                        onClick = { onViewLabReport(lab.id) },
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(16.dp), color = PatientLavenderTile) {
                                Text(lab.status, color = Color(0xFF6D28D9), fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Text(lab.testDate, color = PatientNavy.copy(alpha = 0.7f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(lab.testName, color = PatientNavy, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Text("${lab.labName} • Ordered by ${lab.orderedBy}", color = PatientNavy.copy(alpha = 0.72f), fontSize = 12.5.sp)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            PatientGlossyGreenButton(
                                text = "View Report",
                                leadingIcon = Icons.Filled.Visibility,
                                trailingIcon = null,
                                darkStyle = true,
                                height = 42.dp,
                                onClick = { onViewLabReport(lab.id) },
                                modifier = Modifier.weight(1f)
                            )
                            Surface(
                                onClick = {
                                    onActionFeedback("Opening ${lab.testName} report details")
                                    onViewLabReport(lab.id)
                                },
                                shape = RoundedCornerShape(22.dp),
                                color = Color.White,
                                border = BorderStroke(1.2.dp, PatientRoyalBlue.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(0.8f)
                                    .height(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("Open", color = PatientRoyalBlue, fontWeight = FontWeight.ExtraBold)
                                }
                            }
                        }
                    }
                }
            }

            2 -> {
                items(uiState.dischargeSummaries, key = { it.id }) { ds ->
                    PatientGlassCard3D(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(shape = RoundedCornerShape(16.dp), color = PatientSkyTile) {
                                Text("Discharge Summary", color = PatientRoyalBlue, fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                            Text(ds.dischargeDate, color = PatientNavy.copy(alpha = 0.72f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(ds.title, color = PatientNavy, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        KeyValueRow("Admission ID", ds.admissionId)
                        KeyValueRow("Doctor", "${ds.doctorName} (${ds.department})")
                        KeyValueRow("Diagnosis", ds.diagnosis)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(ds.summaryNotes, color = PatientNavy.copy(alpha = 0.75f), fontSize = 12.5.sp)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Follow-Up: ${ds.followUpInstructions}", color = PatientEmeraldDark, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(10.dp))
                        PatientGlossyGreenButton(
                            text = "Save Summary",
                            leadingIcon = Icons.Outlined.Download,
                            trailingIcon = null,
                            darkStyle = true,
                            height = 42.dp,
                            onClick = { onActionFeedback("Discharge Summary ${ds.id} ready") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            3 -> {
                items(uiState.medicalHistory, key = { it.id }) { item ->
                    PatientGlassCard3D(
                        contentPadding = PaddingValues(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(item.condition, color = PatientNavy, fontSize = 16.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.weight(1f))
                            Surface(shape = RoundedCornerShape(14.dp), color = PatientMintChip) {
                                Text(item.status, color = PatientEmeraldDark, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp))
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("${item.diagnosedDate} • ${item.doctorName}", color = PatientEmeraldDark, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(item.notes, color = PatientNavy.copy(alpha = 0.75f), fontSize = 12.5.sp)
                    }
                }
            }
        }

        // Bottom Curved Blue-Green Decorative Medical Wave Shield Footer (Image 9)
        item {
            PatientMedicalWaveFooter(showHospitalSticker = false)
        }
    }

    if (showUploadDialog) {
        PatientPrescriptionUploadDialog(
            onDismiss = { showUploadDialog = false },
            onSave = { title, doctorName, notes, imagePath ->
                onUploadPrescriptionImage(title, doctorName, notes, imagePath)
                showUploadDialog = false
            },
            onError = onActionFeedback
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

@Composable
private fun PatientPrescriptionUploadDialog(
    onDismiss: () -> Unit,
    onSave: (title: String, doctorName: String, notes: String, imagePath: String) -> Unit,
    onError: (String) -> Unit
) {
    var title by remember { mutableStateOf("OPD Prescription Photo") }
    var doctorName by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var pickedImagePath by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Upload Prescription Image", fontWeight = FontWeight.Bold) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Prescription Title / Diagnosis") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = doctorName,
                    onValueChange = { doctorName = it },
                    label = { Text("Doctor Name (Optional)") },
                    placeholder = { Text("e.g., Dr. Ananya Deshmukh") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Notes / Medicine Details") },
                    minLines = 2,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                PrescriptionImagePickerCard(
                    title = "Prescription Photo *",
                    subtitle = "Capture with Camera or choose from Gallery",
                    currentImagePath = pickedImagePath,
                    testTagPrefix = "patient_rx_dialog_picker",
                    onImageSaved = { pickedImagePath = it },
                    onClearImage = { pickedImagePath = "" },
                    onError = onError
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pickedImagePath.isBlank()) {
                        onError("Please capture or select a prescription photo first")
                    } else {
                        onSave(title, doctorName, notes, pickedImagePath)
                    }
                },
                modifier = Modifier.testTag("patient_save_uploaded_rx_btn")
            ) {
                Text("Save Prescription", maxLines = 1, softWrap = false)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

// Screen 15: Prescription Details (Real PDF Generation/Open + Prescription Image Upload)
@Composable
fun PrescriptionDetailsScreen(
    prescription: Prescription,
    onBack: () -> Unit,
    onAttachPrescriptionImage: (String) -> Unit = {},
    onActionFeedback: (String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isGeneratingPdf by remember { mutableStateOf(false) }
    var activePdfResult by remember { mutableStateOf<SavedPdfResult?>(null) }

    Scaffold(
        topBar = { MediCareTopBar(title = "Prescription Details", subtitle = prescription.id, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Hospital Letterhead
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                        contentDescription = "MediCare Hospital Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("MediCare Multi-Speciality Hospital", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = MediTeal)
                        Text("NABH Accredited • Digital e-Prescription", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp))
                KeyValueRow("Doctor", prescription.doctorName, boldValue = true)
                KeyValueRow("Qualification", prescription.doctorQualification)
                KeyValueRow("Department", prescription.department)
                KeyValueRow("Patient", "${prescription.patientName} (${prescription.patientId})")
                KeyValueRow("Date", prescription.date)
                if (prescription.uploadedBy.isNotBlank()) {
                    KeyValueRow("Uploaded By", prescription.uploadedBy, valueColor = MediTealDark, boldValue = true)
                }
            }

            // Attached / Uploadable Prescription Image
            PrescriptionImagePickerCard(
                title = if (prescription.imagePath.isBlank()) "Attach Prescription Photo" else "Uploaded Prescription Photo",
                subtitle = "Upload or replace a scanned / handwritten prescription image (included in PDF)",
                currentImagePath = prescription.imagePath,
                testTagPrefix = "patient_rx_detail_image",
                onImageSaved = onAttachPrescriptionImage,
                onError = onActionFeedback
            )

            // Diagnosis & Symptoms
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Clinical Assessment", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                KeyValueRow("Diagnosis", prescription.diagnosis, boldValue = true)
                KeyValueRow("Symptoms", prescription.symptoms)
            }

            // Medicines List
            if (prescription.medicines.isNotEmpty()) {
                MediCareCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Prescribed Medicines", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(10.dp))
                    prescription.medicines.forEachIndexed { idx, med ->
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("${idx + 1}. ${med.name}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                StatusPill(med.duration, MediTealSoft, MediTealDark)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Dosage: ${med.dosage} • ${med.timingNote}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScheduleChip("Morning", med.morning)
                                ScheduleChip("Afternoon", med.afternoon)
                                ScheduleChip("Night", med.night)
                            }
                        }
                        if (idx < prescription.medicines.lastIndex) {
                            HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                        }
                    }
                }
            }

            // Lab Tests & Follow-Up
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Recommended Lab Tests & Advice", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(8.dp))
                prescription.labRecommendations.forEach { test ->
                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 2.dp)) {
                        Icon(Icons.Outlined.Biotech, contentDescription = null, tint = MediTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(test, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueRow("Doctor Advice", prescription.advice)
                KeyValueRow("Follow-Up Date", prescription.followUpDate, valueColor = MediTeal, boldValue = true)
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, prescription)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                onActionFeedback(
                                    if (saved.savedToPublicDownloads) "PDF saved to Downloads/MediCare/${saved.fileName}"
                                    else "PDF generated: ${saved.fileName}"
                                )
                                activePdfResult = saved
                            }.onFailure { err ->
                                onActionFeedback("Could not create PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(1.22f).height(50.dp).testTag("rx_download_pdf_button")
                ) {
                    if (isGeneratingPdf) {
                        CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = Color.White)
                    } else {
                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Download PDF", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
                OutlinedButton(
                    onClick = {
                        isGeneratingPdf = true
                        scope.launch {
                            val res = PrescriptionPdfHelper.generatePatientPrescriptionPdf(context, prescription)
                            isGeneratingPdf = false
                            res.onSuccess { saved ->
                                PrescriptionPdfHelper.sharePdfExternally(context, saved.shareUri, saved.fileName)
                            }.onFailure { err ->
                                onActionFeedback("Could not share PDF: ${err.localizedMessage}")
                            }
                        }
                    },
                    enabled = !isGeneratingPdf,
                    shape = RoundedCornerShape(14.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp),
                    modifier = Modifier.weight(0.78f).height(50.dp).testTag("rx_share_print_pdf_button")
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Share", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                }
            }
        }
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

@Composable
private fun ScheduleChip(label: String, active: Boolean) {
    StatusPill(
        text = if (active) "$label ✓" else "$label –",
        containerColor = if (active) MediSuccessBg else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (active) MediSuccess else MaterialTheme.colorScheme.onSurfaceVariant
    )
}

// Screen 16: Lab Reports
@Composable
fun LabReportsScreen(
    uiState: MediCareUiState,
    onBack: () -> Unit,
    onViewReport: (String) -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Lab Reports", subtitle = "${uiState.labReports.size} NABL Diagnostic Reports", onBack = onBack) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(uiState.labReports, key = { it.id }) { report ->
                MediCareCard(
                    onClick = { onViewReport(report.id) },
                    modifier = Modifier.fillMaxWidth().testTag("lab_report_${report.id}")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StatusPill(report.status, MediSuccessBg, MediSuccess)
                        Text(report.testDate, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(report.testName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text(report.labName, style = MaterialTheme.typography.bodySmall, color = MediTeal)
                    Text("Ordered by ${report.orderedBy} • ${report.parameters.size} parameters", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onViewReport(report.id) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("View Full Report")
                    }
                }
            }
        }
    }
}

// Screen 17: Lab Report Details
@Composable
fun LabReportDetailsScreen(
    report: LabReport,
    patient: PatientProfile,
    onBack: () -> Unit,
    onDownload: () -> Unit
) {
    Scaffold(
        topBar = { MediCareTopBar(title = "Lab Report Details", subtitle = report.id, onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(report.testName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                    StatusPill(report.status, MediSuccessBg, MediSuccess)
                }
                Spacer(modifier = Modifier.height(10.dp))
                KeyValueRow("Patient", "${patient.fullName} (${patient.patientId})")
                KeyValueRow("Gender / Blood Group", "${patient.gender} • ${patient.bloodGroup}")
                KeyValueRow("Laboratory", report.labName)
                KeyValueRow("Test Date", report.testDate)
                KeyValueRow("Sample Type", report.sampleType)
                KeyValueRow("Referred By", report.orderedBy)
            }

            MediCareCard(modifier = Modifier.fillMaxWidth()) {
                Text("Test Parameters & Reference Ranges", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(10.dp))
                report.parameters.forEachIndexed { idx, param ->
                    val (bg, fg, label) = when (param.flag) {
                        LabResultFlag.NORMAL -> Triple(MediSuccessBg, MediSuccess, "Normal")
                        LabResultFlag.HIGH -> Triple(MediDangerBg, MediDanger, "High")
                        LabResultFlag.LOW -> Triple(MediWarningBg, MediWarning, "Low")
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(param.name, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
                            Text("Ref: ${param.referenceRange} ${param.unit}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("${param.result} ${param.unit}", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = fg)
                            Spacer(modifier = Modifier.height(2.dp))
                            StatusPill(label, bg, fg)
                        }
                    }
                    if (idx < report.parameters.lastIndex) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp))
                    }
                }
            }

            MediCareCard(modifier = Modifier.fillMaxWidth(), containerColor = MediTealSoft) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Outlined.FactCheck, contentDescription = null, tint = MediTeal)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Doctor Remarks", style = MaterialTheme.typography.titleSmall, color = MediTealDark, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(report.doctorRemarks, style = MaterialTheme.typography.bodyMedium, color = MediNavy)
            }

            Button(
                onClick = onDownload,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().height(52.dp).testTag("lab_download_report_button")
            ) {
                Icon(Icons.Outlined.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Download Verified Lab Report PDF")
            }
        }
    }
}
