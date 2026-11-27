package com.example.wordmemo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Embedded

/** 单词 + 其学习进度（LEFT JOIN，新词进度可能为 null） */
data class WordWithProgress(
    @Embedded val word: WordEntity,
    @Embedded val progress: WordProgressEntity?
)

/** 按学习状态聚合的数量 */
data class StatusCount(
    @ColumnInfo(name = "status") val status: Int,
    @ColumnInfo(name = "count") val count: Int
)

/** 按天聚合的复习数量，dayBucket = 当天 0 点时间戳 / 一天毫秒数 */
data class DailyCount(
    @ColumnInfo(name = "day_bucket") val dayBucket: Long,
    @ColumnInfo(name = "count") val count: Int
)
