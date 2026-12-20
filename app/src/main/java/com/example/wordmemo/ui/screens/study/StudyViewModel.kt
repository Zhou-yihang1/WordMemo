package com.example.wordmemo.ui.screens.study

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.SettingsRepository
import com.example.wordmemo.data.repository.StudySession
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StudyUiState(
    val isLoading: Boolean = true,
    val session: StudySession? = null,
    val currentIndex: Int = 0,
    val frontShown: Boolean = true,
    val answeredCount: Int = 0,
    val finished: Boolean = false,
    val startTimeMs: Long = 0L
)

class StudyViewModel(
    private val repository: WordRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(StudyUiState())
    val state: StateFlow<StudyUiState> = _state.asStateFlow()

    /** 进入学习页时调用，组装今日学习会话 */
    fun start() {
        viewModelScope.launch {
            val goal = settings.dailyNewGoal.first()
            val session = repository.buildStudySession(goal)
            _state.value = StudyUiState(
                isLoading = false,
                session = session,
                finished = session.cards.isEmpty(),
                startTimeMs = System.currentTimeMillis()
            )
        }
    }

    /** 翻转闪卡，查看释义 */
    fun flip() {
        _state.update { it.copy(frontShown = !it.frontShown) }
    }

    /** 应用评分并前进到下一张 */
    fun rate(rating: Int) {
        val current = _state.value
        val session = current.session ?: return
        val card = session.cards.getOrNull(current.currentIndex) ?: return

        viewModelScope.launch {
            repository.applyRating(card.word.id, rating)
            val nextIndex = current.currentIndex + 1
            _state.update {
                it.copy(
                    currentIndex = nextIndex,
                    frontShown = true,
                    answeredCount = it.answeredCount + 1,
                    finished = nextIndex >= session.cards.size
                )
            }
        }
    }
}
