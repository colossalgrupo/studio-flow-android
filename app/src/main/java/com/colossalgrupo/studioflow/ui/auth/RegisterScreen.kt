package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .toggleable(
                    value = viewModel.acceptedTerms,
                    onValueChange = { viewModel.acceptedTerms = it },
                    role = Role.Checkbox
                )
        ) {
            Checkbox(checked = viewModel.acceptedTerms, onCheckedChange = null)
            Text("Tenho 18 anos ou mais e aceito os Termos de Uso e a Política de Privacidade", Modifier.padding(start = 12.dp, top = 12.dp, bottom = 12.dp))
        }
        ErrorText(viewModel.errorMessage)
        PrimaryButton("Criar conta", viewModel.canSubmit, viewModel.isLoading) { viewModel.register(onCodeSent) }
    }
}
