package com.finwallet.tracker.data.ocr

import com.finwallet.tracker.domain.model.ParsedReceipt
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

/**
 * One-shot handoff from scan flow to manual entry. In-memory only by design
 * (survives navigation, not process death).
 */
@Singleton
class OcrDraftStore @Inject constructor() {

    data class Draft(
        val amountMinor: Long?,
        val merchant: String?,
        val date: LocalDate?,
        val taxMinor: Long?,
        val ocrRaw: String,
    )

    @Volatile
    private var pending: Draft? = null

    fun publish(parsed: ParsedReceipt) {
        pending = Draft(
            amountMinor = parsed.totalMinor,
            merchant = parsed.merchant,
            date = parsed.date,
            taxMinor = parsed.taxMinor,
            ocrRaw = parsed.rawText,
        )
    }

    fun consume(): Draft? {
        val v = pending
        pending = null
        return v
    }
}
