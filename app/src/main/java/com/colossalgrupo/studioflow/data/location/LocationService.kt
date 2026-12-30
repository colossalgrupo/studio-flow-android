package com.colossalgrupo.studioflow.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.colossalgrupo.studioflow.data.remote.CepApi
import com.colossalgrupo.studioflow.data.remote.CepDto
import com.colossalgrupo.studioflow.data.remote.address
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.coroutines.resume

data class UserPlace(val label: String, val latitude: Double, val longitude: Double)

/**
 * Posição do cliente, busca de endereços e distâncias, com os recursos do próprio
 * aparelho. A posição do cliente não é enviada ao servidor do Studio Schedulle.
 */
class LocationService(private val context: Context, private val cepApi: CepApi) {

    private companion object {
        const val FRESH_TIMEOUT_MS = 8_000L
    }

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

    /** Endereço escolhido pelo cliente; vale só enquanto o app estiver aberto. */
    private var chosen: UserPlace? = null
    val isChosen: Boolean get() = chosen != null

    /** O endereço escolhido; sem ele, onde o aparelho está agora; sem permissão, o último salvo. */
    suspend fun current(): UserPlace? = chosen ?: devicePosition() ?: saved()

    suspend fun useDevicePosition(): UserPlace? {
        chosen = null
        return devicePosition()
    }

    fun choose(place: UserPlace) {
        chosen = place
        save(place)
    }

    suspend fun useTypedAddress(text: String): UserPlace? {
        val cep = cepApi.address(text)
        val label = cep?.area ?: text.trim()
        return geocode(text, cep).firstOrNull()?.copy(label = label)?.also(::choose)
    }

    /** Endereços que combinam com o texto (rua, bairro, cidade ou CEP). */
    suspend fun search(text: String): List<UserPlace> = geocode(text, cepApi.address(text))

    /** O aparelho acha melhor a rua do que o número do CEP, então procura pelo endereço dele. */
    private suspend fun geocode(text: String, cep: CepDto?): List<UserPlace> = withContext(Dispatchers.IO) {
        @Suppress("DEPRECATION")
        fun find(query: String) =
            runCatching { Geocoder(context, Locale("pt", "BR")).getFromLocationName(query, 5) }.getOrNull().orEmpty()
        val found = cep?.let { find(it.line) }.orEmpty().ifEmpty { find(text) }
        found
            .filter { it.hasLatitude() && it.hasLongitude() }
            .map { UserPlace(it.getAddressLine(0) ?: text.trim(), it.latitude, it.longitude) }
            .distinctBy { it.label }
    }

    /** Exige a permissão de localização aproximada; sem ela, devolve null. */
    @SuppressLint("MissingPermission")
    private suspend fun devicePosition(): UserPlace? = withContext(Dispatchers.IO) {
        val granted = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (granted != PackageManager.PERMISSION_GRANTED) return@withContext null
        val manager = context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val position = freshPosition(manager) ?: lastPosition(manager) ?: return@withContext null
        @Suppress("DEPRECATION")
        val address = runCatching {
            Geocoder(context, Locale("pt", "BR")).getFromLocation(position.latitude, position.longitude, 1)
        }.getOrNull()?.firstOrNull()
        val label = listOfNotNull(address?.subLocality, address?.subAdminArea ?: address?.locality)
            .joinToString(", ").ifBlank { "Sua localização" }
        UserPlace(label, position.latitude, position.longitude).also(::save)
    }

    /** Pede a posição atual: a última conhecida pode ser de outra cidade. */
    @SuppressLint("MissingPermission")
    private suspend fun freshPosition(manager: LocationManager): Location? = withTimeoutOrNull(FRESH_TIMEOUT_MS) {
        val provider = manager.getProviders(true).let { enabled ->
            listOf("fused", LocationManager.NETWORK_PROVIDER).firstOrNull { it in enabled }
        } ?: return@withTimeoutOrNull null
        suspendCancellableCoroutine { continuation ->
            val cancel = CancellationSignal()
            continuation.invokeOnCancellation { cancel.cancel() }
            runCatching {
                LocationManagerCompat.getCurrentLocation(manager, provider, cancel, context.mainExecutor) {
                    continuation.resume(it)
                }
            }.onFailure { continuation.resume(null) }
        }
    }

    @SuppressLint("MissingPermission")
    private fun lastPosition(manager: LocationManager): Location? = manager.getProviders(true)
        .mapNotNull { runCatching { manager.getLastKnownLocation(it) }.getOrNull() }
        .maxByOrNull { it.time }

    fun distanceMeters(from: UserPlace, latitude: Double, longitude: Double): Float {
        val result = FloatArray(1)
        Location.distanceBetween(from.latitude, from.longitude, latitude, longitude, result)
        return result[0]
    }

    /** Para os locais que o servidor ainda não conseguiu localizar. */
    suspend fun distanceMeters(from: UserPlace, address: String): Float? {
        val to = locate(address) ?: return null
        return distanceMeters(from, to.first, to.second)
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
