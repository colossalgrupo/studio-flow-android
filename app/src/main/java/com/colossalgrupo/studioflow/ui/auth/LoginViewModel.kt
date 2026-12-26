package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import kotlinx.coroutines.launch

class LoginViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var email by mutableStateOf("")
        private set

    var password by mutableStateOf("")
        private set

    var signedIn by mutableStateOf(false)
        private set

    val canSubmit: Boolean
        get() = email.isNotBlank() && password.isNotBlank() && !isLoading

    fun onEmailChange(value: String) {
        email = value
        errorMessage = null
    }

    fun onPasswordChange(value: String) {
        password = value
        errorMessage = null
    }

    fun login(onEmailNotVerified: (String) -> Unit) {
        if (!canSubmit) return
        val typed = email.trim()
        submit(
            action = { authRepository.login(typed, password) },
            onEmailNotVerified = {
                viewModelScope.launch { authRepository.resendConfirmationCode(typed) }
                onEmailNotVerified(typed)
            },
            onSuccess = { signedIn = true }
        )
    }
}
