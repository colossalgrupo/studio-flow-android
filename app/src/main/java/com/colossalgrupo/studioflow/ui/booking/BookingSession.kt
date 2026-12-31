package com.colossalgrupo.studioflow.ui.booking

import com.colossalgrupo.studioflow.data.remote.dto.PlaceDetailDto
import com.colossalgrupo.studioflow.data.remote.dto.ProfessionalDto
import com.colossalgrupo.studioflow.data.remote.dto.ServiceDto
import com.colossalgrupo.studioflow.data.remote.dto.SlotDto

/** Escolhas feitas até aqui, compartilhadas entre as telas do agendamento. */
class BookingSession {
    var place: PlaceDetailDto? = null
    var service: ServiceDto? = null

    /** Nulo quando o cliente não tem preferência. */
    var professional: ProfessionalDto? = null
    var slot: SlotDto? = null

    /** CPF do pagador, só em memória, entre a escolha do método e o cartão. */
    var cpf: String = ""

    fun start(detail: PlaceDetailDto) {
        place = detail
        service = null
        professional = null
        slot = null
    }

    fun professionalsFor(service: ServiceDto): List<ProfessionalDto> =
        place?.profissionais.orEmpty().filter { service.profissionaisIds.isEmpty() || it.id in service.profissionaisIds }

    fun professionalName(id: String): String = place?.profissionais?.firstOrNull { it.id == id }?.nome.orEmpty()
}
