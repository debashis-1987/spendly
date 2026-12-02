package com.debas.spendly.util

import java.math.BigDecimal
import java.math.RoundingMode
import java.text.NumberFormat
import java.util.Locale

object Money {

    fun parseToMinorOrNull(input: String): Long? {
        val cleaned = input.trim().replace(",", "")
        if (cleaned.isEmpty()) return null
        if (!cleaned.matches(Regex("""\d+(\.\d+)?"""))) return null
        return try {
            val value = BigDecimal(cleaned)
            if (value.scale() > 2) return null
            value.setScale(2, RoundingMode.UNNECESSARY)
                .movePointRight(2)
                .longValueExact()
        } catch (_: ArithmeticException) {
            null
        } catch (_: NumberFormatException) {
            null
        }
    }

    fun format(amountMinor: Long, currencySymbol: String): String {
        val number = BigDecimal.valueOf(amountMinor, 2)
        val format = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 2
            maximumFractionDigits = 2
        }
        return currencySymbol + format.format(number)
    }

    fun compact(amountMinor: Long, currencySymbol: String): String {
        val number = BigDecimal.valueOf(amountMinor, 2)
        val format = NumberFormat.getNumberInstance(Locale.getDefault()).apply {
            minimumFractionDigits = 0
            maximumFractionDigits = 0
        }
        return currencySymbol + format.format(number)
    }

    fun plain(amountMinor: Long): String =
        BigDecimal.valueOf(amountMinor, 2).stripTrailingZeros().toPlainString()
}
