package com.example.wordmemo.ui.screens.wordlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.WordRepository
import com.example.wordmemo.data.local.entity.WordWithProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class WordListUiState(
    val isLoading: Boolean = true,
    val query: String = "",
    val items: List<WordWithProgress> = emptyList()
)

class WordListViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val query = MutableStateFlow("")

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val uiState: StateFlow<WordListUiState> = query
        .flatMapLatest { q ->
            val flow = if (q.isBlank()) repository.observeWordsWithProgress()
            else repository.searchWithProgress(q.trim())
            flow.map { items -> q to items }
        }
        .map { (q, items) ->
            WordListUiState(isLoading = false, query = q, items = items)
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = WordListUiState()
        )

    fun onQueryChange(value: String) {
        query.value = value
    }
}
