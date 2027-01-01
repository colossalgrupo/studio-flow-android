package com.colossalgrupo.studioflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.colossalgrupo.studioflow.ui.theme.BrandGradient
import com.colossalgrupo.studioflow.ui.theme.Danger
import com.colossalgrupo.studioflow.ui.theme.DangerSoft
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.GreenSoft
import com.colossalgrupo.studioflow.ui.theme.Ink
import com.colossalgrupo.studioflow.ui.theme.Line
import com.colossalgrupo.studioflow.ui.theme.Muted

enum class ButtonKind { PRIMARY, SECONDARY, TEXT, DANGER }

@Composable
fun AppButton(
    text: String,
    modifier: Modifier = Modifier,
    kind: ButtonKind = ButtonKind.PRIMARY,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    loading: Boolean = false,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    val content = when (kind) {
        ButtonKind.PRIMARY -> Color.White
        ButtonKind.SECONDARY -> Ink
        ButtonKind.TEXT -> Green
        ButtonKind.DANGER -> Danger
    }
    val active = enabled && !loading
    val background = when (kind) {
        ButtonKind.PRIMARY -> Modifier.background(BrandGradient, shape, alpha = if (active || loading) 1f else .45f)
        ButtonKind.SECONDARY -> Modifier.background(Color.White, shape).border(1.5.dp, Line, shape)
        ButtonKind.TEXT -> Modifier
        ButtonKind.DANGER -> Modifier.background(DangerSoft, shape)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = if (kind == ButtonKind.TEXT) 48.dp else 56.dp)
            .then(
                if (kind == ButtonKind.PRIMARY && active) {
                    Modifier.shadow(8.dp, shape, ambientColor = Green, spotColor = Green)
                } else {
                    Modifier
                }
            )
            .clip(shape)
            .then(background)
            .clickable(enabled = active, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(22.dp), color = content, strokeWidth = 2.5.dp)
        } else {
            if (icon != null) Icon(icon, contentDescription = null, tint = content, modifier = Modifier.size(20.dp))
            Text(text, style = MaterialTheme.typography.labelLarge, color = content, textAlign = TextAlign.Center)
        }
    }
}

@Composable
fun AppCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    padding: Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(6.dp, shape, ambientColor = Color(0x220E3C20), spotColor = Color(0x330E3C20))
            .clip(shape)
            .background(Color.White)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(padding),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        content = content
    )
}

@Composable
fun TopBar(title: String, onBack: (() -> Unit)?) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) BackButton(onBack) else Box(Modifier.size(44.dp))
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        Box(Modifier.size(44.dp))
    }
}

@Composable
fun BackButton(onBack: () -> Unit) {
    Surface(shape = RoundedCornerShape(15.dp), color = Color.White, shadowElevation = 4.dp) {
        IconButton(onClick = onBack, modifier = Modifier.size(44.dp)) {
            Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, contentDescription = "Voltar")
        }
    }
}

/** Tela com barra de título, miolo rolável e ações fixas no rodapé. */
@Composable
fun AppScreen(
    title: String,
    onBack: (() -> Unit)? = null,
    footer: (@Composable ColumnScope.() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).imePadding()) {
        TopBar(title, onBack)
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                // Sem rodapé, é o conteúdo que precisa ficar acima da barra de navegação.
                .then(if (footer == null) Modifier.navigationBarsPadding() else Modifier)
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            content = content
        )
        if (footer != null) Footer(footer)
    }
}

@Composable
fun Footer(content: @Composable ColumnScope.() -> Unit) {
    Surface(shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp), color = Color.White, shadowElevation = 16.dp) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = content
        )
    }
}

@Composable
fun AppField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    keyboardType: KeyboardType = KeyboardType.Text,
    icon: ImageVector? = null,
    placeholder: String = "",
    transformation: VisualTransformation = VisualTransformation.None
) {
    var visible by rememberSaveable { mutableStateOf(false) }
    val password = keyboardType == KeyboardType.Password
    Column(modifier, verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            singleLine = true,
            enabled = enabled,
            placeholder = { Text(placeholder, color = Muted, maxLines = 1, overflow = TextOverflow.Ellipsis) },
            leadingIcon = icon?.let { { Icon(it, contentDescription = null, tint = Muted) } },
            trailingIcon = if (password) {
                {
                    IconButton(onClick = { visible = !visible }) {
                        Icon(
                            if (visible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (visible) "Ocultar senha" else "Mostrar senha",
                            tint = Muted
                        )
                    }
                }
            } else {
                null
            },
            visualTransformation = if (password && !visible) PasswordVisualTransformation() else transformation,
            keyboardOptions = KeyboardOptions(
                keyboardType = keyboardType,
                capitalization = if (keyboardType == KeyboardType.Text) {
                    KeyboardCapitalization.Words
                } else {
                    KeyboardCapitalization.None
                }
            ),
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                unfocusedBorderColor = Line,
                unfocusedContainerColor = Color.White,
                focusedContainerColor = Color.White,
                disabledContainerColor = Color.White
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun Badge(text: String, color: Color = Green, background: Color = GreenSoft) {
    Text(
        text,
        modifier = Modifier.clip(CircleShape).background(background).padding(horizontal = 10.dp, vertical = 5.dp),
        style = MaterialTheme.typography.labelSmall,
        color = color
    )
}

@Composable
fun IconTile(icon: ImageVector, color: Color = Green, background: Color = GreenSoft, size: Dp = 46.dp) {
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(background),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(size / 2))
    }
}

/** Iniciais no lugar da foto, que o cadastro não tem. */
@Composable
fun Initials(name: String, size: Dp = 52.dp) {
    val initials = name.trim().split(" ").filter { it.isNotEmpty() }
        .let { if (it.size > 1) listOf(it.first(), it.last()) else it }
        .joinToString("") { it.take(1).uppercase() }
    Box(
        modifier = Modifier.size(size).clip(RoundedCornerShape(size / 3)).background(GreenSoft),
        contentAlignment = Alignment.Center
    ) {
        Text(initials, style = MaterialTheme.typography.titleSmall, color = Green)
    }
}

@Composable
fun LineItem(label: String, value: String) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = Muted)
        Text(value, Modifier.weight(1f), style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.End)
    }
}

@Composable
fun NavRow(icon: ImageVector, text: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        IconTile(icon, size = 40.dp)
        Text(text, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, contentDescription = null, tint = Muted)
    }
}

/** Tela de resultado: símbolo, título, explicação e ações. Com [success], o selo verde em degradê. */
@Composable
fun ResultScreen(
    icon: ImageVector,
    title: String,
    message: String,
    color: Color = Green,
    background: Color = GreenSoft,
    success: Boolean = false,
    extra: @Composable ColumnScope.() -> Unit = {},
    actions: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding().navigationBarsPadding().padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).fillMaxWidth().heightIn(min = maxHeight),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp, Alignment.CenterVertically)
            ) {
                if (success) {
                    Box(Modifier.size(148.dp).clip(CircleShape).background(GreenSoft), contentAlignment = Alignment.Center) {
                        Box(Modifier.size(108.dp).clip(CircleShape).background(BrandGradient), contentAlignment = Alignment.Center) {
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(52.dp))
                        }
                    }
                } else {
                    Box(Modifier.size(108.dp).clip(CircleShape).background(background), contentAlignment = Alignment.Center) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(52.dp))
                    }
                }
                Text(title, style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                Text(message, style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
                extra()
            }
        }
        actions()
    }
}

/** Topo ilustrado das telas de código e senha. */
@Composable
fun Hero(icon: ImageVector, title: String, message: AnnotatedString) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        IconTile(icon, size = 96.dp)
        Text(title, Modifier.padding(top = 8.dp), style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
        Text(message, style = MaterialTheme.typography.bodyLarge, color = Muted, textAlign = TextAlign.Center)
    }
}

@Composable
fun Loading(modifier: Modifier = Modifier) {
    Box(modifier.fillMaxWidth().padding(48.dp), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

@Composable
fun ErrorBlock(message: String, onRetry: () -> Unit) {
    AppCard {
        Text(message, style = MaterialTheme.typography.bodyMedium)
        AppButton("Tentar novamente", kind = ButtonKind.SECONDARY, onClick = onRetry)
    }
}

/** Barra de abas com o topo arredondado; a aba atual ganha a pílula verde. */
@Composable
fun BottomTabs(tabs: List<Pair<String, ImageVector>>, selected: Int, onSelect: (Int) -> Unit) {
    Surface(shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp), color = Color.White, shadowElevation = 14.dp) {
        Row(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(start = 12.dp, end = 12.dp, top = 10.dp, bottom = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround
        ) {
            tabs.forEachIndexed { index, (label, icon) ->
                val on = index == selected
                val color = if (on) Green else Muted
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .selectable(selected = on, role = Role.Tab) { onSelect(index) }
                        .defaultMinSize(minWidth = 84.dp, minHeight = 48.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        Modifier.clip(CircleShape).background(if (on) GreenSoft else Color.Transparent)
                            .padding(horizontal = 18.dp, vertical = 4.dp)
                    ) {
                        Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(22.dp))
                    }
                    Text(label, style = MaterialTheme.typography.labelSmall, color = color)
                }
            }
        }
    }
}
