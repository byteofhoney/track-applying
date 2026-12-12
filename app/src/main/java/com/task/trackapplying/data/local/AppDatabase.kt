package com.task.trackapplying.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters

/** The app's local SQLite database. Works fully offline and survives restarts. */
@Database(
    entities = [CvVersionEntity::class, ApplicationEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun applicationDao(): ApplicationDao
    abstract fun cvVersionDao(): CvVersionDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        /** Returns the single shared database, creating the file on first use. */
        fun getInstance(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "trackapplying.db"
                ).build().also { instance = it }
            }
    }
}