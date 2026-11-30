package com.angreecloud.theclosedscroll.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONObject
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class BiometricEnvelope(val iv: ByteArray, val data: ByteArray)

/**
 * Wraps the vault master key with a hardware-backed Keystore key that requires
 * user authentication for every use. The password always remains the fallback.
 */
object BiometricVault {
    private const val ALIAS = "tcs_biometric_key"
    private const val FILE_NAME = "biometric.json"
    private const val TAG_BITS = 128

    fun hasEnvelope(context: Context): Boolean = file(context).exists()

    fun clear(context: Context) {
        file(context).delete()
        runCatching {
            val store = keyStore()
            if (store.containsAlias(ALIAS)) store.deleteEntry(ALIAS)
        }
    }

    fun readEnvelope(context: Context): BiometricEnvelope? = runCatching {
        val json = JSONObject(file(context).readText())
        BiometricEnvelope(
            iv = Base64.decode(json.getString("iv"), Base64.NO_WRAP),
            data = Base64.decode(json.getString("data"), Base64.NO_WRAP),
        )
    }.getOrNull()

    fun writeEnvelope(context: Context, cipher: Cipher, masterKey: ByteArray) {
        val ciphertext = cipher.doFinal(masterKey)
        val json = JSONObject()
            .put("v", 1)
            .put("iv", Base64.encodeToString(cipher.iv, Base64.NO_WRAP))
            .put("data", Base64.encodeToString(ciphertext, Base64.NO_WRAP))
        file(context).writeText(json.toString())
    }

    fun encryptCipher(): Cipher {
        val key = getOrCreateKey()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.ENCRYPT_MODE, key)
        }
    }

    fun decryptCipher(iv: ByteArray): Cipher {
        val key = getOrCreateKey()
        return Cipher.getInstance("AES/GCM/NoPadding").apply {
            init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        }
    }

    private fun getOrCreateKey(): SecretKey {
        val store = keyStore()
        (store.getEntry(ALIAS, null) as? KeyStore.SecretKeyEntry)?.let { return it.secretKey }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT,
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setUserAuthenticationRequired(true)
                .setInvalidatedByBiometricEnrollment(true)
                .build(),
        )
        return generator.generateKey()
    }

    private fun keyStore(): KeyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }

    private fun file(context: Context) = File(context.filesDir, FILE_NAME)
}
