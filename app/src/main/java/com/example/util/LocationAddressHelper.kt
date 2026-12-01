package com.example.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Address
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import kotlin.coroutines.resume

data class FetchedAddressResult(
    val formattedAddress: String,
    val latitude: Double,
    val longitude: Double,
    val accuracyMeters: Float? = null,
    val subLocality: String = "",
    val city: String = "",
    val postalCode: String = "",
    val isManualPin: Boolean = false
) {
    val shortLocalityLabel: String
        get() {
            val areaParts = listOf(subLocality, city)
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()
            val base = if (areaParts.isNotEmpty()) {
                areaParts.joinToString(", ")
            } else {
                formattedAddress.take(42)
            }
            return if (postalCode.isNotBlank() && !base.contains(postalCode)) {
                "$base • $postalCode"
            } else {
                base
            }
        }
}

private data class KnownPinArea(
    val area: String,
    val city: String,
    val state: String,
    val lat: Double,
    val lng: Double
)

object LocationAddressHelper {

    private val exactPinMap = mapOf(
        "560038" to KnownPinArea("Indiranagar", "Bengaluru", "Karnataka", 12.9784, 77.6408),
        "560034" to KnownPinArea("Koramangala", "Bengaluru", "Karnataka", 12.9352, 77.6245),
        "560102" to KnownPinArea("HSR Layout", "Bengaluru", "Karnataka", 12.9121, 77.6446),
        "560066" to KnownPinArea("Whitefield", "Bengaluru", "Karnataka", 12.9698, 77.7500),
        "560011" to KnownPinArea("Jayanagar", "Bengaluru", "Karnataka", 12.9308, 77.5838),
        "560001" to KnownPinArea("MG Road", "Bengaluru", "Karnataka", 12.9756, 77.6066),
        "560008" to KnownPinArea("Halasuru", "Bengaluru", "Karnataka", 12.9817, 77.6286),
        "560076" to KnownPinArea("Bannerghatta Road", "Bengaluru", "Karnataka", 12.8933, 77.5974),
        "411001" to KnownPinArea("Camp / MG Road", "Pune", "Maharashtra", 18.5196, 73.8787),
        "411038" to KnownPinArea("Kothrud", "Pune", "Maharashtra", 18.5074, 73.8077),
        "411014" to KnownPinArea("Viman Nagar", "Pune", "Maharashtra", 18.5679, 73.9143),
        "411057" to KnownPinArea("Hinjewadi", "Pune", "Maharashtra", 18.5913, 73.7389),
        "400001" to KnownPinArea("Fort / Colaba", "Mumbai", "Maharashtra", 18.9322, 72.8330),
        "400053" to KnownPinArea("Andheri West", "Mumbai", "Maharashtra", 19.1363, 72.8277),
        "400050" to KnownPinArea("Bandra West", "Mumbai", "Maharashtra", 19.0596, 72.8295),
        "110001" to KnownPinArea("Connaught Place", "New Delhi", "Delhi", 28.6315, 77.2167),
        "500033" to KnownPinArea("Jubilee Hills", "Hyderabad", "Telangana", 17.4326, 78.4071),
        "500081" to KnownPinArea("Madhapur / HITEC", "Hyderabad", "Telangana", 17.4483, 78.3915),
        "600001" to KnownPinArea("Parrys / George Town", "Chennai", "Tamil Nadu", 13.0900, 80.2870),
        "600020" to KnownPinArea("Adyar", "Chennai", "Tamil Nadu", 13.0012, 80.2565),
        "700001" to KnownPinArea("BBD Bagh", "Kolkata", "West Bengal", 22.5726, 88.3639),
        "380009" to KnownPinArea("Navrangpura", "Ahmedabad", "Gujarat", 23.0365, 72.5611),
        "422001" to KnownPinArea("Main Road / Panchavati", "Nashik", "Maharashtra", 20.0063, 73.7880),
        "440001" to KnownPinArea("Sitabuldi", "Nagpur", "Maharashtra", 21.1458, 79.0882),
        "302001" to KnownPinArea("MI Road", "Jaipur", "Rajasthan", 26.9124, 75.7873)
    )

    private val prefix3PinMap = mapOf(
        "560" to KnownPinArea("Bengaluru Metro", "Bengaluru", "Karnataka", 12.9716, 77.5946),
        "411" to KnownPinArea("Pune City", "Pune", "Maharashtra", 18.5204, 73.8567),
        "412" to KnownPinArea("Pune District", "Pune", "Maharashtra", 18.4575, 73.8677),
        "400" to KnownPinArea("Mumbai", "Mumbai", "Maharashtra", 19.0760, 72.8777),
        "401" to KnownPinArea("Thane / Palghar", "Mumbai MMR", "Maharashtra", 19.2183, 72.9781),
        "422" to KnownPinArea("Nashik", "Nashik", "Maharashtra", 19.9975, 73.7898),
        "440" to KnownPinArea("Nagpur", "Nagpur", "Maharashtra", 21.1458, 79.0882),
        "110" to KnownPinArea("New Delhi", "New Delhi", "Delhi", 28.6139, 77.2090),
        "122" to KnownPinArea("Gurugram", "Gurugram", "Haryana", 28.4595, 77.0266),
        "201" to KnownPinArea("Noida / Ghaziabad", "Noida", "Uttar Pradesh", 28.5355, 77.3910),
        "500" to KnownPinArea("Hyderabad", "Hyderabad", "Telangana", 17.3850, 78.4867),
        "600" to KnownPinArea("Chennai", "Chennai", "Tamil Nadu", 13.0827, 80.2707),
        "700" to KnownPinArea("Kolkata", "Kolkata", "West Bengal", 22.5726, 88.3639),
        "380" to KnownPinArea("Ahmedabad", "Ahmedabad", "Gujarat", 23.0225, 72.5714),
        "302" to KnownPinArea("Jaipur", "Jaipur", "Rajasthan", 26.9124, 75.7873),
        "452" to KnownPinArea("Indore", "Indore", "Madhya Pradesh", 22.7196, 75.8577),
        "226" to KnownPinArea("Lucknow", "Lucknow", "Uttar Pradesh", 26.8467, 80.9462),
        "160" to KnownPinArea("Chandigarh", "Chandigarh", "Chandigarh", 30.7333, 76.7794),
        "682" to KnownPinArea("Kochi", "Kochi", "Kerala", 9.9312, 76.2673),
        "403" to KnownPinArea("Panaji", "Goa", "Goa", 15.4909, 73.8278)
    )

    private val areaKeywordMap = mapOf(
        "indiranagar" to KnownPinArea("Indiranagar", "Bengaluru", "Karnataka", 12.9784, 77.6408),
        "koramangala" to KnownPinArea("Koramangala", "Bengaluru", "Karnataka", 12.9352, 77.6245),
        "hsr" to KnownPinArea("HSR Layout", "Bengaluru", "Karnataka", 12.9121, 77.6446),
        "whitefield" to KnownPinArea("Whitefield", "Bengaluru", "Karnataka", 12.9698, 77.7500),
        "jayanagar" to KnownPinArea("Jayanagar", "Bengaluru", "Karnataka", 12.9308, 77.5838),
        "mg road" to KnownPinArea("MG Road", "Bengaluru", "Karnataka", 12.9756, 77.6066),
        "bengaluru" to KnownPinArea("Indiranagar", "Bengaluru", "Karnataka", 12.9784, 77.6408),
        "bangalore" to KnownPinArea("Indiranagar", "Bengaluru", "Karnataka", 12.9784, 77.6408),
        "pune" to KnownPinArea("Pune Central", "Pune", "Maharashtra", 18.5204, 73.8567),
        "kothrud" to KnownPinArea("Kothrud", "Pune", "Maharashtra", 18.5074, 73.8077),
        "mumbai" to KnownPinArea("Andheri / Central", "Mumbai", "Maharashtra", 19.0760, 72.8777),
        "delhi" to KnownPinArea("Connaught Place", "New Delhi", "Delhi", 28.6139, 77.2090),
        "hyderabad" to KnownPinArea("Banjara / Jubilee Hills", "Hyderabad", "Telangana", 17.4326, 78.4071),
        "chennai" to KnownPinArea("Chennai Central", "Chennai", "Tamil Nadu", 13.0827, 80.2707),
        "nashik" to KnownPinArea("Nashik City", "Nashik", "Maharashtra", 19.9975, 73.7898)
    )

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
                return@withContext Result.failure(SecurityException("Allow Location permission or enter PIN code below."))
            }

            val location = getBestLocation(context)
                ?: return@withContext Result.failure(
                    IllegalStateException("GPS signal unavailable. Turn on Location or enter your 6-digit PIN / Area below.")
                )

            val address = withTimeoutOrNull(3000L) {
                reverseGeocode(context, location.latitude, location.longitude)
            }
            val formatted = formatAddress(address, location.latitude, location.longitude)
            val nearestKnown = nearestKnownAreaIfClose(location.latitude, location.longitude)
            Result.success(
                FetchedAddressResult(
                    formattedAddress = formatted,
                    latitude = location.latitude,
                    longitude = location.longitude,
                    accuracyMeters = if (location.hasAccuracy()) location.accuracy else null,
                    subLocality = (address?.subLocality ?: address?.thoroughfare ?: nearestKnown?.area).orEmpty(),
                    city = (address?.locality ?: address?.subAdminArea ?: nearestKnown?.city).orEmpty(),
                    postalCode = address?.postalCode.orEmpty(),
                    isManualPin = false
                )
            )
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun resolvePinOrArea(context: Context, rawInput: String): Result<FetchedAddressResult> = withContext(Dispatchers.IO) {
        val clean = rawInput.trim()
        if (clean.length < 2) {
            return@withContext Result.failure(IllegalArgumentException("Enter a 6-digit PIN code or area name"))
        }

        val pinMatch = Regex("\\b([1-8]\\d{5})\\b").find(clean)?.groupValues?.getOrNull(1)
        if (clean.all { it.isDigit() } && clean.length != 6) {
            return@withContext Result.failure(IllegalArgumentException("Please enter a valid 6-digit Indian PIN code"))
        }

        // 1. Check exact PIN / area dictionary first for crisp area names + reliable offline coordinates
        val exactOffline = pinMatch?.let { exactPinMap[it] }
        val keywordOffline = areaKeywordMap.entries.firstOrNull { (k, _) ->
            clean.contains(k, ignoreCase = true)
        }?.value
        val prefixOffline = pinMatch?.take(3)?.let { prefix3PinMap[it] }

        // 2. Try device Geocoder forward lookup (with safe timeout)
        val geocoded = withTimeoutOrNull(3500L) {
            forwardGeocode(context, if (pinMatch != null) "$pinMatch, India" else "$clean, India")
        }

        if (geocoded != null) {
            val subLoc = geocoded.subLocality
                ?: geocoded.thoroughfare
                ?: exactOffline?.area
                ?: keywordOffline?.area
                ?: if (pinMatch == null) clean else (prefixOffline?.area ?: "Area $pinMatch")
            val city = geocoded.locality
                ?: geocoded.subAdminArea
                ?: geocoded.adminArea
                ?: exactOffline?.city
                ?: keywordOffline?.city
                ?: prefixOffline?.city
                ?: ""
            val postal = geocoded.postalCode ?: pinMatch.orEmpty()
            val formatted = formatAddress(geocoded, geocoded.latitude, geocoded.longitude)
            return@withContext Result.success(
                FetchedAddressResult(
                    formattedAddress = formatted,
                    latitude = geocoded.latitude,
                    longitude = geocoded.longitude,
                    subLocality = subLoc,
                    city = city,
                    postalCode = postal,
                    isManualPin = true
                )
            )
        }

        // 3. Offline dictionary fallback (exact PIN -> keyword -> 3-digit PIN prefix -> 2-digit postal zone -> free-text area)
        val offlineMatch = exactOffline ?: keywordOffline ?: prefixOffline
        if (offlineMatch != null) {
            val pinSuffix = if (!pinMatch.isNullOrBlank()) " $pinMatch" else ""
            return@withContext Result.success(
                FetchedAddressResult(
                    formattedAddress = "${offlineMatch.area}, ${offlineMatch.city}, ${offlineMatch.state}$pinSuffix".trim(),
                    latitude = offlineMatch.lat,
                    longitude = offlineMatch.lng,
                    subLocality = offlineMatch.area,
                    city = offlineMatch.city,
                    postalCode = pinMatch.orEmpty(),
                    isManualPin = true
                )
            )
        }

        if (pinMatch != null) {
            val zoneCity = inferCityFromTwoDigitZone(pinMatch.take(2))
            val fallbackArea = KnownPinArea("PIN $pinMatch", zoneCity.first, zoneCity.second, 12.9716, 77.5946)
            return@withContext Result.success(
                FetchedAddressResult(
                    formattedAddress = "PIN $pinMatch, ${fallbackArea.city}, ${fallbackArea.state}",
                    latitude = fallbackArea.lat,
                    longitude = fallbackArea.lng,
                    subLocality = "Area $pinMatch",
                    city = fallbackArea.city,
                    postalCode = pinMatch,
                    isManualPin = true
                )
            )
        }

        // 4. Custom typed area name (e.g., user typed their neighborhood offline)
        val prettyArea = clean.split(" ").filter { it.isNotBlank() }.joinToString(" ") { part ->
            part.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(Locale.getDefault()) else ch.toString() }
        }
        Result.success(
            FetchedAddressResult(
                formattedAddress = prettyArea,
                latitude = 12.9716,
                longitude = 77.5946,
                subLocality = prettyArea,
                city = "",
                postalCode = "",
                isManualPin = true
            )
        )
    }

    private fun inferCityFromTwoDigitZone(prefix2: String): Pair<String, String> = when (prefix2) {
        "11" -> "New Delhi" to "Delhi"
        "12", "13" -> "Gurugram / Faridabad" to "Haryana"
        "14", "15", "16" -> "Chandigarh / Punjab" to "Punjab"
        "20", "22" -> "Noida / Lucknow" to "Uttar Pradesh"
        "30", "31", "34" -> "Jaipur" to "Rajasthan"
        "38", "39" -> "Ahmedabad / Surat" to "Gujarat"
        "40" -> "Mumbai" to "Maharashtra"
        "41", "42", "43", "44" -> "Pune / Maharashtra" to "Maharashtra"
        "45", "46" -> "Indore / Bhopal" to "Madhya Pradesh"
        "50" -> "Hyderabad" to "Telangana"
        "56", "57", "58" -> "Bengaluru / Karnataka" to "Karnataka"
        "60", "62", "64" -> "Chennai" to "Tamil Nadu"
        "67", "68", "69" -> "Kochi" to "Kerala"
        "70", "71" -> "Kolkata" to "West Bengal"
        "75" -> "Bhubaneswar" to "Odisha"
        "80", "81" -> "Patna" to "Bihar"
        else -> "India" to "PIN Region"
    }

    private fun nearestKnownAreaIfClose(lat: Double, lng: Double): KnownPinArea? {
        return exactPinMap.values
            .map { it to distanceKm(lat, lng, it.lat, it.lng) }
            .filter { it.second <= 15.0 }
            .minByOrNull { it.second }
            ?.first
    }

    @SuppressLint("MissingPermission")
    private suspend fun getBestLocation(context: Context): Location? {
        val fused = runCatching { LocationServices.getFusedLocationProviderClient(context) }.getOrNull()
        if (fused != null) {
            // 1A. High accuracy with short timeout
            val highFresh = withTimeoutOrNull(4000L) {
                runCatching {
                    val tokenSource = CancellationTokenSource()
                    fused.getCurrentLocation(Priority.PRIORITY_HIGH_ACCURACY, tokenSource.token).await()
                }.getOrNull()
            }
            if (highFresh != null) return highFresh

            // 1B. Balanced power accuracy with short timeout
            val balancedFresh = withTimeoutOrNull(3000L) {
                runCatching {
                    val tokenSource = CancellationTokenSource()
                    fused.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, tokenSource.token).await()
                }.getOrNull()
            }
            if (balancedFresh != null) return balancedFresh

            // 1C. Fused last known location
            val fusedLast = withTimeoutOrNull(1500L) {
                runCatching { fused.lastLocation.await() }.getOrNull()
            }
            if (fusedLast != null) return fusedLast
        }

        // 2. Android System LocationManager (Cached + single active update fallback)
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager ?: return null
        val providers = listOf(
            LocationManager.GPS_PROVIDER,
            LocationManager.NETWORK_PROVIDER,
            LocationManager.PASSIVE_PROVIDER
        )
        val cached = providers.mapNotNull { provider ->
            runCatching { lm.getLastKnownLocation(provider) }.getOrNull()
        }.minByOrNull { it.accuracy }
        if (cached != null) return cached

        val activeProvider = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.GPS_PROVIDER)
            .firstOrNull { provider -> runCatching { lm.isProviderEnabled(provider) }.getOrDefault(false) }
            ?: return null

        return withTimeoutOrNull(3500L) {
            suspendCancellableCoroutine { cont ->
                val listener = object : LocationListener {
                    override fun onLocationChanged(location: Location) {
                        runCatching { lm.removeUpdates(this) }
                        if (cont.isActive) cont.resume(location)
                    }
                    @Deprecated("Deprecated in Android API 29")
                    override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
                    override fun onProviderEnabled(provider: String) {}
                    override fun onProviderDisabled(provider: String) {}
                }
                try {
                    lm.requestLocationUpdates(activeProvider, 0L, 0f, listener, Looper.getMainLooper())
                    cont.invokeOnCancellation { runCatching { lm.removeUpdates(listener) } }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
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

    private suspend fun forwardGeocode(context: Context, query: String): Address? {
        if (!Geocoder.isPresent()) return null
        val geocoder = Geocoder(context, Locale.getDefault())
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            suspendCancellableCoroutine { cont ->
                try {
                    geocoder.getFromLocationName(query, 1) { addresses ->
                        if (cont.isActive) cont.resume(addresses.firstOrNull())
                    }
                } catch (_: Exception) {
                    if (cont.isActive) cont.resume(null)
                }
            }
        } else {
            @Suppress("DEPRECATION")
            runCatching { geocoder.getFromLocationName(query, 1)?.firstOrNull() }.getOrNull()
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
