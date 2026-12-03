package com.recoverly.app

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

internal data class CapturedMessage(
    val id: Long,
    val appName: String,
    val capturedAt: Long,
    val title: String,
    val body: String
)

/** Local-only store. Message text is encrypted before it is written to SQLite. */
internal class LocalNotificationStore(context: Context) :
    SQLiteOpenHelper(context.applicationContext, "recoverly_local.db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE notifications (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                app_name TEXT NOT NULL,
                package_name TEXT NOT NULL,
                captured_at INTEGER NOT NULL,
                title_enc TEXT NOT NULL,
                body_enc TEXT NOT NULL
            )""".trimIndent()
        )
        db.execSQL("CREATE INDEX idx_notifications_time ON notifications(captured_at DESC)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        // Keep existing records; schema migrations will be added with future versions.
    }

    fun save(appName: String, packageName: String, capturedAt: Long, title: String, body: String) {
        // NotificationListenerService may receive repeated updates for the same notification.
        // Compare the small set sharing the same package/timestamp after decrypting locally.
        val duplicate = readableDatabase.query(
            "notifications",
            arrayOf("title_enc", "body_enc"),
            "package_name=? AND captured_at=?",
            arrayOf(packageName, capturedAt.toString()),
            null, null, null, "20"
        ).use { cursor ->
            var found = false
            while (cursor.moveToNext() && !found) {
                val savedTitle = runCatching { LocalRecordCrypto.decrypt(cursor.getString(0)) }.getOrNull()
                val savedBody = runCatching { LocalRecordCrypto.decrypt(cursor.getString(1)) }.getOrNull()
                found = savedTitle == title && savedBody == body
            }
            found
        }
        if (duplicate) return

        val db = writableDatabase
        val values = ContentValues().apply {
            put("app_name", appName)
            put("package_name", packageName)
            put("captured_at", capturedAt)
            put("title_enc", LocalRecordCrypto.encrypt(title))
            put("body_enc", LocalRecordCrypto.encrypt(body))
        }
        db.insert("notifications", null, values)

        // Keep storage bounded without running a full cleanup on every notification.
        val count = db.compileStatement("SELECT COUNT(*) FROM notifications").simpleQueryForLong()
        if (count > 10_000 && count % 100L == 0L) {
            db.execSQL(
                "DELETE FROM notifications WHERE id NOT IN " +
                    "(SELECT id FROM notifications ORDER BY captured_at DESC, id DESC LIMIT 10000)"
            )
        }
    }

    /** Permanently removes all locally captured notification records. */
    fun clearAll() {
        writableDatabase.delete("notifications", null, null)
    }

    fun exportAll(): List<CapturedMessage> = latest(100000)

    /** Imports only after the archive has been authenticated and decrypted. */
    fun importRecords(records: List<CapturedMessage>): Int {
        val known = latest(100000).map { "${it.appName}| ${it.capturedAt}| ${it.title}| ${it.body}" }.toHashSet()
        val newRecords = records.filter { known.add("${it.appName}| ${it.capturedAt}| ${it.title}| ${it.body}") }
        val db = writableDatabase
        db.beginTransaction()
        try {
            newRecords.forEach { row ->
                val values = ContentValues().apply {
                    put("app_name", row.appName)
                    put("package_name", "restored")
                    put("captured_at", row.capturedAt)
                    put("title_enc", LocalRecordCrypto.encrypt(row.title))
                    put("body_enc", LocalRecordCrypto.encrypt(row.body))
                }
                db.insert("notifications", null, values)
            }
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        return newRecords.size
    }

    fun latest(limit: Int = 100): List<CapturedMessage> {
        val records = mutableListOf<CapturedMessage>()
        readableDatabase.query(
            "notifications",
            arrayOf("id", "app_name", "captured_at", "title_enc", "body_enc"),
            null, null, null, null, "captured_at DESC", limit.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                val title = runCatching { LocalRecordCrypto.decrypt(cursor.getString(3)) }.getOrDefault("Protected message")
                val body = runCatching { LocalRecordCrypto.decrypt(cursor.getString(4)) }.getOrDefault("This record could not be opened on this device.")
                records += CapturedMessage(
                    cursor.getLong(0), cursor.getString(1), cursor.getLong(2), title, body
                )
            }
        }
        return records
    }
}
