package com.task.trackapplying.data.model

import java.time.LocalDate

/**
 * One internship or job application.
 * Named JobApplication (not Application)
 */
data class JobApplication(
    val id: Long = 0,                 // 0 means "not saved yet"; the repository assigns a real id
    val company: String,
    val role: String,
    val deadline: LocalDate,
    val dateApplied: LocalDate,
    val status: ApplicationStatus = ApplicationStatus.APPLIED,
    val cvVersionId: Long? = null,    // null means no CV is linked
    val remindDaysBefore: Int = 3,    // used by notifications
    val notes: String = ""
)