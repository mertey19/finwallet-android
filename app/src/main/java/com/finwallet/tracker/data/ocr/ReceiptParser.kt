package com.finwallet.tracker.data.ocr

import com.finwallet.tracker.domain.model.ParsedReceipt
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.regex.Pattern

/**
 * Heuristic receipt parser. Isolated for unit testing and future ML/rule upgrades.
 */
class ReceiptParser(
    private val locale: Locale = Locale.getDefault(),
) {

    private val currencySymbols = listOf("$", "€", "£", "₺", "¥", "₹")

    private val totalPatterns: List<Pattern> = listOf(
        Pattern.compile(
            "(?i)(total|amount\\s*due|balance\\s*due|grand\\s*total|to\\s*pay)\\s*[:=]?\\s*[$€£₺¥₹]?\\s*([\\d]+[.,]?\\d{0,2})",
        ),
        Pattern.compile("(?m)(^|\\s)[$€£₺¥₹]?\\s*([\\d]+[.,]\\d{2})\\s*$"),
    )

    private val taxPatterns: List<Pattern> = listOf(
        Pattern.compile("(?i)(tax|vat|gst|sales\\s*tax)\\s*[:=]?\\s*[$€£₺¥₹]?\\s*([\\d]+[.,]?\\d{0,2})"),
    )

    fun parse(rawText: String, preferUsDate: Boolean): ParsedReceipt {
        val lines = rawText.lines()
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        val normalized = lines.joinToString("\n")
        val notes = mutableListOf<String>()

        val totalMinor = extractAmount(normalized, totalPatterns, lines)
            ?: extractLargestCurrencyAmount(normalized)?.also {
                notes.add("Total inferred from largest currency-like amount")
            }

        val taxMinor = extractAmount(normalized, taxPatterns, lines)

        val date = extractDate(normalized, preferUsDate)?.also {
            notes.add("Date parsed from receipt text")
        }

        val merchant = inferMerchant(lines)?.also {
            notes.add("Merchant inferred from header lines")
        }

        if (totalMinor == null) {
            notes.add("Could not confidently find a total — please verify amount")
        }

        return ParsedReceipt(
            merchant = merchant,
            totalMinor = totalMinor,
            taxMinor = taxMinor,
            date = date,
            confidenceNotes = notes.distinct(),
            rawText = rawText,
        )
    }

    private fun extractAmount(
        block: String,
        patterns: List<Pattern>,
        lines: List<String>,
    ): Long? {
        for (p in patterns) {
            val m = p.matcher(block)
            var best: Long? = null
            while (m.find()) {
                val raw = if (m.groupCount() >= 2) m.group(2) else m.group(1)
                if (raw == null) continue
                parseMoneyToMinor(raw)?.let { candidate ->
                    best = maxOf(best ?: Long.MIN_VALUE, candidate)
                }
            }
            if (best != null && best != Long.MIN_VALUE) return best
        }
        for (line in lines.asReversed()) {
            parseMoneyToMinor(line)?.let { return it }
        }
        return null
    }

    private fun extractLargestCurrencyAmount(text: String): Long? {
        val p = Pattern.compile("[$€£₺¥₹]?\\s*([\\d]+[.,]\\d{2})")
        val m = p.matcher(text)
        var best: Long? = null
        while (m.find()) {
            parseMoneyToMinor(m.group(1))?.let { v ->
                best = if (best == null) v else maxOf(best!!, v)
            }
        }
        return best
    }

    fun parseMoneyToMinor(raw: String): Long? {
        var cleaned = raw.trim()
        for (sym in currencySymbols) {
            cleaned = cleaned.replace(sym, "")
        }
        cleaned = cleaned.replace("\\s+".toRegex(), "")
        if (cleaned.isEmpty()) return null
        val normalized = when {
            cleaned.contains(',') && cleaned.contains('.') -> {
                val lastComma = cleaned.lastIndexOf(',')
                val lastDot = cleaned.lastIndexOf('.')
                if (lastComma > lastDot) {
                    cleaned.replace(".", "").replace(",", ".")
                } else {
                    cleaned.replace(",", "")
                }
            }
            cleaned.contains(',') && !cleaned.contains('.') -> {
                val parts = cleaned.split(',')
                if (parts.size == 2 && parts[1].length == 2) {
                    "${parts[0]}.${parts[1]}"
                } else {
                    cleaned.replace(",", "")
                }
            }
            else -> cleaned.replace(",", "")
        }
        return try {
            val value = normalized.toDouble()
            if (value <= 0 || value.isNaN() || value.isInfinite()) return null
            (value * 100).toLong()
        } catch (_: NumberFormatException) {
            null
        }
    }

    private fun extractDate(text: String, preferUs: Boolean): LocalDate? {
        Regex("\\b(\\d{4}-\\d{2}-\\d{2})\\b").find(text)?.let { m ->
            try {
                return LocalDate.parse(m.groupValues[1], DateTimeFormatter.ISO_LOCAL_DATE)
            } catch (_: DateTimeParseException) { }
        }

        Regex("\\b(\\d{1,2})[./-](\\d{1,2})[./-](\\d{2,4})\\b").find(text)?.let { m ->
            val a = m.groupValues[1].toInt()
            val b = m.groupValues[2].toInt()
            val y = m.groupValues[3].toInt().let { if (it < 100) 2000 + it else it }
            return try {
                val (day, month) = if (preferUs) b to a else a to b
                LocalDate.of(y, month, day)
            } catch (_: Exception) {
                null
            }
        }

        Regex(
            "\\b(\\d{1,2})\\s+(Jan|Feb|Mar|Apr|May|Jun|Jul|Aug|Sep|Oct|Nov|Dec)[a-z]*\\s+(\\d{4})\\b",
            RegexOption.IGNORE_CASE,
        ).find(text)?.let { m ->
            return try {
                val day = m.groupValues[1].toInt()
                val mon = m.groupValues[2].replaceFirstChar { it.uppercase() }.take(3)
                val year = m.groupValues[3].toInt()
                val formatter = DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH)
                LocalDate.parse("$day $mon $year", formatter)
            } catch (_: Exception) {
                null
            }
        }

        return null
    }

    private fun inferMerchant(lines: List<String>): String? {
        val skip = setOf("receipt", "invoice", "tax", "total", "thank", "cashier")
        val candidate = lines
            .asSequence()
            .take(4)
            .map { it.trim() }
            .firstOrNull { line ->
                line.length in 3..48 &&
                    skip.none { line.contains(it, ignoreCase = true) } &&
                    line.any { it.isLetter() }
            }
        return candidate?.take(64)
    }
}
