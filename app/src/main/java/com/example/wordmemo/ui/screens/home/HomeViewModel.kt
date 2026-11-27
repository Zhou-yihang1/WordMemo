package com.example.wordmemo.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.SettingsRepository
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val isLoading: Boolean = true,
    val dueCount: Int = 0,
    val newAvailable: Int = 0,
    val masteredCount: Int = 0,
    val totalWords: Int = 0,
    val dailyGoal: Int = 10
)

class HomeViewModel(
    private val repository: WordRepository,
    private val settings: SettingsRepository
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = combine(
        repository.observeDueCount(System.currentTimeMillis()),
        repository.observeStatusCounts(),
        repository.observeMasteredCount(),
        settings.dailyNewGoal,
        repository.observeWordsWithProgress()
    ) { dueCount, statusCounts, masteredCount, dailyGoal, allWords ->
        val totalWords = allWords.size
        val withProgress = statusCounts.sumOf { it.count }
        HomeUiState(
            isLoading = false,
            dueCount = dueCount,
            newAvailable = totalWords - withProgress,
            masteredCount = masteredCount,
            totalWords = totalWords,
            dailyGoal = dailyGoal
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )
}
