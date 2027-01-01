package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.NivBibleCatalog
import com.example.firebase.BibleQuestionAiResult
import com.example.firebase.BibleQuestionAnswer
import com.example.firebase.BibleQuestionsAiRepository
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AnsweredBibleQuestion(
    val id: String,
    val question: String,
    val answer: String,
    val primaryReference: String,
    val bookId: String?,
    val chapter: Int?,
    val relatedReferences: List<String>
)

sealed interface AskBibleQuestionState {
    data object Idle : AskBibleQuestionState
    data object Loading : AskBibleQuestionState
    data class Error(val message: String, val failedQuestion: String) : AskBibleQuestionState
}

data class BibleQuestionsUiState(
    val questionInput: String = "",
    val askState: AskBibleQuestionState = AskBibleQuestionState.Idle,
    val history: List<AnsweredBibleQuestion> = emptyList()
)

class BibleQuestionsViewModel(
    private val repository: BibleQuestionsAiRepository = BibleQuestionsAiRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(BibleQuestionsUiState())
    val uiState: StateFlow<BibleQuestionsUiState> = _uiState.asStateFlow()

    fun updateQuestionInput(text: String) {
        _uiState.update { it.copy(questionInput = text.take(400)) }
    }

    fun submitQuestion(overrideQuestion: String? = null) {
        val question = (overrideQuestion ?: _uiState.value.questionInput).trim()
        if (question.isEmpty()) {
            _uiState.update {
                it.copy(
                    askState = AskBibleQuestionState.Error(
                        message = "Please type a Bible question first.",
                        failedQuestion = ""
                    )
                )
            }
            return
        }
        if (_uiState.value.askState is AskBibleQuestionState.Loading) return

        _uiState.update {
            it.copy(
                questionInput = if (overrideQuestion != null) overrideQuestion else it.questionInput,
                askState = AskBibleQuestionState.Loading
            )
        }

        viewModelScope.launch {
            when (val result = repository.askQuestion(question)) {
                is BibleQuestionAiResult.Success -> {
                    val item = mapToAnsweredItem(result.data)
                    _uiState.update { current ->
                        current.copy(
                            questionInput = "",
                            askState = AskBibleQuestionState.Idle,
                            history = listOf(item) + current.history.take(29)
                        )
                    }
                }

                is BibleQuestionAiResult.Error -> {
                    _uiState.update { current ->
                        current.copy(
                            askState = AskBibleQuestionState.Error(
                                message = result.message,
                                failedQuestion = question
                            )
                        )
                    }
                }
            }
        }
    }

    fun retryLastFailed() {
        val failed = (_uiState.value.askState as? AskBibleQuestionState.Error)?.failedQuestion
        if (!failed.isNullOrBlank()) {
            submitQuestion(failed)
        } else {
            _uiState.update { it.copy(askState = AskBibleQuestionState.Idle) }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(askState = AskBibleQuestionState.Idle) }
    }

    fun clearHistory() {
        _uiState.update { it.copy(history = emptyList()) }
    }

    private fun mapToAnsweredItem(data: BibleQuestionAnswer): AnsweredBibleQuestion {
        val validBook = data.bookId
            .takeIf { it.isNotBlank() && data.chapter > 0 }
            ?.let { id -> NivBibleCatalog.books.firstOrNull { it.id == id } }
        val validChapter = if (validBook != null && data.chapter in 1..validBook.chapters) {
            data.chapter
        } else {
            null
        }
        return AnsweredBibleQuestion(
            id = UUID.randomUUID().toString(),
            question = data.question,
            answer = data.answer,
            primaryReference = data.primaryReference,
            bookId = validBook?.id,
            chapter = validChapter,
            relatedReferences = data.relatedReferences
        )
    }
}
