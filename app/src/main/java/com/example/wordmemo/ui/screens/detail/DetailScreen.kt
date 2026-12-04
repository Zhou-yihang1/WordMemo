package com.example.wordmemo.ui.screens.detail

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.data.local.entity.WordProgressEntity
import com.example.wordmemo.ui.components.ErrorView
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.util.TimeUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    wordId: Long,
    viewModel: DetailViewModel,
    onBack: () -> Unit
) {
    LaunchedEffect(wordId) { viewModel.load(wordId) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("单词详情") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteDialog = true }) {
                        Icon(Icons.Default.Delete, contentDescription = "删除")
                    }
                }
            )
        }
    ) { padding ->
        when {
            state.isLoading -> LoadingView()
            state.error != null -> ErrorView(state.error!!)
            state.detail != null -> {
                val detail = state.detail!!
                Column(
                    Modifier
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(16.dp)
                ) {
                    // 单词内容卡片
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                detail.word.word,
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            detail.word.phonetic?.let {
                                Text(it, color = MaterialTheme.colorScheme.secondary)
                            }
                            Spacer(Modifier.height(12.dp))
                            Text(detail.word.meaning)
                            detail.word.example?.let {
                                Spacer(Modifier.height(12.dp))
                                Text("例句", style = MaterialTheme.typography.labelMedium)
                                Text(it)
                            }
                        }
                    }

                    // 学习进度卡片
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(20.dp)) {
                            Text(
                                "学习进度",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            val p = detail.progress
                            if (p == null) {
                                Text("尚未学习")
                            } else {
                                InfoRow("状态", statusText(p.status))
                                InfoRow("复习阶段", "${p.stage}")
                                InfoRow("成功次数", "${p.repetitions}")
                                InfoRow("遗忘次数", "${p.lapses}")
                                InfoRow("难度系数", "${p.ease}")
                                p.lastReviewedAt?.let {
                                    InfoRow("上次复习", TimeUtils.formatDateTime(it))
                                }
                                p.nextReviewAt?.let {
                                    InfoRow("下次复习", TimeUtils.formatDateTime(it))
                                }
                                Spacer(Modifier.height(12.dp))
                                OutlinedButton(
                                    onClick = { showResetDialog = true },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Icon(Icons.Default.RestartAlt, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("重置学习进度")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("删除单词") },
            text = { Text("确定删除该单词及其学习记录吗？此操作不可恢复。") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.delete(wordId) { onBack() }
                }) { Text("删除") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("取消") }
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("重置学习进度") },
            text = { Text("将清空该单词的学习进度，使其回到新词状态。历史复习统计仍会保留，确定吗？") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    viewModel.resetProgress(wordId)
                }) { Text("重置") }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) { Text("取消") }
            }
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 4.dp),
    ) {
        Text(label, Modifier.weight(1f), color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
        Text(value, fontWeight = FontWeight.Medium)
    }
}

private fun statusText(status: Int): String = when (status) {
    WordProgressEntity.STATUS_LEARNING -> "学习中"
    WordProgressEntity.STATUS_MASTERED -> "已掌握"
    else -> "新词"
}
