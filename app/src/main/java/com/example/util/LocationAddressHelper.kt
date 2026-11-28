package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume

data class FetchedAddressResult(
    val formattedAddress: String,
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float? = null,
    val subLocality: String = "",
    val city: String = "",
    val postalCode: String = ""
) {
    val shortLocalityLabel: String
        get() {
            val parts = listOf(subLocality, city).map { it.trim() }.filter { it.isNotEmpty() }.distinct()
            return if (parts.isNotEmpty()) parts.joinToString(", ") else formattedAddress.take(42)
        }
}

object LocationAddressHelper {

    fun distanceKm(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadiusKm = 6371.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = kotlin.math.sin(dLat / 2) * kotlin.math.sin(dLat / 2) +
            kotlin.math.cos(Math.toRadians(lat1)) * kotlin.math.cos(Math.toRadians(lat2)) *
            kotlin.math.sin(dLon / 2) * kotlin.math.sin(dLon / 2)
        val c = 2 * kotlin.math.atan2(kotlin.math.sqrt(a), kotlin.math.sqrt(1 - a))
        return earthRadiusKm * c
    }

    fun hasLocationPermission(context: Context): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    @SuppressLint("MissingPermission")
    suspend fun fetchCurrentAddress(context: Context): Result<FetchedAddressResult> = withContext(Dispatchers.IO) {
        try {
            if (!hasLocationPermission(context)) {
                return@withContext Result.failure(SecurityException("Location permission not granted."))
            }

            val location = getBestLocation(context)
                ?: return@withContext Result.failure(
                    IllegalStateException("Unable to detect GPS location. Please turn on device Location / GPS and try again.")
                )

            val address = reverseGeocode(context, location.latitude, location.longitude)
            val formatted = formatAddress(address, location.latitude, location.longitude)
            Result.success(
                FetchedAddressResult(
                    formattedAddress = formatted,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                    subLocality = address?.subLocality ?: address?.thoroughfare ?: "",
                    city = address?.locality ?: address?.subAdminArea ?: "",
                    postalCode = address?.postalCode ?: ""
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun getBestLocation(context: Context): Location? {
        // 1. Try Google Play Services FusedLocationProviderClient (fastest & most accurate)
        try {
            val fused = LocationServices.getFusedLocationProviderClient(context)
            val tokenSource = CancellationTokenSource()
            val fresh = fused.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                tokenSource.token
            ).await()
            if (fresh != null) return fresh

            val last = fused.lastLocation.await()
            if (last != null) return last
        } catch (_: Exception) {
            // Fall through to system LocationManager
        }

        // 2. Fallback to Android System LocationManager (GPS + Network + Passive)
        return try {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            providers.mapNotNull { provider ->
                runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
            }.minByOrNull { it.accuracy }
        } catch (_: Exception) {
            null
        }
    }

    private suspend fun reverseGeocode(context: Context, lat: Double, lng: Double): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocation(lat, lng, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocation(lat, lng, 1)?.firstOrNull() }.getOrNull()
        }
    }

    private fun formatAddress(address: Address?, lat: Double, lng: Double): String {
        if (address == null) {
            return String.format(Locale.US, "GPS Location (%.5f, %.5f)", lat, lng)
        }
        val line = address.getAddressLine(0)
        if (!line.isNullOrBlank()) return line.trim()

        val parts = listOfNotNull(
            address.featureName,
            address.thoroughfare,
            address.subLocality,
            address.locality,
            address.adminArea,
            address.postalCode,
            address.countryName
        ).map { it.trim() }.filter { it.isNotEmpty() }.distinct()

        return if (parts.isNotEmpty()) {
            parts.joinToString(", ")
        } else {
            String.format(Locale.US, "GPS Location (%.5f, %.5f)", lat, lng)
        }
    }
}
