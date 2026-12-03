package com.example.ui.doctor

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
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
import com.example.ui.components.formatInr
import com.example.viewmodel.HmsSuiteUiState
import kotlin.random.Random

/**
 * Exact Image 8: Doctor Ward Rounds Screen!
 * Deep blue-cyan curved hero + Doctor 3D sticker + status-tinted 3D cards (Stable / Observation / Critical)
 * with glowing circular patient avatars, structured Last Exam / Next Review rows, and 3 glossy action buttons!
 */
@Composable
fun DoctorRoundsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onAddNote: () -> Unit,
    onUpdatePlan: (String) -> Unit,
    onMarkCompleted: (String) -> Unit
) {
    val pendingRounds = uiState.ipdCases.count { !it.roundCompletedToday }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        containerColor = DocRoyalBtnStart
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Doctor Ward Rounds",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = buildAnnotatedString {
                                    withStyle(SpanStyle(color = Color(0xFFFCA5A5), fontWeight = FontWeight.ExtraBold)) {
                                        append("$pendingRounds ")
                                    }
                                    withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.Bold)) {
                                        append("rounds pending")
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_doctor,
                        contentDescription = "Doctor Ward Rounds",
                        size = 66.dp
                    )
                }
            }
        }

        items(uiState.ipdCases, key = { it.admissionId }) { ipd ->
            val (cardTint, cardBorder, avatarHalo, badgeColor, badgeIcon, pillBg, pillBorder, pillText) = when (ipd.condition) {
                PatientCondition.CRITICAL -> RoundVisualStyle(
                    listOf(Color(0xFAFFF5F5), Color(0xF5FFE8EA)),
                    Color(0xFFFDA4AF),
                    Color(0xFFEF4444),
                    Color(0xFFDC2626),
                    Icons.Filled.Warning,
                    DocRosePillBg,
                    DocRosePillBorder,
                    DocRoseInk
                )
                PatientCondition.OBSERVATION -> RoundVisualStyle(
                    listOf(Color(0xFAFFFDF5), Color(0xF5FEF6E0)),
                    Color(0xFFFCD34D),
                    Color(0xFFF59E0B),
                    Color(0xFFD97706),
                    Icons.Filled.Visibility,
                    DocAmberPillBg,
                    DocAmberPillBorder,
                    DocAmberInk
                )
                else -> RoundVisualStyle(
                    listOf(Color(0xFAFFFFFF), Color(0xF5EEF8FF)),
                    Color(0xFF7DD3FC),
                    DocCyanBright,
                    DocHeroMid,
                    Icons.Filled.MonitorHeart,
                    DocMintPillBg,
                    DocMintPillBorder,
                    DocMintInk
                )
            }

            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                tintColors = cardTint,
                borderColor = cardBorder,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left Glowing Circular Patient Avatar + Status Overlay (Exact Image 8!)
                    Box(modifier = Modifier.size(68.dp)) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .shadow(8.dp, CircleShape, spotColor = avatarHalo)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFFCFFAFE))))
                                .border(2.5.dp, avatarHalo, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(38.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(26.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                                .border(2.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(14.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ipd.patientName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = DocNavyInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${ipd.ward} • ${ipd.roomNumber} / ${ipd.bedNumber}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocBlueLink,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            DoctorGlossyStatusPill(
                                text = ipd.condition.label,
                                bgColor = pillBg,
                                borderColor = pillBorder,
                                textColor = pillText,
                                icon = badgeIcon
                            )
                        }

                        // Structured Schedule Rows (Exact Image 8!)
                        RoundExamRow(icon = Icons.Filled.CalendarToday, label = "Last Exam", value = ipd.lastExam)
                        RoundExamRow(icon = Icons.Filled.Schedule, label = "Next Review", value = ipd.nextReview)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Bottom 3 Glossy Pill Buttons: [Add Note] [Plan] [Done / Complete] (Exact Image 8!)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    DoctorGlossyPillButton(
                        text = "Add Note",
                        icon = Icons.Filled.NoteAdd,
                        gradient = listOf(Color.White, Color(0xFFF1F8FF)),
                        textColor = DocNavyInk,
                        borderColor = Color(0xFFBAE6FD),
                        height = 42.dp,
                        onClick = onAddNote,
                        modifier = Modifier.weight(1f)
                    )
                    DoctorGlossyPillButton(
                        text = "Plan",
                        icon = Icons.Filled.EventNote,
                        gradient = listOf(Color.White, Color(0xFFF1F8FF)),
                        textColor = DocNavyInk,
                        borderColor = Color(0xFFBAE6FD),
                        height = 42.dp,
                        onClick = { onUpdatePlan(ipd.admissionId) },
                        modifier = Modifier.weight(0.9f)
                    )
                    DoctorGlossyPillButton(
                        text = if (ipd.roundCompletedToday) "Done" else "Complete",
                        icon = Icons.Filled.CheckCircle,
                        gradient = if (ipd.roundCompletedToday) listOf(DocEmeraldBtnStart, DocHeroTeal) else listOf(DocRoyalBtnStart, DocRoyalBtnEnd),
                        textColor = Color.White,
                        height = 42.dp,
                        enabled = !ipd.roundCompletedToday,
                        onClick = { onMarkCompleted(ipd.admissionId) },
                        modifier = Modifier.weight(1.1f)
                    )
                }
            }
        }
    }
}

private data class RoundVisualStyle(
    val tint: List<Color>,
    val border: Color,
    val halo: Color,
    val badgeColor: Color,
    val badgeIcon: ImageVector,
    val pillBg: Color,
    val pillBorder: Color,
    val pillText: Color
)

@Composable
private fun RoundExamRow(icon: ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(14.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = DocSlateText,
            modifier = Modifier.width(72.dp),
            maxLines = 1
        )
        Text("|", color = Color(0xFFCBD5E1), fontSize = 11.sp)
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = DocNavyInk,
            fontWeight = FontWeight.ExtraBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/**
 * Exact Image 8 Card Architecture applied to Nurse Instructions!
 * Features Nurse 3D Sticker in curved hero + Vaccine 3D Sticker in order composer + status-tinted 3D order cards!
 */
@Composable
fun DoctorNurseInstructionsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onSendInstruction: (NurseInstructionItem) -> Unit
) {
    val categories = listOf("Medicine Administration", "Patient Monitoring", "Vitals Monitoring", "Diet Instructions", "Wound Care", "General Nursing Care")
    var patientName by remember { mutableStateOf("Rameshwar Patil") }
    var category by remember { mutableStateOf(categories.first()) }
    var priority by remember { mutableStateOf(PriorityLevel.URGENT) }
    var details by remember { mutableStateOf("") }
    var showComposer by remember { mutableStateOf(false) }

    val pendingOrders = uiState.nurseInstructions.count { !it.status.equals("Completed", ignoreCase = true) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        containerColor = DocRoyalBtnStart
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Nurse Instructions",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.White.copy(alpha = 0.2f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = "$pendingOrders active nursing orders",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_nurse,
                        contentDescription = "Nurse Station",
                        size = 66.dp
                    )
                }
            }
        }

        // Quick Composer Banner with Vaccine 3D Sticker
        item {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                tintColors = listOf(Color(0xFAFFFFFF), Color(0xF5E0F7FF)),
                borderColor = Color(0xFF7DD3FC),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_vaccine,
                        contentDescription = "IV & Medication Orders",
                        size = 54.dp
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Issue New Nursing Care Order", style = MaterialTheme.typography.titleSmall, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                        Text("Direct IV, vitals & ward instructions sync live to Nurse Desk", style = MaterialTheme.typography.labelSmall, color = DocSlateText)
                    }
                    DoctorGlossyPillButton(
                        text = if (showComposer) "Hide" else "+ Order",
                        gradient = listOf(DocRoyalBtnStart, DocHeroMid),
                        height = 38.dp,
                        onClick = { showComposer = !showComposer }
                    )
                }

                if (showComposer) {
                    Spacer(modifier = Modifier.height(10.dp))
                    OutlinedTextField(value = patientName, onValueChange = { patientName = it }, label = { Text("Patient Name") }, singleLine = true, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories) { c ->
                            FilterChip(selected = category == c, onClick = { category = c }, label = { Text(c, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PriorityLevel.entries.forEach { p ->
                            FilterChip(selected = priority == p, onClick = { priority = p }, label = { Text(p.label, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    OutlinedTextField(value = details, onValueChange = { details = it }, label = { Text("Instruction Details *") }, minLines = 2, shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(10.dp))
                    DoctorGlossyPillButton(
                        text = "Send Instruction to Nurses",
                        icon = Icons.Filled.Send,
                        gradient = listOf(DocEmeraldBtnStart, DocHeroTeal),
                        height = 46.dp,
                        onClick = {
                            if (details.isNotBlank()) {
                                onSendInstruction(
                                    NurseInstructionItem(
                                        "NI-${Random.nextInt(600, 999)}",
                                        patientName,
                                        "Cardiac ICU • ICU-1",
                                        uiState.doctorProfile.fullName,
                                        category,
                                        details.trim(),
                                        priority,
                                        "Today",
                                        "Tomorrow",
                                        "Pending"
                                    )
                                )
                                details = ""
                                showComposer = false
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        // Image-8 Style Glossy Status-Tinted Nursing Order Cards
        items(uiState.nurseInstructions, key = { it.id }) { ni ->
            val isCompleted = ni.status.equals("Completed", ignoreCase = true)
            val isCritical = ni.priority == PriorityLevel.CRITICAL || ni.priority == PriorityLevel.URGENT
            val (tint, border, halo, badgeColor, badgeIcon, pillBg, pillBorder, pillText) = when {
                isCompleted -> RoundVisualStyle(
                    listOf(Color(0xFAFFFFFF), Color(0xF5ECFDF5)),
                    Color(0xFF6EE7B7),
                    DocEmeraldBtnStart,
                    DocEmeraldBtnStart,
                    Icons.Filled.CheckCircle,
                    DocMintPillBg,
                    DocMintPillBorder,
                    DocMintInk
                )
                isCritical -> RoundVisualStyle(
                    listOf(Color(0xFAFFF5F5), Color(0xF5FFE8EA)),
                    Color(0xFFFDA4AF),
                    Color(0xFFEF4444),
                    Color(0xFFDC2626),
                    Icons.Filled.Warning,
                    DocRosePillBg,
                    DocRosePillBorder,
                    DocRoseInk
                )
                else -> RoundVisualStyle(
                    listOf(Color(0xFAFFFDF5), Color(0xF5FEF6E0)),
                    Color(0xFFFCD34D),
                    Color(0xFFF59E0B),
                    Color(0xFFD97706),
                    Icons.Filled.HealthAndSafety,
                    DocAmberPillBg,
                    DocAmberPillBorder,
                    DocAmberInk
                )
            }

            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                tintColors = tint,
                borderColor = border,
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(62.dp)) {
                        Box(
                            modifier = Modifier
                                .size(58.dp)
                                .shadow(6.dp, CircleShape, spotColor = halo)
                                .clip(CircleShape)
                                .background(Brush.linearGradient(listOf(Color(0xFFDBEAFE), Color(0xFFCFFAFE))))
                                .border(2.dp, halo, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.MedicalServices, contentDescription = null, tint = DocHeroMid, modifier = Modifier.size(30.dp))
                        }
                        Box(
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(24.dp)
                                .clip(CircleShape)
                                .background(badgeColor)
                                .border(1.5.dp, Color.White, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(badgeIcon, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(ni.patientName, style = MaterialTheme.typography.titleMedium, color = DocNavyInk, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                Text("${ni.wardRoomBed} • ${ni.category}", style = MaterialTheme.typography.labelSmall, color = DocBlueLink, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            DoctorGlossyStatusPill(
                                text = ni.status,
                                bgColor = pillBg,
                                borderColor = pillBorder,
                                textColor = pillText,
                                icon = badgeIcon
                            )
                        }
                        RoundExamRow(icon = Icons.Filled.Flag, label = "Priority", value = ni.priority.label)
                        RoundExamRow(icon = Icons.Filled.CalendarToday, label = "Schedule", value = "${ni.startDate} → ${ni.endDate}")
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, border.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = ni.details,
                        style = MaterialTheme.typography.bodySmall,
                        color = DocNavyInk,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        }
    }
}

/**
 * Exact Image 9: Lab Reports Review Screen!
 * Deep blue-cyan curved header with gold "Reports" accent, "N pending review" dark pill,
 * "Your Health Reports, Our Priority" italic tagline, Report 3D Sticker,
 * circular diagnostic medallions, tinted summary containers, and glossy [Review & Sign] + [PDF] buttons!
 */
@Composable
fun DoctorLabReportsReviewScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onReviewReport: (String, String) -> Unit,
    onToast: (String) -> Unit
) {
    var reviewTarget by remember { mutableStateOf<LabOrderItem?>(null) }
    val pendingCount = uiState.labOrders.count { !it.reviewed }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        containerColor = DocRoyalBtnStart
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Lab ")
                                }
                                withStyle(SpanStyle(color = DocGoldHighlight, fontWeight = FontWeight.ExtraBold)) {
                                    append("Reports ")
                                }
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Review")
                                }
                            },
                            fontSize = 21.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = DocHeroDeep.copy(alpha = 0.78f),
                            border = BorderStroke(1.dp, DocCyanBright.copy(alpha = 0.55f))
                        ) {
                            Text(
                                text = "$pendingCount pending review",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                        Text(
                            text = "Your Health Reports, Our Priority",
                            style = MaterialTheme.typography.labelSmall,
                            fontStyle = FontStyle.Italic,
                            color = DocCyanBright,
                            maxLines = 1
                        )
                    }
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_report,
                        contentDescription = "Lab Reports",
                        size = 64.dp
                    )
                }
            }
        }

        items(uiState.labOrders, key = { it.id }) { rep ->
            val isProcessing = rep.status.equals("Processing", ignoreCase = true) || rep.status.equals("Ordered", ignoreCase = true)
            val (pillText, pillBg, pillBorder, pillInk, pillIcon, medallionColors, medallionIcon) = when {
                rep.isAbnormal -> LabVisualStyle(
                    "Abnormal", DocRosePillBg, DocRosePillBorder, DocRoseInk, Icons.Filled.Warning,
                    listOf(Color(0xFFFEE2E2), Color(0xFFFECACA)), Icons.Filled.WaterDrop
                )
                rep.reviewed -> LabVisualStyle(
                    "Reviewed", DocMintPillBg, DocMintPillBorder, DocMintInk, Icons.Filled.CheckCircle,
                    listOf(Color(0xFFD1FAE5), Color(0xFFBAE6FD)), Icons.Filled.FactCheck
                )
                isProcessing -> LabVisualStyle(
                    "Processing", DocAmberPillBg, DocAmberPillBorder, DocAmberInk, Icons.Filled.Settings,
                    listOf(Color(0xFFFEF3C7), Color(0xFFDBEAFE)), Icons.Filled.Biotech
                )
                else -> LabVisualStyle(
                    rep.status, Color(0xFFDBEAFE), Color(0xFF60A5FA), DocRoyalBtnStart, Icons.Filled.Science,
                    listOf(Color(0xFFDBEAFE), Color(0xFFCFFAFE)), Icons.Filled.Science
                )
            }

            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 24.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
                    // Glowing Circular Diagnostic Medallion (Exact Image 9!)
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .shadow(8.dp, CircleShape, spotColor = DocCyanBright)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(medallionColors))
                            .border(2.5.dp, DocCyanBright, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = medallionIcon,
                            contentDescription = null,
                            tint = if (rep.isAbnormal) Color(0xFFDC2626) else DocHeroDeep,
                            modifier = Modifier.size(32.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rep.testName,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = DocNavyInk,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 2
                                )
                                Text(
                                    text = "${rep.patientName} • ${rep.date}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = DocSlateText
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            DoctorGlossyStatusPill(
                                text = pillText,
                                bgColor = pillBg,
                                borderColor = pillBorder,
                                textColor = pillInk,
                                icon = pillIcon
                            )
                        }

                        // Soft Tinted Summary + Remarks Container (Exact Image 9!)
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (rep.isAbnormal) Color(0xFFFFEFEF) else Color(0xFFF3F8FF),
                            border = BorderStroke(1.dp, if (rep.isAbnormal) Color(0xFFFECDD3) else Color(0xFFD5E9F8)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text(
                                    text = "Summary: ${rep.summary}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (rep.isAbnormal) DocRoseInk else DocNavyInk,
                                    fontWeight = FontWeight.Bold
                                )
                                if (rep.doctorRemarks.isNotBlank()) {
                                    Text(
                                        text = "Remarks: ${rep.doctorRemarks}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (rep.reviewed) DocMintInk else DocRoyalBtnStart,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        // Glossy Action Buttons: Deep Royal Blue [Review & Sign] + White [PDF] (Exact Image 9!)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DoctorGlossyPillButton(
                                text = if (rep.reviewed) "Update Remarks" else "Review & Sign",
                                icon = if (rep.reviewed) Icons.Filled.EditNote else Icons.Filled.FactCheck,
                                gradient = listOf(DocRoyalBtnStart, DocRoyalBtnEnd),
                                height = 42.dp,
                                onClick = { reviewTarget = rep },
                                modifier = Modifier.weight(1.4f)
                            )
                            DoctorGlossyPillButton(
                                text = "PDF",
                                icon = Icons.Filled.PictureAsPdf,
                                gradient = listOf(Color.White, Color(0xFFEEF7FF)),
                                textColor = DocRoyalBtnStart,
                                borderColor = Color(0xFF93C5FD),
                                height = 42.dp,
                                onClick = { onToast("Lab Report PDF ready: ${rep.testName} (${rep.id}.pdf)") },
                                modifier = Modifier.weight(0.8f)
                            )
                        }
                    }
                }
            }
        }

        item {
            DoctorPriorityFooter(modifier = Modifier.padding(horizontal = 16.dp))
        }
    }

    reviewTarget?.let { rep ->
        var remarks by remember { mutableStateOf(rep.doctorRemarks) }
        AlertDialog(
            onDismissRequest = { reviewTarget = null },
            title = { Text("Doctor Remarks — ${rep.testName}", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = remarks,
                    onValueChange = { remarks = it },
                    label = { Text("Clinical Remarks") },
                    minLines = 3,
                    shape = RoundedCornerShape(14.dp)
                )
            },
            confirmButton = {
                Button(onClick = {
                    onReviewReport(rep.id, remarks.ifBlank { "Reviewed and noted in EMR" })
                    reviewTarget = null
                }) { Text("Mark Reviewed") }
            },
            dismissButton = { TextButton(onClick = { reviewTarget = null }) { Text("Cancel") } }
        )
    }
}

private data class LabVisualStyle(
    val pillText: String,
    val pillBg: Color,
    val pillBorder: Color,
    val pillInk: Color,
    val pillIcon: ImageVector,
    val medallionColors: List<Color>,
    val medallionIcon: ImageVector
)

/**
 * Doctor Profile Screen styled faithfully with Image 6's glowing sapphire-cyan header,
 * blue-tab Identity Card, Health Care & Hospital 3D stickers, and luminous pastel action cards!
 */
@Composable
fun DoctorProfileScreen(
    uiState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onEditProfile: () -> Unit,
    onOpenSettings: () -> Unit,
    onSwitchPortal: () -> Unit,
    onLogout: () -> Unit
) {
    val d = uiState.doctorProfile

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent)
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Doctor3DCurvedHero(showEcg = true) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (onOpenDrawer != null) {
                    Doctor3DCircularIconButton(
                        icon = Icons.Filled.Menu,
                        contentDescription = "Open Menu",
                        onClick = onOpenDrawer
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("Doctor", style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.ExtraBold)
                    Text("Profile", style = MaterialTheme.typography.headlineMedium, color = DocCyanBright, fontWeight = FontWeight.ExtraBold)
                    Text("${d.fullName} • ${d.doctorId}", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.9f))
                }
                Doctor3DSticker(
                    resId = R.drawable.sticker_doc_healthcare,
                    contentDescription = "Doctor Care Profile",
                    size = 66.dp
                )
            }
        }

        // Main Blue-Tab Doctor Identity Card (Image 6 style + Hospital 3D Sticker)
        Doctor3DGlassCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            cornerRadius = 24.dp,
            contentPadding = PaddingValues(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(listOf(DocHeroDeep, DocHeroMid, DocHeroTeal)))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Icon(Icons.Filled.Verified, contentDescription = null, tint = DocMintNeon, modifier = Modifier.size(18.dp))
                    Text("${d.fullName} (${d.registrationNumber})", style = MaterialTheme.typography.titleSmall, color = Color.White, fontWeight = FontWeight.ExtraBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }

            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .shadow(8.dp, CircleShape, spotColor = DocCyanBright)
                            .clip(CircleShape)
                            .border(2.5.dp, DocCyanBright, CircleShape)
                    ) {
                        DoctorAvatar(isFemale = false, contentDescription = d.fullName, size = 72.dp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(d.fullName, style = MaterialTheme.typography.titleMedium, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                        Text(d.specialization, style = MaterialTheme.typography.labelLarge, color = DocHeroMid, fontWeight = FontWeight.Bold)
                        Text(d.qualification, style = MaterialTheme.typography.labelSmall, color = DocSlateText)
                    }
                    Doctor3DSticker(resId = R.drawable.sticker_doc_hospital, contentDescription = "Hospital", size = 56.dp)
                }

                HorizontalDivider(color = Color(0xFFD5E9F8))
                RoundExamRow(Icons.Filled.LocalHospital, "Department", d.department)
                RoundExamRow(Icons.Filled.Payments, "Consult Fee", formatInr(d.consultationFeeInr))
                RoundExamRow(Icons.Filled.Schedule, "OPD Timing", d.opdTiming)
                RoundExamRow(Icons.Filled.Phone, "Mobile", d.mobile)
                RoundExamRow(Icons.Filled.Email, "Email", d.email)
            }
        }

        // Three Pastel 3D Action Cards (Image 6 aesthetic)
        ProfileAction3DCard(
            title = "Edit Doctor Profile",
            subtitle = "Update specialization, OPD hours, clinic address & fee",
            gradient = listOf(Color(0xFFE8FDF2), Color(0xFFC5F7DB)),
            borderColor = Color(0xFF6EE7B7),
            badgeColor = DocEmeraldBtnStart,
            icon = Icons.Filled.Edit,
            onClick = onEditProfile
        )
        ProfileAction3DCard(
            title = "Doctor Panel Settings",
            subtitle = "Theme mode, notifications & EMR preferences",
            gradient = listOf(Color(0xFFEBF7FF), Color(0xFFC7E8FF)),
            borderColor = Color(0xFF7DD3FC),
            badgeColor = DocHeroMid,
            icon = Icons.Filled.Settings,
            onClick = onOpenSettings
        )
        ProfileAction3DCard(
            title = "Switch Hospital Portal",
            subtitle = "Jump to Patient, Staff / Reception or Admin Panel",
            gradient = listOf(Color(0xFFF3ECFF), Color(0xFFDDD2FE)),
            borderColor = Color(0xFFC4B5FD),
            badgeColor = Color(0xFF7C3AED),
            icon = Icons.Filled.SwapHoriz,
            onClick = onSwitchPortal
        )

        DoctorGlossyPillButton(
            text = "Sign Out",
            icon = Icons.Filled.Logout,
            gradient = listOf(Color(0xFFDC2626), Color(0xFFB91C1C)),
            height = 48.dp,
            onClick = onLogout,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
        )

        DoctorPriorityFooter(modifier = Modifier.padding(horizontal = 16.dp))
    }
}

@Composable
private fun ProfileAction3DCard(
    title: String,
    subtitle: String,
    gradient: List<Color>,
    borderColor: Color,
    badgeColor: Color,
    icon: ImageVector,
    onClick: () -> Unit
) {
    Doctor3DGlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp),
        onClick = onClick,
        tintColors = gradient,
        borderColor = borderColor,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(badgeColor)
                    .border(2.dp, Color.White, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = DocSlateText, maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = DocHeroDeep)
        }
    }
}

/**
 * Glossy 3D Follow-Ups Screen (Bottom Tab 4) featuring Vaccine & Pharmacy 3D stickers
 * so every single bottom tab in the Doctor Panel has cohesive glossy 3D polish!
 */
@Composable
fun DoctorFollowUpsScreen(
    uiState: HmsSuiteUiState,
    onBack: () -> Unit,
    onUpdateFollowUpDate: (String, String) -> Unit = { _, _ -> },
    onOpenPrescriptionFor: (DoctorOpdItem) -> Unit = {},
    onOpenHistory: (String) -> Unit = {},
    onToast: (String) -> Unit
) {
    var editingItem by remember { mutableStateOf<DoctorOpdItem?>(null) }
    var draftDate by remember { mutableStateOf("") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Transparent),
        contentPadding = PaddingValues(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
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
                        containerColor = DocRoyalBtnStart
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = buildAnnotatedString {
                                withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.ExtraBold)) {
                                    append("Follow-up ")
                                }
                                withStyle(SpanStyle(color = DocCyanBright, fontWeight = FontWeight.ExtraBold)) {
                                    append("Schedule")
                                }
                            },
                            fontSize = 21.sp
                        )
                        Text(
                            text = "${uiState.opdQueue.size} OPD patients • Auto reminder sync",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                    Doctor3DSticker(
                        resId = R.drawable.sticker_doc_vaccine,
                        contentDescription = "Follow-up Preventive Care",
                        size = 62.dp
                    )
                }
            }
        }

        // Medication & Follow-Up Care Banner with Pharmacy 3D Sticker
        item {
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                tintColors = listOf(Color(0xFFE8FDF2), Color(0xFFD8F3FF)),
                borderColor = Color(0xFF6EE7B7),
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(12.dp)
            ) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Doctor3DSticker(resId = R.drawable.sticker_doc_pharmacy, contentDescription = "Pharmacy Adherence", size = 50.dp)
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Active OPD Follow-up Dates", style = MaterialTheme.typography.titleSmall, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                        Text("Tap a preset chip to update patient follow-up instantly", style = MaterialTheme.typography.labelSmall, color = DocSlateText)
                    }
                }
            }
        }

        items(uiState.opdQueue, key = { it.appointmentId }) { q ->
            Doctor3DGlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp),
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${q.tokenNumber} • ${q.patientName}", style = MaterialTheme.typography.titleSmall, color = DocNavyInk, fontWeight = FontWeight.ExtraBold)
                        Text("${q.patientId} • ${q.reason}", style = MaterialTheme.typography.labelSmall, color = DocSlateText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    DoctorGlossyStatusPill(
                        text = q.followUpDate.ifBlank { "Set Date" },
                        bgColor = DocMintPillBg,
                        borderColor = DocMintPillBorder,
                        textColor = DocMintInk,
                        icon = Icons.Filled.CalendarMonth
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf("After 3 Days", "After 7 Days", "After 15 Days", "After 1 Month")) { preset ->
                        val active = q.followUpDate.equals(preset, ignoreCase = true)
                        Surface(
                            onClick = { onUpdateFollowUpDate(q.appointmentId, preset) },
                            shape = RoundedCornerShape(50),
                            color = if (active) DocHeroMid else Color(0xFFF3F9FF),
                            border = BorderStroke(1.dp, if (active) DocCyanBright else Color(0xFFBAE6FD))
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (active) Color.White else DocNavyInk,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DoctorGlossyPillButton(
                        text = "Edit Date",
                        gradient = listOf(Color.White, Color(0xFFF0F8FF)),
                        textColor = DocNavyInk,
                        borderColor = Color(0xFF93C5FD),
                        height = 40.dp,
                        onClick = {
                            editingItem = q
                            draftDate = q.followUpDate
                        },
                        modifier = Modifier.weight(0.95f)
                    )
                    DoctorGlossyPillButton(
                        text = "History",
                        gradient = listOf(Color.White, Color(0xFFF0F8FF)),
                        textColor = DocNavyInk,
                        borderColor = Color(0xFF93C5FD),
                        height = 40.dp,
                        onClick = { onOpenHistory(q.patientName) },
                        modifier = Modifier.weight(0.85f)
                    )
                    DoctorGlossyPillButton(
                        text = "Prescription",
                        gradient = listOf(DocDarkEmrBtn, DocEmeraldBtnStart),
                        height = 40.dp,
                        onClick = { onOpenPrescriptionFor(q) },
                        modifier = Modifier.weight(1.2f)
                    )
                }
            }
        }
    }

    editingItem?.let { target ->
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Update Follow-up Date", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("${target.patientName} (${target.tokenNumber})", style = MaterialTheme.typography.bodySmall, color = DocHeroMid, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = draftDate,
                        onValueChange = { draftDate = it },
                        label = { Text("Follow-up Date") },
                        placeholder = { Text("e.g., 26 Dec 2026 or After 7 Days") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    onUpdateFollowUpDate(target.appointmentId, draftDate)
                    onToast("Follow-up updated for ${target.patientName}")
                    editingItem = null
                }) { Text("Save Date") }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Cancel") }
            }
        )
    }
}
