package com.example.wordmemo.di

import android.content.Context
import com.example.wordmemo.data.local.AppDatabase
import com.example.wordmemo.data.repository.QuoteRepository
import com.example.wordmemo.data.repository.SettingsRepository
import com.example.wordmemo.data.repository.WordRepository

/**
 * 手动依赖注入容器（应用级单例）。
 * 不引入 Hilt，降低配置复杂度；统一在此创建数据库与仓库。
 */
class AppContainer(context: Context) {

    private val database: AppDatabase = AppDatabase.build(context)

    val wordRepository: WordRepository = WordRepository(
        appContext = context.applicationContext,
        wordDao = database.wordDao(),
        progressDao = database.progressDao(),
        reviewLogDao = database.reviewLogDao()
    )

    val settingsRepository: SettingsRepository = SettingsRepository(context.applicationContext)

    val quoteRepository: QuoteRepository = QuoteRepository(database.savedQuoteDao())
}
