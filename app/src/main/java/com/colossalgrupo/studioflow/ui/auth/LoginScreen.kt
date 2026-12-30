package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.theme.Muted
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

    BrandScaffold(
        title = "Que bom te ver",
        subtitle = "Entre para agendar o seu horário.",
        bottom = {
            Row(
                Modifier.fillMaxWidth().padding(top = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ainda não tem conta?", style = MaterialTheme.typography.bodyMedium, color = Muted)
                TextButton(onClick = onRegister) { Text("Criar conta") }
            }
        }
    ) {
        SocialLogin(onSignedIn)
        OrDivider("ou entre com e-mail")
        AuthField(
            viewModel.email, viewModel::onEmailChange, "E-mail", !viewModel.isLoading,
            Icons.Outlined.Email, "voce@exemplo.com", KeyboardType.Email
        )
        AuthField(
            viewModel.password, viewModel::onPasswordChange, "Senha", !viewModel.isLoading,
            Icons.Outlined.Lock, "Sua senha", KeyboardType.Password
        )
        ErrorText(viewModel.errorMessage)
        TextButton(onClick = onForgotPassword, modifier = Modifier.align(Alignment.End)) { Text("Esqueci minha senha") }
        PrimaryButton("Entrar", viewModel.canSubmit, viewModel.isLoading) { viewModel.login(onEmailNotVerified) }
    }
}
