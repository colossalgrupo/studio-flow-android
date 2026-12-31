package com.colossalgrupo.studioflow.pro.ui.auth

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

const val MIN_PASSWORD = 8
const val MAX_PASSWORD = 72
const val INVITE_CODE_LENGTH = 8
const val RESET_CODE_LENGTH = 6

private val EMAIL = Regex("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")

fun validEmail(value: String) = EMAIL.matches(value.trim())

/** O código do convite como é guardado: 8 letras e números, sem traço nem espaço. */
fun cleanInviteCode(typed: String) = typed.filter { it.isLetterOrDigit() }.uppercase().take(INVITE_CODE_LENGTH)

/** Mostra o código como no e-mail, XXXX-XXXX. */
object InviteCodeTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        val shown = if (raw.length > 4) raw.take(4) + "-" + raw.drop(4) else raw
        val offsets = object : OffsetMapping {
            override fun originalToTransformed(offset: Int) = if (offset > 4) offset + 1 else offset
            override fun transformedToOriginal(offset: Int) = if (offset > 4) offset - 1 else offset
        }
        return TransformedText(AnnotatedString(shown), offsets)
    }
}

/** Mensagem do que falta na senha nova, ou null quando ela pode ser enviada. */
fun passwordProblem(password: String, repeated: String): String? = when {
    password.length < MIN_PASSWORD -> "A senha precisa de pelo menos $MIN_PASSWORD caracteres."
    password.length > MAX_PASSWORD -> "A senha pode ter no máximo $MAX_PASSWORD caracteres."
    password != repeated -> "As senhas não são iguais."
    else -> null
}
