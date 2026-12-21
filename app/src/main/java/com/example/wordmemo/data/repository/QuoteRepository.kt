package com.example.wordmemo.data.repository

import com.example.wordmemo.data.local.dao.SavedQuoteDao
import com.example.wordmemo.data.local.entity.SavedQuoteEntity
import com.example.wordmemo.data.network.DailyQuote
import com.example.wordmemo.data.network.DailyQuoteApi
import kotlinx.coroutines.flow.Flow

/**
 * 每日一句仓库：把“联网获取”和“本地收藏”组合在一起，UI 只与它交互。
 */
class QuoteRepository(
    private val savedQuoteDao: SavedQuoteDao
) {

    /** 联网获取一句新句子 */
    suspend fun fetchFromNetwork(): DailyQuote = DailyQuoteApi.fetchQuote()

    /** 观察本机收藏的句子 */
    fun observeSavedQuotes(): Flow<List<SavedQuoteEntity>> = savedQuoteDao.observeAll()

    /**
     * 收藏当前句子，按正文去重；返回 true 表示新增成功，false 表示已收藏过。
     */
    suspend fun saveQuote(quote: DailyQuote): Boolean {
        if (savedQuoteDao.countByContent(quote.content) > 0) return false
        savedQuoteDao.insert(
            SavedQuoteEntity(
                content = quote.content,
                source = quote.source,
                author = quote.author,
                savedAt = System.currentTimeMillis()
            )
        )
        return true
    }

    /** 删除一条收藏 */
    suspend fun deleteSaved(id: Long) = savedQuoteDao.deleteById(id)
}
