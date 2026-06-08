package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DevotionalCompletion::class,
        Prayer::class,
        JournalEntry::class,
        WordMural::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PresencaDatabase : RoomDatabase() {
    abstract fun presencaDao(): PresencaDao

    companion object {
        @Volatile
        private var INSTANCE: PresencaDatabase? = null

        fun getDatabase(context: Context): PresencaDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    PresencaDatabase::class.java,
                    "presenca_database"
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
