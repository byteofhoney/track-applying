package com.task.trackapplying.data.local

import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.CvVersion
import com.task.trackapplying.data.model.JobApplication
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.LocalDate

class MappersTest {

    @Test
    fun application_survivesTheRoundTripUnchanged() {
        val original = JobApplication(
            id = 7, company = "Acme Corp", role = "Software Intern",
            deadline = LocalDate.of(2026, 12, 20), dateApplied = LocalDate.of(2026, 12, 1),
            status = ApplicationStatus.INTERVIEW, cvVersionId = 3, remindDaysBefore = 5, notes = "Bring portfolio"
        )
        assertEquals(original, original.toEntity().toModel())
    }

    @Test
    fun application_withNoCv_keepsNull() {
        val original = JobApplication(
            id = 1, company = "Co", role = "Role",
            deadline = LocalDate.of(2026, 12, 20), dateApplied = LocalDate.of(2026, 12, 1), cvVersionId = null
        )
        assertEquals(null, original.toEntity().toModel().cvVersionId)
    }

    @Test
    fun cvVersion_survivesTheRoundTripUnchanged() {
        val original = CvVersion(id = 2, name = "CV Data v1", note = "Data roles", updatedAt = LocalDate.of(2026, 11, 3))
        assertEquals(original, original.toEntity().toModel())
    }

    @Test
    fun converters_storeDatesAsDayNumbers() {
        val converters = Converters()
        val date = LocalDate.of(2026, 12, 20)
        assertEquals(date, converters.fromEpochDay(converters.toEpochDay(date)))
        assertEquals(null, converters.fromEpochDay(null))
    }

    @Test
    fun converters_storeStatusByName_andFallBackSafely() {
        val converters = Converters()
        assertEquals("OFFER", converters.fromStatus(ApplicationStatus.OFFER))
        assertEquals(ApplicationStatus.OFFER, converters.toStatus("OFFER"))
        assertEquals(ApplicationStatus.APPLIED, converters.toStatus("something unknown"))
    }
}