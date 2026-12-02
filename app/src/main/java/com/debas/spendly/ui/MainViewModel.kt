package com.debas.spendly.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.debas.spendly.SpendlyApplication
import com.debas.spendly.data.CurrencyOption
import com.debas.spendly.data.Expense
import com.debas.spendly.data.Settings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val container = (application as SpendlyApplication).container

    val expenses = container.expenseRepository.expenses
    val loaded = container.expenseRepository.loaded
    val settings = container.settingsRepository.settings.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = Settings(),
    )

    init {
        viewModelScope.launch { container.expenseRepository.load() }
    }

    fun saveExpense(expense: Expense, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            container.expenseRepository.save(expense)
            onSaved()
        }
    }

    fun deleteExpense(id: Long) {
        viewModelScope.launch { container.expenseRepository.delete(id) }
    }

    fun restoreExpense(expense: Expense) {
        viewModelScope.launch {
            container.expenseRepository.save(expense.copy(id = 0L))
        }
    }

    fun setCurrency(option: CurrencyOption) {
        viewModelScope.launch { container.settingsRepository.setCurrency(option) }
    }

    fun setMonthlyBudget(amountMinor: Long) {
        viewModelScope.launch { container.settingsRepository.setMonthlyBudget(amountMinor) }
    }
}
