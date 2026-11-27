package com.example.wordmemo.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.wordmemo.WordMemoApp
import kotlinx.coroutines.flow.first

/**
 * 每日定时 Worker：查询到期单词数并发出提醒。
 * 复用 Application 容器中的单例仓库。
 */
class DailyReviewWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val app = applicationContext as WordMemoApp
        val now = System.currentTimeMillis()
        val dueCount = app.container.wordRepository.observeDueCount(now).first()

        NotificationUtils.showReviewNotification(applicationContext, dueCount)
        return Result.success()
    }
}
