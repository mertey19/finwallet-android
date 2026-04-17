package com.finwallet.tracker.ui.util

import java.text.NumberFormat
import java.util.Currency
import java.util.Locale

object MoneyFormat {

    fun formatMinor(minor: Long, currencyCode: String, locale: Locale = Locale.getDefault()): String {
        val major = minor / 100.0
        val fmt = NumberFormat.getCurrencyInstance(locale)
        try {
            fmt.currency = Currency.getInstance(currencyCode)
        } catch (_: Exception) {
            fmt.currency = Currency.getInstance("USD")
        }
        return fmt.format(major)
    }

    fun parseUserInputToMinor(input: String): Long? {
        val cleaned = input.trim().replace(",", ".")
        if (cleaned.isEmpty()) return null
        return try {
            val value = cleaned.toDouble()
            if (value <= 0) return null
            (value * 100).toLong()
        } catch (_: NumberFormatException) {
            null
        }
    }
}
