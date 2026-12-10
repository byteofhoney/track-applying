package com.task.trackapplying.data.model

import java.time.LocalDate

/** How many applications currently have a given status. */
data class StatusCount(val status: ApplicationStatus, val count: Int)

/** One count per status, in the usual order, including statuses with zero applications. */
fun statusCounts(applications: List<JobApplication>): List<StatusCount> =
    ApplicationStatus.entries.map { status ->
        StatusCount(status, applications.count { it.status == status })
    }

/** How full a bar should be, from 0.0 to 1.0. The biggest count fills the whole bar. */
fun barFraction(count: Int, maxCount: Int): Float =
    if (maxCount <= 0) 0f else count.toFloat() / maxCount

/**
 * The open application with the soonest deadline from [today] onwards, or null if there is none.
 * Applications with an Offer or Rejected status are skipped and so are deadlines already passed.
 * If two share a deadline, the one with the lower id wins, so the result is always the same.
 */
fun nextDeadline(applications: List<JobApplication>, today: LocalDate = LocalDate.now()): JobApplication? =
    applications
        .filter { it.status != ApplicationStatus.OFFER && it.status != ApplicationStatus.REJECTED }
        .filter { !it.deadline.isBefore(today) }
        .minWithOrNull(compareBy<JobApplication> { it.deadline }.thenBy { it.id })


fun nextDeadlineLabel(application: JobApplication, today: LocalDate = LocalDate.now()): String {
    val whenText = when (val days = daysUntil(application.deadline, today)) {
        0L -> "today"
        1L -> "tomorrow"
        else -> "in $days days"
    }
    return "${application.company}, $whenText"
}