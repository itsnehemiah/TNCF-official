package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BibleChallengeResult
import com.example.data.ChallengeDifficulty
import com.example.data.ChallengeMode
import com.example.data.MemoryVerseChallenge
import com.example.data.TncfPreferencesRepository
import com.example.data.TriviaQuestion
import com.example.firebase.BibleChallengeAiRepository
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface TriviaRoundState {
    data object Idle : TriviaRoundState
    data object Loading : TriviaRoundState
    data class Active(
        val questions: List<TriviaQuestion>,
        val currentIndex: Int = 0,
        val selectedOptionIndex: Int? = null,
        val score: Int = 0
    ) : TriviaRoundState {
        val currentQuestion: TriviaQuestion get() = questions[currentIndex]
        val hasAnswered: Boolean get() = selectedOptionIndex != null
        val isCorrect: Boolean get() = selectedOptionIndex == currentQuestion.correctIndex
        val isLastQuestion: Boolean get() = currentIndex >= questions.lastIndex
    }
    data class Complete(
        val score: Int,
        val total: Int,
        val difficulty: ChallengeDifficulty,
        val confettiNonce: Long
    ) : TriviaRoundState
    data class Error(val message: String) : TriviaRoundState
}

sealed interface MemoryVerseRoundState {
    data object Idle : MemoryVerseRoundState
    data object Loading : MemoryVerseRoundState
    data class Active(
        val verses: List<MemoryVerseChallenge>,
        val currentIndex: Int = 0,
        val selectedOption: String? = null,
        val showHint: Boolean = false,
        val sessionCorrectCount: Int = 0
    ) : MemoryVerseRoundState {
        val currentVerse: MemoryVerseChallenge get() = verses[currentIndex]
        val hasAnswered: Boolean get() = selectedOption != null
        val isCorrect: Boolean get() = selectedOption.equals(currentVerse.answerWord, ignoreCase = true)
        val isLastInSet: Boolean get() = currentIndex >= verses.lastIndex
    }
    data class Error(val message: String) : MemoryVerseRoundState
}

data class BibleChallengeUiState(
    val mode: ChallengeMode = ChallengeMode.TRIVIA,
    val difficulty: ChallengeDifficulty = ChallengeDifficulty.ALL_AGES,
    val triviaState: TriviaRoundState = TriviaRoundState.Idle,
    val memoryState: MemoryVerseRoundState = MemoryVerseRoundState.Idle,
    val streakCount: Int = 0,
    val practicedToday: Boolean = false,
    val bestTriviaScore: Int = 0,
    val memoryVersesSolved: Int = 0,
    val roundsGeneratedCount: Int = 0
)

class BibleChallengeViewModel(application: Application) : AndroidViewModel(application) {

    private val aiRepository = BibleChallengeAiRepository()
    private val preferencesRepository = TncfPreferencesRepository(application)

    private val _uiState = MutableStateFlow(BibleChallengeUiState())
    val uiState: StateFlow<BibleChallengeUiState> = _uiState.asStateFlow()

    private val seenTriviaQuestions = mutableListOf<String>()
    private val seenMemoryReferences = mutableListOf<String>()

    init {
        viewModelScope.launch {
            preferencesRepository.preferencesFlow.collect { prefs ->
                val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.US)
                val cal = Calendar.getInstance()
                val today = formatter.format(cal.time)
                cal.add(Calendar.DAY_OF_YEAR, -1)
                val yesterday = formatter.format(cal.time)
                val lastDay = prefs.challengeLastStreakDay
                val activeStreak = when (lastDay) {
                    today, yesterday -> prefs.challengeStreakCount
                    else -> 0
                }
                _uiState.update {
                    it.copy(
                        streakCount = activeStreak,
                        practicedToday = lastDay == today,
                        bestTriviaScore = prefs.challengeBestScore,
                        memoryVersesSolved = prefs.challengeMemorySolved
                    )
                }
            }
        }
    }

    fun selectMode(mode: ChallengeMode) {
        _uiState.update { it.copy(mode = mode) }
        val state = _uiState.value
        if (mode == ChallengeMode.TRIVIA && state.triviaState is TriviaRoundState.Idle) {
            loadNewTriviaRound()
        } else if (mode == ChallengeMode.MEMORY_VERSE && state.memoryState is MemoryVerseRoundState.Idle) {
            loadNewMemoryVerses()
        }
    }

    fun selectDifficulty(difficulty: ChallengeDifficulty) {
        val current = _uiState.value
        if (current.difficulty == difficulty) return
        _uiState.update { it.copy(difficulty = difficulty) }
        if (current.mode == ChallengeMode.TRIVIA) {
            loadNewTriviaRound(difficulty)
        } else {
            loadNewMemoryVerses(difficulty)
        }
    }

    fun ensureInitialLoad() {
        val state = _uiState.value
        if (state.mode == ChallengeMode.TRIVIA && state.triviaState is TriviaRoundState.Idle) {
            loadNewTriviaRound()
        } else if (state.mode == ChallengeMode.MEMORY_VERSE && state.memoryState is MemoryVerseRoundState.Idle) {
            loadNewMemoryVerses()
        }
    }

    fun loadNewTriviaRound(targetDifficulty: ChallengeDifficulty = _uiState.value.difficulty) {
        _uiState.update {
            it.copy(
                difficulty = targetDifficulty,
                triviaState = TriviaRoundState.Loading
            )
        }
        viewModelScope.launch {
            when (val result = aiRepository.generateTriviaRound(targetDifficulty, seenTriviaQuestions.toList())) {
                is BibleChallengeResult.Success -> {
                    result.data.forEach { q ->
                        seenTriviaQuestions.add("${q.reference}: ${q.question.take(60)}")
                    }
                    while (seenTriviaQuestions.size > 40) {
                        seenTriviaQuestions.removeAt(0)
                    }
                    _uiState.update {
                        it.copy(
                            triviaState = TriviaRoundState.Active(questions = result.data),
                            roundsGeneratedCount = it.roundsGeneratedCount + 1
                        )
                    }
                }
                is BibleChallengeResult.Error -> {
                    _uiState.update {
                        it.copy(triviaState = TriviaRoundState.Error(result.message))
                    }
                }
            }
        }
    }

    fun answerTriviaQuestion(optionIndex: Int) {
        _uiState.update { state ->
            val round = state.triviaState as? TriviaRoundState.Active ?: return@update state
            if (round.hasAnswered) return@update state
            val isCorrect = optionIndex == round.currentQuestion.correctIndex
            state.copy(
                triviaState = round.copy(
                    selectedOptionIndex = optionIndex,
                    score = if (isCorrect) round.score + 1 else round.score
                )
            )
        }
    }

    fun advanceTriviaQuestion() {
        val state = _uiState.value
        val round = state.triviaState as? TriviaRoundState.Active ?: return
        if (!round.hasAnswered) return
        if (round.isLastQuestion) {
            _uiState.update {
                it.copy(
                    triviaState = TriviaRoundState.Complete(
                        score = round.score,
                        total = round.questions.size,
                        difficulty = it.difficulty,
                        confettiNonce = System.currentTimeMillis()
                    )
                )
            }
            viewModelScope.launch {
                preferencesRepository.recordChallengeActivity(
                    solvedMemoryVerse = false,
                    triviaScore = round.score
                )
            }
        } else {
            _uiState.update {
                it.copy(
                    triviaState = round.copy(
                        currentIndex = round.currentIndex + 1,
                        selectedOptionIndex = null
                    )
                )
            }
        }
    }

    fun loadNewMemoryVerses(targetDifficulty: ChallengeDifficulty = _uiState.value.difficulty) {
        _uiState.update {
            it.copy(
                difficulty = targetDifficulty,
                memoryState = MemoryVerseRoundState.Loading
            )
        }
        viewModelScope.launch {
            when (val result = aiRepository.generateMemoryVerseSet(targetDifficulty, seenMemoryReferences.toList())) {
                is BibleChallengeResult.Success -> {
                    result.data.forEach { v -> seenMemoryReferences.add(v.reference) }
                    while (seenMemoryReferences.size > 40) {
                        seenMemoryReferences.removeAt(0)
                    }
                    _uiState.update {
                        it.copy(
                            memoryState = MemoryVerseRoundState.Active(verses = result.data)
                        )
                    }
                }
                is BibleChallengeResult.Error -> {
                    _uiState.update {
                        it.copy(memoryState = MemoryVerseRoundState.Error(result.message))
                    }
                }
            }
        }
    }

    fun toggleMemoryHint() {
        _uiState.update { state ->
            val round = state.memoryState as? MemoryVerseRoundState.Active ?: return@update state
            state.copy(memoryState = round.copy(showHint = !round.showHint))
        }
    }

    fun answerMemoryVerse(word: String) {
        val state = _uiState.value
        val round = state.memoryState as? MemoryVerseRoundState.Active ?: return
        if (round.hasAnswered) return
        val isCorrect = word.equals(round.currentVerse.answerWord, ignoreCase = true)
        _uiState.update {
            it.copy(
                memoryState = round.copy(
                    selectedOption = word,
                    sessionCorrectCount = if (isCorrect) round.sessionCorrectCount + 1 else round.sessionCorrectCount
                )
            )
        }
        if (isCorrect) {
            viewModelScope.launch {
                preferencesRepository.recordChallengeActivity(
                    solvedMemoryVerse = true,
                    triviaScore = null
                )
            }
        }
    }

    fun advanceMemoryVerse() {
        val state = _uiState.value
        val round = state.memoryState as? MemoryVerseRoundState.Active ?: return
        if (!round.hasAnswered) return
        if (round.isLastInSet) {
            loadNewMemoryVerses(state.difficulty)
        } else {
            _uiState.update {
                it.copy(
                    memoryState = round.copy(
                        currentIndex = round.currentIndex + 1,
                        selectedOption = null,
                        showHint = false
                    )
                )
            }
        }
    }
}
