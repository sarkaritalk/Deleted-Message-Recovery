package com.recoverly.app

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Captures only visible text from notifications posted after the user enables
 * Notification Access. It cannot read app databases or recover past messages.
 */
class MessageNotificationListener : NotificationListenerService() {
    private val supportedApps = mapOf(
        "com.whatsapp" to "WhatsApp",
        "com.whatsapp.w4b" to "WhatsApp Business",
        "org.telegram.messenger" to "Telegram",
        "com.instagram.android" to "Instagram",
        "com.facebook.orca" to "Messenger"
    )

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName == packageName) return
        val appName = supportedApps[sbn.packageName] ?: return
        val preferences = getSharedPreferences("recoverly_preferences", MODE_PRIVATE)
        if (!preferences.getBoolean("capture_${sbn.packageName}", true)) return
        val notification = sbn.notification ?: return
        if ((notification.flags and android.app.Notification.FLAG_GROUP_SUMMARY) != 0) return

        val extras = notification.extras ?: return
        val title = (
            extras.getCharSequence(android.app.Notification.EXTRA_TITLE)
                ?: extras.getCharSequence(android.app.Notification.EXTRA_CONVERSATION_TITLE)
            )?.toString()?.trim().orEmpty()
        val textLines = extras.getCharSequenceArray(android.app.Notification.EXTRA_TEXT_LINES)
            ?.joinToString("\n") { it.toString() }
        val body = (
            extras.getCharSequence(android.app.Notification.EXTRA_BIG_TEXT)
                ?: extras.getCharSequence(android.app.Notification.EXTRA_TEXT)
            )?.toString()?.trim().takeUnless { it.isNullOrBlank() }
            ?: textLines?.trim().orEmpty()

        if (title.isBlank() && body.isBlank()) return
        runCatching {
            LocalNotificationStore(applicationContext).use { store ->
                store.save(appName, sbn.packageName, sbn.postTime, title, body)
            }
        }
    }
}
