package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "devotional_completions")
data class DevotionalCompletion(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // format "yyyy-MM-dd"
    val mood: String, // Ansioso, Cansado, Sem Direção, Em Paz, Grato
    val completedAt: Long = System.currentTimeMillis(),
    val durationSeconds: Int = 180, // Default 3 mins
    val wordRegistered: String? = null
)

@Entity(tableName = "prayers")
data class Prayer(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val category: String, // Família, Trabalho, Saúde, Finanças, Relacionamentos, Outros
    val isAnswered: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val answeredAt: Long? = null
)

@Entity(tableName = "journal_entries")
data class JournalEntry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val text: String,
    val dateString: String, // format "yyyy-MM-dd"
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "words_mural")
data class WordMural(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val word: String,
    val devotionalTitle: String,
    val createdAt: Long = System.currentTimeMillis()
)
