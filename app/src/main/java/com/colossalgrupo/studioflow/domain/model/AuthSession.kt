package com.colossalgrupo.studioflow.domain.model

data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val nome: String,
    val email: String
)
