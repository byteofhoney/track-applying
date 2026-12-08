package com.task.trackapplying.ui.util

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val DisplayFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault())

//date format
fun LocalDate.toDisplay(): String = format(DisplayFormat)