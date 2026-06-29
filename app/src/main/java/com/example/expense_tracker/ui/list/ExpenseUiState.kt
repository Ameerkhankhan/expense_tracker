package com.example.expense_tracker.ui.list

import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.Expense

/**
 * Single immutable state object the screen renders. Bundling everything the UI
 * needs into one value (rather than several independent flows) keeps the screen
 * trivial to render and the state easy to reason about.
 *
 * [expenses] holds only the *current* month; completed months live on the history
 * screen.
 */
data class ExpenseUiState(
    val monthLabel: String = "",
    val expenses: List<Expense> = emptyList(),
    val monthlyTotal: Double = 0.0,
    val currency: Currency = Currency.DEFAULT,
    val isLoading: Boolean = true,
    val error: String? = null,
)
