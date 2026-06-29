package com.example.expense_tracker.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expense_tracker.data.preferences.SettingsRepository
import com.example.expense_tracker.data.repository.ExpenseRepository
import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.Expense
import com.example.expense_tracker.util.MonthUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Owns the screen state for the current month's expenses.
 *
 * Note there are no `android.*` imports beyond [ViewModel]/[viewModelScope]: the
 * ViewModel depends only on repository abstractions, which is what keeps it
 * unit-testable on the JVM.
 */
@HiltViewModel
class ExpenseViewModel @Inject constructor(
    private val repository: ExpenseRepository,
    private val settings: SettingsRepository,
) : ViewModel() {

    private val errors = MutableStateFlow<String?>(null)

    /**
     * State is *derived* from the expense flow + the chosen currency, so the
     * current-month list, its total, and the displayed symbol can never drift out
     * of sync with the underlying data.
     */
    val uiState: StateFlow<ExpenseUiState> =
        combine(repository.observeExpenses(), settings.currency, errors) { expenses, currency, error ->
            val (year, month) = MonthUtils.currentYearMonth()
            val currentMonth = expenses.filter { MonthUtils.isInCurrentMonth(it.timestamp) }
            ExpenseUiState(
                monthLabel = MonthUtils.label(year, month),
                expenses = currentMonth,
                monthlyTotal = currentMonth.sumOf { it.amount },
                currency = currency,
                isLoading = false,
                error = error,
            )
        }
            .catch { e -> emit(ExpenseUiState(isLoading = false, error = e.message)) }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = ExpenseUiState(),
            )

    fun addExpense(amount: Double, category: String, note: String) {
        viewModelScope.launch {
            runCatching {
                repository.addExpense(
                    Expense(
                        amount = amount,
                        category = category,
                        note = note,
                        timestamp = System.currentTimeMillis(),
                    ),
                )
            }.onFailure { errors.value = it.message ?: "Failed to add expense" }
        }
    }

    /**
     * Persists edits to an existing expense, preserving its [Expense.id] and original
     * [Expense.timestamp] so the row keeps its place in the month it was recorded in.
     */
    fun updateExpense(id: Long, amount: Double, category: String, note: String) {
        viewModelScope.launch {
            runCatching {
                val existing = uiState.value.expenses.firstOrNull { it.id == id } ?: return@launch
                repository.updateExpense(
                    existing.copy(amount = amount, category = category, note = note),
                )
            }.onFailure { errors.value = it.message ?: "Failed to update expense" }
        }
    }

    /** Looks up an expense in the current state, e.g. to prefill the edit form. */
    fun expenseById(id: Long): Expense? = uiState.value.expenses.firstOrNull { it.id == id }

    fun deleteExpense(expense: Expense) {
        viewModelScope.launch {
            runCatching { repository.deleteExpense(expense) }
                .onFailure { errors.value = it.message ?: "Failed to delete expense" }
        }
    }

    fun setCurrency(currency: Currency) {
        viewModelScope.launch { settings.setCurrency(currency) }
    }

    fun consumeError() {
        errors.value = null
    }

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
