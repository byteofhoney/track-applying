package com.task.trackapplying.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.task.trackapplying.data.model.ApplicationStatus
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.time.LocalDate

/** Proves data survives: write to a real database FILE, close it, reopen it, read it back. */
@RunWith(AndroidJUnit4::class)
class PersistenceTest {

    private val context: Context = ApplicationProvider.getApplicationContext()
    private val dbName = "persistence_test.db"

    // Start and finish with no leftover test file.
    @Before fun deleteOldFile() { context.deleteDatabase(dbName) }
    @After fun cleanUp() { context.deleteDatabase(dbName) }

    private fun openDatabase() = Room.databaseBuilder(context, AppDatabase::class.java, dbName).build()

    @Test
    fun dataSurvivesClosingAndReopeningTheDatabase() = runBlocking {
        // 1. Open the database and save a CV and an application that uses it.
        val first = openDatabase()
        val cvId = first.cvVersionDao().upsert(
            CvVersionEntity(name = "CV Software v2", note = "", updatedAt = LocalDate.of(2026, 12, 1))
        )
        first.applicationDao().upsert(
            ApplicationEntity(
                company = "Acme Corp", role = "Software Intern",
                deadline = LocalDate.of(2026, 12, 20), dateApplied = LocalDate.of(2026, 12, 1),
                status = ApplicationStatus.INTERVIEW, cvVersionId = cvId, remindDaysBefore = 5, notes = "Bring portfolio"
            )
        )
        first.close() // like closing the app

        // 2. Open it again, like starting the app the next day.
        val second = openDatabase()
        val applications = second.applicationDao().observeAll().first()
        val cvs = second.cvVersionDao().observeAllWithUsage().first()

        // 3. Everything is still there.
        assertEquals(1, applications.size)
        assertEquals("Acme Corp", applications.first().company)
        assertEquals(ApplicationStatus.INTERVIEW, applications.first().status)
        assertEquals(cvId, applications.first().cvVersionId)
        assertEquals("CV Software v2", cvs.first().cv.name)
        assertEquals(1, cvs.first().usageCount)
        second.close()
    }
}