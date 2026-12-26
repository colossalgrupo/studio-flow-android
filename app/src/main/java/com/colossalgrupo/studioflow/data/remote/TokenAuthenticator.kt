package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.local.SessionStorage
import com.colossalgrupo.studioflow.data.remote.dto.RefreshDto
import com.colossalgrupo.studioflow.data.remote.dto.toSession
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException

/**
 * Renova a sessão quando uma chamada autenticada recebe 401. O refresh token vale uma
 * única troca, então as renovações são feitas uma de cada vez.
 */
class TokenAuthenticator(
    private val sessionStorage: SessionStorage,
    private val authApi: AuthApi,
    private val sessionEvents: SessionEvents
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null

        synchronized(this) {
            val session = sessionStorage.get() ?: return null
            val sent = response.request.header("Authorization")

            // Outra chamada pode ter renovado enquanto esta esperava.
            if (sent != "Bearer ${session.accessToken}") return response.request.retryWith(session.accessToken)

            val refresh = try {
                authApi.refresh(RefreshDto(session.refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }
            val renewed = refresh.body()
            if (renewed == null) {
                if (refresh.code() == 401) {
                    sessionStorage.clear()
                    sessionEvents.expired()
                }
                return null
            }
            sessionStorage.save(renewed.toSession())
            return response.request.retryWith(renewed.accessToken)
        }
    }

    private fun Request.retryWith(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
