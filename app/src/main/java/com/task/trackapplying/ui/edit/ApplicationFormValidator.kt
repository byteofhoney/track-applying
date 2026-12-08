package com.task.trackapplying.ui.edit

import java.time.LocalDate

/** Error messages for the form. A null message means that field is fine. */
data class FormErrors
    (
    val company: String? = null,
    val role: String? = null,
    val deadline: String? = null
) {
    val hasErrors: Boolean get() = company != null || role != null || deadline != null
}

private const val MAX_NAME_LENGTH = 60

/** Checks the required fields of the Add/Edit form. Spaces not count as text. */
fun validateApplicationForm(company: String, role: String, deadline: LocalDate?): FormErrors =
    FormErrors(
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
        deadline = if (deadline == null) "Please choose a deadline" else null
    )