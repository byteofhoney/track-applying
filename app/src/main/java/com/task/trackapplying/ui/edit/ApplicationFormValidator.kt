package com.task.trackapplying.ui.edit

import java.time.LocalDate

const val MAX_NAME_LENGTH = 60
const val MAX_NOTES_LENGTH = 500
const val MAX_DAYS_IN_PAST = 365L // deadlines older than a year are almost certainly a mistake
const val MAX_YEARS_AHEAD = 3L    // so are deadlines more than 3 years away

/** Error messages for the form. A null message means that field is fine. */
data class FormErrors(
    val company: String? = null,
    val role: String? = null,
    val deadline: String? = null,
    val notes: String? = null
) {
    val hasErrors: Boolean get() = company != null || role != null || deadline != null || notes != null
}

/**
 * Checks the Add/Edit form. Spaces around text do not count, and spaces alone are treated as empty.
 * [today] is a parameter so tests can use a fixed date.
 */
fun validateApplicationForm(
    company: String,
    role: String,
    deadline: LocalDate?,
    notes: String = "",
    today: LocalDate = LocalDate.now()
): FormErrors = FormErrors(
    company = when {
        company.isBlank() -> "Please enter the company name"
        company.trim().length > MAX_NAME_LENGTH -> "Company name is too long (max $MAX_NAME_LENGTH characters)"
        else -> null
    },
    role = when {
        role.isBlank() -> "Please enter the role"
        role.trim().length > MAX_NAME_LENGTH -> "Role is too long (max $MAX_NAME_LENGTH characters)"
        else -> null
    },
    deadline = when {
        deadline == null -> "Please choose a deadline"
        deadline.isBefore(today.minusDays(MAX_DAYS_IN_PAST)) -> "This deadline is more than a year ago"
        deadline.isAfter(today.plusYears(MAX_YEARS_AHEAD)) -> "Deadline must be within the next $MAX_YEARS_AHEAD years"
        else -> null
    },
    notes = if (notes.trim().length > MAX_NOTES_LENGTH) "Notes are too long (max $MAX_NOTES_LENGTH characters)" else null
)