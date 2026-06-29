package com.example.expense_tracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room representation of a single expense row. This is a persistence concern and
 * deliberately stays inside the data layer — the rest of the app works with the
 * [com.example.expense_tracker.model.Expense] domain model instead.
 */
@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val category: String,
    val note: String,
    val timestamp: Long,
)
