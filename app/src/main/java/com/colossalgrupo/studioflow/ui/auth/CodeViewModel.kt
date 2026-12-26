package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.domain.repository.AuthRepository
import com.colossalgrupo.studioflow.domain.repository.AuthResult
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val RESEND_SECONDS = 45

enum class CodePurpose { SIGN_UP, PASSWORD }

class CodeViewModel(
    private val authRepository: AuthRepository
) : FormViewModel() {

    var code by mutableStateOf("")
        private set

    var secondsToResend by mutableIntStateOf(0)
        private set

    private var countdown: Job? = null

    val canSubmit: Boolean
        get() = code.length == CODE_LENGTH && !isLoading

    init {
        startCountdown()
    }

    fun onCodeChange(value: String) {
        code = value.filter(Char::isDigit).take(CODE_LENGTH)
        errorMessage = null
    }

    fun confirm(purpose: CodePurpose, email: String, onSuccess: (String) -> Unit) {
        if (!canSubmit) return
        val typed = code
        submit(
            action = {
                when (purpose) {
                    CodePurpose.SIGN_UP -> authRepository.confirmEmail(email, typed)
                    CodePurpose.PASSWORD -> authRepository.checkPasswordCode(email, typed)
                }
            },
            onSuccess = { onSuccess(typed) }
        )
    }

    fun resend(purpose: CodePurpose, email: String) {
        if (secondsToResend > 0) return
        startCountdown()
        viewModelScope.launch {
            val result = when (purpose) {
                CodePurpose.SIGN_UP -> authRepository.resendConfirmationCode(email)
                CodePurpose.PASSWORD -> authRepository.requestPasswordCode(email)
            }
            if (result is AuthResult.Failure) showError(result.message)
        }
    }

    private fun startCountdown() {
        countdown?.cancel()
        secondsToResend = RESEND_SECONDS
        countdown = viewModelScope.launch {
            while (secondsToResend > 0) {
                delay(1_000)
                secondsToResend--
            }
        }
    }
}
