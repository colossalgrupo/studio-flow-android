package com.colossalgrupo.studioflow.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

data class UserPlace(val label: String, val latitude: Double, val longitude: Double)

/**
 * Posição do cliente e distância até os endereços, tudo com os recursos do próprio
 * aparelho. O cadastro dos estabelecimentos não guarda coordenadas.
 */
class LocationService(private val context: Context) {

    private val preferences = context.getSharedPreferences("local", Context.MODE_PRIVATE)
    private val cache = ConcurrentHashMap<String, Pair<Double, Double>>()

    var onboardingSeen: Boolean
        get() = preferences.getBoolean("onboarding", false)
        set(value) = preferences.edit().putBoolean("onboarding", value).apply()

    fun saved(): UserPlace? {
        val label = preferences.getString("label", null) ?: return null
        val latitude = preferences.getString("lat", null)?.toDoubleOrNull() ?: return null
        val longitude = preferences.getString("lng", null)?.toDoubleOrNull() ?: return null
        return UserPlace(label, latitude, longitude)
    }

    private fun save(place: UserPlace) = preferences.edit()
        .putString("label", place.label)
        .putString("lat", place.latitude.toString())
        .putString("lng", place.longitude.toString())
        .apply()

    /** Última posição conhecida pelo aparelho; exige a permissão de localização aproximada. */
    @SuppressLint("MissingPermission")
    suspend fun useDevicePosition(): UserPlace? = withContext(Dispatchers.IO) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (granted != PackageManager.PERMISSION_GRANTED) return@withContext null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val position = manager.getProviders(true)
            .mapNotNull { manager.getLastKnownLocation(it) }
            .maxByOrNull { it.time } ?: return@withContext null
        @Suppress("DEPRECATION")
        val address = runCatching {
            Geocoder(context, Locale("pt", "BR")).getFromLocation(position.latitude, position.longitude, 1)
        }.getOrNull()?.firstOrNull()
        val label = listOfNotNull(address?.subLocality, address?.subAdminArea ?: address?.locality)
            .joinToString(", ").ifBlank { "Sua localização" }
        UserPlace(label, position.latitude, position.longitude).also(::save)
    }

    suspend fun useTypedAddress(text: String): UserPlace? {
        val position = locate(text) ?: return null
        return UserPlace(text.trim(), position.first, position.second).also(::save)
    }

    suspend fun distanceMeters(from: UserPlace, address: String): Float? {
        val to = locate(address) ?: return null
        val result = FloatArray(1)
        Location.distanceBetween(from.latitude, from.longitude, to.first, to.second, result)
        return result[0]
    }

    private suspend fun locate(text: String): Pair<Double, Double>? = withContext(Dispatchers.IO) {
        cache[text] ?: run {
            @Suppress("DEPRECATION")
            val found = runCatching { Geocoder(context, Locale("pt", "BR")).getFromLocationName(text, 1) }
                .getOrNull()?.firstOrNull()
            found?.let { (it.latitude to it.longitude).also { position -> cache[text] = position } }
        }
    }
}
