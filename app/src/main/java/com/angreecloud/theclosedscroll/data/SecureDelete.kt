package com.angreecloud.theclosedscroll.data

import java.io.File
import java.io.FileOutputStream
import java.security.SecureRandom

/**
 * Best-effort secure delete.
 *
 * Overwrites the file with random bytes before unlinking it. On flash storage the
 * controller may keep old blocks, so the real guarantee in the vault is
 * crypto-shredding: the per-note key lives inside the file and is overwritten with it.
 */
object SecureDelete {
    fun overwrite(file: File, passes: Int = 3, random: SecureRandom = SecureRandom()) {
        if (!file.exists() || passes <= 0) return
        val length = file.length()
        if (length <= 0) return

        repeat(passes) {
            FileOutputStream(file, false).use { out ->
                val buffer = ByteArray(8192)
                var remaining = length
                while (remaining > 0) {
                    random.nextBytes(buffer)
                    val count = minOf(buffer.size.toLong(), remaining).toInt()
                    out.write(buffer, 0, count)
                    remaining -= count
                }
                out.flush()
                out.fd.sync()
            }
        }
    }

    fun shred(file: File, passes: Int = 3, random: SecureRandom = SecureRandom()) {
        overwrite(file, passes, random)
        file.delete()
    }
}
