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

/** Queues and cancels deadline reminders. There is at most one pending reminder per application. */
class ReminderScheduler(context: Context) {

    private val workManager = WorkManager.getInstance(context.applicationContext)

    /** Sets, replaces or removes the reminder for [application], following [reminderDelay]. */
    fun schedule(application: JobApplication, now: LocalDateTime = LocalDateTime.now()) {
        val delay = reminderDelay(application, now)
        if (delay == null) {
            cancel(application.id) // finished, or the reminder day has passed: make sure no old one is left
        } else {
            enqueue(application.id, delay)
        }
    }

    /** Fires a reminder for [applicationId] after [delay]. Used by the temporary test button. */
    fun scheduleAfter(applicationId: Long, delay: Duration) = enqueue(applicationId, delay)

    /** Removes the pending reminder for [applicationId], if there is one. */
    fun cancel(applicationId: Long) {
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