package com.recoverly.app

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Assert.assertTrue
import org.junit.Test

class BackupArchiveTest {
    private val records = listOf(
        CapturedMessage(1L, "WhatsApp", 1_765_000_000_000L, "Family group", "Dinner at 8"),
        CapturedMessage(2L, "Telegram", 1_765_000_000_100L, "Updates", "Build is ready")
    )

    @Test
    fun exportAndImportRoundTrip() {
        val archive = BackupArchive.export(records, "strong-passphrase".toCharArray())
        val restored = BackupArchive.restore(archive, "strong-passphrase".toCharArray())
        assertEquals(records.map { listOf(it.appName, it.capturedAt, it.title, it.body) },
            restored.map { listOf(it.appName, it.capturedAt, it.title, it.body) })
    }

    @Test
    fun wrongPasswordIsRejected() {
        val archive = BackupArchive.export(records, "correct-passphrase".toCharArray())
        assertThrows(Exception::class.java) {
            BackupArchive.restore(archive, "incorrect-passphrase".toCharArray())
        }
    }

    @Test
    fun modifiedArchiveIsRejected() {
        val archive = BackupArchive.export(records, "strong-passphrase".toCharArray())
        archive[archive.lastIndex] = (archive.last().toInt() xor 0x01).toByte()
        assertThrows(Exception::class.java) {
            BackupArchive.restore(archive, "strong-passphrase".toCharArray())
        }
    }

    @Test
    fun passphrasesAreClearedAfterCryptographicUse() {
        val exportPassword = "strong-passphrase".toCharArray()
        val archive = BackupArchive.export(records, exportPassword)
        assertTrue(exportPassword.all { it == '\u0000' })

        val restorePassword = "strong-passphrase".toCharArray()
        BackupArchive.restore(archive, restorePassword)
        assertTrue(restorePassword.all { it == '\u0000' })
    }

    @Test
    fun trailingArchiveDataIsRejected() {
        val archive = BackupArchive.export(records, "strong-passphrase".toCharArray()) + byteArrayOf(0x01)
        assertThrows(Exception::class.java) {
            BackupArchive.restore(archive, "strong-passphrase".toCharArray())
        }
    }
}
