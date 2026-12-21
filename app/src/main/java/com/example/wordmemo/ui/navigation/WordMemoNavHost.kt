package com.example.wordmemo.ui.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.wordmemo.di.WordMemoViewModelFactory
import com.example.wordmemo.ui.screens.dailyquote.DailyQuoteScreen
import com.example.wordmemo.ui.screens.dailyquote.DailyQuoteViewModel
import com.example.wordmemo.ui.screens.detail.DetailScreen
import com.example.wordmemo.ui.screens.detail.DetailViewModel
import com.example.wordmemo.ui.screens.history.HistoryScreen
import com.example.wordmemo.ui.screens.history.HistoryViewModel
import com.example.wordmemo.ui.screens.home.HomeScreen
import com.example.wordmemo.ui.screens.home.HomeViewModel
import com.example.wordmemo.ui.screens.import_.ImportScreen
import com.example.wordmemo.ui.screens.import_.ImportViewModel
import com.example.wordmemo.ui.screens.quiz.QuizScreen
import com.example.wordmemo.ui.screens.quiz.QuizViewModel
import com.example.wordmemo.ui.screens.stats.StatsScreen
import com.example.wordmemo.ui.screens.stats.StatsViewModel
import com.example.wordmemo.ui.screens.study.StudyScreen
import com.example.wordmemo.ui.screens.study.StudyViewModel
import com.example.wordmemo.ui.screens.wordlist.WordListScreen
import com.example.wordmemo.ui.screens.wordlist.WordListViewModel

@Composable
fun WordMemoNavHost(
    navController: NavHostController,
    factory: WordMemoViewModelFactory
) {
    NavHost(
        navController = navController,
        startDestination = Routes.HOME
    ) {
        composable(Routes.HOME) {
            val homeViewModel: HomeViewModel = viewModel(factory = factory)
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToStudy = { navController.navigate(Routes.STUDY) },
                onNavigateToQuiz = { navController.navigate(Routes.QUIZ) },
                onNavigateToDailyQuote = { navController.navigate(Routes.DAILY_QUOTE) },
                onNavigateToHistory = { navController.navigate(Routes.HISTORY) }
            )
        }

        composable(Routes.WORD_LIST) {
            val listViewModel: WordListViewModel = viewModel(factory = factory)
            WordListScreen(
                viewModel = listViewModel,
                onWordClick = { id -> navController.navigate(Routes.detail(id)) },
                onImportClick = { navController.navigate(Routes.IMPORT) }
            )
        }

        composable(Routes.STATS) {
            val statsViewModel: StatsViewModel = viewModel(factory = factory)
            StatsScreen(viewModel = statsViewModel)
        }

        composable(Routes.STUDY) {
            val studyViewModel: StudyViewModel = viewModel(factory = factory)
            StudyScreen(
                viewModel = studyViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.QUIZ) {
            val quizViewModel: QuizViewModel = viewModel(factory = factory)
            QuizScreen(
                viewModel = quizViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.IMPORT) {
            val importViewModel: ImportViewModel = viewModel(factory = factory)
            ImportScreen(
                viewModel = importViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.DAILY_QUOTE) {
            val dailyQuoteViewModel: DailyQuoteViewModel = viewModel(factory = factory)
            DailyQuoteScreen(
                viewModel = dailyQuoteViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.HISTORY) {
            val historyViewModel: HistoryViewModel = viewModel(factory = factory)
            HistoryScreen(
                viewModel = historyViewModel,
                onBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(
                navArgument("wordId") { type = NavType.LongType }
            )
        ) { backStackEntry ->
            val wordId = backStackEntry.arguments?.getLong("wordId") ?: -1L
            val detailViewModel: DetailViewModel = viewModel(factory = factory)
            DetailScreen(
                wordId = wordId,
                viewModel = detailViewModel,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
