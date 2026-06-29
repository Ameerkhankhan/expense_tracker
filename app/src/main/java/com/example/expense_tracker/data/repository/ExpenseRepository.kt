package com.example.expense_tracker.data.repository

import com.example.expense_tracker.model.Expense
import kotlinx.coroutines.flow.Flow

/**
 * Abstraction over the expense data source(s). Declaring this as an interface is
 * what makes the ViewModel testable: tests inject a fake implementation instead of
 * a real Room-backed one, with no Android dependencies in sight.
 */
interface ExpenseRepository {
    fun observeExpenses(): Flow<List<Expense>>
    suspend fun addExpense(expense: Expense)
    suspend fun updateExpense(expense: Expense)
    suspend fun deleteExpense(expense: Expense)
}
