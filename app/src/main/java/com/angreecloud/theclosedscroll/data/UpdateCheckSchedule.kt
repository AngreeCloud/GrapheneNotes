package com.angreecloud.theclosedscroll.data

/**
 * Decides when the optional update check may run again.
 *
 * The check is cheap, but GitHub's unauthenticated API is rate-limited, so it
 * runs at most once per cooldown when the app is unlocked or returns to the
 * foreground.
 */
object UpdateCheckSchedule {
    const val COOLDOWN_MS = 5 * 60 * 1000L

    fun isDue(
        enabled: Boolean,
        lastCheckAt: Long,
        now: Long,
        cooldownMs: Long = COOLDOWN_MS,
    ): Boolean {
        if (!enabled) return false
        if (lastCheckAt <= 0L) return true
        return now - lastCheckAt >= cooldownMs
    }
}
