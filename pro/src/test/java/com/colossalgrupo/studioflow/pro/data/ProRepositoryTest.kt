package com.colossalgrupo.studioflow.pro.data

import com.colossalgrupo.studioflow.pro.data.local.Session
import com.colossalgrupo.studioflow.pro.data.local.SessionStorage
import com.colossalgrupo.studioflow.pro.data.remote.ApiException
import com.colossalgrupo.studioflow.pro.data.remote.AuthInterceptor
import com.colossalgrupo.studioflow.pro.data.remote.Network
import com.colossalgrupo.studioflow.pro.data.remote.ProApi
import com.colossalgrupo.studioflow.pro.data.remote.ProAuthApi
import com.colossalgrupo.studioflow.pro.data.remote.SessionEvents
import com.colossalgrupo.studioflow.pro.data.remote.TokenAuthenticator
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

private class MemoryStorage : SessionStorage {
    var session: Session? = null
    override fun get() = session
    override fun save(session: Session) {
        this.session = session
    }
    override fun clear() {
        session = null
    }
}

private const val SESSION_JSON = """{"accessToken":"novo","refreshToken":"r2","nome":"Ana Souza","email":"ana@x.com"}"""
private const val PROFILE_JSON =
    """{"nome":"Ana Souza","email":"ana@x.com","estabelecimento":"Studio Bela","percentualComissao":40,"periodicidadeRepasse":"SEMANAL"}"""

class ProRepositoryTest {

    private val server = MockWebServer()
    private val storage = MemoryStorage()
    private lateinit var repository: RemoteProRepository

    @Before
    fun setUp() {
        server.start()
        val url = server.url("/").toString()
        val authApi = Network.retrofit(Network.clientBuilder().build(), url).create(ProAuthApi::class.java)
        val client = Network.clientBuilder()
            .addInterceptor(AuthInterceptor(storage))
            .authenticator(TokenAuthenticator(storage, authApi, SessionEvents()))
            .build()
        repository = RemoteProRepository(authApi, Network.retrofit(client, url).create(ProApi::class.java), storage)
    }

    @After
    fun tearDown() = server.shutdown()

    private fun reply(code: Int, body: String = "") = server.enqueue(MockResponse().setResponseCode(code).setBody(body))

    @Test
    fun `creating the password sends the consent and keeps the session`() = runBlocking {
        reply(200, SESSION_JSON)

        assertEquals("Ana Souza", repository.criarSenha("ana@x.com", "AB23CD45", "segredo123").getOrThrow())

        val request = server.takeRequest()
        assertEquals("/api/auth/pro/criar-senha", request.path)
        assertEquals(
            """{"email":"ana@x.com","codigo":"AB23CD45","senha":"segredo123","aceitouTermos":true}""",
            request.body.readUtf8()
        )
        assertEquals("novo", storage.session?.accessToken)
    }

    @Test
    fun `a refused login keeps the server status and message`() = runBlocking {
        reply(403, """{"status":403,"message":"Seu acesso foi encerrado."}""")

        val error = repository.login("ana@x.com", "segredo123").exceptionOrNull() as ApiException

        assertEquals(403, error.status)
        assertEquals("Seu acesso foi encerrado.", error.message)
        assertNull(storage.session)
    }

    @Test
    fun `an expired access token is renewed once and the call repeated`() = runBlocking {
        storage.session = Session("velho", "r1", "Ana Souza", "ana@x.com")
        reply(401)
        reply(200, SESSION_JSON)
        reply(200, PROFILE_JSON)

        assertEquals("Studio Bela", repository.perfil().getOrThrow().estabelecimento)

        assertEquals("Bearer velho", server.takeRequest().getHeader("Authorization"))
        assertEquals("/api/auth/pro/refresh", server.takeRequest().path)
        assertEquals("Bearer novo", server.takeRequest().getHeader("Authorization"))
        assertEquals("r2", storage.session?.refreshToken)
    }

    @Test
    fun `a refused refresh ends the session`() = runBlocking {
        storage.session = Session("velho", "r1", "Ana Souza", "ana@x.com")
        reply(401)
        reply(401)

        repository.perfil()

        assertNull(storage.session)
    }

    @Test
    fun `logging out clears the device even when the server fails`() = runBlocking {
        storage.session = Session("a", "r1", "Ana", "ana@x.com")
        reply(500)

        repository.sair()

        assertNull(storage.session)
        assertEquals("/api/auth/pro/logout", server.takeRequest().path)
    }
}
