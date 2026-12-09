package com.task.trackapplying.data.model

import com.task.trackapplying.data.sample.SampleData
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SearchLogicTest {

    private val apps = SampleData.applications()

    private fun search(query: String, filter: StatusFilter = StatusFilter.ALL, sort: SearchSort = SearchSort.DEADLINE) =
        searchApplications(apps, query, filter, sort)

    @Test
    fun blankQuery_returnsEverything() {
        assertEquals(12, search("").size)
        assertEquals(12, search("   ").size)
    }

    @Test
    fun query_ignoresCaseAndOuterSpaces() {
        val names = search("  LAB ").map { it.company }.toSet()
        assertEquals(setOf("Bright Labs", "Northwind Labs"), names)
    }

    @Test
    fun query_matchesCompanyOrRole() {
        // "data" is in Nova Tech's role (Data Analyst Intern) and in the company Datawise.
        assertEquals(2, search("data").size)
    }

    @Test
    fun query_andStatusFilter_workTogether() {
        val result = search("intern", StatusFilter.OFFER)
        assertEquals(listOf("Northwind Labs"), result.map { it.company })
    }

    @Test
    fun noMatch_returnsEmptyList() {
        assertTrue(search("xyz").isEmpty())
    }

    @Test
    fun sortByDeadline_putsSoonestFirst() {
        assertEquals("Acme Corp", search("").first().company)
    }

    @Test
    fun sortByCompany_isAlphabetical() {
        val result = search("", sort = SearchSort.COMPANY)
        assertEquals("Acme Corp", result.first().company)
        assertEquals("Summit Bank", result.last().company)
    }

    @Test
    fun sortByRecent_putsNewestFirst_andBreaksTiesByNewestId() {

        assertEquals("Kite Robotics", search("", sort = SearchSort.RECENT).first().company)
    }
}