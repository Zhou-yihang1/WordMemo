package com.example.wordmemo.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_settings")

/**
 * 用 DataStore 保存用户偏好：每日新词配额、提醒开关与时间。
 */
class SettingsRepository(private val context: Context) {

    private val keyDailyGoal = intPreferencesKey("daily_new_goal")
    private val keyReminderEnabled = booleanPreferencesKey("reminder_enabled")
    private val keyReminderHour = intPreferencesKey("reminder_hour")
    private val keyReminderMinute = intPreferencesKey("reminder_minute")

    val dailyNewGoal: Flow<Int> =
        context.dataStore.data.map { it[keyDailyGoal] ?: DEFAULT_DAILY_GOAL }

    val reminderEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[keyReminderEnabled] ?: true }

    val reminderHour: Flow<Int> =
        context.dataStore.data.map { it[keyReminderHour] ?: 20 }

    val reminderMinute: Flow<Int> =
        context.dataStore.data.map { it[keyReminderMinute] ?: 0 }

    suspend fun setDailyNewGoal(value: Int) {
        context.dataStore.edit { it[keyDailyGoal] = value.coerceIn(1, 50) }
    }

    suspend fun setReminderEnabled(enabled: Boolean) {
        context.dataStore.edit { it[keyReminderEnabled] = enabled }
    }

    suspend fun setReminderTime(hour: Int, minute: Int) {
        context.dataStore.edit {
            it[keyReminderHour] = hour
            it[keyReminderMinute] = minute
        }
    }

    companion object {
        const val DEFAULT_DAILY_GOAL = 10
    }
}
