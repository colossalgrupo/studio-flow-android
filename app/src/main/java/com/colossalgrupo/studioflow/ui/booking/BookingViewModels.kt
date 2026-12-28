package com.colossalgrupo.studioflow.ui.booking

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.data.remote.BookingApi
import com.colossalgrupo.studioflow.data.remote.apiCall
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.NewAppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.PayDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDetailDto
import com.colossalgrupo.studioflow.data.remote.dto.RescheduleDto
import com.colossalgrupo.studioflow.data.remote.dto.SlotDto
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.LocalDate

/** Base das telas: uma chamada em andamento por vez e a mensagem do último erro. */
abstract class RemoteViewModel : ViewModel() {
    var isLoading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        protected set

    protected fun <T> request(call: suspend () -> T, onSuccess: (T) -> Unit) {
        if (isLoading) return
        isLoading = true
        error = null
        viewModelScope.launch {
            val result = apiCall(call)
            isLoading = false
            result.onSuccess(onSuccess).onFailure { error = it.message }
        }
    }
}

class PlaceViewModel(private val api: BookingApi, private val session: BookingSession) : RemoteViewModel() {
    var detail by mutableStateOf<PlaceDetailDto?>(null)
        private set

    fun load(id: String) = request({ api.place(id) }) {
        detail = it
        session.start(it)
    }
}

class SlotsViewModel(private val api: BookingApi, private val session: BookingSession) : ViewModel() {
    var date by mutableStateOf(LocalDate.now())
        private set
    var slots by mutableStateOf<List<SlotDto>?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var selected by mutableStateOf<SlotDto?>(null)
    private var job: Job? = null

    fun select(day: LocalDate, serviceId: String, professionalId: String?) {
        date = day
        slots = null
        selected = null
        error = null
        job?.cancel()
        job = viewModelScope.launch {
            apiCall { api.slots(serviceId, professionalId, day.toString()) }
                .onSuccess { slots = it }
                .onFailure { error = it.message }
        }
    }

    fun confirmChoice() {
        session.slot = selected
    }
}

class ReviewViewModel(private val api: BookingApi, private val session: BookingSession) : RemoteViewModel() {
    fun book(onBooked: (AppointmentDto) -> Unit) {
        val service = session.service ?: return
        val slot = session.slot ?: return
        request({ api.book(NewAppointmentDto(slot.profissionalId, service.id, slot.dataHora)) }, onBooked)
    }
}

/** Um agendamento: detalhe, cancelamento, remarcação e pagamento. */
class AppointmentViewModel(private val api: BookingApi) : RemoteViewModel() {
    var appointment by mutableStateOf<AppointmentDto?>(null)
        private set

    fun load(id: String) = request({ api.appointment(id) }) { appointment = it }

    fun cancel(id: String) = request({ api.cancel(id) }) { appointment = it }

    fun reschedule(id: String, dateTime: String, onDone: () -> Unit) =
        request({ api.reschedule(id, RescheduleDto(dateTime)) }) {
            appointment = it
            onDone()
        }

    fun pay(id: String, method: String, cpf: String, onStarted: (AppointmentDto) -> Unit) =
        request({ api.pay(id, PayDto(method, cpf.filter(Char::isDigit))) }) {
            appointment = it
            onStarted(it)
        }

    /** Consulta o servidor até o pagamento deixar de estar pendente. */
    suspend fun watchPayment(id: String) {
        while (true) {
            apiCall { api.appointment(id) }.onSuccess { appointment = it }
            val payment = appointment?.pagamento
            if (appointment?.status == "CANCELADO") return
            if (payment != null && payment.status != "PENDENTE") return
            delay(5_000)
        }
    }
}
