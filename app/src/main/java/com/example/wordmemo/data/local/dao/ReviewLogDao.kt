package com.example.wordmemo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.wordmemo.data.local.entity.DailyCount
import com.example.wordmemo.data.local.entity.ReviewLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReviewLogDao {

    @Insert
    suspend fun insert(log: ReviewLogEntity): Long

    @Query("SELECT * FROM review_logs WHERE reviewed_at BETWEEN :start AND :end ORDER BY reviewed_at")
    suspend fun getLogsBetween(start: Long, end: Long): List<ReviewLogEntity>

    @Query("SELECT COUNT(DISTINCT word_id) FROM review_logs WHERE reviewed_at BETWEEN :start AND :end")
    suspend fun countDistinctWordsBetween(start: Long, end: Long): Int

    @Query("SELECT COUNT(*) FROM review_logs WHERE reviewed_at BETWEEN :start AND :end")
    suspend fun countReviewsBetween(start: Long, end: Long): Int

    @Query("SELECT * FROM review_logs ORDER BY reviewed_at DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ReviewLogEntity>>

    @Query(
        """
        SELECT (reviewed_at / :dayMillis) AS day_bucket, COUNT(*) AS count
        FROM review_logs
        WHERE reviewed_at >= :since
        GROUP BY day_bucket
        ORDER BY day_bucket
        """
    )
    fun observeDailyCounts(since: Long, dayMillis: Long): Flow<List<DailyCount>>

    @Query("DELETE FROM review_logs WHERE word_id = :wordId")
    suspend fun deleteByWordId(wordId: Long)
}
