package com.debas.spendly.data

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class ExpenseDatabase(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """
            CREATE TABLE expenses (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                amount_minor INTEGER NOT NULL,
                category TEXT NOT NULL,
                note TEXT NOT NULL DEFAULT '',
                date_epoch_day INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )
            """.trimIndent(),
        )
        db.execSQL("CREATE INDEX idx_expenses_date ON expenses(date_epoch_day)")
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) = Unit

    fun readAll(): List<Expense> {
        readableDatabase.query(
            TABLE,
            null,
            null,
            null,
            null,
            null,
            "date_epoch_day DESC, created_at DESC",
        ).use { cursor ->
            val expenses = ArrayList<Expense>(cursor.count)
            while (cursor.moveToNext()) {
                expenses += cursor.toExpense()
            }
            return expenses
        }
    }

    fun upsert(expense: Expense): Long {
        val values = ContentValues().apply {
            if (expense.id != 0L) put("id", expense.id)
            put("amount_minor", expense.amountMinor)
            put("category", expense.category.name)
            put("note", expense.note)
            put("date_epoch_day", expense.dateEpochDay)
            put("created_at", expense.createdAt)
        }
        return writableDatabase.insertWithOnConflict(TABLE, null, values, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun delete(id: Long) {
        writableDatabase.delete(TABLE, "id = ?", arrayOf(id.toString()))
    }

    private fun Cursor.toExpense() = Expense(
        id = getLong(getColumnIndexOrThrow("id")),
        amountMinor = getLong(getColumnIndexOrThrow("amount_minor")),
        category = Category.fromName(getString(getColumnIndexOrThrow("category"))),
        note = getString(getColumnIndexOrThrow("note")),
        dateEpochDay = getLong(getColumnIndexOrThrow("date_epoch_day")),
        createdAt = getLong(getColumnIndexOrThrow("created_at")),
    )

    private companion object {
        const val DATABASE_NAME = "spendly.db"
        const val DATABASE_VERSION = 1
        const val TABLE = "expenses"
    }
}
