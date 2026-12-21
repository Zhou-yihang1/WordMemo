package com.example.wordmemo.di

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.wordmemo.data.repository.QuoteRepository
import com.example.wordmemo.data.repository.SettingsRepository
import com.example.wordmemo.data.repository.WordRepository
import com.example.wordmemo.ui.screens.dailyquote.DailyQuoteViewModel
import com.example.wordmemo.ui.screens.detail.DetailViewModel
import com.example.wordmemo.ui.screens.history.HistoryViewModel
import com.example.wordmemo.ui.screens.home.HomeViewModel
import com.example.wordmemo.ui.screens.import_.ImportViewModel
import com.example.wordmemo.ui.screens.quiz.QuizViewModel
import com.example.wordmemo.ui.screens.stats.StatsViewModel
import com.example.wordmemo.ui.screens.study.StudyViewModel
import com.example.wordmemo.ui.screens.wordlist.WordListViewModel

/**
 * 统一 ViewModel 工厂：根据类型创建对应 ViewModel，注入仓库。
 */
class WordMemoViewModelFactory(
    private val wordRepository: WordRepository,
    private val settingsRepository: SettingsRepository,
    private val quoteRepository: QuoteRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val viewModel: ViewModel = when {
            modelClass.isAssignableFrom(HomeViewModel::class.java) ->
                HomeViewModel(wordRepository, settingsRepository)
            modelClass.isAssignableFrom(WordListViewModel::class.java) ->
                WordListViewModel(wordRepository)
            modelClass.isAssignableFrom(DetailViewModel::class.java) ->
                DetailViewModel(wordRepository)
            modelClass.isAssignableFrom(StudyViewModel::class.java) ->
                StudyViewModel(wordRepository, settingsRepository)
            modelClass.isAssignableFrom(QuizViewModel::class.java) ->
                QuizViewModel(wordRepository)
            modelClass.isAssignableFrom(StatsViewModel::class.java) ->
                StatsViewModel(wordRepository)
            modelClass.isAssignableFrom(ImportViewModel::class.java) ->
                ImportViewModel(wordRepository)
            modelClass.isAssignableFrom(DailyQuoteViewModel::class.java) ->
                DailyQuoteViewModel(quoteRepository)
            modelClass.isAssignableFrom(HistoryViewModel::class.java) ->
                HistoryViewModel(wordRepository)
            else -> throw IllegalArgumentException("未知 ViewModel：${modelClass.name}")
        }

        @Suppress("UNCHECKED_CAST")
        return viewModel as T
    }
}
