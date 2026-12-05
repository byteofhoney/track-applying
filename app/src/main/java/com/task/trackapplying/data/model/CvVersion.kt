package com.task.trackapplying.data.model

import java.time.LocalDate

/** A saved CV version..Stores a name and note only, not the file. */
data class CvVersion(
    val id: Long = 0,
    val name: String,
    val note: String = "",
    val updatedAt: LocalDate
)

/** A CV together with how many applications use it, shown as "Used in 4 applications". */
data class CvVersionWithUsage(
    val cv: CvVersion,
    val usageCount: Int
)