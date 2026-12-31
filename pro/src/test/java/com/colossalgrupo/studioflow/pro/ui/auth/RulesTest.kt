package com.colossalgrupo.studioflow.pro.ui.auth

import androidx.compose.ui.text.AnnotatedString
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class RulesTest {

    @Test
    fun `invite code is cleaned as typed or pasted`() {
        assertEquals("AB23CD45", cleanInviteCode(" ab23-cd45 "))
        assertEquals("AB23CD45", cleanInviteCode("ab23cd45extra"))
    }

    @Test
    fun `invite code is shown in two groups with a valid cursor mapping`() {
        for (code in listOf("", "AB2", "AB23", "AB23C", "AB23CD45")) {
            val shown = InviteCodeTransformation.filter(AnnotatedString(code))
            for (offset in 0..code.length) {
                val moved = shown.offsetMapping.originalToTransformed(offset)
                assert(moved in 0..shown.text.length)
                assertEquals(offset, shown.offsetMapping.transformedToOriginal(moved))
            }
        }
        assertEquals("AB23-CD45", InviteCodeTransformation.filter(AnnotatedString("AB23CD45")).text.text)
    }

    @Test
    fun `password must have the server limits and match`() {
        assertNotNull(passwordProblem("1234567", "1234567"))
        assertNotNull(passwordProblem("a".repeat(73), "a".repeat(73)))
        assertNotNull(passwordProblem("12345678", "12345679"))
        assertNull(passwordProblem("12345678", "12345678"))
    }
}
