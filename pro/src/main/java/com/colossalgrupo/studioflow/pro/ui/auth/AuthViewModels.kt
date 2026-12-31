package com.colossalgrupo.studioflow.pro.ui.auth

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.colossalgrupo.studioflow.pro.data.ProRepository
import com.colossalgrupo.studioflow.pro.data.remote.ApiException
import com.colossalgrupo.studioflow.pro.data.remote.PrimeiroAcessoDto
import kotlinx.coroutines.launch

/** Estado comum dos formulários: carregando e mensagem de erro. */
abstract class FormViewModel : ViewModel() {

    var isLoading by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        protected set

    /** [onStatus] devolve true quando a tela já tratou aquele status. */
    protected fun <T> submit(
        action: suspend () -> Result<T>,
        onStatus: (Int) -> Boolean = { false },
        onSuccess: (T) -> Unit
    ) {
        if (isLoading) return
        isLoading = true
        errorMessage = null
        viewModelScope.launch {
            val result = action()
            isLoading = false
            result.fold(onSuccess) { error ->
                if (!(error is ApiException && onStatus(error.status))) errorMessage = error.message
            }
        }
    }
}

class FirstAccessViewModel(private val repository: ProRepository) : FormViewModel() {
    fun confirm(email: String, code: String, onValid: (PrimeiroAcessoDto) -> Unit, onInvalidCode: () -> Unit) =
        submit(
            action = { repository.primeiroAcesso(email.trim(), code) },
            // 400 aqui é código usado, vencido ou de outro e-mail.
            onStatus = { if (it == 400) onInvalidCode(); it == 400 },
            onSuccess = onValid
        )
}

class CreatePasswordViewModel(private val repository: ProRepository) : FormViewModel() {
    fun create(
        email: String,
        code: String,
        password: String,
        repeated: String,
        onCreated: (name: String) -> Unit,
        onInvalidCode: () -> Unit
    ) {
        passwordProblem(password, repeated)?.let {
            errorMessage = it
            return
        }
        submit(
            action = { repository.criarSenha(email, code, password) },
            onStatus = { if (it == 400) onInvalidCode(); it == 400 },
            onSuccess = onCreated
        )
    }
}

class LoginViewModel(private val repository: ProRepository) : FormViewModel() {
    fun login(email: String, password: String, onSignedIn: () -> Unit, onAccessEnded: () -> Unit) =
        submit(
            action = { repository.login(email.trim(), password) },
            onStatus = { if (it == 403) onAccessEnded(); it == 403 },
            onSuccess = { onSignedIn() }
        )
}

class ForgotPasswordViewModel(private val repository: ProRepository) : FormViewModel() {
    fun send(email: String, onSent: (String) -> Unit) = submit(
        action = { repository.pedirCodigoSenha(email.trim()) },
        onSuccess = { onSent(email.trim()) }
    )
}

class NewPasswordViewModel(private val repository: ProRepository) : FormViewModel() {
    fun save(email: String, code: String, password: String, repeated: String, onSaved: () -> Unit) {
        passwordProblem(password, repeated)?.let {
            errorMessage = it
            return
        }
        submit(action = { repository.redefinirSenha(email, code, password) }, onSuccess = { onSaved() })
    }
}
