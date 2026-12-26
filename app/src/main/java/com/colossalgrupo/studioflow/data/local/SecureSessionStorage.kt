package com.colossalgrupo.studioflow.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import com.colossalgrupo.studioflow.domain.model.AuthSession

/**
 * Persiste a sessão autenticada (tokens + dados do usuário) em SharedPreferences
 * cifradas com uma chave gerenciada pelo Android Keystore.
 */
class SecureSessionStorage(context: Context) : SessionStorage {

    private val masterKey = MasterKey.Builder(context.applicationContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        PREFERENCES_NAME,
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun save(session: AuthSession) {
        preferences.edit()
            .putString(KEY_TOKEN, session.accessToken)
            .putString(KEY_REFRESH, session.refreshToken)
            .putString(KEY_NOME, session.nome)
            .putString(KEY_EMAIL, session.email)
            .apply()
    }

    override fun get(): AuthSession? {
        val token = preferences.getString(KEY_TOKEN, null) ?: return null
        val refresh = preferences.getString(KEY_REFRESH, null) ?: return null
        val nome = preferences.getString(KEY_NOME, null) ?: return null
        val email = preferences.getString(KEY_EMAIL, null) ?: return null
        return AuthSession(accessToken = token, refreshToken = refresh, nome = nome, email = email)
    }

    override fun clear() {
        preferences.edit()
            .remove(KEY_TOKEN)
            .remove(KEY_REFRESH)
            .remove(KEY_NOME)
            .remove(KEY_EMAIL)
            .apply()
    }

    /** Segredo do login com Apple em andamento; sobrevive à ida ao navegador. */
    var appleVerifier: String?
        get() = preferences.getString(KEY_APPLE_VERIFIER, null)
        set(value) = preferences.edit().putString(KEY_APPLE_VERIFIER, value).apply()

    private companion object {
        const val PREFERENCES_NAME = "studio_schedule_secure_session"
        const val KEY_TOKEN = "token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_APPLE_VERIFIER = "apple_verifier"
        const val KEY_NOME = "nome"
        const val KEY_EMAIL = "email"
    }
}
