package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.ActivePortal
import com.example.data.LocalStorageRepository
import com.example.data.firebase.MediCareFirestoreRepository
import com.example.data.firebase.authStateFlow
import com.example.data.firebase.signOutFromFirebase
import com.example.ui.MediCareApp
import com.example.ui.admin.AdminPanelHost
import com.example.ui.doctor.DoctorPanelHost
import com.example.ui.screens.FirebaseAuthGateScreen
import com.example.ui.screens.PortalHubScreen
import com.example.ui.staff.StaffPanelHost
import com.example.ui.theme.MediCareTheme
import com.example.viewmodel.HmsSuiteViewModel
import com.example.viewmodel.MediCareViewModel
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class MainActivity : ComponentActivity() {
    private val aliasLaunchPortal = MutableStateFlow<ActivePortal?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        aliasLaunchPortal.value = resolvePortalFromIntent(intent)
        enableEdgeToEdge()
        setContent {
            MediCareRootApp(aliasPortalFlow = aliasLaunchPortal)
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        aliasLaunchPortal.value = resolvePortalFromIntent(intent)
    }

    private fun resolvePortalFromIntent(launchIntent: Intent?): ActivePortal? {
        val className = launchIntent?.component?.className.orEmpty()
        return when {
            className.endsWith("PatientLauncherAlias") -> ActivePortal.PATIENT
            className.endsWith("DoctorLauncherAlias") -> ActivePortal.DOCTOR
            className.endsWith("StaffLauncherAlias") -> ActivePortal.STAFF
            className.endsWith("AdminLauncherAlias") -> ActivePortal.ADMIN
            else -> null
        }
    }
}

@Composable
private fun MediCareRootApp(aliasPortalFlow: StateFlow<ActivePortal?>) {
    val auth = remember { Firebase.auth }
    val authFlow = remember(auth) { auth.authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = auth.currentUser)
    val aliasPortal by aliasPortalFlow.collectAsStateWithLifecycle()

    val user = currentUser
    if (user == null) {
        MediCareTheme(darkTheme = false) {
            FirebaseAuthGateScreen(onAuthSuccess = {})
        }
    } else {
        val uid = user.uid
        val displayName = user.displayName?.takeIf { it.isNotBlank() }
            ?: user.phoneNumber?.takeIf { it.isNotBlank() }
            ?: "MediCare User"
        val email = user.email.orEmpty()

        // Key entire authenticated composition and ViewModels by UID so sign-out or account
        // switching disposes old Firestore listeners cleanly with zero cross-user leaks.
        key(uid) {
            AuthenticatedMediCareSuite(
                currentUserId = uid,
                userDisplayName = displayName,
                userEmail = email,
                aliasPortal = aliasPortal
            )
        }
    }
}

@Composable
private fun AuthenticatedMediCareSuite(
    currentUserId: String,
    userDisplayName: String,
    userEmail: String,
    aliasPortal: ActivePortal?
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val patientViewModel: MediCareViewModel = viewModel(
        key = "patient_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = MediCareFirestoreRepository.resolveFirestore(app)
                MediCareViewModel(
                    firestoreRepo = MediCareFirestoreRepository(db),
                    localRepo = LocalStorageRepository(app.applicationContext),
                    currentUserId = currentUserId,
                    signedInDisplayName = userDisplayName,
                    signedInEmail = userEmail
                )
            }
        }
    )

    val suiteViewModel: HmsSuiteViewModel = viewModel(
        key = "suite_$currentUserId",
        factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val db = MediCareFirestoreRepository.resolveFirestore(app)
                val prefs = app.getSharedPreferences("medicare_hms_suite_v1", Context.MODE_PRIVATE)
                HmsSuiteViewModel(
                    firestoreRepo = MediCareFirestoreRepository(db),
                    currentUserId = currentUserId,
                    signedInDisplayName = userDisplayName,
                    signedInEmail = userEmail,
                    lockedPanel = BuildConfig.LOCKED_PANEL,
                    initialDarkMode = prefs.getBoolean("dark_mode", false),
                    onPersistDarkModeLocal = { enabled ->
                        prefs.edit().putBoolean("dark_mode", enabled).apply()
                    }
                )
            }
        }
    )

    LaunchedEffect(aliasPortal) {
        if (BuildConfig.LOCKED_PANEL.equals("ALL", ignoreCase = true) && aliasPortal != null) {
            suiteViewModel.selectPortal(aliasPortal)
        }
    }

    val patientState by patientViewModel.uiState.collectAsStateWithLifecycle()
    val suiteState by suiteViewModel.uiState.collectAsStateWithLifecycle()
    val useDarkTheme = patientState.settings.darkMode || suiteState.darkMode

    LaunchedEffect(suiteState.adminDoctors) {
        patientViewModel.syncDoctorFeesFromReception(suiteState.adminDoctors)
    }

    MediCareTheme(darkTheme = useDarkTheme) {
        AnimatedContent(
            targetState = suiteState.activePortal,
            transitionSpec = {
                (fadeIn(tween(260, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.93f, animationSpec = tween(300, easing = FastOutSlowInEasing)))
                    .togetherWith(
                        fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                            scaleOut(targetScale = 1.04f, animationSpec = tween(220, easing = FastOutSlowInEasing))
                    )
            },
            label = "portal_3d_switch"
        ) { portal ->
            when (portal) {
                ActivePortal.HUB -> PortalHubScreen(
                    patientState = patientState,
                    suiteState = suiteState,
                    userDisplayName = userDisplayName,
                    userEmail = userEmail,
                    onSelectPortal = { selected -> suiteViewModel.selectPortal(selected) },
                    onSignOut = {
                        signOutFromFirebase(context = context, scope = scope)
                    }
                )
                ActivePortal.PATIENT -> MediCareApp(
                    viewModel = patientViewModel,
                    uiState = patientState,
                    suiteViewModel = suiteViewModel,
                    suiteState = suiteState,
                    onSwitchPortal = { suiteViewModel.selectPortal(ActivePortal.HUB) }
                )
                ActivePortal.DOCTOR -> DoctorPanelHost(
                    viewModel = suiteViewModel,
                    uiState = suiteState,
                    onSwitchPortal = { suiteViewModel.selectPortal(ActivePortal.HUB) }
                )
                ActivePortal.STAFF -> StaffPanelHost(
                    viewModel = suiteViewModel,
                    uiState = suiteState,
                    onSwitchPortal = { suiteViewModel.selectPortal(ActivePortal.HUB) }
                )
                ActivePortal.ADMIN -> AdminPanelHost(
                    viewModel = suiteViewModel,
                    uiState = suiteState,
                    onSwitchPortal = { suiteViewModel.selectPortal(ActivePortal.HUB) }
                )
            }
        }
    }
}
