package com.task.trackapplying.data.repository

import com.task.trackapplying.data.model.JobApplication
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class InMemoryTrackerRepositoryTest {

    private val repo = InMemoryTrackerRepository()

    @Test
    fun sampleData_hasTwelveApplications_sortedByDeadline() = runBlocking {
        val list = repo.applications.first()
        assertEquals(12, list.size)
        assertEquals("Acme Corp", list.first().company) // due in 2 days, the soonest
    }

    @Test
    fun cvUsageCounts_matchTheLinkedApplications() = runBlocking {
        val usage = repo.cvVersionsWithUsage.first().associate { it.cv.name to it.usageCount }
        assertEquals(4, usage["CV Software v2"])
        assertEquals(2, usage["CV Data Analyst v1"])
        assertEquals(5, usage["General Resume"])
    }

    @Test
    fun savingNewApplication_assignsIdAndAddsIt() = runBlocking {
        val id = repo.saveApplication(
            JobApplication(
                company = "Test Co", role = "Tester",
                deadline = LocalDate.now().plusDays(5), dateApplied = LocalDate.now()
            )
        )
        assertNotNull(repo.getApplication(id))
        assertEquals(13, repo.applications.first().size)
    }

    @Test
    fun deletingApplication_removesIt() = runBlocking {
        repo.deleteApplication(1)
        assertNull(repo.getApplication(1))
        assertEquals(11, repo.applications.first().size)
    }

    @Test
    fun deletingCv_keepsApplicationsButUnlinksThem() = runBlocking {
        repo.deleteCvVersion(1) // "CV Software v2" was used by 4 applications
        assertEquals(12, repo.applications.first().size)
        assertNull(repo.getApplication(1)?.cvVersionId)
    }
}