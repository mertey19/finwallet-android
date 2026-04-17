package com.finwallet.tracker.domain.validation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class ExpenseValidatorTest {

    @Test
    fun `valid amount category and date passes`() {
        val r = ExpenseValidator.validate(
            amountMinor = 1000L,
            categoryId = 2L,
            date = LocalDate.now(),
            merchant = null,
            requireMerchant = false,
        )
        assertTrue(r.isValid)
    }

    @Test
    fun `missing amount fails`() {
        val r = ExpenseValidator.validate(
            amountMinor = null,
            categoryId = 2L,
            date = LocalDate.now(),
            merchant = null,
            requireMerchant = false,
        )
        assertFalse(r.isValid)
        assertEquals("Enter an amount", r.amountError)
    }

    @Test
    fun `merchant required when flagged`() {
        val r = ExpenseValidator.validate(
            amountMinor = 500L,
            categoryId = 1L,
            date = LocalDate.now(),
            merchant = " ",
            requireMerchant = true,
        )
        assertFalse(r.isValid)
        assertEquals("Merchant is required", r.merchantError)
    }
}
