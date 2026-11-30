package com.example.tasmee

import com.example.data.model.AyahItem
import com.example.data.model.MushafPageData
import com.example.data.model.TasmeeWordSlot
import com.example.data.model.TasmeeWordStatus
import kotlin.math.min

/**
 * Intelligent Arabic Quranic word & tashkeel matcher for continuous Tasmee' (memorization check).
 */
object TasmeeMatcher {

    private val waqfSymbols = setOf(
        '\u06D6', '\u06D7', '\u06D8', '\u06D9', '\u06DA', '\u06DB', '\u06DC', '\u06DE', '\u06E9'
    )

    private val tashkeelVowels = setOf('\u064E', '\u064F', '\u0650', '\u064B', '\u064C', '\u064D')

    fun buildWordSlotsForPage(ayahs: List<AyahItem>): List<TasmeeWordSlot> {
        val slots = mutableListOf<TasmeeWordSlot>()
        var nextId = 0
        for (ayah in ayahs) {
            val rawTokens = ayah.uthmaniText
                .split(Regex("\\s+"))
                .map { it.trim() }
                .filter { token ->
                    token.isNotEmpty() && token.any { ch -> ch !in waqfSymbols && ch in '\u0621'..'\u06FF' }
                }

            for (token in rawTokens) {
                val cleanDisplay = token.filterNot { it in waqfSymbols }
                slots.add(
                    TasmeeWordSlot(
                        id = nextId++,
                        ayahGlobalNumber = ayah.globalNumber,
                        surahNumber = ayah.surahNumber,
                        ayahNumberInSurah = ayah.numberInSurah,
                        displayUthmaniWord = cleanDisplay,
                        canonicalWord = canonicalForms(cleanDisplay).first(),
                        rawUthmaniWord = cleanDisplay,
                        status = TasmeeWordStatus.HIDDEN
                    )
                )
            }
        }
        return slots
    }

    fun buildWordSlotsForPage(pageData: MushafPageData): List<TasmeeWordSlot> {
        if (pageData.lines.isEmpty()) {
            return buildWordSlotsForPage(pageData.ayahs)
        }
        val slots = mutableListOf<TasmeeWordSlot>()
        var nextId = 0
        for (line in pageData.lines) {
            for (cluster in line.clusters) {
                val raw = cluster.text.trim()
                val hasArabicWord = raw.any { ch -> ch !in waqfSymbols && ch in '\u0621'..'\u06FF' }
                if (!hasArabicWord) continue
                val cleanDisplay = raw.filterNot { it in waqfSymbols || it == '\u00A0' }.trim()
                if (cleanDisplay.isEmpty()) continue
                slots.add(
                    TasmeeWordSlot(
                        id = nextId++,
                        ayahGlobalNumber = cluster.globalNumber,
                        surahNumber = cluster.surahNumber,
                        ayahNumberInSurah = cluster.numberInSurah,
                        displayUthmaniWord = cleanDisplay,
                        canonicalWord = canonicalForms(cleanDisplay).first(),
                        rawUthmaniWord = cleanDisplay,
                        status = TasmeeWordStatus.HIDDEN
                    )
                )
            }
        }
        return if (slots.isNotEmpty()) slots else buildWordSlotsForPage(pageData.ayahs)
    }

    /**
     * Generates canonical Arabic consonant skeletons for Uthmani Quranic words
     * so standard Arabic STT matches Uthmani orthography (dagger alef, waw-alef, etc.).
     */
    fun canonicalForms(word: String): Set<String> {
        val cleaned = word.filterNot { it in waqfSymbols }

        // Variant A: strip all diacritics including dagger alef (\u0670)
        val stripped = normalizeConsonants(cleaned, daggerAsAlef = false)
        // Variant B: replace dagger alef (\u0670) with explicit ا (unless preceded by ى/ي)
        val withAlef = normalizeConsonants(cleaned, daggerAsAlef = true)

        val variants = linkedSetOf(stripped, withAlef)

        // Handle classic Uthmani waw/yaa orthography: صلوة -> صلاه, زكوة -> زكاه, حيوة -> حياه
        val current = variants.toList()
        for (v in current) {
            if (v.contains("و")) {
                variants.add(v.replace("لوه", "لاه"))
                variants.add(v.replace("كوه", "كاه"))
                variants.add(v.replace("يوه", "ياه"))
                variants.add(v.replace("غدوه", "غداه"))
                variants.add(v.replace("نجوه", "نجاه"))
            }
            // Silent trailing Alif / Waw in Uthmani verbs (e.g., اولوا -> اولو, ساروا -> سارو)
            if (v.endsWith("وا") && v.length > 2) {
                variants.add(v.dropLast(1))
            }
            // Handle "الذين" / "الذي" / "هذا" / "هذه" / "هؤلاء" / "ذلك" / "لكن"
            variants.add(v.replace("هؤلا", "هؤلاء"))
            variants.add(v.replace("ذالك", "ذلك"))
            variants.add(v.replace("لاكن", "لكن"))
            // Uthmani "الرحمٰن" -> "الرحمن" / "الرحمان"
            if (v == "الرحمان") variants.add("الرحمن")
            if (v == "الرحمن") variants.add("الرحمان")
            if (v == "مالك") variants.add("ملك")
            if (v == "ملك") variants.add("مالك")
            if (v == "السماوات") variants.add("السموات")
            if (v == "السموات") variants.add("السماوات")
        }

        return variants.filter { it.isNotEmpty() }.toSet()
    }

    private fun normalizeConsonants(input: String, daggerAsAlef: Boolean): String {
        val sb = StringBuilder(input.length)
        var prevBaseChar: Char? = null
        for (ch in input) {
            val code = ch.code
            if (ch == '\u0670') {
                if (daggerAsAlef && prevBaseChar != 'ى' && prevBaseChar != 'ي') {
                    sb.append('ا')
                    prevBaseChar = 'ا'
                }
                continue
            }
            val isDiacritic = (code in 0x064B..0x065F) ||
                (code in 0x06D6..0x06ED) ||
                (code == 0x0640)
            if (isDiacritic) continue

            val mapped = when (ch) {
                'أ', 'إ', 'آ', 'ٱ' -> 'ا'
                'ى' -> 'ي'
                'ة' -> 'ه'
                'ؤ' -> 'و'
                'ئ' -> 'ي'
                else -> ch
            }
            if (mapped in '\u0621'..'\u064A') {
                sb.append(mapped)
                prevBaseChar = mapped
            }
        }
        return sb.toString()
    }

    /**
     * Checks if spoken word has explicit vowel diacritics that conflict with the Quranic word.
     */
    fun hasConflictingTashkeel(expectedRaw: String, spokenRaw: String): Boolean {
        val spokenHasVowels = spokenRaw.any { it in tashkeelVowels }
        if (!spokenHasVowels) return false

        val expectedPairs = extractConsonantVowelPairs(expectedRaw)
        val spokenPairs = extractConsonantVowelPairs(spokenRaw)
        val limit = min(expectedPairs.size, spokenPairs.size)
        for (i in 0 until limit) {
            val expVowel = expectedPairs[i].second
            val spkVowel = spokenPairs[i].second
            if (expVowel != null && spkVowel != null && expVowel != spkVowel) {
                return true
            }
        }
        return false
    }

    private fun extractConsonantVowelPairs(word: String): List<Pair<Char, Char?>> {
        val list = mutableListOf<Pair<Char, Char?>>()
        var currentChar: Char? = null
        var currentVowel: Char? = null
        for (ch in word) {
            if (ch in '\u0621'..'\u064A' || ch == '\u0671') {
                if (currentChar != null) {
                    list.add(currentChar to currentVowel)
                }
                currentChar = ch
                currentVowel = null
            } else if (ch in tashkeelVowels && currentChar != null) {
                currentVowel = ch
            }
        }
        if (currentChar != null) {
            list.add(currentChar to currentVowel)
        }
        return list
    }

    fun wordsMatch(expectedRaw: String, spokenRaw: String): Boolean {
        if (hasConflictingTashkeel(expectedRaw, spokenRaw)) return false
        val expectedSet = canonicalForms(expectedRaw)
        val spokenSet = canonicalForms(spokenRaw)
        return expectedSet.any { it in spokenSet }
    }

    data class MatchStepResult(
        val updatedSlots: List<TasmeeWordSlot>,
        val newCursor: Int,
        val matchedInUtterance: Int,
        val lastMistakeNotice: String?
    )

    /**
     * Evaluates a stream of spoken words from the current STT utterance starting at [cursor],
     * advancing smoothly as words match and marking mistaken/skipped words in red without stopping.
     */
    fun processSpokenUtterance(
        slots: List<TasmeeWordSlot>,
        startCursor: Int,
        alreadyConsumedWordsInUtterance: Int,
        spokenText: String,
        isFinal: Boolean
    ): MatchStepResult {
        if (slots.isEmpty() || startCursor >= slots.size) {
            return MatchStepResult(slots, startCursor, alreadyConsumedWordsInUtterance, null)
        }

        val spokenTokens = spokenText
            .trim()
            .split(Regex("\\s+"))
            .filter { it.isNotEmpty() }

        if (spokenTokens.size <= alreadyConsumedWordsInUtterance) {
            return MatchStepResult(slots, startCursor, alreadyConsumedWordsInUtterance, null)
        }

        val mutableSlots = slots.toMutableList()
        var cursor = startCursor
        var consumed = alreadyConsumedWordsInUtterance
        var mistakeNotice: String? = null

        val lastIndexToProcess = if (isFinal) spokenTokens.lastIndex else spokenTokens.lastIndex - 1

        // Check completed words in this utterance
        var idx = consumed
        while (idx <= lastIndexToProcess && cursor < mutableSlots.size) {
            val spoken = spokenTokens[idx]
            val target = mutableSlots[cursor]

            if (wordsMatch(target.rawUthmaniWord, spoken)) {
                mutableSlots[cursor] = target.copy(
                    status = TasmeeWordStatus.CORRECT,
                    heardMistake = null
                )
                cursor++
                consumed = idx + 1
            } else {
                // Look ahead up to 2 words in case user skipped/misread 1 word or merged a short word
                val lookahead1 = mutableSlots.getOrNull(cursor + 1)
                val lookahead2 = mutableSlots.getOrNull(cursor + 2)

                if (lookahead1 != null && wordsMatch(lookahead1.rawUthmaniWord, spoken)) {
                    // Current word was missed or mispronounced -> highlight red and advance
                    mutableSlots[cursor] = target.copy(
                        status = TasmeeWordStatus.MISTAKE,
                        heardMistake = spoken
                    )
                    mutableSlots[cursor + 1] = lookahead1.copy(
                        status = TasmeeWordStatus.CORRECT,
                        heardMistake = null
                    )
                    mistakeNotice = "المطلوب: «${target.displayUthmaniWord}» (المسموع: $spoken)"
                    cursor += 2
                    consumed = idx + 1
                } else if (lookahead2 != null && wordsMatch(lookahead2.rawUthmaniWord, spoken)) {
                    mutableSlots[cursor] = target.copy(status = TasmeeWordStatus.MISTAKE, heardMistake = spoken)
                    mutableSlots[cursor + 1] = lookahead1!!.copy(status = TasmeeWordStatus.MISTAKE, heardMistake = null)
                    mutableSlots[cursor + 2] = lookahead2.copy(status = TasmeeWordStatus.CORRECT, heardMistake = null)
                    mistakeNotice = "المطلوب: «${target.displayUthmaniWord}»"
                    cursor += 3
                    consumed = idx + 1
                } else {
                    // Direct word/letter/tashkeel mistake on current word
                    mutableSlots[cursor] = target.copy(
                        status = TasmeeWordStatus.MISTAKE,
                        heardMistake = spoken
                    )
                    mistakeNotice = "خطأ في «${target.displayUthmaniWord}» — المسموع: «$spoken»"
                    consumed = idx + 1
                    // Keep cursor on the mistaken word if final so user can correct it,
                    // or advance if it was clearly a substituted full word of similar length
                    if (isSubstitutionWord(target.canonicalWord, canonicalForms(spoken).first())) {
                        cursor++
                    }
                }
            }
            idx++
        }

        // Also optimistically reveal the live trailing partial word as soon as it matches!
        if (!isFinal && spokenTokens.isNotEmpty() && cursor < mutableSlots.size && consumed <= spokenTokens.lastIndex) {
            val liveLastWord = spokenTokens.last()
            val target = mutableSlots[cursor]
            if (wordsMatch(target.rawUthmaniWord, liveLastWord)) {
                mutableSlots[cursor] = target.copy(
                    status = TasmeeWordStatus.CORRECT,
                    heardMistake = null
                )
                cursor++
                consumed = spokenTokens.size
            }
        }

        return MatchStepResult(
            updatedSlots = mutableSlots,
            newCursor = cursor,
            matchedInUtterance = consumed,
            lastMistakeNotice = mistakeNotice
        )
    }

    private fun isSubstitutionWord(expected: String, spoken: String): Boolean {
        if (spoken.length < 2) return false
        val dist = levenshtein(expected, spoken)
        return dist > 0 && spoken.length >= expected.length
    }

    private fun levenshtein(a: String, b: String): Int {
        if (a == b) return 0
        if (a.isEmpty()) return b.length
        if (b.isEmpty()) return a.length
        val dp = IntArray(b.length + 1) { it }
        for (i in 1..a.length) {
            var prev = dp[0]
            dp[0] = i
            for (j in 1..b.length) {
                val temp = dp[j]
                val cost = if (a[i - 1] == b[j - 1]) 0 else 1
                dp[j] = minOf(dp[j] + 1, dp[j - 1] + 1, prev + cost)
                prev = temp
            }
        }
        return dp[b.length]
    }
}
