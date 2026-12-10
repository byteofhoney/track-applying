package com.task.trackapplying

import android.app.Application
import com.task.trackapplying.data.repository.InMemorySettingsRepository
import com.task.trackapplying.data.repository.InMemoryTrackerRepository
import com.task.trackapplying.data.repository.SettingsRepository
import com.task.trackapplying.data.repository.TrackerRepository

/** Created once when the app starts. Holds the shared repositories. */
class TrackApplyingApp : Application() {
    // "by lazy" builds each one the first time it is needed
    val repository: TrackerRepository by lazy { InMemoryTrackerRepository() }
    val settingsRepository: SettingsRepository by lazy { InMemorySettingsRepository() }
}