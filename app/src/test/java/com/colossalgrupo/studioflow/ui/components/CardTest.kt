package com.colossalgrupo.studioflow.ui.components

import com.colossalgrupo.studioflow.ui.booking.CardForm
import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.YearMonth

class CardTest {
    @Test
    fun maskKeepsCursorInsideTheText() {
        val mask = Mask("###.###.###-##")
        assertEquals("123.456.789-09", mask.apply("12345678909"))
        for (size in 0..11) {
            val result = mask.filter(AnnotatedString("1".repeat(size)))
            val shown = result.text.length
            for (i in 0..size) assert(result.offsetMapping.originalToTransformed(i) in 0..shown)
            for (i in 0..shown) assert(result.offsetMapping.transformedToOriginal(i) in 0..size)
        }
    }

    @Test
    fun formOnlyBecomesARequestWhenValid() {
        val form = CardForm().apply {
            number = "4111111111111111"
            name = "Ana Souza"
            expiry = "1230"
            cvv = "123"
            zip = "40000000"
            addressNumber = "10"
            phone = "71999990000"
        }
        val card = form.toDto(YearMonth.of(2027, 1))!!
        assertEquals(12, card.mesValidade)
        assertEquals(2030, card.anoValidade)
        assertEquals("CardDto(oculto)", card.toString())
        assertNull(form.toDto(YearMonth.of(2031, 1)))
        form.cvv = "1"
        assertNull(form.toDto(YearMonth.of(2027, 1)))
    }
}
