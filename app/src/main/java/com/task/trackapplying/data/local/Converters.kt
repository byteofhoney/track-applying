package com.task.trackapplying.data.local

import androidx.room.TypeConverter
import com.task.trackapplying.data.model.ApplicationStatus
import java.time.LocalDate

/** Teaches Room how to store types : dates and statuses. */
class Converters {

    /** LocalDate is stored as a Long: the number of days since 1 Jan 1970. */
    @TypeConverter
    fun fromEpochDay(value: Long?): LocalDate? = value?.let { LocalDate.ofEpochDay(it) }

    @TypeConverter
    fun toEpochDay(date: LocalDate?): Long? = date?.toEpochDay()

    /** A status is stored as its name, for example "APPLIED". */
    @TypeConverter
    fun fromStatus(status: ApplicationStatus): String = status.name

    /** Unknown text falls back to APPLIED instead of crashing the app. */
    @TypeConverter
    fun toStatus(value: String): ApplicationStatus =
        ApplicationStatus.entries.find { it.name == value } ?: ApplicationStatus.APPLIED
}