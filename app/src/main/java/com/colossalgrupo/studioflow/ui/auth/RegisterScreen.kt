package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import org.koin.androidx.compose.koinViewModel

@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onCodeSent: (String) -> Unit,
    onSignedIn: () -> Unit,
    viewModel: RegisterViewModel = koinViewModel()
) {
    val enabled = !viewModel.isLoading

    AuthScaffold(title = "Criar conta", onBack = onBack) {
        SocialLogin(onSignedIn)
        AuthField(viewModel.name, { viewModel.name = it }, "Nome completo", enabled)
        AuthField(viewModel.email, { viewModel.email = it }, "E-mail", enabled, KeyboardType.Email)
        AuthField(viewModel.password, { viewModel.password = it }, "Senha (mínimo de 8 caracteres)", enabled, KeyboardType.Password)
        AuthField(viewModel.confirmation, { viewModel.confirmation = it }, "Confirmar senha", enabled, KeyboardType.Password)
        TermsCheckbox(viewModel.acceptedTerms) { viewModel.acceptedTerms = it }
        ErrorText(viewModel.errorMessage)
        PrimaryButton("Criar conta", viewModel.canSubmit, viewModel.isLoading) { viewModel.register(onCodeSent) }
    }
}
