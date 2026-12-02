package com.debas.spendly.util

import com.debas.spendly.data.Category
import com.debas.spendly.data.Expense
import java.time.LocalDate
import java.time.YearMonth
import org.junit.Assert.assertEquals
import org.junit.Test

class SummariesTest {

    private fun expense(
        amountMinor: Long,
        category: Category,
        date: String,
        id: Long = 0L,
    ) = Expense(
        id = id,
        amountMinor = amountMinor,
        category = category,
        note = "",
        dateEpochDay = LocalDate.parse(date).toEpochDay(),
        createdAt = 0L,
    )

    private val expenses = listOf(
        expense(1234, Category.FOOD, "2026-03-02"),
        expense(5000, Category.GROCERIES, "2026-03-15"),
        expense(800, Category.FOOD, "2026-03-20"),
        expense(9999, Category.FOOD, "2026-04-01"),
    )

    @Test
    fun summaryOnlyIncludesRequestedMonth() {
        val summary = summarize(expenses, YearMonth.of(2026, 3))
        assertEquals(7034L, summary.totalMinor)
        assertEquals(2034L, summary.byCategory[Category.FOOD])
        assertEquals(5000L, summary.byCategory[Category.GROCERIES])
    }

    @Test
    fun summaryHandlesEmptyMonth() {
        val summary = summarize(expenses, YearMonth.of(2025, 12))
        assertEquals(0L, summary.totalMinor)
        assertEquals(emptyMap<Category, Long>(), summary.byCategory)
    }

    @Test
    fun monthlyTotalsCoverRequestedWindow() {
        val totals = monthlyTotals(expenses, YearMonth.of(2026, 4), 3)
        assertEquals(3, totals.size)
        assertEquals(YearMonth.of(2026, 2) to 0L, totals[0])
        assertEquals(YearMonth.of(2026, 3) to 7034L, totals[1])
        assertEquals(YearMonth.of(2026, 4) to 9999L, totals[2])
    }

    @Test
    fun monthKeyRoundTrips() {
        val month = YearMonth.of(2026, 12)
        assertEquals(month, monthFromKey(monthKey(month)))
        assertEquals(YearMonth.of(2027, 1), monthFromKey(monthKey(month) + 1))
    }
}
