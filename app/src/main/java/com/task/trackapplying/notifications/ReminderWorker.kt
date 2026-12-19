package com.task.trackapplying.notifications

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.task.trackapplying.TrackApplyingApp
import java.time.LocalDate

/**
 * Background job that shows one deadline reminder.
 * It re reads the application when it fires, so a deleted application or one that has
 * become Offer or Rejected is skipped and the text always shows the current number of days left.
 */
class ReminderWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val applicationId = inputData.getLong(KEY_APPLICATION_ID, -1L)
        if (applicationId < 0) return Result.failure()

        val repository = (applicationContext as TrackApplyingApp).repository
        val application = repository.getApplication(applicationId) ?: return Result.success() // deleted
        if (!isOpenForReminder(application.status)) return Result.success()                    // finished

        NotificationHelper.show(
            context = applicationContext,
            notificationId = notificationIdFor(application.id),
            title = REMINDER_TITLE,
            body = reminderBody(application, LocalDate.now()),
            applicationId = application.id
        )
        return Result.success()
    }

    companion object {
        const val KEY_APPLICATION_ID = "application_id"
    }
}