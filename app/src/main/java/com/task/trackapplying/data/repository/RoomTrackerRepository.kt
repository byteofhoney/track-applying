package com.task.trackapplying.data.repository

import com.task.trackapplying.data.local.ApplicationDao
import com.task.trackapplying.data.local.CvVersionDao
import com.task.trackapplying.data.local.toEntity
import com.task.trackapplying.data.local.toModel
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.CvVersionWithUsage
import com.task.trackapplying.data.model.JobApplication
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import com.task.trackapplying.data.model.clampReminderDays

/**
 * The real repository: everything is stored in the Room (SQLite) database on the phone,
 * so data survives closing the app. Screens use it through [TrackerRepository] and never see Room.
 * [today] is a function so tests can use a fixed date.
 */
class RoomTrackerRepository(
    private val applicationDao: ApplicationDao,
    private val cvVersionDao: CvVersionDao,
    private val today: () -> LocalDate = { LocalDate.now() }
) : TrackerRepository {

    // Flow means the screens update by themselves whenever the database changes.
    override val applications: Flow<List<JobApplication>> =
        applicationDao.observeAll().map { rows -> rows.map { it.toModel() } }

    override val cvVersions: Flow<List<CvVersion>> =
        cvVersionDao.observeAll().map { rows -> rows.map { it.toModel() } }

    override val cvVersionsWithUsage: Flow<List<CvVersionWithUsage>> =
        cvVersionDao.observeAllWithUsage().map { rows -> rows.map { it.toModel() } }

    override fun observeApplication(id: Long): Flow<JobApplication?> =
        applicationDao.observeById(id).map { it?.toModel() }

    override suspend fun getApplication(id: Long): JobApplication? =
        applicationDao.getById(id)?.toModel()

    override suspend fun saveApplication(application: JobApplication): Long {
        // Safety net: never link to a CV that no longer exists, because that would break the foreign key.
        val validCvId = application.cvVersionId?.takeIf { cvVersionDao.getById(it) != null }
        val entity = application.copy(
            cvVersionId = validCvId,
            remindDaysBefore = clampReminderDays(application.remindDaysBefore) // keep it between 1 and 14
        ).toEntity()
        val rowId = applicationDao.upsert(entity)
        // For a NEW row the database returns its id. For an UPDATE it returns -1 so can use the id already have.
        return if (entity.id != 0L) entity.id else rowId
    }

    override suspend fun deleteApplication(id: Long) {
        applicationDao.deleteById(id)
    }

    override suspend fun getCvVersion(id: Long): CvVersion? =
        cvVersionDao.getById(id)?.toModel()

    override suspend fun saveCvVersion(cv: CvVersion): Long {
        // Every save stamps today's date, so "Updated 12 Oct" on the CV screen is always true.
        val entity = cv.copy(updatedAt = today()).toEntity()
        val rowId = cvVersionDao.upsert(entity)
        return if (entity.id != 0L) entity.id else rowId
    }

    override suspend fun deleteCvVersion(id: Long) {
        // The foreign key rule (SET NULL) keeps the applications and clears their CV link automatically.
        cvVersionDao.deleteById(id)
    }
}