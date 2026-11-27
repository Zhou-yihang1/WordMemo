package com.example.wordmemo.data.local.entity

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * 单词学习进度表：与单词一对一，驱动艾宾浩斯复习调度。
 */
@Entity(tableName = "word_progress")
data class WordProgressEntity(
    @PrimaryKey
    @ColumnInfo(name = "word_id")
    val wordId: Long,

    /** 学习状态：新词 / 学习中 / 已掌握，取值见下方常量 */
    @ColumnInfo(name = "status")
    val status: Int = STATUS_NEW,

    /** 艾宾浩斯复习阶段（间隔表下标） */
    @ColumnInfo(name = "stage")
    val stage: Int = 0,

    /** 成功回忆次数 */
    @ColumnInfo(name = "repetitions")
    val repetitions: Int = 0,

    /** 遗忘（再次学习）次数 */
    @ColumnInfo(name = "lapses")
    val lapses: Int = 0,

    /** 难度系数，越大越简单，用于动态调整间隔 */
    @ColumnInfo(name = "ease")
    val ease: Double = 2.5,

    @ColumnInfo(name = "last_reviewed_at")
    val lastReviewedAt: Long? = null,

    @ColumnInfo(name = "next_review_at")
    val nextReviewAt: Long? = null
) {
    companion object {
        const val STATUS_NEW = 0       // 从未学习
        const val STATUS_LEARNING = 1  // 学习中，仍需按曲线复习
        const val STATUS_MASTERED = 2  // 走完整个复习阶段，已掌握
    }
}
