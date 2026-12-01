package com.angreecloud.theclosedscroll.data

/**
 * PIN format for new vaults and duress PINs: 4 to 16 digits, nothing else.
 *
 * Unlock keeps a fallback for vaults created by earlier builds, where the
 * password could contain letters.
 */
object PinPolicy {
    const val MIN_LENGTH = 4
    const val MAX_LENGTH = 16

    fun sanitize(input: String): String =
        input.filter { it in '0'..'9' }.take(MAX_LENGTH)

    fun isValid(pin: String): Boolean =
        pin.length in MIN_LENGTH..MAX_LENGTH && pin.all { it in '0'..'9' }
}
