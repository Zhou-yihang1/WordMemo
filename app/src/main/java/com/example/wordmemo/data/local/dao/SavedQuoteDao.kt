package com.example.wordmemo.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.wordmemo.data.local.entity.SavedQuoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SavedQuoteDao {

    @Insert
    suspend fun insert(quote: SavedQuoteEntity): Long

    @Query("SELECT * FROM saved_quotes ORDER BY saved_at DESC")
    fun observeAll(): Flow<List<SavedQuoteEntity>>

    @Query("SELECT COUNT(*) FROM saved_quotes WHERE content = :content")
    suspend fun countByContent(content: String): Int

    @Query("DELETE FROM saved_quotes WHERE id = :id")
    suspend fun deleteById(id: Long)
}
