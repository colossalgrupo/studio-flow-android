package com.colossalgrupo.studioflow.data.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class LoginRequestDto(val email: String, val senha: String)

@Serializable
data class RegisterDto(val nome: String, val email: String, val senha: String)

@Serializable
data class EmailDto(val email: String)

@Serializable
data class CodeDto(val email: String, val codigo: String)

@Serializable
data class NewPasswordDto(val email: String, val codigo: String, val novaSenha: String)

@Serializable
data class RefreshDto(val refreshToken: String)

@Serializable
data class GoogleLoginDto(val idToken: String)

@Serializable
data class AppleExchangeDto(val code: String, val verificador: String)

@Serializable
data class MessageDto(val message: String)

@Serializable
enum class TipoPerfilDto {
    EMPREENDEDOR,
    CLIENTE
}

@Serializable
data class SessionDto(
    val accessToken: String,
    val refreshToken: String,
    val tipoPerfil: TipoPerfilDto,
    val nome: String,
    val email: String
)

@Serializable
data class ErrorResponseDto(
    val status: Int? = null,
    val error: String? = null,
    val message: String? = null,
    val fieldErrors: Map<String, String>? = null
)
