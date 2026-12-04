package com.example.wordmemo.ui.screens.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.WordDetail
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class DetailUiState(
    val isLoading: Boolean = true,
    val detail: WordDetail? = null,
    val error: String? = null
)

class DetailViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(DetailUiState())
    val state: StateFlow<DetailUiState> = _state.asStateFlow()

    fun load(wordId: Long) {
        viewModelScope.launch {
            val detail = repository.getWordDetail(wordId)
            _state.value = if (detail == null) {
                DetailUiState(isLoading = false, error = "未找到该单词")
            } else {
                DetailUiState(isLoading = false, detail = detail)
            }
        }
    }

    fun delete(wordId: Long, onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteWord(wordId)
            onDeleted()
        }
    }

    fun resetProgress(wordId: Long) {
        viewModelScope.launch {
            repository.resetProgress(wordId)
            val detail = repository.getWordDetail(wordId)
            _state.value = if (detail == null) {
                DetailUiState(isLoading = false, error = "未找到该单词")
            } else {
                DetailUiState(isLoading = false, detail = detail)
            }
        }
    }
}
