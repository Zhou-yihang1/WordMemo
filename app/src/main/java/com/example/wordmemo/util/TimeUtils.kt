package com.example.wordmemo.util

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** 时间戳与可读日期的转换（minSdk 26 可直接用 java.time） */
object TimeUtils {

    private val dateTimeFormatter =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm", Locale.getDefault())
    private val shortDateFormatter =
        DateTimeFormatter.ofPattern("MM-dd", Locale.getDefault())

    fun formatDateTime(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(dateTimeFormatter)

    fun formatShortDate(timestamp: Long): String =
        Instant.ofEpochMilli(timestamp)
            .atZone(ZoneId.systemDefault())
            .format(shortDateFormatter)
}
