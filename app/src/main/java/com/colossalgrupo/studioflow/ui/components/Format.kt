package com.colossalgrupo.studioflow.ui.components

import com.colossalgrupo.studioflow.R
import java.text.NumberFormat
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

val PtBr = Locale("pt", "BR")

fun money(value: Double): String = NumberFormat.getCurrencyInstance(PtBr).format(value)

fun dayAndTime(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, dd/MM 'às' HH:mm", PtBr))
        .replaceFirstChar { it.uppercase() }

/** Ex.: "Ter, 29/12". */
fun day(iso: String): String =
    LocalDateTime.parse(iso).format(DateTimeFormatter.ofPattern("EEE, dd/MM", PtBr))
        .replace(".", "")
        .replaceFirstChar { it.uppercase() }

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
