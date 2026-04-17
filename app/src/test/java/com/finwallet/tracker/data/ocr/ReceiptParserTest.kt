package com.finwallet.tracker.data.ocr

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.util.Locale

class ReceiptParserTest {

    private val parser = ReceiptParser(Locale.US)

    @Test
    fun `parses total line`() {
        val text = """
            COFFEE SHOP
            Subtotal 3.50
            Tax 0.30
            TOTAL $4.25
        """.trimIndent()
        val parsed = parser.parse(text, preferUsDate = false)
        assertEquals(425L, parsed.totalMinor)
    }

    @Test
    fun `parses ISO date`() {
        val text = "Invoice 2024-06-01 Total $12.00"
        val parsed = parser.parse(text, preferUsDate = false)
        assertNotNull(parsed.date)
    }

    @Test
    fun `money parser handles comma decimals`() {
        assertEquals(12345L, parser.parseMoneyToMinor("123.45"))
        assertEquals(999L, parser.parseMoneyToMinor("9,99"))
    }
}
