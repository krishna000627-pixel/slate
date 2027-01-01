package com.slate.widgets.services.media

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.slate.widgets.coreconfig.BrandConfig

class SlateMediaListenerService : NotificationListenerService() {

    override fun onCreate() {
        super.onCreate()
    }

    override fun onDestroy() {
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification) {
        // Suppress private message text — only expose counts/icons/now-playing
        val packageName = sbn.packageName
        val id = sbn.id
        val tag = sbn.tag
        val postTime = sbn.postTime

        val hasMedia = isMediaNotification(sbn)
        val isOngoing = (sbn.notification.flags and android.app.Notification.FLAG_ONGOING_EVENT) != 0

        // Post a sanitized summary that widgets can consume
        val intent = Intent("com.slate.widgets.media.NOTIFICATION_SUMMARY").apply {
            putExtra("package", packageName)
            putExtra("id", id)
            putExtra("tag", tag)
            putExtra("postTime", postTime)
            putExtra("hasMedia", hasMedia)
            putExtra("ongoing", isOngoing)
            putExtra("count", 1) // per-notification; aggregate in registry
        }
        sendBroadcast(intent)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification) {
        val intent = Intent("com.slate.widgets.media.NOTIFICATION_REMOVED").apply {
            putExtra("package", sbn.packageName)
            putExtra("id", sbn.id)
        }
        sendBroadcast(intent)
    }

    private fun isMediaNotification(sbn: StatusBarNotification): Boolean {
        val category = sbn.notification?.category
        val template = sbn.notification?.extras?.getCharSequence(android.app.Notification.EXTRA_TEMPLATE)?.toString() ?: ""
        return category == android.app.Notification.CATEGORY_TRANSPORT ||
            template.contains("MediaStyle", ignoreCase = true)
    }
}
