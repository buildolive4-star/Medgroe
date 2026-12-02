package com.example.ui.admin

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
import com.example.data.firebase.MAIN_ADMIN_EMAIL
import com.example.ui.components.GlowingAccentHairline
import com.example.ui.components.GlowingNavIcon
import com.example.ui.components.HospitalChatScreen
import com.example.ui.components.MediCare3DAmbientShell
import com.example.ui.components.MediCare3DNavTransitions
import com.example.ui.components.MediCareCard
import com.example.ui.components.MediCareTopBar
import com.example.ui.components.StatusPill
import com.example.ui.staff.StaffAttendanceRosterScreen
import com.example.ui.staff.StaffWardBedManagementScreen
import com.example.ui.theme.*
import com.example.viewmodel.HmsSuiteUiState
import com.example.viewmodel.HmsSuiteViewModel
import kotlinx.coroutines.launch

object AdminRoutes {
    const val LOGIN = "adm_login"
    const val DASHBOARD = "adm_dashboard"
    const val FEATURE_CONTROL = "adm_feature_control"
    const val CO_ADMINS = "adm_co_admins"
    const val CHAT = "adm_chat"
    const val PATIENTS = "adm_patients"
    const val DOCTORS = "adm_doctors"
    const val NURSES = "adm_nurses"
    const val STAFF = "adm_staff"
    const val DEPARTMENTS = "adm_departments"
    const val OPD_MGMT = "adm_opd"
    const val IPD_MGMT = "adm_ipd"
    const val BEDS = "adm_beds"
    const val BILLING = "adm_billing"
    const val PHARMACY = "adm_pharmacy"
    const val LABORATORY = "adm_laboratory"
    const val INVENTORY = "adm_inventory"
    const val EMERGENCY = "adm_emergency"
    const val HR_ATTENDANCE = "adm_hr"
    const val PAYROLL = "adm_payroll"
    const val REPORTS = "adm_reports"
    const val NOTIFICATIONS = "adm_notifications"
    const val PERMISSIONS = "adm_permissions"
    const val AUDIT_LOGS = "adm_audit"
    const val SETTINGS = "adm_settings"
}

private data class AdminNavItem(val title: String, val route: String, val icon: ImageVector)

@Composable
fun AdminPanelHost(
    viewModel: HmsSuiteViewModel,
    uiState: HmsSuiteUiState,
    onSwitchPortal: () -> Unit
) {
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

    // If Main Admin suspends or removes a logged-in Co-Admin in real time, evict immediately!
    LaunchedEffect(uiState.adminLoggedIn, currentRoute) {
        if (!uiState.adminLoggedIn && currentRoute != null && currentRoute != AdminRoutes.LOGIN) {
            navController.navigate(AdminRoutes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val sidebarItems = remember {
        listOf(
            AdminNavItem("Dashboard", AdminRoutes.DASHBOARD, Icons.Outlined.Dashboard),
            AdminNavItem("Master Feature Control", AdminRoutes.FEATURE_CONTROL, Icons.Outlined.Tune),
            AdminNavItem("Co-Admin Manager", AdminRoutes.CO_ADMINS, Icons.Outlined.ManageAccounts),
            AdminNavItem("Live Hospital Chat", AdminRoutes.CHAT, Icons.Outlined.Forum),
            AdminNavItem("Patients", AdminRoutes.PATIENTS, Icons.Outlined.People),
            AdminNavItem("Doctors", AdminRoutes.DOCTORS, Icons.Outlined.MedicalServices),
            AdminNavItem("Nurses", AdminRoutes.NURSES, Icons.Outlined.HealthAndSafety),
            AdminNavItem("Staff Management", AdminRoutes.STAFF, Icons.Outlined.Badge),
            AdminNavItem("Departments", AdminRoutes.DEPARTMENTS, Icons.Outlined.Apartment),
            AdminNavItem("OPD & Appointments", AdminRoutes.OPD_MGMT, Icons.Outlined.CalendarMonth),
            AdminNavItem("IPD & Admissions", AdminRoutes.IPD_MGMT, Icons.Outlined.LocalHospital),
            AdminNavItem("Wards, Rooms & Beds", AdminRoutes.BEDS, Icons.Outlined.Bed),
            AdminNavItem("Billing & Payments", AdminRoutes.BILLING, Icons.Outlined.ReceiptLong),
            AdminNavItem("Pharmacy", AdminRoutes.PHARMACY, Icons.Outlined.LocalPharmacy),
            AdminNavItem("Laboratory", AdminRoutes.LABORATORY, Icons.Outlined.Biotech),
            AdminNavItem("Inventory", AdminRoutes.INVENTORY, Icons.Outlined.Inventory2),
            AdminNavItem("Emergency & Ambulance", AdminRoutes.EMERGENCY, Icons.Outlined.LocalShipping),
            AdminNavItem("HR & Attendance", AdminRoutes.HR_ATTENDANCE, Icons.Outlined.EventAvailable),
            AdminNavItem("Payroll & Expenses", AdminRoutes.PAYROLL, Icons.Outlined.AccountBalanceWallet),
            AdminNavItem("Reports & Analytics", AdminRoutes.REPORTS, Icons.Outlined.Assessment),
            AdminNavItem("Notifications", AdminRoutes.NOTIFICATIONS, Icons.Outlined.Notifications),
            AdminNavItem("User Permissions (RBAC)", AdminRoutes.PERMISSIONS, Icons.Outlined.AdminPanelSettings),
            AdminNavItem("Audit Logs", AdminRoutes.AUDIT_LOGS, Icons.Outlined.History),
            AdminNavItem("Hospital Settings", AdminRoutes.SETTINGS, Icons.Outlined.Settings)
        )
    }

    val bottomTabs = remember {
        listOf(
            Triple("Home", AdminRoutes.DASHBOARD, Icons.Filled.Dashboard),
            Triple("Patients", AdminRoutes.PATIENTS, Icons.Filled.People),
            Triple("OPD", AdminRoutes.OPD_MGMT, Icons.Filled.CalendarMonth),
            Triple("Billing", AdminRoutes.BILLING, Icons.Filled.ReceiptLong),
            Triple("Settings", AdminRoutes.SETTINGS, Icons.Filled.Settings)
        )
    }

    val showChrome = currentRoute != null && currentRoute != AdminRoutes.LOGIN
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
                            GlowingAccentHairline(primaryColor = AdminGold, secondaryColor = MediTeal)
                            NavigationBar(containerColor = MaterialTheme.colorScheme.surface, tonalElevation = 6.dp) {
                                bottomTabs.forEach { (label, route, icon) ->
                                    val isSelected = currentRoute == route
                                    NavigationBarItem(
                                        selected = isSelected,
                                        onClick = { navController.navigate(route) { launchSingleTop = true } },
                                        icon = {
                                            GlowingNavIcon(selected = isSelected, glowColor = AdminGold) {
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
                    primaryGlow = AdminGold,
                    secondaryGlow = DocIndigoAccent
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = if (uiState.adminLoggedIn) AdminRoutes.DASHBOARD else AdminRoutes.LOGIN,
                        enterTransition = { MediCare3DNavTransitions.enter },
                        exitTransition = { MediCare3DNavTransitions.exit },
                        popEnterTransition = { MediCare3DNavTransitions.popEnter },
                        popExitTransition = { MediCare3DNavTransitions.popExit },
                        modifier = Modifier.fillMaxSize()
                    ) {
                    composable(AdminRoutes.LOGIN) {
                        AdminCoAdminLoginScreen(
                            uiState = uiState,
                            showSwitchPortal = uiState.lockedPanel == "ALL",
                            onMainAdminEnter = {
                                viewModel.loginAdmin {
                                    navController.navigate(AdminRoutes.DASHBOARD) { popUpTo(AdminRoutes.LOGIN) { inclusive = true } }
                                }
                            },
                            onCoAdminLogin = { name, pwd, onErr ->
                                viewModel.loginAsCoAdmin(
                                    enteredName = name,
                                    enteredPassword = pwd,
                                    onSuccess = {
                                        navController.navigate(AdminRoutes.DASHBOARD) { popUpTo(AdminRoutes.LOGIN) { inclusive = true } }
                                    },
                                    onError = onErr
                                )
                            },
                            onSwitchPortal = onSwitchPortal
                        )
                    }
                    composable(AdminRoutes.DASHBOARD) {
                        AdminDashboardScreen(
                            uiState = uiState,
                            showSwitchPortal = uiState.lockedPanel == "ALL",
                            onSwitchPortal = onSwitchPortal,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onNavigate = { navController.navigate(it) { launchSingleTop = true } }
                        )
                    }
                    composable(AdminRoutes.FEATURE_CONTROL) {
                        AdminFeatureControlScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onSaveFeatureConfig = { viewModel.updateFeatureConfig(it) }
                        )
                    }
                    composable(AdminRoutes.CO_ADMINS) {
                        AdminCoAdminManagerScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onCreateCoAdmin = { n, p, r -> viewModel.createCoAdmin(n, p, r) },
                            onToggleSuspend = { id, susp, n -> viewModel.toggleSuspendCoAdmin(id, susp, n) },
                            onResetPassword = { id, pwd, n -> viewModel.resetCoAdminPassword(id, pwd, n) },
                            onDeleteCoAdmin = { id, n -> viewModel.deleteCoAdmin(id, n) }
                        )
                    }
                    composable(AdminRoutes.CHAT) {
                        val senderRole = if (uiState.isMainAdmin) "MAIN_ADMIN" else "CO_ADMIN"
                        val senderName = if (uiState.isMainAdmin) "Main Admin" else (uiState.activeCoAdminName ?: "Co-Admin")
                        HospitalChatScreen(
                            messages = uiState.chatMessages,
                            currentUid = uiState.signedInUserId,
                            senderDisplayName = senderName,
                            senderRole = senderRole,
                            isMainAdmin = uiState.isMainAdmin,
                            chatEnabled = uiState.featureConfig.liveChatEnabled,
                            initialChannel = ChatChannel.ADMIN_DESK,
                            hasParentBottomBar = false,
                            onBack = { navController.popBackStack() },
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onSendMessage = { ch, txt, pin ->
                                viewModel.sendHospitalChatMessage(ch, senderName, senderRole, txt, pin)
                            },
                            onTogglePin = { id, pin -> viewModel.togglePinChatMessage(id, pin) },
                            onDeleteMessage = { id -> viewModel.deleteChatMessage(id) }
                        )
                    }
                    composable(AdminRoutes.PATIENTS) {
                        AdminPatientsScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onAddPatient = { n, a, g, m, b, al -> viewModel.addAdminPatient(n, a, g, m, b, al) }
                        )
                    }
                    composable(AdminRoutes.DOCTORS) {
                        AdminDoctorsScreen(uiState = uiState, onBack = { navController.popBackStack() }) { n, q, s, d, f, t ->
                            viewModel.addAdminDoctor(n, q, s, d, f, t)
                        }
                    }
                    composable(AdminRoutes.NURSES) {
                        AdminStaffDirectoryScreen(uiState = uiState, title = "Nurse Management", nursesOnly = true, onBack = { navController.popBackStack() }) { n, ds, dp, w, sh, m ->
                            viewModel.addStaffMember(n, ds, dp, w, sh, m)
                        }
                    }
                    composable(AdminRoutes.STAFF) {
                        AdminStaffDirectoryScreen(uiState = uiState, title = "Hospital Staff Directory", nursesOnly = false, onBack = { navController.popBackStack() }) { n, ds, dp, w, sh, m ->
                            viewModel.addStaffMember(n, ds, dp, w, sh, m)
                        }
                    }
                    composable(AdminRoutes.DEPARTMENTS) {
                        AdminDepartmentsScreen(uiState = uiState, onBack = { navController.popBackStack() }) { n, h ->
                            viewModel.addDepartment(n, h)
                        }
                    }
                    composable(AdminRoutes.OPD_MGMT) {
                        AdminOpdAppointmentsScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onRegisterWalkIn = { p, d, dp, t -> viewModel.registerOpdWalkIn(p, d, dp, t) },
                            onUpdateStatus = { id, st -> viewModel.updateQueueStatus(id, st) }
                        )
                    }
                    composable(AdminRoutes.IPD_MGMT) {
                        AdminIpdAdmissionScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onAdmitPatient = { p, d, w, r, b, dx -> viewModel.admitNewIpdPatient(p, d, w, r, b, dx) },
                            onDischarge = { viewModel.dischargeIpdPatient(it) }
                        )
                    }
                    composable(AdminRoutes.BEDS) {
                        StaffWardBedManagementScreen(uiState = uiState, onBack = { navController.popBackStack() }, onUpdateBedStatus = { id, st -> viewModel.updateBedStatus(id, st) })
                    }
                    composable(AdminRoutes.BILLING) {
                        AdminBillingPaymentsScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onRecordPayment = { id, m -> viewModel.recordAdminPayment(id, m) },
                            onToast = { viewModel.showToast(it) }
                        )
                    }
                    composable(AdminRoutes.PHARMACY) {
                        AdminPharmacyScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateStock = { id, delta -> viewModel.updatePharmacyStock(id, delta) },
                            onAddMedicine = { n, b, m, q, p, e -> viewModel.addPharmacyMedicine(n, b, m, q, p, e) }
                        )
                    }
                    composable(AdminRoutes.LABORATORY) {
                        AdminLaboratoryScreen(uiState = uiState, onBack = { navController.popBackStack() }, onUpdateStatus = { id, st -> viewModel.updateLabOrderStatus(id, st) })
                    }
                    composable(AdminRoutes.INVENTORY) {
                        AdminInventoryScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onUpdateQty = { id, d -> viewModel.updateInventoryQty(id, d) },
                            onAddItem = { n, c, q, u, s -> viewModel.addInventoryItem(n, c, q, u, s) }
                        )
                    }
                    composable(AdminRoutes.EMERGENCY) {
                        AdminEmergencyAmbulanceScreen(uiState = uiState, onBack = { navController.popBackStack() }, onUpdateAmbulance = { id, st -> viewModel.updateAmbulanceStatus(id, st) })
                    }
                    composable(AdminRoutes.HR_ATTENDANCE) {
                        StaffAttendanceRosterScreen(uiState = uiState, onBack = { navController.popBackStack() }, onCheckInOut = { viewModel.staffCheckInOut(it) })
                    }
                    composable(AdminRoutes.PAYROLL) {
                        AdminPayrollExpensesScreen(
                            uiState = uiState,
                            onBack = { navController.popBackStack() },
                            onMarkPayrollPaid = { viewModel.markPayrollPaid(it) },
                            onAddExpense = { t, c, a, m, d -> viewModel.addHospitalExpense(t, c, a, m, d) }
                        )
                    }
                    composable(AdminRoutes.REPORTS) {
                        AdminReportsScreen(onBack = { navController.popBackStack() }, onToast = { viewModel.showToast(it) })
                    }
                    composable(AdminRoutes.NOTIFICATIONS) {
                        Scaffold(topBar = { MediCareTopBar("Admin Notifications", onBack = { navController.popBackStack() }) }) { p ->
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
                    composable(AdminRoutes.PERMISSIONS) {
                        AdminPermissionsScreen(uiState = uiState, onBack = { navController.popBackStack() }, onTogglePerm = { r, p -> viewModel.togglePermission(r, p) })
                    }
                    composable(AdminRoutes.AUDIT_LOGS) {
                        AdminAuditLogsScreen(uiState = uiState, onBack = { navController.popBackStack() })
                    }
                    composable(AdminRoutes.SETTINGS) {
                        AdminHospitalSettingsScreen(
                            uiState = uiState,
                            onOpenDrawer = if (isWide) null else ({ scope.launch { drawerState.open() } }),
                            onSaveConfig = { viewModel.updateHospitalConfig(it) },
                            onToggleDark = { viewModel.toggleDarkMode(it) },
                            onSwitchPortal = onSwitchPortal,
                            onLogout = {
                                viewModel.logoutAdmin()
                                navController.navigate(AdminRoutes.LOGIN) { popUpTo(0) { inclusive = true } }
                            }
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
                        Text(
                            text = if (uiState.isMainAdmin) "Main Super Admin" else (uiState.activeCoAdminName ?: "MediCare Admin"),
                            style = MaterialTheme.typography.titleMedium,
                            color = MediTeal,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (uiState.isMainAdmin) MAIN_ADMIN_EMAIL else "Co-Admin ERP Access",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
                if (uiState.lockedPanel == "ALL") {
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
            PermanentNavigationDrawer(drawerContent = { PermanentDrawerSheet(modifier = Modifier.width(276.dp)) { drawerBody() } }, content = contentBlock)
        } else if (showChrome) {
            ModalNavigationDrawer(drawerState = drawerState, drawerContent = { ModalDrawerSheet(modifier = Modifier.width(296.dp)) { drawerBody() } }, content = contentBlock)
        } else {
            contentBlock()
        }
    }
}
