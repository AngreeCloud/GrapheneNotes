package com.angreecloud.theclosedscroll.data

import com.lambdapioneer.argon2kt.Argon2Kt
import com.lambdapioneer.argon2kt.Argon2Mode
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * Small, deliberately boring crypto layer.
 *
 * - Argon2id turns the password into a key-encryption key.
 * - AES-256-GCM wraps the random master key and encrypts each note.
 * - Every blob is nonce + ciphertext (the GCM tag is appended to the ciphertext).
 */
object Crypto {
    const val KEY_BYTES = 32
    const val SALT_BYTES = 16
    const val ARGON2_ITERATIONS = 3
    const val ARGON2_MEMORY_KIB = 64 * 1024
    const val ARGON2_PARALLELISM = 1

    private const val NONCE_BYTES = 12
    private const val TAG_BITS = 128

    private val random = SecureRandom()
    private val argon2 = Argon2Kt()

    fun randomBytes(size: Int): ByteArray = ByteArray(size).also { random.nextBytes(it) }

    fun deriveKey(password: CharArray, salt: ByteArray): ByteArray {
        val passwordBytes = String(password).toByteArray(Charsets.UTF_8)
        return try {
            argon2.hash(
                mode = Argon2Mode.ARGON2_ID,
                password = passwordBytes,
                salt = salt,
                tCostInIterations = ARGON2_ITERATIONS,
                mCostInKibibyte = ARGON2_MEMORY_KIB,
                parallelism = ARGON2_PARALLELISM,
                hashLengthInBytes = KEY_BYTES,
            ).rawHashAsByteArray()
        } finally {
            passwordBytes.fill(0)
        }
    }

    fun encrypt(key: ByteArray, plaintext: ByteArray): ByteArray {
        val nonce = randomBytes(NONCE_BYTES)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.ENCRYPT_MODE,
            SecretKeySpec(key, "AES"),
            GCMParameterSpec(TAG_BITS, nonce),
        )
        return nonce + cipher.doFinal(plaintext)
    }

    fun decrypt(key: ByteArray, blob: ByteArray): ByteArray {
        require(blob.size > NONCE_BYTES) { "Ciphertext is too short" }
        val nonce = blob.copyOfRange(0, NONCE_BYTES)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            SecretKeySpec(key, "AES"),
            GCMParameterSpec(TAG_BITS, nonce),
        )
        return cipher.doFinal(blob, NONCE_BYTES, blob.size - NONCE_BYTES)
    }
}
