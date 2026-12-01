package com.angreecloud.theclosedscroll.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PinPolicyTest {

    @Test
    fun sanitizeDropsNonDigits() {
        assertEquals("1234", PinPolicy.sanitize("12ab34"))
        assertEquals("1234", PinPolicy.sanitize("1 2-3_4"))
        assertEquals("", PinPolicy.sanitize("secret"))
    }

    @Test
    fun sanitizeTruncatesAtSixteenDigits() {
        assertEquals("1".repeat(16), PinPolicy.sanitize("1".repeat(40)))
    }

    @Test
    fun acceptsFourToSixteenDigits() {
        assertTrue(PinPolicy.isValid("1234"))
        assertTrue(PinPolicy.isValid("1".repeat(16)))
    }

    @Test
    fun rejectsOutOfRangeOrNonDigits() {
        assertFalse(PinPolicy.isValid("123"))
        assertFalse(PinPolicy.isValid("1".repeat(17)))
        assertFalse(PinPolicy.isValid("test1234"))
        assertFalse(PinPolicy.isValid(""))
    }
}
