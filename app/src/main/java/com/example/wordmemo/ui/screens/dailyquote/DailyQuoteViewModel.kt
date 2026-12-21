package com.example.wordmemo.ui.screens.dailyquote

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.wordmemo.data.local.entity.SavedQuoteEntity
import com.example.wordmemo.data.network.DailyQuote
import com.example.wordmemo.data.repository.QuoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * 页面状态：加载中、当前句子、错误、收藏列表，以及收藏操作的短暂提示。
 */
data class DailyQuoteUiState(
    val isLoading: Boolean = false,
    val quote: DailyQuote? = null,
    val error: String? = null,
    val savedQuotes: List<SavedQuoteEntity> = emptyList(),
    val message: String? = null
)

class DailyQuoteViewModel(
    private val repository: QuoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DailyQuoteUiState())
    val uiState: StateFlow<DailyQuoteUiState> = _uiState.asStateFlow()

    init {
        // 持续观察本机收藏列表
        viewModelScope.launch {
            repository.observeSavedQuotes().collect { list ->
                _uiState.update { it.copy(savedQuotes = list) }
            }
        }
        // 进入页面先联网获取一句
        refresh()
    }

    /** 联网获取（换一句），也用于初次加载和失败重试 */
    fun refresh() {
        _uiState.update { it.copy(isLoading = true, error = null, message = null) }
        viewModelScope.launch {
            runCatching { repository.fetchFromNetwork() }
                .onSuccess { quote ->
                    _uiState.update { it.copy(isLoading = false, quote = quote) }
                }
                .onFailure { e ->
                    _uiState.update {
                        it.copy(isLoading = false, error = e.message ?: "网络请求失败，请稍后重试")
                    }
                }
        }
    }

    /** 收藏当前句子 */
    fun saveCurrent() {
        val quote = _uiState.value.quote ?: return
        viewModelScope.launch {
            val added = repository.saveQuote(quote)
            _uiState.update {
                it.copy(message = if (added) "已收藏" else "这句已经收藏过了")
            }
        }
    }

    /** 删除一条收藏 */
    fun deleteSaved(id: Long) {
        viewModelScope.launch { repository.deleteSaved(id) }
    }

    /** 清除短暂提示 */
    fun clearMessage() {
        _uiState.update { it.copy(message = null) }
    }
}
