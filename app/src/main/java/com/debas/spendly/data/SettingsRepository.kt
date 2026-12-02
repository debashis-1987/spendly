package com.debas.spendly.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import java.io.IOException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

data class Settings(
    val currency: CurrencyOption = CurrencyOption.INR,
    val monthlyBudgetMinor: Long = 0L,
)

enum class CurrencyOption(val code: String, val symbol: String, val label: String) {
    INR("INR", "₹", "Indian rupee"),
    USD("USD", "$", "US dollar"),
    EUR("EUR", "€", "Euro"),
    GBP("GBP", "£", "British pound");

    companion object {
        fun fromCode(code: String?): CurrencyOption = entries.firstOrNull { it.code == code } ?: INR
    }
}

private val Context.settingsDataStore by preferencesDataStore(name = "spendly_settings")

class SettingsRepository(private val context: Context) {

    val settings: Flow<Settings> = context.settingsDataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences ->
            Settings(
                currency = CurrencyOption.fromCode(preferences[CURRENCY]),
                monthlyBudgetMinor = preferences[BUDGET] ?: 0L,
            )
        }

    suspend fun setCurrency(option: CurrencyOption) {
        context.settingsDataStore.edit { it[CURRENCY] = option.code }
    }

    suspend fun setMonthlyBudget(amountMinor: Long) {
        context.settingsDataStore.edit { it[BUDGET] = amountMinor.coerceAtLeast(0L) }
    }

    private companion object {
        val CURRENCY = stringPreferencesKey("currency")
        val BUDGET = longPreferencesKey("monthly_budget_minor")
    }
}
