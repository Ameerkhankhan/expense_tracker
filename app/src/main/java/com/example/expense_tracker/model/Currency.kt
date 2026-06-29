package com.example.expense_tracker.model

/**
 * Currencies the user can choose to display amounts in. [code] is what we persist;
 * [symbol] is what we render. Amounts are stored as raw numbers and shown with the
 * selected symbol — there is no FX conversion of existing entries.
 */
enum class Currency(val code: String, val symbol: String, val displayName: String) {
    USD("USD", "$", "US Dollar"),
    INR("INR", "₹", "Indian Rupee");

    companion object {
        val DEFAULT = USD

        fun fromCode(code: String?): Currency = entries.firstOrNull { it.code == code } ?: DEFAULT
    }
}
