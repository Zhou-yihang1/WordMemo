package com.example.wordmemo.ui.screens.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.local.entity.ReviewLogView
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class HistoryViewModel(
    repository: WordRepository
) : ViewModel() {

    val logs: StateFlow<List<ReviewLogView>> =
        repository.observeReviewHistory().stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )
}
