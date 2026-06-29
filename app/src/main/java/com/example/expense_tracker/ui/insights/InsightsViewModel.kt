package com.example.expense_tracker.ui.insights

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.expense_tracker.data.preferences.SettingsRepository
import com.example.expense_tracker.data.repository.ExpenseRepository
import com.example.expense_tracker.model.CategorySlice
import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.MonthPoint
import com.example.expense_tracker.util.MonthUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

data class InsightsUiState(
    val monthLabel: String = "",
    val monthTotal: Double = 0.0,
    val categories: List<CategorySlice> = emptyList(),
    val trend: List<MonthPoint> = emptyList(),
    val currency: Currency = Currency.DEFAULT,
    val isLoading: Boolean = true,
)

/**
 * Derives spending analytics from the same expense [kotlinx.coroutines.flow.Flow]
 * the rest of the app uses, so the charts can never drift from the list/history.
 *
 * Two views are computed:
 *  - [InsightsUiState.categories]: the current month's spend grouped by category,
 *    largest first, each carrying its share of the month's total.
 *  - [InsightsUiState.trend]: the total for each of the last [TREND_MONTHS] months
 *    (including the current one), oldest → newest, with months of zero spend kept
 *    so the axis stays continuous.
 */
@HiltViewModel
class InsightsViewModel @Inject constructor(
    repository: ExpenseRepository,
    settings: SettingsRepository,
) : ViewModel() {

    val uiState: StateFlow<InsightsUiState> =
        combine(repository.observeExpenses(), settings.currency) { expenses, currency ->
            val (year, month) = MonthUtils.currentYearMonth()
            val currentOrdinal = MonthUtils.ordinal(year, month)

            val currentMonth = expenses.filter { MonthUtils.isInCurrentMonth(it.timestamp) }
            val monthTotal = currentMonth.sumOf { it.amount }

            val categories = currentMonth
                .groupBy { it.category }
                .map { (category, items) -> category to items.sumOf { it.amount } }
                .sortedByDescending { it.second }
                .map { (category, total) ->
                    CategorySlice(
                        category = category,
                        total = total,
                        fraction = if (monthTotal > 0) (total / monthTotal).toFloat() else 0f,
                    )
                }

            val totalsByOrdinal = expenses
                .groupBy {
                    val (y, m) = MonthUtils.yearMonth(it.timestamp)
                    MonthUtils.ordinal(y, m)
                }
                .mapValues { (_, items) -> items.sumOf { it.amount } }

            val trend = ((currentOrdinal - TREND_MONTHS + 1)..currentOrdinal).map { ordinal ->
                val y = ordinal / 12
                val m = ordinal % 12
                MonthPoint(
                    label = MonthUtils.shortLabel(y, m),
                    total = totalsByOrdinal[ordinal] ?: 0.0,
                    isCurrent = ordinal == currentOrdinal,
                )
            }

            InsightsUiState(
                monthLabel = MonthUtils.label(year, month),
                monthTotal = monthTotal,
                categories = categories,
                trend = trend,
                currency = currency,
                isLoading = false,
            )
        }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MS),
                initialValue = InsightsUiState(),
            )

    private companion object {
        const val STOP_TIMEOUT_MS = 5_000L
        const val TREND_MONTHS = 6
    }
}
