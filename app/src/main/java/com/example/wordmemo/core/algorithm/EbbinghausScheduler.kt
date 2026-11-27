package com.example.wordmemo.core.algorithm

import kotlin.math.max
import kotlin.math.min
import kotlin.math.round

/**
 * 艾宾浩斯遗忘曲线复习调度器（核心自定义业务逻辑）。
 *
 * 设计：固定间隔表（艾宾浩斯节点）+ 难度系数 ease（借鉴 SM-2 思想）动态调整。
 * 该类是纯 Kotlin 逻辑，不依赖 Android / Room，便于单元测试。
 */
object EbbinghausScheduler {

    // ---- 回忆评分（学习页四个按钮）----
    const val RATING_AGAIN = 0 // 忘记
    const val RATING_HARD = 1  // 模糊
    const val RATING_GOOD = 2  // 认识
    const val RATING_EASY = 3  // 简单

    // ---- 学习状态（数值与 Room 实体保持一致）----
    const val STATUS_NEW = 0
    const val STATUS_LEARNING = 1
    const val STATUS_MASTERED = 2

    /** 标准复习间隔（天），下标即复习阶段；0 表示当天需再次出现 */
    val INTERVALS_DAYS = doubleArrayOf(0.0, 1.0, 2.0, 4.0, 7.0, 15.0, 30.0)

    private const val DAY_MILLIS = 86_400_000L
    private const val MIN_EASE = 1.3
    private const val DEFAULT_EASE = 2.5

    /** 算法输入：从 Room 进度映射而来，新词用 [forNewWord] */
    data class ScheduleInput(
        val status: Int,
        val stage: Int,
        val repetitions: Int,
        val lapses: Int,
        val ease: Double
    ) {
        companion object {
            fun forNewWord() = ScheduleInput(
                status = STATUS_NEW,
                stage = 0,
                repetitions = 0,
                lapses = 0,
                ease = DEFAULT_EASE
            )
        }
    }

    /** 算法输出：再由 Repository 映射回 Room 进度实体 */
    data class Result(
        val status: Int,
        val stage: Int,
        val repetitions: Int,
        val lapses: Int,
        val ease: Double,
        val lastReviewedAt: Long,
        val nextReviewAt: Long,
        val intervalDays: Double
    )

    /**
     * 根据当前进度与本次评分，计算新的复习调度。
     *
     * @param input 现有进度，新词传 [ScheduleInput.forNewWord]
     * @param rating 本次回忆评分
     * @param now 当前时间戳
     */
    fun schedule(input: ScheduleInput, rating: Int, now: Long): Result {
        var stage = input.stage
        var repetitions = input.repetitions
        var lapses = input.lapses
        var ease = input.ease

        when (rating) {
            RATING_AGAIN -> {
                // 忘记：回到起点，记录遗忘并降低难度系数
                lapses += 1
                repetitions = 0
                stage = 0
                ease = max(MIN_EASE, ease - 0.20)
            }
            RATING_HARD -> {
                // 模糊：阶段前进，但间隔稍后打折，ease 略降
                ease = max(MIN_EASE, ease - 0.15)
                stage = min(stage + 1, INTERVALS_DAYS.lastIndex)
                repetitions += 1
            }
            RATING_GOOD -> {
                // 正常认识：进入下一标准阶段
                stage = min(stage + 1, INTERVALS_DAYS.lastIndex)
                repetitions += 1
            }
            RATING_EASY -> {
                // 简单：可跨越一个阶段，并提高难度系数
                ease += 0.15
                stage = min(stage + 2, INTERVALS_DAYS.lastIndex)
                repetitions += 1
            }
        }

        // 依据阶段取标准间隔，再按评分微调
        var intervalDays = INTERVALS_DAYS[stage]
        if (rating == RATING_HARD) {
            intervalDays = max(0.5, intervalDays * 0.6)
        }
        if (rating == RATING_EASY && stage >= INTERVALS_DAYS.lastIndex) {
            intervalDays *= 1.3
        }

        // 走完最后一个标准节点且本次成功回忆 => 已掌握
        val status = if (
            rating != RATING_AGAIN &&
            stage >= INTERVALS_DAYS.lastIndex
        ) STATUS_MASTERED else STATUS_LEARNING

        val nextReviewAt = now + (intervalDays * DAY_MILLIS).toLong()

        return Result(
            status = status,
            stage = stage,
            repetitions = repetitions,
            lapses = lapses,
            ease = round(ease * 100) / 100.0,
            lastReviewedAt = now,
            nextReviewAt = nextReviewAt,
            intervalDays = round(intervalDays * 100) / 100.0
        )
    }
}
