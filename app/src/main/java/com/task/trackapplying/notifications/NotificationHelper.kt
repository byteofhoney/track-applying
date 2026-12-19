package com.task.trackapplying.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.task.trackapplying.R

/** Creates the notification channel and shows notifications. Never crashes if notifications are off. */
object NotificationHelper {

    const val CHANNEL_ID = "deadline_reminders"

    /** Call once when the app starts. Safe to call again. Only needed on Android 8 and newer. */
    fun createChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Deadline reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Reminders before your application deadlines"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    /**
     * Shows a notification. Returns true if it was shown, or false if notifications are
     * turned off or the permission was denied.
     */
    @SuppressLint("MissingPermission") // areNotificationsEnabled() below is the permission check
    fun show(context: Context, notificationId: Int, title: String, body: String, applicationId: Long? = null): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body)) // long text wraps instead of being cut
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)

        // Tapping the notification opens that application's Detail screen.
        if (applicationId != null) {
            builder.setContentIntent(NotificationIntents.openApplication(context, applicationId))
        }
        val notification = builder.build()

        return try {
            manager.notify(notificationId, notification)
            true
        } catch (e: SecurityException) {
            false // permission was taken away between the check and the call
        }
    }
}