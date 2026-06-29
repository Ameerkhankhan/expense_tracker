package com.example.expense_tracker.ui

import com.example.expense_tracker.model.Currency
import java.text.DecimalFormat

private val amountFormat = DecimalFormat("#,##0.00")

/** Renders an amount with the currency's symbol, e.g. "$1,250.50" or "₹1,250.50". */
fun Currency.format(amount: Double): String = "$symbol${amountFormat.format(amount)}"
