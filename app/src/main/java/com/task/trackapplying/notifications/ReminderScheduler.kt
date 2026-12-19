package com.task.trackapplying.notifications

import android.content.Context
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.task.trackapplying.data.model.JobApplication
import java.time.Duration
import java.time.LocalDateTime
import java.util.concurrent.TimeUnit

/** Queues and cancels deadline reminders with WorkManager. There is at most one pending reminder per application. */
class ReminderScheduler(context: Context) : ReminderScheduling {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    override fun schedule(application: JobApplication) {
        val delay = reminderDelay(application, LocalDateTime.now())
        if (delay == null) {
            cancel(application.id) // finished or the reminder day has passed: make sure no old one is left
        } else {
            enqueue(application.id, delay)
        }
    }

    override fun cancel(applicationId: Long) {
        workManager.cancelUniqueWork(workName(applicationId))
    }

    private fun enqueue(applicationId: Long, delay: Duration) {
        val request = OneTimeWorkRequestBuilder<ReminderWorker>()
            .setInitialDelay(delay.toMillis(), TimeUnit.MILLISECONDS)
            .setInputData(workDataOf(ReminderWorker.KEY_APPLICATION_ID to applicationId))
            .build()
        // REPLACE: scheduling again for the same application swaps the old reminder for the new one.
        workManager.enqueueUniqueWork(workName(applicationId), ExistingWorkPolicy.REPLACE, request)
    }

    private fun workName(applicationId: Long) = "reminder_$applicationId"
}