package com.task.trackapplying.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DisplayFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

//date format
fun LocalDate.toDisplay(): String = format(DisplayFormat)

private val ShortFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())

/** Short date..date month. If the date is from another year than [today], the year is added. */
fun LocalDate.toShortDisplay(today: LocalDate = LocalDate.now()): String =
    if (year == today.year) format(ShortFormat) else toDisplay()