package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.remote.dto.AppleExchangeDto
import com.colossalgrupo.studioflow.data.remote.dto.CodeDto
import com.colossalgrupo.studioflow.data.remote.dto.EmailDto
import com.colossalgrupo.studioflow.data.remote.dto.GoogleLoginDto
import com.colossalgrupo.studioflow.data.remote.dto.LoginRequestDto
import com.colossalgrupo.studioflow.data.remote.dto.MessageDto
import com.colossalgrupo.studioflow.data.remote.dto.NewPasswordDto
import com.colossalgrupo.studioflow.data.remote.dto.RefreshDto
import com.colossalgrupo.studioflow.data.remote.dto.RegisterDto
import com.colossalgrupo.studioflow.data.remote.dto.SessionDto
import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApi {
    @POST("api/auth/app/login")
    suspend fun login(@Body request: LoginRequestDto): SessionDto

    @POST("api/auth/app/registrar")
    suspend fun register(@Body request: RegisterDto): MessageDto

    @POST("api/auth/app/confirmar")
    suspend fun confirm(@Body request: CodeDto): SessionDto

    @POST("api/auth/app/reenviar")
    suspend fun resend(@Body request: EmailDto): MessageDto

    @POST("api/auth/app/senha/codigo")
    suspend fun requestPasswordCode(@Body request: EmailDto): MessageDto

    @POST("api/auth/app/senha/validar")
    suspend fun checkPasswordCode(@Body request: CodeDto): MessageDto

    @POST("api/auth/app/senha/redefinir")
    suspend fun resetPassword(@Body request: NewPasswordDto): MessageDto

    @POST("api/auth/app/google")
    suspend fun google(@Body request: GoogleLoginDto): SessionDto

    @POST("api/auth/app/apple/trocar")
    suspend fun apple(@Body request: AppleExchangeDto): SessionDto

    /** Síncrono de propósito: é chamado de dentro do Authenticator do OkHttp. */
    @POST("api/auth/app/refresh")
    fun refresh(@Body request: RefreshDto): Call<SessionDto>

    @POST("api/auth/app/logout")
    suspend fun logout(@Body request: RefreshDto): Response<Unit>
}

/** Chamadas que exigem sessão. */
interface AccountApi {
    @GET("api/auth/me")
    suspend fun me(): Response<Unit>
}
