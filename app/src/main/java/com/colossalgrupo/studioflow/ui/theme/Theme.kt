package com.colossalgrupo.studioflow.ui.theme

import android.app.Activity
import android.view.View
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Colors = lightColorScheme(
    primary = Green,
    onPrimary = Color.White,
    primaryContainer = GreenSoft,
    onPrimaryContainer = GreenDeep,
    secondary = Green,
    secondaryContainer = GreenSoft,
    onSecondaryContainer = GreenDeep,
    background = Background,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Color(0xFFE8EEEA),
    onSurfaceVariant = Muted,
    surfaceContainerLow = Color.White,
    surfaceContainer = Color.White,
    surfaceContainerHigh = Color.White,
    outline = Color(0xFFB5C3BA),
    outlineVariant = Line,
    error = Danger,
    errorContainer = DangerSoft
)

/** O design do app é claro; não há variante escura. */
@Composable
fun StudioScheduleTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = Colors, typography = StudioScheduleTypography, content = content)
}

/** Telas verdes visíveis agora. Na troca de tela, a nova entra antes de a anterior sair. */
private var greenScreens = 0

private fun applyStatusIcons(view: View) {
    val window = (view.context as? Activity)?.window ?: return
    WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = greenScreens == 0
}

/** Em telas com o topo verde, o relógio e os ícones do sistema ficam brancos. */
@Composable
fun LightStatusIcons() {
    val view = LocalView.current
    DisposableEffect(view) {
        greenScreens++
        applyStatusIcons(view)
        onDispose {
            greenScreens--
            applyStatusIcons(view)
        }
    }
}
