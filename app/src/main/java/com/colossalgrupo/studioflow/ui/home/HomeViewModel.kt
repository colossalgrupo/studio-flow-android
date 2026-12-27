package com.colossalgrupo.studioflow.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.data.location.LocationService
import com.colossalgrupo.studioflow.data.remote.BookingApi
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDto
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.ui.booking.RemoteViewModel
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class HomeViewModel(
    private val api: BookingApi,
    private val location: LocationService,
    private val authRepository: AuthRepository
) : RemoteViewModel() {

    val userName: String get() = authRepository.currentSession()?.nome.orEmpty()
    val userEmail: String get() = authRepository.currentSession()?.email.orEmpty()

    var placeLabel by mutableStateOf(location.saved()?.label)
        private set
    var places by mutableStateOf<List<PlaceDto>?>(null)
        private set
    var distances by mutableStateOf<Map<String, Float>>(emptyMap())
        private set
    var appointments by mutableStateOf<List<AppointmentDto>?>(null)
        private set

    fun load() = request({ api.places() to api.appointments() }) { (found, mine) ->
        places = found
        appointments = mine
        placeLabel = location.saved()?.label
        measure(found)
    }

    private fun measure(found: List<PlaceDto>) {
        val from = location.saved() ?: return
        viewModelScope.launch {
            val result = mutableMapOf<String, Float>()
            for (place in found) {
                location.distanceMeters(from, place.endereco.full)?.let { result[place.id] = it }
                distances = result.toMap()
            }
        }
    }

    /** Próximos primeiro; cancelados e passados vão para o histórico. */
    fun upcoming(): List<AppointmentDto> = appointments.orEmpty().filter(::isUpcoming)

    fun past(): List<AppointmentDto> = appointments.orEmpty().filterNot(::isUpcoming).reversed()

    private fun isUpcoming(item: AppointmentDto) =
        item.status != "CANCELADO" && item.status != "CONCLUIDO" &&
            LocalDateTime.parse(item.dataHora).isAfter(LocalDateTime.now())

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            authRepository.logout()
            onDone()
        }
    }
}

class LocationViewModel(private val location: LocationService) : androidx.lifecycle.ViewModel() {
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set

    fun useDevice(onDone: () -> Unit) = resolve("Não achamos sua posição. Digite o bairro ou CEP.", onDone) {
        location.useDevicePosition()
    }

    fun useText(text: String, onDone: () -> Unit) = resolve("Não encontramos esse endereço.", onDone) {
        location.useTypedAddress(text)
    }

    private fun resolve(failure: String, onDone: () -> Unit, find: suspend () -> Any?) {
        if (isLoading) return
        isLoading = true
        error = null
        viewModelScope.launch {
            val found = find()
            isLoading = false
            if (found == null) error = failure else onDone()
        }
    }
}
