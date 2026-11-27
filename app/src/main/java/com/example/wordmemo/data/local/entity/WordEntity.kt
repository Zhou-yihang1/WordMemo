package com.example.wordmemo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单词表：保存单词本身的静态信息。
 * 学习状态拆分到 [WordProgressEntity]，做到"内容"与"进度"解耦。
 */
@Entity(tableName = "words")
data class WordEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "word")
    val word: String,

    @ColumnInfo(name = "phonetic")
    val phonetic: String? = null,

    @ColumnInfo(name = "meaning")
    val meaning: String,

    @ColumnInfo(name = "example")
    val example: String? = null,

    @ColumnInfo(name = "deck")
    val deck: String = "默认词库",

    @ColumnInfo(name = "created_at")
    val createdAt: Long = System.currentTimeMillis()
)
