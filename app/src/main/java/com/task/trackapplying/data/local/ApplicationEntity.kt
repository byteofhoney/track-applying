package com.task.trackapplying.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.task.trackapplying.data.model.ApplicationStatus
import java.time.LocalDate

/**
 * The applications table: one row per job application.
 * cvVersionId is a foreign key: it must point to a real CV or be empty (null).
 * If that CV is deleted, the link becomes null and the application is kept.
 */
@Entity(
    tableName = "applications",
    foreignKeys = [
        ForeignKey(
            entity = CvVersionEntity::class,
            parentColumns = ["id"],
            childColumns = ["cvVersionId"],
            onDelete = ForeignKey.SET_NULL
        )
    ],
    indices = [Index("cvVersionId")] // makes "used in N applications" fast to count
)
data class ApplicationEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val company: String,
    val role: String,
    val deadline: LocalDate,
    val dateApplied: LocalDate,
    val status: ApplicationStatus,
    val cvVersionId: Long?,
    val remindDaysBefore: Int,
    val notes: String
)