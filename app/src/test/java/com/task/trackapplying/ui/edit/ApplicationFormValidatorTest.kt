package com.task.trackapplying.ui.edit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ApplicationFormValidatorTest {

    private val today = LocalDate.of(2026, 12, 10)
    private val soon = today.plusDays(5)

    private fun validate(
        company: String = "Acme Corp",
        role: String = "Software Intern",
        deadline: LocalDate? = soon,
        notes: String = ""
    ) = validateApplicationForm(company, role, deadline, notes, today)

    @Test
    fun validForm_hasNoErrors() {
        assertFalse(validate().hasErrors)
    }

    @Test
    fun blankCompanyOrRole_isRejected_evenWithOnlySpaces() {
        val errors = validate(company = "   ", role = "")
        assertEquals("Please enter the company name", errors.company)
        assertEquals("Please enter the role", errors.role)
        assertNull(errors.deadline)
    }

    @Test
    fun missingDeadline_isRejected() {
        val errors = validate(deadline = null)
        assertEquals("Please choose a deadline", errors.deadline)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun nameLength_limitIsInclusive() {
        assertNull(validate(company = "A".repeat(60)).company)
        assertNotNull(validate(company = "A".repeat(61)).company)
        assertNull(validate(role = "A".repeat(60)).role)
        assertNotNull(validate(role = "A".repeat(61)).role)
    }

    @Test
    fun spacesAroundText_doNotCountTowardsTheLimit() {
        assertNull(validate(company = "  " + "A".repeat(60) + "  ").company)
    }

    @Test
    fun deadline_pastLimit_isInclusive() {
        assertNull(validate(deadline = today.minusDays(365)).deadline)
        assertEquals("This deadline is more than a year ago", validate(deadline = today.minusDays(366)).deadline)
    }

    @Test
    fun deadline_futureLimit_isInclusive() {
        assertNull(validate(deadline = today.plusYears(3)).deadline)
        assertEquals(
            "Deadline must be within the next 3 years",
            validate(deadline = today.plusYears(3).plusDays(1)).deadline
        )
    }

    @Test
    fun notes_limitIsInclusive() {
        assertNull(validate(notes = "n".repeat(500)).notes)
        assertNotNull(validate(notes = "n".repeat(501)).notes)
    }
}