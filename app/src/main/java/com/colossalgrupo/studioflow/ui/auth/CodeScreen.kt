package com.colossalgrupo.studioflow.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.components.Hero
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.Ink
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted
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

    AuthScaffold(
        title = if (signUp) "Confirme seu e-mail" else "Recuperar senha",
        onBack = onBack,
        footer = {
            PrimaryButton("Confirmar código", viewModel.canSubmit, viewModel.isLoading) {
                viewModel.confirm(purpose, email, onConfirmed)
            }
        }
    ) {
        Hero(
            Icons.Outlined.Email,
            "Veja sua caixa de entrada",
            buildAnnotatedString {
                append("Enviamos um código de 6 dígitos para\n")
                withStyle(SpanStyle(color = Ink, fontWeight = FontWeight.Bold)) { append(email) }
            }
        )
        CodeBoxes(viewModel.code, viewModel::onCodeChange, enabled = !viewModel.isLoading)
        ErrorText(viewModel.errorMessage)
        val seconds = viewModel.secondsToResend
        TextButton(
            onClick = { viewModel.resend(purpose, email) },
            enabled = seconds == 0,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        ) {
            if (seconds == 0) {
                Text("Reenviar código")
            } else {
                Text(
                    "Reenviar código em %d:%02d".format(seconds / 60, seconds % 60),
                    style = MaterialTheme.typography.bodyMedium,
                    color = Muted
                )
            }
        }
    }
}

/** Uma casa por dígito; por baixo é um campo só, o que mantém o colar e o teclado numérico. */
@Composable
private fun CodeBoxes(code: String, onChange: (String) -> Unit, enabled: Boolean) {
    BasicTextField(
        value = code,
        onValueChange = onChange,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Código de 6 dígitos" },
        decorationBox = {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(CODE_LENGTH) { index ->
                    val digit = code.getOrNull(index)
                    val shape = RoundedCornerShape(16.dp)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(60.dp)
                            .clip(shape)
                            .background(Color.White)
                            .border(if (digit != null) 2.dp else 1.5.dp, if (digit != null) Green else Line, shape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(digit?.toString().orEmpty(), style = MaterialTheme.typography.headlineSmall)
                    }
                }
            }
        }
    )
}
