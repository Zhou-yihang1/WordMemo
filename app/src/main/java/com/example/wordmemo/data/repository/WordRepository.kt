package com.example.wordmemo.data.repository

import android.content.Context
import com.example.wordmemo.core.algorithm.EbbinghausScheduler
import com.example.wordmemo.data.local.dao.ProgressDao
import com.example.wordmemo.data.local.dao.ReviewLogDao
import com.example.wordmemo.data.local.dao.WordDao
import com.example.wordmemo.data.local.entity.ReviewLogEntity
import com.example.wordmemo.data.local.entity.WordEntity
import com.example.wordmemo.data.local.entity.WordProgressEntity
import com.example.wordmemo.data.local.entity.WordWithProgress
import com.example.wordmemo.data.local.entity.StatusCount
import com.example.wordmemo.data.local.entity.DailyCount
import com.example.wordmemo.data.local.entity.ReviewLogView
import com.example.wordmemo.util.CsvParser
import kotlinx.coroutines.flow.Flow
import kotlin.math.min

/**
 * 应用唯一数据仓库：UI 只与它交互，内部组合 Room 与艾宾浩斯算法。
 */
class WordRepository(
    private val appContext: Context,
    private val wordDao: WordDao,
    private val progressDao: ProgressDao,
    private val reviewLogDao: ReviewLogDao
) {

    // ---------- 列表 / 搜索 ----------
    fun observeWordsWithProgress(): Flow<List<WordWithProgress>> =
        wordDao.observeWordsWithProgress()

    fun searchWithProgress(keyword: String): Flow<List<WordWithProgress>> =
        wordDao.searchWithProgress(keyword)

    fun observeDecks(): Flow<List<String>> = wordDao.observeDecks()

    suspend fun getWordDetail(id: Long): WordDetail? {
        val word = wordDao.getWordById(id) ?: return null
        return WordDetail(word, progressDao.getProgressForWord(id))
    }

    suspend fun deleteWord(id: Long) {
        wordDao.deleteById(id)
        progressDao.deleteByWordId(id)
        reviewLogDao.deleteByWordId(id)
    }

    /** 重置该单词的学习进度，使其回到"新词"状态；保留历史复习日志用于统计 */
    suspend fun resetProgress(wordId: Long) {
        progressDao.deleteByWordId(wordId)
    }

    // ---------- 今日概览 ----------
    fun observeDueCount(now: Long): Flow<Int> =
        progressDao.observeDueCount(now, WordProgressEntity.STATUS_MASTERED)

    fun observeStatusCounts(): Flow<List<StatusCount>> =
        progressDao.observeStatusCounts()

    fun observeMasteredCount(): Flow<Int> =
        progressDao.observeMasteredCount(WordProgressEntity.STATUS_MASTERED)

    fun observeDailyCounts(since: Long, dayMillis: Long): Flow<List<DailyCount>> =
        reviewLogDao.observeDailyCounts(since, dayMillis)

    /** 学习记录页：带单词文本的复习历史 */
    fun observeReviewHistory(limit: Int = 200): Flow<List<ReviewLogView>> =
        reviewLogDao.observeLogViews(limit)

    suspend fun countWords(): Int = wordDao.countWords()

    // ---------- 种子数据 ----------
    /** 首次启动时把内置词库写入数据库；已有数据则跳过 */
    suspend fun ensureSeedData() {
        if (wordDao.countWords() > 0) return
        val csv = appContext.assets.open("seed_words.csv")
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        val (words, _) = parseCsvToWords(csv, deck = "四级核心词")
        if (words.isNotEmpty()) wordDao.insertAll(words)
    }

    // ---------- 学习会话 ----------
    /** 组装今日学习队列：先到期复习，再按配额加入新词 */
    suspend fun buildStudySession(dailyNewGoal: Int): StudySession {
        val now = System.currentTimeMillis()

        val dueProgress = progressDao.getDueReviews(
            now, WordProgressEntity.STATUS_MASTERED
        )
        val dueWords = if (dueProgress.isEmpty()) emptyList()
        else wordDao.getWordsByIds(dueProgress.map { it.wordId })
        val wordById = dueWords.associateBy { it.id }
        val dueCards = dueProgress.mapNotNull { p ->
            wordById[p.wordId]?.let { StudyCard(it, false, p) }
        }

        val newCards = wordDao.getNewWords(dailyNewGoal)
            .map { StudyCard(it, true, null) }

        return StudySession(
            cards = dueCards + newCards,
            dueReviewCount = dueCards.size,
            newWordCount = newCards.size
        )
    }

    /** 应用一次评分：跑算法、更新进度、写日志 */
    suspend fun applyRating(wordId: Long, rating: Int) {
        val now = System.currentTimeMillis()
        val existing = progressDao.getProgressForWord(wordId)
        val input = existing?.let {
            EbbinghausScheduler.ScheduleInput(
                status = it.status,
                stage = it.stage,
                repetitions = it.repetitions,
                lapses = it.lapses,
                ease = it.ease
            )
        } ?: EbbinghausScheduler.ScheduleInput.forNewWord()

        val result = EbbinghausScheduler.schedule(input, rating, now)

        progressDao.upsert(
            WordProgressEntity(
                wordId = wordId,
                status = result.status,
                stage = result.stage,
                repetitions = result.repetitions,
                lapses = result.lapses,
                ease = result.ease,
                lastReviewedAt = result.lastReviewedAt,
                nextReviewAt = result.nextReviewAt
            )
        )
        reviewLogDao.insert(
            ReviewLogEntity(
                wordId = wordId,
                rating = rating,
                reviewedAt = now,
                intervalDays = result.intervalDays,
                isNewWord = existing == null
            )
        )
    }

    // ---------- 测试模式 ----------
    /** 生成选择题，英译中 / 中译英交替 */
    suspend fun buildQuiz(questionCount: Int): List<QuizQuestion> {
        val total = wordDao.countWords()
        if (total == 0) return emptyList()
        val count = min(questionCount, total)
        val seeds = wordDao.getRandomWordsLimit(count)

        return seeds.mapIndexed { index, w ->
            val askEnToZh = index % 2 == 0
            val correct = if (askEnToZh) w.meaning else w.word
            val distractors = wordDao.getRandomWords(w.id, 8)
                .map { if (askEnToZh) it.meaning else it.word }
                .filter { it != correct }
                .distinct()
                .take(3)
            val options = (distractors + correct).shuffled()
            val prompt = if (askEnToZh)
                "选出 \"${w.word}\" 的正确释义"
            else
                "选出释义 \"${w.meaning}\" 对应的单词"
            QuizQuestion(w, prompt, options, correct, askEnToZh)
        }
    }

    // ---------- 词库导入 ----------
    suspend fun importWordsFromCsv(content: String): ImportResult {
        return try {
            val (words, malformed) = parseCsvToWords(content, deck = "导入词库")
            if (words.isEmpty()) {
                ImportResult.Failure("没有有效行：每行至少需包含 单词、音标、释义 三列")
            } else {
                wordDao.insertAll(words)
                ImportResult.Success(imported = words.size, skipped = malformed)
            }
        } catch (e: Exception) {
            ImportResult.Failure("解析失败：${e.message}")
        }
    }

    /** 把 CSV 文本解析为单词列表，返回 (单词, 畸形行数)；自动跳过表头 */
    private fun parseCsvToWords(content: String, deck: String): Pair<List<WordEntity>, Int> {
        val rows = CsvParser.parse(content)
        if (rows.isEmpty()) return emptyList<WordEntity>() to 0

        val dataRows = if (
            rows.first().firstOrNull()?.trim()?.lowercase() == "word"
        ) rows.drop(1) else rows

        var malformed = 0
        val words = mutableListOf<WordEntity>()
        for (cells in dataRows) {
            val w = cells.getOrNull(0)?.trim().orEmpty()
            val meaning = cells.getOrNull(2)?.trim().orEmpty()
            if (w.isEmpty() || meaning.isEmpty()) {
                malformed++
                continue
            }
            words.add(
                WordEntity(
                    word = w,
                    phonetic = cells.getOrNull(1)?.takeIf { it.isNotBlank() },
                    meaning = meaning,
                    example = cells.getOrNull(3)?.takeIf { it.isNotBlank() },
                    deck = deck
                )
            )
        }
        return words to malformed
    }
}
