package com.example.budgetwise.util

import com.google.firebase.Timestamp
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Currency
import java.util.Locale

object CurrencyFormatter {
    fun format(amount: Double, currencyCode: String = "GBP"): String {
        val fmt = NumberFormat.getCurrencyInstance(Locale.UK).apply {
            currency = Currency.getInstance(currencyCode)
        }
        return fmt.format(amount)
    }
}

object DateFormatter {
    private val medium: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.MEDIUM)
    private val full: DateTimeFormatter = DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL)

    fun shortDate(ts: Timestamp): String = ts.toLocalDate().format(medium)
    fun fullDate(ts: Timestamp): String = ts.toLocalDate().format(full)

    fun Timestamp.toLocalDate(): LocalDate =
        Instant.ofEpochSecond(seconds, nanoseconds.toLong())
            .atZone(ZoneId.systemDefault())
            .toLocalDate()
}
