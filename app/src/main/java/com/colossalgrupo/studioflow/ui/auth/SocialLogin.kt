package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class SocialLoginViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var signedIn by mutableStateOf(false)
        private set

    fun loginWithGoogle(idToken: String) {
        submit(action = { authRepository.loginWithGoogle(idToken) }, onSuccess = { signedIn = true })
    }
}

@Composable
fun SocialLogin(onSignedIn: () -> Unit, viewModel: SocialLoginViewModel = koinViewModel()) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    LaunchedEffect(viewModel.signedIn) {
        if (viewModel.signedIn) onSignedIn()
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
