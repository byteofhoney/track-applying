package com.task.trackapplying.data.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class DeadlineInfoTest {

    @Test
    fun urgency_changesAtTheBoundaries() {
        assertEquals(DeadlineUrgency.URGENT, urgencyFor(-2))
        assertEquals(DeadlineUrgency.URGENT, urgencyFor(3))
        assertEquals(DeadlineUrgency.SOON, urgencyFor(4))
        assertEquals(DeadlineUrgency.SOON, urgencyFor(10))
        assertEquals(DeadlineUrgency.COMFORTABLE, urgencyFor(11))
    }

    @Test
    fun label_readsNaturally() {
        assertEquals("Due in 2 days", deadlineLabel(2))
        assertEquals("Due tomorrow", deadlineLabel(1))
        assertEquals("Due today", deadlineLabel(0))
        assertEquals("Overdue by 1 day", deadlineLabel(-1))
        assertEquals("Overdue by 5 days", deadlineLabel(-5))
    }

    @Test
    fun daysUntil_countsWholeDays() {
        val today = LocalDate.of(2026, 11, 13)
        assertEquals(2, daysUntil(LocalDate.of(2026, 11, 15), today))
    }
}