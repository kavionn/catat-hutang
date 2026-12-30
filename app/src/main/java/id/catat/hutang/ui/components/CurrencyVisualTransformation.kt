package id.catat.hutang.ui.components

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import id.catat.hutang.data.preferences.CurrencyOption

class CurrencyVisualTransformation(
    private val groupingSeparator: Char
) : VisualTransformation {

    constructor(currency: CurrencyOption) : this(
        if (currency.usesDotSeparator) '.' else ','
    )

    override fun filter(text: AnnotatedString): TransformedText {
        val raw = text.text
        if (raw.isEmpty()) {
            return TransformedText(AnnotatedString(""), OffsetMapping.Identity)
        }

        val n = raw.length
        val sb = StringBuilder(n + n / 3)
        val origToTrans = IntArray(n + 1)
        origToTrans[0] = 0

        for (i in 0 until n) {
            if (i > 0 && (n - i) % 3 == 0) {
                sb.append(groupingSeparator)
            }
            sb.append(raw[i])
            origToTrans[i + 1] = sb.length
        }

        val formatted = sb.toString()
        val transToOrig = IntArray(formatted.length + 1)
        var digitCount = 0
        transToOrig[0] = 0
        for (t in formatted.indices) {
            if (formatted[t] != groupingSeparator) {
                digitCount++
            }
            transToOrig[t + 1] = digitCount
        }

        val mapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return origToTrans[offset.coerceIn(0, n)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transToOrig[offset.coerceIn(0, formatted.length)]
            }
        }
        return TransformedText(AnnotatedString(formatted), mapping)
    }

    companion object {
        fun sanitizeDigits(input: String, maxDigits: Int = 12): String {
            val digits = input.filter { it.isDigit() }
            if (digits.isEmpty()) return ""
            return digits.trimStart('0').take(maxDigits)
        }
    }
}
