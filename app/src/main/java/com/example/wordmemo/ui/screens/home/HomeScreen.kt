package com.example.wordmemo.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.WordMemoApp
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.work.ReminderScheduler
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigateToStudy: () -> Unit,
    onNavigateToQuiz: () -> Unit,
    onNavigateToDailyQuote: () -> Unit,
    onNavigateToHistory: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val app = remember { context.applicationContext as WordMemoApp }

    val reminderEnabled by app.container.settingsRepository.reminderEnabled
        .collectAsState(initial = true)
    val dailyGoal by app.container.settingsRepository.dailyNewGoal
        .collectAsState(initial = 10)
    var showGoalDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { TopAppBar(title = { Text("单词记忆") }) }
    ) { padding ->
        if (uiState.isLoading) {
            LoadingView()
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 今日待复习主卡片
            ElevatedCard(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primary
                )
            ) {
                Column(Modifier.padding(20.dp)) {
                    Text(
                        "今日待复习",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "${uiState.dueCount} 个",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "另有 ${uiState.newAvailable} 个新词可学",
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    // 根据待复习数量给出动态学习提示
                    Spacer(Modifier.height(8.dp))
                    val tip = when {
                        uiState.dueCount == 0 -> "今日复习已全部完成，继续保持！"
                        uiState.dueCount <= 5 -> "任务不多，轻松完成它"
                        else -> "任务较多，建议分批完成"
                    }
                    Text(tip, color = MaterialTheme.colorScheme.onPrimary)
                }
            }

            // 三个统计小卡片
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatMiniCard("总词数", uiState.totalWords, Modifier.weight(1f))
                StatMiniCard("已掌握", uiState.masteredCount, Modifier.weight(1f))
                StatMiniCard("每日目标", uiState.dailyGoal, Modifier.weight(1f))
            }

            // 整体掌握率卡片：根据已掌握数 / 总词数实时计算
            val masteryRate =
                if (uiState.totalWords > 0)
                    uiState.masteredCount.toFloat() / uiState.totalWords
                else 0f
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("整体掌握率")
                        Text(
                            "${(masteryRate * 100).toInt()}%",
                            fontWeight = FontWeight.Bold
                        )
                    }
                    LinearProgressIndicator(
                        progress = masteryRate,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // 主操作按钮
            Button(
                onClick = onNavigateToStudy,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.School, null)
                Spacer(Modifier.width(8.dp))
                Text("开始今日学习")
            }
            OutlinedButton(
                onClick = onNavigateToQuiz,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.Quiz, null)
                Spacer(Modifier.width(8.dp))
                Text("进入测试模式")
            }
            OutlinedButton(
                onClick = onNavigateToDailyQuote,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.FormatQuote, null)
                Spacer(Modifier.width(8.dp))
                Text("每日一句（联网）")
            }
            OutlinedButton(
                onClick = onNavigateToHistory,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) {
                Icon(Icons.Default.History, null)
                Spacer(Modifier.width(8.dp))
                Text("学习记录")
            }

            // 设置区
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.Notifications, null)
                        Spacer(Modifier.width(12.dp))
                        Text("每日学习提醒", Modifier.weight(1f))
                        Switch(
                            checked = reminderEnabled,
                            onCheckedChange = { enabled ->
                                scope.launch {
                                    app.container.settingsRepository.setReminderEnabled(enabled)
                                    if (enabled) {
                                        val h = app.container.settingsRepository.reminderHour.first()
                                        val m = app.container.settingsRepository.reminderMinute.first()
                                        ReminderScheduler.scheduleDaily(context, h, m)
                                    } else {
                                        ReminderScheduler.cancel(context)
                                    }
                                }
                            }
                        )
                    }
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("每日新词目标", Modifier.weight(1f))
                        TextButton(onClick = { showGoalDialog = true }) {
                            Text("$dailyGoal 个/天")
                        }
                    }
                }
            }
        }
    }

    if (showGoalDialog) {
        var goal by remember { mutableStateOf(dailyGoal) }
        AlertDialog(
            onDismissRequest = { showGoalDialog = false },
            title = { Text("每日新词目标") },
            text = {
                Column {
                    Text("$goal 个/天")
                    Slider(
                        value = goal.toFloat(),
                        onValueChange = { goal = it.toInt() },
                        valueRange = 1f..50f,
                        steps = 48
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        app.container.settingsRepository.setDailyNewGoal(goal)
                    }
                    showGoalDialog = false
                }) { Text("保存") }
            },
            dismissButton = {
                TextButton(onClick = { showGoalDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun StatMiniCard(label: String, value: Int, modifier: Modifier = Modifier) {
    Card(modifier) {
        Column(
            Modifier.padding(16.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "$value",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.bodySmall)
        }
    }
}
