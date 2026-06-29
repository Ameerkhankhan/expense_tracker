package com.example.expense_tracker.ui.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expense_tracker.data.preferences.SettingsRepository
import com.example.expense_tracker.data.repository.ExpenseRepository
import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.MonthlySummary
import com.example.expense_tracker.util.MonthUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class HistoryUiState(
    val months: List<MonthlySummary> = emptyList(),
    val currency: Currency = Currency.DEFAULT,
    val isLoading: Boolean = true,
)

/**
 * Rolls every completed (pre-current) month up into a [MonthlySummary], newest
 * first. The split between "current" and "history" is purely a query on the same
 * Room table, so a month appears here automatically once it ends.
 */
@HiltViewModel
class HistoryViewModel @Inject constructor(
    repository: ExpenseRepository,
    settings: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<HistoryUiState> =
        combine(repository.observeExpenses(), settings.currency) { expenses, currency ->
            val current = MonthUtils.currentYearMonth()
            val currentOrdinal = MonthUtils.ordinal(current.first, current.second)

            val months = expenses
                .filter { expense ->
                    val (year, month) = MonthUtils.yearMonth(expense.timestamp)
                    MonthUtils.ordinal(year, month) < currentOrdinal
                }
                .groupBy { MonthUtils.yearMonth(it.timestamp) }
                .map { (yearMonth, monthExpenses) ->
                    val (year, month) = yearMonth
                    MonthlySummary(
                        year = year,
                        month = month,
                        label = MonthUtils.label(year, month),
                        total = monthExpenses.sumOf { it.amount },
                        expenses = monthExpenses,
                    )
                }
                .sortedByDescending { MonthUtils.ordinal(it.year, it.month) }

            HistoryUiState(months = months, currency = currency, isLoading = false)
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = HistoryUiState(),
            )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
    }
}
