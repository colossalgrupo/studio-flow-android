package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.ui.PRIVACY_URL
import com.colossalgrupo.studioflow.ui.TERMS_URL
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class SocialLoginViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var signedIn by mutableStateOf(false)
        private set

    /** Token guardado enquanto a pessoa confirma a idade e os Termos. */
    var pendingIdToken by mutableStateOf<String?>(null)
        private set

    fun loginWithGoogle(idToken: String) = signIn(idToken, acceptedTerms = false)

    fun acceptTerms() {
        val idToken = pendingIdToken ?: return
        pendingIdToken = null
        signIn(idToken, acceptedTerms = true)
    }

    fun dismissTerms() {
        pendingIdToken = null
    }

    private fun signIn(idToken: String, acceptedTerms: Boolean) {
        submit(
            action = { authRepository.loginWithGoogle(idToken, acceptedTerms) },
            onTermsRequired = { pendingIdToken = idToken },
            onSuccess = { signedIn = true }
        )
    }
}

@Composable
fun SocialLogin(onSignedIn: () -> Unit, viewModel: SocialLoginViewModel = koinViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel.signedIn) {
        if (viewModel.signedIn) onSignedIn()
    }

    if (viewModel.pendingIdToken != null) {
        TermsDialog(onAccept = viewModel::acceptTerms, onDismiss = viewModel::dismissTerms)
    }

    SocialButtons(
        enabled = !viewModel.isLoading,
        loading = viewModel.isLoading,
        onGoogle = {
            scope.launch {
                requestGoogleIdToken(context, viewModel::loginWithGoogle, viewModel::showError)
            }
        }
    )
    ErrorText(viewModel.errorMessage)
}

@Composable
private fun TermsDialog(onAccept: () -> Unit, onDismiss: () -> Unit) {
    var accepted by remember { mutableStateOf(false) }
    val uriHandler = LocalUriHandler.current

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Antes de continuar") },
        text = {
            Column {
                TermsCheckbox(accepted) { accepted = it }
                TextButton(onClick = { uriHandler.openUri(TERMS_URL) }) { Text("Ler os Termos de Uso") }
                TextButton(onClick = { uriHandler.openUri(PRIVACY_URL) }) { Text("Ler a Política de Privacidade") }
            }
        },
        confirmButton = { TextButton(onClick = onAccept, enabled = accepted) { Text("Continuar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } }
    )
}
