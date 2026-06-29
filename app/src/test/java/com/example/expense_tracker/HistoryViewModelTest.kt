package com.example.expense_tracker

import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.Expense
import com.example.expense_tracker.ui.history.HistoryViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val day = 24L * 60 * 60 * 1000

    @Test
    fun `current month is excluded and past months are grouped with totals`() = runTest {
        val now = System.currentTimeMillis()
        val aboutOneMonthAgo = now - 40 * day
        val aboutTwoMonthsAgo = now - 75 * day

        val vm = HistoryViewModel(
            FakeExpenseRepository(
                listOf(
                    Expense(id = 1, amount = 10.0, category = "Now", note = "", timestamp = now),
                    Expense(id = 2, amount = 30.0, category = "A", note = "", timestamp = aboutOneMonthAgo),
                    Expense(id = 3, amount = 20.0, category = "B", note = "", timestamp = aboutOneMonthAgo),
                    Expense(id = 4, amount = 5.0, category = "C", note = "", timestamp = aboutTwoMonthsAgo),
                ),
            ),
            FakeSettingsRepository(Currency.INR),
        )

        val state = vm.uiState.first { !it.isLoading }

        // The current month must not appear in history.
        assertTrue(state.months.none { it.expenses.any { e -> e.id == 1L } })
        // Two past months, newest first.
        assertEquals(2, state.months.size)
        assertEquals(50.0, state.months[0].total, 0.001) // one-month-ago bucket: 30 + 20
        assertEquals(5.0, state.months[1].total, 0.001)   // two-months-ago bucket
        assertEquals(Currency.INR, state.currency)
    }

    @Test
    fun `no past expenses yields empty history`() = runTest {
        val now = System.currentTimeMillis()
        val vm = HistoryViewModel(
            FakeExpenseRepository(
                listOf(Expense(id = 1, amount = 10.0, category = "Now", note = "", timestamp = now)),
            ),
            FakeSettingsRepository(),
        )

        val state = vm.uiState.first { !it.isLoading }
        assertTrue(state.months.isEmpty())
    }
}
