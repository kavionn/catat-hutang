package id.catat.hutang

import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.util.FormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.util.Calendar
import java.util.Locale

class FormatUtilsTest {

    @Test
    fun formatMoney_idrUsesDotGrouping() {
        assertEquals("Rp0", FormatUtils.formatMoney(0L, CurrencyOption.IDR))
        assertEquals("Rp275.000", FormatUtils.formatMoney(275_000L, CurrencyOption.IDR))
        assertEquals("-Rp1.250.000", FormatUtils.formatMoney(-1_250_000L, CurrencyOption.IDR))
    }

    @Test
    fun formatMoney_usdUsesCommaGrouping() {
        assertEquals("$1,500", FormatUtils.formatMoney(1_500L, CurrencyOption.USD))
    }

    @Test
    fun formatAndParseNumberInput_handlesLeadingZerosAndSeparators() {
        assertEquals("", FormatUtils.formatNumberInput("000", CurrencyOption.IDR))
        assertEquals("200.000", FormatUtils.formatNumberInput("200000", CurrencyOption.IDR))
        assertEquals(200_000L, FormatUtils.parseAmount("Rp200.000"))
        assertNull(FormatUtils.parseAmount("abc"))
    }

    @Test
    fun greetingForHour_coversAllDayParts() {
        assertEquals("Halo, Selamat Pagi", FormatUtils.greetingForHour(7))
        assertEquals("Halo, Selamat Siang", FormatUtils.greetingForHour(12))
        assertEquals("Halo, Selamat Sore", FormatUtils.greetingForHour(16))
        assertEquals("Halo, Selamat Malam", FormatUtils.greetingForHour(21))
    }

    @Test
    fun generateReadableCode_formatsSequenceCleanly() {
        val code = FormatUtils.generateReadableCode("P", 7, 1_766_800_000_000L)
        assertEquals(true, code.startsWith("P-"))
        assertEquals(true, code.endsWith("-007"))
    }

    @Test
    fun personKeyAndInitials_normalizeWhitespaceAndCasing() {
        assertEquals("raka pratama", FormatUtils.personKey("  Raka   Pratama "))
        assertEquals("RP", FormatUtils.initialsForName("Raka Pratama"))
        assertEquals("BU", FormatUtils.initialsForName("Budi"))
        assertEquals("AS", FormatUtils.initialsForName("Adi Nugroho Santoso"))
        assertEquals("?", FormatUtils.initialsForName("   "))
    }

    @Test
    fun formatDate_adaptsPatternPerLocale() {
        val sampleMillis = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 30, 12, 0, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val zh = FormatUtils.formatDate(sampleMillis, Locale.SIMPLIFIED_CHINESE)
        val de = FormatUtils.formatDate(sampleMillis, Locale.GERMANY)
        val pt = FormatUtils.formatDate(sampleMillis, Locale("pt", "BR"))
        val fr = FormatUtils.formatDate(sampleMillis, Locale.FRANCE)
        val ms = FormatUtils.formatDate(sampleMillis, Locale("ms", "MY"))

        assertEquals("2026年12月30日", zh)
        assertEquals("2026年12月30日", FormatUtils.formatShortDate(sampleMillis, Locale.SIMPLIFIED_CHINESE))
        assertTrue(de.startsWith("30. "))
        assertTrue(pt.contains(" de "))
        assertTrue(fr.contains("2026"))
        assertTrue(ms.contains("2026"))
    }
}
