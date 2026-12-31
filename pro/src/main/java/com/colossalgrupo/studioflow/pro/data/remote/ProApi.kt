package com.colossalgrupo.studioflow.pro.data.remote

import retrofit2.Call
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST

/** Acesso do profissional. Nenhuma destas chamadas usa token. */
interface ProAuthApi {
    @POST("api/auth/pro/primeiro-acesso")
    suspend fun primeiroAcesso(@Body body: ConviteDto): PrimeiroAcessoDto

    @POST("api/auth/pro/criar-senha")
    suspend fun criarSenha(@Body body: CriarSenhaDto): SessionDto

    @POST("api/auth/pro/login")
    suspend fun login(@Body body: LoginDto): SessionDto

    @POST("api/auth/pro/refresh")
    fun refresh(@Body body: RefreshDto): Call<SessionDto>

    @POST("api/auth/pro/logout")
    suspend fun logout(@Body body: RefreshDto): Response<Unit>

    @POST("api/auth/pro/senha/codigo")
    suspend fun pedirCodigoSenha(@Body body: EmailDto): MessageDto

    @POST("api/auth/pro/senha/redefinir")
    suspend fun redefinirSenha(@Body body: RedefinirSenhaDto): MessageDto
}

/** Dados do próprio profissional, com token. */
interface ProApi {
    @GET("api/pro/me")
    suspend fun me(): PerfilDto
}
