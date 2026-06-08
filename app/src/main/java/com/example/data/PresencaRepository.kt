package com.example.data

import kotlinx.coroutines.flow.Flow

class PresencaRepository(private val dao: PresencaDao) {

    val allCompletions: Flow<List<DevotionalCompletion>> = dao.getAllDevotionalCompletions()
    val allPrayers: Flow<List<Prayer>> = dao.getAllPrayers()
    val allJournalEntries: Flow<List<JournalEntry>> = dao.getAllJournalEntries()
    val allWords: Flow<List<WordMural>> = dao.getAllWords()

    suspend fun insertDevotionalCompletion(completion: DevotionalCompletion) {
        dao.insertDevotionalCompletion(completion)
    }

    suspend fun insertPrayer(prayer: Prayer) {
        dao.insertPrayer(prayer)
    }

    suspend fun updatePrayer(prayer: Prayer) {
        dao.updatePrayer(prayer)
    }

    suspend fun deletePrayer(prayer: Prayer) {
        dao.deletePrayer(prayer)
    }

    suspend fun insertJournalEntry(entry: JournalEntry) {
        dao.insertJournalEntry(entry)
    }

    suspend fun insertWord(word: WordMural) {
        dao.insertWord(word)
    }

    suspend fun deleteWord(word: WordMural) {
        dao.deleteWord(word)
    }
}
