package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.components.BrandLogo
import org.koin.androidx.compose.koinViewModel

@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    onRegister: () -> Unit,
    onForgotPassword: () -> Unit,
    onEmailNotVerified: (String) -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    LaunchedEffect(viewModel.signedIn) {
        if (viewModel.signedIn) onSignedIn()
    }

    AuthScaffold(title = "Entrar") {
        BrandLogo(Modifier.align(Alignment.CenterHorizontally), width = 140.dp)
        Text("Agende e pague seu horário.")
        SocialLogin(onSignedIn)
        AuthField(viewModel.email, viewModel::onEmailChange, "E-mail", !viewModel.isLoading, KeyboardType.Email)
        AuthField(viewModel.password, viewModel::onPasswordChange, "Senha", !viewModel.isLoading, KeyboardType.Password)
        ErrorText(viewModel.errorMessage)
        TextButton(onClick = onForgotPassword) { Text("Esqueci minha senha") }
        PrimaryButton("Entrar", viewModel.canSubmit, viewModel.isLoading) { viewModel.login(onEmailNotVerified) }
        TextButton(onClick = onRegister, modifier = Modifier.fillMaxWidth()) {
            Text("Não tem conta? Criar conta", textAlign = TextAlign.Center)
        }
    }
}
