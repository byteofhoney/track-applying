package com.task.trackapplying.notifications

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.core.app.NotificationManagerCompat

/** Small helpers around the notification permission and the phone's notification settings. */
object NotificationPermission {

    /** True once the app has shown the system permission dialog during this run, so we never nag. */
    @Volatile
    var askedThisSession = false

    /** True if the app is currently allowed to show notifications (works on every Android version). */
    fun areEnabled(context: Context): Boolean =
        NotificationManagerCompat.from(context).areNotificationsEnabled()

    /** Opens the phone's notification settings for this app, or the general app settings as a fallback. */
    fun openSettings(context: Context) {
        val appSettings = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.fromParts("package", context.packageName, null))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)

        val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        } else appSettings

        try {
            context.startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            try { context.startActivity(appSettings) } catch (_: ActivityNotFoundException) { /* nothing more we can do */ }
        }
    }
}