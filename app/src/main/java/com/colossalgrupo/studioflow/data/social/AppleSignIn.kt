package com.colossalgrupo.studioflow.data.social

import android.content.Context
import android.net.Uri
import android.util.Base64
import androidx.browser.customtabs.CustomTabsIntent
import com.colossalgrupo.studioflow.BuildConfig
import com.colossalgrupo.studioflow.data.local.SecureSessionStorage
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.security.MessageDigest
import java.security.SecureRandom

/**
 * A Apple não tem SDK para Android: o login abre no navegador, o backend recebe o
 * retorno e devolve ao app um código de uso único pelo link studioschedulle://auth.
 */
class AppleSignIn(private val sessionStorage: SecureSessionStorage) {

    data class Callback(val code: String?, val error: String?)

    private val _callback = MutableStateFlow<Callback?>(null)
    val callback: StateFlow<Callback?> = _callback

    val isConfigured: Boolean get() = BuildConfig.APPLE_CLIENT_ID.isNotBlank()

    fun start(context: Context) {
        val verifier = encode(ByteArray(32).also(SecureRandom()::nextBytes))
        sessionStorage.appleVerifier = verifier
        // Só quem guarda o verificador consegue trocar o código devolvido.
        val challenge = encode(MessageDigest.getInstance("SHA-256").digest(verifier.toByteArray()))
        val url = Uri.parse("https://appleid.apple.com/auth/authorize").buildUpon()
            .appendQueryParameter("client_id", BuildConfig.APPLE_CLIENT_ID)
            .appendQueryParameter("redirect_uri", BuildConfig.API_BASE_URL + "api/auth/app/apple/callback")
            .appendQueryParameter("response_type", "code id_token")
            .appendQueryParameter("response_mode", "form_post")
            .appendQueryParameter("scope", "name email")
            .appendQueryParameter("state", challenge)
            .appendQueryParameter("nonce", challenge)
            .build()
        CustomTabsIntent.Builder().build().launchUrl(context, url)
    }

    fun onDeepLink(uri: Uri) {
        if (uri.scheme != "studioschedulle" || uri.host != "auth") return
        _callback.value = Callback(uri.getQueryParameter("code"), uri.getQueryParameter("erro"))
    }

    fun verifier(): String? = sessionStorage.appleVerifier

    fun consume() {
        _callback.value = null
    }

    private fun encode(bytes: ByteArray): String =
        Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_PADDING or Base64.NO_WRAP)
}
