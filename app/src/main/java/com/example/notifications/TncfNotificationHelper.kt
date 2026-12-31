package com.example.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.ChurchNotice
import com.example.data.TncfContent
import java.util.Calendar

object TncfNotificationHelper {

    private const val CHANNEL_ID = "tncf_church_notices"
    private const val CHANNEL_NAME = "Church Notices & Meetings"
    private const val CHANNEL_DESCRIPTION = "Weekly TNCF announcements, cottage meetings, and fellowship reminders"
    private const val PREFS_NAME = "tncf_notice_prefs"
    private const val KEY_PROMPTED_PERMISSION = "prompted_notification_permission"

    fun hasNotificationPermission(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) return true
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS
        ) == PackageManager.PERMISSION_GRANTED
    }

    fun hasPromptedPermission(context: Context): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PROMPTED_PERMISSION, false)
    }

    fun markPromptedPermission(context: Context) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_PROMPTED_PERMISSION, true)
            .apply()
    }

    fun hasNotifiedFeaturedNotice(context: Context, notice: ChurchNotice = TncfContent.featuredNotice): Boolean {
        return context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean("notified_${notice.id}", false)
    }

    fun notifyFeaturedNoticeOnStartupIfNeeded(context: Context): Boolean {
        val notice = TncfContent.featuredNotice
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)
        scheduleCottageMeetingReminders(context, notice)

        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = "notified_${notice.id}"
        if (prefs.getBoolean(key, false)) return false

        val shown = showNoticeNotification(context, notice)
        if (shown) {
            prefs.edit().putBoolean(key, true).apply()
        }
        return shown
    }

    fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val manager = context.getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }
    }

    fun showNoticeNotification(
        context: Context,
        notice: ChurchNotice = TncfContent.featuredNotice,
        subtitleOverride: String? = null,
        notificationId: Int = 2001
    ): Boolean {
        if (!hasNotificationPermission(context)) return false
        createNotificationChannel(context)

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentPendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val flyerBitmap: Bitmap? = runCatching {
            val opts = BitmapFactory.Options().apply { inSampleSize = 2 }
            BitmapFactory.decodeResource(context.resources, notice.flyerRes, opts)
        }.getOrNull()

        val titleText = "Dear Church · ${notice.badge}: ${notice.title}"
        val summaryText = subtitleOverride
            ?: "${notice.dateLabel} at ${notice.timeLabel} · ${notice.venueTitle}, ${notice.addressLine}, ${notice.postcode}. ${notice.blessingMessage}"

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(titleText)
            .setContentText("${notice.dateLabel} · ${notice.timeLabel} · ${notice.venueTitle} (${notice.postcode})")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(contentPendingIntent)

        if (flyerBitmap != null) {
            builder.setLargeIcon(flyerBitmap)
            builder.setStyle(
                NotificationCompat.BigPictureStyle()
                    .bigPicture(flyerBitmap)
                    .setBigContentTitle(titleText)
                    .setSummaryText(summaryText)
            )
        } else {
            builder.setStyle(
                NotificationCompat.BigTextStyle()
                    .setBigContentTitle(titleText)
                    .bigText(summaryText)
            )
        }

        return runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            true
        }.getOrDefault(false)
    }

    fun scheduleCottageMeetingReminders(
        context: Context,
        notice: ChurchNotice = TncfContent.featuredNotice
    ) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = System.currentTimeMillis()

        val reminders = listOf(
            Triple(
                2010,
                Calendar.getInstance().apply {
                    set(notice.eventYear, notice.eventMonthZeroBased, notice.eventDayOfMonth, 8, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis,
                "Today (${notice.timeLabel}): ${notice.title} at ${notice.venueTitle}, ${notice.addressLine} (${notice.postcode})."
            ),
            Triple(
                2011,
                Calendar.getInstance().apply {
                    set(notice.eventYear, notice.eventMonthZeroBased, notice.eventDayOfMonth, 9, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis,
                "Starting soon (${notice.timeLabel}): ${notice.title} at ${notice.venueTitle}, ${notice.addressLine} (${notice.postcode})."
            )
        )

        for ((reqCode, triggerAtMillis, body) in reminders) {
            if (triggerAtMillis <= now) continue
            val intent = Intent(context, TncfNotificationReceiver::class.java).apply {
                putExtra(TncfNotificationReceiver.EXTRA_NOTIFICATION_ID, reqCode)
                putExtra(TncfNotificationReceiver.EXTRA_SUBTITLE, body)
            }
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                reqCode,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
            }
        }
    }
}
