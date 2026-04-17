package com.finwallet.tracker.domain.model

import java.time.LocalDate

data class ParsedReceipt(
    val merchant: String?,
    val totalMinor: Long?,
    val taxMinor: Long?,
    val date: LocalDate?,
    val confidenceNotes: List<String>,
    val rawText: String,
)
