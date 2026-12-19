package com.task.trackapplying.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.task.trackapplying.MainActivity

/** Builds the tap action of a reminder notification and reads it back inside the app. */
object NotificationIntents {

    const val EXTRA_APPLICATION_ID = "open_application_id"

    /**
     * What happens when the user taps a reminder: open the app showing application [applicationId].
     * The request code is different for every application. Android compares PendingIntents without
     * looking at their extras, so without this every notification would open the same application.
     */
    fun openApplication(context: Context, applicationId: Long): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            // Reuse the running app if there is one, instead of opening a second copy.
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_APPLICATION_ID, applicationId)
        }
        return PendingIntent.getActivity(
            context,
            notificationIdFor(applicationId),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    /** The application id carried by [intent] or null if it is not a reminder tap. */
    fun applicationIdFrom(intent: Intent?): Long? {
        val id = intent?.getLongExtra(EXTRA_APPLICATION_ID, -1L) ?: return null
        return id.takeIf { it > 0 } // real ids start at 1
    }
}