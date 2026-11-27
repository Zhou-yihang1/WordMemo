package com.example.wordmemo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 复习日志表：每次评分都写一条，用于统计与学习曲线分析。
 */
@Entity(tableName = "review_logs")
data class ReviewLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "word_id")
    val wordId: Long,

    /** 回忆评分：0 忘记 / 1 模糊 / 2 认识 / 3 简单 */
    @ColumnInfo(name = "rating")
    val rating: Int,

    @ColumnInfo(name = "reviewed_at")
    val reviewedAt: Long,

    /** 本次调度出的下次复习间隔（天），便于复盘算法 */
    @ColumnInfo(name = "scheduled_interval_days")
    val intervalDays: Double,

    /** 复习时该词是否为新词 */
    @ColumnInfo(name = "is_new_word")
    val isNewWord: Boolean
)
