package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.ActivePortal
import com.example.ui.MediCareApp
import com.example.ui.admin.AdminPanelHost
import com.example.ui.doctor.DoctorPanelHost
import com.example.ui.screens.PortalHubScreen
import com.example.ui.staff.StaffPanelHost
import com.example.ui.theme.MediCareTheme
import com.example.viewmodel.HmsSuiteViewModel
import com.example.viewmodel.MediCareViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val patientViewModel: MediCareViewModel = viewModel()
            val suiteViewModel: HmsSuiteViewModel = viewModel()
            val patientState by patientViewModel.uiState.collectAsStateWithLifecycle()
            val suiteState by suiteViewModel.uiState.collectAsStateWithLifecycle()

            val useDarkTheme = patientState.settings.darkMode || suiteState.darkMode

            MediCareTheme(darkTheme = useDarkTheme) {
                when (suiteState.activePortal) {
                    ActivePortal.HUB -> PortalHubScreen(
                        patientState = patientState,
                        suiteState = suiteState,
                        onSelectPortal = { portal -> suiteViewModel.selectPortal(portal) }
                    )
                    ActivePortal.PATIENT -> MediCareApp(
                        viewModel = patientViewModel,
                        uiState = patientState,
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
}
