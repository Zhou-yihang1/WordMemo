package com.example.wordmemo.work

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.wordmemo.work.DailyReviewWorker
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** 用 WorkManager 调度 / 取消每日学习提醒 */
object ReminderScheduler {

    private const val UNIQUE_WORK_NAME = "daily_review_reminder"

    /**
     * 安排每天在 hour:minute 触发的周期任务。
     * 初始延迟到下一个该时刻，之后每 24 小时重复。
     */
    fun scheduleDaily(context: Context, hour: Int, minute: Int) {
        val now = Calendar.getInstance()
        val trigger = (now.clone() as Calendar).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= now.timeInMillis) {
                add(Calendar.DAY_OF_MONTH, 1)
            }
        }
        val initialDelay = trigger.timeInMillis - now.timeInMillis

        val request = PeriodicWorkRequestBuilder<DailyReviewWorker>(
            1, TimeUnit.DAYS
        ).setInitialDelay(initialDelay, TimeUnit.MILLISECONDS).build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(UNIQUE_WORK_NAME)
    }
}
