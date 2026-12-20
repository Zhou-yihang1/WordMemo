package com.example.wordmemo.ui.screens.study

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.core.algorithm.EbbinghausScheduler
import com.example.wordmemo.ui.components.EmptyView
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.ui.theme.Green40
import com.example.wordmemo.ui.theme.Orange40
import com.example.wordmemo.ui.theme.Red40
import com.example.wordmemo.ui.theme.Yellow40

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudyScreen(
    viewModel: StudyViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.start() }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("学习") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading -> LoadingView()

                // 会话为空（无到期、无新词）
                state.session?.cards?.isEmpty() == true -> EmptyView(
                    "今天没有需要学习的单词，明天再来吧"
                )

                // 全部完成
                state.finished -> Column(
                    Modifier.fillMaxSize().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        null,
                        tint = Green40,
                        modifier = Modifier.height(80.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text("本次学习完成", style = MaterialTheme.typography.titleLarge)
                    Spacer(Modifier.height(8.dp))
                    Text("共学习 ${state.answeredCount} 个单词")
                    // 统计本次学习用时，按分秒展示
                    Spacer(Modifier.height(8.dp))
                    val elapsedSec = ((System.currentTimeMillis() - state.startTimeMs) / 1000).toInt()
                    val durationText = if (elapsedSec >= 60) "${elapsedSec / 60} 分 ${elapsedSec % 60} 秒"
                    else "$elapsedSec 秒"
                    Text("用时 $durationText")
                    Spacer(Modifier.height(24.dp))
                    Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                        Text("返回首页")
                    }
                }

                else -> {
                    val session = state.session!!
                    val card = session.cards[state.currentIndex]
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // 进度信息
                        Text(
                            "${state.currentIndex + 1} / ${session.total}（复习 ${session.dueReviewCount} · 新词 ${session.newWordCount}）"
                        )
                        LinearProgressIndicator(
                            progress = { (state.currentIndex).toFloat() / session.cards.size },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // 闪卡
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .height(280.dp)
                                .clickable { viewModel.flip() }
                        ) {
                            Column(
                                Modifier.fillMaxSize().padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                if (state.frontShown) {
                                    Text(
                                        card.word.word,
                                        style = MaterialTheme.typography.displaySmall,
                                        fontWeight = FontWeight.Bold
                                    )
                                    card.word.phonetic?.let {
                                        Spacer(Modifier.height(8.dp))
                                        Text(it, color = MaterialTheme.colorScheme.secondary)
                                    }
                                    Spacer(Modifier.height(20.dp))
                                    Text(
                                        "点击卡片查看释义",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                } else {
                                    Text(
                                        card.word.word,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Spacer(Modifier.height(12.dp))
                                    Text(
                                        card.word.meaning,
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Medium
                                    )
                                    card.word.example?.let {
                                        Spacer(Modifier.height(12.dp))
                                        Text(
                                            it,
                                            style = MaterialTheme.typography.bodySmall,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(Modifier.height(4.dp))

                        // 评分按钮：翻转后才出现
                        if (!state.frontShown) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RateButton("忘记", Red40, Modifier.weight(1f)) {
                                    viewModel.rate(EbbinghausScheduler.RATING_AGAIN)
                                }
                                RateButton("模糊", Orange40, Modifier.weight(1f)) {
                                    viewModel.rate(EbbinghausScheduler.RATING_HARD)
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                RateButton("认识", Yellow40, Modifier.weight(1f)) {
                                    viewModel.rate(EbbinghausScheduler.RATING_GOOD)
                                }
                                RateButton("简单", Green40, Modifier.weight(1f)) {
                                    viewModel.rate(EbbinghausScheduler.RATING_EASY)
                                }
                            }
                        } else {
                            OutlinedButton(
                                onClick = { viewModel.flip() },
                                modifier = Modifier.fillMaxWidth()
                            ) { Text("查看释义") }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RateButton(
    text: String,
    color: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(52.dp),
        colors = androidx.compose.material3.ButtonDefaults.buttonColors(containerColor = color)
    ) {
        Text(text)
    }
}
