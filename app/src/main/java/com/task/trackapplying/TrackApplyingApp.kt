package com.task.trackapplying

import android.app.Application
import com.task.trackapplying.data.repository.InMemoryTrackerRepository
import com.task.trackapplying.data.repository.TrackerRepository

/** Created once when the app starts. Holds the single shared repository. */
class TrackApplyingApp : Application() {
    // "by lazy" builds it the first time it is needed.
    val repository: TrackerRepository by lazy { InMemoryTrackerRepository() }
}