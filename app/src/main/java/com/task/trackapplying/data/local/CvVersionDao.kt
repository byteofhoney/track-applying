package com.task.trackapplying.data.local

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** One CV row together with how many applications use it. */
data class CvVersionWithUsageRow(
    @Embedded val cv: CvVersionEntity,
    val usageCount: Int
)

@Dao
interface CvVersionDao {

    /** All CVs, newest first, each with its real usage count. */
    @Query(
        """
        SELECT c.*, (SELECT COUNT(*) FROM applications a WHERE a.cvVersionId = c.id) AS usageCount
        FROM cv_versions c
        ORDER BY c.updatedAt DESC, c.id DESC
        """
    )
    fun observeAllWithUsage(): Flow<List<CvVersionWithUsageRow>>

    /** Plain list by name, for the CV dropdown on the form. */
    @Query("SELECT * FROM cv_versions ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<CvVersionEntity>>

    @Query("SELECT * FROM cv_versions WHERE id = :id")
    suspend fun getById(id: Long): CvVersionEntity?

    /** Inserts a new CV or updates it if the id already exists. */
    @Upsert
    suspend fun upsert(cv: CvVersionEntity): Long

    @Query("DELETE FROM cv_versions WHERE id = :id")
    suspend fun deleteById(id: Long)
}