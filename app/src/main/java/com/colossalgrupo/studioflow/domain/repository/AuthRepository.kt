package com.colossalgrupo.studioflow.domain.repository

import com.colossalgrupo.studioflow.domain.model.AuthSession

sealed interface AuthResult {
    data object Success : AuthResult
    /** A conta existe, mas o e-mail ainda não foi confirmado. */
    data object EmailNotVerified : AuthResult
    /** Primeiro acesso pelo Google: falta confirmar a idade e aceitar os Termos. */
    data object TermsRequired : AuthResult
    data class Failure(val message: String) : AuthResult
}

enum class SessionState { ACTIVE, EXPIRED, NONE }

interface AuthRepository {
    suspend fun login(email: String, senha: String): AuthResult
    suspend fun register(nome: String, email: String, senha: String): AuthResult
    suspend fun confirmEmail(email: String, codigo: String): AuthResult
    suspend fun resendConfirmationCode(email: String): AuthResult
    suspend fun requestPasswordCode(email: String): AuthResult
    suspend fun checkPasswordCode(email: String, codigo: String): AuthResult
    suspend fun resetPassword(email: String, codigo: String, novaSenha: String): AuthResult
    suspend fun loginWithGoogle(idToken: String, aceitouTermos: Boolean): AuthResult
    fun currentSession(): AuthSession?
    /** Confere a sessão salva no servidor, renovando o token se preciso. */
    suspend fun checkSession(): SessionState
    suspend fun logout()
    /** Exclui a conta no servidor e encerra a sessão no aparelho. */
    suspend fun deleteAccount(): AuthResult
}
