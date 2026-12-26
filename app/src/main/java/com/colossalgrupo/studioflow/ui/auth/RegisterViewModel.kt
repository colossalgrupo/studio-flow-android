package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.colossalgrupo.studioflow.domain.repository.AuthRepository

class RegisterViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmation by mutableStateOf("")
    var acceptedTerms by mutableStateOf(false)

    val canSubmit: Boolean
        get() = name.isNotBlank() && email.isNotBlank() && password.isNotEmpty() &&
            confirmation.isNotEmpty() && acceptedTerms && !isLoading

    fun register(onSuccess: (String) -> Unit) {
        val error = passwordError(password, confirmation)
        if (error != null) return showError(error)
        val typed = email.trim()
        submit(
            action = { authRepository.register(name, typed, password) },
            onSuccess = { onSuccess(typed) }
        )
    }
}

fun passwordError(password: String, confirmation: String): String? = when {
    password.length < MIN_PASSWORD_LENGTH -> "A senha precisa de ao menos $MIN_PASSWORD_LENGTH caracteres."
    password != confirmation -> "As senhas não são iguais."
    else -> null
}
