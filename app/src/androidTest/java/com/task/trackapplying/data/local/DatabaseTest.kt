package com.task.trackapplying.data.local

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.task.trackapplying.data.model.ApplicationStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Checks the real database logic using a temporary in memory database. */
@RunWith(AndroidJUnit4::class)
class DatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AppDatabase::class.java
        ).build()
    }

    @After
    fun tearDown() {
        db.close()
    }

    private fun application(company: String = "Acme Corp", deadlineDay: Int = 15, cvId: Long? = null) =
        ApplicationEntity(
            company = company,
            role = "Software Intern",
            deadline = LocalDate.of(2026, 12, deadlineDay),
            dateApplied = LocalDate.of(2026, 12, 1),
            status = ApplicationStatus.INTERVIEW,
            cvVersionId = cvId,
            remindDaysBefore = 3,
            notes = "Note"
        )

    private fun cv(name: String = "CV Software v2") =
        CvVersionEntity(name = name, note = "", updatedAt = LocalDate.of(2026, 11, 12))

    @Test
    fun savedApplication_canBeReadBack_withAllFields() = runBlocking {
        val id = db.applicationDao().upsert(application())
        val loaded = db.applicationDao().getById(id)
        assertEquals("Acme Corp", loaded?.company)
        assertEquals(LocalDate.of(2026, 12, 15), loaded?.deadline)
        assertEquals(ApplicationStatus.INTERVIEW, loaded?.status)
        assertEquals("Note", loaded?.notes)
    }

    @Test
    fun upsertWithExistingId_updatesInsteadOfAddingARow() = runBlocking {
        val id = db.applicationDao().upsert(application())
        db.applicationDao().upsert(application(company = "Renamed Co").copy(id = id))
        val all = db.applicationDao().observeAll().first()
        assertEquals(1, all.size)
        assertEquals("Renamed Co", all.first().company)
    }

    @Test
    fun applications_areOrderedBySoonestDeadline() = runBlocking {
        db.applicationDao().upsert(application("Late", deadlineDay = 28))
        db.applicationDao().upsert(application("Soon", deadlineDay = 5))
        db.applicationDao().upsert(application("Middle", deadlineDay = 15))
        assertEquals(listOf("Soon", "Middle", "Late"), db.applicationDao().observeAll().first().map { it.company })
    }

    @Test
    fun deletingApplication_removesIt() = runBlocking {
        val id = db.applicationDao().upsert(application())
        db.applicationDao().deleteById(id)
        assertNull(db.applicationDao().getById(id))
    }

    @Test
    fun cvUsageCount_matchesLinkedApplications() = runBlocking {
        val cvId = db.cvVersionDao().upsert(cv())
        db.applicationDao().upsert(application("A", cvId = cvId))
        db.applicationDao().upsert(application("B", cvId = cvId))
        db.applicationDao().upsert(application("C", cvId = null))
        val rows = db.cvVersionDao().observeAllWithUsage().first()
        assertEquals(2, rows.first().usageCount)
    }

    @Test
    fun deletingCv_keepsTheApplicationButClearsTheLink() = runBlocking {
        val cvId = db.cvVersionDao().upsert(cv())
        val appId = db.applicationDao().upsert(application(cvId = cvId))
        db.cvVersionDao().deleteById(cvId)
        val loaded = db.applicationDao().getById(appId)
        assertEquals("Acme Corp", loaded?.company) // the application survived
        assertNull(loaded?.cvVersionId)            // the link was cleared
    }
}