package com.slate.widgets.services

import android.app.Notification
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Supplies now-playing track metadata and unread notification counts ONLY.
 * Strictly never reads, stores, or exposes private message text.
 */
class SlateMediaListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        super.onNotificationPosted(sbn)
        val extras = sbn?.notification?.extras
        if (sbn?.notification?.category == Notification.CATEGORY_TRANSPORT) {
            lastMediaTitle = extras?.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            lastMediaArtist = extras?.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        }
        activeCount = activeNotifications?.count {
            it.isClearable && it.notification.category != Notification.CATEGORY_SERVICE
        } ?: 0
        BaseSlateWidgetProvider.refreshAll(applicationContext)
    }

    override fun onNotificationRemoved(sbn: StatusBarNotification?) {
        super.onNotificationRemoved(sbn)
        activeCount = activeNotifications?.count {
            it.isClearable && it.notification.category != Notification.CATEGORY_SERVICE
        } ?: 0
    }

    companion object {
        @Volatile var lastMediaTitle: String = ""
        @Volatile var lastMediaArtist: String = ""
        @Volatile var activeCount: Int = 0
    }
}
