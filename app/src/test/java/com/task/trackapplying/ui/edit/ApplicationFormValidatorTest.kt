package com.task.trackapplying.ui.edit

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ApplicationFormValidatorTest {

    private val someDate = LocalDate.of(2026, 12, 1)

    @Test
    fun validForm_hasNoErrors() {
        val errors = validateApplicationForm("Acme Corp", "Software Intern", someDate)
        assertFalse(errors.hasErrors)
    }

    @Test
    fun blankCompanyOrRole_isRejected_evenWithOnlySpaces() {
        val errors = validateApplicationForm("   ", "", someDate)
        assertEquals("Please enter the company name", errors.company)
        assertEquals("Please enter the role", errors.role)
        assertNull(errors.deadline)
    }

    @Test
    fun missingDeadline_isRejected() {
        val errors = validateApplicationForm("Acme", "Intern", null)
        assertEquals("Please choose a deadline", errors.deadline)
        assertTrue(errors.hasErrors)
    }

    @Test
    fun tooLongCompany_isRejected() {
        val errors = validateApplicationForm("A".repeat(61), "Intern", someDate)
        assertNotNull(errors.company)
    }
}