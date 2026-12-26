package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import org.koin.androidx.compose.koinViewModel

@Composable
fun CodeScreen(
    purpose: CodePurpose,
    email: String,
    onBack: () -> Unit,
    onConfirmed: (String) -> Unit,
    viewModel: CodeViewModel = koinViewModel()
) {
    val signUp = purpose == CodePurpose.SIGN_UP

    AuthScaffold(title = if (signUp) "Confirme seu e-mail" else "Digite o código", onBack = onBack) {
        Text("Enviamos um código de 6 dígitos para $email.")
        OutlinedTextField(
            value = viewModel.code,
            onValueChange = viewModel::onCodeChange,
            label = { Text(if (signUp) "Código de confirmação" else "Código de recuperação") },
            singleLine = true,
            enabled = !viewModel.isLoading,
            textStyle = MaterialTheme.typography.headlineMedium.copy(textAlign = TextAlign.Center, letterSpacing = 8.sp),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )
        Text("O código vale por 15 minutos.", style = MaterialTheme.typography.bodySmall)
        TextButton(onClick = { viewModel.resend(purpose, email) }, enabled = viewModel.secondsToResend == 0) {
            Text(
                if (viewModel.secondsToResend == 0) "Reenviar código" else "Reenviar em ${viewModel.secondsToResend} s"
            )
        }
        ErrorText(viewModel.errorMessage)
        PrimaryButton(
            text = if (signUp) "Ativar minha conta" else "Validar código",
            enabled = viewModel.canSubmit,
            loading = viewModel.isLoading
        ) { viewModel.confirm(purpose, email, onConfirmed) }
    }
}
