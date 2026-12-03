package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Logout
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
import com.example.ui.components.AdminBroadcastBanner
import com.example.ui.components.GlowingAccentHairline
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCareCard
import com.example.ui.components.StatusPill
import com.example.ui.components.hero3DShimmerGlow
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.MediCareUiState

@Composable
fun PortalHubScreen(
    patientState: MediCareUiState,
    suiteState: HmsSuiteUiState,
    userDisplayName: String = "",
    userEmail: String = "",
    onSelectPortal: (ActivePortal) -> Unit,
    onSignOut: () -> Unit = {}
) {
    MediCare3DAmbientShell(
        primaryGlow = MediAqua,
        secondaryGlow = AdminGold
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .verticalScroll(rememberScrollState())
                .navigationBarsPadding()
        ) {
            // Hero Header with 3D Shimmer & Ambient Glow
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(236.dp)
                    .hero3DShimmerGlow(shimmerColor = Color.White, glowAccent = MediAqua)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                            contentDescription = "MediCare Logo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "MediCare HMS",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = userDisplayName.ifBlank { "Live Cloud Hospital Suite" },
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.92f)
                            )
                        }
                    }
                    FilledTonalButton(
                        onClick = onSignOut,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = Color.White.copy(alpha = 0.2f),
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                        modifier = Modifier.testTag("hub_sign_out_button")
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Sign out",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Sign Out", style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (suiteState.isMainAdmin) {
                        StatusPill(
                            text = "MAIN SUPER ADMIN",
                            containerColor = AdminGold,
                            contentColor = Color.White
                        )
                    } else {
                        StatusPill(
                            text = "Firebase Live Sync Active",
                            containerColor = Color.White.copy(alpha = 0.22f),
                            contentColor = Color.White
                        )
                    }
                    if (userEmail.isNotBlank()) {
                        StatusPill(
                            text = userEmail,
                            containerColor = Color.White.copy(alpha = 0.14f),
                            contentColor = Color.White
                        )
                    }
                }
            }
            GlowingAccentHairline(
                primaryColor = MediAqua,
                secondaryColor = Color.White,
                modifier = Modifier.align(Alignment.BottomCenter)
            )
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
            val syncErr = patientState.cloudSyncError ?: suiteState.cloudSyncError
            if (syncErr != null) {
                Surface(
                    color = MediWarningBg,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.CloudOff, contentDescription = null, tint = MediWarning)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "Cloud sync notice: $syncErr",
                            style = MaterialTheme.typography.bodySmall,
                            color = MediNavy
                        )
                    }
                }
            }

            val cfg = suiteState.featureConfig
            if (cfg.hospitalNoticeBanner.isNotBlank()) {
                AdminBroadcastBanner(noticeText = cfg.hospitalNoticeBanner)
            }

            PortalCard(
                title = "Patient Panel",
                subtitle = "Book doctors, OPD tokens, medical records, live chat, GPS ambulance & billing",
                badge = if (cfg.patientPanelEnabled) "LIVE • ${patientState.appointments.size} Visits" else "PAUSED BY ADMIN",
                icon = Icons.Filled.Person,
                accentColor = if (cfg.patientPanelEnabled) MediTeal else MediWarning,
                accentBg = if (cfg.patientPanelEnabled) MediTealSoft else MediWarningBg,
                tag = "portal_patient_card",
                onClick = { onSelectPortal(ActivePortal.PATIENT) }
            )

            PortalCard(
                title = "Doctor Clinical Suite",
                subtitle = "Executive Sapphire-Emerald EMR, Live OPD queue, Prescription builder, IPD rounds & chat",
                badge = if (cfg.doctorPanelEnabled) "EXECUTIVE EMR • ${suiteState.opdQueue.count { it.isToday }} OPD" else "PAUSED BY ADMIN",
                icon = Icons.Filled.MedicalServices,
                accentColor = if (cfg.doctorPanelEnabled) DocSapphireDeep else MediWarning,
                accentBg = if (cfg.doctorPanelEnabled) DocSurfaceTint else MediWarningBg,
                tag = "portal_doctor_card",
                onClick = { onSelectPortal(ActivePortal.DOCTOR) }
            )

            PortalCard(
                title = "Nurse & Hospital Staff Panel",
                subtitle = "Vitals entry, medication MAR, doctor instructions, bed map, Head Nurse & team chat",
                badge = if (cfg.staffPanelEnabled) "LIVE • 3 Staff Roles" else "PAUSED BY ADMIN",
                icon = Icons.Filled.HealthAndSafety,
                accentColor = if (cfg.staffPanelEnabled) MediSuccess else MediWarning,
                accentBg = if (cfg.staffPanelEnabled) MediSuccessBg else MediWarningBg,
                tag = "portal_staff_card",
                onClick = { onSelectPortal(ActivePortal.STAFF) }
            )

            PortalCard(
                title = if (suiteState.isMainAdmin) "Main Super Admin Control" else "Hospital Admin / Co-Admin Panel",
                subtitle = if (suiteState.isMainAdmin) {
                    "Master feature switches, Co-Admin Manager (${suiteState.coAdmins.size}), broadcast & full ERP"
                } else {
                    "Unlock with Co-Admin Password created by Main Admin • Full Hospital ERP & Live Chat"
                },
                badge = if (suiteState.isMainAdmin) "MASTER CONTROL • ${suiteState.coAdmins.size} Co-Admins" else "CO-ADMIN / ERP",
                icon = Icons.Filled.AdminPanelSettings,
                accentColor = AdminGold,
                accentBg = AdminGoldSoft,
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
                    Icon(Icons.Filled.CloudDone, contentDescription = null, tint = MediTeal)
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Connected to Firebase Firestore: Appointments, patient profile, family members, documents, payments, clinical EMR notes, vitals, and admin audit logs sync automatically.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MediTealDark
                    )
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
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
        glowColor = accentColor,
        pulseGlow = true,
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
