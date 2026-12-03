package com.recoverly.app

import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/** Portable password-encrypted archive. Never stores the user's passphrase. */
internal object BackupArchive {
    private val magic = "RLYBACKUP1".toByteArray(Charsets.US_ASCII)
    private const val ITERATIONS = 210_000
    private const val MAX_ARCHIVE_BYTES = 50_000_000

    fun export(records: List<CapturedMessage>, passphrase: CharArray): ByteArray {
        require(passphrase.size >= 8) { "Use at least 8 characters for the backup password." }
        val payloadBytes = ByteArrayOutputStream().use { bytes ->
            DataOutputStream(bytes).use { out ->
                out.writeInt(records.size)
                records.forEach { row ->
                    out.writeUTF(row.appName)
                    out.writeLong(row.capturedAt)
                    out.writeUTF(row.title)
                    out.writeUTF(row.body)
                }
            }
            bytes.toByteArray()
        }
        val salt = ByteArray(16).also(SecureRandom()::nextBytes)
        val iv = ByteArray(12).also(SecureRandom()::nextBytes)
        val key = derive(passphrase, salt)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(128, iv))
        val encrypted = cipher.doFinal(payloadBytes)
        val archive = ByteArrayOutputStream().use { bytes ->
            DataOutputStream(bytes).use { out ->
                out.write(magic)
                out.writeInt(ITERATIONS)
                out.writeInt(salt.size); out.write(salt)
                out.writeInt(iv.size); out.write(iv)
                out.writeInt(encrypted.size); out.write(encrypted)
            }
            bytes.toByteArray()
        }
        require(archive.size <= MAX_ARCHIVE_BYTES) { "Backup is too large to export safely." }
        return archive
    }

    fun restore(archive: ByteArray, passphrase: CharArray): List<CapturedMessage> {
        require(archive.size in 1..MAX_ARCHIVE_BYTES) { "Backup file size is invalid." }
        require(passphrase.size >= 8) { "Enter the backup password." }
        return DataInputStream(ByteArrayInputStream(archive)).use { input ->
            val header = ByteArray(magic.size); input.readFully(header)
            require(header.contentEquals(magic)) { "This is not a Recoverly backup file." }
            val iterations = input.readInt()
            require(iterations in 100_000..1_000_000) { "Unsupported backup security settings." }
            val saltLength = input.readInt(); require(saltLength == 16)
            val salt = ByteArray(saltLength); input.readFully(salt)
            val ivLength = input.readInt(); require(ivLength == 12)
            val iv = ByteArray(ivLength); input.readFully(iv)
            val encryptedLength = input.readInt()
            require(encryptedLength in 16..MAX_ARCHIVE_BYTES) { "Backup file size is invalid." }
            val encrypted = ByteArray(encryptedLength); input.readFully(encrypted)
            require(input.available() == 0) { "Backup file contains unexpected trailing data." }
            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(Cipher.DECRYPT_MODE, derive(passphrase, salt, iterations), GCMParameterSpec(128, iv))
            val plain = cipher.doFinal(encrypted)
            DataInputStream(ByteArrayInputStream(plain)).use { data ->
                val count = data.readInt()
                require(count in 0..100_000) { "Backup record count is invalid." }
                val rows = ArrayList<CapturedMessage>(count)
                repeat(count) { index ->
                    rows += CapturedMessage(
                        id = -(index + 1L),
                        appName = data.readUTF(),
                        capturedAt = data.readLong(),
                        title = data.readUTF(),
                        body = data.readUTF()
                    )
                }
                require(data.available() == 0) { "Backup contents are invalid." }
                rows
            }
        }
    }

    private fun derive(passphrase: CharArray, salt: ByteArray, iterations: Int = ITERATIONS): SecretKeySpec {
        val spec = PBEKeySpec(passphrase, salt, iterations, 256)
        return try {
            val raw = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
            SecretKeySpec(raw, "AES")
        } finally {
            spec.clearPassword()
            passphrase.fill('\u0000')
        }
    }
}
