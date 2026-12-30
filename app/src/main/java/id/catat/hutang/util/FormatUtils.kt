package id.catat.hutang.util

import id.catat.hutang.data.preferences.CurrencyOption
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FormatUtils {

    private val localeId = Locale("in", "ID")

    fun formatMoney(amount: Long, currency: CurrencyOption = CurrencyOption.IDR): String {
        val isNegative = amount < 0L
        val absAmount = kotlin.math.abs(amount)
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = if (currency.usesDotSeparator) '.' else ','
        }
        val formatted = DecimalFormat("#,###", symbols).format(absAmount)
        val prefix = if (isNegative) "-${currency.symbol}" else currency.symbol
        return "$prefix$formatted"
    }

    fun formatNumberInput(digitsOnly: String, currency: CurrencyOption = CurrencyOption.IDR): String {
        val clean = digitsOnly.filter { it.isDigit() }.trimStart('0')
        if (clean.isEmpty()) return ""
        val value = clean.toLongOrNull() ?: return ""
        val symbols = DecimalFormatSymbols(Locale.US).apply {
            groupingSeparator = if (currency.usesDotSeparator) '.' else ','
        }
        return DecimalFormat("#,###", symbols).format(value)
    }

    fun parseAmount(input: String): Long? {
        val digits = input.filter { it.isDigit() }
        if (digits.isEmpty()) return null
        return digits.toLongOrNull()
    }

    fun formatDate(millis: Long, locale: Locale = localeId): String {
        val pattern = when (locale.language.lowercase(Locale.ROOT)) {
            "zh" -> "yyyy年M月d日"
            "de" -> "d. MMMM yyyy"
            "pt" -> "d 'de' MMMM 'de' yyyy"
            else -> "d MMMM yyyy"
        }
        val formatter = SimpleDateFormat(pattern, locale)
        return formatter.format(Date(millis))
    }

    fun formatShortDate(millis: Long, locale: Locale = localeId): String {
        val pattern = when (locale.language.lowercase(Locale.ROOT)) {
            "zh" -> "yyyy年M月d日"
            "de" -> "d. MMM yyyy"
            else -> "d MMM yyyy"
        }
        val formatter = SimpleDateFormat(pattern, locale)
        return formatter.format(Date(millis))
    }

    fun formatDateId(millis: Long): String = formatDate(millis, localeId)

    fun formatShortDateId(millis: Long): String = formatShortDate(millis, localeId)

    fun formatTime(hour: Int, minute: Int): String {
        return "%02d:%02d".format(Locale.US, hour, minute)
    }

    fun greetingForHour(hourOfDay: Int): String = when (hourOfDay) {
        in 4..10 -> "Halo, Selamat Pagi"
        in 11..14 -> "Halo, Selamat Siang"
        in 15..17 -> "Halo, Selamat Sore"
        else -> "Halo, Selamat Malam"
    }

    fun startOfDayMillis(millis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = millis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun generateReadableCode(prefix: String, sequenceNumber: Int, millis: Long = System.currentTimeMillis()): String {
        val datePart = SimpleDateFormat("yyMMdd", Locale.US).format(Date(millis))
        return "$prefix-$datePart-${"%03d".format(Locale.US, sequenceNumber)}"
    }

    fun personKey(name: String): String =
        name.trim().replace(Regex("\\s+"), " ").lowercase(Locale.ROOT)

    fun initialsForName(name: String): String {
        val parts = name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        return when {
            parts.isEmpty() -> "?"
            parts.size == 1 -> parts[0].take(2).uppercase(Locale.ROOT)
            else -> "${parts.first().first()}${parts.last().first()}".uppercase(Locale.ROOT)
        }
    }
}
