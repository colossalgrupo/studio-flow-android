package com.colossalgrupo.studioflow.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class AddressDto(
    val logradouro: String = "",
    val numero: String = "",
    val bairro: String = "",
    val cidade: String = "",
    val estado: String = "",
    val cep: String = ""
) {
    val short: String get() = listOf("$logradouro, $numero", bairro).filter { it.isNotBlank() }.joinToString(" · ")
    val full: String get() = "$logradouro, $numero, $bairro, $cidade - $estado, $cep"
}

@Serializable
data class PlaceDto(
    val id: String,
    val nome: String,
    val categoria: String,
    val endereco: AddressDto,
    val precoAPartir: Double = 0.0,
    val latitude: Double? = null,
    val longitude: Double? = null
)

@Serializable
data class ServiceDto(
    val id: String,
    val nome: String,
    val duracaoMin: Int,
    val preco: Double,
    val profissionaisIds: List<String> = emptyList()
)

@Serializable
data class ProfessionalDto(val id: String, val nome: String, val especialidades: List<String> = emptyList())

@Serializable
data class PlaceDetailDto(
    val local: PlaceDto,
    val servicos: List<ServiceDto>,
    val profissionais: List<ProfessionalDto>,
    val pagamentoOnline: Boolean = false,
    val politicaCancelamento: CancellationPolicyDto? = null,
    val funcionamento: List<OpeningDto> = emptyList()
)

/** Um período de funcionamento; horas no formato "09:00:00". */
@Serializable
data class OpeningDto(val diaSemana: String, val horaInicio: String, val horaFim: String)

/** Percentual devolvido conforme a antecedência do cancelamento. */
@Serializable
data class CancellationPolicyDto(val reembolso48h: Int, val reembolso24h: Int, val reembolsoMenos24h: Int)

/** O que volta para o cliente se cancelar agora um horário já pago. */
@Serializable
data class RefundDto(val percentual: Int, val valor: Double)

/** `dataHora` no formato ISO local, ex.: 2026-12-29T10:00:00. */
@Serializable
data class SlotDto(val dataHora: String, val profissionalId: String)

@Serializable
data class NewAppointmentDto(val profissionalId: String, val servicoId: String, val dataHora: String)

@Serializable
data class RescheduleDto(val dataHora: String)

@Serializable
data class PayDto(
    val metodo: String,
    val cpf: String? = null,
    val cartaoCifrado: String? = null,
    val usarCartaoSalvo: Boolean = false
)

/** Dados digitados no app. Só saem cifrados (ver CardCipher) e não ficam no aparelho. */
@Serializable
class CardDto(
    val nome: String,
    val numero: String,
    val mesValidade: Int,
    val anoValidade: Int,
    val cvv: String,
    val cep: String,
    val numeroEndereco: String,
    val telefone: String,
    val salvar: Boolean
) {
    override fun toString() = "CardDto(oculto)"
}

@Serializable
data class CardKeyDto(val chave: String)

/** O cartão guardado no servidor; campos nulos quando não há. */
@Serializable
data class SavedCardDto(val final4: String? = null, val bandeira: String? = null)

@Serializable
data class PaymentDto(
    val status: String,
    val metodo: String,
    val qrCodePayload: String? = null,
    val qrCodeImagemBase64: String? = null,
    val urlPagamento: String? = null,
    val valorReembolsado: Double? = null
)

@Serializable
data class AppointmentDto(
    val id: String,
    val estabelecimentoId: String,
    val estabelecimentoNome: String,
    val categoria: String,
    val endereco: AddressDto,
    val profissionalId: String,
    val profissionalNome: String,
    val servicoId: String,
    val servicoNome: String,
    val duracaoMin: Int,
    val valor: Double,
    val dataHora: String,
    val status: String,
    val pagamento: PaymentDto? = null,
    val pagamentoOnline: Boolean = false,
    val reembolsoSeCancelar: RefundDto? = null,
    /** Telefone do estabelecimento, se ele informou um. */
    val telefone: String? = null,
    /** Só em reserva ainda não paga: instante (ISO) até quando o horário fica guardado. */
    val reservadoAte: String? = null
)
