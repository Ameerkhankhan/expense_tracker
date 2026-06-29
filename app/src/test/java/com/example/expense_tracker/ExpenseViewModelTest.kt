package com.example.expense_tracker

import com.example.expense_tracker.model.Currency
import com.example.expense_tracker.model.Expense
import com.example.expense_tracker.ui.list.ExpenseViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExpenseViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private fun viewModel(
        expenses: List<Expense> = emptyList(),
        currency: Currency = Currency.USD,
    ) = ExpenseViewModel(FakeExpenseRepository(expenses), FakeSettingsRepository(currency))

    @Test
    fun `initial state is loading before the data flow emits`() {
        // No collector yet, so uiState exposes its initial value.
        assertTrue(viewModel().uiState.value.isLoading)
    }

    @Test
    fun `monthly total sums amounts in the current month`() = runTest {
        val now = System.currentTimeMillis()
        val vm = viewModel(
            listOf(
                Expense(id = 1, amount = 100.0, category = "Food", note = "", timestamp = now),
                Expense(id = 2, amount = 50.50, category = "Travel", note = "", timestamp = now),
            ),
        )

        val state = vm.uiState.first { !it.isLoading }

        assertEquals(2, state.expenses.size)
        assertEquals(150.50, state.monthlyTotal, 0.001)
    }

    @Test
    fun `expenses from past months are excluded from the current screen`() = runTest {
        val now = System.currentTimeMillis()
        val twoMonthsAgo = now - 60L * 24 * 60 * 60 * 1000
        val vm = viewModel(
            listOf(
                Expense(id = 1, amount = 100.0, category = "Food", note = "", timestamp = now),
                Expense(id = 2, amount = 999.0, category = "Old", note = "", timestamp = twoMonthsAgo),
            ),
        )

        val state = vm.uiState.first { !it.isLoading }

        // Only the current month is shown on the main screen.
        assertEquals(1, state.expenses.size)
        assertEquals(100.0, state.monthlyTotal, 0.001)
    }

    @Test
    fun `adding an expense updates the list and the total`() = runTest {
        val vm = viewModel()

        vm.addExpense(amount = 42.0, category = "Coffee", note = "latte")

        val state = vm.uiState.first { it.expenses.isNotEmpty() }
        assertEquals(1, state.expenses.size)
        assertEquals(42.0, state.monthlyTotal, 0.001)
    }

    @Test
    fun `updating an expense edits the row in place and keeps its timestamp`() = runTest {
        val now = System.currentTimeMillis()
        val vm = viewModel(
            listOf(Expense(id = 1, amount = 100.0, category = "Fod", note = "typo", timestamp = now)),
        )

        // A collector must be active for uiState.value to reflect the data the
        // update path reads from.
        vm.uiState.first { it.expenses.isNotEmpty() }

        vm.updateExpense(id = 1, amount = 120.0, category = "Food", note = "fixed")

        val state = vm.uiState.first { it.expenses.firstOrNull()?.category == "Food" }
        val edited = state.expenses.single()
        assertEquals(1L, edited.id)
        assertEquals(120.0, edited.amount, 0.001)
        assertEquals("fixed", edited.note)
        assertEquals(now, edited.timestamp)
    }

    @Test
    fun `selected currency is reflected in state and can be changed`() = runTest {
        val vm = viewModel(currency = Currency.INR)

        assertEquals(Currency.INR, vm.uiState.first { !it.isLoading }.currency)

        vm.setCurrency(Currency.USD)
        assertEquals(Currency.USD, vm.uiState.first { it.currency == Currency.USD }.currency)
    }
}
