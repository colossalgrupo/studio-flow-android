package com.colossalgrupo.studioflow.ui.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthResult
import com.colossalgrupo.studioflow.data.location.LocationService
import com.colossalgrupo.studioflow.data.location.UserPlace
import com.colossalgrupo.studioflow.data.remote.BookingApi
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDto
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.ui.booking.RemoteViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDateTime

class HomeViewModel(
    private val api: BookingApi,
    private val location: LocationService,
    private val authRepository: AuthRepository
) : RemoteViewModel() {

    val userName: String get() = authRepository.currentSession()?.nome.orEmpty()
    val userEmail: String get() = authRepository.currentSession()?.email.orEmpty()

    var origin by mutableStateOf(location.saved())
        private set
    /** Verdadeiro quando o cliente escolheu um endereço na busca. */
    var isAddressChosen by mutableStateOf(location.isChosen)
        private set
    var suggestions by mutableStateOf<List<UserPlace>>(emptyList())
        private set
    var places by mutableStateOf<List<PlaceDto>?>(null)
        private set
    var distances by mutableStateOf<Map<String, Float>>(emptyMap())
        private set
    var appointments by mutableStateOf<List<AppointmentDto>?>(null)
        private set

    private var searchJob: Job? = null
    private var measureJob: Job? = null

    fun load() {
        measure()
        request({ api.places() to api.appointments() }) { (found, mine) ->
            places = found
            appointments = mine
            measure()
        }
    }

    /** Procura endereços depois que o cliente para de digitar. */
    fun search(text: String) {
        searchJob?.cancel()
        suggestions = emptyList()
        if (text.trim().length < 3) return
        searchJob = viewModelScope.launch {
            delay(500)
            suggestions = location.search(text.trim())
        }
    }

    fun choose(address: UserPlace) {
        location.choose(address)
        search("")
        measure()
    }

    fun useMyLocation() {
        viewModelScope.launch {
            // Sem permissão ou sem sinal, fica o que já estava na tela.
            if (location.useDevicePosition() != null) measure()
        }
    }

    private fun measure() {
        measureJob?.cancel()
        measureJob = viewModelScope.launch {
            val from = location.current()
            isAddressChosen = location.isChosen
            if (from != origin) distances = emptyMap()
            origin = from
            if (from == null) return@launch
            val result = mutableMapOf<String, Float>()
            val (located, pending) = places.orEmpty().partition { it.latitude != null && it.longitude != null }
            located.forEach { result[it.id] = location.distanceMeters(from, it.latitude!!, it.longitude!!) }
            distances = result.toMap()
            for (place in pending) {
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

    var deleteError by mutableStateOf<String?>(null)
    var isDeleting by mutableStateOf(false)
        private set

    fun deleteAccount(onDone: () -> Unit) {
        if (isDeleting) return
        isDeleting = true
        viewModelScope.launch {
            val result = authRepository.deleteAccount()
            isDeleting = false
            if (result is AuthResult.Failure) deleteError = result.message else onDone()
        }
    }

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

    fun useDevice(onDone: () -> Unit) = resolve("Não achamos sua posição. Digite a rua, o bairro ou a cidade.", onDone) {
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
