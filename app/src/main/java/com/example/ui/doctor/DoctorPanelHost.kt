package com.example.ui.doctor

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
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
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
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.HmsSuiteViewModel
import kotlinx.coroutines.launch

object DoctorRoutes {
    const val LOGIN = "doc_login"
    const val OTP = "doc_otp"
    const val SETUP = "doc_setup"
    const val DASHBOARD = "doc_dashboard"
    const val APPOINTMENTS = "doc_appointments"
    const val APPOINTMENT_DETAILS = "doc_apt_details/{aptId}"
    const val OPD_QUEUE = "doc_opd_queue"
    const val CONSULTATION = "doc_consult/{aptId}"
    const val PATIENT_HISTORY = "doc_patient_history"
    const val E_PRESCRIPTION = "doc_erx"
    const val RX_PREVIEW = "doc_rx_preview/{rxId}"
    const val IPD_PATIENTS = "doc_ipd_patients"
    const val IPD_DETAILS = "doc_ipd_details/{admId}"
    const val TREATMENT_PLAN = "doc_treatment_plan/{admId}"
    const val PROGRESS_NOTES = "doc_progress_notes"
    const val DOCTOR_ROUNDS = "doc_rounds"
    const val LAB_ORDERS = "doc_lab_orders"
    const val LAB_REVIEW = "doc_lab_review"
    const val NURSE_INSTRUCTIONS = "doc_nurse_instructions"
    const val PATIENT_VITALS = "doc_patient_vitals"
    const val DISCHARGE_SUMMARY = "doc_discharge_summary"
    const val FOLLOW_UPS = "doc_follow_ups"
    const val SCHEDULE = "doc_schedule"
    const val LEAVE = "doc_leave"
    const val CONSULT_HISTORY = "doc_consult_history"
    const val NOTIFICATIONS = "doc_notifications"
    const val CHAT = "doc_chat"
    const val PROFILE = "doc_profile"
    const val SETTINGS = "doc_settings"

    fun aptDetails(id: String) = "doc_apt_details/$id"
    fun consultation(id: String) = "doc_consult/$id"
    fun rxPreview(id: String) = "doc_rx_preview/$id"
    fun ipdDetails(id: String) = "doc_ipd_details/$id"
    fun treatmentPlan(id: String) = "doc_treatment_plan/$id"
}

private data class DocNavEntry(val title: String, val route: String, val icon: ImageVector)

@Composable
fun DoctorPanelHost(
    viewModel: HmsSuiteViewModel,
    uiState: HmsSuiteUiState,
    onSwitchPortal: () -> Unit
) {
    DoctorClinicalTheme(darkTheme = uiState.darkMode) {
        val cfg = uiState.featureConfig
        val isSuper = uiState.isMainAdmin
        val isLockedApk = uiState.lockedPanel != "ALL"

        if (!cfg.doctorPanelEnabled && !isSuper) {
            FeatureLockedPlaceholder(
                featureTitle = "Doctor EMR Panel",
                onBack = if (!isLockedApk) onSwitchPortal else null
            )
            return@DoctorClinicalTheme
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

        val sidebarItems = remember(cfg, isSuper) {
            buildList {
                add(DocNavEntry("Executive Dashboard", DoctorRoutes.DASHBOARD, Icons.Outlined.Dashboard))
                if (cfg.liveChatEnabled || isSuper) {
                    add(DocNavEntry("Live Team Chat", DoctorRoutes.CHAT, Icons.Filled.Forum))
                }
                add(DocNavEntry("Appointments", DoctorRoutes.APPOINTMENTS, Icons.Outlined.CalendarMonth))
                if (cfg.doctorOpdQueueEnabled || isSuper) {
                    add(DocNavEntry("OPD Queue", DoctorRoutes.OPD_QUEUE, Icons.Outlined.Groups))
                    add(DocNavEntry("OPD Consultation EMR", DoctorRoutes.consultation("APT-2026-9041"), Icons.Outlined.MedicalInformation))
                }
                if (cfg.doctorIpdRoundsEnabled || isSuper) {
                    add(DocNavEntry("IPD Patients", DoctorRoutes.IPD_PATIENTS, Icons.Outlined.LocalHospital))
                    add(DocNavEntry("Doctor Rounds", DoctorRoutes.DOCTOR_ROUNDS, Icons.Outlined.FactCheck))
                    add(DocNavEntry("Progress Notes", DoctorRoutes.PROGRESS_NOTES, Icons.Outlined.NoteAdd))
                }
                if (cfg.doctorPrescriptionEnabled || isSuper) {
                    add(DocNavEntry("E-Prescription", DoctorRoutes.E_PRESCRIPTION, Icons.Outlined.EditNote))
                }
                if (cfg.doctorLabOrdersEnabled || isSuper) {
                    add(DocNavEntry("Lab Orders", DoctorRoutes.LAB_ORDERS, Icons.Outlined.Science))
                    add(DocNavEntry("Lab Reports Review", DoctorRoutes.LAB_REVIEW, Icons.Outlined.Biotech))
                }
                add(DocNavEntry("Patient History", DoctorRoutes.PATIENT_HISTORY, Icons.Outlined.History))
                if (cfg.doctorNurseOrdersEnabled || isSuper) {
                    add(DocNavEntry("Nurse Instructions", DoctorRoutes.NURSE_INSTRUCTIONS, Icons.Outlined.HealthAndSafety))
                }
                add(DocNavEntry("Patient Vitals", DoctorRoutes.PATIENT_VITALS, Icons.Outlined.MonitorHeart))
                add(DocNavEntry("Discharge Summary", DoctorRoutes.DISCHARGE_SUMMARY, Icons.Outlined.Description))
                add(DocNavEntry("Follow-ups", DoctorRoutes.FOLLOW_UPS, Icons.Outlined.EventRepeat))
                if (cfg.doctorScheduleLeaveEnabled || isSuper) {
                    add(DocNavEntry("Schedule", DoctorRoutes.SCHEDULE, Icons.Outlined.Schedule))
                    add(DocNavEntry("Leave Management", DoctorRoutes.LEAVE, Icons.Outlined.BeachAccess))
                }
                add(DocNavEntry("Consultation History", DoctorRoutes.CONSULT_HISTORY, Icons.Outlined.FolderShared))
                add(DocNavEntry("Notifications", DoctorRoutes.NOTIFICATIONS, Icons.Outlined.Notifications))
                add(DocNavEntry("Doctor Profile", DoctorRoutes.PROFILE, Icons.Outlined.AccountCircle))
                add(DocNavEntry("Settings", DoctorRoutes.SETTINGS, Icons.Outlined.Settings))
            }
        }

        var activePatientIdForRx by remember { mutableStateOf<String?>(null) }
        var activePatientNameForHistory by remember { mutableStateOf<String?>(null) }

        val bottomTabs = remember {
            listOf(
                Triple("Queue", DoctorRoutes.OPD_QUEUE, Icons.Filled.Groups),
                Triple("E-Rx", DoctorRoutes.E_PRESCRIPTION, Icons.Filled.EditNote),
                Triple("History", DoctorRoutes.PATIENT_HISTORY, Icons.Filled.History),
                Triple("Follow-up", DoctorRoutes.FOLLOW_UPS, Icons.Filled.EventRepeat),
                Triple("Command", DoctorRoutes.DASHBOARD, Icons.Filled.Dashboard)
            )
        }

        val authRoutes = setOf(DoctorRoutes.LOGIN, DoctorRoutes.OTP, DoctorRoutes.SETUP)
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
                            GlowingAccentHairline(primaryColor = DocMintGlow, secondaryColor = DocSapphireMid)
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                                bottomTabs.forEach { (label, route, icon) ->
                                    val isSelected = currentRoute == route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { navController.navigate(route) { launchSingleTop = true } },
                                        icon = {
                                            GlowingNavIcon(selected = isSelected, glowColor = DocMintGlow) {
                                                Icon(icon, contentDescription = label)
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = DocSapphireDeep,
                                            selectedTextColor = DocSapphireDeep,
                                            indicatorColor = DocSurfaceTint
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                MediCare3DAmbientShell(
                    modifier = Modifier.padding(innerPadding).fillMaxSize(),
                    primaryGlow = DocMintGlow,
                    secondaryGlow = DocIndigoAccent
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = if (uiState.doctorLoggedIn) DoctorRoutes.OPD_QUEUE else DoctorRoutes.LOGIN,
                        enterTransition = { MediCare3DNavTransitions.enter },
                        exitTransition = { MediCare3DNavTransitions.exit },
                        popEnterTransition = { MediCare3DNavTransitions.popEnter },
                        popExitTransition = { MediCare3DNavTransitions.popExit },
                        modifier = Modifier.fillMaxSize()
                    ) {
                    composable(DoctorRoutes.LOGIN) {
                        DoctorLoginScreen(
                            showSwitchPortal = !isLockedApk,
                            onLogin = {
                                viewModel.loginDoctor {
                                    navController.navigate(DoctorRoutes.OPD_QUEUE) { popUpTo(DoctorRoutes.LOGIN) { inclusive = true } }
                                }
                            },
                            onOtpLogin = { navController.navigate(DoctorRoutes.OTP) },
                            onForgotPassword = { viewModel.showToast("Demo password reset link sent to ${uiState.doctorProfile.email}") },
                            onSwitchPortal = onSwitchPortal
                        )
                    }
                    composable(DoctorRoutes.OTP) {
                        DoctorOtpScreen(
                            mobile = uiState.doctorProfile.mobile,
                            onBack = { navController.popBackStack() },
                            onVerified = { navController.navigate(DoctorRoutes.SETUP) },
                            onResend = { viewModel.showToast("Demo OTP 123456 resent") }
                        )
                    }
                    composable(DoctorRoutes.SETUP) {
                        DoctorProfileSetupScreen(
                            profile = uiState.doctorProfile,
                            gpsEnabled = cfg.gpsAutofetchEnabled || isSuper,
                            onBack = { navController.popBackStack() },
                            onSave = {
                                viewModel.updateDoctorProfile(it)
                                viewModel.loginDoctor {
                                    navController.navigate(DoctorRoutes.OPD_QUEUE) { popUpTo(0) { inclusive = true } }
                                }
                            }
                        )
                    }
                    composable(DoctorRoutes.DASHBOARD) {
                        DoctorDashboardScreen(
                            uiState = uiState,
                            showSwitchPortal = !isLockedApk,
                            onSwitchPortal = onSwitchPortal,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onNavigate = { navController.navigate(it) { launchSingleTop = true } },
                            onStartNextConsultation = {
                                val next = viewModel.startNextOpdPatient()
                                if (next != null) navController.navigate(DoctorRoutes.consultation(next.appointmentId))
                            },
                            onStartConsultationFor = { id -> navController.navigate(DoctorRoutes.consultation(id)) },
                            onOpenAppointmentDetails = { id -> navController.navigate(DoctorRoutes.aptDetails(id)) },
                            onOpenIpdPatient = { admId -> navController.navigate(DoctorRoutes.ipdDetails(admId)) },
                            onCallPatient = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.CALLED) },
                            onMarkCompleted = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.COMPLETED) },
                            onAddWalkInPatient = { name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp ->
                                viewModel.addDoctorWalkInPatient(name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp)
                            },
                            onOpenHistoryFor = { patName ->
                                activePatientNameForHistory = patName
                                navController.navigate(DoctorRoutes.PATIENT_HISTORY) { launchSingleTop = true }
                            },
                            onOpenPrescriptionFor = { pat ->
                                activePatientIdForRx = pat.appointmentId
                                navController.navigate(DoctorRoutes.E_PRESCRIPTION) { launchSingleTop = true }
                            },
                            onUpdateFollowUpDate = { aptId, date -> viewModel.updatePatientFollowUpDate(aptId, date) },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    composable(DoctorRoutes.APPOINTMENTS) {
                        DoctorAppointmentsScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onViewDetails = { navController.navigate(DoctorRoutes.aptDetails(it)) },
                            onStartConsult = { navController.navigate(DoctorRoutes.consultation(it)) },
                            onMarkCompleted = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.COMPLETED) }
                        )
                    }
                    composable(DoctorRoutes.APPOINTMENT_DETAILS) { e ->
                        val id = e.arguments?.getString("aptId") ?: ""
                        val apt = uiState.opdQueue.find { it.appointmentId == id } ?: uiState.opdQueue.first()
                        DoctorAppointmentDetailsScreen(
                            apt = apt,
                            onBack = { navController.popBackStack() },
                            onStartConsult = { navController.navigate(DoctorRoutes.consultation(apt.appointmentId)) },
                            onViewHistory = {
                                activePatientNameForHistory = apt.patientName
                                navController.navigate(DoctorRoutes.PATIENT_HISTORY)
                            },
                            onRescheduleRequest = { viewModel.showToast("Reschedule request sent to reception") }
                        )
                    }
                    composable(DoctorRoutes.OPD_QUEUE) {
                        if (!cfg.doctorOpdQueueEnabled && !isSuper) {
                            FeatureLockedPlaceholder("OPD Patient Queue", onBack = { navController.popBackStack() })
                        } else {
                            DoctorOpdQueueScreen(
                                uiState = uiState,
                                showSwitchPortal = !isLockedApk,
                                onSwitchPortal = onSwitchPortal,
                                onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                                onCallPatient = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.CALLED) },
                                onStartConsult = {
                                    viewModel.updateQueueStatus(it, com.example.data.QueueStatus.IN_CONSULTATION)
                                    navController.navigate(DoctorRoutes.consultation(it))
                                },
                                onSkipPatient = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.SKIPPED) },
                                onMarkCompleted = { viewModel.updateQueueStatus(it, com.example.data.QueueStatus.COMPLETED) },
                                onOpenPrescription = { navController.navigate(DoctorRoutes.E_PRESCRIPTION) },
                                onOpenPrescriptionFor = { pat ->
                                    activePatientIdForRx = pat.appointmentId
                                    navController.navigate(DoctorRoutes.E_PRESCRIPTION) { launchSingleTop = true }
                                },
                                onOpenHistory = { patName ->
                                    activePatientNameForHistory = patName
                                    navController.navigate(DoctorRoutes.PATIENT_HISTORY) { launchSingleTop = true }
                                },
                                onUpdateFollowUpDate = { aptId, date -> viewModel.updatePatientFollowUpDate(aptId, date) },
                                onAddWalkInPatient = { name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp ->
                                    viewModel.addDoctorWalkInPatient(name, age, gender, mobile, bloodGroup, reason, allergies, followUp, bp, temp)
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }
                    }
                    composable(DoctorRoutes.CONSULTATION) { e ->
                        if (!cfg.doctorOpdQueueEnabled && !isSuper) {
                            FeatureLockedPlaceholder("OPD Consultation EMR", onBack = { navController.popBackStack() })
                        } else {
                            val id = e.arguments?.getString("aptId") ?: ""
                            val apt = uiState.opdQueue.find { it.appointmentId == id } ?: uiState.opdQueue.first()
                            DoctorConsultationEmrScreen(
                                apt = apt,
                                onBack = { navController.popBackStack() },
                                onSaveConsultation = { rec, complete -> viewModel.saveConsultation(rec, if (complete) apt.appointmentId else null) },
                                onOpenPrescriptionBuilder = {
                                    activePatientIdForRx = apt.appointmentId
                                    navController.navigate(DoctorRoutes.E_PRESCRIPTION)
                                },
                                onOpenLabOrders = { navController.navigate(DoctorRoutes.LAB_ORDERS) },
                                onOpenHistory = {
                                    activePatientNameForHistory = apt.patientName
                                    navController.navigate(DoctorRoutes.PATIENT_HISTORY)
                                }
                            )
                        }
                    }
                    composable(DoctorRoutes.PATIENT_HISTORY) {
                        DoctorPatientHistoryScreen(
                            uiState = uiState,
                            initialPatientName = activePatientNameForHistory,
                            onBack = { navController.popBackStack() }
                        )
                    }
                    composable(DoctorRoutes.E_PRESCRIPTION) {
                        if (!cfg.doctorPrescriptionEnabled && !isSuper) {
                            FeatureLockedPlaceholder("E-Prescription Builder", onBack = { navController.popBackStack() })
                        } else {
                            DoctorEPrescriptionScreen(
                                uiState = uiState,
                                initialPatientId = activePatientIdForRx,
                                onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                                onSaveAndPreview = { rx ->
                                    viewModel.savePrescription(rx)
                                    navController.navigate(DoctorRoutes.rxPreview(rx.id))
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }
                    }
                    composable(DoctorRoutes.RX_PREVIEW) { e ->
                        val rxId = e.arguments?.getString("rxId") ?: ""
                        val rx = uiState.doctorPrescriptions.find { it.id == rxId } ?: uiState.doctorPrescriptions.first()
                        DoctorPrescriptionPreviewScreen(
                            rx = rx,
                            doctor = uiState.doctorProfile,
                            onBack = { navController.popBackStack() },
                            onAttachImage = { path -> viewModel.attachImageToDoctorPrescription(rx.id, path) },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    composable(DoctorRoutes.IPD_PATIENTS) {
                        if (!cfg.doctorIpdRoundsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("IPD Patients & Rounds", onBack = { navController.popBackStack() })
                        } else {
                            DoctorIpdPatientsScreen(
                                uiState = uiState,
                                onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                                onOpenPatient = { navController.navigate(DoctorRoutes.ipdDetails(it)) },
                                onAddProgressNote = { navController.navigate(DoctorRoutes.PROGRESS_NOTES) },
                                onStartRound = { navController.navigate(DoctorRoutes.DOCTOR_ROUNDS) },
                                onViewPlan = { navController.navigate(DoctorRoutes.treatmentPlan(it)) }
                            )
                        }
                    }
                    composable(DoctorRoutes.IPD_DETAILS) { e ->
                        val admId = e.arguments?.getString("admId") ?: ""
                        val ipd = uiState.ipdCases.find { it.admissionId == admId } ?: uiState.ipdCases.first()
                        DoctorIpdPatientDetailsScreen(
                            ipd = ipd,
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onOpenPlan = { navController.navigate(DoctorRoutes.treatmentPlan(ipd.admissionId)) },
                            onOpenVitals = { navController.navigate(DoctorRoutes.PATIENT_VITALS) },
                            onOpenDischarge = { navController.navigate(DoctorRoutes.DISCHARGE_SUMMARY) },
                            onOpenNurseInstructions = { navController.navigate(DoctorRoutes.NURSE_INSTRUCTIONS) }
                        )
                    }
                    composable(DoctorRoutes.TREATMENT_PLAN) { e ->
                        val admId = e.arguments?.getString("admId") ?: ""
                        val ipd = uiState.ipdCases.find { it.admissionId == admId } ?: uiState.ipdCases.first()
                        DoctorTreatmentPlanScreen(ipd = ipd, onBack = { navController.popBackStack() }) { dx, g, d, m ->
                            viewModel.updateTreatmentPlan(ipd.admissionId, dx, g, d, m)
                        }
                    }
                    composable(DoctorRoutes.PROGRESS_NOTES) {
                        if (!cfg.doctorIpdRoundsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Progress Notes", onBack = { navController.popBackStack() })
                        } else {
                            DoctorProgressNotesScreen(uiState = uiState, onBack = { navController.popBackStack() }, onAddNote = { viewModel.addProgressNote(it) })
                        }
                    }
                    composable(DoctorRoutes.DOCTOR_ROUNDS) {
                        if (!cfg.doctorIpdRoundsEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Doctor Rounds", onBack = { navController.popBackStack() })
                        } else {
                            DoctorRoundsScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onAddNote = { navController.navigate(DoctorRoutes.PROGRESS_NOTES) },
                                onUpdatePlan = { navController.navigate(DoctorRoutes.treatmentPlan(it)) },
                                onMarkCompleted = { viewModel.markRoundCompleted(it) }
                            )
                        }
                    }
                    composable(DoctorRoutes.LAB_ORDERS) {
                        if (!cfg.doctorLabOrdersEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Lab Test Orders", onBack = { navController.popBackStack() })
                        } else {
                            DoctorLabOrdersScreen(uiState = uiState, onBack = { navController.popBackStack() }, onSubmitOrder = { viewModel.submitLabOrder(it) })
                        }
                    }
                    composable(DoctorRoutes.LAB_REVIEW) {
                        if (!cfg.doctorLabOrdersEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Lab Reports Review", onBack = { navController.popBackStack() })
                        } else {
                            DoctorLabReportsReviewScreen(uiState = uiState, onBack = { navController.popBackStack() }, onReviewReport = { id, r -> viewModel.reviewLabReport(id, r) }, onToast = { viewModel.showToast(it) })
                        }
                    }
                    composable(DoctorRoutes.NURSE_INSTRUCTIONS) {
                        if (!cfg.doctorNurseOrdersEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Nurse Instructions", onBack = { navController.popBackStack() })
                        } else {
                            DoctorNurseInstructionsScreen(uiState = uiState, onBack = { navController.popBackStack() }, onSendInstruction = { viewModel.addNurseInstruction(it) })
                        }
                    }
                    composable(DoctorRoutes.PATIENT_VITALS) {
                        DoctorPatientVitalsScreen(uiState = uiState, onBack = { navController.popBackStack() })
                    }
                    composable(DoctorRoutes.DISCHARGE_SUMMARY) {
                        DoctorDischargeSummaryScreen(uiState = uiState, onBack = { navController.popBackStack() }, onGenerate = { viewModel.saveDischargeSummaryText(it) }, onToast = { viewModel.showToast(it) })
                    }
                    composable(DoctorRoutes.FOLLOW_UPS) {
                        DoctorFollowUpsScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateFollowUpDate = { aptId, date -> viewModel.updatePatientFollowUpDate(aptId, date) },
                            onOpenPrescriptionFor = { pat ->
                                activePatientIdForRx = pat.appointmentId
                                navController.navigate(DoctorRoutes.E_PRESCRIPTION) { launchSingleTop = true }
                            },
                            onOpenHistory = { patName ->
                                activePatientNameForHistory = patName
                                navController.navigate(DoctorRoutes.PATIENT_HISTORY) { launchSingleTop = true }
                            },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    composable(DoctorRoutes.SCHEDULE) {
                        if (!cfg.doctorScheduleLeaveEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Doctor Schedule", onBack = { navController.popBackStack() })
                        } else {
                            DoctorScheduleScreen(
                                uiState = uiState,
                                onBack = { navController.popBackStack() },
                                onToggleDay = { viewModel.toggleDoctorScheduleDay(it) },
                                onUpdateDayTiming = { day, window, slots ->
                                    viewModel.updateDoctorScheduleTiming(day, window, slots)
                                },
                                onToast = { viewModel.showToast(it) }
                            )
                        }
                    }
                    composable(DoctorRoutes.LEAVE) {
                        if (!cfg.doctorScheduleLeaveEnabled && !isSuper) {
                            FeatureLockedPlaceholder("Leave Management", onBack = { navController.popBackStack() })
                        } else {
                            DoctorLeaveManagementScreen(uiState = uiState, onBack = { navController.popBackStack() }) { t, s, e, r ->
                                viewModel.submitLeaveRequest(uiState.doctorProfile.fullName, "Doctor", t, s, e, r)
                            }
                        }
                    }
                    composable(DoctorRoutes.CONSULT_HISTORY) {
                        DoctorConsultationHistoryScreen(uiState = uiState, onBack = { navController.popBackStack() })
                    }
                    composable(DoctorRoutes.CHAT) {
                        HospitalChatScreen(
                            messages = uiState.chatMessages,
                            currentUid = uiState.signedInUserId,
                            senderDisplayName = uiState.doctorProfile.fullName,
                            senderRole = "DOCTOR",
                            isMainAdmin = uiState.isMainAdmin,
                            chatEnabled = cfg.liveChatEnabled,
                            initialChannel = ChatChannel.DOCTOR_NURSE,
                            onBack = { navController.popBackStack() },
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onSendMessage = { ch, text, pinned ->
                                viewModel.sendHospitalChatMessage(ch, uiState.doctorProfile.fullName, "DOCTOR", text, pinned)
                            },
                            onTogglePin = { id, p -> viewModel.togglePinChatMessage(id, p) },
                            onDeleteMessage = { id -> viewModel.deleteChatMessage(id) }
                        )
                    }
                    composable(DoctorRoutes.NOTIFICATIONS) {
                        Scaffold(topBar = {
                            MediCareTopBar("Doctor Notifications", onBack = { navController.popBackStack() }, actions = {
                                TextButton(onClick = { viewModel.markAllNotificationsRead() }) { Text("Mark All Read") }
                            })
                        }) { p ->
                            Column(modifier = Modifier.padding(p).verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                uiState.notifications.forEach { n ->
                                    MediCareCard(modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                            Text(n.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                            StatusPill(n.type.label, MediTealSoft, MediTealDark)
                                        }
                                        Text(n.message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }
                    }
                    composable(DoctorRoutes.PROFILE) {
                        DoctorProfileScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onEditProfile = { navController.navigate(DoctorRoutes.SETUP) },
                            onOpenSettings = { navController.navigate(DoctorRoutes.SETTINGS) },
                            onSwitchPortal = onSwitchPortal,
                            onLogout = {
                                viewModel.logoutDoctor()
                                navController.navigate(DoctorRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                            }
                        )
                    }
                    composable(DoctorRoutes.SETTINGS) {
                        SuiteSimpleSettingsScreen(
                            title = "Doctor Settings",
                            darkMode = uiState.darkMode,
                            onBack = { navController.popBackStack() },
                            onToggleDark = { viewModel.toggleDarkMode(it) },
                            onSwitchPortal = onSwitchPortal,
                            onLogout = {
                                viewModel.logoutDoctor()
                                navController.navigate(DoctorRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                            },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    }
                }
            }
        }

        val drawerBody: @Composable () -> Unit = {
            Column(
                modifier = Modifier.fillMaxHeight().verticalScroll(rememberScrollState()).statusBarsPadding().navigationBarsPadding().padding(12.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
                    Image(painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632), contentDescription = "Logo", contentScale = ContentScale.Crop, modifier = Modifier.size(38.dp).clip(RoundedCornerShape(10.dp)))
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("MediCare Doctor", style = MaterialTheme.typography.titleMedium, color = DocSapphireDeep, fontWeight = FontWeight.Bold)
                        Text("${uiState.doctorProfile.fullName} • EMR Pro", style = MaterialTheme.typography.labelSmall, color = DocEmeraldHero)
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
            PermanentNavigationDrawer(drawerContent = { PermanentDrawerSheet(modifier = Modifier.width(270.dp)) { drawerBody() } }, content = contentBlock)
        } else if (showChrome) {
            ModalNavigationDrawer(drawerState = drawerState, drawerContent = { ModalDrawerSheet(modifier = Modifier.width(290.dp)) { drawerBody() } }, content = contentBlock)
        } else {
            contentBlock()
        }
    }
    }
}
