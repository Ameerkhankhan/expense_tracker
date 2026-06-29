package com.example.expense_tracker.model

/**
 * One category's slice of a month's spending, used to render the donut chart and
 * its legend. [fraction] is the share of the month's total (0f..1f) so the UI can
 * draw arc sweeps and percentages without recomputing the total.
 */
data class CategorySlice(
    val category: String,
    val total: Double,
    val fraction: Float,
)

/**
 * One bar in the month-over-month trend chart. [isCurrent] flags the month the user
 * is currently in so the UI can highlight it.
 */
data class MonthPoint(
    val label: String, // short month name, e.g. "Jun"
    val total: Double,
    val isCurrent: Boolean,
)
