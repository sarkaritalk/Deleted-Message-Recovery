package com.recoverly.app

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.io.File
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.util.UUID
import java.security.KeyStore
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

/** PIN verifier and per-install AES-GCM vault file storage. */
internal object VaultSecurity {
    private const val PREFS = "recoverly_vault"
    private const val KEY_ALIAS = "recoverly_vault_files_v1"
    private const val ITERATIONS = 210_000

    fun hasPin(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).contains("pin_hash")

    fun setPin(context: Context, pin: CharArray) {
        require(pin.size in 4..12 && pin.all(Char::isDigit)) { "PIN must contain 4 to 12 digits." }
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val hash = derive(pin, salt)
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            .putString("pin_salt", Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString("pin_hash", Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()
        pin.fill('\u0000')
    }

    fun verifyPin(context: Context, pin: CharArray): Boolean {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val saltText = prefs.getString("pin_salt", null) ?: return false
        val hashText = prefs.getString("pin_hash", null) ?: return false
        return try {
            val now = System.currentTimeMillis()
            val lockedUntil = prefs.getLong("pin_locked_until", 0L)
            check(now >= lockedUntil) { "Too many incorrect PIN attempts. Try again in ${((lockedUntil - now + 999) / 1000).coerceAtLeast(1)} seconds." }
            val expected = Base64.decode(hashText, Base64.NO_WRAP)
            val actual = derive(pin, Base64.decode(saltText, Base64.NO_WRAP))
            val matches = java.security.MessageDigest.isEqual(expected, actual)
            if (matches) {
                prefs.edit().putInt("pin_failed_attempts", 0).putLong("pin_locked_until", 0L).apply()
            } else {
                val attempts = prefs.getInt("pin_failed_attempts", 0) + 1
                val editor = prefs.edit().putInt("pin_failed_attempts", attempts)
                if (attempts >= 5) editor.putInt("pin_failed_attempts", 0).putLong("pin_locked_until", now + 30_000L)
                editor.apply()
            }
            matches
        } finally { pin.fill('\u0000') }
    }

    fun saveFile(context: Context, name: String, content: ByteArray) {
        val folder = File(context.filesDir, "private-vault").apply { mkdirs() }
        val safeName = name.substringAfterLast('/').substringAfterLast('\\').take(100).ifBlank { "Private file" }
        val payload = ByteArrayOutputStream().use { bytes ->
            DataOutputStream(bytes).use { out ->
                out.writeUTF(safeName)
                out.writeInt(content.size)
                out.write(content)
            }
            bytes.toByteArray()
        }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(payload)
        val output = File(folder, "${UUID.randomUUID()}.rvault")
        output.writeBytes(cipher.iv + encrypted)
    }

    fun files(context: Context): List<String> =
        File(context.filesDir, "private-vault").listFiles()?.filter { it.isFile }?.map { it.name }?.sortedDescending().orEmpty()

    fun displayName(context: Context, storedName: String): String = decryptPayload(context, storedName).first

    fun decryptFile(context: Context, storedName: String): ByteArray = decryptPayload(context, storedName).second

    private fun decryptPayload(context: Context, storedName: String): Pair<String, ByteArray> {
        val folder = File(context.filesDir, "private-vault").canonicalFile
        val file = File(folder, storedName).canonicalFile
        require(file.parentFile == folder)
        val bytes = file.readBytes()
        require(bytes.size > 28) { "Vault file is damaged." }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, bytes.copyOfRange(0, 12)))
        val plain = cipher.doFinal(bytes.copyOfRange(12, bytes.size))
        return DataInputStream(ByteArrayInputStream(plain)).use { input ->
            val name = input.readUTF()
            val size = input.readInt()
            require(size in 0..25_000_000 && size == input.available()) { "Vault file contents are invalid." }
            val content = ByteArray(size)
            input.readFully(content)
            name to content
        }
    }

    fun deleteFile(context: Context, storedName: String) {
        val folder = File(context.filesDir, "private-vault").canonicalFile
        val file = File(folder, storedName).canonicalFile
        require(file.parentFile == folder)
        file.delete()
    }

    private fun key(): SecretKey {
        val store = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true)
            .build())
        return generator.generateKey()
    }

    private fun derive(pin: CharArray, salt: ByteArray): ByteArray {
        val spec = PBEKeySpec(pin, salt, ITERATIONS, 256)
        return try { SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded }
        finally { spec.clearPassword() }
    }
}
