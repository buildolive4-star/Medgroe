package com.example.ui.staff

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.StaffRole
import com.example.data.firebase.ChatChannel
import com.example.ui.components.FeatureLockedPlaceholder
import com.example.ui.components.GlowingAccentHairline
import com.example.ui.components.GlowingNavIcon
import com.example.ui.components.HospitalChatScreen
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCare3DNavTransitions
import com.example.ui.components.MediCareCard
import com.example.ui.components.MediCareTopBar
import com.example.ui.components.StatusPill
import com.example.ui.doctor.DoctorLeaveManagementScreen
import com.example.ui.doctor.DoctorPatientVitalsScreen
import com.example.ui.doctor.SuiteSimpleSettingsScreen
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.HmsSuiteViewModel
import kotlinx.coroutines.launch

object StaffRoutes {
    const val LOGIN = "staff_login"
    const val OTP_SETUP = "staff_otp_setup"
    const val DASHBOARD = "staff_dashboard"
    const val RECEPTION_DESK = "staff_reception_desk"
    const val MY_DUTY = "staff_my_duty"
    const val SHIFT_SCHEDULE = "staff_shift_schedule"
    const val PATIENT_ASSIGNMENT = "staff_patient_assignment"
    const val IPD_PATIENTS = "staff_ipd_patients"
    const val PATIENT_DETAILS = "staff_patient_details/{admId}"
    const val PATIENT_VITALS = "staff_patient_vitals"
    const val VITALS_ENTRY = "staff_vitals_entry"
    const val MEDICATION = "staff_medication"
    const val DOCTOR_INSTRUCTIONS = "staff_doctor_instructions"
    const val NURSING_NOTES = "staff_nursing_notes"
    const val CARE_CHECKLIST = "staff_care_checklist"
    const val PATIENT_MONITORING = "staff_monitoring"
    const val ADMISSION_ASSIST = "staff_admission_assist"
    const val BED_MANAGEMENT = "staff_bed_management"
    const val PATIENT_TRANSFER = "staff_patient_transfer"
    const val DISCHARGE_ASSIST = "staff_discharge_assist"
    const val ATTENDANCE_ROSTER = "staff_attendance_roster"
    const val LEAVE = "staff_leave"
    const val EMERGENCY_ALERTS = "staff_emergency_alerts"
    const val NOTIFICATIONS = "staff_notifications"
    const val CHAT = "staff_chat"
    const val HEAD_NURSE_HUB = "staff_head_nurse_hub"
    const val PROFILE = "staff_profile"
    const val SETTINGS = "staff_settings"

    fun patientDetails(admId: String) = "staff_patient_details/$admId"
}

private data class StaffNavItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun StaffPanelHost(
    viewModel: HmsSuiteViewModel,
    uiState: HmsSuiteUiState,
    onSwitchPortal: () -> Unit
) {
    val cfg = uiState.featureConfig
    val isSuper = uiState.isMainAdmin
    val isLockedApk = uiState.lockedPanel != "ALL"

    if (!cfg.staffPanelEnabled && !isSuper) {
        FeatureLockedPlaceholder(
            featureTitle = "Nurse & Staff Panel",
            onBack = if (!isLockedApk) onSwitchPortal else null
        )
        return
    }

    val navController = rememberNavController()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val backStack by navController.currentBackStackEntryAsState()
    val currentRoute = backStack?.destination?.route

    val sidebarItems = remember(uiState.staffRole, cfg, isSuper) {
        buildList {
            add(StaffNavItem("Reception Desk", StaffRoutes.RECEPTION_DESK, Icons.Filled.Desk))
            add(StaffNavItem("Ward Dashboard", StaffRoutes.DASHBOARD, Icons.Outlined.Dashboard))
            if (cfg.liveChatEnabled || isSuper) {
                add(StaffNavItem("Live Team Chat", StaffRoutes.CHAT, Icons.Filled.Forum))
            }
            add(StaffNavItem("My Duty", StaffRoutes.MY_DUTY, Icons.Outlined.WorkHistory))
            add(StaffNavItem("Shift Schedule", StaffRoutes.SHIFT_SCHEDULE, Icons.Outlined.Schedule))
            add(StaffNavItem("Patient Assignment", StaffRoutes.PATIENT_ASSIGNMENT, Icons.Outlined.AssignmentInd))
            if (cfg.staffBedManagementEnabled || isSuper) {
                add(StaffNavItem("Ward & Bed Management", StaffRoutes.BED_MANAGEMENT, Icons.Outlined.Bed))
            }
            add(StaffNavItem("IPD Patients", StaffRoutes.IPD_PATIENTS, Icons.Outlined.LocalHospital))
            if (cfg.staffVitalsEnabled || isSuper) {
                add(StaffNavItem("Patient Vitals", StaffRoutes.PATIENT_VITALS, Icons.Outlined.MonitorHeart))
                add(StaffNavItem("Vitals Entry", StaffRoutes.VITALS_ENTRY, Icons.Outlined.AddChart))
            }
            if (cfg.staffMedicationEnabled || isSuper) {
                add(StaffNavItem("Medication MAR", StaffRoutes.MEDICATION, Icons.Outlined.Medication))
            }
            add(StaffNavItem("Doctor Instructions", StaffRoutes.DOCTOR_INSTRUCTIONS, Icons.Outlined.FactCheck))
            add(StaffNavItem("Nursing Notes", StaffRoutes.NURSING_NOTES, Icons.Outlined.NoteAlt))
            add(StaffNavItem("Care Checklist", StaffRoutes.CARE_CHECKLIST, Icons.Outlined.Checklist))
            add(StaffNavItem("Patient Monitoring", StaffRoutes.PATIENT_MONITORING, Icons.Outlined.Sensors))
            add(StaffNavItem("Admission Assistance", StaffRoutes.ADMISSION_ASSIST, Icons.Outlined.HowToReg))
            add(StaffNavItem("Patient Transfer", StaffRoutes.PATIENT_TRANSFER, Icons.Outlined.SwapHoriz))
            add(StaffNavItem("Discharge Assistance", StaffRoutes.DISCHARGE_ASSIST, Icons.Outlined.ExitToApp))
            add(StaffNavItem("Attendance & Roster", StaffRoutes.ATTENDANCE_ROSTER, Icons.Outlined.EventAvailable))
            add(StaffNavItem("Leave Management", StaffRoutes.LEAVE, Icons.Outlined.BeachAccess))
            if (cfg.staffEmergencyAlertsEnabled || isSuper) {
                add(StaffNavItem("Emergency Alerts", StaffRoutes.EMERGENCY_ALERTS, Icons.Outlined.WarningAmber))
            }
            if (uiState.staffRole == StaffRole.HEAD_NURSE && (cfg.staffHeadNurseEnabled || isSuper)) {
                add(StaffNavItem("Head Nurse Console", StaffRoutes.HEAD_NURSE_HUB, Icons.Filled.SupervisorAccount))
            }
            add(StaffNavItem("Notifications", StaffRoutes.NOTIFICATIONS, Icons.Outlined.Notifications))
            add(StaffNavItem("Staff Profile", StaffRoutes.PROFILE, Icons.Outlined.AccountCircle))
            add(StaffNavItem("Settings", StaffRoutes.SETTINGS, Icons.Outlined.Settings))
        }
    }

    val bottomTabs = remember {
        listOf(
            Triple("Reception", StaffRoutes.RECEPTION_DESK, Icons.Filled.Desk),
            Triple("Patients", StaffRoutes.PATIENT_ASSIGNMENT, Icons.Filled.People),
            Triple("Ward", StaffRoutes.DASHBOARD, Icons.Filled.Home),
            Triple("Chat", StaffRoutes.CHAT, Icons.Filled.Forum),
            Triple("Profile", StaffRoutes.PROFILE, Icons.Filled.Person)
        )
    }

    val authRoutes = setOf(StaffRoutes.LOGIN, StaffRoutes.OTP_SETUP)
    val showChrome = currentRoute != null && currentRoute !in authRoutes
    val showBottom = currentRoute in bottomTabs.map { it.second }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 840.dp

        val contentBlock: @Composable () -> Unit = {
            Scaffold(
                snackbarHost = { SnackbarHost(snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showBottom && !isWide) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            GlowingAccentHairline(primaryColor = MediAqua, secondaryColor = MediSuccess)
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                                bottomTabs.forEach { (label, route, icon) ->
                                    val isSelected = currentRoute == route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { navController.navigate(route) { launchSingleTop = true } },
                                        icon = {
                                            GlowingNavIcon(selected = isSelected, glowColor = MediAqua) {
                                                Icon(icon, contentDescription = label)
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(selectedIconColor = MediTeal, selectedTextColor = MediTeal, indicatorColor = MediTealSoft)
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                MediCare3DAmbientShell(
                    modifier = Modifier.padding(innerPadding).fillMaxSize(),
                    primaryGlow = MediAqua,
                    secondaryGlow = MediSuccess
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = if (uiState.staffLoggedIn) StaffRoutes.RECEPTION_DESK else StaffRoutes.LOGIN,
                        enterTransition = { MediCare3DNavTransitions.enter },
                        exitTransition = { MediCare3DNavTransitions.exit },
                        popEnterTransition = { MediCare3DNavTransitions.popEnter },
                        popExitTransition = { MediCare3DNavTransitions.popExit },
                        modifier = Modifier.fillMaxSize()
                    ) {
                    composable(StaffRoutes.LOGIN) {
                        StaffLoginScreen(
                            showSwitchPortal = !isLockedApk,
                            onLogin = { role ->
                                viewModel.loginStaff(role) {
                                    navController.navigate(StaffRoutes.RECEPTION_DESK) { popUpTo(StaffRoutes.LOGIN) { inclusive = true } }
                                }
                            },
                            onOtpLogin = { role ->
                                viewModel.switchStaffRole(role)
                                navController.navigate(StaffRoutes.OTP_SETUP)
                            },
                            onSwitchPortal = onSwitchPortal
                        )
                    }
                    composable(StaffRoutes.OTP_SETUP) {
                        StaffOtpSetupScreen(
                            role = uiState.staffRole,
                            onBack = { navController.popBackStack() },
                            onComplete = {
                                viewModel.loginStaff(uiState.staffRole) {
                                    navController.navigate(StaffRoutes.RECEPTION_DESK) { popUpTo(0) { inclusive = true } }
                                }
                            }
                        )
                    }
                    composable(StaffRoutes.DASHBOARD) {
                        StaffDashboardScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onNavigate = { navController.navigate(it) { launchSingleTop = true } },
                            onOpenPatient = { navController.navigate(StaffRoutes.patientDetails(it)) }
                        )
                    }
                    composable(StaffRoutes.RECEPTION_DESK) {
                        StaffReceptionistDeskScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            showSwitchPortal = !isLockedApk,
                            onSwitchPortal = onSwitchPortal,
                            onUpdateOpdPatient = { updated -> viewModel.updateOpdPatientRecord(updated) },
                            onUpdateIpdPatient = { updated -> viewModel.updateIpdPatientRecord(updated) },
                            onAddWalkInPatient = { name, age, gender, mobile, blood, reason, allergies, followUp ->
                                viewModel.addDoctorWalkInPatient(
                                    patientName = name,
                                    age = age,
                                    gender = gender,
                                    mobile = mobile,
                                    bloodGroup = blood,
                                    reason = reason,
                                    allergies = allergies,
                                    followUpDate = followUp
                                )
                            },
                            onUpdateDoctorFee = { docId, newFee -> viewModel.updateDoctorConsultationFee(docId, newFee) },
                            onUpdateOpdFee = { aptId, newFee, paid -> viewModel.updateOpdVisitFee(aptId, newFee, paid) },
                            onUploadPrescriptionImage = { patientName, doctorName, title, notes, imagePath ->
                                viewModel.uploadPrescriptionImage(
                                    patientName = patientName,
                                    doctorName = doctorName,
                                    diagnosisOrTitle = title,
                                    notes = notes,
                                    imagePath = imagePath,
                                    uploadedByRole = "Receptionist"
                                )
                            },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    composable(StaffRoutes.MY_DUTY) {
                        StaffMyDutyScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onToggleShift = { viewModel.toggleShiftActive() },
                            onOpenSchedule = { navController.navigate(StaffRoutes.SHIFT_SCHEDULE) },
                            onOpenAttendance = { navController.navigate(StaffRoutes.ATTENDANCE_ROSTER) }
                        )
                    }
                    composable(StaffRoutes.SHIFT_SCHEDULE) {
                        StaffShiftScheduleScreen(uiState = uiState, onBack = { navController.popBackStack() })
                    }
                    composable(StaffRoutes.PATIENT_ASSIGNMENT) {
                        StaffPatientListScreen(
                            uiState = uiState,
                            title = "Patient Assignment",
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onOpenDetails = { navController.navigate(StaffRoutes.patientDetails(it)) },
                            onRecordVitals = { navController.navigate(StaffRoutes.VITALS_ENTRY) },
                            onMedication = { navController.navigate(StaffRoutes.MEDICATION) },
                            onNotes = { navController.navigate(StaffRoutes.NURSING_NOTES) }
                        )
                    }
                    composable(StaffRoutes.IPD_PATIENTS) {
                        StaffPatientListScreen(
                            uiState = uiState,
                            title = "IPD Admitted Patients",
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onOpenDetails = { navController.navigate(StaffRoutes.patientDetails(it)) },
                            onRecordVitals = { navController.navigate(StaffRoutes.VITALS_ENTRY) },
                            onMedication = { navController.navigate(StaffRoutes.MEDICATION) },
                            onNotes = { navController.navigate(StaffRoutes.NURSING_NOTES) }
                        )
                    }
                    composable(StaffRoutes.PATIENT_DETAILS) { e ->
                        val admId = e.arguments?.getString("admId") ?: ""
                        val pt = uiState.ipdCases.find { it.admissionId == admId } ?: uiState.ipdCases.first()
                        StaffPatientDetailsScreen(
                            pt = pt,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onRecordVitals = { navController.navigate(StaffRoutes.VITALS_ENTRY) },
                            onUpdatePatient = { updated -> viewModel.updateIpdPatientRecord(updated) }
                        )
                    }
                    composable(StaffRoutes.PATIENT_VITALS) {
                        if (!cfg.staffVitalsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Patient Vitals", onBack = { navController.popBackStack() })
                        } else {
                            DoctorPatientVitalsScreen(uiState = uiState, onBack = { navController.popBackStack() })
                        }
                    }
                    composable(StaffRoutes.VITALS_ENTRY) {
                        if (!cfg.staffVitalsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Vitals Entry", onBack = { navController.popBackStack() })
                        } else {
                            StaffVitalsEntryScreen(uiState = uiState, onBack = { navController.popBackStack() }, onSaveVitals = { viewModel.recordVitals(it) })
                        }
                    }
                    composable(StaffRoutes.MEDICATION) {
                        if (!cfg.staffMedicationEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Medication MAR", onBack = { navController.popBackStack() })
                        } else {
                            StaffMedicationScreen(
                                uiState = uiState,
                                onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                                onUpdateMedStatus = { id, st, note -> viewModel.updateMedicationStatus(id, st, note) }
                            )
                        }
                    }
                    composable(StaffRoutes.DOCTOR_INSTRUCTIONS) {
                        StaffDoctorInstructionsScreen(uiState = uiState, onBack = { navController.popBackStack() }) { id, st, n ->
                            viewModel.updateNurseInstructionStatus(id, st, n)
                        }
                    }
                    composable(StaffRoutes.NURSING_NOTES) {
                        StaffNursingNotesScreen(uiState = uiState, onBack = { navController.popBackStack() }, onAddNote = { viewModel.addNursingNote(it) })
                    }
                    composable(StaffRoutes.CARE_CHECKLIST) {
                        StaffCareChecklistScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onToggleTask = { viewModel.toggleCareChecklist(it) }
                        )
                    }
                    composable(StaffRoutes.PATIENT_MONITORING) {
                        StaffPatientMonitoringScreen(uiState = uiState, onBack = { navController.popBackStack() }, onRecordVitals = { navController.navigate(StaffRoutes.VITALS_ENTRY) })
                    }
                    composable(StaffRoutes.ADMISSION_ASSIST) {
                        StaffChecklistFlowScreen(
                            title = "Admission Assistance",
                            subtitle = "New IPD Intake Verification",
                            checklist = uiState.admissionChecklistState,
                            onBack = { navController.popBackStack() },
                            onToggle = { viewModel.toggleAdmissionChecklistItem(it) }
                        )
                    }
                    composable(StaffRoutes.BED_MANAGEMENT) {
                        if (!cfg.staffBedManagementEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Ward & Bed Management", onBack = { navController.popBackStack() })
                        } else {
                            StaffWardBedManagementScreen(uiState = uiState, onBack = { navController.popBackStack() }, onUpdateBedStatus = { id, st -> viewModel.updateBedStatus(id, st) })
                        }
                    }
                    composable(StaffRoutes.PATIENT_TRANSFER) {
                        StaffPatientTransferScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSubmitTransfer = { p, f, t, r -> viewModel.submitTransferRequest(p, f, t, r) },
                            onConfirmTransfer = { viewModel.confirmTransfer(it) }
                        )
                    }
                    composable(StaffRoutes.DISCHARGE_ASSIST) {
                        StaffChecklistFlowScreen(
                            title = "Discharge Assistance",
                            subtitle = "Patient Clearance Checklist",
                            checklist = uiState.dischargeChecklistState,
                            onBack = { navController.popBackStack() },
                            onToggle = { viewModel.toggleDischargeChecklistItem(it) }
                        )
                    }
                    composable(StaffRoutes.ATTENDANCE_ROSTER) {
                        StaffAttendanceRosterScreen(uiState = uiState, onBack = { navController.popBackStack() }, onCheckInOut = { viewModel.staffCheckInOut(it) })
                    }
                    composable(StaffRoutes.LEAVE) {
                        DoctorLeaveManagementScreen(uiState = uiState, onBack = { navController.popBackStack() }) { t, s, e, r ->
                            viewModel.submitLeaveRequest("Nurse Priya Nair", uiState.staffRole.label, t, s, e, r)
                        }
                    }
                    composable(StaffRoutes.EMERGENCY_ALERTS) {
                        if (!cfg.staffEmergencyAlertsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Emergency Alerts", onBack = { navController.popBackStack() })
                        } else {
                            StaffEmergencyAlertsScreen(uiState = uiState, onBack = { navController.popBackStack() }, onUpdateAlert = { id, st, n -> viewModel.updateEmergencyAlert(id, st, n) })
                        }
                    }
                    composable(StaffRoutes.HEAD_NURSE_HUB) {
                        if (!cfg.staffHeadNurseEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Head Nurse Console", onBack = { navController.popBackStack() })
                        } else {
                            HeadNurseManagementScreen(uiState = uiState, onBack = { navController.popBackStack() }, onAssignWardShift = { id, w, s -> viewModel.assignNurseWardShift(id, w, s) })
                        }
                    }
                    composable(StaffRoutes.CHAT) {
                        val senderName = when (uiState.staffRole) {
                            StaffRole.NURSE -> "Nurse Priya Nair"
                            StaffRole.HEAD_NURSE -> "Sr. Kavita Rao"
                            StaffRole.HOSPITAL_STAFF -> "Anil Deshmukh"
                        }
                        HospitalChatScreen(
                            messages = uiState.chatMessages,
                            currentUid = uiState.signedInUserId,
                            senderDisplayName = senderName,
                            senderRole = if (uiState.staffRole == StaffRole.HOSPITAL_STAFF) "STAFF" else "NURSE",
                            isMainAdmin = uiState.isMainAdmin,
                            chatEnabled = cfg.liveChatEnabled,
                            initialChannel = ChatChannel.DOCTOR_NURSE,
                            onBack = { navController.popBackStack() },
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onSendMessage = { ch, text, pinned ->
                                val roleCode = if (uiState.staffRole == StaffRole.HOSPITAL_STAFF) "STAFF" else "NURSE"
                                viewModel.sendHospitalChatMessage(ch, senderName, roleCode, text, pinned)
                            },
                            onTogglePin = { id, p -> viewModel.togglePinChatMessage(id, p) },
                            onDeleteMessage = { id -> viewModel.deleteChatMessage(id) }
                        )
                    }
                    composable(StaffRoutes.NOTIFICATIONS) {
                        Scaffold(topBar = { MediCareTopBar("Staff Notifications", onBack = { navController.popBackStack() }) }) { p ->
                            Column(modifier = Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.notifications.forEach { n ->
                                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            StatusPill(n.type.label, MediTealSoft, MediTealDark)
                                        }
                                        Text(n.message, style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                    composable(StaffRoutes.PROFILE) {
                        StaffProfileScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onSwitchRole = { viewModel.switchStaffRole(it) },
                            onOpenSettings = { navController.navigate(StaffRoutes.SETTINGS) },
                            onSwitchPortal = onSwitchPortal,
                            onLogout = {
                                viewModel.logoutStaff()
                                navController.navigate(StaffRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                            }
                        )
                    }
                    composable(StaffRoutes.SETTINGS) {
                        SuiteSimpleSettingsScreen(
                            title = "Staff Panel Settings",
                            darkMode = uiState.darkMode,
                            onBack = { navController.popBackStack() },
                            onToggleDark = { viewModel.toggleDarkMode(it) },
                            onSwitchPortal = onSwitchPortal,
                            onLogout = {
                                viewModel.logoutStaff()
                                navController.navigate(StaffRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                            },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    }
                }
            }
        }

        val drawerBody: @Composable () -> Unit = {
            Column(modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().padding(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    Image(painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632), contentDescription = "Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("MediCare Staff", style = MaterialTheme.typography.titleMedium, color = MediTeal, fontWeight = FontWeight.Bold)
                        Text(uiState.staffRole.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
                if (!isLockedApk) {
                    OutlinedButton(onClick = onSwitchPortal, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Default.SwapHoriz, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Switch Hospital Portal")
                    }
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp))
                sidebarItems.forEach { item ->
                    NavigationDrawerItem(
                        label = { Text(item.title, style = MaterialTheme.typography.labelLarge) },
                        icon = { Icon(item.icon, null) },
                        selected = currentRoute == item.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigate(item.route) { launchSingleTop = true }
                        }
                    )
                }
            }
        }

        if (showChrome && isWide) {
            PermanentNavigationDrawer(drawerContent = { PermanentDrawerSheet(modifier = Modifier.width(272.dp)) { drawerBody() } }, content = contentBlock)
        } else if (showChrome) {
            ModalNavigationDrawer(drawerState = drawerState, drawerContent = { ModalDrawerSheet(modifier = Modifier.width(292.dp)) { drawerBody() } }, content = contentBlock)
        } else {
            contentBlock()
        }
    }
}
