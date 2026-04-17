package com.finwallet.tracker.domain.model

import java.time.LocalDate

data class PeriodSummary(
    val periodStart: LocalDate,
    val periodEnd: LocalDate,
    val totalMinor: Long,
    val currencyCode: String,
    val transactionCount: Int,
)
