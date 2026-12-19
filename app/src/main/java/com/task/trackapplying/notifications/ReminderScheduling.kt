package com.task.trackapplying.notifications

import com.task.trackapplying.data.model.JobApplication

/** What the rest of the app can ask of the reminder system. */
interface ReminderScheduling {

    /** Sets, replaces or removes the reminder for [application], following the timing rules. */
    fun schedule(application: JobApplication)

    /** Removes the pending reminder for [applicationId], if there is one. */
    fun cancel(applicationId: Long)
}