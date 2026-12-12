package com.task.trackapplying.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate

/** The cv_versions table: one row per saved CV version. Only text is stored, not the file. */
@Entity(tableName = "cv_versions")
data class CvVersionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0, // 0 means "new": the database assigns a real id
    val name: String,
    val note: String,
    val updatedAt: LocalDate
)