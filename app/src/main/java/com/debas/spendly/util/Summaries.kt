package com.debas.spendly.util

import com.debas.spendly.data.Category
import com.debas.spendly.data.Expense
import java.time.LocalDate
import java.time.YearMonth

data class MonthSummary(
    val totalMinor: Long,
    val byCategory: Map<Category, Long>,
)

fun Expense.month(): YearMonth = YearMonth.from(LocalDate.ofEpochDay(dateEpochDay))

fun summarize(expenses: List<Expense>, month: YearMonth): MonthSummary {
    val filtered = expenses.filter { it.month() == month }
    return MonthSummary(
        totalMinor = filtered.sumOf { it.amountMinor },
        byCategory = filtered
            .groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amountMinor } },
    )
}

fun monthlyTotals(
    expenses: List<Expense>,
    endMonth: YearMonth,
    months: Int,
): List<Pair<YearMonth, Long>> {
    if (months <= 0) return emptyList()
    return (months - 1 downTo 0).map { offset ->
        val month = endMonth.minusMonths(offset.toLong())
        month to expenses.filter { it.month() == month }.sumOf { it.amountMinor }
    }
}
