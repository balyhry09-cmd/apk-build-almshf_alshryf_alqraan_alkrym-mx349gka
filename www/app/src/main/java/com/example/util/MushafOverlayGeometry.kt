package com.example.util

import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import com.example.data.model.AyahItem
import com.example.data.model.AyahOverlayRect
import com.example.data.model.MushafLineItem
import com.example.data.model.MushafPageData
import com.example.data.model.MushafWordCluster
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.SurahBannerOverlayRect
import com.example.data.model.TasmeeWordMaskRect

data class PageCropSpec(
    val leftFraction: Float,
    val topFraction: Float,
    val rightFraction: Float,
    val bottomFraction: Float,
    val croppedAspectRatio: Float
) {
    val widthSpan: Float get() = (rightFraction - leftFraction).coerceAtLeast(0.1f)
    val heightSpan: Float get() = (bottomFraction - topFraction).coerceAtLeast(0.1f)
    val needsCrop: Boolean
        get() = leftFraction > 0.002f || topFraction > 0.002f || rightFraction < 0.998f || bottomFraction < 0.998f
}

/**
 * Computes normalized [0f..1f] interactive bounding-box overlays for every Ayah
 * rendered on a King Fahd Complex 15-line Madinah Mushaf PNG page, plus W3C
 * CSS-equivalent invert(1) + hue-rotate(180deg) color matrix for Dark Mode.
 */
object MushafOverlayGeometry {

    // Default aspect ratio of quran.com-images (1024 x 1656.86 = 1 : PHI)
    const val DEFAULT_PAGE_ASPECT_RATIO = 1024f / 1657f
    const val CROPPED_TAJWEED_ASPECT_RATIO = 0.616f
    const val HIGHRES_TAJWEED_ASPECT_RATIO = 1340f / 1890f
    const val CROPPED_OPENING_STANDARD_ASPECT_RATIO = 1.002f
    const val CROPPED_OPENING_TAJWEED_ASPECT_RATIO = 0.643f
    const val CROPPED_OPENING_HIGHRES_TAJWEED_ASPECT_RATIO = 0.769f
    const val CROPPED_OPENING_ANDROID_QURAN_ASPECT_RATIO = 1.440f

    fun computePageCrop(
        pageNumber: Int,
        isTajweedImage: Boolean,
        isAndroidQuranFallback: Boolean = false,
        isLegacyBoxedTajweed: Boolean = false
    ): PageCropSpec {
        return when {
            pageNumber <= 2 && isLegacyBoxedTajweed -> PageCropSpec(
                leftFraction = 0.234f,
                topFraction = 0.254f,
                rightFraction = 0.766f,
                bottomFraction = 0.788f,
                croppedAspectRatio = CROPPED_OPENING_TAJWEED_ASPECT_RATIO
            )
            pageNumber <= 2 && isTajweedImage -> PageCropSpec(
                leftFraction = 0.205f,
                topFraction = 0.244f,
                rightFraction = 0.795f,
                bottomFraction = 0.788f,
                croppedAspectRatio = CROPPED_OPENING_HIGHRES_TAJWEED_ASPECT_RATIO
            )
            pageNumber <= 2 && isAndroidQuranFallback -> PageCropSpec(
                leftFraction = 0.055f,
                topFraction = 0.112f,
                rightFraction = 0.945f,
                bottomFraction = 0.494f,
                croppedAspectRatio = CROPPED_OPENING_ANDROID_QURAN_ASPECT_RATIO
            )
            pageNumber <= 2 -> PageCropSpec(
                leftFraction = 0.192f,
                topFraction = 0.084f,
                rightFraction = 0.808f,
                bottomFraction = 0.464f,
                croppedAspectRatio = CROPPED_OPENING_STANDARD_ASPECT_RATIO
            )
            isLegacyBoxedTajweed -> PageCropSpec(
                leftFraction = 0.058f,
                topFraction = 0.037f,
                rightFraction = 0.936f,
                bottomFraction = 0.956f,
                croppedAspectRatio = CROPPED_TAJWEED_ASPECT_RATIO
            )
            isTajweedImage -> PageCropSpec(
                leftFraction = 0f,
                topFraction = 0f,
                rightFraction = 1f,
                bottomFraction = 1f,
                croppedAspectRatio = HIGHRES_TAJWEED_ASPECT_RATIO
            )
            else -> PageCropSpec(
                leftFraction = 0f,
                topFraction = 0f,
                rightFraction = 1f,
                bottomFraction = 1f,
                croppedAspectRatio = DEFAULT_PAGE_ASPECT_RATIO
            )
        }
    }

    /**
     * Exact 4x5 Android ColorMatrix replicating CSS:
     * filter: invert(1) hue-rotate(180deg);
     * Turns black ink into bright white while keeping alpha untouched and
     * preserving harmonious hues for ornaments/cartouches.
     */
    val DARK_MODE_INVERT_HUE_ROTATE_180_MATRIX = floatArrayOf(
         0.574f, -1.430f, -0.144f, 0f, 255f,
        -0.426f, -0.430f, -0.144f, 0f, 255f,
        -0.426f, -1.430f,  0.856f, 0f, 255f,
         0f,      0f,      0f,     1f, 0f
    )

    /**
     * Enhances contrast and saturation on already-transparent
     * High-Res Tajweed WebP/PNG pages while preserving native alpha untouched.
     */
    val TAJWEED_TRANSPARENT_CRISP_MATRIX = floatArrayOf(
         1.32f, -0.16f, -0.01f, 0f, -18f,
        -0.05f,  1.12f, -0.01f, 0f, -18f,
        -0.05f, -0.16f,  1.35f, 0f, -18f,
         0f,     0f,     0f,    1f,   0f
    )

    /**
     * Converts opaque white paper pixels on legacy Tajweed scans to transparent alpha
     * while applying contrast (1.12) and saturation (1.15) enhancement.
     */
    val WHITE_BG_TO_TRANSPARENT_MATRIX = floatArrayOf(
         1.25f, -0.12f, -0.01f,  0f, -15f,
        -0.04f,  1.08f, -0.01f,  0f, -15f,
        -0.04f, -0.12f,  1.28f,  0f, -15f,
        -0.78f, -0.78f, -0.78f,  0f, 585f
    )

    fun computeFilledBounds(containerSize: Size): Rect {
        return Rect(
            left = 0f,
            top = 0f,
            right = containerSize.width.coerceAtLeast(1f),
            bottom = containerSize.height.coerceAtLeast(1f)
        )
    }

    fun computeFittedImageRect(containerSize: Size, intrinsicImageSize: Size?): Rect {
        val cw = containerSize.width.coerceAtLeast(1f)
        val ch = containerSize.height.coerceAtLeast(1f)
        val aspect = if (intrinsicImageSize != null && intrinsicImageSize.width > 1f && intrinsicImageSize.height > 1f) {
            intrinsicImageSize.width / intrinsicImageSize.height
        } else {
            DEFAULT_PAGE_ASPECT_RATIO
        }

        val containerAspect = cw / ch
        val fittedW: Float
        val fittedH: Float
        if (containerAspect > aspect) {
            fittedH = ch
            fittedW = ch * aspect
        } else {
            fittedW = cw
            fittedH = cw / aspect
        }
        val left = (cw - fittedW) * 0.5f
        val top = (ch - fittedH) * 0.5f
        return Rect(left, top, left + fittedW, top + fittedH)
    }

    fun computeAyahOverlays(pageData: MushafPageData): List<AyahOverlayRect> {
        val lines = if (pageData.lines.isNotEmpty()) {
            pageData.lines
        } else {
            synthesizeLines(pageData.ayahs)
        }
        if (lines.isEmpty()) return emptyList()

        val isOpeningPage = pageData.pageNumber <= 2
        val xMin = if (isOpeningPage) 0.03f else 0.032f
        val xMax = if (isOpeningPage) 0.97f else 0.968f
        val fullLineSpan = xMax - xMin

        val minLn = lines.minOf { it.lineNumber }.coerceAtLeast(1)
        val maxLn = lines.maxOf { it.lineNumber }.coerceAtLeast(minLn)

        val rects = mutableListOf<AyahOverlayRect>()

        for (line in lines) {
            val clusters = line.clusters
            if (clusters.isEmpty()) continue

            val (topFrac, bottomFrac) = if (isOpeningPage) {
                val totalOpeningSlots = (maxLn - minLn + 1).coerceAtLeast(1)
                val slotIdx = (line.lineNumber - minLn).coerceIn(0, totalOpeningSlots - 1)
                val yStart = 0.02f
                val yEnd = 0.97f
                val slotH = (yEnd - yStart) / totalOpeningSlots
                (yStart + slotIdx * slotH) to (yStart + (slotIdx + 1) * slotH)
            } else {
                val clampedLine = line.lineNumber.coerceIn(1, 15)
                val yStart = 0.014f
                val ySpan = 0.970f
                val rowH = ySpan / 15f
                (yStart + (clampedLine - 1) * rowH) to (yStart + clampedLine * rowH)
            }

            // Detect centered short closing line of a surah (or opening pages)
            val lastCluster = clusters.last()
            val isSurahEnd = lastCluster.endAyahNumber != null &&
                lastCluster.endAyahNumber == QuranMetadataCatalog.getSurahByNumber(lastCluster.surahNumber).ayahCount
            val isShortCentered = isOpeningPage || (isSurahEnd && clusters.size <= 3)

            val weights = clusters.map { cluster ->
                val charCount = cluster.text.length.coerceAtLeast(1)
                val endBonus = if (cluster.endAyahNumber != null) 3.2f else 0f
                charCount.toFloat() + endBonus + 1.4f
            }
            val totalWeight = weights.sum().coerceAtLeast(1f)

            val lineSpanFraction = if (isShortCentered) {
                val estimatedRatio = (clusters.size.toFloat() / 7.5f).coerceIn(0.32f, 0.94f)
                fullLineSpan * estimatedRatio
            } else {
                fullLineSpan
            }
            val lineRight = if (isShortCentered) {
                0.5f + lineSpanFraction * 0.5f
            } else {
                xMax
            }

            // RTL layout: clusters run from Right (lineRight) -> Left (lineRight - lineSpanFraction)
            var cursorRight = lineRight
            var runGlobal = clusters[0].globalNumber
            var runSurah = clusters[0].surahNumber
            var runAyah = clusters[0].numberInSurah
            var runRight = cursorRight
            var runLeft = cursorRight
            var runHasEnd = false

            clusters.forEachIndexed { idx, cluster ->
                val wFrac = (weights[idx] / totalWeight) * lineSpanFraction
                val clusterLeft = (cursorRight - wFrac).coerceIn(0f, 1f)

                if (cluster.globalNumber == runGlobal) {
                    runLeft = clusterLeft
                    if (cluster.endAyahNumber != null) runHasEnd = true
                } else {
                    rects.add(
                        AyahOverlayRect(
                            globalNumber = runGlobal,
                            surahNumber = runSurah,
                            numberInSurah = runAyah,
                            leftFraction = runLeft.coerceIn(0f, 1f),
                            topFraction = topFrac.coerceIn(0f, 1f),
                            rightFraction = runRight.coerceIn(0f, 1f),
                            bottomFraction = bottomFrac.coerceIn(0f, 1f),
                            isEndSegment = runHasEnd
                        )
                    )
                    runGlobal = cluster.globalNumber
                    runSurah = cluster.surahNumber
                    runAyah = cluster.numberInSurah
                    runRight = cursorRight
                    runLeft = clusterLeft
                    runHasEnd = cluster.endAyahNumber != null
                }
                cursorRight = clusterLeft
            }

            rects.add(
                AyahOverlayRect(
                    globalNumber = runGlobal,
                    surahNumber = runSurah,
                    numberInSurah = runAyah,
                    leftFraction = runLeft.coerceIn(0f, 1f),
                    topFraction = topFrac.coerceIn(0f, 1f),
                    rightFraction = runRight.coerceIn(0f, 1f),
                    bottomFraction = bottomFrac.coerceIn(0f, 1f),
                    isEndSegment = runHasEnd
                )
            )
        }

        return rects
    }

    private fun surahHeaderCoverRect(
        surahNumber: Int,
        headerLine: Int,
        isTajweedImage: Boolean,
        isLegacyBoxedTajweed: Boolean
    ): SurahBannerOverlayRect {
        val useHighResTajweedBounds = isTajweedImage && !isLegacyBoxedTajweed
        val (top, bottom, left, right) = if (useHighResTajweedBounds) {
            val center = 0.042f + (headerLine - 1) * 0.0668f
            val t = (center - 0.042f).coerceIn(0f, 0.96f)
            val b = (center + 0.042f).coerceIn(t + 0.04f, 1f)
            arrayOf(t, b, 0.015f, 0.985f)
        } else {
            val center = 0.0325f + (headerLine - 1) * 0.0648f
            val t = (center - 0.029f).coerceIn(0f, 0.97f)
            val b = (center + 0.029f).coerceIn(t + 0.03f, 1f)
            arrayOf(t, b, 0.018f, 0.982f)
        }
        return SurahBannerOverlayRect(
            surahNumber = surahNumber,
            leftFraction = left,
            topFraction = top,
            rightFraction = right,
            bottomFraction = bottom
        )
    }

    fun computeSurahBannerOverlays(
        pageData: MushafPageData,
        isTajweedImage: Boolean = false,
        isLegacyBoxedTajweed: Boolean = false
    ): List<SurahBannerOverlayRect> {
        val lines = if (pageData.lines.isNotEmpty()) {
            pageData.lines
        } else {
            synthesizeLines(pageData.ayahs)
        }
        if (lines.isEmpty()) return emptyList()

        val result = mutableListOf<SurahBannerOverlayRect>()
        val seenSurahs = mutableSetOf<Int>()

        // Detect all surahs whose Ayah 1 begins on this page
        val surahStartLineMap = linkedMapOf<Int, Int>()
        pageData.surahStarts.forEach { (surahNum, ln) ->
            if (!surahStartLineMap.containsKey(surahNum)) {
                surahStartLineMap[surahNum] = ln
            }
        }
        for (line in lines) {
            for (cluster in line.clusters) {
                if (cluster.numberInSurah == 1 && !surahStartLineMap.containsKey(cluster.surahNumber)) {
                    surahStartLineMap[cluster.surahNumber] = line.lineNumber
                }
            }
        }

        surahStartLineMap.forEach { (surahNum, ayah1Line) ->
            when (pageData.pageNumber) {
                1 -> if (surahNum == 1 && seenSurahs.add(surahNum)) {
                    result.add(
                        SurahBannerOverlayRect(
                            surahNumber = 1,
                            leftFraction = 0.14f,
                            topFraction = 0.215f,
                            rightFraction = 0.86f,
                            bottomFraction = 0.290f
                        )
                    )
                }
                2 -> if (surahNum == 2 && seenSurahs.add(surahNum)) {
                    result.add(
                        SurahBannerOverlayRect(
                            surahNumber = 2,
                            leftFraction = 0.14f,
                            topFraction = 0.205f,
                            rightFraction = 0.86f,
                            bottomFraction = 0.278f
                        )
                    )
                }
                else -> {
                    val headerLine = if (surahNum == 9) ayah1Line - 1 else ayah1Line - 2
                    if (headerLine in 1..15 && seenSurahs.add(surahNum)) {
                        result.add(
                            surahHeaderCoverRect(
                                surahNumber = surahNum,
                                headerLine = headerLine,
                                isTajweedImage = isTajweedImage,
                                isLegacyBoxedTajweed = isLegacyBoxedTajweed
                            )
                        )
                    }
                }
            }
        }

        // Edge case: Surah completed on line 13 or 14, leaving banner slot on line 14 or 15 for the next surah
        if (pageData.pageNumber > 2) {
            val maxLine = lines.maxOf { it.lineNumber }
            val lastAyah = pageData.ayahs.lastOrNull()
            if (lastAyah != null && lastAyah.surahNumber < 114) {
                val surahMeta = QuranMetadataCatalog.getSurahByNumber(lastAyah.surahNumber)
                if (lastAyah.numberInSurah == surahMeta.ayahCount && maxLine in 13..14) {
                    val nextSurah = lastAyah.surahNumber + 1
                    val trailingBannerLine = when {
                        maxLine == 14 -> 15
                        maxLine == 13 && nextSurah != 9 -> 14
                        else -> -1
                    }
                    if (trailingBannerLine in 1..15 && seenSurahs.add(nextSurah)) {
                        result.add(
                            surahHeaderCoverRect(
                                surahNumber = nextSurah,
                                headerLine = trailingBannerLine,
                                isTajweedImage = isTajweedImage,
                                isLegacyBoxedTajweed = isLegacyBoxedTajweed
                            )
                        )
                    }
                }
            }
        }

        return result
    }

    /**
     * Computes word-by-word paper-mask rectangles aligned 1:1 with the 15-line
     * Madinah Mushaf page so Smart Tasmee' hides only Quranic words while leaving
     * Ayah numbers (rosettes) and Surah banners completely visible.
     */
    fun computeTasmeeWordMasks(pageData: MushafPageData): List<TasmeeWordMaskRect> {
        val lines = if (pageData.lines.isNotEmpty()) {
            pageData.lines
        } else {
            synthesizeLines(pageData.ayahs)
        }
        if (lines.isEmpty()) return emptyList()

        val isOpeningPage = pageData.pageNumber <= 2
        val xMin = if (isOpeningPage) 0.14f else 0.032f
        val xMax = if (isOpeningPage) 0.86f else 0.968f
        val fullLineSpan = xMax - xMin

        val minLn = lines.minOf { it.lineNumber }.coerceAtLeast(1)
        val maxLn = lines.maxOf { it.lineNumber }.coerceAtLeast(minLn)

        val masks = mutableListOf<TasmeeWordMaskRect>()
        var slotIndex = 0

        for (line in lines) {
            val clusters = line.clusters
            if (clusters.isEmpty()) continue

            val (rawTop, rawBottom) = if (isOpeningPage) {
                val totalOpeningSlots = (maxLn - minLn + 1).coerceAtLeast(1)
                val slotIdx = (line.lineNumber - minLn).coerceIn(0, totalOpeningSlots - 1)
                val yStart = 0.30f
                val yEnd = 0.77f
                val slotH = (yEnd - yStart) / totalOpeningSlots
                (yStart + slotIdx * slotH) to (yStart + (slotIdx + 1) * slotH)
            } else {
                val clampedLine = line.lineNumber.coerceIn(1, 15)
                val yStart = 0.014f
                val rowH = 0.970f / 15f
                (yStart + (clampedLine - 1) * rowH) to (yStart + clampedLine * rowH)
            }

            val vInset = (rawBottom - rawTop) * 0.05f
            val topFrac = (rawTop + vInset).coerceIn(0f, 1f)
            val bottomFrac = (rawBottom - vInset).coerceIn(topFrac + 0.01f, 1f)

            val lastCluster = clusters.last()
            val isSurahEnd = lastCluster.endAyahNumber != null &&
                lastCluster.endAyahNumber == QuranMetadataCatalog.getSurahByNumber(lastCluster.surahNumber).ayahCount
            val isShortCentered = isOpeningPage || (isSurahEnd && clusters.size <= 3)

            val weights = clusters.map { cluster ->
                val charCount = cluster.text.length.coerceAtLeast(1)
                val endBonus = if (cluster.endAyahNumber != null) 3.4f else 0f
                charCount.toFloat() + endBonus + 1.4f
            }
            val totalWeight = weights.sum().coerceAtLeast(1f)

            val lineSpanFraction = if (isShortCentered) {
                val estimatedRatio = (clusters.size.toFloat() / 7.5f).coerceIn(0.32f, 0.94f)
                fullLineSpan * estimatedRatio
            } else {
                fullLineSpan
            }
            val lineRight = if (isShortCentered) 0.5f + lineSpanFraction * 0.5f else xMax

            var cursorRight = lineRight
            clusters.forEachIndexed { idx, cluster ->
                val wFrac = (weights[idx] / totalWeight) * lineSpanFraction
                val clusterLeft = (cursorRight - wFrac).coerceIn(0f, 1f)

                val hasArabicWord = cluster.text.any { ch ->
                    ch in '\u0621'..'\u06FF' && ch !in '\u06D6'..'\u06DC' && ch != '\u06DE' && ch != '\u06E9'
                }
                if (hasArabicWord) {
                    // Preserve the Ayah-end rosette marker on the left side of the cluster!
                    val maskLeft = if (cluster.endAyahNumber != null) {
                        val rosetteReserve = (3.4f / weights[idx]) * wFrac
                        val reserved = maxOf(rosetteReserve, 0.028f).coerceAtMost(wFrac * 0.65f)
                        (clusterLeft + reserved).coerceIn(0f, cursorRight - 0.008f)
                    } else {
                        clusterLeft
                    }
                    masks.add(
                        TasmeeWordMaskRect(
                            slotIndex = slotIndex++,
                            leftFraction = maskLeft.coerceIn(0f, 1f),
                            topFraction = topFrac,
                            rightFraction = cursorRight.coerceIn(maskLeft + 0.004f, 1f),
                            bottomFraction = bottomFrac
                        )
                    )
                }
                cursorRight = clusterLeft
            }
        }

        return masks
    }

    private fun synthesizeLines(ayahs: List<AyahItem>): List<MushafLineItem> {
        val lines = mutableListOf<MushafLineItem>()
        var curLine = 1
        var buffer = mutableListOf<MushafWordCluster>()
        fun flush() {
            if (buffer.isNotEmpty()) {
                lines.add(MushafLineItem(lineNumber = curLine++, clusters = buffer.toList()))
                buffer = mutableListOf()
            }
        }
        for (ayah in ayahs) {
            if (ayah.numberInSurah == 1 && buffer.isNotEmpty()) {
                flush()
            }
            val words = ayah.uthmaniText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            words.forEachIndexed { idx, w ->
                val isLast = idx == words.lastIndex
                buffer.add(
                    MushafWordCluster(
                        globalNumber = ayah.globalNumber,
                        surahNumber = ayah.surahNumber,
                        numberInSurah = ayah.numberInSurah,
                        text = w,
                        endAyahNumber = if (isLast) ayah.numberInSurah else null,
                        endGlobalNumber = if (isLast) ayah.globalNumber else null
                    )
                )
                if (buffer.size >= 7) flush()
            }
        }
        flush()
        return lines
    }
}
