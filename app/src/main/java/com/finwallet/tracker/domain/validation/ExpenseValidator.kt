package com.finwallet.tracker.domain.validation

import java.time.LocalDate

object ExpenseValidator {

    data class ValidationResult(
        val amountError: String? = null,
        val categoryError: String? = null,
        val dateError: String? = null,
        val merchantError: String? = null,
    ) {
        val isValid: Boolean
            get() = amountError == null && categoryError == null && dateError == null && merchantError == null
    }

    fun validate(
        amountMinor: Long?,
        categoryId: Long?,
        date: LocalDate?,
        merchant: String?,
        requireMerchant: Boolean,
    ): ValidationResult {
        val amountError = when {
            amountMinor == null -> "Enter an amount"
            amountMinor <= 0L -> "Amount must be greater than zero"
            amountMinor > 999_999_999_99L -> "Amount is too large"
            else -> null
        }
        val categoryError = if (categoryId == null || categoryId <= 0L) {
            "Pick a category"
        } else {
            null
        }
        val dateError = if (date == null) "Pick a date" else null
        val merchantError = if (requireMerchant && merchant.isNullOrBlank()) {
            "Merchant is required"
        } else {
            null
        }
        return ValidationResult(amountError, categoryError, dateError, merchantError)
    }

}
