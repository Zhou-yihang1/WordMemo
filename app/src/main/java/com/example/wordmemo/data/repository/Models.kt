package com.example.wordmemo.data.repository

import com.example.wordmemo.data.local.entity.WordEntity
import com.example.wordmemo.data.local.entity.WordProgressEntity

/** 学习会话中的一张卡片，携带该词当前进度 */
data class StudyCard(
    val word: WordEntity,
    val isNew: Boolean,
    val existingProgress: WordProgressEntity?
)

/** 一次学习会话：到期复习 + 每日新词 */
data class StudySession(
    val cards: List<StudyCard>,
    val dueReviewCount: Int,
    val newWordCount: Int
) {
    val total: Int get() = cards.size
}

/** 测试模式中的一道选择题 */
data class QuizQuestion(
    val word: WordEntity,
    val prompt: String,
    val options: List<String>,
    val correctAnswer: String,
    val askEnglishToChinese: Boolean
)

/** 词库导入结果 */
sealed class ImportResult {
    data class Success(val imported: Int, val skipped: Int) : ImportResult()
    data class Failure(val message: String) : ImportResult()
}

/** 单词详情：内容 + 进度 */
data class WordDetail(
    val word: WordEntity,
    val progress: WordProgressEntity?
)
