package com.task.trackapplying

import android.app.Application
import com.task.trackapplying.data.local.AppDatabase
import com.task.trackapplying.data.repository.InMemorySettingsRepository
import com.task.trackapplying.data.repository.RoomTrackerRepository
import com.task.trackapplying.data.repository.SettingsRepository
import com.task.trackapplying.data.repository.TrackerRepository
import com.task.trackapplying.notifications.NotificationHelper
import com.task.trackapplying.notifications.ReminderScheduler
import com.task.trackapplying.notifications.ReminderScheduling

/** Created once when the app starts. Holds the database and the shared repositories. */
class TrackApplyingApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper.createChannel(this) // the channel must exist before any notification is shown
    }
    // "by lazy" builds each one the first time it is needed.
    private val database by lazy { AppDatabase.getInstance(this) }

    /** Applications and CV versions, stored on the phone in a Room database. */
    val repository: TrackerRepository by lazy {
        RoomTrackerRepository(database.applicationDao(), database.cvVersionDao())
    }

    /** Settings are still kept in memory for now. */
    val settingsRepository: SettingsRepository by lazy { InMemorySettingsRepository() }

    /** Sets and cancels deadline reminders. */
    val reminderScheduler: ReminderScheduling by lazy { ReminderScheduler(this) }
}