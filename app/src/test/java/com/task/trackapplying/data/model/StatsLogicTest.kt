package com.task.trackapplying.data.model

import com.task.trackapplying.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate

class StatsLogicTest {

    private val today = LocalDate.of(2026, 12, 10)

    private fun app(id: Long, status: ApplicationStatus, dueInDays: Long) = JobApplication(
        id = id,
        company = "Co$id",
        role = "Role",
        deadline = today.plusDays(dueInDays),
        dateApplied = today.minusDays(1),
        status = status
    )

    @Test
    fun sampleData_countsMatchTheDesign() {
        val counts = statusCounts(SampleData.applications()).associate { it.status to it.count }
        assertEquals(3, counts[ApplicationStatus.SAVED])
        assertEquals(5, counts[ApplicationStatus.APPLIED])
        assertEquals(2, counts[ApplicationStatus.INTERVIEW])
        assertEquals(1, counts[ApplicationStatus.OFFER])
        assertEquals(1, counts[ApplicationStatus.REJECTED])
    }

    @Test
    fun statusCounts_includesStatusesWithZero() {
        val counts = statusCounts(emptyList())
        assertEquals(5, counts.size)
        assertEquals(0, counts.sumOf { it.count })
    }

    @Test
    fun barFraction_scalesAgainstTheBiggestCount() {
        assertEquals(1f, barFraction(5, 5), 0.0001f)
        assertEquals(0.2f, barFraction(1, 5), 0.0001f)
        assertEquals(0f, barFraction(0, 5), 0.0001f)
        assertEquals(0f, barFraction(0, 0), 0.0001f) // no data at all, no divide by zero
    }

    @Test
    fun nextDeadline_onSampleData_isAcmeCorp() {
        assertEquals("Acme Corp", nextDeadline(SampleData.applications())?.company)
    }

    @Test
    fun nextDeadline_skipsOfferRejectedAndPastDeadlines() {
        val apps = listOf(
            app(1, ApplicationStatus.OFFER, 1),      // closed: already have an offer
            app(2, ApplicationStatus.REJECTED, 0),   // closed: rejected
            app(3, ApplicationStatus.APPLIED, -2),   // deadline already passed
            app(4, ApplicationStatus.APPLIED, 4),    // this is the answer
            app(5, ApplicationStatus.SAVED, 6)
        )
        assertEquals(4L, nextDeadline(apps, today)?.id)
    }

    @Test
    fun nextDeadline_includesToday_andBreaksTiesByLowerId() {
        val apps = listOf(app(7, ApplicationStatus.APPLIED, 0), app(6, ApplicationStatus.SAVED, 0))
        assertEquals(6L, nextDeadline(apps, today)?.id)
    }

    @Test
    fun nextDeadline_isNull_whenNothingIsOpen() {
        assertNull(nextDeadline(emptyList(), today))
        assertNull(nextDeadline(listOf(app(1, ApplicationStatus.REJECTED, 3)), today))
    }

    @Test
    fun nextDeadlineLabel_readsNaturally() {
        assertEquals("Co1, in 2 days", nextDeadlineLabel(app(1, ApplicationStatus.APPLIED, 2), today))
        assertEquals("Co1, tomorrow", nextDeadlineLabel(app(1, ApplicationStatus.APPLIED, 1), today))
        assertEquals("Co1, today", nextDeadlineLabel(app(1, ApplicationStatus.APPLIED, 0), today))
    }
}