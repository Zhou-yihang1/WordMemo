package com.example.wordmemo.ui.navigation

/** 路由常量集中管理 */
object Routes {
    const val HOME = "home"
    const val WORD_LIST = "wordlist"
    const val STATS = "stats"
    const val STUDY = "study"
    const val QUIZ = "quiz"
    const val IMPORT = "import"
    const val DAILY_QUOTE = "daily_quote"
    const val HISTORY = "history"

    private const val DETAIL_BASE = "detail"
    const val DETAIL = "$DETAIL_BASE/{wordId}"
    fun detail(wordId: Long): String = "$DETAIL_BASE/$wordId"

    /** 需要显示底部导航栏的目的地 */
    val bottomBarRoutes = setOf(HOME, WORD_LIST, STATS)
}
