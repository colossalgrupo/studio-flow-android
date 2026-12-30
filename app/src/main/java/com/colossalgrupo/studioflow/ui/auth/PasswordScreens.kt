package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Check
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.components.AppCard
import com.colossalgrupo.studioflow.ui.components.Hero
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted
import org.koin.androidx.compose.koinViewModel

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onCodeSent: (String) -> Unit,
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    AuthScaffold(
        title = "Recuperar senha",
        onBack = onBack,
        footer = {
            PrimaryButton("Enviar código", viewModel.canSubmit, viewModel.isLoading) { viewModel.send(onCodeSent) }
        }
    ) {
        Hero(
            Icons.Outlined.Lock,
            "Esqueceu a senha?",
            AnnotatedString("Informe o e-mail da conta e enviaremos um código para criar uma nova.")
        )
        AuthField(
            viewModel.email, { viewModel.email = it }, "E-mail", !viewModel.isLoading,
            Icons.Outlined.Email, "voce@exemplo.com", KeyboardType.Email
        )
        ErrorText(viewModel.errorMessage)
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
    AuthScaffold(
        title = "Nova senha",
        onBack = onBack,
        footer = {
            PrimaryButton("Salvar nova senha", viewModel.canSubmit, viewModel.isLoading) {
                viewModel.save(email, code, onSaved)
            }
        }
    ) {
        val enabled = !viewModel.isLoading
        Text(
            "Crie uma senha que você ainda não usa em outros serviços.",
            style = MaterialTheme.typography.bodyMedium,
            color = Muted
        )
        AuthField(
            viewModel.password, { viewModel.password = it }, "Nova senha", enabled,
            Icons.Outlined.Lock, "Mínimo de 8 caracteres", KeyboardType.Password
        )
        AuthField(
            viewModel.confirmation, { viewModel.confirmation = it }, "Repita a nova senha", enabled,
            Icons.Outlined.Lock, "Digite de novo", KeyboardType.Password
        )
        ErrorText(viewModel.errorMessage)
        AppCard {
            Rule("Pelo menos 8 caracteres", viewModel.password.length >= 8)
            Rule("Letras e números", hasLettersAndDigits(viewModel.password))
            Rule("As duas senhas são iguais", viewModel.password.isNotEmpty() && viewModel.password == viewModel.confirmation)
        }
    }
}

@Composable
private fun Rule(text: String, met: Boolean) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Icon(
            Icons.Outlined.Check,
            contentDescription = if (met) "Atendido" else "Pendente",
            tint = if (met) Green else Line,
            modifier = Modifier.size(18.dp)
        )
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}
