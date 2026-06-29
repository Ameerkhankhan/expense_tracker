package com.example.expense_tracker.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.expense_tracker.model.Currency
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    @ApplicationContext private val context: Context,
) : SettingsRepository {

    private object Keys {
        val CURRENCY = stringPreferencesKey("currency_code")
    }

    override val currency: Flow<Currency> =
        context.dataStore.data.map { prefs -> Currency.fromCode(prefs[Keys.CURRENCY]) }

    override suspend fun setCurrency(currency: Currency) {
        context.dataStore.edit { prefs -> prefs[Keys.CURRENCY] = currency.code }
    }
}
