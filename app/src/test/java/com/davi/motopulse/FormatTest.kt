package com.davi.motopulse

import com.davi.motopulse.logic.MAX_KM
import com.davi.motopulse.logic.parseWholeNumber
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class FormatTest {
    @Test
    fun `parses plain and grouped whole numbers`() {
        assertEquals(12_500L, parseWholeNumber("12500", MAX_KM))
        assertEquals(12_500L, parseWholeNumber(" 12.500 ", MAX_KM))
        assertEquals(1_250_000L, parseWholeNumber("1,250,000", MAX_KM))
        assertEquals(0L, parseWholeNumber("0", MAX_KM))
    }

    @Test
    fun `rejects decimals instead of multiplying them`() {
        assertNull(parseWholeNumber("12,5", MAX_KM))
        assertNull(parseWholeNumber("1000.50", MAX_KM))
    }

    @Test
    fun `rejects negative empty and out of range input`() {
        assertNull(parseWholeNumber("-5", MAX_KM))
        assertNull(parseWholeNumber("", MAX_KM))
        assertNull(parseWholeNumber("10000000", MAX_KM))
        assertNull(parseWholeNumber("99999999999999999999", MAX_KM))
    }
}
