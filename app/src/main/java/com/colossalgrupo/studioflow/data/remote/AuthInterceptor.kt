package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.local.SessionStorage
import okhttp3.Interceptor
import okhttp3.Response

/** Anexa o access token da sessão salva nas chamadas autenticadas. */
class AuthInterceptor(
    private val sessionStorage: SessionStorage
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val token = sessionStorage.get()?.accessToken
        val request = if (token == null) {
            chain.request()
        } else {
            chain.request().newBuilder().header("Authorization", "Bearer $token").build()
        }
        return chain.proceed(request)
    }
}
