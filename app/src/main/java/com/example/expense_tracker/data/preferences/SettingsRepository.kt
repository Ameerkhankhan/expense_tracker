package com.example.expense_tracker.data.preferences

import com.example.expense_tracker.model.Currency
import kotlinx.coroutines.flow.Flow

/**
 * User settings that persist across launches. Like [ExpenseRepository], this is an
 * interface so the ViewModel can be tested with a fake.
 */
interface SettingsRepository {
    val currency: Flow<Currency>
    suspend fun setCurrency(currency: Currency)
}
