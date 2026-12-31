package com.colossalgrupo.studioflow.pro.data.local

data class Session(
    val accessToken: String,
    val refreshToken: String,
    val nome: String,
    val email: String
)

interface SessionStorage {
    fun get(): Session?
    fun save(session: Session)
    fun clear()
}
