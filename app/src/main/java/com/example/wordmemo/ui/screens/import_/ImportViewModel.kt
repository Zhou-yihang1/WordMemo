package com.example.wordmemo.ui.screens.import_

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.repository.ImportResult
import com.example.wordmemo.data.repository.WordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImportUiState(
    val importing: Boolean = false,
    val successMessage: String? = null,
    val errorMessage: String? = null
)

class ImportViewModel(
    private val repository: WordRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ImportUiState())
    val state: StateFlow<ImportUiState> = _state.asStateFlow()

    fun importCsv(content: String) {
        viewModelScope.launch {
            _state.update {
                it.copy(importing = true, successMessage = null, errorMessage = null)
            }
            when (val result = repository.importWordsFromCsv(content)) {
                is ImportResult.Success -> _state.update {
                    it.copy(
                        importing = false,
                        successMessage = "成功导入 ${result.imported} 个单词，跳过 ${result.skipped} 行"
                    )
                }
                is ImportResult.Failure -> _state.update {
                    it.copy(importing = false, errorMessage = result.message)
                }
            }
        }
    }

    fun clearMessages() {
        _state.update { it.copy(successMessage = null, errorMessage = null) }
    }
}
