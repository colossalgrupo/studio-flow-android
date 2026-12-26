package com.colossalgrupo.studioflow.data.remote.dto

import com.colossalgrupo.studioflow.domain.model.AuthSession

fun SessionDto.toSession() = AuthSession(
    accessToken = accessToken,
    refreshToken = refreshToken,
    nome = nome,
    email = email
)
