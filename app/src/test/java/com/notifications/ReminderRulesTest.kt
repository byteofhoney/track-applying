package com.task.trackapplying.notifications

import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.JobApplication
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

class ReminderRulesTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val tenAm = LocalDateTime.of(2026, 12, 10, 10, 0)
    private val eightAm = LocalDateTime.of(2026, 12, 10, 8, 0)

    private fun app(
        dueInDays: Long,
        remindDays: Int,
        status: ApplicationStatus = ApplicationStatus.APPLIED
    ) = JobApplication(
        id = 1, company = "Acme Corp", role = "Software Intern",
        deadline = today.plusDays(dueInDays), dateApplied = today,
        status = status, remindDaysBefore = remindDays
    )

    @Test
    fun finishedApplications_neverRemind() {
        assertNull(reminderDelay(app(10, 3, ApplicationStatus.OFFER), tenAm))
        assertNull(reminderDelay(app(10, 3, ApplicationStatus.REJECTED), tenAm))
    }

    @Test
    fun openApplications_canRemind() {
        assertTrue(isOpenForReminder(ApplicationStatus.SAVED))
        assertTrue(isOpenForReminder(ApplicationStatus.APPLIED))
        assertTrue(isOpenForReminder(ApplicationStatus.INTERVIEW))
        assertFalse(isOpenForReminder(ApplicationStatus.OFFER))
        assertFalse(isOpenForReminder(ApplicationStatus.REJECTED))
    }

    @Test
    fun futureReminderDay_firesAtNineInTheMorning() {
        // Due in 5 days, remind 3 days before: reminder day is in 2 days, at 9:00.
        // From today 10:00 that is 2 days minus 1 hour, which is 47 hours.
        assertEquals(Duration.ofHours(47), reminderDelay(app(5, 3), tenAm))
    }

    @Test
    fun reminderToday_beforeNine_waitsUntilNine() {
        // Due in 3 days, remind 3 days before: reminder day is today. At 8:00 the wait is 1 hour.
        assertEquals(Duration.ofHours(1), reminderDelay(app(3, 3), eightAm))
    }

    @Test
    fun reminderToday_afterNine_firesInAboutOneMinute() {
        assertEquals(Duration.ofMinutes(1), reminderDelay(app(3, 3), tenAm))
    }

    @Test
    fun reminderDayAlreadyPassed_setsNoReminder() {
        // Due in 2 days, remind 3 days before: the reminder day was yesterday.
        assertNull(reminderDelay(app(2, 3), tenAm))
    }

    @Test
    fun bodyText_readsNaturally() {
        assertEquals("Acme Corp (Software Intern) is due in 3 days", reminderBody(app(3, 3), today))
        assertEquals("Acme Corp (Software Intern) is due tomorrow", reminderBody(app(1, 1), today))
        assertEquals("Acme Corp (Software Intern) is due today", reminderBody(app(0, 1), today))
        assertEquals("Acme Corp (Software Intern) has passed its deadline", reminderBody(app(-2, 1), today))
    }

    @Test
    fun notificationId_isStablePerApplication() {
        assertEquals(notificationIdFor(7), notificationIdFor(7))
        assertEquals(7, notificationIdFor(7))
    }
}