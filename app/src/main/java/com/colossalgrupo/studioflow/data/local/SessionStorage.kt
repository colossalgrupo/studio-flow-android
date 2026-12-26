package com.colossalgrupo.studioflow.data.local

import com.colossalgrupo.studioflow.domain.model.AuthSession

interface SessionStorage {
    fun get(): AuthSession?
    fun save(session: AuthSession)
    fun clear()
}
