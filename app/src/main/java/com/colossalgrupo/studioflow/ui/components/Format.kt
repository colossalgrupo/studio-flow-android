package com.colossalgrupo.studioflow.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccessibilityNew
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ContentCut
import androidx.compose.material.icons.outlined.Face
import androidx.compose.material.icons.outlined.PanTool
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.colossalgrupo.studioflow.R
import com.colossalgrupo.studioflow.data.remote.dto.OpeningDto
import com.colossalgrupo.studioflow.ui.theme.Amber
import com.colossalgrupo.studioflow.ui.theme.AmberSoft
import com.colossalgrupo.studioflow.ui.theme.Green
import com.colossalgrupo.studioflow.ui.theme.GreenSoft
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

val PtBr = Locale("pt", "BR")

fun money(value: Double): String = NumberFormat.getCurrencyInstance(PtBr).format(value)

/** "R$ 55" quando o valor é redondo, como nas listas do protótipo. */
fun moneyShort(value: Double): String =
    if (value % 1.0 == 0.0) "R$ ${value.toInt()}" else money(value)

/** Ex.: "45 min", "1h", "1h15". */
fun duration(minutes: Int): String = when {
    minutes < 60 -> "$minutes min"
    minutes % 60 == 0 -> "${minutes / 60}h"
    else -> "${minutes / 60}h%02d".format(minutes % 60)
}

fun dayAndTime(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, dd/MM 'às' HH:mm", PtBr))
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }

/** Ex.: "Ter, 29/12". */
fun day(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, dd/MM", PtBr))
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }

/** Ex.: "Ter, 29 dez". */
fun dayAndMonth(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, d MMM", PtBr))
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }

/** Ex.: "Ter, 29/12/2026". */
fun fullDay(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, dd/MM/yyyy", PtBr))
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }

/** Selo de funcionamento de agora; nulo quando o estabelecimento não informou horários. */
fun openingLabel(periods: List<OpeningDto>, now: LocalDateTime = LocalDateTime.now()): String? {
    if (periods.isEmpty()) return null
    val today = listOf("SEGUNDA", "TERCA", "QUARTA", "QUINTA", "SEXTA", "SABADO", "DOMINGO")[now.dayOfWeek.value - 1]
    val current = periods.firstOrNull {
        it.diaSemana == today &&
            !now.toLocalTime().isBefore(LocalTime.parse(it.horaInicio)) &&
            now.toLocalTime().isBefore(LocalTime.parse(it.horaFim))
    } ?: return "Fechado agora"
    val end = LocalTime.parse(current.horaFim)
    return "Aberto até ${end.hour}h" + if (end.minute == 0) "" else "%02d".format(end.minute)
}

fun categoryIcon(category: String): ImageVector = when (category) {
    "BARBEARIA" -> Icons.Outlined.ContentCut
    "MANICURE", "PODOLOGIA", "MASSOTERAPIA" -> Icons.Outlined.PanTool
    "ESTUDIO_PILATES", "PERSONAL_TRAINER" -> Icons.Outlined.AccessibilityNew
    "TRANCISTA" -> Icons.Outlined.Face
    else -> Icons.Outlined.AutoAwesome
}

/** Cor do ícone e do fundo de cada categoria na agenda. */
fun categoryColors(category: String): Pair<Color, Color> = when (category) {
    "MANICURE", "PODOLOGIA" -> Color(0xFFB4385C) to Color(0xFFFBE7EC)
    "ESTUDIO_PILATES", "PERSONAL_TRAINER" -> Color(0xFF3D6FD1) to Color(0xFFE3ECFB)
    "TRANCISTA" -> Amber to AmberSoft
    else -> Green to GreenSoft
}

fun time(iso: String): String = LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("HH:mm"))

fun distance(meters: Float): String =
    if (meters < 1000) "${(meters / 10).toInt() * 10} m" else String.format(PtBr, "%.1f km", meters / 1000)

fun categoryLabel(category: String): String = when (category) {
    "BARBEARIA" -> "Barbearia"
    "PERSONAL_TRAINER" -> "Personal trainer"
    "ESTUDIO_PILATES" -> "Pilates"
    "MANICURE" -> "Manicure"
    "PODOLOGIA" -> "Podologia"
    "MASSOTERAPIA" -> "Massoterapia"
    "TRANCISTA" -> "Tranças"
    else -> "Outros"
}

fun categoryCover(category: String): Int = when (category) {
    "BARBEARIA" -> R.drawable.cover_barber
    "MANICURE", "PODOLOGIA" -> R.drawable.cover_nails
    "TRANCISTA" -> R.drawable.cover_braid
    else -> R.drawable.cover_pilates
}
