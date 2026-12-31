package com.colossalgrupo.studioflow.pro.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

/** Sessão em SharedPreferences cifradas com uma chave do Android Keystore. */
class SecureSessionStorage(context: Context) : SessionStorage {

    private val masterKey = MasterKey.Builder(context.applicationContext)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context.applicationContext,
        "pro_secure_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    override fun save(session: Session) {
        preferences.edit()
            .putString("token", session.accessToken)
            .putString("refresh_token", session.refreshToken)
            .putString("nome", session.nome)
            .putString("email", session.email)
            .apply()
    }

    override fun get(): Session? {
        return Session(
            accessToken = preferences.getString("token", null) ?: return null,
            refreshToken = preferences.getString("refresh_token", null) ?: return null,
            nome = preferences.getString("nome", null) ?: return null,
            email = preferences.getString("email", null) ?: return null
        )
    }

    override fun clear() {
        preferences.edit().clear().apply()
    }
}
