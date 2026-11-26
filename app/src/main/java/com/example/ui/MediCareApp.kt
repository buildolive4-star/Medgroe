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
import com.example.navigation.MediCareRoutes
import com.example.ui.screens.*
import com.example.ui.theme.*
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
    onSwitchPortal: () -> Unit = {}
) {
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
            BottomNavTab(MediCareRoutes.DASHBOARD, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab(MediCareRoutes.MY_APPOINTMENTS, "Appointments", Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth),
            BottomNavTab(MediCareRoutes.MEDICAL_RECORDS, "Records", Icons.Filled.FolderCopy, Icons.Outlined.FolderCopy),
            BottomNavTab(MediCareRoutes.IPD_DASHBOARD, "IPD", Icons.Filled.LocalHospital, Icons.Outlined.LocalHospital),
            BottomNavTab(MediCareRoutes.PATIENT_PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }

    val activeAppointmentId = uiState.nextUpcomingAppointment?.id
        ?: uiState.appointments.firstOrNull()?.id ?: "APT-2026-9041"

    // All 15 Desktop/Sidebar Navigation Items + Emergency Services
    val sidebarItems = remember(activeAppointmentId) {
        listOf(
            DrawerNavItem("Dashboard", MediCareRoutes.DASHBOARD, Icons.Outlined.Dashboard),
            DrawerNavItem("Find Doctor", MediCareRoutes.DOCTOR_SEARCH, Icons.Outlined.PersonSearch),
            DrawerNavItem("Book Appointment", MediCareRoutes.appointmentBooking("doc_1"), Icons.Outlined.AddCircleOutline),
            DrawerNavItem("My Appointments", MediCareRoutes.MY_APPOINTMENTS, Icons.Outlined.CalendarMonth),
            DrawerNavItem("OPD Token & Queue", MediCareRoutes.opdToken(activeAppointmentId), Icons.Outlined.ConfirmationNumber),
            DrawerNavItem("Medical Records", MediCareRoutes.MEDICAL_RECORDS, Icons.Outlined.FolderShared),
            DrawerNavItem("IPD Inpatient Care", MediCareRoutes.IPD_DASHBOARD, Icons.Outlined.LocalHospital),
            DrawerNavItem("Billing & Payments", MediCareRoutes.IPD_BILLING, Icons.Outlined.ReceiptLong),
            DrawerNavItem("Lab Reports", MediCareRoutes.LAB_REPORTS, Icons.Outlined.Biotech),
            DrawerNavItem("Family Members", MediCareRoutes.FAMILY_MEMBERS, Icons.Outlined.People),
            DrawerNavItem("Health Documents", MediCareRoutes.HEALTH_DOCUMENTS, Icons.Outlined.Description),
            DrawerNavItem("Notifications", MediCareRoutes.NOTIFICATIONS, Icons.Outlined.Notifications),
            DrawerNavItem("Help & Support", MediCareRoutes.HELP_SUPPORT, Icons.Outlined.SupportAgent),
            DrawerNavItem("My Profile", MediCareRoutes.PATIENT_PROFILE, Icons.Outlined.AccountCircle),
            DrawerNavItem("Settings", MediCareRoutes.SETTINGS, Icons.Outlined.Settings),
            DrawerNavItem("Emergency Services", MediCareRoutes.EMERGENCY_SERVICES, Icons.Filled.Emergency, isEmergency = true)
        )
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
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 4.dp
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = tab.label,
                                            style = MaterialTheme.typography.labelSmall,
                                            maxLines = 1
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
            ) { innerPadding ->
                MediCareNavHost(
                    navController = navController,
                    viewModel = viewModel,
                    uiState = uiState,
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
    onOpenDrawer: (() -> Unit)?,
    onSwitchPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    val startDestination = if (uiState.isLoggedIn) MediCareRoutes.DASHBOARD else MediCareRoutes.LOGIN

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier.fillMaxSize()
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
                onSwitchPortal = onSwitchPortal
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

        // 5. Patient Dashboard
        composable(MediCareRoutes.DASHBOARD) {
            PatientDashboardScreen(
                uiState = uiState,
                onOpenDrawer = onOpenDrawer,
                onOpenNotifications = { navController.navigate(MediCareRoutes.NOTIFICATIONS) },
                onOpenProfile = { navController.navigate(MediCareRoutes.PATIENT_PROFILE) },
                onBookDoctor = { navController.navigate(MediCareRoutes.DOCTOR_SEARCH) },
                onOpenOpdToken = { aptId -> navController.navigate(MediCareRoutes.opdToken(aptId)) },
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
                }
            )
        }

        // 6. Doctor Search
        composable(MediCareRoutes.DOCTOR_SEARCH) {
            DoctorSearchScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onDoctorClick = { id -> navController.navigate(MediCareRoutes.doctorDetails(id)) },
                onBookDoctor = { id -> navController.navigate(MediCareRoutes.appointmentBooking(id)) }
            )
        }

        // 7. Doctor Details
        composable(MediCareRoutes.DOCTOR_DETAILS) { entry ->
            val doctorId = entry.arguments?.getString("doctorId") ?: "doc_1"
            val doctor = uiState.doctors.find { it.id == doctorId } ?: uiState.doctors.first()
            DoctorDetailsScreen(
                doctor = doctor,
                onBack = { navController.popBackStack() },
                onBookAppointment = { navController.navigate(MediCareRoutes.appointmentBooking(doctor.id)) }
            )
        }

        // 8. Appointment Booking (7 Steps)
        composable(MediCareRoutes.APPOINTMENT_BOOKING) { entry ->
            val doctorId = entry.arguments?.getString("doctorId") ?: "doc_1"
            AppointmentBookingScreen(
                uiState = uiState,
                initialDoctorId = doctorId,
                onBack = { navController.popBackStack() },
                onConfirmBooking = { doc, patientName, relation, type, date, slot, reason ->
                    viewModel.bookAppointment(doc, patientName, relation, type, date, slot, reason) { aptId ->
                        navController.navigate(MediCareRoutes.appointmentConfirmation(aptId)) {
                            popUpTo(MediCareRoutes.DOCTOR_SEARCH) { inclusive = false }
                        }
                    }
                }
            )
        }

        // 9. Appointment Confirmation
        composable(MediCareRoutes.APPOINTMENT_CONFIRMATION) { entry ->
            val aptId = entry.arguments?.getString("appointmentId") ?: ""
            val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
            AppointmentConfirmationScreen(
                appointment = apt,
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
            val aptId = entry.arguments?.getString("appointmentId") ?: ""
            val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
            OpdTokenScreen(
                appointment = apt,
                patientId = uiState.patientProfile.patientId,
                onBack = { navController.popBackStack() },
                onViewQueueStatus = { navController.navigate(MediCareRoutes.opdQueue(apt.id)) },
                onActionFeedback = { viewModel.showMessage(it) }
            )
        }

        // 13. OPD Queue Status
        composable(MediCareRoutes.OPD_QUEUE) { entry ->
            val aptId = entry.arguments?.getString("appointmentId") ?: ""
            val apt = uiState.appointments.find { it.id == aptId } ?: uiState.appointments.first()
            OpdQueueStatusScreen(
                appointment = apt,
                onBack = { navController.popBackStack() },
                onRefreshQueue = { viewModel.refreshOpdQueue(apt.id) }
            )
        }

        // 14. Medical Records
        composable(MediCareRoutes.MEDICAL_RECORDS) {
            MedicalRecordsScreen(
                uiState = uiState,
                onOpenDrawer = onOpenDrawer,
                onViewPrescription = { id -> navController.navigate(MediCareRoutes.prescriptionDetails(id)) },
                onViewLabReport = { id -> navController.navigate(MediCareRoutes.labReportDetails(id)) },
                onActionFeedback = { viewModel.showMessage(it) }
            )
        }

        // 15. Prescription Details
        composable(MediCareRoutes.PRESCRIPTION_DETAILS) { entry ->
            val rxId = entry.arguments?.getString("prescriptionId") ?: ""
            val rx = uiState.prescriptions.find { it.id == rxId } ?: uiState.prescriptions.first()
            PrescriptionDetailsScreen(
                prescription = rx,
                onBack = { navController.popBackStack() },
                onActionFeedback = { viewModel.showMessage(it) }
            )
        }

        // 16. Lab Reports
        composable(MediCareRoutes.LAB_REPORTS) {
            LabReportsScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onViewReport = { id -> navController.navigate(MediCareRoutes.labReportDetails(id)) }
            )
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
            IpdBillingScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onViewInvoice = { id -> navController.navigate(MediCareRoutes.invoiceDetails(id)) },
                onPayInvoice = { id -> navController.navigate(MediCareRoutes.paymentPage(id)) },
                onOpenPaymentHistory = { navController.navigate(MediCareRoutes.PAYMENT_HISTORY) }
            )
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
                onBack = { navController.popBackStack() },
                onSaveProfile = { viewModel.updateProfile(it) }
            )
        }

        // 30. Family Members
        composable(MediCareRoutes.FAMILY_MEMBERS) {
            FamilyMembersScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onAddMember = { navController.navigate(MediCareRoutes.addFamilyMember("new")) },
                onEditMember = { id -> navController.navigate(MediCareRoutes.addFamilyMember(id)) },
                onRemoveMember = { id -> viewModel.removeFamilyMember(id) },
                onBookForFamily = { navController.navigate(MediCareRoutes.DOCTOR_SEARCH) }
            )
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

        // 35. Emergency Services
        composable(MediCareRoutes.EMERGENCY_SERVICES) {
            EmergencyServicesScreen(
                uiState = uiState,
                onBack = { navController.popBackStack() },
                onRequestAmbulance = { viewModel.requestAmbulance(it) }
            )
        }
    }
}
