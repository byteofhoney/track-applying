package com.task.trackapplying.data.repository

import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.model.JobApplication
import kotlinx.coroutines.flow.Flow

/**
 * Everything the screens can read or change. Screens only know this interface,
 * so the in-memory version can later be swapped for a Room database version.
 * Flow means a screen updates by itself whenever the data changes.
 */
interface TrackerRepository {

    /** All applications, soonest deadline first. */
    val applications: Flow<List<JobApplication>>

    /** All CV versions, sorted by name. Used by the CV dropdown on the form. */
    val cvVersions: Flow<List<CvVersion>>

    /** All CV versions with usage counts, newest first. Used by the CV versions screen. */
    val cvVersionsWithUsage: Flow<List<CvVersionWithUsage>>

    /** One application kept live. Emits null if it does not exist (for example after deletion). */
    fun observeApplication(id: Long): Flow<JobApplication?>

    suspend fun getApplication(id: Long): JobApplication?

    /** Adds a new application (id 0) or updates an existing one. Returns its id. */
    suspend fun saveApplication(application: JobApplication): Long

    suspend fun deleteApplication(id: Long)

    suspend fun getCvVersion(id: Long): CvVersion?

    /** Adds or updates a CV version and sets its updated date to today. Returns its id. */
    suspend fun saveCvVersion(cv: CvVersion): Long

    /** Deletes a CV. Applications that used it are kept, just unlinked. */
    suspend fun deleteCvVersion(id: Long)
}