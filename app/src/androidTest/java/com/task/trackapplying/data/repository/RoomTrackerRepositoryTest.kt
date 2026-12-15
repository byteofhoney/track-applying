package com.task.trackapplying.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.task.trackapplying.data.local.AppDatabase
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.JobApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Checks RoomTrackerRepository against a real (temporary, in-memory) database. */
@RunWith(AndroidJUnit4::class)
class RoomTrackerRepositoryTest {

    private lateinit var db: AppDatabase
    private lateinit var repo: RoomTrackerRepository
    private val fixedToday = LocalDate.of(2026, 12, 10)

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
        repo = RoomTrackerRepository(db.applicationDao(), db.cvVersionDao(), today = { fixedToday })
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun application(company: String = "Acme Corp", dueInDays: Long = 5, cvId: Long? = null) = JobApplication(
        company = company,
        role = "Software Intern",
        deadline = fixedToday.plusDays(dueInDays),
        dateApplied = fixedToday,
        cvVersionId = cvId
    )

    private fun cv(name: String = "CV Software v2") =
        CvVersion(name = name, note = "", updatedAt = LocalDate.of(2020, 1, 1))

    @Test
    fun newApplication_getsARealId_andIsStored() = runBlocking {
        val id = repo.saveApplication(application())
        assertTrue(id > 0)
        assertEquals("Acme Corp", repo.getApplication(id)?.company)
    }

    @Test
    fun updatingApplication_keepsItsId_andDoesNotAddARow() = runBlocking {
        val id = repo.saveApplication(application())
        val returnedId = repo.saveApplication(application("Renamed Co").copy(id = id))
        assertEquals(id, returnedId) // not -1, which is what a raw upsert returns for updates
        val all = repo.applications.first()
        assertEquals(1, all.size)
        assertEquals("Renamed Co", all.first().company)
    }

    @Test
    fun applications_areSortedBySoonestDeadline() = runBlocking {
        repo.saveApplication(application("Late", dueInDays = 20))
        repo.saveApplication(application("Soon", dueInDays = 2))
        repo.saveApplication(application("Middle", dueInDays = 9))
        assertEquals(listOf("Soon", "Middle", "Late"), repo.applications.first().map { it.company })
    }

    @Test
    fun deletingApplication_removesIt_andTheLiveFlowEmitsNull() = runBlocking {
        val id = repo.saveApplication(application())
        assertEquals("Acme Corp", repo.observeApplication(id).first()?.company)
        repo.deleteApplication(id)
        assertNull(repo.observeApplication(id).first())
        assertNull(repo.getApplication(id))
    }

    @Test
    fun savedCv_isStampedWithToday() = runBlocking {
        val id = repo.saveCvVersion(cv())
        assertEquals(fixedToday, repo.getCvVersion(id)?.updatedAt)
    }

    @Test
    fun updatingCv_keepsItsId() = runBlocking {
        val id = repo.saveCvVersion(cv())
        val returnedId = repo.saveCvVersion(cv("CV Renamed").copy(id = id))
        assertEquals(id, returnedId)
        assertEquals(1, repo.cvVersions.first().size)
    }

    @Test
    fun cvUsageCount_matchesLinkedApplications() = runBlocking {
        val cvId = repo.saveCvVersion(cv())
        repo.saveApplication(application("A", cvId = cvId))
        repo.saveApplication(application("B", cvId = cvId))
        repo.saveApplication(application("C", cvId = null))
        val usage = repo.cvVersionsWithUsage.first()
        assertEquals(2, usage.first().usageCount)
    }

    @Test
    fun deletingCv_keepsApplications_andClearsTheirLink() = runBlocking {
        val cvId = repo.saveCvVersion(cv())
        val appId = repo.saveApplication(application(cvId = cvId))
        repo.deleteCvVersion(cvId)
        val loaded = repo.getApplication(appId)
        assertNotNull(loaded)          // the application survived
        assertNull(loaded?.cvVersionId) // the link was cleared
    }

    @Test
    fun savingApplication_withAMissingCv_clearsTheLinkInsteadOfCrashing() = runBlocking {
        val id = repo.saveApplication(application(cvId = 999)) // no CV with id 999 exists
        assertNull(repo.getApplication(id)?.cvVersionId)
    }


    @Test
    fun reminderDays_areKeptInsideTheAllowedRange() = runBlocking {
        val tooHigh = repo.saveApplication(application().copy(remindDaysBefore = 99))
        val tooLow = repo.saveApplication(application("Other").copy(remindDaysBefore = -4))
        assertEquals(14, repo.getApplication(tooHigh)?.remindDaysBefore)
        assertEquals(1, repo.getApplication(tooLow)?.remindDaysBefore)
    }}