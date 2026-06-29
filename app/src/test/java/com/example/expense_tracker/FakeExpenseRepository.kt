package com.example.expense_tracker

import com.example.expense_tracker.data.repository.ExpenseRepository
import com.example.expense_tracker.model.Expense
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update

/**
 * In-memory [ExpenseRepository] for unit tests. Because the ViewModel depends on
 * the interface, swapping this in needs no Room, no Android, no mocking framework.
 */
class FakeExpenseRepository(initial: List<Expense> = emptyList()) : ExpenseRepository {

    private val expenses = MutableStateFlow(initial)

    override fun observeExpenses(): Flow<List<Expense>> = expenses

    override suspend fun addExpense(expense: Expense) {
        expenses.update { it + expense }
    }

    override suspend fun updateExpense(expense: Expense) {
        expenses.update { list -> list.map { if (it.id == expense.id) expense else it } }
    }

    override suspend fun deleteExpense(expense: Expense) {
        expenses.update { list -> list.filterNot { it.id == expense.id } }
    }
}
