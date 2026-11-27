package com.example.wordmemo

import android.app.Application
import com.example.wordmemo.di.AppContainer
import com.example.wordmemo.work.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class WordMemoApp : Application() {

    /** 应用级容器，Activity / ViewModel 从中获取仓库 */
    lateinit var container: AppContainer
        private set

    /** 应用级协程作用域，用于启动时预填等不依赖 UI 的工作 */
    val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)

        // 首次启动写入内置词库，并按设置调度每日提醒；失败不影响启动
        appScope.launch {
            runCatching {
                container.wordRepository.ensureSeedData()

                val enabled = container.settingsRepository.reminderEnabled.first()
                if (enabled) {
                    val hour = container.settingsRepository.reminderHour.first()
                    val minute = container.settingsRepository.reminderMinute.first()
                    ReminderScheduler.scheduleDaily(this@WordMemoApp, hour, minute)
                }
            }
        }
    }
}
