package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class TncfNotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val customSubtitle = intent?.getStringExtra(EXTRA_SUBTITLE)?.take(280)
        val notificationId = (intent?.getIntExtra(EXTRA_NOTIFICATION_ID, 2001) ?: 2001).coerceIn(2000, 2999)
        TncfNotificationHelper.showNoticeNotification(
            context = context,
            subtitleOverride = customSubtitle,
            notificationId = notificationId
        )
    }

    companion object {
        const val EXTRA_SUBTITLE = "extra_subtitle"
        const val EXTRA_NOTIFICATION_ID = "extra_notification_id"
    }
}
