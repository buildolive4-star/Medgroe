package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ActivePortal
import com.example.ui.components.MediCareCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.MediCareUiState

@Composable
fun PortalHubScreen(
    patientState: MediCareUiState,
    suiteState: HmsSuiteUiState,
    onSelectPortal: (ActivePortal) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
    ) {
        // Hero Header
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_healthcare_1795682686498),
                contentDescription = "MediCare Hospital Management Suite",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                MediTealDark.copy(alpha = 0.92f),
                                MediTeal.copy(alpha = 0.80f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .padding(horizontal = 22.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                        contentDescription = "MediCare Logo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(14.dp))
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "MediCare HMS",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Complete 4-Panel Hospital Prototype",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                StatusPill(
                    text = "Patient • Doctor • Nurse/Staff • Admin ERP",
                    containerColor = Color.White.copy(alpha = 0.2f),
                    contentColor = Color.White
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 640.dp)
                .align(Alignment.CenterHorizontally)
                .offset(y = (-22).dp)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PortalCard(
                title = "Patient Panel",
                subtitle = "Book doctors, OPD tokens, medical records, lab reports, IPD tracking & billing",
                badge = "35 Screens • ${patientState.appointments.size} Visits",
                icon = Icons.Filled.Person,
                accentColor = MediTeal,
                accentBg = MediTealSoft,
                tag = "portal_patient_card",
                onClick = { onSelectPortal(ActivePortal.PATIENT) }
            )

            PortalCard(
                title = "Doctor Panel",
                subtitle = "OPD queue, EMR consultation, e-prescription builder, IPD rounds & lab review",
                badge = "28 Screens • ${suiteState.opdQueue.count { it.isToday }} Today OPD",
                icon = Icons.Filled.MedicalServices,
                accentColor = MediInfo,
                accentBg = MediInfoBg,
                tag = "portal_doctor_card",
                onClick = { onSelectPortal(ActivePortal.DOCTOR) }
            )

            PortalCard(
                title = "Nurse & Hospital Staff Panel",
                subtitle = "Vitals entry, medication MAR, doctor instructions, visual bed map & Head Nurse roster",
                badge = "29+ Screens • 3 Staff Roles",
                icon = Icons.Filled.HealthAndSafety,
                accentColor = MediSuccess,
                accentBg = MediSuccessBg,
                tag = "portal_staff_card",
                onClick = { onSelectPortal(ActivePortal.STAFF) }
            )

            PortalCard(
                title = "Hospital Admin ERP Panel",
                subtitle = "Full hospital control: patients, doctors, wards, billing, pharmacy, lab, HR, payroll & RBAC",
                badge = "30 Screens • ${suiteState.departments.size} Departments",
                icon = Icons.Filled.AdminPanelSettings,
                accentColor = MediWarning,
                accentBg = MediWarningBg,
                tag = "portal_admin_card",
                onClick = { onSelectPortal(ActivePortal.ADMIN) }
            )

            Surface(
                color = MediTealSoft,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Filled.Info, contentDescription = null, tint = MediTeal)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Prototype Testing Mode: All 4 panels run locally with Indian hospital demo data (₹ INR) and zero Google Sign-In required. You can switch panels anytime from the menu.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MediTealDark
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PortalCard(
    title: String,
    subtitle: String,
    badge: String,
    icon: ImageVector,
    accentColor: Color,
    accentBg: Color,
    tag: String,
    onClick: () -> Unit
) {
    MediCareCard(
        onClick = onClick,
        contentPadding = PaddingValues(18.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(accentBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(badge, accentBg, accentColor)
                Spacer(modifier = Modifier.height(6.dp))
                Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = "Open $title",
                tint = accentColor
            )
        }
    }
}
