package com.task.trackapplying.ui.cv

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class CvRulesTest {

    private val others = listOf("CV Software v2", "General Resume")

    @Test
    fun validName_hasNoError() {
        assertNull(validateCvName("CV Data v3", others))
    }

    @Test
    fun blankName_isRejected_evenWithOnlySpaces() {
        assertEquals("Please enter a name", validateCvName("", others))
        assertEquals("Please enter a name", validateCvName("   ", others))
    }

    @Test
    fun nameLength_limitIsInclusive() {
        assertNull(validateCvName("A".repeat(40), others))
        assertNotNull(validateCvName("A".repeat(41), others))
    }

    @Test
    fun duplicateName_isRejected_ignoringCaseAndSpaces() {
        assertNotNull(validateCvName("  cv software V2 ", others))
    }

    @Test
    fun ownName_isAllowed_whenItIsNotInTheOthersList() {
        // When editing "CV Software v2", the ViewModel leaves that CV out of [otherNames].
        assertNull(validateCvName("CV Software v2", listOf("General Resume")))
    }

    @Test
    fun usageLabel_readsNaturally() {
        assertEquals("Not used yet", usageLabel(0))
        assertEquals("Used in 1 application", usageLabel(1))
        assertEquals("Used in 4 applications", usageLabel(4))
    }

    @Test
    fun deleteWarning_mentionsHowManyApplicationsAreAffected() {
        assertEquals("\"CV v1\" will be removed. This cannot be undone.", deleteWarning("CV v1", 0))
        assertEquals(
            "4 applications use \"CV v2\". They will be kept but will show \"No CV linked\". This cannot be undone.",
            deleteWarning("CV v2", 4)
        )
    }
}