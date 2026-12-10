package com.task.trackapplying.data.model

const val MIN_REMINDER_DAYS = 1
const val MAX_REMINDER_DAYS = 14

/** Keeps a reminder value inside the allowed range of 1 to 14 days. */
fun clampReminderDays(days: Int): Int = days.coerceIn(MIN_REMINDER_DAYS, MAX_REMINDER_DAYS)

/**
 * The app's settings.
 * [darkTheme] is null until the user flips the switch means "follow the phone's theme".
 */
data class AppSettings(
    val defaultReminderDays: Int = 3,
    val darkTheme: Boolean? = null
)