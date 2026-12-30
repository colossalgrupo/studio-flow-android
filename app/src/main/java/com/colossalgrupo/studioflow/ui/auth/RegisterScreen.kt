package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import com.colossalgrupo.studioflow.ui.theme.Muted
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
        Text(
            "Leva menos de um minuto. Enviaremos um código para o seu e-mail.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted
        )
        AuthField(viewModel.name, { viewModel.name = it }, "Nome completo", enabled, Icons.Outlined.Person, "Seu nome")
        AuthField(
            viewModel.email, { viewModel.email = it }, "E-mail", enabled,
            Icons.Outlined.Email, "voce@exemplo.com", KeyboardType.Email
        )
        AuthField(
            viewModel.password, { viewModel.password = it }, "Senha", enabled,
            Icons.Outlined.Lock, "Mínimo de 8 caracteres", KeyboardType.Password
        )
        TermsCheckbox(viewModel.acceptedTerms) { viewModel.acceptedTerms = it }
        ErrorText(viewModel.errorMessage)
        PrimaryButton("Criar conta", viewModel.canSubmit, viewModel.isLoading) { viewModel.register(onCodeSent) }
        OrDivider("ou")
        SocialLogin(onSignedIn)
    }
}
