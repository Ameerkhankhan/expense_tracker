package com.example.expense_tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.expense_tracker.ui.add.AddExpenseScreen
import com.example.expense_tracker.ui.history.HistoryScreen
import com.example.expense_tracker.ui.history.HistoryViewModel
import com.example.expense_tracker.ui.insights.InsightsScreen
import com.example.expense_tracker.ui.insights.InsightsViewModel
import com.example.expense_tracker.ui.list.ExpenseListScreen
import com.example.expense_tracker.ui.list.ExpenseViewModel
import com.example.expense_tracker.ui.theme.Expense_TrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Expense_TrackerTheme {
                ExpenseApp()
            }
        }
    }
}

private object Routes {
    const val LIST = "list"
    const val ADD = "add"
    const val HISTORY = "history"
    const val INSIGHTS = "insights"
    const val EDIT = "edit"
    const val EDIT_ARG_ID = "expenseId"
    const val EDIT_PATTERN = "$EDIT/{$EDIT_ARG_ID}"
    fun edit(id: Long) = "$EDIT/$id"
}

@Composable
private fun ExpenseApp() {
    val navController = rememberNavController()
    // Scope a single ViewModel to the host so both screens share the same state.
    val viewModel: ExpenseViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = Routes.LIST) {
        composable(Routes.LIST) {
            ExpenseListScreen(
                viewModel = viewModel,
                onAddClick = { navController.navigate(Routes.ADD) },
                onEditClick = { id -> navController.navigate(Routes.edit(id)) },
                onHistoryClick = { navController.navigate(Routes.HISTORY) },
                onInsightsClick = { navController.navigate(Routes.INSIGHTS) },
            )
        }
        composable(Routes.ADD) {
            AddExpenseScreen(
                viewModel = viewModel,
                onDone = { navController.popBackStack() },
            )
        }
        composable(
            route = Routes.EDIT_PATTERN,
            arguments = listOf(navArgument(Routes.EDIT_ARG_ID) { type = NavType.LongType }),
        ) { backStackEntry ->
            val expenseId = backStackEntry.arguments?.getLong(Routes.EDIT_ARG_ID)
            AddExpenseScreen(
                viewModel = viewModel,
                onDone = { navController.popBackStack() },
                editId = expenseId,
            )
        }
        composable(Routes.HISTORY) {
            val historyViewModel: HistoryViewModel = hiltViewModel()
            HistoryScreen(
                viewModel = historyViewModel,
                onBack = { navController.popBackStack() },
            )
        }
        composable(Routes.INSIGHTS) {
            val insightsViewModel: InsightsViewModel = hiltViewModel()
            InsightsScreen(
                viewModel = insightsViewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
