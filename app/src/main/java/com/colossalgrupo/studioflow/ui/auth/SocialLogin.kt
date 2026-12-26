package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.colossalgrupo.studioflow.data.social.AppleSignIn
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class SocialLoginViewModel(
    private val authRepository: AuthRepository,
    val appleSignIn: AppleSignIn
) : FormViewModel() {

    var signedIn by mutableStateOf(false)
        private set

    fun loginWithGoogle(idToken: String) {
        submit(action = { authRepository.loginWithGoogle(idToken) }, onSuccess = { signedIn = true })
    }

    fun appleUnavailable() = showError("O login com Apple ainda não está disponível.")

    fun onAppleCallback(callback: AppleSignIn.Callback) {
        appleSignIn.consume()
        val code = callback.code
        val verifier = appleSignIn.verifier()
        if (code != null && verifier != null) {
            submit(action = { authRepository.loginWithApple(code, verifier) }, onSuccess = { signedIn = true })
        } else if (callback.error != "cancelado") {
            showError("Não foi possível entrar com a Apple.")
        }
    }
}

@Composable
fun SocialLogin(onSignedIn: () -> Unit, viewModel: SocialLoginViewModel = koinViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Coletado pela tela visível, para o retorno da Apple ser tratado uma vez só.
    LaunchedEffect(Unit) {
        viewModel.appleSignIn.callback.filterNotNull().collect(viewModel::onAppleCallback)
    }
    LaunchedEffect(viewModel.signedIn) {
        if (viewModel.signedIn) onSignedIn()
    }

    SocialButtons(
        enabled = !viewModel.isLoading,
        onGoogle = {
            scope.launch {
                requestGoogleIdToken(context, viewModel::loginWithGoogle, viewModel::showError)
            }
        },
        onApple = {
            if (viewModel.appleSignIn.isConfigured) viewModel.appleSignIn.start(context) else viewModel.appleUnavailable()
        }
    )
    ErrorText(viewModel.errorMessage)
}
