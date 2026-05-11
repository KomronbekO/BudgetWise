package com.example.budgetwise.util

import com.google.firebase.Timestamp
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Date

data class ParsedReceipt(val amount: Double?, val date: Timestamp?)

/**
 * Pure-function parser over raw OCR text. Pulls a likely total and date
 * out of a receipt. Returns null fields when no good candidate is found.
 */
object ReceiptParser {

    private val moneyRegex = Regex("""(?:£|GBP|USD|\$|€)?\s*(\d{1,5}[.,]\d{2})""")
    private val totalKeyword = Regex("""(?i)\b(total|amount\s*due|grand\s*total|to\s*pay|balance)\b""")
    private val datePatterns = listOf(
        Regex("""\b(\d{2})[/\-.](\d{2})[/\-.](\d{4})\b""") to "dd/MM/yyyy",
        Regex("""\b(\d{4})-(\d{2})-(\d{2})\b""") to "yyyy/MM/dd",
        Regex("""\b(\d{1,2})\s+([A-Za-z]{3,9})\s+(\d{4})\b""") to "d MMM yyyy"
    )

    fun parse(rawText: String): ParsedReceipt {
        val lines = rawText.lines()
        return ParsedReceipt(extractAmount(lines), extractDate(rawText))
    }

    private fun extractAmount(lines: List<String>): Double? {
        val keywordLine = lines.firstOrNull { totalKeyword.containsMatchIn(it) }
        if (keywordLine != null) {
            moneyRegex.find(keywordLine)?.groupValues?.get(1)?.let { return parseMoney(it) }
        }
        return lines.flatMap { line -> moneyRegex.findAll(line).map { it.groupValues[1] } }
            .mapNotNull(::parseMoney)
            .maxOrNull()
    }

    private fun parseMoney(raw: String): Double? = raw.replace(',', '.').toDoubleOrNull()

    private fun extractDate(text: String): Timestamp? {
        for ((regex, pattern) in datePatterns) {
            val match = regex.find(text) ?: continue
            val candidate = match.value
            runCatching {
                val normalised = candidate.replace('-', '/').replace('.', '/')
                val date = LocalDate.parse(normalised, DateTimeFormatter.ofPattern(pattern))
                val instant = date.atStartOfDay(ZoneId.systemDefault()).toInstant()
                return Timestamp(Date.from(instant))
            }
        }
        return null
    }
}
