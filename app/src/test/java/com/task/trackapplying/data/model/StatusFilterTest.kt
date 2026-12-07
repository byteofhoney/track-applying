package com.task.trackapplying.data.model

import com.task.trackapplying.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Test

class StatusFilterTest {

    private val apps = SampleData.applications()

    @Test
    fun all_matchesEveryApplication() {
        assertEquals(12, apps.count { StatusFilter.ALL.matches(it) })
    }

    @Test
    fun eachStatusFilter_matchesOnlyItsOwnStatus() {
        assertEquals(5, apps.count { StatusFilter.APPLIED.matches(it) })
        assertEquals(2, apps.count { StatusFilter.INTERVIEW.matches(it) })
        assertEquals(1, apps.count { StatusFilter.OFFER.matches(it) })
    }
}