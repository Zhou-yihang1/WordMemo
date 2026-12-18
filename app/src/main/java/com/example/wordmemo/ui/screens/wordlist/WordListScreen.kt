package com.example.wordmemo.ui.screens.wordlist

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.data.local.entity.WordProgressEntity
import com.example.wordmemo.data.local.entity.WordWithProgress
import com.example.wordmemo.ui.components.EmptyView
import com.example.wordmemo.ui.components.LoadingView
import com.example.wordmemo.ui.theme.Gray50
import com.example.wordmemo.ui.theme.Green40
import com.example.wordmemo.ui.theme.Orange40

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WordListScreen(
    viewModel: WordListViewModel,
    onWordClick: (Long) -> Unit,
    onImportClick: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("单词本") },
                actions = {
                    IconButton(onClick = onImportClick) {
                        Icon(Icons.Default.FileUpload, contentDescription = "导入词库")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = uiState.query,
                onValueChange = viewModel::onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("搜索单词或释义") },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )
            Spacer(Modifier.height(12.dp))

            // 搜索结果计数：有搜索词时显示匹配数，否则显示总数
            Text(
                if (uiState.query.isBlank()) "共 ${uiState.items.size} 个单词"
                else "找到 ${uiState.items.size} 个匹配单词",
                style = MaterialTheme.typography.bodySmall,
                color = Gray50
            )
            Spacer(Modifier.height(8.dp))

            when {
                uiState.isLoading -> LoadingView()
                uiState.items.isEmpty() -> EmptyView(
                    if (uiState.query.isBlank()) "还没有单词，点击右上角导入词库"
                    else "没有匹配 \"${uiState.query}\" 的单词"
                )
                else -> LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(uiState.items, key = { it.word.id }) { item ->
                        WordRow(item) { onWordClick(item.word.id) }
                    }
                }
            }
        }
    }
}

@Composable
private fun WordRow(item: WordWithProgress, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium),
        onClick = onClick
    ) {
        Row(
            Modifier.padding(16.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(item.word.word, fontWeight = FontWeight.Bold)
                item.word.phonetic?.let {
                    Text(it, style = MaterialTheme.typography.bodySmall, color = Gray50)
                }
                Text(
                    item.word.meaning,
                    style = MaterialTheme.typography.bodySmall,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(12.dp))
            StatusBadge(item.progress?.status)
        }
    }
}

@Composable
private fun StatusBadge(status: Int?) {
    val (text, color) = when (status) {
        WordProgressEntity.STATUS_LEARNING -> "学习中" to Orange40
        WordProgressEntity.STATUS_MASTERED -> "已掌握" to Green40
        else -> "新词" to Gray50
    }
    Surface(
        color = color.copy(alpha = 0.15f),
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text,
            color = color,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}
