package com.colossalgrupo.studioflow.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

/**
 * Mostra os dígitos dentro de um formato, como "###.###.###-##", sem mudar o que é guardado.
 * Cada "#" é um dígito; os outros caracteres entram antes do dígito seguinte.
 */
class Mask(private val pattern: String) : VisualTransformation {

    fun apply(digits: String): String = buildString {
        var next = 0
        for (symbol in pattern) {
            if (next == digits.length) break
            if (symbol == '#') append(digits[next++]) else append(symbol)
        }
        append(digits.substring(next))
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val masked = apply(text.text)
        val slots = pattern.indices.filter { pattern[it] == '#' }
        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) =
                if (offset == 0) 0 else (slots.getOrNull(offset - 1)?.plus(1) ?: masked.length).coerceAtMost(masked.length)

            override fun transformedToOriginal(offset: Int) =
                slots.count { it < offset }.coerceAtMost(text.length)
        }
        return TransformedText(AnnotatedString(masked), mapping)
    }
}
