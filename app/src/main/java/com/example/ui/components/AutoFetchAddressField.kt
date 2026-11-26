package com.example.ui.components

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import com.example.util.LocationAddressHelper
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun AutoFetchAddressField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String = "Address",
    enabledByAdmin: Boolean = true,
    modifier: Modifier = Modifier,
    minLines: Int = 2,
    tagPrefix: String = "address"
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isFetching by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isError by remember { mutableStateOf(false) }

    fun triggerFetch() {
        scope.launch {
            isFetching = true
            isError = false
            statusText = "Detecting live GPS coordinates..."
            val result = LocationAddressHelper.fetchCurrentAddress(context)
            result.onSuccess { fetched ->
                onValueChange(fetched.formattedAddress)
                val acc = fetched.accuracyMeters?.let { " • ±${it.toInt()}m" } ?: ""
                statusText = String.format(
                    Locale.US,
                    "GPS Locked: %.4f, %.4f%s",
                    fetched.latitude,
                    fetched.longitude,
                    acc
                )
                isError = false
            }.onFailure { err ->
                statusText = err.localizedMessage ?: "Unable to fetch GPS address."
                isError = true
            }
            isFetching = false
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grants ->
        val granted = grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
            grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) {
            triggerFetch()
        } else {
            statusText = "Location permission denied. You can type your address manually."
            isError = true
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MediTeal) },
            minLines = minLines,
            shape = RoundedCornerShape(14.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${tagPrefix}_input")
        )

        if (enabledByAdmin) {
            Spacer(modifier = Modifier.height(8.dp))
            FilledTonalButton(
                onClick = {
                    if (LocationAddressHelper.hasLocationPermission(context)) {
                        triggerFetch()
                    } else {
                        permissionLauncher.launch(
                            arrayOf(
                                Manifest.permission.ACCESS_COARSE_LOCATION,
                                Manifest.permission.ACCESS_FINE_LOCATION
                            )
                        )
                    }
                },
                enabled = !isFetching,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MediTealSoft,
                    contentColor = MediTealDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .testTag("${tagPrefix}_autofetch_gps_button")
            ) {
                if (isFetching) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = MediTeal
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Fetching Live GPS Address...", style = MaterialTheme.typography.labelLarge)
                } else {
                    Icon(
                        imageVector = Icons.Filled.MyLocation,
                        contentDescription = "Auto-fetch live GPS address",
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Auto-Fetch Live GPS Address",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        if (statusText != null) {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = statusText!!,
                style = MaterialTheme.typography.labelSmall,
                color = if (isError) MediDanger else MediSuccess,
                fontWeight = FontWeight.Medium
            )
        }
    }
}
