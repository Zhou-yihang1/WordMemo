package com.example.wordmemo

import com.example.wordmemo.core.algorithm.EbbinghausScheduler
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class EbbinghausSchedulerTest {

    private val now = 1_000_000_000_000L
    private val dayMillis = 86_400_000L
    private val newWord get() = EbbinghausScheduler.ScheduleInput.forNewWord()

    @Test
    fun newWord_good_advancesToStage1WithOneDayInterval() {
        val r = EbbinghausScheduler.schedule(
            newWord, EbbinghausScheduler.RATING_GOOD, now
        )
        assertEquals(1, r.stage)
        assertEquals(1.0, r.intervalDays, 1e-9)
        assertEquals(EbbinghausScheduler.STATUS_LEARNING, r.status)
        assertEquals(now + dayMillis, r.nextReviewAt)
        assertEquals(1, r.repetitions)
    }

    @Test
    fun newWord_again_resetsAndBecomesDueImmediately() {
        val r = EbbinghausScheduler.schedule(
            newWord, EbbinghausScheduler.RATING_AGAIN, now
        )
        assertEquals(0, r.stage)
        assertEquals(1, r.lapses)
        assertEquals(0.0, r.intervalDays, 1e-9)
        assertEquals(now, r.nextReviewAt)
        // ease 从 2.5 下降 0.2
        assertEquals(2.3, r.ease, 1e-9)
    }

    @Test
    fun hard_producesShorterIntervalAndLowersEase() {
        val r = EbbinghausScheduler.schedule(
            newWord, EbbinghausScheduler.RATING_HARD, now
        )
        // stage 到 1（标准 1 天），模糊打 6 折 => 0.6 天
        assertEquals(0.6, r.intervalDays, 1e-9)
        assertEquals(2.35, r.ease, 1e-9)
    }

    @Test
    fun easy_skipsAStageAndRaisesEase() {
        val r = EbbinghausScheduler.schedule(
            newWord, EbbinghausScheduler.RATING_EASY, now
        )
        assertEquals(2, r.stage)
        assertEquals(2.65, r.ease, 1e-9)
    }

    @Test
    fun repeatedGood_reachesMasteredAtFinalStage() {
        var input = newWord
        var result = EbbinghausScheduler.schedule(
            input, EbbinghausScheduler.RATING_GOOD, now
        )
        // 间隔表共 7 个节点（下标 0..6），新词从 0 开始，连续 GOOD 6 次到 6
        repeat(5) {
            input = EbbinghausScheduler.ScheduleInput(
                status = result.status,
                stage = result.stage,
                repetitions = result.repetitions,
                lapses = result.lapses,
                ease = result.ease
            )
            result = EbbinghausScheduler.schedule(
                input, EbbinghausScheduler.RATING_GOOD, now
            )
        }
        assertEquals(6, result.stage)
        assertEquals(EbbinghausScheduler.STATUS_MASTERED, result.status)
        assertEquals(30.0, result.intervalDays, 1e-9)
    }

    @Test
    fun ease_neverDropsBelowMinimum() {
        var input = newWord
        repeat(20) {
            val r = EbbinghausScheduler.schedule(
                input, EbbinghausScheduler.RATING_AGAIN, now
            )
            input = EbbinghausScheduler.ScheduleInput(
                status = r.status,
                stage = r.stage,
                repetitions = r.repetitions,
                lapses = r.lapses,
                ease = r.ease
            )
        }
        assertTrue(input.ease >= 1.3)
    }
}
