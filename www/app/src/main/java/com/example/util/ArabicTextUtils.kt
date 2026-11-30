package com.example.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import com.example.ui.theme.TajweedPalette

object ArabicTextUtils {

    private val arabicDigits = charArrayOf('٠', '١', '٢', '٣', '٤', '٥', '٦', '٧', '٨', '٩')

    fun toArabicDigits(number: Int): String {
        if (number == 0) return "٠"
        val str = number.toString()
        return buildString(str.length) {
            for (ch in str) {
                if (ch in '0'..'9') {
                    append(arabicDigits[ch - '0'])
                } else {
                    append(ch)
                }
            }
        }
    }

    /**
     * Strips Arabic diacritics, Uthmani pause signs, tatweel, and normalizes letters
     * so users can search Quranic verses using standard Arabic keyboard input.
     */
    fun normalizeArabic(input: String): String {
        if (input.isEmpty()) return ""
        val sb = StringBuilder(input.length)
        for (ch in input) {
            val code = ch.code
            // Skip standard Arabic diacritics (064B..065F, 0670, 06D6..06ED) and Tatweel (0640)
            val isDiacritic = (code in 0x064B..0x065F) ||
                (code == 0x0670) ||
                (code in 0x06D6..0x06ED) ||
                (code == 0x0640)
            if (isDiacritic) continue

            val normalized = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ى' -> 'ي'
                'ة' -> 'ه'
                'ؤ' -> 'و'
                'ئ' -> 'ي'
                else -> ch
            }
            sb.append(normalized)
        }
        return sb.toString().trim()
    }

    /**
     * Strips AlQuran Cloud Tajweed bracket markup `[code:id[text]` -> `text` cleanly.
     */
    fun stripTajweedTags(tajweedText: String): String {
        if (!tajweedText.contains('[')) return tajweedText
        val sb = StringBuilder(tajweedText.length)
        var i = 0
        while (i < tajweedText.length) {
            val ch = tajweedText[i]
            if (ch == '[') {
                // Skip until the inner '[' of `[tag[:id][`
                val innerBracket = tajweedText.indexOf('[', i + 1)
                if (innerBracket != -1 && innerBracket - i <= 12) {
                    i = innerBracket + 1
                    continue
                }
            } else if (ch == ']') {
                i++
                continue
            }
            sb.append(ch)
            i++
        }
        return sb.toString()
    }

    /**
     * Parses AlQuran Cloud `quran-tajweed` text into a colorized AnnotatedString
     * using a stack-based parser so nested tags never leak bracket artifacts.
     *
     * Color mapping:
     * - Madda (n, p, m, o) -> Red
     * - Ghunnah / Ikhfa / Iqlab / Nasal (g, i, u, f, c, w, a) -> Green
     * - Qalqalah (q, d) -> Blue
     * - Idgham bila ghunnah / Silent / Hamzat Wasl / Lam Shamsiyyah (G, h, s, l) -> Gray
     */
    fun appendTajweedText(
        builder: AnnotatedString.Builder,
        tajweedText: String,
        palette: TajweedPalette
    ) {
        if (!tajweedText.contains('[')) {
            builder.append(tajweedText)
            return
        }

        val colorStack = ArrayDeque<Color?>()
        var i = 0
        while (i < tajweedText.length) {
            val ch = tajweedText[i]
            if (ch == '[') {
                val innerBracket = tajweedText.indexOf('[', i + 1)
                if (innerBracket != -1 && innerBracket - i <= 12) {
                    val header = tajweedText.substring(i + 1, innerBracket)
                    val code = header.substringBefore(':').trim()
                    val ruleColor = colorForTajweedCode(code, palette)
                    colorStack.addLast(ruleColor)
                    i = innerBracket + 1
                    continue
                }
            } else if (ch == ']') {
                if (colorStack.isNotEmpty()) {
                    colorStack.removeLast()
                }
                i++
                continue
            }

            val activeColor = colorStack.lastOrNull()
            if (activeColor != null) {
                builder.withStyle(SpanStyle(color = activeColor)) {
                    append(ch)
                }
            } else {
                builder.append(ch)
            }
            i++
        }
    }

    private fun colorForTajweedCode(code: String, palette: TajweedPalette): Color? {
        return when (code) {
            // المدود (الأحمر)
            "n", "p", "m", "o" -> palette.maddaRed
            // الغنة والإخفاء والإقلاب (الأخضر)
            "g", "i", "u", "f", "c", "w", "a" -> palette.ghunnahGreen
            // القلقلة (الأزرق)
            "q", "d" -> palette.qalqalahBlue
            // الإدغام بلا غنة والصامت وهمزة الوصل واللام الشمسية (الرمادي)
            "G", "h", "s", "l" -> palette.idghamGray
            else -> null
        }
    }

    fun formatAyahEndMarker(ayahNumber: Int): String {
        return "\u00A0\u06DD${toArabicDigits(ayahNumber)}\u0020"
    }

    /**
     * Splits an AlQuran Cloud `quran-tajweed` bracketed string into word-aligned slices,
     * safely closing and reopening active Tajweed rule brackets across whitespace boundaries.
     */
    fun splitTajweedIntoWords(tajweedText: String): List<String> {
        if (tajweedText.isBlank()) return emptyList()
        val words = mutableListOf<String>()
        val current = StringBuilder()
        val openHeaders = ArrayDeque<String>()
        var i = 0
        while (i < tajweedText.length) {
            val ch = tajweedText[i]
            if (ch == '[') {
                val inner = tajweedText.indexOf('[', i + 1)
                if (inner != -1 && inner - i <= 12) {
                    val header = tajweedText.substring(i, inner + 1)
                    openHeaders.addLast(header)
                    current.append(header)
                    i = inner + 1
                    continue
                }
            } else if (ch == ']') {
                if (openHeaders.isNotEmpty()) openHeaders.removeLast()
                current.append(ch)
                i++
                continue
            }
            if (ch.isWhitespace()) {
                val slice = current.toString()
                if (stripTajweedTags(slice).trim().isNotEmpty()) {
                    val suffix = "]".repeat(openHeaders.size)
                    words.add(slice + suffix)
                }
                current.clear()
                openHeaders.forEach { current.append(it) }
                while (i < tajweedText.length && tajweedText[i].isWhitespace()) i++
                continue
            }
            current.append(ch)
            i++
        }
        val tail = current.toString()
        if (stripTajweedTags(tail).trim().isNotEmpty()) {
            words.add(tail + "]".repeat(openHeaders.size))
        }
        return words
    }
}
