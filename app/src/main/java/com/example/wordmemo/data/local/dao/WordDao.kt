package com.example.wordmemo.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.wordmemo.data.local.entity.WordEntity
import com.example.wordmemo.data.local.entity.WordWithProgress
import kotlinx.coroutines.flow.Flow

@Dao
interface WordDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(words: List<WordEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(word: WordEntity): Long

    @Delete
    suspend fun delete(word: WordEntity)

    @Query("DELETE FROM words WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("SELECT * FROM words ORDER BY created_at DESC")
    fun observeAllWords(): Flow<List<WordEntity>>

    @Query(
        """
        SELECT * FROM words
        LEFT JOIN word_progress ON words.id = word_progress.word_id
        ORDER BY words.word ASC
        """
    )
    fun observeWordsWithProgress(): Flow<List<WordWithProgress>>

    @Query(
        """
        SELECT * FROM words
        LEFT JOIN word_progress ON words.id = word_progress.word_id
        WHERE words.word LIKE '%' || :keyword || '%'
           OR words.meaning LIKE '%' || :keyword || '%'
        ORDER BY words.word ASC
        """
    )
    fun searchWithProgress(keyword: String): Flow<List<WordWithProgress>>

    @Query("SELECT * FROM words WHERE id = :id")
    suspend fun getWordById(id: Long): WordEntity?

    @Query("SELECT COUNT(*) FROM words")
    suspend fun countWords(): Int

    @Query("SELECT DISTINCT deck FROM words ORDER BY deck")
    fun observeDecks(): Flow<List<String>>

    /** 还没有任何进度记录的单词即新词 */
    @Query("SELECT * FROM words WHERE id NOT IN (SELECT word_id FROM word_progress) LIMIT :limit")
    suspend fun getNewWords(limit: Int): List<WordEntity>

    /** 随机取词，用于测试题的干扰选项 */
    @Query("SELECT * FROM words WHERE id != :excludeId ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomWords(excludeId: Long, limit: Int): List<WordEntity>

    @Query("SELECT * FROM words WHERE id IN (:ids)")
    suspend fun getWordsByIds(ids: List<Long>): List<WordEntity>

    @Query("SELECT * FROM words ORDER BY RANDOM() LIMIT :limit")
    suspend fun getRandomWordsLimit(limit: Int): List<WordEntity>
}
