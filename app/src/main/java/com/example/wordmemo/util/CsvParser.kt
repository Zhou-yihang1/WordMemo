package com.example.wordmemo.util

/**
 * 轻量 CSV 解析器（字符级状态机）。
 * 支持：逗号分隔、双引号包裹字段、引号内 "" 转义、CRLF 换行。
 * 词库导入与种子数据读取都复用它。
 */
object CsvParser {

    fun parse(content: String): List<List<String>> {
        val rows = mutableListOf<MutableList<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false

        fun pushField() {
            row.add(field.toString())
            field.setLength(0)
        }

        fun pushRow() {
            rows.add(row)
            row = mutableListOf()
        }

        var i = 0
        while (i < content.length) {
            val c = content[i]
            if (inQuotes) {
                when {
                    c == '"' -> {
                        // 连续两个引号 => 一个字面引号
                        if (i + 1 < content.length && content[i + 1] == '"') {
                            field.append('"')
                            i++
                        } else {
                            inQuotes = false
                        }
                    }
                    else -> field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> pushField()
                    '\n' -> {
                        pushField()
                        pushRow()
                    }
                    // CRLF 中的 CR 忽略，交给 LF 处理
                    '\r' -> Unit
                    else -> field.append(c)
                }
            }
            i++
        }

        // 处理最后一行（文件末尾可能没有换行符）
        if (field.isNotEmpty() || row.isNotEmpty()) {
            pushField()
            pushRow()
        }

        // 过滤纯空白行
        return rows.filter { cells ->
            cells.isNotEmpty() && !(cells.size == 1 && cells[0].isBlank())
        }
    }
}
