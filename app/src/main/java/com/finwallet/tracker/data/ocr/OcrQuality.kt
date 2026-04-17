package com.finwallet.tracker.data.ocr

enum class OcrQuality {
    GOOD,
    LOW_TEXT,
    FEW_LINES,
}

fun assessOcrQuality(fullText: String, lineCount: Int): OcrQuality {
    val trimmed = fullText.trim()
    if (trimmed.length < 12) return OcrQuality.LOW_TEXT
    if (lineCount < 3) return OcrQuality.FEW_LINES
    return OcrQuality.GOOD
}
