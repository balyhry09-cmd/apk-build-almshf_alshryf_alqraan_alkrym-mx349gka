package com.example.data.model

import androidx.compose.ui.graphics.Color

enum class RevelationType(val arabicLabel: String) {
    MAKKI("مكية"),
    MADANI("مدنية")
}

enum class BookmarkColor(
    val arabicLabel: String,
    val colorHex: Color
) {
    RED("أحمر", Color(0xFFC62828)),
    GREEN("أخضر", Color(0xFF1B7A43)),
    BLUE("أزرق", Color(0xFF1565C0)),
    YELLOW("أصفر", Color(0xFFD99B00));

    companion object {
        fun fromName(name: String?): BookmarkColor {
            return entries.firstOrNull { it.name == name } ?: GREEN
        }
    }
}

data class SurahMetadata(
    val number: Int,
    val arabicName: String,
    val revelationType: RevelationType,
    val ayahCount: Int,
    val revelationOrder: Int,
    val startPage: Int,
    val virtue: String
)

data class JuzMetadata(
    val number: Int,
    val arabicName: String,
    val startPage: Int,
    val firstSurahNumber: Int
)

data class HizbMetadata(
    val number: Int,
    val juzNumber: Int,
    val startPage: Int
)

data class AyahItem(
    val globalNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val numberInSurah: Int,
    val pageNumber: Int,
    val juzNumber: Int,
    val hizbQuarter: Int,
    val uthmaniText: String,
    val tajweedText: String,
    val cleanText: String,
    val isSajda: Boolean = false
)

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class MushafWordCluster(
    val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val text: String,
    val tajweedText: String = text,
    val endAyahNumber: Int? = null,
    val endGlobalNumber: Int? = null
)

@com.squareup.moshi.JsonClass(generateAdapter = true)
data class MushafLineItem(
    val lineNumber: Int,
    val clusters: List<MushafWordCluster>
)

data class AyahOverlayRect(
    val globalNumber: Int,
    val surahNumber: Int,
    val numberInSurah: Int,
    val leftFraction: Float,
    val topFraction: Float,
    val rightFraction: Float,
    val bottomFraction: Float,
    val isEndSegment: Boolean = false
)

data class SurahBannerOverlayRect(
    val surahNumber: Int,
    val leftFraction: Float,
    val topFraction: Float,
    val rightFraction: Float,
    val bottomFraction: Float
)

data class TasmeeWordMaskRect(
    val slotIndex: Int,
    val leftFraction: Float,
    val topFraction: Float,
    val rightFraction: Float,
    val bottomFraction: Float
)

object MushafPageImageUrls {
    fun candidatesForPage(pageNumber: Int, tajweedEnabled: Boolean = false): List<String> {
        val safePage = pageNumber.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
        val padded = safePage.toString().padStart(3, '0')
        val standardUrls = listOf(
            "https://raw.githubusercontent.com/GovarJabbar/Quran-PNG/master/$padded.png",
            "https://android.quran.com/data/width_1260/page$padded.png",
            "https://android.quran.com/data/width_1024/page$padded.png"
        )
        return if (tajweedEnabled) {
            listOf(
                "https://cdn.jsdelivr.net/gh/ismaeltag-ui/mushaf-tajweed-webp@main/images/$padded.webp",
                "https://raw.githubusercontent.com/ismaeltag-ui/mushaf-tajweed-webp/main/images/$padded.webp",
                "https://raw.githubusercontent.com/HiIAmMoot/quran-android-tajweed-page-provider/main/images/$padded.png",
                "https://cdn.jsdelivr.net/gh/QuranHub/quran-pages-images@main/ayat/tajweed/$safePage.png",
                "https://quran.ksu.edu.sa/ayat/safahat_tajweed/$safePage.png"
            ) + standardUrls
        } else {
            standardUrls
        }
    }
}

data class MushafPageData(
    val pageNumber: Int,
    val ayahs: List<AyahItem>,
    val primarySurahNumber: Int,
    val primarySurahName: String,
    val juzNumber: Int,
    val hizbNumber: Int,
    val isFromCache: Boolean = false,
    val lines: List<MushafLineItem> = emptyList(),
    val surahStarts: Map<Int, Int> = emptyMap()
)

sealed class PageUiState {
    data object Loading : PageUiState()
    data class Ready(val pageData: MushafPageData) : PageUiState()
    data class Error(val message: String, val pageNumber: Int) : PageUiState()
}

data class BookmarkItem(
    val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val color: BookmarkColor = BookmarkColor.GREEN,
    val createdAt: Long
)

data class StarredAyahItem(
    val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val createdAt: Long
)

data class AyahNoteItem(
    val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val ayahPreview: String,
    val noteText: String,
    val updatedAt: Long
)

data class KhatmahPlan(
    val totalDays: Int = 30,
    val startPage: Int = 1,
    val currentPage: Int = 1,
    val completedPages: Int = 0,
    val startDateMillis: Long = System.currentTimeMillis(),
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0
) {
    val totalTargetPages: Int
        get() = (QuranMetadataCatalog.TOTAL_PAGES - startPage + 1).coerceAtLeast(1)

    val dailyPagesTarget: Int
        get() = ((totalTargetPages + totalDays - 1) / totalDays).coerceAtLeast(1)

    val progressFraction: Float
        get() = (completedPages.toFloat() / totalTargetPages.toFloat()).coerceIn(0f, 1f)

    val progressPercent: Int
        get() = (progressFraction * 100f).toInt().coerceIn(0, 100)

    val nextWirdStartPage: Int
        get() = (startPage + completedPages).coerceAtMost(QuranMetadataCatalog.TOTAL_PAGES)

    val nextWirdEndPage: Int
        get() = (nextWirdStartPage + dailyPagesTarget - 1).coerceAtMost(QuranMetadataCatalog.TOTAL_PAGES)
}

data class AyahOfTheDay(
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val uthmaniText: String,
    val muyassarNote: String
)

data class DualDateDisplay(
    val hijriArabic: String,
    val hijriEnglish: String,
    val gregorianArabic: String,
    val gregorianEnglish: String
)

data class SearchResultItem(
    val globalAyahNumber: Int,
    val surahNumber: Int,
    val surahName: String,
    val ayahNumber: Int,
    val pageNumber: Int,
    val text: String
)

sealed class TafsirUiState {
    data object Idle : TafsirUiState()
    data object Loading : TafsirUiState()
    data class Ready(val text: String, val sourceName: String = "التفسير الميسر") : TafsirUiState()
    data class Error(val message: String) : TafsirUiState()
}
