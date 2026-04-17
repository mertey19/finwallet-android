package com.finwallet.tracker.domain.model

import java.time.LocalDate

data class Expense(
    val id: Long = 0L,
    val amountMinor: Long,
    val currencyCode: String,
    val categoryId: Long,
    val categoryName: String,
    val note: String?,
    val merchant: String?,
    val date: LocalDate,
    val paymentType: PaymentType,
    val ocrRawText: String?,
    val createdAt: Long,
)
