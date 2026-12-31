package com.colossalgrupo.studioflow.pro.data.remote

import com.colossalgrupo.studioflow.pro.data.local.Session
import kotlinx.serialization.Serializable

@Serializable
data class ConviteDto(val email: String, val codigo: String)

@Serializable
data class CriarSenhaDto(val email: String, val codigo: String, val senha: String, val aceitouTermos: Boolean)

@Serializable
data class LoginDto(val email: String, val senha: String)

@Serializable
data class EmailDto(val email: String)

@Serializable
data class RedefinirSenhaDto(val email: String, val codigo: String, val novaSenha: String)

@Serializable
data class RefreshDto(val refreshToken: String)

@Serializable
data class MessageDto(val message: String)

@Serializable
data class PrimeiroAcessoDto(val nome: String, val estabelecimento: String)

@Serializable
data class SessionDto(val accessToken: String, val refreshToken: String, val nome: String, val email: String) {
    fun toSession() = Session(accessToken, refreshToken, nome, email)
}

@Serializable
data class PerfilDto(val nome: String, val email: String, val estabelecimento: String)

@Serializable
data class ErrorDto(
    val message: String? = null,
    val fieldErrors: Map<String, String>? = null
)
