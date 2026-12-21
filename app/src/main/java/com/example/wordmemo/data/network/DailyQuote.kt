package com.example.wordmemo.data.network

/**
 * 每日一句的数据模型。
 * @param content 句子正文
 * @param source  出处（作品名）
 * @param author  作者，可能为空
 */
data class DailyQuote(
    val content: String,
    val source: String,
    val author: String?
)
