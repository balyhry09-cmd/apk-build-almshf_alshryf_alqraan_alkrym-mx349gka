package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.buildAnnotatedString
import com.example.data.model.QuranMetadataCatalog
import com.example.ui.theme.TajweedPalette
import com.example.util.ArabicTextUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class MushafCoreTest {

    @Test
    fun `toArabicDigits converts numbers correctly`() {
        assertEquals("١", ArabicTextUtils.toArabicDigits(1))
        assertEquals("٦٠٤", ArabicTextUtils.toArabicDigits(604))
        assertEquals("٠", ArabicTextUtils.toArabicDigits(0))
    }

    @Test
    fun `normalizeArabic strips diacritics and normalizes letters`() {
        val raw = "بِسْمِ ٱللَّهِ ٱلرَّحْمَٰنِ ٱلرَّحِيمِ"
        val normalized = ArabicTextUtils.normalizeArabic(raw)
        assertEquals("بسم الله الرحمن الرحيم", normalized)

        val alifVariants = ArabicTextUtils.normalizeArabic("أحمد وإبراهيم وآدم وموسى والجنة")
        assertEquals("احمد وابراهيم وادم وموسي والجنه", alifVariants)
    }

    @Test
    fun `tajweed parser removes all bracket tags and applies colors`() {
        val palette = TajweedPalette(
            maddaRed = Color.Red,
            ghunnahGreen = Color.Green,
            qalqalahBlue = Color.Blue,
            idghamGray = Color.Gray
        )
        val input = "بِسْمِ [h:1[ٱ]للَّهِ [q:2[قَ]دْ [g:3[مِّ]ن [m[آ]مَنَ"
        val annotated = buildAnnotatedString {
            ArabicTextUtils.appendTajweedText(this, input, palette)
        }

        assertFalse(annotated.text.contains('['))
        assertFalse(annotated.text.contains(']'))
        assertTrue(annotated.spanStyles.any { it.item.color == Color.Gray })
        assertTrue(annotated.spanStyles.any { it.item.color == Color.Blue })
        assertTrue(annotated.spanStyles.any { it.item.color == Color.Green })
        assertTrue(annotated.spanStyles.any { it.item.color == Color.Red })
    }

    @Test
    fun `catalog contains complete 114 surahs, 30 juz, 60 hizb and 604 page mappings`() {
        assertEquals(114, QuranMetadataCatalog.surahs.size)
        assertEquals(30, QuranMetadataCatalog.juzList.size)
        assertEquals(60, QuranMetadataCatalog.hizbList.size)

        for (page in 1..QuranMetadataCatalog.TOTAL_PAGES) {
            val surah = QuranMetadataCatalog.surahForPage(page)
            val juz = QuranMetadataCatalog.juzForPage(page)
            val hizb = QuranMetadataCatalog.hizbForPage(page)
            assertTrue(surah.number in 1..114)
            assertTrue(juz.number in 1..30)
            assertTrue(hizb in 1..60)
        }

        assertNotNull(QuranMetadataCatalog.getSeedPage(1))
        assertNotNull(QuranMetadataCatalog.getSeedPage(2))
    }

    @Test
    fun `reciter catalog has all 6 reciters and builds valid EveryAyah URLs`() {
        assertEquals(6, com.example.data.model.ReciterCatalog.reciters.size)
        val husary = com.example.data.model.ReciterCatalog.getById("husary_muallim")
        assertEquals(
            "https://everyayah.com/data/Husary_Muallim_128kbps/002255.mp3",
            com.example.data.model.ReciterCatalog.buildAyahAudioUrl(husary, 2, 255)
        )
    }

    @Test
    fun `tasmee matcher matches Uthmani words, detects mistakes, and advances ayahs`() {
        val page1 = QuranMetadataCatalog.getSeedPage(1)!!
        val slots = com.example.tasmee.TasmeeMatcher.buildWordSlotsForPage(page1.ayahs)
        assertTrue(slots.isNotEmpty())

        // Match Al-Fatiha ayah 1 spoken as standard Arabic without diacritics
        val step1 = com.example.tasmee.TasmeeMatcher.processSpokenUtterance(
            slots = slots,
            startCursor = 0,
            alreadyConsumedWordsInUtterance = 0,
            spokenText = "بسم الله الرحمن الرحيم",
            isFinal = true
        )
        assertEquals(4, step1.newCursor)
        assertTrue(step1.updatedSlots.take(4).all { it.status == com.example.data.model.TasmeeWordStatus.CORRECT })

        // Test mistake detection when a word is wrong/skipped while reciting continues
        val step2 = com.example.tasmee.TasmeeMatcher.processSpokenUtterance(
            slots = step1.updatedSlots,
            startCursor = step1.newCursor,
            alreadyConsumedWordsInUtterance = 0,
            spokenText = "الحمد رب العالمين",
            isFinal = true
        )
        assertTrue(step2.updatedSlots.any { it.status == com.example.data.model.TasmeeWordStatus.MISTAKE })
        assertTrue(com.example.tasmee.TasmeeMatcher.hasConflictingTashkeel("الْحَمْدُ", "الْحَمْدِ"))
    }

    @Test
    fun `khatmah plan calculates daily wird pages and progress percentage accurately`() {
        val thirtyDayPlan = com.example.data.model.KhatmahPlan(
            totalDays = 30,
            startPage = 1,
            currentPage = 1,
            completedPages = 0
        )
        assertEquals(604, thirtyDayPlan.totalTargetPages)
        assertEquals(21, thirtyDayPlan.dailyPagesTarget) // ceil(604 / 30) = 21
        assertEquals(1, thirtyDayPlan.nextWirdStartPage)
        assertEquals(21, thirtyDayPlan.nextWirdEndPage)
        assertEquals(0, thirtyDayPlan.progressPercent)

        val halfway = thirtyDayPlan.copy(completedPages = 302)
        assertEquals(50, halfway.progressPercent)
        assertEquals(303, halfway.nextWirdStartPage)
    }

    @Test
    fun `bookmark colors and ayah of the day catalog are properly populated`() {
        assertEquals(4, com.example.data.model.BookmarkColor.entries.size)
        assertEquals(
            com.example.data.model.BookmarkColor.RED,
            com.example.data.model.BookmarkColor.fromName("RED")
        )
        assertEquals(
            com.example.data.model.BookmarkColor.GREEN,
            com.example.data.model.BookmarkColor.fromName("UNKNOWN")
        )

        val todayAyah = com.example.data.model.AyahOfTheDayCatalog.forToday()
        assertTrue(todayAyah.uthmaniText.isNotBlank())
        assertTrue(todayAyah.muyassarNote.isNotBlank())
        assertTrue(todayAyah.pageNumber in 1..QuranMetadataCatalog.TOTAL_PAGES)

        val dualDates = com.example.util.DualCalendarUtils.getTodayDualDates()
        assertTrue(dualDates.hijriArabic.isNotBlank())
        assertTrue(dualDates.hijriEnglish.isNotBlank())
        assertTrue(dualDates.gregorianArabic.isNotBlank())
        assertTrue(dualDates.gregorianEnglish.isNotBlank())
    }

    @Test
    fun `share templates catalog contains 10 unique visual templates and formats text with optional tafsir`() {
        val templates = com.example.share.ShareCardTemplateCatalog.templates
        assertEquals(10, templates.size)
        assertEquals(10, templates.map { it.id }.distinct().size)

        val ayah = QuranMetadataCatalog.getSeedPage(1)!!.ayahs.first()
        val ayahTarget = com.example.share.ShareTarget.Ayah(
            ayah = ayah,
            surahDisplayName = "الفاتحة",
            cachedTafsir = "أبتدئ قراءة القرآن باسم الله متبركاً به."
        )
        val plainText = com.example.share.ShareTextFormatter.formatText(
            target = ayahTarget,
            includeTafsir = false,
            resolvedTafsir = ayahTarget.cachedTafsir
        )
        assertTrue(plainText.contains(ayah.uthmaniText))
        assertFalse(plainText.contains("التفسير الميسر"))

        val withTafsir = com.example.share.ShareTextFormatter.formatText(
            target = ayahTarget,
            includeTafsir = true,
            resolvedTafsir = ayahTarget.cachedTafsir
        )
        assertTrue(withTafsir.contains("التفسير الميسر"))
        assertTrue(withTafsir.contains("أبتدئ قراءة القرآن"))

        val surahTarget = com.example.share.ShareTarget.SurahInfo(
            QuranMetadataCatalog.getSurahByNumber(1)
        )
        val surahWithVirtue = com.example.share.ShareTextFormatter.formatText(
            target = surahTarget,
            includeTafsir = true,
            resolvedTafsir = null
        )
        assertTrue(surahWithVirtue.contains("فضل السورة"))
    }

    @Test
    fun `splitTajweedIntoWords keeps tags balanced across words`() {
        val raw = "بِسْمِ [h:1[ٱ]للَّهِ [h:2[ٱ][l[ل]رَّحْمَ[n[ـٰ]نِ [h:3[ٱ][l[ل]رَّح[p[ِي]مِ"
        val words = ArabicTextUtils.splitTajweedIntoWords(raw)
        assertEquals(4, words.size)
        assertEquals("بِسْمِ", ArabicTextUtils.stripTajweedTags(words[0]))
        assertEquals("ٱللَّهِ", ArabicTextUtils.stripTajweedTags(words[1]))
        assertEquals("ٱلرَّحْمَـٰنِ", ArabicTextUtils.stripTajweedTags(words[2]))
        assertEquals("ٱلرَّحِيمِ", ArabicTextUtils.stripTajweedTags(words[3]))
    }

    @Test
    fun `mushaf PNG urls, fitted rect, dark color matrix and ayah overlays are valid`() {
        val page1Urls = com.example.data.model.MushafPageImageUrls.candidatesForPage(1)
        assertEquals(3, page1Urls.size)
        assertTrue(page1Urls[0].endsWith("/001.png"))
        assertTrue(page1Urls[2].endsWith("/page001.png"))

        val page604Urls = com.example.data.model.MushafPageImageUrls.candidatesForPage(604)
        assertTrue(page604Urls[0].endsWith("/604.png"))

        // Dark mode matrix must map black (0,0,0) -> white (255,255,255) and white (255,255,255) -> black (0,0,0)
        val m = com.example.util.MushafOverlayGeometry.DARK_MODE_INVERT_HUE_ROTATE_180_MATRIX
        assertEquals(20, m.size)
        val rBlack = m[4]
        val gBlack = m[9]
        val bBlack = m[14]
        assertEquals(255f, rBlack, 0.01f)
        assertEquals(255f, gBlack, 0.01f)
        assertEquals(255f, bBlack, 0.01f)

        val rWhite = (m[0] + m[1] + m[2]) * 255f + m[4]
        val gWhite = (m[5] + m[6] + m[7]) * 255f + m[9]
        val bWhite = (m[10] + m[11] + m[12]) * 255f + m[14]
        assertEquals(0f, rWhite, 0.5f)
        assertEquals(0f, gWhite, 0.5f)
        assertEquals(0f, bWhite, 0.5f)

        // Fitted rect fits cleanly inside tall portrait phone (e.g., 1080x2400 Honor X9d 20:9)
        val fitted = com.example.util.MushafOverlayGeometry.computeFittedImageRect(
            containerSize = androidx.compose.ui.geometry.Size(1080f, 2200f),
            intrinsicImageSize = androidx.compose.ui.geometry.Size(1024f, 1657f)
        )
        assertTrue(fitted.width <= 1080.1f)
        assertTrue(fitted.height <= 2200.1f)
        assertEquals(1024f / 1657f, fitted.width / fitted.height, 0.01f)

        // Edge-to-edge filled bounds span 100% of container width and height
        val filled = com.example.util.MushafOverlayGeometry.computeFilledBounds(
            containerSize = androidx.compose.ui.geometry.Size(1080f, 2200f)
        )
        assertEquals(0f, filled.left, 0.01f)
        assertEquals(0f, filled.top, 0.01f)
        assertEquals(1080f, filled.width, 0.01f)
        assertEquals(2200f, filled.height, 0.01f)

        // Overlays generated from seed page 1 are within [0..1] and mark end segments
        val seed1 = QuranMetadataCatalog.getSeedPage(1)!!
        val overlays = com.example.util.MushafOverlayGeometry.computeAyahOverlays(seed1)
        assertTrue(overlays.isNotEmpty())
        assertTrue(overlays.all {
            it.leftFraction in 0f..1f &&
                it.rightFraction in 0f..1f &&
                it.topFraction in 0f..1f &&
                it.bottomFraction in 0f..1f &&
                it.rightFraction > it.leftFraction &&
                it.bottomFraction > it.topFraction
        })
        assertTrue(overlays.any { it.isEndSegment })

        val bannersPage1 = com.example.util.MushafOverlayGeometry.computeSurahBannerOverlays(seed1)
        assertEquals(1, bannersPage1.size)
        assertEquals(1, bannersPage1[0].surahNumber)

        // Multi-surah page simulation (Al-Ikhlas, Al-Falaq, An-Nas on page 604)
        val mockMultiSurahPage = com.example.data.model.MushafPageData(
            pageNumber = 604,
            ayahs = emptyList(),
            primarySurahNumber = 112,
            primarySurahName = "سُورَةُ الإِخْلَاصِ",
            juzNumber = 30,
            hizbNumber = 60,
            lines = listOf(
                com.example.data.model.MushafLineItem(3, listOf(com.example.data.model.MushafWordCluster(6222, 112, 1, "قُلْ"))),
                com.example.data.model.MushafLineItem(8, listOf(com.example.data.model.MushafWordCluster(6226, 113, 1, "قُلْ"))),
                com.example.data.model.MushafLineItem(13, listOf(com.example.data.model.MushafWordCluster(6231, 114, 1, "قُلْ")))
            ),
            surahStarts = mapOf(112 to 3, 113 to 8, 114 to 13)
        )
        val banners604 = com.example.util.MushafOverlayGeometry.computeSurahBannerOverlays(mockMultiSurahPage)
        assertEquals(listOf(112, 113, 114), banners604.map { it.surahNumber })
        assertTrue(banners604.all { it.rightFraction > 0.9f && it.leftFraction < 0.05f })
        assertTrue(banners604.first().topFraction <= 0.01f)

        val banners604Tajweed = com.example.util.MushafOverlayGeometry.computeSurahBannerOverlays(
            pageData = mockMultiSurahPage,
            isTajweedImage = true,
            isLegacyBoxedTajweed = false
        )
        assertEquals(listOf(112, 113, 114), banners604Tajweed.map { it.surahNumber })
        assertTrue(banners604Tajweed.first().topFraction <= 0.005f)
        assertTrue(banners604Tajweed.first().bottomFraction >= 0.080f)
    }

    @Test
    fun `tajweed image urls, tasmee word masks, and page line slots align accurately`() {
        val tajweedUrls = com.example.data.model.MushafPageImageUrls.candidatesForPage(1, tajweedEnabled = true)
        assertTrue(tajweedUrls.size >= 4)
        assertTrue(tajweedUrls.first().contains("tajweed") && tajweedUrls.first().endsWith("/001.webp"))
        assertTrue(tajweedUrls.any { it.contains("tajweed") && it.endsWith("/1.png") })

        val standardUrls = com.example.data.model.MushafPageImageUrls.candidatesForPage(3, tajweedEnabled = false)
        assertTrue(standardUrls.first().contains("raw.githubusercontent.com") && standardUrls.first().endsWith("/003.png"))

        val seed1 = QuranMetadataCatalog.getSeedPage(1)!!
        val lineSlots = com.example.tasmee.TasmeeMatcher.buildWordSlotsForPage(seed1)
        val masks = com.example.util.MushafOverlayGeometry.computeTasmeeWordMasks(seed1)
        assertEquals(lineSlots.size, masks.size)
        assertTrue(masks.isNotEmpty())
        assertTrue(masks.all {
            it.leftFraction in 0f..1f &&
                it.rightFraction in 0f..1f &&
                it.topFraction in 0f..1f &&
                it.bottomFraction in 0f..1f &&
                it.rightFraction > it.leftFraction &&
                it.bottomFraction > it.topFraction
        })

        // Smart Auto-Crop geometry for Opening Pages 1-2 and Tajweed 3..604
        val cropOpenStd = com.example.util.MushafOverlayGeometry.computePageCrop(1, isTajweedImage = false)
        assertTrue(cropOpenStd.needsCrop)
        assertTrue(cropOpenStd.topFraction >= 0.08f && cropOpenStd.bottomFraction < 0.50f)

        val cropOpenHighResTj = com.example.util.MushafOverlayGeometry.computePageCrop(
            pageNumber = 2,
            isTajweedImage = true,
            isLegacyBoxedTajweed = false
        )
        assertTrue(cropOpenHighResTj.needsCrop)
        assertTrue(cropOpenHighResTj.topFraction >= 0.24f && cropOpenHighResTj.bottomFraction <= 0.80f)

        val cropStdPage3 = com.example.util.MushafOverlayGeometry.computePageCrop(3, isTajweedImage = false)
        assertEquals(false, cropStdPage3.needsCrop)

        // High-res transparent Tajweed pages 3..604 have clean margins and need NO crop
        val cropHighResTjPage3 = com.example.util.MushafOverlayGeometry.computePageCrop(
            pageNumber = 3,
            isTajweedImage = true,
            isLegacyBoxedTajweed = false
        )
        assertEquals(false, cropHighResTjPage3.needsCrop)

        // Legacy boxed Tajweed fallback crops outer white border cleanly
        val cropLegacyTjPage50 = com.example.util.MushafOverlayGeometry.computePageCrop(
            pageNumber = 50,
            isTajweedImage = true,
            isLegacyBoxedTajweed = true
        )
        assertTrue(cropLegacyTjPage50.needsCrop)
        assertTrue(cropLegacyTjPage50.leftFraction > 0.04f && cropLegacyTjPage50.rightFraction < 0.96f)
        assertTrue(cropLegacyTjPage50.topFraction > 0.02f && cropLegacyTjPage50.bottomFraction < 0.97f)
        assertEquals(20, com.example.util.MushafOverlayGeometry.WHITE_BG_TO_TRANSPARENT_MATRIX.size)
        assertEquals(20, com.example.util.MushafOverlayGeometry.TAJWEED_TRANSPARENT_CRISP_MATRIX.size)
    }
}
