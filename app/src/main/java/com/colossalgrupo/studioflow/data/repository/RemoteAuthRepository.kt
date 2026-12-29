package com.colossalgrupo.studioflow.data.repository

import com.colossalgrupo.studioflow.data.local.SessionStorage
import com.colossalgrupo.studioflow.data.remote.AccountApi
import com.colossalgrupo.studioflow.data.remote.AuthApi
import com.colossalgrupo.studioflow.data.remote.dto.CodeDto
import com.colossalgrupo.studioflow.data.remote.dto.EmailDto
import com.colossalgrupo.studioflow.data.remote.dto.ErrorResponseDto
import com.colossalgrupo.studioflow.data.remote.dto.GoogleLoginDto
import com.colossalgrupo.studioflow.data.remote.dto.LoginRequestDto
import com.colossalgrupo.studioflow.data.remote.dto.NewPasswordDto
import com.colossalgrupo.studioflow.data.remote.dto.RefreshDto
import com.colossalgrupo.studioflow.data.remote.dto.RegisterDto
import com.colossalgrupo.studioflow.data.remote.dto.SessionDto
import com.colossalgrupo.studioflow.data.remote.dto.TipoPerfilDto
import com.colossalgrupo.studioflow.data.remote.dto.toSession
import com.colossalgrupo.studioflow.domain.model.AuthSession
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.repository.AuthResult
import com.colossalgrupo.studioflow.domain.repository.SessionState
import kotlinx.serialization.json.Json
import retrofit2.HttpException
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException

private const val NETWORK_ERROR = "Não foi possível conectar. Verifique sua internet e tente novamente."
private const val GENERIC_ERROR = "Algo deu errado. Tente novamente."
private const val TERMS_REQUIRED = 428

class RemoteAuthRepository(
    private val authApi: AuthApi,
    private val accountApi: AccountApi,
    private val sessionStorage: SessionStorage
) : AuthRepository {

    private val errorJson = Json { ignoreUnknownKeys = true }

    override suspend fun login(email: String, senha: String) = call(unverifiedOn403 = true) {
        open(authApi.login(LoginRequestDto(email.trim(), senha)))
    }

    override suspend fun register(nome: String, email: String, senha: String) = call {
        authApi.register(RegisterDto(nome.trim(), email.trim(), senha, aceitouTermos = true))
        AuthResult.Success
    }

    override suspend fun confirmEmail(email: String, codigo: String) = call {
        open(authApi.confirm(CodeDto(email.trim(), codigo)))
    }

    override suspend fun resendConfirmationCode(email: String) = call {
        authApi.resend(EmailDto(email.trim()))
        AuthResult.Success
    }

    override suspend fun requestPasswordCode(email: String) = call {
        authApi.requestPasswordCode(EmailDto(email.trim()))
        AuthResult.Success
    }

    override suspend fun checkPasswordCode(email: String, codigo: String) = call {
        authApi.checkPasswordCode(CodeDto(email.trim(), codigo))
        AuthResult.Success
    }

    override suspend fun resetPassword(email: String, codigo: String, novaSenha: String) = call {
        authApi.resetPassword(NewPasswordDto(email.trim(), codigo, novaSenha))
        sessionStorage.clear()
        AuthResult.Success
    }

    override suspend fun loginWithGoogle(idToken: String, aceitouTermos: Boolean) = call {
        open(authApi.google(GoogleLoginDto(idToken, aceitouTermos)))
    }

    override fun currentSession(): AuthSession? = sessionStorage.get()

    override suspend fun checkSession(): SessionState {
        if (sessionStorage.get() == null) return SessionState.NONE
        try {
            accountApi.me()
        } catch (e: IOException) {
            // Sem rede não dá para saber; mantém a sessão.
            return SessionState.ACTIVE
        }
        // O TokenAuthenticator apaga a sessão quando o refresh é recusado.
        return if (sessionStorage.get() == null) SessionState.EXPIRED else SessionState.ACTIVE
    }

    override suspend fun logout() {
        val session = sessionStorage.get() ?: return
        sessionStorage.clear()
        try {
            authApi.logout(RefreshDto(session.refreshToken))
        } catch (e: IOException) {
            // A sessão local já foi apagada; no servidor ela vence sozinha.
        }
    }

    override suspend fun deleteAccount() = call {
        accountApi.delete()
        sessionStorage.clear()
        AuthResult.Success
    }

    private suspend fun open(response: SessionDto): AuthResult {
        // Este app é só para o cliente final.
        if (response.tipoPerfil != TipoPerfilDto.CLIENTE) {
            authApi.logout(RefreshDto(response.refreshToken))
            return AuthResult.Failure(
                "Esta conta é de Empreendedor. Use o painel web do Studio Schedulle para gerenciar seu estabelecimento."
            )
        }
        sessionStorage.save(response.toSession())
        return AuthResult.Success
    }

    private suspend fun call(unverifiedOn403: Boolean = false, block: suspend () -> AuthResult): AuthResult =
        try {
            block()
        } catch (e: HttpException) {
            when {
                unverifiedOn403 && e.code() == 403 -> AuthResult.EmailNotVerified
                e.code() == TERMS_REQUIRED -> AuthResult.TermsRequired
                else -> AuthResult.Failure(e.readMessage())
            }
        } catch (e: IOException) {
            AuthResult.Failure(NETWORK_ERROR)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Resposta inesperada: a pessoa precisa ver que falhou.
            AuthResult.Failure(GENERIC_ERROR)
        }

    private fun HttpException.readMessage(): String {
        val raw = response()?.errorBody()?.string() ?: return GENERIC_ERROR
        val error = runCatching { errorJson.decodeFromString<ErrorResponseDto>(raw) }.getOrNull()
        return error?.fieldErrors?.values?.firstOrNull() ?: error?.message ?: GENERIC_ERROR
    }
}
