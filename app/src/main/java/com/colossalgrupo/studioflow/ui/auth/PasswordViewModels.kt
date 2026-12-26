package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.colossalgrupo.studioflow.domain.repository.AuthRepository

class ForgotPasswordViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var email by mutableStateOf("")

    val canSubmit: Boolean
        get() = email.isNotBlank() && !isLoading

    fun send(onSuccess: (String) -> Unit) {
        val typed = email.trim()
        submit(action = { authRepository.requestPasswordCode(typed) }, onSuccess = { onSuccess(typed) })
    }
}

class NewPasswordViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var password by mutableStateOf("")
    var confirmation by mutableStateOf("")

    val canSubmit: Boolean
        get() = password.isNotEmpty() && confirmation.isNotEmpty() && !isLoading

    fun save(email: String, code: String, onSuccess: () -> Unit) {
        val error = passwordError(password, confirmation)
        if (error != null) return showError(error)
        submit(action = { authRepository.resetPassword(email, code, password) }, onSuccess = onSuccess)
    }
}
