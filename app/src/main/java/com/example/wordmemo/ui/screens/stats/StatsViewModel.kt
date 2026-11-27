package com.example.wordmemo.ui.screens.stats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class StatsUiState(
    val isLoading: Boolean = true,
    val totalWords: Int = 0,
    val masteredCount: Int = 0,
    val statusCounts: List<com.example.wordmemo.data.local.entity.StatusCount> = emptyList(),
    val dailyCounts: List<com.example.wordmemo.data.local.entity.DailyCount> = emptyList(),
    val recentReviewTotal: Int = 0
)

class StatsViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val dayMillis = 86_400_000L
    private val since = System.currentTimeMillis() - 14 * dayMillis

    val uiState: StateFlow<StatsUiState> = combine(
        repository.observeWordsWithProgress(),
        repository.observeStatusCounts(),
        repository.observeMasteredCount(),
        repository.observeDailyCounts(since, dayMillis)
    ) { allWords, statusCounts, masteredCount, dailyCounts ->
        StatsUiState(
            isLoading = false,
            totalWords = allWords.size,
            masteredCount = masteredCount,
            statusCounts = statusCounts,
            dailyCounts = dailyCounts,
            recentReviewTotal = dailyCounts.sumOf { it.count }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = StatsUiState()
    )
}
