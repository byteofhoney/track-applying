package com.task.trackapplying.data.model

import org.junit.Assert.assertEquals
import org.junit.Test

class TimeLeftLabelTest {

    @Test
    fun label_readsNaturally() {
        assertEquals("2 days left", timeLeftLabel(2))
        assertEquals("1 day left", timeLeftLabel(1))
        assertEquals("Due today", timeLeftLabel(0))
        assertEquals("Overdue by 1 day", timeLeftLabel(-1))
        assertEquals("Overdue by 4 days", timeLeftLabel(-4))
    }
}