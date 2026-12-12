package com.task.trackapplying.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ApplicationDao {

    /** Every application, soonest deadline first. */
    @Query("SELECT * FROM applications ORDER BY deadline ASC, id DESC")
    fun observeAll(): Flow<List<ApplicationEntity>>

    /** One application, kept live. Emits null if it does not exist (for example after deletion). */
    @Query("SELECT * FROM applications WHERE id = :id")
    fun observeById(id: Long): Flow<ApplicationEntity?>

    @Query("SELECT * FROM applications WHERE id = :id")
    suspend fun getById(id: Long): ApplicationEntity?

    /** Inserts a new application, or updates it if the id already exists. */
    @Upsert
    suspend fun upsert(application: ApplicationEntity): Long

    @Query("DELETE FROM applications WHERE id = :id")
    suspend fun deleteById(id: Long)
}