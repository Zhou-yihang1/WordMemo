package com.example.wordmemo.ui.screens.quiz

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.QuizQuestion
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
    val isLoading: Boolean = true,
    val questions: List<QuizQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val selectedAnswer: String? = null,
    val answered: Boolean = false,
    val correctCount: Int = 0,
    val finished: Boolean = false,
    val notEnoughWords: Boolean = false
)

class QuizViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(QuizUiState())
    val state: StateFlow<QuizUiState> = _state.asStateFlow()

    fun start(questionCount: Int = 10) {
        viewModelScope.launch {
            val questions = repository.buildQuiz(questionCount)
            _state.value = if (questions.isEmpty()) {
                QuizUiState(isLoading = false, notEnoughWords = true)
            } else {
                QuizUiState(isLoading = false, questions = questions)
            }
        }
    }

    fun select(answer: String) {
        val current = _state.value
        if (current.answered) return
        val question = current.questions.getOrNull(current.currentIndex) ?: return

        _state.update {
            it.copy(
                selectedAnswer = answer,
                answered = true,
                correctCount = it.correctCount +
                    if (answer == question.correctAnswer) 1 else 0
            )
        }
    }

    fun next() {
        val current = _state.value
        val nextIndex = current.currentIndex + 1
        _state.update {
            it.copy(
                currentIndex = nextIndex,
                selectedAnswer = null,
                answered = false,
                finished = nextIndex >= current.questions.size
            )
        }
    }
}
