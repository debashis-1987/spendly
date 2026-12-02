package com.debas.spendly.data

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext

class ExpenseRepository(
    private val database: ExpenseDatabase,
    private val io: CoroutineDispatcher = Dispatchers.IO,
) {
    private val _expenses = MutableStateFlow<List<Expense>>(emptyList())
    val expenses: StateFlow<List<Expense>> = _expenses.asStateFlow()

    private val _loaded = MutableStateFlow(false)
    val loaded: StateFlow<Boolean> = _loaded.asStateFlow()

    suspend fun load() = withContext(io) {
        _expenses.value = database.readAll()
        _loaded.value = true
    }

    suspend fun save(expense: Expense): Long = withContext(io) {
        val id = database.upsert(expense)
        _expenses.value = database.readAll()
        id
    }

    suspend fun delete(id: Long) = withContext(io) {
        database.delete(id)
        _expenses.value = database.readAll()
    }
}
