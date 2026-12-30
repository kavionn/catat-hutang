package id.catat.hutang

import androidx.compose.ui.text.AnnotatedString
import id.catat.hutang.data.preferences.CurrencyOption
import id.catat.hutang.ui.components.CurrencyVisualTransformation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CurrencyVisualTransformationTest {

    @Test
    fun typing150To1500_keepsCursorAtEndOfFormattedText() {
        val vt = CurrencyVisualTransformation(CurrencyOption.IDR)

        val step150 = vt.filter(AnnotatedString("150"))
        assertEquals("150", step150.text.text)
        assertEquals(3, step150.offsetMapping.originalToTransformed(3))

        val step1500 = vt.filter(AnnotatedString("1500"))
        assertEquals("1.500", step1500.text.text)
        assertEquals(5, step1500.offsetMapping.originalToTransformed(4))
        assertEquals(4, step1500.offsetMapping.transformedToOriginal(5))
    }

    @Test
    fun continuousBackspace_reducesRawDigitsCleanlyWithoutGettingStuckOnSeparator() {
        val vt = CurrencyVisualTransformation(CurrencyOption.IDR)
        var raw = "150000"
        val displayedSteps = mutableListOf<String>()
        while (raw.isNotEmpty()) {
            val transformed = vt.filter(AnnotatedString(raw))
            displayedSteps += transformed.text.text
            val cursorOrig = transformed.offsetMapping.transformedToOriginal(transformed.text.length)
            raw = raw.removeRange(cursorOrig - 1, cursorOrig)
        }
        assertEquals(listOf("150.000", "15.000", "1.500", "150", "15", "1"), displayedSteps)
        assertEquals("", raw)
    }

    @Test
    fun offsetMapping_staysWithinBoundsForAllInputLengths() {
        val vt = CurrencyVisualTransformation(CurrencyOption.IDR)
        val samples = listOf("", "1", "12", "123", "1234", "12345", "123456", "1234567", "1000000000")
        samples.forEach { sample ->
            val result = vt.filter(AnnotatedString(sample))
            val outLen = result.text.length
            for (i in 0..sample.length) {
                val mapped = result.offsetMapping.originalToTransformed(i)
                assertTrue("origToTrans out of bounds for '$sample' at $i -> $mapped", mapped in 0..outLen)
            }
            for (t in 0..outLen) {
                val mapped = result.offsetMapping.transformedToOriginal(t)
                assertTrue("transToOrig out of bounds for '$sample' at $t -> $mapped", mapped in 0..sample.length)
            }
        }
    }

    @Test
    fun sanitizeDigits_stripsLeadingZerosNonDigitsAndCapsLength() {
        assertEquals("", CurrencyVisualTransformation.sanitizeDigits("000"))
        assertEquals("1500", CurrencyVisualTransformation.sanitizeDigits("01.500"))
        assertEquals("123456789012", CurrencyVisualTransformation.sanitizeDigits("123456789012345", maxDigits = 12))
    }
}
