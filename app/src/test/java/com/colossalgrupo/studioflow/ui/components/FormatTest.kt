package com.colossalgrupo.studioflow.ui.components

import com.colossalgrupo.studioflow.data.remote.dto.OpeningDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDateTime

class FormatTest {
    // 29/12/2026 é uma terça-feira.
    private val tuesday = listOf(OpeningDto("TERCA", "09:00:00", "20:00:00"))

    private fun at(hour: Int, minute: Int = 0) = LocalDateTime.of(2026, 12, 29, hour, minute)

    @Test
    fun openingLabelFollowsTodaysPeriods() {
        assertEquals("Aberto até 20h", openingLabel(tuesday, at(9)))
        assertEquals("Fechado agora", openingLabel(tuesday, at(20)))
        assertEquals("Fechado agora", openingLabel(tuesday, at(8, 59)))
        assertEquals("Aberto até 18h30", openingLabel(listOf(OpeningDto("TERCA", "09:00", "18:30")), at(10)))
        assertNull(openingLabel(emptyList(), at(10)))
    }

    @Test
    fun durationAndShortPrice() {
        assertEquals("45 min", duration(45))
        assertEquals("1h", duration(60))
        assertEquals("1h15", duration(75))
        assertEquals("R$ 55", moneyShort(55.0))
        assertEquals(money(39.9), moneyShort(39.9))
    }
}
