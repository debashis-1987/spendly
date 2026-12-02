package com.debas.spendly

import android.app.Application
import android.content.Context
import com.debas.spendly.data.ExpenseDatabase
import com.debas.spendly.data.ExpenseRepository
import com.debas.spendly.data.SettingsRepository

class SpendlyApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}

class AppContainer(context: Context) {
    val expenseRepository = ExpenseRepository(ExpenseDatabase(context))
    val settingsRepository = SettingsRepository(context)
}
