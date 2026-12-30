package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.remote.dto.AppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.CardKeyDto
import com.colossalgrupo.studioflow.data.remote.dto.NewAppointmentDto
import com.colossalgrupo.studioflow.data.remote.dto.PayDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDetailDto
import com.colossalgrupo.studioflow.data.remote.dto.PlaceDto
import com.colossalgrupo.studioflow.data.remote.dto.RescheduleDto
import com.colossalgrupo.studioflow.data.remote.dto.SavedCardDto
import com.colossalgrupo.studioflow.data.remote.dto.SlotDto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

/** Rotas do cliente logado. */
interface BookingApi {
    @GET("api/app/estabelecimentos")
    suspend fun places(): List<PlaceDto>

    @GET("api/app/estabelecimentos/{id}")
    suspend fun place(@Path("id") id: String): PlaceDetailDto

    @GET("api/app/horarios")
    suspend fun slots(
        @Query("servicoId") serviceId: String,
        @Query("profissionalId") professionalId: String?,
        @Query("data") date: String
    ): List<SlotDto>

    @GET("api/app/agendamentos")
    suspend fun appointments(): List<AppointmentDto>

    @GET("api/app/agendamentos/{id}")
    suspend fun appointment(@Path("id") id: String): AppointmentDto

    @POST("api/app/agendamentos")
    suspend fun book(@Body request: NewAppointmentDto): AppointmentDto

    @POST("api/app/agendamentos/{id}/cancelar")
    suspend fun cancel(@Path("id") id: String): AppointmentDto

    @POST("api/app/agendamentos/{id}/remarcar")
    suspend fun reschedule(@Path("id") id: String, @Body request: RescheduleDto): AppointmentDto

    @POST("api/app/agendamentos/{id}/pagamento")
    suspend fun pay(@Path("id") id: String, @Body request: PayDto): AppointmentDto

    @GET("api/app/cartao/chave")
    suspend fun cardKey(): CardKeyDto

    @GET("api/app/cartao")
    suspend fun savedCard(): SavedCardDto

    @DELETE("api/app/cartao")
    suspend fun forgetCard(): retrofit2.Response<Unit>
}
