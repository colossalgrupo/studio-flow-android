package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthResult
import kotlinx.coroutines.launch

const val MIN_PASSWORD_LENGTH = 8
const val CODE_LENGTH = 6

/** Estado comum dos formulários de autenticação: carregando e mensagem de erro. */
abstract class FormViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        protected set

    protected fun submit(
        action: suspend () -> AuthResult,
        onEmailNotVerified: () -> Unit = {},
        onTermsRequired: () -> Unit = {},
        onSuccess: () -> Unit
    ) {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = action()
            isLoading = false
            when (result) {
                AuthResult.Success -> onSuccess()
                AuthResult.EmailNotVerified -> onEmailNotVerified()
                AuthResult.TermsRequired -> onTermsRequired()
                is AuthResult.Failure -> errorMessage = result.message
            }
        }
    }

    fun showError(message: String) {
        errorMessage = message
    }
}
