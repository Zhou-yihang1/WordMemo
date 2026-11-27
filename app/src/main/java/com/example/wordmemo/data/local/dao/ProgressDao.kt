package com.example.wordmemo.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.wordmemo.data.local.entity.StatusCount
import com.example.wordmemo.data.local.entity.WordProgressEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ProgressDao {

    @Upsert
    suspend fun upsert(progress: WordProgressEntity)

    @Upsert
    suspend fun upsertAll(progress: List<WordProgressEntity>)

    @Query("SELECT * FROM word_progress WHERE word_id = :wordId")
    suspend fun getProgressForWord(wordId: Long): WordProgressEntity?

    @Query("SELECT * FROM word_progress")
    fun observeAllProgress(): Flow<List<WordProgressEntity>>

    /** 到期复习：下次复习时间已到，且尚未完全掌握 */
    @Query(
        """
        SELECT * FROM word_progress
        WHERE next_review_at IS NOT NULL
          AND next_review_at <= :now
          AND status != :masteredStatus
        ORDER BY next_review_at ASC
        """
    )
    suspend fun getDueReviews(now: Long, masteredStatus: Int): List<WordProgressEntity>

    @Query(
        """
        SELECT COUNT(*) FROM word_progress
        WHERE next_review_at IS NOT NULL
          AND next_review_at <= :now
          AND status != :masteredStatus
        """
    )
    fun observeDueCount(now: Long, masteredStatus: Int): Flow<Int>

    @Query("SELECT status, COUNT(*) AS count FROM word_progress GROUP BY status")
    fun observeStatusCounts(): Flow<List<StatusCount>>

    @Query("SELECT COUNT(*) FROM word_progress WHERE status = :masteredStatus")
    fun observeMasteredCount(masteredStatus: Int): Flow<Int>

    @Query("DELETE FROM word_progress WHERE word_id = :wordId")
    suspend fun deleteByWordId(wordId: Long)
}
