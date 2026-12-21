package com.example.wordmemo.data.network

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * 每日一句网络接口。
 *
 * 使用 Android 原生 HttpURLConnection 发起 HTTPS GET 请求，
 * 不引入 Retrofit/OkHttp 等第三方网络库，便于理解网络请求的完整流程。
 * 接口为免费公开的“一言”服务，返回 JSON，无需申请密钥。
 */
object DailyQuoteApi {

    private const val ENDPOINT = "https://v1.hitokoto.cn/"
    private const val TIMEOUT_MS = 8000

    /**
     * 从网络获取一句句子；必须在协程中调用，内部切换到 IO 线程执行。
     * 网络异常或返回码非 200 时抛出异常，由上层 ViewModel 统一处理。
     */
    suspend fun fetchQuote(): DailyQuote = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                setRequestProperty("Accept", "application/json")
            }
            conn.connect()

            val code = conn.responseCode
            if (code != HttpURLConnection.HTTP_OK) {
                throw IllegalStateException("服务器返回错误码：$code")
            }

            // 读取响应体并解析 JSON
            val body = conn.inputStream.bufferedReader().use { it.readText() }
            val json = JSONObject(body)
            DailyQuote(
                content = json.getString("hitokoto"),
                source = json.optString("from", ""),
                author = if (json.isNull("from_who")) null else json.optString("from_who", "")
            )
        } finally {
            conn?.disconnect()
        }
    }
}
