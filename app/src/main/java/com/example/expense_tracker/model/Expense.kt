package com.example.expense_tracker.model

/**
 * Domain model used by the ViewModel and UI. Kept separate from
 * [com.example.expense_tracker.data.local.ExpenseEntity] so the UI layer never
 * depends on Room.
 */
data class Expense(
    val id: Long = 0,
    val amount: Double,
    val category: String,
    val note: String,
    val timestamp: Long,
)
