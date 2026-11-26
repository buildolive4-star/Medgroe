package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MediCareApp
import com.example.ui.theme.MediCareTheme
import com.example.viewmodel.MediCareViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MediCareViewModel = viewModel()
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()

            MediCareTheme(darkTheme = uiState.settings.darkMode) {
                MediCareApp(viewModel = viewModel, uiState = uiState)
            }
        }
    }
}
