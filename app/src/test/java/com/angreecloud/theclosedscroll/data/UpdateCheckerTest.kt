package com.angreecloud.theclosedscroll.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckerTest {

    @Test
    fun newerPatchIsAnUpdate() {
        assertTrue(UpdateChecker.isNewer("v0.1.1", "0.1.0"))
    }

    @Test
    fun newerMinorIsAnUpdate() {
        assertTrue(UpdateChecker.isNewer("v0.2.0-beta", "0.1.0"))
    }

    @Test
    fun sameVersionIsNotAnUpdate() {
        assertFalse(UpdateChecker.isNewer("v0.1.0", "0.1.0"))
    }

    @Test
    fun prereleaseOfTheSameVersionIsNotAnUpdate() {
        assertFalse(UpdateChecker.isNewer("v0.1.0-beta", "0.1.0"))
    }

    @Test
    fun majorVersionWins() {
        assertTrue(UpdateChecker.isNewer("v1.0.0", "0.9.9"))
    }

    @Test
    fun numericComparisonNotLexicographic() {
        assertTrue(UpdateChecker.isNewer("v0.10.0", "0.9.9"))
    }
}
