package com.colossalgrupo.studioflow.ui.auth

import android.content.Context
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.colossalgrupo.studioflow.BuildConfig

private const val GOOGLE_FAILED = "Não foi possível entrar com o Google."

/** Abre o seletor de contas do Google. Precisa do contexto da Activity. */
suspend fun requestGoogleIdToken(
    context: Context,
    onToken: (String) -> Unit,
    onError: (String) -> Unit
) {
    if (BuildConfig.GOOGLE_CLIENT_ID.isBlank()) {
        onError("O login com Google ainda não está disponível.")
        return
    }
    val request = GetCredentialRequest.Builder()
        .addCredentialOption(GetSignInWithGoogleOption.Builder(BuildConfig.GOOGLE_CLIENT_ID).build())
        .build()
    try {
        val credential = CredentialManager.create(context).getCredential(context, request).credential
        if (credential is CustomCredential &&
            credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            onToken(GoogleIdTokenCredential.createFrom(credential.data).idToken)
        } else {
            onError(GOOGLE_FAILED)
        }
    } catch (e: GetCredentialCancellationException) {
        // A pessoa fechou o seletor.
    } catch (e: GetCredentialException) {
        onError(GOOGLE_FAILED)
    }
}
