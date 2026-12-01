package com.angreecloud.theclosedscroll.data

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class UpdateCheckScheduleTest {

    @Test
    fun disabledNeverRuns() {
        assertFalse(UpdateCheckSchedule.isDue(enabled = false, lastCheckAt = 0L, now = 1_000L))
    }

    @Test
    fun firstCheckRunsImmediately() {
        assertTrue(UpdateCheckSchedule.isDue(enabled = true, lastCheckAt = 0L, now = 1_000L))
    }

    @Test
    fun waitsOutTheCooldown() {
        val last = 1_000_000L
        val cooldown = UpdateCheckSchedule.COOLDOWN_MS

        assertFalse(UpdateCheckSchedule.isDue(true, last, last + cooldown - 1))
        assertTrue(UpdateCheckSchedule.isDue(true, last, last + cooldown))
        assertTrue(UpdateCheckSchedule.isDue(true, last, last + cooldown + 60_000L))
    }

    @Test
    fun customCooldownIsRespected() {
        assertFalse(UpdateCheckSchedule.isDue(true, 10_000L, 10_500L, cooldownMs = 1_000L))
        assertTrue(UpdateCheckSchedule.isDue(true, 10_000L, 11_000L, cooldownMs = 1_000L))
    }
}
