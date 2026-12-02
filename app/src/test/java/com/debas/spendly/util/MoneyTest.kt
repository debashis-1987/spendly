package com.debas.spendly.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MoneyTest {

    @Test
    fun parsesWholeAndDecimalAmounts() {
        assertEquals(1234L, Money.parseToMinorOrNull("12.34"))
        assertEquals(50L, Money.parseToMinorOrNull("0.5"))
        assertEquals(100L, Money.parseToMinorOrNull("1"))
        assertEquals(123450L, Money.parseToMinorOrNull("1,234.50"))
    }

    @Test
    fun rejectsInvalidAmounts() {
        assertNull(Money.parseToMinorOrNull(""))
        assertNull(Money.parseToMinorOrNull("   "))
        assertNull(Money.parseToMinorOrNull("abc"))
        assertNull(Money.parseToMinorOrNull("-5"))
        assertNull(Money.parseToMinorOrNull("1.234"))
        assertNull(Money.parseToMinorOrNull("."))
        assertNull(Money.parseToMinorOrNull("1."))
    }

    @Test
    fun formatsForEditing() {
        assertEquals("12.5", Money.plain(1250))
        assertEquals("12", Money.plain(1200))
        assertEquals("0.05", Money.plain(5))
        assertEquals("0", Money.plain(0))
    }
}
