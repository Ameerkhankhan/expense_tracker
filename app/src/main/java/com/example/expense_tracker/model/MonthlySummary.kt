package com.example.expense_tracker.model

/**
 * A completed (past) month's expenses rolled up for the history screen.
 */
data class MonthlySummary(
    val year: Int,
    val month: Int, // 0-based, matching Calendar.MONTH
    val label: String, // e.g. "May 2026"
    val total: Double,
    val expenses: List<Expense>,
)
