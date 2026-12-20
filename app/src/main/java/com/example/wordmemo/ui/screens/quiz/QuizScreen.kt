package com.example.wordmemo.ui.screens.quiz

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.ui.components.EmptyView
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.ui.theme.Green40
import com.example.wordmemo.ui.theme.Red40

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
    viewModel: QuizViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(Unit) { viewModel.start(questionCount = 10) }
    val state by viewModel.state.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("测试模式") },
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

                state.notEnoughWords -> EmptyView("词库单词太少，先导入或学习一些单词吧")

                state.finished -> {
                    val total = state.questions.size
                    val percent = if (total == 0) 0
                    else state.correctCount * 100 / total
                    Column(
                        Modifier.fillMaxSize().padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text("测试完成", style = MaterialTheme.typography.titleLarge)
                        Spacer(Modifier.height(16.dp))
                        Text(
                            "得分：${state.correctCount} / $total",
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.height(8.dp))
                        Text("正确率：$percent%")
                        // 根据正确率给出成绩评级
                        val grade = when {
                            percent >= 90 -> "优秀"
                            percent >= 75 -> "良好"
                            percent >= 60 -> "及格"
                            else -> "继续加油"
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("评级：$grade", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(24.dp))
                        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
                            Text("返回首页")
                        }
                    }
                }

                else -> {
                    val question = state.questions[state.currentIndex]
                    Column(
                        Modifier.fillMaxSize().padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text("${state.currentIndex + 1} / ${state.questions.size}")
                        LinearProgressIndicator(
                            progress = { state.currentIndex.toFloat() / state.questions.size },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Card(Modifier.fillMaxWidth()) {
                            Text(
                                question.prompt,
                                Modifier.padding(20.dp),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }

                        question.options.forEach { option ->
                            val containerColor = when {
                                !state.answered -> MaterialTheme.colorScheme.surfaceVariant
                                option == question.correctAnswer -> Green40
                                option == state.selectedAnswer -> Red40
                                else -> MaterialTheme.colorScheme.surfaceVariant
                            }
                            val contentColor = if (
                                state.answered &&
                                (option == question.correctAnswer || option == state.selectedAnswer)
                            ) Color.White else MaterialTheme.colorScheme.onSurface

                            Button(
                                onClick = { viewModel.select(option) },
                                enabled = !state.answered,
                                modifier = Modifier.fillMaxWidth().height(52.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = containerColor,
                                    contentColor = contentColor
                                )
                            ) {
                                Text(option)
                            }
                        }

                        if (state.answered) {
                            // 答题后给出文字反馈，答错时同时提示正确答案
                            val isCorrect = state.selectedAnswer == question.correctAnswer
                            Text(
                                if (isCorrect) "回答正确！"
                                else "回答错误，正确答案是：${question.correctAnswer}",
                                color = if (isCorrect) Green40 else Red40,
                                fontWeight = FontWeight.Bold
                            )
                            Button(
                                onClick = { viewModel.next() },
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Text(if (state.currentIndex + 1 >= state.questions.size)
                                    "查看结果" else "下一题")
                            }
                        }
                    }
                }
            }
        }
    }
}
