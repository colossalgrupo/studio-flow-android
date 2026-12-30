package com.colossalgrupo.studioflow.ui.booking

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.BuildConfig
import com.colossalgrupo.studioflow.data.remote.ApiException
import com.colossalgrupo.studioflow.data.remote.BookingApi
import com.colossalgrupo.studioflow.data.remote.CardCipher
import com.colossalgrupo.studioflow.data.remote.CepApi
import com.colossalgrupo.studioflow.data.remote.address
import com.colossalgrupo.studioflow.data.remote.apiCall
import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.CardDto
import com.colossalgrupo.studioflow.data.remote.dto.PayDto
import com.colossalgrupo.studioflow.data.remote.dto.SavedCardDto
import java.time.YearMonth
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

private const val DECLINED = 422

/** O formulário do cartão. Fica só em memória: nada é salvo no aparelho. */
class CardForm {
    var number by mutableStateOf("")
    var name by mutableStateOf("")
    var expiry by mutableStateOf("")
    var cvv by mutableStateOf("")
    var zip by mutableStateOf("")
    var addressNumber by mutableStateOf("")
    var phone by mutableStateOf("")
    var save by mutableStateOf(false)

    private val month get() = expiry.take(2).toIntOrNull() ?: 0

    val complete: Boolean
        get() = number.length in 13..19 && name.isNotBlank() && expiry.length == 4 && month in 1..12 &&
            cvv.length in 3..4 && zip.length == 8 && addressNumber.isNotBlank() && phone.length in 10..11

    /** Nulo se a validade já passou. */
    fun toDto(now: YearMonth = YearMonth.now()): CardDto? {
        if (!complete) return null
        val year = 2000 + expiry.drop(2).toInt()
        if (YearMonth.of(year, month).isBefore(now)) return null
        return CardDto(name.trim(), number, month, year, cvv, zip, addressNumber.trim(), phone, save)
    }
}

/** Pagamento com cartão dentro do app. */
class CardViewModel(
    private val api: BookingApi,
    private val cepApi: CepApi,
    private val builtInKey: String = BuildConfig.CARD_PUBLIC_KEY
) : ViewModel() {
    val form = CardForm()
    var appointment by mutableStateOf<AppointmentDto?>(null)
        private set
    var savedCard by mutableStateOf<SavedCardDto?>(null)
        private set
    var processing by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var declined by mutableStateOf<String?>(null)
        private set

    /** Endereço do CEP digitado, para o cliente conferir. */
    var zipAddress by mutableStateOf<String?>(null)
        private set
    private var zipJob: Job? = null

    fun onZipChange(zip: String) {
        if (zip == form.zip) return
        form.zip = zip
        zipJob?.cancel()
        zipAddress = null
        zipJob = viewModelScope.launch { zipAddress = cepApi.address(zip)?.line }
    }

    fun load(id: String) {
        viewModelScope.launch {
            apiCall { api.appointment(id) }.onSuccess { appointment = it }.onFailure { error = it.message }
            apiCall { api.savedCard() }.onSuccess { savedCard = it.takeIf { card -> card.final4 != null } }
        }
    }

    fun payWithNewCard(id: String, cpf: String, onPaid: (AppointmentDto) -> Unit) {
        val card = form.toDto()
        if (card == null) {
            error = "Confira a validade do cartão."
            return
        }
        pay(id, onPaid) {
            // A chave que vem no app vale mais; sem ela (testes), pede ao servidor.
            val key = builtInKey.ifBlank { api.cardKey().chave }
            PayDto("CARTAO", cpf, cartaoCifrado = CardCipher.seal(card, key, id))
        }
    }

    fun payWithSavedCard(id: String, cpf: String, onPaid: (AppointmentDto) -> Unit) =
        pay(id, onPaid) { PayDto("CARTAO", cpf, usarCartaoSalvo = true) }

    fun forget(onDone: () -> Unit) {
        viewModelScope.launch {
            apiCall { check(api.forgetCard().isSuccessful) }
                .onSuccess {
                    savedCard = null
                    onDone()
                }
                .onFailure { error = "Não foi possível remover o cartão. Tente novamente." }
        }
    }

    fun retry() {
        declined = null
        form.number = ""
        form.cvv = ""
        form.expiry = ""
    }

    private fun pay(id: String, onPaid: (AppointmentDto) -> Unit, request: suspend () -> PayDto) {
        if (processing) return
        processing = true
        error = null
        viewModelScope.launch {
            val result = apiCall { api.pay(id, request()) }
            val failure = result.exceptionOrNull()
            // Se a resposta se perdeu, o servidor pode ter cobrado: confere antes de mostrar erro.
            val current = result.getOrNull() ?: apiCall { api.appointment(id) }.getOrNull()
            current?.let { appointment = it }
            val paid = current?.pagamento?.status == "APROVADO"
            when {
                result.isSuccess || paid -> current?.let(onPaid)
                (failure as? ApiException)?.status == DECLINED -> declined = failure.message
                else -> error = failure?.message
            }
            processing = false
        }
    }
}
