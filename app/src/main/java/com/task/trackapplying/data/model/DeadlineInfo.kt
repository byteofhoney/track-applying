package com.task.trackapplying.data.model

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/** How urgent a deadline is. The UI maps this to red, amber or green. */
enum class DeadlineUrgency { URGENT, SOON, COMFORTABLE }

/** Whole days from [today] until [deadline]. Negative means the deadline has passed. */
fun daysUntil(deadline: LocalDate, today: LocalDate = LocalDate.now()): Long =
    ChronoUnit.DAYS.between(today, deadline)

/** Rule from the style guide: 3 days or fewer is red, up to 10 days is amber, otherwise green. */
fun urgencyFor(daysLeft: Long): DeadlineUrgency = when {
    daysLeft <= 3 -> DeadlineUrgency.URGENT
    daysLeft <= 10 -> DeadlineUrgency.SOON
    else -> DeadlineUrgency.COMFORTABLE
}

/** Text for the deadline badge, for example "Due in 2 days". */
fun deadlineLabel(daysLeft: Long): String = when {
    daysLeft < 0 -> "Overdue by ${-daysLeft} ${if (daysLeft == -1L) "day" else "days"}"
    daysLeft == 0L -> "Due today"
    daysLeft == 1L -> "Due tomorrow"
    else -> "Due in $daysLeft days"
}

/** Text for the "Time left" row on the detail screen, for example "2 days left". */
fun timeLeftLabel(daysLeft: Long): String = when {
    daysLeft < 0 -> "Overdue by ${-daysLeft} ${if (daysLeft == -1L) "day" else "days"}"
    daysLeft == 0L -> "Due today"
    daysLeft == 1L -> "1 day left"
    else -> "$daysLeft days left"
}