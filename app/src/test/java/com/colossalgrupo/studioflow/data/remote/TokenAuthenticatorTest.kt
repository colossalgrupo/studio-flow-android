package com.colossalgrupo.studioflow.data.remote

import com.colossalgrupo.studioflow.data.local.SessionStorage
import com.colossalgrupo.studioflow.domain.model.AuthSession
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class TokenAuthenticatorTest {

    private class FakeStorage(var session: AuthSession?) : SessionStorage {
        override fun get() = session
        override fun save(session: AuthSession) {
            this.session = session
        }
        override fun clear() {
            session = null
        }
    }

    private val server = MockWebServer()
    private val storage = FakeStorage(AuthSession("velho", "refresh-1", "Ana", "a@b.com"))

    private fun accountApi(): AccountApi {
        val url = server.url("/").toString()
        val authApi = NetworkModule.retrofit(okhttp3.OkHttpClient(), url).create(AuthApi::class.java)
        val client = okhttp3.OkHttpClient.Builder()
            .addInterceptor(AuthInterceptor(storage))
            .authenticator(TokenAuthenticator(storage, authApi, SessionEvents()))
            .build()
        return NetworkModule.retrofit(client, url).create(AccountApi::class.java)
    }

    @After
    fun tearDown() = server.shutdown()

    @Test
    fun `expired access token is refreshed and the call repeated`(): Unit = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(
            MockResponse().setBody(
                """{"accessToken":"novo","refreshToken":"refresh-2","tipoPerfil":"CLIENTE","nome":"Ana","email":"a@b.com"}"""
            )
        )
        server.enqueue(MockResponse())

        assertEquals(200, accountApi().me().code())

        assertEquals("Bearer velho", server.takeRequest().getHeader("Authorization"))
        assertEquals("/api/auth/app/refresh", server.takeRequest().path)
        assertEquals("Bearer novo", server.takeRequest().getHeader("Authorization"))
        assertEquals("refresh-2", storage.session?.refreshToken)
    }

    @Test
    fun `rejected refresh ends the session`(): Unit = runBlocking {
        server.enqueue(MockResponse().setResponseCode(401))
        server.enqueue(MockResponse().setResponseCode(401))

        assertEquals(401, accountApi().me().code())

        assertNull(storage.session)
    }
}
