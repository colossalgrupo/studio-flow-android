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

fun hasLettersAndDigits(password: String): Boolean =
    password.any(Char::isLetter) && password.any(Char::isDigit)

class NewPasswordViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var password by mutableStateOf("")
    var confirmation by mutableStateOf("")

    val canSubmit: Boolean
        get() = password.isNotEmpty() && confirmation.isNotEmpty() && !isLoading

    fun save(email: String, code: String, onSuccess: () -> Unit) {
        val error = passwordError(password, confirmation)
            ?: if (hasLettersAndDigits(password)) null else "Use letras e números na senha."
        if (error != null) return showError(error)
        submit(action = { authRepository.resetPassword(email, code, password) }, onSuccess = onSuccess)
    }
}
