package com.debas.spendly.util

import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

fun monthKey(month: YearMonth): Int = month.year * 12 + (month.monthValue - 1)

fun monthFromKey(key: Int): YearMonth = YearMonth.of(key / 12, key % 12 + 1)

fun formatMonth(month: YearMonth): String =
    month.format(DateTimeFormatter.ofPattern("MMMM yyyy"))

fun formatFullDate(date: LocalDate): String =
    date.format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy"))

fun formatDayHeader(date: LocalDate, today: LocalDate = LocalDate.now()): String = when (date) {
    today -> "Today"
    today.minusDays(1) -> "Yesterday"
    else -> date.format(DateTimeFormatter.ofPattern("EEE, d MMM"))
}

fun toPickerMillis(date: LocalDate): Long =
    date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()

fun fromPickerMillis(millis: Long): LocalDate =
    Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
