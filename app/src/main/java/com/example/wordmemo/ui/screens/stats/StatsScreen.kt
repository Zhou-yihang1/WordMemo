package com.example.wordmemo.ui.screens.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.data.local.entity.WordProgressEntity
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.ui.theme.Gray50
import com.example.wordmemo.ui.theme.Green40
import com.example.wordmemo.ui.theme.Orange40
import com.example.wordmemo.ui.theme.Indigo40
import com.example.wordmemo.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatsScreen(viewModel: StatsViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = { TopAppBar(title = { Text("学习统计") }) }
    ) { padding ->
        if (state.isLoading) {
            LoadingView()
            return@Scaffold
        }

        val dayMillis = 86_400_000L
        val todayBucket = System.currentTimeMillis() / dayMillis
        val buckets = (13 downTo 0).map { todayBucket - it }
        val countByBucket = state.dailyCounts.associate { it.dayBucket to it.count }
        val maxCount = (state.dailyCounts.maxOfOrNull { it.count } ?: 1).coerceAtLeast(1)

        val progressCount = state.statusCounts.sumOf { it.count }
        val newCount = state.totalWords - progressCount
        val learningCount = state.statusCounts
            .firstOrNull { it.status == WordProgressEntity.STATUS_LEARNING }?.count ?: 0

        // 连续学习天数：今天有记录就从今天算，否则从昨天开始（今天还没学不算断签）
        var streak = 0
        var streakBucket = if ((countByBucket[todayBucket] ?: 0) > 0) todayBucket
        else todayBucket - 1
        while ((countByBucket[streakBucket] ?: 0) > 0) {
            streak++
            streakBucket--
        }

        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 概览卡片
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("词库概览", fontWeight = FontWeight.Bold)
                    DistributionRow("新词", newCount, state.totalWords, Gray50)
                    DistributionRow("学习中", learningCount, state.totalWords, Orange40)
                    DistributionRow("已掌握", state.masteredCount, state.totalWords, Green40)
                    Spacer(Modifier.height(4.dp))
                    Text("连续学习 $streak 天", fontWeight = FontWeight.Bold)
                }
            }

            // 近 14 天柱状图
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text("近 14 天复习次数", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "共 ${state.recentReviewTotal} 次",
                        style = MaterialTheme.typography.bodySmall
                    )
                    // 近 14 天平均每天的复习次数
                    val dailyAverage = String.format(
                        java.util.Locale.US,
                        "%.1f",
                        state.recentReviewTotal / 14.0
                    )
                    Text(
                        "日均 $dailyAverage 次",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Spacer(Modifier.height(16.dp))
                    Row(
                        Modifier.fillMaxWidth().height(160.dp),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        buckets.forEach { bucket ->
                            val count = countByBucket[bucket] ?: 0
                            val barHeight = if (count == 0) 2.dp
                            else (count.toFloat() / maxCount * 120f).dp
                            Column(
                                Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Bottom
                            ) {
                                Box(
                                    Modifier
                                        .width(14.dp)
                                        .height(barHeight)
                                        .clip(RoundedCornerShape(topStart = 2.dp, topEnd = 2.dp))
                                        .background(Indigo40)
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        buckets.forEachIndexed { index, bucket ->
                            Text(
                                if (index % 2 == 0)
                                    TimeUtils.formatShortDate(bucket * dayMillis) else "",
                                Modifier.weight(1f),
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DistributionRow(label: String, count: Int, total: Int, color: androidx.compose.ui.graphics.Color) {
    // 计算该状态单词占总词数的百分比
    val percent = if (total > 0) (count * 100f / total).toInt() else 0
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(10.dp).height(10.dp).background(color))
        Spacer(Modifier.width(8.dp))
        Text(label, Modifier.weight(1f))
        Text("$count（$percent%）", fontWeight = FontWeight.Medium)
    }
}
