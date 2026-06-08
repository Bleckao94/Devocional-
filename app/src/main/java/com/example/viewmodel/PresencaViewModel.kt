package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.api.GeminiApiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class PresencaViewModel(private val repository: PresencaRepository) : ViewModel() {

    // Selected state of heart for recommendations
    private val _selectedMood = MutableStateFlow<String?>(null)
    val selectedMood: StateFlow<String?> = _selectedMood.asStateFlow()

    // Active devotional for the "Momento com Deus" tab
    val activeDevotional: StateFlow<Devotional> = _selectedMood
        .map { mood -> DevotionalData.getDevotionalForMood(mood) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DevotionalData.defaultDevotional
        )

    // Room Database flows
    val allCompletions: StateFlow<List<DevotionalCompletion>> = repository.allCompletions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPrayers: StateFlow<List<Prayer>> = repository.allPrayers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allJournalEntries: StateFlow<List<JournalEntry>> = repository.allJournalEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWords: StateFlow<List<WordMural>> = repository.allWords
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // UI state for IA Cristã Chat
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    fun selectMood(mood: String) {
        _selectedMood.value = mood
    }

    // Completion action
    fun completeActiveDevotional(wordToRegister: String?) {
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            val currentMood = _selectedMood.value ?: "Geral"
            val dev = activeDevotional.value

            // Insert completion
            repository.insertDevotionalCompletion(
                DevotionalCompletion(
                    date = todayStr,
                    mood = currentMood,
                    wordRegistered = wordToRegister
                )
            )

            // If word is registered, also insert to Word Mural
            if (!wordToRegister.isNullOrBlank()) {
                repository.insertWord(
                    WordMural(
                        word = wordToRegister.trim(),
                        devotionalTitle = dev.title
                    )
                )
            }
        }
    }

    // Prayers
    fun addPrayer(text: String, category: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            repository.insertPrayer(
                Prayer(text = text, category = category)
            )
        }
    }

    fun togglePrayerAnswered(prayer: Prayer) {
        viewModelScope.launch {
            val updated = prayer.copy(
                isAnswered = !prayer.isAnswered,
                answeredAt = if (!prayer.isAnswered) System.currentTimeMillis() else null
            )
            repository.updatePrayer(updated)
        }
    }

    fun deletePrayer(prayer: Prayer) {
        viewModelScope.launch {
            repository.deletePrayer(prayer)
        }
    }

    // Journal
    fun addJournalEntry(text: String) {
        if (text.isBlank()) return
        viewModelScope.launch {
            val todayStr = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            repository.insertJournalEntry(
                JournalEntry(text = text, dateString = todayStr)
            )
        }
    }

    // Mural
    fun deleteWordFromMural(word: WordMural) {
        viewModelScope.launch {
            repository.deleteWord(word)
        }
    }

    fun addManualWordToMural(word: String, reason: String) {
        if (word.isBlank()) return
        viewModelScope.launch {
            repository.insertWord(
                WordMural(word = word.trim(), devotionalTitle = reason)
            )
        }
    }

    // IA Cristã Service API Query
    fun askAiSpiritualCounsel(prompt: String) {
        if (prompt.isBlank()) return
        viewModelScope.launch {
            _aiLoading.value = true
            _aiResponse.value = null
            
            val systemInstruction = """
                Você é o Assistente da IA Cristã de aconselhamento pastoral e devocional.
                Seu objetivo é dar respostas exclusivamente baseadas em princípios bíblicos, com amor, empatia, graça e esperança.
                Sempre cite versículos consoladores adequados ao tema, em português.
                Mantenha as respostas curtas, profundas e pastorais. Nunca debata teologia de forma agressiva.
                Aborde o usuário com ternura, como um irmão na caminhada cristã.
            """.trimIndent()

            val reply = GeminiApiClient.generateAssistantResponse(prompt, systemInstruction)
            _aiResponse.value = reply
            _aiLoading.value = false
        }
    }

    fun clearAiResponse() {
        _aiResponse.value = null
    }

    // --- Dynamic Calculation of Stats & Spiritual Growth Stage ---

    // 1. Calculate general stats
    val stats = combine(allCompletions, allPrayers) { completions, prayers ->
        val consecutiveDays = calculateConsecutiveDays(completions)
        val prayersCount = prayers.size
        val answeredPrayersCount = prayers.count { it.isAnswered }
        val devocionaisConcluidos = completions.size
        val tempoDedicadoMinutos = devocionaisConcluidos * 3

        SpiritualStats(
            streakDays = consecutiveDays,
            prayersCount = prayersCount,
            answeredPrayersCount = answeredPrayersCount,
            devotionalsCompleted = devocionaisConcluidos,
            totalTimeMinutes = tempoDedicadoMinutos
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SpiritualStats())

    // 2. Spiritual growth level
    val spiritualGrowthStage: StateFlow<SpiritualGrowthStage> = allCompletions
        .map { completions ->
            val count = completions.size
            when {
                count <= 2 -> SpiritualGrowthStage.SEMENTE
                count <= 7 -> SpiritualGrowthStage.RAIZ
                count <= 15 -> SpiritualGrowthStage.CRESCIMENTO
                count <= 25 -> SpiritualGrowthStage.FLORESCIMENTO
                else -> SpiritualGrowthStage.FRUTIFICACAO
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), SpiritualGrowthStage.SEMENTE)

    // Helper to calculate consecutive days streak
    private fun calculateConsecutiveDays(completions: List<DevotionalCompletion>): Int {
        if (completions.isEmpty()) return 0
        
        val format = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val completedDatesString = completions.map { it.date }.toSet()
        
        val cal = Calendar.getInstance()
        val todayStr = format.format(cal.time)
        
        cal.add(Calendar.DAY_OF_YEAR, -1)
        val yesterdayStr = format.format(cal.time)

        // If today or yesterday is not in the completions list, streak is 0
        if (!completedDatesString.contains(todayStr) && !completedDatesString.contains(yesterdayStr)) {
            return 0
        }

        var streak = 0
        val checkCal = Calendar.getInstance()
        
        // Let's start check from today or yesterday depending on presence
        if (!completedDatesString.contains(todayStr)) {
            checkCal.add(Calendar.DAY_OF_YEAR, -1)
        }

        while (true) {
            val dateStr = format.format(checkCal.time)
            if (completedDatesString.contains(dateStr)) {
                streak++
                checkCal.add(Calendar.DAY_OF_YEAR, -1)
            } else {
                break
            }
        }
        return streak
    }
}

// Stats helper
data class SpiritualStats(
    val streakDays: Int = 0,
    val prayersCount: Int = 0,
    val answeredPrayersCount: Int = 0,
    val devotionalsCompleted: Int = 0,
    val totalTimeMinutes: Int = 0
)

// Growth Stages details
enum class SpiritualGrowthStage(val portugueseName: String, val description: String, val icon: String, val requirement: String) {
    SEMENTE(
        portugueseName = "Semente",
        description = "Sua jornada com o Senhor está apenas começando. A palavra está sendo plantada no seu solo espiritual.",
        icon = "🌱",
        requirement = "Conclua seus primeiros 2 devocionais para se enraizar."
    ),
    RAIZ(
        portugueseName = "Raiz",
        description = "Sua fé está começando a criar raízes sólidas e profundas através de sua dedicação diária.",
        icon = "🌾",
        requirement = "Conclua 8 devocionais para começar a crescer visivelmente."
    ),
    CRESCIMENTO(
        portugueseName = "Crescimento",
        description = "Como uma árvore jovem, você está crescendo firmemente na sabedoria do Altíssimo.",
        icon = "🌿",
        requirement = "Conclua 16 devocionais para começar a florescer."
    ),
    FLORESCIMENTO(
        portugueseName = "Florescimento",
        description = "Sua devoção exala um perfume agradável a Deus e traz inspiração para quem está por perto.",
        icon = "🌸",
        requirement = "Conclua 26 devocionais para começar a produzir muitos frutos duradouros."
    ),
    FRUTIFICACAO(
        portugueseName = "Frutificação",
        description = "Uma vida repleta do fruto do Espírito Santo (Amor, Alegria, Paz, Paciência, Mansidão...) para abençoar o mundo.",
        icon = "🍎",
        requirement = "Nível máximo alcançado! Continue permanecendo na Videira diariamente."
    )
}

// Simple Factory for ViewModel instantiation without complex DI
class PresencaViewModelFactory(private val repository: PresencaRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(PresencaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return PresencaViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
