package com.colossalgrupo.studioflow.pro.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.pro.R
import com.colossalgrupo.studioflow.pro.ui.PRIVACY_URL
import com.colossalgrupo.studioflow.pro.ui.TERMS_URL
import com.colossalgrupo.studioflow.pro.ui.components.AppButton
import com.colossalgrupo.studioflow.pro.ui.components.AppField
import com.colossalgrupo.studioflow.pro.ui.components.AppScreen
import com.colossalgrupo.studioflow.pro.ui.components.ButtonKind
import com.colossalgrupo.studioflow.pro.ui.theme.Background
import com.colossalgrupo.studioflow.pro.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.pro.ui.theme.Muted
import com.colossalgrupo.studioflow.pro.ui.theme.Teal
import com.colossalgrupo.studioflow.pro.ui.theme.TealOnDark
import org.koin.androidx.compose.koinViewModel

/** Tela de entrada, com o cabeçalho na cor da marca. [bottom] fica encostado no fim da tela. */
@Composable
private fun BrandScreen(
    title: String,
    subtitle: String,
    bottom: @Composable ColumnScope.() -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(BrandGradient).imePadding()) {
        Column(
            modifier = Modifier.statusBarsPadding().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.padding(bottom = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(painterResource(R.drawable.ic_logo_mark_white), contentDescription = null, modifier = Modifier.size(34.dp))
                Text("Studio Schedulle · Profissional", style = MaterialTheme.typography.titleSmall, color = Color.White)
            }
            Text(title, style = MaterialTheme.typography.headlineMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = TealOnDark)
        }
        BoxWithConstraints(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Background)
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .fillMaxWidth()
                    .heightIn(min = maxHeight)
                    .navigationBarsPadding()
                    .padding(24.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp), content = content)
                Column(horizontalAlignment = Alignment.CenterHorizontally, content = bottom)
            }
        }
    }
}

@Composable
private fun ErrorText(message: String?) {
    if (message != null) {
        Text(message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun EmailField(value: String, onChange: (String) -> Unit, enabled: Boolean) = AppField(
    value,
    onChange,
    "E-mail",
    enabled = enabled,
    keyboardType = KeyboardType.Email,
    icon = Icons.Outlined.Email,
    placeholder = "voce@exemplo.com"
)

@Composable
private fun PasswordField(value: String, onChange: (String) -> Unit, label: String, enabled: Boolean) = AppField(
    value,
    onChange,
    label,
    enabled = enabled,
    keyboardType = KeyboardType.Password,
    icon = Icons.Outlined.Lock
)

@Composable
fun FirstAccessScreen(
    onValid: (email: String, code: String, establishment: String) -> Unit,
    onInvalidCode: () -> Unit,
    viewModel: FirstAccessViewModel = koinViewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    var code by rememberSaveable { mutableStateOf("") }
    BrandScreen(
        title = "Primeiro acesso",
        subtitle = "Use o e-mail e o código que você recebeu do estabelecimento.",
        bottom = {
            Text(
                "Ainda não recebeu o convite? Peça ao responsável pelo estabelecimento.",
                style = MaterialTheme.typography.bodySmall,
                color = Muted
            )
        }
    ) {
        EmailField(email, { email = it }, !viewModel.isLoading)
        AppField(
            code,
            { code = cleanInviteCode(it) },
            "Código de acesso",
            enabled = !viewModel.isLoading,
            keyboardType = KeyboardType.Ascii,
            icon = Icons.Outlined.Key,
            placeholder = "XXXX-XXXX",
            transformation = InviteCodeTransformation
        )
        ErrorText(viewModel.errorMessage)
        AppButton(
            "Continuar",
            enabled = validEmail(email) && code.length == INVITE_CODE_LENGTH,
            loading = viewModel.isLoading
        ) {
            viewModel.confirm(email, code, { onValid(email.trim(), code, it.estabelecimento) }, onInvalidCode)
        }
    }
}

@Composable
fun CreatePasswordScreen(
    email: String,
    code: String,
    onBack: () -> Unit,
    onCreated: (name: String) -> Unit,
    onInvalidCode: () -> Unit,
    viewModel: CreatePasswordViewModel = koinViewModel()
) {
    var password by rememberSaveable { mutableStateOf("") }
    var repeated by rememberSaveable { mutableStateOf("") }
    var accepted by rememberSaveable { mutableStateOf(false) }
    AppScreen("Crie sua senha", onBack) {
        Text(
            "Nas próximas vezes você entra com seu e-mail e esta senha.",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted
        )
        PasswordField(password, { password = it }, "Senha (mínimo de $MIN_PASSWORD caracteres)", !viewModel.isLoading)
        PasswordField(repeated, { repeated = it }, "Repita a senha", !viewModel.isLoading)
        TermsCheckbox(accepted) { accepted = it }
        ErrorText(viewModel.errorMessage)
        AppButton(
            "Criar senha e entrar",
            enabled = accepted && password.isNotEmpty() && repeated.isNotEmpty(),
            loading = viewModel.isLoading
        ) {
            viewModel.create(email, code, password, repeated, onCreated, onInvalidCode)
        }
    }
}

@Composable
private fun TermsCheckbox(checked: Boolean, onChange: (Boolean) -> Unit) {
    val link = TextLinkStyles(SpanStyle(color = Teal, textDecoration = TextDecoration.Underline))
    val text = buildAnnotatedString {
        append("Aceito os ")
        withLink(LinkAnnotation.Url(TERMS_URL, link)) { append("Termos") }
        append(" e a ")
        withLink(LinkAnnotation.Url(PRIVACY_URL, link)) { append("Privacidade") }
        append(".")
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .toggleable(value = checked, onValueChange = onChange, role = Role.Checkbox)
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(text, Modifier.padding(start = 10.dp), style = MaterialTheme.typography.bodySmall, color = Muted)
    }
}

@Composable
fun LoginScreen(
    onSignedIn: () -> Unit,
    onForgotPassword: () -> Unit,
    onFirstAccess: () -> Unit,
    onAccessEnded: () -> Unit,
    viewModel: LoginViewModel = koinViewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    BrandScreen(
        title = "Bom trabalho hoje",
        subtitle = "Entre para ver sua agenda.",
        bottom = { AppButton("Recebeu um convite? Primeiro acesso", kind = ButtonKind.TEXT, onClick = onFirstAccess) }
    ) {
        EmailField(email, { email = it }, !viewModel.isLoading)
        PasswordField(password, { password = it }, "Senha", !viewModel.isLoading)
        AppButton("Esqueci minha senha", kind = ButtonKind.TEXT, onClick = onForgotPassword)
        ErrorText(viewModel.errorMessage)
        AppButton("Entrar", enabled = validEmail(email) && password.isNotEmpty(), loading = viewModel.isLoading) {
            viewModel.login(email, password, onSignedIn, onAccessEnded)
        }
    }
}

@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    onCodeSent: (String) -> Unit,
    viewModel: ForgotPasswordViewModel = koinViewModel()
) {
    var email by rememberSaveable { mutableStateOf("") }
    AppScreen("Esqueceu a senha?", onBack) {
        Text(
            "Informe seu e-mail e enviaremos um código para criar uma senha nova.",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted
        )
        EmailField(email, { email = it }, !viewModel.isLoading)
        ErrorText(viewModel.errorMessage)
        AppButton("Enviar código", enabled = validEmail(email), loading = viewModel.isLoading) {
            viewModel.send(email, onCodeSent)
        }
    }
}

@Composable
fun NewPasswordScreen(
    email: String,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    viewModel: NewPasswordViewModel = koinViewModel()
) {
    var code by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var repeated by rememberSaveable { mutableStateOf("") }
    AppScreen("Nova senha", onBack) {
        Text(
            "Se $email tiver acesso, o código de $RESET_CODE_LENGTH números chega em instantes.",
            style = MaterialTheme.typography.bodyLarge,
            color = Muted
        )
        AppField(
            code,
            { typed -> code = typed.filter(Char::isDigit).take(RESET_CODE_LENGTH) },
            "Código",
            enabled = !viewModel.isLoading,
            keyboardType = KeyboardType.Number,
            icon = Icons.Outlined.Key
        )
        PasswordField(password, { password = it }, "Senha nova", !viewModel.isLoading)
        PasswordField(repeated, { repeated = it }, "Repita a senha", !viewModel.isLoading)
        ErrorText(viewModel.errorMessage)
        AppButton(
            "Salvar senha",
            enabled = code.length == RESET_CODE_LENGTH && password.isNotEmpty() && repeated.isNotEmpty(),
            loading = viewModel.isLoading
        ) {
            viewModel.save(email, code, password, repeated, onSaved)
        }
    }
}
