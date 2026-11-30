package com.example.share

import androidx.compose.ui.graphics.Color
import com.example.data.model.AyahItem
import com.example.data.model.AyahOfTheDay
import com.example.data.model.DualDateDisplay
import com.example.data.model.SurahMetadata
import com.example.util.ArabicTextUtils

enum class ShareOrnamentStyle {
    MADINAH_ROSETTE,
    ANDALUSIAN_ARCH,
    GEOMETRIC_OCTAGRAM,
    MINIMAL_DOUBLE_FRAME,
    CALLIGRAPHY_CREST
}

data class ShareCardTemplate(
    val id: String,
    val arabicName: String,
    val bgStart: Color,
    val bgEnd: Color,
    val cardOverlay: Color,
    val primaryTextColor: Color,
    val secondaryTextColor: Color,
    val accentColor: Color,
    val borderColor: Color,
    val ornamentStyle: ShareOrnamentStyle
)

object ShareCardTemplateCatalog {
    val templates: List<ShareCardTemplate> = listOf(
        ShareCardTemplate(
            id = "emerald_madinah",
            arabicName = "الزمرد الملكي",
            bgStart = Color(0xFF0A3828),
            bgEnd = Color(0xFF15573F),
            cardOverlay = Color(0x26051E15),
            primaryTextColor = Color(0xFFFAF6EB),
            secondaryTextColor = Color(0xFFD8E8DE),
            accentColor = Color(0xFFE0B857),
            borderColor = Color(0xFFC99D3B),
            ornamentStyle = ShareOrnamentStyle.MADINAH_ROSETTE
        ),
        ShareCardTemplate(
            id = "royal_parchment",
            arabicName = "الورق المذهّب",
            bgStart = Color(0xFFFDF8EC),
            bgEnd = Color(0xFFF1E5CA),
            cardOverlay = Color(0x66FFFFFF),
            primaryTextColor = Color(0xFF1F1911),
            secondaryTextColor = Color(0xFF5A4E3C),
            accentColor = Color(0xFF155E42),
            borderColor = Color(0xFFB5892E),
            ornamentStyle = ShareOrnamentStyle.ANDALUSIAN_ARCH
        ),
        ShareCardTemplate(
            id = "midnight_navy",
            arabicName = "ليل الأندلس",
            bgStart = Color(0xFF0E1B33),
            bgEnd = Color(0xFF1B3159),
            cardOverlay = Color(0x2E070D1B),
            primaryTextColor = Color(0xFFF6F7FB),
            secondaryTextColor = Color(0xFFC7D3EA),
            accentColor = Color(0xFFE2BE68),
            borderColor = Color(0xFFC7A451),
            ornamentStyle = ShareOrnamentStyle.GEOMETRIC_OCTAGRAM
        ),
        ShareCardTemplate(
            id = "marble_pearl",
            arabicName = "الرخام اللؤلؤي",
            bgStart = Color(0xFFFFFFFF),
            bgEnd = Color(0xFFEDF1EE),
            cardOverlay = Color(0x80F8FAF8),
            primaryTextColor = Color(0xFF16201B),
            secondaryTextColor = Color(0xFF4D5E55),
            accentColor = Color(0xFF166B49),
            borderColor = Color(0xFF28825E),
            ornamentStyle = ShareOrnamentStyle.MINIMAL_DOUBLE_FRAME
        ),
        ShareCardTemplate(
            id = "desert_sand",
            arabicName = "رمال الحرمين",
            bgStart = Color(0xFFF4E6D2),
            bgEnd = Color(0xFFE4CBA8),
            cardOverlay = Color(0x4DFFF9F0),
            primaryTextColor = Color(0xFF2B1F14),
            secondaryTextColor = Color(0xFF634E39),
            accentColor = Color(0xFF8C5A1E),
            borderColor = Color(0xFFA67332),
            ornamentStyle = ShareOrnamentStyle.CALLIGRAPHY_CREST
        ),
        ShareCardTemplate(
            id = "rose_damask",
            arabicName = "الورد الدمشقي",
            bgStart = Color(0xFF4D1E2C),
            bgEnd = Color(0xFF702E40),
            cardOverlay = Color(0x28260B13),
            primaryTextColor = Color(0xFFFDF5F7),
            secondaryTextColor = Color(0xFFEAD1D7),
            accentColor = Color(0xFFEAC77E),
            borderColor = Color(0xFFD1A85B),
            ornamentStyle = ShareOrnamentStyle.ANDALUSIAN_ARCH
        ),
        ShareCardTemplate(
            id = "olive_sanctuary",
            arabicName = "زيتون القدس",
            bgStart = Color(0xFF283A28),
            bgEnd = Color(0xFF3E563B),
            cardOverlay = Color(0x29152115),
            primaryTextColor = Color(0xFFF7F8F2),
            secondaryTextColor = Color(0xFFD5E0CE),
            accentColor = Color(0xFFDFBE6F),
            borderColor = Color(0xFFC3A14D),
            ornamentStyle = ShareOrnamentStyle.GEOMETRIC_OCTAGRAM
        ),
        ShareCardTemplate(
            id = "charcoal_gold",
            arabicName = "الفخامة الليلية",
            bgStart = Color(0xFF121413),
            bgEnd = Color(0xFF222725),
            cardOverlay = Color(0x33080909),
            primaryTextColor = Color(0xFFF3EFE6),
            secondaryTextColor = Color(0xFFC6C1B5),
            accentColor = Color(0xFFE0B95B),
            borderColor = Color(0xFFB59038),
            ornamentStyle = ShareOrnamentStyle.MADINAH_ROSETTE
        ),
        ShareCardTemplate(
            id = "turquoise_dome",
            arabicName = "قبة الفيروز",
            bgStart = Color(0xFF0C4852),
            bgEnd = Color(0xFF176A75),
            cardOverlay = Color(0x26062429),
            primaryTextColor = Color(0xFFF5FBFB),
            secondaryTextColor = Color(0xFFC9E7EA),
            accentColor = Color(0xFFE5C46D),
            borderColor = Color(0xFFCCA74E),
            ornamentStyle = ShareOrnamentStyle.CALLIGRAPHY_CREST
        ),
        ShareCardTemplate(
            id = "sage_serenity",
            arabicName = "السكينة الهادئة",
            bgStart = Color(0xFFEAF3EC),
            bgEnd = Color(0xFFD3E6D8),
            cardOverlay = Color(0x66FFFFFF),
            primaryTextColor = Color(0xFF142A1E),
            secondaryTextColor = Color(0xFF3C5C49),
            accentColor = Color(0xFF156944),
            borderColor = Color(0xFF538E6B),
            ornamentStyle = ShareOrnamentStyle.MINIMAL_DOUBLE_FRAME
        )
    )
}

sealed class ShareTarget {
    abstract val titleArabic: String
    abstract val subtitleArabic: String
    abstract val primaryArabicText: String
    abstract val secondaryHeaderLine: String?
    abstract val defaultTafsirOrNote: String?
    abstract val supportsMuyassarFetch: Boolean

    data class Ayah(
        val ayah: AyahItem,
        val surahDisplayName: String,
        val cachedTafsir: String? = null
    ) : ShareTarget() {
        override val titleArabic: String
            get() = "سورة $surahDisplayName"
        override val subtitleArabic: String
            get() = "الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)} • صفحة ${ArabicTextUtils.toArabicDigits(ayah.pageNumber)}"
        override val primaryArabicText: String
            get() = "﴿${ayah.uthmaniText}﴾"
        override val secondaryHeaderLine: String? = null
        override val defaultTafsirOrNote: String? = cachedTafsir
        override val supportsMuyassarFetch: Boolean = true
    }

    data class SurahInfo(
        val surah: SurahMetadata
    ) : ShareTarget() {
        override val titleArabic: String
            get() = "سُورَةُ ${surah.arabicName}"
        override val subtitleArabic: String
            get() = "${surah.revelationType.arabicLabel} • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية • ترتيب المصحف ${ArabicTextUtils.toArabicDigits(surah.number)}"
        override val primaryArabicText: String
            get() = "سُورَةُ ${surah.arabicName}"
        override val secondaryHeaderLine: String
            get() = "ترتيب النزول: ${ArabicTextUtils.toArabicDigits(surah.revelationOrder)} • تبدأ في صفحة ${ArabicTextUtils.toArabicDigits(surah.startPage)}"
        override val defaultTafsirOrNote: String = surah.virtue
        override val supportsMuyassarFetch: Boolean = false
    }

    data class AyahOfDay(
        val ayahOfTheDay: AyahOfTheDay,
        val dualDates: DualDateDisplay
    ) : ShareTarget() {
        override val titleArabic: String
            get() = "آية اليوم • سورة ${ayahOfTheDay.surahName}"
        override val subtitleArabic: String
            get() = "الآية ${ArabicTextUtils.toArabicDigits(ayahOfTheDay.ayahNumber)} • صفحة ${ArabicTextUtils.toArabicDigits(ayahOfTheDay.pageNumber)}"
        override val primaryArabicText: String
            get() = "﴿${ayahOfTheDay.uthmaniText}﴾"
        override val secondaryHeaderLine: String
            get() = "${dualDates.hijriArabic}  •  ${dualDates.gregorianArabic}\n${dualDates.hijriEnglish}  •  ${dualDates.gregorianEnglish}"
        override val defaultTafsirOrNote: String = ayahOfTheDay.muyassarNote
        override val supportsMuyassarFetch: Boolean = false
    }
}

object ShareTextFormatter {
    fun formatText(
        target: ShareTarget,
        includeTafsir: Boolean,
        resolvedTafsir: String?
    ): String {
        val effectiveTafsir = resolvedTafsir?.takeIf { it.isNotBlank() } ?: target.defaultTafsirOrNote
        return buildString {
            when (target) {
                is ShareTarget.Ayah -> {
                    appendLine(target.primaryArabicText)
                    append("[${target.titleArabic} - الآية ${ArabicTextUtils.toArabicDigits(target.ayah.numberInSurah)}]")
                    if (includeTafsir && !effectiveTafsir.isNullOrBlank()) {
                        appendLine()
                        appendLine()
                        appendLine("التفسير الميسر:")
                        append(effectiveTafsir.trim())
                    }
                }

                is ShareTarget.SurahInfo -> {
                    appendLine(target.titleArabic)
                    appendLine(target.subtitleArabic)
                    append(target.secondaryHeaderLine)
                    if (includeTafsir && !effectiveTafsir.isNullOrBlank()) {
                        appendLine()
                        appendLine()
                        appendLine("فضل السورة ومقصدها:")
                        append(effectiveTafsir.trim())
                    }
                }

                is ShareTarget.AyahOfDay -> {
                    appendLine("آية اليوم • ${target.dualDates.hijriArabic} (${target.dualDates.gregorianArabic})")
                    appendLine("${target.dualDates.hijriEnglish} • ${target.dualDates.gregorianEnglish}")
                    appendLine()
                    appendLine(target.primaryArabicText)
                    append("[سورة ${target.ayahOfTheDay.surahName} - الآية ${ArabicTextUtils.toArabicDigits(target.ayahOfTheDay.ayahNumber)}]")
                    if (includeTafsir && !effectiveTafsir.isNullOrBlank()) {
                        appendLine()
                        appendLine()
                        appendLine("التفسير الميسر:")
                        append(effectiveTafsir.trim())
                    }
                }
            }
        }
    }
}
