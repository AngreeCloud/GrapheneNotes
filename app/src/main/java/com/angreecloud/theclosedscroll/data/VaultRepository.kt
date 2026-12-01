package com.angreecloud.theclosedscroll.data

import android.content.Context
import android.util.Base64
import com.angreecloud.theclosedscroll.model.Note
import org.json.JSONObject
import java.io.File

/**
 * File-based vault.
 *
 * vault.json holds the salt, Argon2 parameters and the master key wrapped by the
 * password-derived key. Each note is its own envelope: a random note key wrapped
 * by the master key, plus the note JSON encrypted with that note key.
 *
 * duress_vault.json holds the same master key wrapped by an optional duress PIN.
 * Entering the duress PIN shreds every note and then unlocks the same vault, so
 * notes written afterwards are readable with the real PIN.
 */
class VaultRepository(context: Context) {
    private val filesDir = context.filesDir
    private val vaultFile = File(filesDir, "vault.json")
    private val duressVaultFile = File(filesDir, "duress_vault.json")
    private val notesDir = File(filesDir, "notes").apply { mkdirs() }
    private val legacyDuressNotesDir = File(filesDir, "notes_duress")

    private var masterKey: ByteArray? = null

    fun hasVault(): Boolean = synchronized(this) { vaultFile.exists() }

    fun isUnlocked(): Boolean = synchronized(this) { masterKey != null }

    @Synchronized
    fun createVault(password: CharArray): Result<Unit> = runCatching {
        require(!vaultFile.exists()) { "A vault already exists." }
        require(PinPolicy.isValid(String(password))) { "Use 4–16 digits." }

        val mk = writeVaultFile(vaultFile, password)
        masterKey?.fill(0)
        masterKey = mk
    }

    @Synchronized
    fun createDuressVault(password: CharArray): Result<Unit> = runCatching {
        require(vaultFile.exists()) { "Create the main vault first." }
        val mk = masterKey ?: throw IllegalStateException("Unlock the vault first.")
        require(PinPolicy.isValid(String(password))) { "Use 4–16 digits." }
        require(tryUnlock(vaultFile, password) == null) {
            "Choose a duress PIN that differs from your vault PIN."
        }

        // Both PINs wrap the same master key, so they open the same vault.
        writeVaultEnvelope(duressVaultFile, password, mk, version = 2)

        // Notes from the old separate-note-space duress mode are unreachable now.
        legacyDuressNotesDir.listFiles()?.forEach { file -> SecureDelete.shred(file) }
        legacyDuressNotesDir.delete()
    }

    @Synchronized
    fun changePassword(current: CharArray, newPassword: CharArray): Result<Unit> = runCatching {
        val mk = masterKey ?: throw IllegalStateException("Unlock the vault first.")
        require(PinPolicy.isValid(String(newPassword))) { "Use 4–16 digits." }
        require(!newPassword.contentEquals(current)) { "Choose a new PIN." }

        val currentKey = tryUnlock(vaultFile, current)
            ?: throw IllegalArgumentException("Wrong PIN.")
        try {
            require(currentKey.contentEquals(mk)) { "Wrong PIN." }
            require(tryUnlock(duressVaultFile, newPassword) == null) {
                "Choose a PIN that differs from your duress PIN."
            }
            // The master key stays the same, so notes and biometrics keep working.
            writeVaultEnvelope(vaultFile, newPassword, mk)
        } finally {
            currentKey.fill(0)
        }
    }

    @Synchronized
    fun unlock(password: CharArray): Result<Unit> = runCatching {
        val normal = tryUnlock(vaultFile, password)
        if (normal != null) {
            masterKey?.fill(0)
            masterKey = normal
            return@runCatching
        }

        val duress = tryUnlock(duressVaultFile, password)
        if (duress != null) {
            if (!hasCurrentDuressFormat()) {
                // 1.1.0 stored a separate key that cannot open this vault. The
                // duress PIN has to be set again from the real vault.
                duress.fill(0)
                throw IllegalArgumentException("Duress PIN needs to be set again")
            }
            wipeNotes()
            masterKey?.fill(0)
            masterKey = duress
            return@runCatching
        }

        throw IllegalArgumentException("Wrong PIN")
    }

    private fun hasCurrentDuressFormat(): Boolean = runCatching {
        JSONObject(duressVaultFile.readText()).optInt("v", 1) >= 2
    }.getOrDefault(false)

    private fun wipeNotes() {
        notesDir.listFiles()?.forEach { file -> SecureDelete.shred(file) }
        notesDir.delete()
        File(filesDir, "vault.json.tmp").delete()
    }

    @Synchronized
    fun masterKeyCopy(): ByteArray? = masterKey?.copyOf()

    @Synchronized
    fun unlockWithMasterKey(masterKeyBytes: ByteArray): List<Note> {
        masterKey?.fill(0)
        masterKey = masterKeyBytes.copyOf()
        masterKeyBytes.fill(0)
        return loadNotes()
    }

    @Synchronized
    fun lock() {
        masterKey?.fill(0)
        masterKey = null
    }

    @Synchronized
    fun loadNotes(): List<Note> {
        val mk = masterKey ?: return emptyList()
        if (!notesDir.exists()) return emptyList()

        return notesDir.listFiles { file -> file.extension == "enc" }
            ?.sortedByDescending { it.lastModified() }
            ?.mapNotNull { file -> readNote(mk, file) }
            ?: emptyList()
    }

    private fun readNote(mk: ByteArray, file: File): Note? = runCatching {
        val envelope = JSONObject(file.readText())
        val noteKey = Crypto.decrypt(mk, unb64(envelope.getString("key")))
        try {
            val plain = Crypto.decrypt(noteKey, unb64(envelope.getString("data")))
            val obj = JSONObject(String(plain, Charsets.UTF_8))
            val tableJson = obj.optJSONArray("table")
            val table = buildList {
                if (tableJson != null) {
                    for (i in 0 until tableJson.length()) {
                        val row = tableJson.optJSONArray(i) ?: continue
                        add(
                            buildList {
                                for (j in 0 until row.length()) add(row.optString(j, ""))
                            },
                        )
                    }
                }
            }
            Note(
                id = obj.getString("id"),
                title = obj.optString("title"),
                body = obj.optString("body"),
                folder = obj.optString("folder", "Journal"),
                edited = obj.optString("edited", ""),
                table = table,
            )
        } finally {
            noteKey.fill(0)
        }
    }.getOrNull()

    @Synchronized
    fun saveNote(note: Note) {
        val mk = masterKey ?: error("Vault is locked.")
        val noteKey = Crypto.randomBytes(Crypto.KEY_BYTES)
        try {
            val tableJson = org.json.JSONArray()
            note.table.forEach { row -> tableJson.put(org.json.JSONArray(row)) }

            val payload = JSONObject()
                .put("id", note.id)
                .put("title", note.title)
                .put("body", note.body)
                .put("folder", note.folder)
                .put("edited", note.edited)
                .put("table", tableJson)
                .toString()

            val envelope = JSONObject()
                .put("v", 1)
                .put("key", b64(Crypto.encrypt(mk, noteKey)))
                .put("data", b64(Crypto.encrypt(noteKey, payload.toByteArray(Charsets.UTF_8))))

            writeAtomic(File(notesDir, "${note.id}.enc"), envelope.toString())
        } finally {
            noteKey.fill(0)
        }
    }

    @Synchronized
    fun deleteNote(note: Note) {
        val file = File(notesDir, "${note.id}.enc")
        val tmp = File(notesDir, "${note.id}.enc.tmp")
        SecureDelete.shred(file)
        tmp.delete()
    }

    private fun writeVaultFile(target: File, password: CharArray): ByteArray {
        val mk = Crypto.randomBytes(Crypto.KEY_BYTES)
        writeVaultEnvelope(target, password, mk)
        return mk
    }

    private fun writeVaultEnvelope(
        target: File,
        password: CharArray,
        mk: ByteArray,
        version: Int = 1,
    ) {
        val salt = Crypto.randomBytes(Crypto.SALT_BYTES)
        val kek = Crypto.deriveKey(password, salt)
        try {
            val wrapped = Crypto.encrypt(kek, mk)
            val json = JSONObject()
                .put("v", version)
                .put("salt", b64(salt))
                .put("t", Crypto.ARGON2_ITERATIONS)
                .put("m", Crypto.ARGON2_MEMORY_KIB)
                .put("p", Crypto.ARGON2_PARALLELISM)
                .put("key", b64(wrapped))
            writeAtomic(target, json.toString())
        } finally {
            kek.fill(0)
        }
    }

    private fun tryUnlock(file: File, password: CharArray): ByteArray? {
        if (!file.exists()) return null
        return runCatching {
            val json = JSONObject(file.readText())
            val salt = unb64(json.getString("salt"))
            val kek = Crypto.deriveKey(password, salt)
            try {
                Crypto.decrypt(kek, unb64(json.getString("key")))
            } finally {
                kek.fill(0)
            }
        }.getOrNull()
    }

    private fun writeAtomic(target: File, content: String) {
        target.parentFile?.mkdirs()
        val tmp = File(target.parentFile, "${target.name}.tmp")
        tmp.writeText(content)
        if (!tmp.renameTo(target)) {
            tmp.copyTo(target, overwrite = true)
            tmp.delete()
        }
    }

    private fun b64(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun unb64(value: String): ByteArray = Base64.decode(value, Base64.NO_WRAP)
}
