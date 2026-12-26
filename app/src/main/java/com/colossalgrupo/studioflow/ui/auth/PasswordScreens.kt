package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import org.koin.androidx.compose.koinViewModel

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onCodeSent: (String) -> Unit,
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    AuthScaffold(title = "Recuperar senha", onBack = onBack) {
        Text("Informe o e-mail da sua conta. Se ele estiver cadastrado, você recebe um código.")
        AuthField(viewModel.email, { viewModel.email = it }, "E-mail", !viewModel.isLoading, KeyboardType.Email)
        ErrorText(viewModel.errorMessage)
        PrimaryButton("Enviar código", viewModel.canSubmit, viewModel.isLoading) { viewModel.send(onCodeSent) }
    }
}

@Composable
fun NewPasswordScreen(
    email: String,
    code: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: NewPasswordViewModel = koinViewModel()
) {
    AuthScaffold(title = "Nova senha", onBack = onBack) {
        val enabled = !viewModel.isLoading
        AuthField(viewModel.password, { viewModel.password = it }, "Nova senha (mínimo de 8 caracteres)", enabled, KeyboardType.Password)
        AuthField(viewModel.confirmation, { viewModel.confirmation = it }, "Confirmar nova senha", enabled, KeyboardType.Password)
        Text("Ao salvar, os outros aparelhos conectados saem da conta.")
        ErrorText(viewModel.errorMessage)
        PrimaryButton("Salvar nova senha", viewModel.canSubmit, viewModel.isLoading) {
            viewModel.save(email, code, onSaved)
        }
    }
}
