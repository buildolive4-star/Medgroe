package com.example.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.data.firebase.ChatChannel
import com.example.navigation.MediCareRoutes
import com.example.ui.components.FeatureLockedPlaceholder
import com.example.ui.components.GlowingAccentHairline
import com.example.ui.components.GlowingNavIcon
import com.example.ui.components.HospitalChatScreen
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCare3DNavTransitions
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.HmsSuiteViewModel
import com.example.viewmodel.MediCareUiState
import com.example.viewmodel.MediCareViewModel
import kotlinx.coroutines.launch

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private data class DrawerNavItem(
    val title: String,
    val route: String,
    val icon: ImageVector,
    val isEmergency: Boolean = false
)

@Composable
fun MediCareApp(
    viewModel: MediCareViewModel,
    uiState: MediCareUiState,
    suiteViewModel: HmsSuiteViewModel,
    suiteState: HmsSuiteUiState,
    onSwitchPortal: () -> Unit = {}
) {
    val cfg = suiteState.featureConfig
    val isSuper = suiteState.isMainAdmin
    val isLockedApk = suiteState.lockedPanel != "ALL"

    if (!cfg.patientPanelEnabled && !isSuper) {
        FeatureLockedPlaceholder(
            featureTitle = "Patient Portal",
            onBack = if (!isLockedApk) onSwitchPortal else null
        )
        return
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.toastEvents.collect { msg ->
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val primaryTabs = remember {
        listOf(
            BottomNavTab(MediCareRoutes.DASHBOARD, "Queue", Icons.Filled.Groups, Icons.Outlined.Groups),
            BottomNavTab(MediCareRoutes.MY_APPOINTMENTS, "Visits", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
            BottomNavTab(MediCareRoutes.MEDICAL_RECORDS, "Records", Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy),
            BottomNavTab(MediCareRoutes.LIVE_CHAT, "Chat", Icons.Filled.Forum, Icons.Outlined.Forum),
            BottomNavTab(MediCareRoutes.PATIENT_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val activeAppointmentId = uiState.nextUpcomingAppointment?.id
        ?: uiState.appointments.firstOrNull()?.id ?: "APT-2026-9041"

    // Live Admin-Controlled Sidebar Navigation
    val sidebarItems = remember(activeAppointmentId, cfg, isSuper) {
        buildList {
            add(DrawerNavItem("Dashboard", MediCareRoutes.DASHBOARD, Icons.Outlined.Dashboard))
            if (cfg.liveChatEnabled || isSuper) {
                add(DrawerNavItem("Live Hospital Chat", MediCareRoutes.LIVE_CHAT, Icons.Filled.Forum))
            }
            if (cfg.patientBookingEnabled || isSuper) {
                add(DrawerNavItem("Find Doctor", MediCareRoutes.DOCTOR_SEARCH, Icons.Outlined.PersonSearch))
                add(DrawerNavItem("Book Appointment", MediCareRoutes.appointmentBooking("doc_1"), Icons.Outlined.AddCircleOutline))
            }
            add(DrawerNavItem("My Appointments", MediCareRoutes.MY_APPOINTMENTS, Icons.Outlined.CalendarMonth))
            if (cfg.patientOpdQueueEnabled || isSuper) {
                add(DrawerNavItem("OPD Token & Queue", MediCareRoutes.opdToken(activeAppointmentId), Icons.Outlined.ConfirmationNumber))
            }
            if (cfg.patientRecordsEnabled || isSuper) {
                add(DrawerNavItem("Medical Records", MediCareRoutes.MEDICAL_RECORDS, Icons.Outlined.FolderShared))
            }
            if (cfg.patientIpdEnabled || isSuper) {
                add(DrawerNavItem("IPD Inpatient Care", MediCareRoutes.IPD_DASHBOARD, Icons.Outlined.LocalHospital))
            }
            if (cfg.patientBillingEnabled || isSuper) {
                add(DrawerNavItem("Billing & Payments", MediCareRoutes.IPD_BILLING, Icons.Outlined.ReceiptLong))
            }
            if (cfg.patientLabReportsEnabled || isSuper) {
                add(DrawerNavItem("Lab Reports", MediCareRoutes.LAB_REPORTS, Icons.Outlined.Biotech))
            }
            if (cfg.patientFamilyEnabled || isSuper) {
                add(DrawerNavItem("Family Members", MediCareRoutes.FAMILY_MEMBERS, Icons.Outlined.People))
                add(DrawerNavItem("Health Documents", MediCareRoutes.HEALTH_DOCUMENTS, Icons.Outlined.Description))
            }
            add(DrawerNavItem("Notifications", MediCareRoutes.NOTIFICATIONS, Icons.Outlined.Notifications))
            add(DrawerNavItem("Help & Support", MediCareRoutes.HELP_SUPPORT, Icons.Outlined.SupportAgent))
            add(DrawerNavItem("My Profile", MediCareRoutes.PATIENT_PROFILE, Icons.Outlined.AccountCircle))
            add(DrawerNavItem("Settings", MediCareRoutes.SETTINGS, Icons.Outlined.Settings))
            if (cfg.patientEmergencyEnabled || isSuper) {
                add(DrawerNavItem("Emergency Services", MediCareRoutes.EMERGENCY_SERVICES, Icons.Filled.Emergency, isEmergency = true))
            }
        }
    }

    val authRoutes = setOf(
        MediCareRoutes.LOGIN,
        MediCareRoutes.REGISTER,
        MediCareRoutes.OTP_VERIFICATION,
        MediCareRoutes.PROFILE_SETUP
    )
    val showNavigationChrome = currentRoute != null && currentRoute !in authRoutes
    val showBottomBar = currentRoute in primaryTabs.map { it.route }

    fun navigateToRoute(route: String) {
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isExpandedScreen = maxWidth >= 840.dp

        val mainContent: @Composable () -> Unit = {
            Scaffold(
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showBottomBar && !isExpandedScreen) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            GlowingAccentHairline(primaryColor = MediAqua, secondaryColor = MediTeal)
                            NavigationBar(
                                containerColor = MaterialTheme.colorScheme.surface,
                                tonalElevation = 6.dp
                            ) {
                                primaryTabs.forEach { tab ->
                                    val selected = currentRoute == tab.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateTopLevel(tab.route) },
                                        icon = {
                                            GlowingNavIcon(selected = selected, glowColor = MediAqua) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        },
                                        label = {
                                            Text(
                                                text = tab.label,
                                                style = MaterialTheme.typography.labelSmall,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = MediTeal,
                                            selectedTextColor = MediTeal,
                                            indicatorColor = MediTealSoft
                                        ),
                                        modifier = Modifier.testTag("bottom_nav_${tab.label.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                MediCareNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
                    suiteViewModel = suiteViewModel,
                    suiteState = suiteState,
                    onOpenDrawer = if (isExpandedScreen) null else ({ scope.launch { drawerState.open() } }),
                    onSwitchPortal = onSwitchPortal,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        if (showNavigationChrome && isExpandedScreen) {
            // Tablet / Desktop Left Sidebar Navigation (All 15 items + Emergency)
            PermanentNavigationDrawer(
                drawerContent = {
                    PermanentDrawerSheet(
                        modifier = Modifier.width(272.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MediCareSidebarContent(
                            uiState = uiState,
                            showSwitchPortal = !isLockedApk,
                            items = sidebarItems,
                            currentRoute = currentRoute,
                            onSelect = { route -> navigateToRoute(route) },
                            onSwitchPortal = onSwitchPortal
                        )
                    }
                },
                content = mainContent
            )
        } else if (showNavigationChrome) {
            // Mobile Drawer + Bottom Navigation Bar
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        modifier = Modifier.width(292.dp),
                        drawerContainerColor = MaterialTheme.colorScheme.surface
                    ) {
                        MediCareSidebarContent(
                            uiState = uiState,
                            showSwitchPortal = !isLockedApk,
                            items = sidebarItems,
                            currentRoute = currentRoute,
                            onSelect = { route ->
                                scope.launch { drawerState.close() }
                                navigateToRoute(route)
                            },
                            onSwitchPortal = {
                                scope.launch { drawerState.close() }
                                onSwitchPortal()
                            }
                        )
                    }
                },
                content = mainContent
            )
        } else {
            mainContent()
        }
    }
}

@Composable
private fun MediCareSidebarContent(
    uiState: MediCareUiState,
    showSwitchPortal: Boolean,
    items: List<DrawerNavItem>,
    currentRoute: String?,
    onSelect: (String) -> Unit,
    onSwitchPortal: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(vertical = 12.dp, horizontal = 12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_medicare_logo_1795682684632),
                contentDescription = "MediCare Logo",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("MediCare", style = MaterialTheme.typography.titleLarge, color = MediTeal, fontWeight = FontWeight.Bold)
                Text("Patient Portal", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        if (showSwitchPortal) {
            OutlinedButton(
                onClick = onSwitchPortal,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 4.dp)
                    .testTag("patient_sidebar_switch_portal_btn")
            ) {
                Icon(Icons.Outlined.SwapHoriz, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Switch Hospital Portal")
            }
        }
        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        items.forEach { item ->
            val selected = currentRoute == item.route || (item.route.contains("/") && currentRoute?.startsWith(item.route.substringBefore("/")) == true)
            NavigationDrawerItem(
                label = {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = when {
                            item.isEmergency -> MediDanger
                            selected -> MediTealDark
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                    )
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = null,
                        tint = when {
                            item.isEmergency -> MediDanger
                            selected -> MediTeal
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                },
                badge = {
                    if (item.route == MediCareRoutes.NOTIFICATIONS && uiState.unreadNotificationCount > 0) {
                        Badge(containerColor = MediDanger) { Text("${uiState.unreadNotificationCount}") }
                    }
                },
                selected = selected,
                onClick = { onSelect(item.route) },
                colors = NavigationDrawerItemDefaults.colors(
                    selectedContainerColor = MediTealSoft,
                    unselectedContainerColor = if (item.isEmergency) MediDangerBg.copy(alpha = 0.6f) else Color.Transparent
                ),
                modifier = Modifier.padding(vertical = 2.dp)
            )
        }
    }
}

@Composable
private fun MediCareNavHost(
    navController: NavHostController,
    viewModel: MediCareViewModel,
    uiState: MediCareUiState,
    suiteViewModel: HmsSuiteViewModel,
    suiteState: HmsSuiteUiState,
    onOpenDrawer: (() -> Unit)?,
    onSwitchPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cfg = suiteState.featureConfig
    val isSuper = suiteState.isMainAdmin
    val isLockedApk = suiteState.lockedPanel != "ALL"
    val startDestination = if (uiState.isLoggedIn) MediCareRoutes.DASHBOARD else MediCareRoutes.LOGIN
    var pendingDoctorSearchQuery by remember { mutableStateOf("") }

    MediCare3DAmbientShell(
        modifier = modifier.fillMaxSize(),
        primaryGlow = MediAqua,
        secondaryGlow = MediInfo
    ) {
        NavHost(
            navController = navController,
            startDestination = startDestination,
            enterTransition = { MediCare3DNavTransitions.enter },
            exitTransition = { MediCare3DNavTransitions.exit },
            popEnterTransition = { MediCare3DNavTransitions.popEnter },
            popExitTransition = { MediCare3DNavTransitions.popExit },
            modifier = Modifier.fillMaxSize()
        ) {
        // 1. Patient Login
        composable(MediCareRoutes.LOGIN) {
            PatientLoginScreen(
                uiState = uiState,
                onLogin = { id, pwd ->
                    viewModel.loginWithCredentials(id, pwd) {
                        navController.navigate(MediCareRoutes.DASHBOARD) {
                            popUpTo(MediCareRoutes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onDemoQuickLogin = {
                    viewModel.demoQuickLogin {
                        navController.navigate(MediCareRoutes.DASHBOARD) {
                            popUpTo(MediCareRoutes.LOGIN) { inclusive = true }
                        }
                    }
                },
                onNavigateRegister = { navController.navigate(MediCareRoutes.REGISTER) },
                onSwitchPortal = if (isLockedApk) null else onSwitchPortal
            )
        }

        // 2. Patient Registration
        composable(MediCareRoutes.REGISTER) {
            PatientRegisterScreen(
                onBack = { navController.popBackStack() },
                onContinueToOtp = { name, mobile, email ->
                    viewModel.startRegistration(name, mobile, email) {
                        navController.navigate(MediCareRoutes.OTP_VERIFICATION)
                    }
                }
            )
        }

        // 3. OTP Verification
        composable(MediCareRoutes.OTP_VERIFICATION) {
            OtpVerificationScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onVerifyOtp = { otp ->
                    viewModel.verifyOtp(otp) {
                        navController.navigate(MediCareRoutes.PROFILE_SETUP)
                    }
                },
                onResendOtp = { viewModel.showMessage("Demo OTP 123456 resent to your mobile") }
            )
        }

        // 4. Patient Profile Setup
        composable(MediCareRoutes.PROFILE_SETUP) {
            PatientProfileSetupScreen(
                gpsEnabled = cfg.gpsAutofetchEnabled || isSuper,
                onBack = { navController.popBackStack() },
                onCompleteSetup = { dob, gender, blood, addr, emName, emPhone ->
                    viewModel.completeProfileSetup(dob, gender, blood, addr, emName, emPhone) {
                        navController.navigate(MediCareRoutes.DASHBOARD) {
                            popUpTo(MediCareRoutes.LOGIN) { inclusive = true }
                        }
                    }
                }
            )
        }

        // 5. Patient Dashboard (Queue-First + Big Search + Last Visited + Auto-Location Nearby Doctors)
        composable(MediCareRoutes.DASHBOARD) {
            PatientDashboardScreen(
                uiState = uiState,
                featureConfig = cfg,
                noticeBanner = cfg.hospitalNoticeBanner,
                chatEnabled = cfg.liveChatEnabled || isSuper,
                gpsEnabled = cfg.gpsAutofetchEnabled || isSuper,
                showSwitchPortal = !isLockedApk,
                onSwitchPortal = onSwitchPortal,
                onOpenDrawer = onOpenDrawer,
                onOpenNotifications = { navController.navigate(MediCareRoutes.NOTIFICATIONS) },
                onOpenLiveChat = { navController.navigate(MediCareRoutes.LIVE_CHAT) },
                onOpenProfile = { navController.navigate(MediCareRoutes.PATIENT_PROFILE) },
                onBookDoctor = {
                    pendingDoctorSearchQuery = ""
                    navController.navigate(MediCareRoutes.DOCTOR_SEARCH)
                },
                onQuickBookDoctor = { docId ->
                    viewModel.recordDoctorVisit(docId)
                    navController.navigate(MediCareRoutes.appointmentBooking(docId))
                },
                onSearchDoctorsWithQuery = { q ->
                    pendingDoctorSearchQuery = q
                    navController.navigate(MediCareRoutes.DOCTOR_SEARCH)
                },
                onSelectDoctorFromSearch = { docId ->
                    viewModel.recordDoctorVisit(docId)
                    navController.navigate(MediCareRoutes.doctorDetails(docId))
                },
                onLocationDetecting = { viewModel.setLocationDetecting(it) },
                onLocationDetected = { viewModel.onLocationDetected(it) },
                onManualLocationSaved = { viewModel.saveManualArea(it) },
                onLocationDetectionFailed = { viewModel.onLocationDetectionFailed(it) },
                onOpenOpdToken = { aptId -> navController.navigate(MediCareRoutes.opdToken(aptId)) },
                onOpenOpdQueue = { aptId -> navController.navigate(MediCareRoutes.opdQueue(aptId)) },
                onRefreshOpdQueue = { aptId -> viewModel.refreshOpdQueue(aptId) },
                onModifyAppointmentTiming = { aptId, newDate, newSlot ->
                    viewModel.rescheduleAppointment(aptId, newDate, newSlot)
                },
                onOpenLabReports = { navController.navigate(MediCareRoutes.LAB_REPORTS) },
                onOpenIpdDashboard = { navController.navigate(MediCareRoutes.IPD_DASHBOARD) },
                onOpenAppointmentDetails = { aptId -> navController.navigate(MediCareRoutes.appointmentDetails(aptId)) },
                onOpenAllAppointments = { navController.navigate(MediCareRoutes.MY_APPOINTMENTS) },
                onOpenPrescription = { rxId -> navController.navigate(MediCareRoutes.prescriptionDetails(rxId)) },
                onOpenLabReportDetails = { labId -> navController.navigate(MediCareRoutes.labReportDetails(labId)) },
                onOpenMedicalRecords = { navController.navigate(MediCareRoutes.MEDICAL_RECORDS) },
                onOpenBilling = { navController.navigate(MediCareRoutes.IPD_BILLING) },
                onOpenEmergency = { navController.navigate(MediCareRoutes.EMERGENCY_SERVICES) },
                onPharmacyHint = {
                    val rxId = uiState.prescriptions.firstOrNull()?.id
                    if (rxId != null) {
                        viewModel.showMessage("Showing your latest e-Prescription for MediCare Pharmacy")
                        navController.navigate(MediCareRoutes.prescriptionDetails(rxId))
                    }
                },
                onActionFeedback = { viewModel.showMessage(it) }
            )
        }

        // 6. Doctor Search
        composable(MediCareRoutes.DOCTOR_SEARCH) {
            if (!cfg.patientBookingEnabled && !isSuper) {
                FeatureLockedPlaceholder("Doctor Booking", onBack = { navController.popBackStack() })
            } else {
                DoctorSearchScreen(
                    uiState = uiState,
                    initialQuery = pendingDoctorSearchQuery,
                    onBack = { navController.popBackStack() },
                    onDoctorClick = { id ->
                        viewModel.recordDoctorVisit(id)
                        navController.navigate(MediCareRoutes.doctorDetails(id))
                    },
                    onBookDoctor = { id ->
                        viewModel.recordDoctorVisit(id)
                        navController.navigate(MediCareRoutes.appointmentBooking(id))
                    }
                )
            }
        }

        // 7. Doctor Details
        composable(MediCareRoutes.DOCTOR_DETAILS) { entry ->
            val doctorId = entry.arguments?.getString("doctorId") ?: "doc_1"
            val doctor = uiState.doctors.find { it.id == doctorId } ?: uiState.doctors.first()
            DoctorDetailsScreen(
                doctor = doctor,
                onBack = { navController.popBackStack() },
                onBookAppointment = {
                    viewModel.recordDoctorVisit(doctor.id)
                    navController.navigate(MediCareRoutes.appointmentBooking(doctor.id))
                }
            )
        }

        // 8. Single-Page Instant Appointment Booking
        composable(MediCareRoutes.APPOINTMENT_BOOKING) { entry ->
            if (!cfg.patientBookingEnabled && !isSuper) {
                FeatureLockedPlaceholder("Appointment Booking", onBack = { navController.popBackStack() })
            } else {
                val doctorId = entry.arguments?.getString("doctorId") ?: "doc_1"
                AppointmentBookingScreen(
                    uiState = uiState,
                    initialDoctorId = doctorId,
                    onBack = { navController.popBackStack() },
                    onConfirmBooking = { doc, patientName, relation, type, date, slot, reason ->
                        viewModel.bookAppointment(doc, patientName, relation, type, date, slot, reason) { aptId ->
                            navController.navigate(MediCareRoutes.appointmentConfirmation(aptId)) {
                                popUpTo(MediCareRoutes.APPOINTMENT_BOOKING) { inclusive = true }
                            }
                        }
                    }
                )
            }
        }

        // 9. Appointment Confirmation
        composable(MediCareRoutes.APPOINTMENT_CONFIRMATION) { entry ->
            val aptId = entry.arguments?.getString("appointmentId") ?: ""
            val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
            AppointmentConfirmationScreen(
                appointment = apt,
                patientPhone = uiState.patientProfile.mobile,
                featureConfig = cfg,
                onActionFeedback = { viewModel.showMessage(it) },
                onViewOpdToken = { navController.navigate(MediCareRoutes.opdToken(apt.id)) },
                onGoToAppointments = {
                    navController.navigate(MediCareRoutes.MY_APPOINTMENTS) {
                        popUpTo(MediCareRoutes.DASHBOARD) { inclusive = false }
                    }
                },
                onGoDashboard = {
                    navController.navigate(MediCareRoutes.DASHBOARD) {
                        popUpTo(MediCareRoutes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // 10. My Appointments
        composable(MediCareRoutes.MY_APPOINTMENTS) {
            MyAppointmentsScreen(
                uiState = uiState,
                onOpenDrawer = onOpenDrawer,
                onBookNew = { navController.navigate(MediCareRoutes.DOCTOR_SEARCH) },
                onViewDetails = { id -> navController.navigate(MediCareRoutes.appointmentDetails(id)) },
                onOpenToken = { id -> navController.navigate(MediCareRoutes.opdToken(id)) },
                onReschedule = { id, date, slot -> viewModel.rescheduleAppointment(id, date, slot) },
                onCancel = { id -> viewModel.cancelAppointment(id) }
            )
        }

        // 11. Appointment Details
        composable(MediCareRoutes.APPOINTMENT_DETAILS) { entry ->
            val aptId = entry.arguments?.getString("appointmentId") ?: ""
            val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
            AppointmentDetailsScreen(
                appointment = apt,
                onBack = { navController.popBackStack() },
                onViewOpdToken = { navController.navigate(MediCareRoutes.opdToken(apt.id)) },
                onViewQueueStatus = { navController.navigate(MediCareRoutes.opdQueue(apt.id)) },
                onCancelAppointment = { viewModel.cancelAppointment(apt.id) }
            )
        }

        // 12. OPD Token
        composable(MediCareRoutes.OPD_TOKEN) { entry ->
            if (!cfg.patientOpdQueueEnabled && !isSuper) {
                FeatureLockedPlaceholder("OPD Token", onBack = { navController.popBackStack() })
            } else {
                val aptId = entry.arguments?.getString("appointmentId") ?: ""
                val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
                val matchedDoc = uiState.doctors.find { it.id == apt.doctorId }
                OpdTokenScreen(
                    appointment = apt,
                    patientId = uiState.patientProfile.patientId,
                    doctor = matchedDoc,
                    patientPhone = uiState.patientProfile.mobile,
                    featureConfig = cfg,
                    onBack = { navController.popBackStack() },
                    onViewQueueStatus = { navController.navigate(MediCareRoutes.opdQueue(apt.id)) },
                    onModifyTiming = { newDate, newSlot ->
                        viewModel.rescheduleAppointment(apt.id, newDate, newSlot)
                    },
                    onActionFeedback = { viewModel.showMessage(it) }
                )
            }
        }

        // 13. OPD Queue Status
        composable(MediCareRoutes.OPD_QUEUE) { entry ->
            if (!cfg.patientOpdQueueEnabled && !isSuper) {
                FeatureLockedPlaceholder("Live OPD Queue", onBack = { navController.popBackStack() })
            } else {
                val aptId = entry.arguments?.getString("appointmentId") ?: ""
                val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
                val matchedDoc = uiState.doctors.find { it.id == apt.doctorId }
                OpdQueueStatusScreen(
                    appointment = apt,
                    doctor = matchedDoc,
                    patientPhone = uiState.patientProfile.mobile,
                    featureConfig = cfg,
                    onActionFeedback = { viewModel.showMessage(it) },
                    onBack = { navController.popBackStack() },
                    onRefreshQueue = { viewModel.refreshOpdQueue(apt.id) },
                    onModifyTiming = { newDate, newSlot ->
                        viewModel.rescheduleAppointment(apt.id, newDate, newSlot)
                    }
                )
            }
        }

        // 14. Medical Records
        composable(MediCareRoutes.MEDICAL_RECORDS) {
            if (!cfg.patientRecordsEnabled && !isSuper) {
                FeatureLockedPlaceholder("Medical Records", onBack = { navController.popBackStack() })
            } else {
                MedicalRecordsScreen(
                    uiState = uiState,
                    onOpenDrawer = onOpenDrawer,
                    onViewPrescription = { id -> navController.navigate(MediCareRoutes.prescriptionDetails(id)) },
                    onViewLabReport = { id -> navController.navigate(MediCareRoutes.labReportDetails(id)) },
                    onUploadPrescriptionImage = { title, docName, notes, imagePath ->
                        viewModel.uploadPatientPrescriptionImage(title, docName, notes, imagePath)
                    },
                    onActionFeedback = { viewModel.showMessage(it) }
                )
            }
        }

        // 15. Prescription Details
        composable(MediCareRoutes.PRESCRIPTION_DETAILS) { entry ->
            val rxId = entry.arguments?.getString("prescriptionId") ?: ""
            val rx = uiState.prescriptions.find { it.id == rxId } ?: uiState.prescriptions.first()
            PrescriptionDetailsScreen(
                prescription = rx,
                onBack = { navController.popBackStack() },
                onAttachPrescriptionImage = { imagePath ->
                    viewModel.attachImageToPrescription(rx.id, imagePath)
                },
                onActionFeedback = { viewModel.showMessage(it) }
            )
        }

        // 16. Lab Reports
        composable(MediCareRoutes.LAB_REPORTS) {
            if (!cfg.patientLabReportsEnabled && !isSuper) {
                FeatureLockedPlaceholder("Lab Reports", onBack = { navController.popBackStack() })
            } else {
                LabReportsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onViewReport = { id -> navController.navigate(MediCareRoutes.labReportDetails(id)) }
                )
            }
        }

        // 17. Lab Report Details
        composable(MediCareRoutes.LAB_REPORT_DETAILS) { entry ->
            val reportId = entry.arguments?.getString("reportId") ?: ""
            val report = uiState.labReports.find { it.id == reportId } ?: uiState.labReports.first()
            LabReportDetailsScreen(
                report = report,
                patient = uiState.patientProfile,
                onBack = { navController.popBackStack() },
                onDownload = { viewModel.showMessage("Downloaded ${report.testName} (${report.id}.pdf) (Demo)") }
            )
        }

        // 18. IPD Dashboard
        composable(MediCareRoutes.IPD_DASHBOARD) {
            if (!cfg.patientIpdEnabled && !isSuper) {
                FeatureLockedPlaceholder("IPD Care", onBack = { navController.popBackStack() })
            } else {
                IpdDashboardScreen(
                    uiState = uiState,
                    onOpenDrawer = onOpenDrawer,
                    onOpenAdmissionDetails = { navController.navigate(MediCareRoutes.IPD_ADMISSION_DETAILS) },
                    onOpenRoomDetails = { navController.navigate(MediCareRoutes.ROOM_BED_DETAILS) },
                    onOpenTreatmentTimeline = { navController.navigate(MediCareRoutes.IPD_TREATMENT_TIMELINE) },
                    onOpenIpdBilling = { navController.navigate(MediCareRoutes.IPD_BILLING) },
                    onOpenDischargeSummary = { navController.navigate(MediCareRoutes.MEDICAL_RECORDS) }
                )
            }
        }

        // 19. IPD Admission Details
        composable(MediCareRoutes.IPD_ADMISSION_DETAILS) {
            IpdAdmissionDetailsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpenRoomDetails = { navController.navigate(MediCareRoutes.ROOM_BED_DETAILS) },
                onOpenTimeline = { navController.navigate(MediCareRoutes.IPD_TREATMENT_TIMELINE) }
            )
        }

        // 20. Room and Bed Details
        composable(MediCareRoutes.ROOM_BED_DETAILS) {
            RoomBedDetailsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onOpenBilling = { navController.navigate(MediCareRoutes.IPD_BILLING) }
            )
        }

        // 21. IPD Treatment Timeline
        composable(MediCareRoutes.IPD_TREATMENT_TIMELINE) {
            IpdTreatmentTimelineScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() }
            )
        }

        // 22. IPD Billing
        composable(MediCareRoutes.IPD_BILLING) {
            if (!cfg.patientBillingEnabled && !isSuper) {
                FeatureLockedPlaceholder("Billing & Payments", onBack = { navController.popBackStack() })
            } else {
                IpdBillingScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onViewInvoice = { id -> navController.navigate(MediCareRoutes.invoiceDetails(id)) },
                    onPayInvoice = { id -> navController.navigate(MediCareRoutes.paymentPage(id)) },
                    onOpenPaymentHistory = { navController.navigate(MediCareRoutes.PAYMENT_HISTORY) }
                )
            }
        }

        // 23. Invoice Details
        composable(MediCareRoutes.INVOICE_DETAILS) { entry ->
            val invoiceId = entry.arguments?.getString("invoiceId") ?: ""
            val inv = uiState.invoices.find { it.invoiceId == invoiceId } ?: uiState.invoices.first()
            InvoiceDetailsScreen(
                invoice = inv,
                patient = uiState.patientProfile,
                onBack = { navController.popBackStack() },
                onPayNow = { navController.navigate(MediCareRoutes.paymentPage(inv.invoiceId)) },
                onDownloadInvoice = { viewModel.showMessage("Saved ${inv.invoiceId}.pdf to Downloads (Demo)") }
            )
        }

        // 24. Payment Page
        composable(MediCareRoutes.PAYMENT_PAGE) { entry ->
            val invoiceId = entry.arguments?.getString("invoiceId") ?: ""
            val inv = uiState.invoices.find { it.invoiceId == invoiceId } ?: uiState.invoices.first()
            PaymentPageScreen(
                invoice = inv,
                isLoading = uiState.isLoading,
                onBack = { navController.popBackStack() },
                onPayNow = { amount, method ->
                    viewModel.processDemoPayment(inv.invoiceId, amount, method) { txnId ->
                        navController.navigate(MediCareRoutes.paymentSuccess(txnId)) {
                            popUpTo(MediCareRoutes.IPD_BILLING) { inclusive = false }
                        }
                    }
                }
            )
        }

        // 25. Payment Success
        composable(MediCareRoutes.PAYMENT_SUCCESS) { entry ->
            val txnId = entry.arguments?.getString("txnId") ?: ""
            val record = uiState.payments.find { it.transactionId == txnId } ?: uiState.payments.first()
            PaymentSuccessScreen(
                payment = record,
                onViewHistory = {
                    navController.navigate(MediCareRoutes.PAYMENT_HISTORY) {
                        popUpTo(MediCareRoutes.IPD_BILLING) { inclusive = false }
                    }
                },
                onBackToDashboard = {
                    navController.navigate(MediCareRoutes.DASHBOARD) {
                        popUpTo(MediCareRoutes.DASHBOARD) { inclusive = true }
                    }
                }
            )
        }

        // 26. Payment History
        composable(MediCareRoutes.PAYMENT_HISTORY) {
            PaymentHistoryScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onDownloadReceipt = { txnId -> viewModel.showMessage("Receipt $txnId downloaded (Demo)") }
            )
        }

        // 27. Notifications
        composable(MediCareRoutes.NOTIFICATIONS) {
            NotificationsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onMarkRead = { viewModel.markNotificationRead(it) },
                onMarkAllRead = { viewModel.markAllNotificationsRead() }
            )
        }

        // 28. Patient Profile
        composable(MediCareRoutes.PATIENT_PROFILE) {
            PatientProfileScreen(
                uiState = uiState,
                onOpenDrawer = onOpenDrawer,
                onEditProfile = { navController.navigate(MediCareRoutes.EDIT_PROFILE) },
                onOpenFamily = { navController.navigate(MediCareRoutes.FAMILY_MEMBERS) },
                onOpenDocuments = { navController.navigate(MediCareRoutes.HEALTH_DOCUMENTS) },
                onOpenBilling = { navController.navigate(MediCareRoutes.IPD_BILLING) },
                onOpenSupport = { navController.navigate(MediCareRoutes.HELP_SUPPORT) },
                onOpenSettings = { navController.navigate(MediCareRoutes.SETTINGS) },
                onLogout = {
                    viewModel.logout {
                        navController.navigate(MediCareRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // 29. Edit Profile
        composable(MediCareRoutes.EDIT_PROFILE) {
            EditProfileScreen(
                profile = uiState.patientProfile,
                gpsEnabled = cfg.gpsAutofetchEnabled || isSuper,
                onBack = { navController.popBackStack() },
                onSaveProfile = { viewModel.updateProfile(it) }
            )
        }

        // 30. Family Members
        composable(MediCareRoutes.FAMILY_MEMBERS) {
            if (!cfg.patientFamilyEnabled && !isSuper) {
                FeatureLockedPlaceholder("Family Members", onBack = { navController.popBackStack() })
            } else {
                FamilyMembersScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onAddMember = { navController.navigate(MediCareRoutes.addFamilyMember("new")) },
                    onEditMember = { id -> navController.navigate(MediCareRoutes.addFamilyMember(id)) },
                    onRemoveMember = { id -> viewModel.removeFamilyMember(id) },
                    onBookForFamily = { navController.navigate(MediCareRoutes.DOCTOR_SEARCH) }
                )
            }
        }

        // 31. Add / Edit Family Member
        composable(MediCareRoutes.ADD_FAMILY_MEMBER) { entry ->
            val memberId = entry.arguments?.getString("memberId") ?: "new"
            val existing = if (memberId == "new") null else uiState.familyMembers.find { it.id == memberId }
            AddEditFamilyMemberScreen(
                existingMember = existing,
                onBack = { navController.popBackStack() },
                onSave = { member, isEdit -> viewModel.saveFamilyMember(member, isEdit) }
            )
        }

        // 32. Health Documents
        composable(MediCareRoutes.HEALTH_DOCUMENTS) {
            if (!cfg.patientFamilyEnabled && !isSuper) {
                FeatureLockedPlaceholder("Health Documents", onBack = { navController.popBackStack() })
            } else {
                HealthDocumentsScreen(
                    uiState = uiState,
                    onBack = { navController.popBackStack() },
                    onAddDocument = { name, type, size, uri, note ->
                        viewModel.addHealthDocument(name, type, size, uri, note)
                    },
                    onDeleteDocument = { viewModel.deleteHealthDocument(it) },
                    onDownloadFeedback = { viewModel.showMessage(it) }
                )
            }
        }

        // 33. Help & Support
        composable(MediCareRoutes.HELP_SUPPORT) {
            HelpSupportScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onCreateTicket = { subj, cat, msg -> viewModel.createSupportTicket(subj, cat, msg) }
            )
        }

        // 34. Settings
        composable(MediCareRoutes.SETTINGS) {
            SettingsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onEditAccount = { navController.navigate(MediCareRoutes.EDIT_PROFILE) },
                onUpdateSettings = { viewModel.updateSettings(it) },
                onPasswordChangedFeedback = { viewModel.showMessage("Password updated in demo mode!") },
                onLogout = {
                    viewModel.logout {
                        navController.navigate(MediCareRoutes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                }
            )
        }

        // 35. Emergency Services (with Live GPS Auto-Fetch)
        composable(MediCareRoutes.EMERGENCY_SERVICES) {
            if (!cfg.patientEmergencyEnabled && !isSuper) {
                FeatureLockedPlaceholder("Emergency Services", onBack = { navController.popBackStack() })
            } else {
                EmergencyServicesScreen(
                    uiState = uiState,
                    gpsEnabled = cfg.gpsAutofetchEnabled || isSuper,
                    onBack = { navController.popBackStack() },
                    onRequestAmbulance = { viewModel.requestAmbulance(it) }
                )
            }
        }

        // 36. Live Multi-Panel Hospital Chat
        composable(MediCareRoutes.LIVE_CHAT) {
            val senderName = uiState.patientProfile.fullName.ifBlank { suiteState.signedInDisplayName.ifBlank { "Patient" } }
            HospitalChatScreen(
                messages = suiteState.chatMessages,
                currentUid = suiteState.signedInUserId,
                senderDisplayName = senderName,
                senderRole = "PATIENT",
                isMainAdmin = suiteState.isMainAdmin,
                chatEnabled = cfg.liveChatEnabled,
                initialChannel = ChatChannel.PATIENT_DOCTOR,
                onBack = { navController.popBackStack() },
                onOpenDrawer = onOpenDrawer,
                onSendMessage = { ch, text, pinned ->
                    suiteViewModel.sendHospitalChatMessage(ch, senderName, "PATIENT", text, pinned)
                },
                onTogglePin = { id, p -> suiteViewModel.togglePinChatMessage(id, p) },
                onDeleteMessage = { id -> suiteViewModel.deleteChatMessage(id) }
            )
        }
        }
    }
}
