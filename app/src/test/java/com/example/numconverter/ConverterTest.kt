package com.example.numconverter

import org.junit.Assert.assertEquals
import org.junit.Test

class ConverterTest {
    @Test
    fun wholeNumbers() {
        assertEquals("11111111", convert("255", 10, 2))
        assertEquals("377", convert("255", 10, 8))
        assertEquals("FF", convert("255", 10, 16))
        assertEquals("65808", convert("10110", 16, 10))
        assertEquals("0", convert("0", 10, 2))
    }

    @Test
    fun fractions() {
        assertEquals("101.101", convert("5.625", 10, 2))
        assertEquals("5.625", convert("101.101", 2, 10))
        assertEquals("0.8", convert("0.5", 10, 16))
        assertEquals("0.000110011001", convert("0.1", 10, 2))
        assertEquals("5", convert("5.", 10, 2).let { convert(it, 2, 10) })
    }

    @Test
    fun numbersTooBigForALong() {
        val big = "123456789012345678901234567890"
        Base.values().forEach { assertEquals(big, convert(convert(big, 10, it.radix), it.radix, 10)) }
    }
}
