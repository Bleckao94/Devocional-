package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface PresencaDao {

    // Devotional completions
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDevotionalCompletion(completion: DevotionalCompletion)

    @Query("SELECT * FROM devotional_completions ORDER BY completedAt DESC")
    fun getAllDevotionalCompletions(): Flow<List<DevotionalCompletion>>

    // Prayers
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayer(prayer: Prayer)

    @Update
    suspend fun updatePrayer(prayer: Prayer)

    @Delete
    suspend fun deletePrayer(prayer: Prayer)

    @Query("SELECT * FROM prayers ORDER BY createdAt DESC")
    fun getAllPrayers(): Flow<List<Prayer>>

    // Journal
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertJournalEntry(entry: JournalEntry)

    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun getAllJournalEntries(): Flow<List<JournalEntry>>

    // Words Mural
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWord(word: WordMural)

    @Query("SELECT * FROM words_mural ORDER BY createdAt DESC")
    fun getAllWords(): Flow<List<WordMural>>

    @Delete
    suspend fun deleteWord(word: WordMural)
}
