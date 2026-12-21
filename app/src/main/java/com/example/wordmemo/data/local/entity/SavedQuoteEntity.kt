package com.example.wordmemo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 收藏的每日一句表：把联网获取并点击“收藏”的句子保存在本机。
 */
@Entity(tableName = "saved_quotes")
data class SavedQuoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "content")
    val content: String,

    @ColumnInfo(name = "source")
    val source: String,

    @ColumnInfo(name = "author")
    val author: String?,

    @ColumnInfo(name = "saved_at")
    val savedAt: Long
)
