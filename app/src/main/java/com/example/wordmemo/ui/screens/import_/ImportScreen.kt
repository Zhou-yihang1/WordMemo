package com.example.wordmemo.ui.screens.import_

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.wordmemo.ui.theme.Green40
import com.example.wordmemo.ui.theme.Red40

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ImportScreen(
    viewModel: ImportViewModel,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    var pastedText by remember { mutableStateOf("") }

    // SAF 文件选择器
    val filePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            val text = context.contentResolver
                .openInputStream(uri)
                ?.bufferedReader(Charsets.UTF_8)
                ?.use { it.readText() }
            if (text != null) viewModel.importCsv(text)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("导入词库") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("CSV 格式说明", fontWeight = FontWeight.Bold)
                    Text("每行：单词,音标,释义,例句", style = MaterialTheme.typography.bodySmall)
                    Text("首行可为表头：word,phonetic,meaning,example", style = MaterialTheme.typography.bodySmall)
                    Text("含逗号的字段请用双引号包裹", style = MaterialTheme.typography.bodySmall)
                }
            }

            Button(
                onClick = {
                    filePicker.launch(
                        arrayOf("text/*", "text/csv", "text/comma-separated-values", "*/*")
                    )
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("选择 CSV 文件") }

            Text("或直接粘贴 CSV 文本：")
            OutlinedTextField(
                value = pastedText,
                onValueChange = { pastedText = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                placeholder = { Text("word,phonetic,meaning,example\napple,/ˈæpl/,苹果,I like apples.") }
            )

            Button(
                onClick = {
                    viewModel.importCsv(pastedText)
                    pastedText = ""
                },
                enabled = pastedText.isNotBlank() && !state.importing,
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (state.importing) "导入中…" else "导入粘贴内容") }

            state.successMessage?.let {
                Text(it, color = Green40)
            }
            state.errorMessage?.let {
                Text(it, color = Red40)
            }
        }
    }
}
