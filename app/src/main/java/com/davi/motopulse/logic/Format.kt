package com.davi.motopulse.logic

import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.abs

private val idLocale: Locale = Locale("in", "ID")
private val dateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", idLocale)

const val MAX_KM = 9_999_999L
const val MAX_INTERVAL_MONTHS = 600L
const val MAX_COST_RUPIAH = 999_999_999_999L

private val wholeNumber = Regex("""\d+|\d{1,3}(\.\d{3})+|\d{1,3}(,\d{3})+""")

/**
 * Parses a whole number in 0..[max], with optional thousand separators
 * ("12.500"). Decimals such as "12,5" are rejected, never read as 125.
 */
fun parseWholeNumber(text: String, max: Long): Long? {
    val trimmed = text.trim()
    if (!wholeNumber.matches(trimmed)) return null
    return trimmed.filter { it.isDigit() }.toLongOrNull()?.takeIf { it <= max }
}

fun formatKm(km: Int): String = NumberFormat.getIntegerInstance(idLocale).format(km) + " km"

fun formatRupiah(value: Long): String =
    "Rp" + NumberFormat.getIntegerInstance(idLocale).format(value)

fun formatEpochDay(epochDay: Long?): String =
    epochDay?.let { LocalDate.ofEpochDay(it).format(dateFormatter) } ?: "Belum dicatat"

fun remainingKmText(remainingKm: Int?): String = when {
    remainingKm == null -> "—"
    remainingKm < 0 -> "Lewat ${formatKm(abs(remainingKm))}"
    remainingKm == 0 -> "Jatuh tempo sekarang"
    else -> "Sisa ${formatKm(remainingKm)}"
}

fun remainingDaysText(remainingDays: Long?): String = when {
    remainingDays == null -> "—"
    remainingDays < 0 -> "Lewat ${abs(remainingDays)} hari"
    remainingDays == 0L -> "Hari ini"
    remainingDays < 30 -> "Sisa $remainingDays hari"
    else -> {
        val months = remainingDays / 30
        val days = remainingDays % 30
        if (days == 0L) "Sisa $months bulan" else "Sisa $months bln $days hari"
    }
}

fun intervalText(intervalKm: Int?, intervalMonths: Int?): String {
    val parts = mutableListOf<String>()
    intervalKm?.let { parts += formatKm(it) }
    intervalMonths?.let { parts += "$it bulan" }
    return if (parts.isEmpty()) "Tanpa interval" else parts.joinToString(" / ")
}
