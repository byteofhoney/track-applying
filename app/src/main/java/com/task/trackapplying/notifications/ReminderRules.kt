package com.task.trackapplying.notifications

import com.task.trackapplying.data.model.ApplicationStatus
import com.task.trackapplying.data.model.JobApplication
import com.task.trackapplying.data.model.daysUntil
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime

/** Reminders arrive at this hour (24 h clock) on the reminder day. */
const val REMINDER_HOUR = 9

/** If the reminder day is today but the hour has passed, remind this many minutes from now. */
const val SAME_DAY_LATE_DELAY_MINUTES = 1L

const val REMINDER_TITLE = "Deadline coming up"

/** Offer and Rejected applications are finished, so they never send reminders. */
fun isOpenForReminder(status: ApplicationStatus): Boolean =
    status == ApplicationStatus.SAVED ||
            status == ApplicationStatus.APPLIED ||
            status == ApplicationStatus.INTERVIEW

/**
 * How long from [now] until this application's reminder should fire, or null if no reminder should be set.
 * - Reminder day = deadline minus "remind days before".
 * - Reminder day in the future: fire at 9:00 that day.
 * - Reminder day is today: fire at 9:00 if that is still ahead, otherwise in about 1 minute.
 * - Reminder day already passed, or the application is finished: no reminder.
 */
fun reminderDelay(application: JobApplication, now: LocalDateTime): Duration? {
    if (!isOpenForReminder(application.status)) return null

    val reminderDay = application.deadline.minusDays(application.remindDaysBefore.toLong())
    if (reminderDay.isBefore(now.toLocalDate())) return null

    val planned = reminderDay.atTime(REMINDER_HOUR, 0)
    return if (planned.isAfter(now)) {
        Duration.between(now, planned)
    } else {
        Duration.ofMinutes(SAME_DAY_LATE_DELAY_MINUTES)
    }
}

/** The notification text, */
fun reminderBody(application: JobApplication, today: LocalDate): String {
    val whenText = when (val days = daysUntil(application.deadline, today)) {
        in Long.MIN_VALUE..-1L -> "has passed its deadline"
        0L -> "is due today"
        1L -> "is due tomorrow"
        else -> "is due in $days days"
    }
    return "${application.company} (${application.role}) $whenText"
}

/** A stable notification id for each application, so a new reminder replaces the old one. */
fun notificationIdFor(applicationId: Long): Int = (applicationId and 0x7FFFFFFF).toInt()