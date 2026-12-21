package com.example.wordmemo.ui.screens.dailyquote

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DailyQuoteScreen(
    viewModel: DailyQuoteViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    // 收藏结果通过 Snackbar 短暂提示
    LaunchedEffect(state.message) {
        state.message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("每日一句") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when {
                // 加载中
                state.isLoading -> Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("正在从网络获取…")
                }

                // 失败：展示原因并提供重试
                state.error != null -> Column(
                    modifier = Modifier.fillMaxSize().padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "获取失败：${state.error}",
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.refresh() }) {
                        Icon(Icons.Default.Refresh, null)
                        Spacer(Modifier.height(0.dp))
                        Text("重新加载")
                    }
                }

                // 成功：句子、操作按钮与收藏列表
                state.quote != null -> {
                    val quote = state.quote!!
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        ElevatedCard(Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    quote.content,
                                    style = MaterialTheme.typography.headlineSmall,
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                val attribution = buildList {
                                    quote.author?.takeIf { it.isNotBlank() }?.let { add(it) }
                                    if (quote.source.isNotBlank()) add(quote.source)
                                }.joinToString(" · ")
                                if (attribution.isNotBlank()) {
                                    Text(
                                        "—— $attribution",
                                        color = MaterialTheme.colorScheme.secondary,
                                        textAlign = TextAlign.End,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }

                        // 换一句 / 收藏
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { viewModel.refresh() },
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Default.Refresh, null)
                                Spacer(Modifier.height(0.dp))
                                Text("换一句")
                            }
                            OutlinedButton(
                                onClick = { viewModel.saveCurrent() },
                                modifier = Modifier.weight(1f).height(50.dp)
                            ) {
                                Icon(Icons.Default.Favorite, null)
                                Spacer(Modifier.height(0.dp))
                                Text("收藏")
                            }
                        }

                        // 本机收藏列表
                        Text(
                            "我的收藏（${state.savedQuotes.size}）",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        if (state.savedQuotes.isEmpty()) {
                            Text(
                                "还没有收藏，点击上方“收藏”保存喜欢的句子。",
                                color = MaterialTheme.colorScheme.secondary
                            )
                        } else {
                            state.savedQuotes.forEach { saved ->
                                ElevatedCard(Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.padding(
                                            start = 16.dp, end = 8.dp, top = 12.dp, bottom = 12.dp
                                        ),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(Modifier.weight(1f)) {
                                            Text(saved.content)
                                            val savedAttr = buildList {
                                                saved.author?.takeIf { it.isNotBlank() }?.let { add(it) }
                                                if (saved.source.isNotBlank()) add(saved.source)
                                            }.joinToString(" · ")
                                            if (savedAttr.isNotBlank()) {
                                                Text(
                                                    "—— $savedAttr",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MaterialTheme.colorScheme.secondary
                                                )
                                            }
                                        }
                                        IconButton(onClick = { viewModel.deleteSaved(saved.id) }) {
                                            Icon(Icons.Default.Delete, contentDescription = "删除收藏")
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
