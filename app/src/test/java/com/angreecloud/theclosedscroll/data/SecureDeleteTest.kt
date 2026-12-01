package com.angreecloud.theclosedscroll.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class SecureDeleteTest {

    @Test
    fun overwriteReplacesContentAndKeepsLength() {
        val file = Files.createTempFile("tcs-overwrite", ".bin").toFile()
        try {
            val original = ByteArray(4096) { index -> index.toByte() }
            file.writeBytes(original)

            SecureDelete.overwrite(file, passes = 1)

            assertTrue(file.exists())
            assertEquals(original.size.toLong(), file.length())
            assertFalse(original.contentEquals(file.readBytes()))
        } finally {
            file.delete()
        }
    }

    @Test
    fun shredRemovesTheFile() {
        val file = Files.createTempFile("tcs-shred", ".bin").toFile()
        file.writeBytes(ByteArray(1024) { 7 })

        SecureDelete.shred(file)

        assertFalse(file.exists())
    }

    @Test
    fun shredIgnoresAMissingFile() {
        val file = File(System.getProperty("java.io.tmpdir"), "tcs-missing-${System.nanoTime()}")
        assertFalse(file.exists())

        SecureDelete.shred(file)

        assertFalse(file.exists())
    }

    @Test
    fun overwriteWithZeroPassesLeavesTheFileUntouched() {
        val file = Files.createTempFile("tcs-no-pass", ".bin").toFile()
        try {
            val original = "keep me".toByteArray()
            file.writeBytes(original)

            SecureDelete.overwrite(file, passes = 0)

            assertTrue(original.contentEquals(file.readBytes()))
        } finally {
            file.delete()
        }
    }
}
