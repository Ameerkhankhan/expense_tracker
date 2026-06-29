package com.example.expense_tracker

import com.example.expense_tracker.data.preferences.SettingsRepository
import com.example.expense_tracker.model.Currency
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

/** In-memory [SettingsRepository] for unit tests. */
class FakeSettingsRepository(initial: Currency = Currency.USD) : SettingsRepository {

    private val state = MutableStateFlow(initial)

    override val currency: Flow<Currency> = state

    override suspend fun setCurrency(currency: Currency) {
        state.value = currency
    }
}
