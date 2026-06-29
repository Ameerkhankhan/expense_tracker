package com.example.expense_tracker

import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.Expense
import com.example.expense_tracker.ui.insights.InsightsViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val day = 24L * 60 * 60 * 1000

    @Test
    fun `current month is grouped by category, largest first, with fractions`() = runTest {
        val now = System.currentTimeMillis()
        val vm = InsightsViewModel(
            FakeExpenseRepository(
                listOf(
                    Expense(id = 1, amount = 60.0, category = "Food", note = "", timestamp = now),
                    Expense(id = 2, amount = 20.0, category = "Food", note = "", timestamp = now),
                    Expense(id = 3, amount = 20.0, category = "Travel", note = "", timestamp = now),
                ),
            ),
            FakeSettingsRepository(Currency.INR),
        )

        val state = vm.uiState.first { !it.isLoading }

        assertEquals(100.0, state.monthTotal, 0.001)
        assertEquals(2, state.categories.size)
        // Largest category first.
        assertEquals("Food", state.categories[0].category)
        assertEquals(80.0, state.categories[0].total, 0.001)
        assertEquals(0.8f, state.categories[0].fraction, 0.001f)
        assertEquals("Travel", state.categories[1].category)
        assertEquals(0.2f, state.categories[1].fraction, 0.001f)
        assertEquals(Currency.INR, state.currency)
    }

    @Test
    fun `trend covers six months ending with the current one`() = runTest {
        val now = System.currentTimeMillis()
        val vm = InsightsViewModel(
            FakeExpenseRepository(
                listOf(
                    Expense(id = 1, amount = 15.0, category = "A", note = "", timestamp = now),
                    // ~2 months ago — lands in an earlier trend bucket.
                    Expense(id = 2, amount = 40.0, category = "B", note = "", timestamp = now - 70 * day),
                ),
            ),
            FakeSettingsRepository(),
        )

        val state = vm.uiState.first { !it.isLoading }

        assertEquals(6, state.trend.size)
        // The last bar is the current month and carries this month's spend.
        val current = state.trend.last()
        assertTrue(current.isCurrent)
        assertEquals(15.0, current.total, 0.001)
        // Only one bar is flagged current.
        assertEquals(1, state.trend.count { it.isCurrent })
        // The total across the trend window includes the older expense too.
        assertEquals(55.0, state.trend.sumOf { it.total }, 0.001)
    }

    @Test
    fun `no expenses yields empty categories and zeroed trend`() = runTest {
        val vm = InsightsViewModel(FakeExpenseRepository(), FakeSettingsRepository())

        val state = vm.uiState.first { !it.isLoading }

        assertTrue(state.categories.isEmpty())
        assertEquals(0.0, state.monthTotal, 0.001)
        assertEquals(6, state.trend.size)
        assertTrue(state.trend.all { it.total == 0.0 })
        assertFalse(state.trend.first().isCurrent)
    }
}
