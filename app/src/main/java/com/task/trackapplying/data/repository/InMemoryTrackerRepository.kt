package com.task.trackapplying.data.repository

import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.sample.SampleData
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.time.LocalDate
import java.util.concurrent.atomic.AtomicLong

/**
 * Keeps all data in memory, starting from the sample data.
 * this is used in unit tests only: the app itself uses [RoomTrackerRepository].
 */
class InMemoryTrackerRepository(
    initialApplications: List<JobApplication> = SampleData.applications(),
    initialCvVersions: List<CvVersion> = SampleData.cvVersions()
) : TrackerRepository {

    // MutableStateFlow holds the current list and tells every screen when it changes.
    private val applicationState = MutableStateFlow(initialApplications)
    private val cvState = MutableStateFlow(initialCvVersions)

    // Hands out ids for new items, like a database would.
    private val nextApplicationId = AtomicLong((initialApplications.maxOfOrNull { it.id } ?: 0L) + 1)
    private val nextCvId = AtomicLong((initialCvVersions.maxOfOrNull { it.id } ?: 0L) + 1)

    override val applications: Flow<List<JobApplication>> = applicationState.map { list ->
        list.sortedWith(compareBy<JobApplication> { it.deadline }.thenByDescending { it.id })
    }

    override val cvVersions: Flow<List<CvVersion>> = cvState.map { list -> list.sortedBy { it.name } }

    override val cvVersionsWithUsage: Flow<List<CvVersionWithUsage>> =
        combine(cvState, applicationState) { cvs, apps ->
            cvs.sortedWith(compareByDescending<CvVersion> { it.updatedAt }.thenByDescending { it.id })
                .map { cv -> CvVersionWithUsage(cv, apps.count { it.cvVersionId == cv.id }) }
        }

    override fun observeApplication(id: Long): Flow<JobApplication?> =
        applicationState.map { list -> list.find { it.id == id } }

    override suspend fun getApplication(id: Long): JobApplication? =
        applicationState.value.find { it.id == id }

    override suspend fun saveApplication(application: JobApplication): Long {
        val saved = if (application.id == 0L) application.copy(id = nextApplicationId.getAndIncrement()) else application
        applicationState.update { list ->
            if (list.any { it.id == saved.id }) list.map { if (it.id == saved.id) saved else it } else list + saved
        }
        return saved.id
    }

    override suspend fun deleteApplication(id: Long) {
        applicationState.update { list -> list.filterNot { it.id == id } }
    }

    override suspend fun getCvVersion(id: Long): CvVersion? =
        cvState.value.find { it.id == id }

    override suspend fun saveCvVersion(cv: CvVersion): Long {
        val saved = (if (cv.id == 0L) cv.copy(id = nextCvId.getAndIncrement()) else cv)
            .copy(updatedAt = LocalDate.now())
        cvState.update { list ->
            if (list.any { it.id == saved.id }) list.map { if (it.id == saved.id) saved else it } else list + saved
        }
        return saved.id
    }

    override suspend fun deleteCvVersion(id: Long) {
        cvState.update { list -> list.filterNot { it.id == id } }
        // Keep applications but clear their link
        applicationState.update { list ->
            list.map { if (it.cvVersionId == id) it.copy(cvVersionId = null) else it }
        }
    }
}