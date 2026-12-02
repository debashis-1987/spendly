package com.debas.spendly.data

enum class Category(val label: String, val emoji: String) {
    FOOD("Food", "🍜"),
    GROCERIES("Groceries", "🛒"),
    TRANSPORT("Transport", "🚕"),
    SHOPPING("Shopping", "🛍️"),
    BILLS("Bills", "🧾"),
    HEALTH("Health", "💊"),
    FUN("Fun", "🎬"),
    OTHER("Other", "📦");

    companion object {
        fun fromName(name: String?): Category = entries.firstOrNull { it.name == name } ?: OTHER
    }
}

data class Expense(
    val id: Long = 0L,
    val amountMinor: Long,
    val category: Category,
    val note: String = "",
    val dateEpochDay: Long,
    val createdAt: Long = System.currentTimeMillis(),
)
