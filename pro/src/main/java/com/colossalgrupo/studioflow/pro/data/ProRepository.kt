package com.colossalgrupo.studioflow.pro.data

import com.colossalgrupo.studioflow.pro.data.local.SessionStorage
import com.colossalgrupo.studioflow.pro.data.remote.ConviteDto
import com.colossalgrupo.studioflow.pro.data.remote.CriarSenhaDto
import com.colossalgrupo.studioflow.pro.data.remote.EmailDto
import com.colossalgrupo.studioflow.pro.data.remote.LoginDto
import com.colossalgrupo.studioflow.pro.data.remote.PerfilDto
import com.colossalgrupo.studioflow.pro.data.remote.PrimeiroAcessoDto
import com.colossalgrupo.studioflow.pro.data.remote.ProApi
import com.colossalgrupo.studioflow.pro.data.remote.ProAuthApi
import com.colossalgrupo.studioflow.pro.data.remote.RedefinirSenhaDto
import com.colossalgrupo.studioflow.pro.data.remote.RefreshDto
import com.colossalgrupo.studioflow.pro.data.remote.apiCall

/** Tudo o que as telas pedem ao servidor e à sessão salva. */
interface ProRepository {
    fun hasSession(): Boolean
    suspend fun primeiroAcesso(email: String, codigo: String): Result<PrimeiroAcessoDto>

    /** Cria a senha, já entra e devolve o nome do profissional. */
    suspend fun criarSenha(email: String, codigo: String, senha: String): Result<String>
    suspend fun login(email: String, senha: String): Result<Unit>
    suspend fun pedirCodigoSenha(email: String): Result<Unit>
    suspend fun redefinirSenha(email: String, codigo: String, novaSenha: String): Result<Unit>
    suspend fun perfil(): Result<PerfilDto>
    suspend fun sair()
}

class RemoteProRepository(
    private val authApi: ProAuthApi,
    private val api: ProApi,
    private val storage: SessionStorage
) : ProRepository {

    override fun hasSession() = storage.get() != null

    override suspend fun primeiroAcesso(email: String, codigo: String) =
        apiCall { authApi.primeiroAcesso(ConviteDto(email, codigo)) }

    override suspend fun criarSenha(email: String, codigo: String, senha: String) = apiCall {
        // O botão só habilita com o aceite marcado.
        val session = authApi.criarSenha(CriarSenhaDto(email, codigo, senha, aceitouTermos = true))
        storage.save(session.toSession())
        session.nome
    }

    override suspend fun login(email: String, senha: String) = apiCall {
        storage.save(authApi.login(LoginDto(email, senha)).toSession())
    }

    override suspend fun pedirCodigoSenha(email: String) = apiCall<Unit> {
        authApi.pedirCodigoSenha(EmailDto(email))
    }

    override suspend fun redefinirSenha(email: String, codigo: String, novaSenha: String) = apiCall<Unit> {
        authApi.redefinirSenha(RedefinirSenhaDto(email, codigo, novaSenha))
        storage.clear()
    }

    override suspend fun perfil() = apiCall { api.me() }

    override suspend fun sair() {
        val refresh = storage.get()?.refreshToken
        storage.clear()
        // Sem internet, a sessão sai do aparelho do mesmo jeito e vence sozinha no servidor.
        if (refresh != null) apiCall { authApi.logout(RefreshDto(refresh)) }
    }
}
