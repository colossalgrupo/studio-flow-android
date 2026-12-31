package com.colossalgrupo.studioflow.pro.data.remote

import com.colossalgrupo.studioflow.pro.data.local.SessionStorage
import java.io.IOException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.receiveAsFlow
import okhttp3.Authenticator
import okhttp3.Interceptor
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route

/** Avisa a navegação de que a sessão acabou. */
class SessionEvents {
    private val channel = Channel<Unit>(Channel.CONFLATED)
    val expirations: Flow<Unit> = channel.receiveAsFlow()

    fun expired() {
        channel.trySend(Unit)
    }
}

/** Anexa o access token da sessão salva. */
class AuthInterceptor(private val storage: SessionStorage) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val token = storage.get()?.accessToken ?: return chain.proceed(chain.request())
        return chain.proceed(chain.request().newBuilder().header("Authorization", "Bearer $token").build())
    }
}

/**
 * Renova a sessão quando uma chamada recebe 401. O refresh token vale uma única troca,
 * então as renovações são feitas uma de cada vez. Se o servidor recusar (sessão vencida
 * ou acesso encerrado pelo estabelecimento), a sessão é apagada.
 */
class TokenAuthenticator(
    private val storage: SessionStorage,
    private val authApi: ProAuthApi,
    private val events: SessionEvents
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.priorResponse != null) return null

        synchronized(this) {
            val session = storage.get() ?: return null

            // Outra chamada pode ter renovado enquanto esta esperava.
            if (response.request.header("Authorization") != "Bearer ${session.accessToken}") {
                return response.request.retryWith(session.accessToken)
            }

            val refresh = try {
                authApi.refresh(RefreshDto(session.refreshToken)).execute()
            } catch (e: IOException) {
                return null
            }
            val renewed = refresh.body()
            if (renewed == null) {
                if (refresh.code() == 401 || refresh.code() == 403) {
                    storage.clear()
                    events.expired()
                }
                return null
            }
            storage.save(renewed.toSession())
            return response.request.retryWith(renewed.accessToken)
        }
    }

    private fun Request.retryWith(token: String): Request =
        newBuilder().header("Authorization", "Bearer $token").build()
}
