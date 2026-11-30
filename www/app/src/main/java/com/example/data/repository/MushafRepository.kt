package com.example.data.repository

import com.example.data.local.AyahNoteEntity
import com.example.data.local.BookmarkEntity
import com.example.data.local.CachedAyahEntity
import com.example.data.local.CachedPageLinesEntity
import com.example.data.local.CachedTafsirEntity
import com.example.data.local.KhatmahPlanEntity
import com.example.data.local.MushafDao
import com.example.data.local.StarredAyahEntity
import com.example.data.model.AyahItem
import com.example.data.model.AyahNoteItem
import com.example.data.model.BookmarkColor
import com.example.data.model.BookmarkItem
import com.example.data.model.KhatmahPlan
import com.example.data.model.MushafLineItem
import com.example.data.model.MushafPageData
import com.example.data.model.MushafWordCluster
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.SearchResultItem
import com.example.data.model.StarredAyahItem
import com.example.data.remote.AlQuranCloudApi
import com.example.data.remote.QuranComApi
import com.example.data.remote.QuranComVerseDto
import com.example.util.ArabicTextUtils
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class MushafRepository(
    private val dao: MushafDao,
    private val api: AlQuranCloudApi,
    private val quranComApi: QuranComApi = QuranComApi.create()
) {

    private val moshi: Moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val linesListAdapter = moshi.adapter<List<MushafLineItem>>(
        Types.newParameterizedType(List::class.java, MushafLineItem::class.java)
    )
    private val surahStartsAdapter = moshi.adapter<Map<Int, Int>>(
        Types.newParameterizedType(Map::class.java, Integer::class.java, Integer::class.java)
    )

    fun observeBookmarks(): Flow<List<BookmarkItem>> {
        return dao.observeBookmarks().map { list ->
            list.map { entity ->
                BookmarkItem(
                    globalAyahNumber = entity.globalAyahNumber,
                    surahNumber = entity.surahNumber,
                    surahName = entity.surahName,
                    ayahNumber = entity.ayahNumber,
                    pageNumber = entity.pageNumber,
                    ayahPreview = entity.ayahPreview,
                    color = BookmarkColor.fromName(entity.colorName),
                    createdAt = entity.createdAt
                )
            }
        }
    }

    fun observeStarredAyahs(): Flow<List<StarredAyahItem>> {
        return dao.observeStarredAyahs().map { list ->
            list.map { e ->
                StarredAyahItem(
                    globalAyahNumber = e.globalAyahNumber,
                    surahNumber = e.surahNumber,
                    surahName = e.surahName,
                    ayahNumber = e.ayahNumber,
                    pageNumber = e.pageNumber,
                    ayahPreview = e.ayahPreview,
                    createdAt = e.createdAt
                )
            }
        }
    }

    fun observeAyahNotes(): Flow<List<AyahNoteItem>> {
        return dao.observeAyahNotes().map { list ->
            list.map { e ->
                AyahNoteItem(
                    globalAyahNumber = e.globalAyahNumber,
                    surahNumber = e.surahNumber,
                    surahName = e.surahName,
                    ayahNumber = e.ayahNumber,
                    pageNumber = e.pageNumber,
                    ayahPreview = e.ayahPreview,
                    noteText = e.noteText,
                    updatedAt = e.updatedAt
                )
            }
        }
    }

    fun observeKhatmahPlan(): Flow<KhatmahPlan?> {
        return dao.observeKhatmahPlan().map { entity ->
            entity?.let {
                KhatmahPlan(
                    totalDays = it.totalDays,
                    startPage = it.startPage,
                    currentPage = it.currentPage,
                    completedPages = it.completedPages,
                    startDateMillis = it.startDateMillis,
                    reminderEnabled = it.reminderEnabled,
                    reminderHour = it.reminderHour,
                    reminderMinute = it.reminderMinute
                )
            }
        }
    }

    suspend fun saveKhatmahPlan(plan: KhatmahPlan) {
        dao.upsertKhatmahPlan(
            KhatmahPlanEntity(
                id = 1,
                totalDays = plan.totalDays.coerceIn(1, 365),
                startPage = plan.startPage.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES),
                currentPage = plan.currentPage.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES),
                completedPages = plan.completedPages.coerceIn(0, QuranMetadataCatalog.TOTAL_PAGES),
                startDateMillis = plan.startDateMillis,
                reminderEnabled = plan.reminderEnabled,
                reminderHour = plan.reminderHour.coerceIn(0, 23),
                reminderMinute = plan.reminderMinute.coerceIn(0, 59)
            )
        )
    }

    private var cachedBookmarkIds: Set<Int> = emptySet()

    fun updateBookmarkIdsCache(ids: Set<Int>) {
        cachedBookmarkIds = ids
    }

    suspend fun setColoredBookmark(ayah: AyahItem, color: BookmarkColor) {
        dao.insertBookmark(
            BookmarkEntity(
                globalAyahNumber = ayah.globalNumber,
                surahNumber = ayah.surahNumber,
                surahName = ayah.surahName,
                ayahNumber = ayah.numberInSurah,
                pageNumber = ayah.pageNumber,
                ayahPreview = ayah.uthmaniText,
                colorName = color.name,
                createdAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun toggleBookmark(ayah: AyahItem): Boolean {
        val isCurrentlySaved = cachedBookmarkIds.contains(ayah.globalNumber)
        return if (isCurrentlySaved) {
            dao.deleteBookmark(ayah.globalNumber)
            false
        } else {
            setColoredBookmark(ayah, BookmarkColor.GREEN)
            true
        }
    }

    suspend fun removeBookmark(globalAyahNumber: Int) {
        dao.deleteBookmark(globalAyahNumber)
    }

    suspend fun setStarred(ayah: AyahItem, starred: Boolean) {
        if (starred) {
            dao.insertStarredAyah(
                StarredAyahEntity(
                    globalAyahNumber = ayah.globalNumber,
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.pageNumber,
                    ayahPreview = ayah.uthmaniText,
                    createdAt = System.currentTimeMillis()
                )
            )
        } else {
            dao.deleteStarredAyah(ayah.globalNumber)
        }
    }

    suspend fun removeStarred(globalAyahNumber: Int) {
        dao.deleteStarredAyah(globalAyahNumber)
    }

    suspend fun saveNote(ayah: AyahItem, noteText: String) {
        val trimmed = noteText.trim()
        if (trimmed.isEmpty()) {
            dao.deleteAyahNote(ayah.globalNumber)
        } else {
            dao.insertAyahNote(
                AyahNoteEntity(
                    globalAyahNumber = ayah.globalNumber,
                    surahNumber = ayah.surahNumber,
                    surahName = ayah.surahName,
                    ayahNumber = ayah.numberInSurah,
                    pageNumber = ayah.pageNumber,
                    ayahPreview = ayah.uthmaniText,
                    noteText = trimmed,
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun deleteNote(globalAyahNumber: Int) {
        dao.deleteAyahNote(globalAyahNumber)
    }

    suspend fun getPage(pageNumber: Int): Result<MushafPageData> {
        val safePage = pageNumber.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)

        val cached = dao.getAyahsByPage(safePage)
        val cachedLinesEntity = dao.getPageLines(safePage)
        if (cached.isNotEmpty() && cached.all { it.tajweedText.isNotBlank() } && cachedLinesEntity != null) {
            val decodedLines = runCatching { linesListAdapter.fromJson(cachedLinesEntity.linesJson) }.getOrNull()
            val decodedStarts = runCatching { surahStartsAdapter.fromJson(cachedLinesEntity.surahStartsJson) }.getOrNull().orEmpty()
            if (!decodedLines.isNullOrEmpty()) {
                return Result.success(
                    buildPageData(
                        pageNumber = safePage,
                        ayahs = cached.map { it.toModel() },
                        isFromCache = true,
                        lines = decodedLines,
                        surahStarts = decodedStarts
                    )
                )
            }
        }

        return try {
            val (quranComVerses, tajweedResp) = coroutineScope {
                val quranComDeferred = async {
                    runCatching { fetchAllQuranComPageVerses(safePage) }.getOrNull()
                }
                val tajweedDeferred = async {
                    runCatching { api.getTajweedPage(safePage) }.getOrNull()
                }
                quranComDeferred.await() to tajweedDeferred.await()
            }

            val tajweedByNumber = tajweedResp?.data?.ayahs?.associateBy { it.number }.orEmpty()

            if (!quranComVerses.isNullOrEmpty()) {
                val lineBuckets = sortedMapOf<Int, MutableList<MushafWordCluster>>()
                val surahStarts = linkedMapOf<Int, Int>()

                val entities = quranComVerses.map { v ->
                    val parts = v.verseKey.split(':')
                    val surahNum = parts.getOrNull(0)?.toIntOrNull() ?: QuranMetadataCatalog.surahForPage(safePage).number
                    val numInSurah = if (v.verseNumber > 0) v.verseNumber else (parts.getOrNull(1)?.toIntOrNull() ?: 1)
                    val surahMeta = QuranMetadataCatalog.getSurahByNumber(surahNum)
                    val wordOnlyJoined = v.words
                        .filter { it.charTypeName != "end" }
                        .mapNotNull { (it.textUthmani ?: it.text)?.trim()?.takeIf { s -> s.isNotEmpty() } }
                        .joinToString(" ")
                    val rawUthmani = (v.textUthmani ?: wordOnlyJoined)
                        .replace('\n', ' ').replace('\r', ' ').trim()
                    val rawTajweedSource = tajweedByNumber[v.id]?.text ?: rawUthmani
                    val cleanTajweed = stripLeadingBismillahIfNeeded(
                        text = rawTajweedSource,
                        surahNumber = surahNum,
                        numberInSurah = numInSurah,
                        isTajweed = true
                    )

                    val actualWords = v.words.filter { it.charTypeName == "word" }
                    val tjWords = ArabicTextUtils.splitTajweedIntoWords(cleanTajweed)
                    val matchTj = tjWords.size == actualWords.size
                    var tjIdx = 0

                    for (w in v.words) {
                        val ln = w.lineNumber.coerceAtLeast(1)
                        val bucket = lineBuckets.getOrPut(ln) { mutableListOf() }
                        when (w.charTypeName) {
                            "end" -> {
                                if (bucket.isNotEmpty()) {
                                    val last = bucket.removeAt(bucket.lastIndex)
                                    bucket.add(
                                        last.copy(
                                            endAyahNumber = numInSurah,
                                            endGlobalNumber = v.id
                                        )
                                    )
                                } else {
                                    bucket.add(
                                        MushafWordCluster(
                                            globalNumber = v.id,
                                            surahNumber = surahNum,
                                            numberInSurah = numInSurah,
                                            text = "",
                                            tajweedText = "",
                                            endAyahNumber = numInSurah,
                                            endGlobalNumber = v.id
                                        )
                                    )
                                }
                            }
                            "pause" -> {
                                val pauseTxt = (w.textUthmani ?: w.text).orEmpty().trim()
                                if (pauseTxt.isNotEmpty() && bucket.isNotEmpty()) {
                                    val last = bucket.removeAt(bucket.lastIndex)
                                    bucket.add(
                                        last.copy(
                                            text = "${last.text}\u00A0$pauseTxt",
                                            tajweedText = "${last.tajweedText}\u00A0$pauseTxt"
                                        )
                                    )
                                }
                            }
                            else -> {
                                if (numInSurah == 1 && !surahStarts.containsKey(surahNum)) {
                                    surahStarts[surahNum] = ln
                                }
                                val wordTxt = (w.textUthmani ?: w.text).orEmpty().trim()
                                val tjTxt = if (matchTj) tjWords.getOrElse(tjIdx) { wordTxt } else wordTxt
                                tjIdx++
                                if (wordTxt.isNotEmpty()) {
                                    bucket.add(
                                        MushafWordCluster(
                                            globalNumber = v.id,
                                            surahNumber = surahNum,
                                            numberInSurah = numInSurah,
                                            text = wordTxt,
                                            tajweedText = tjTxt
                                        )
                                    )
                                }
                            }
                        }
                    }

                    CachedAyahEntity(
                        globalNumber = v.id,
                        surahNumber = surahNum,
                        surahName = "سُورَةُ ${surahMeta.arabicName}",
                        numberInSurah = numInSurah,
                        pageNumber = safePage,
                        juzNumber = v.juzNumber,
                        hizbQuarter = ((v.hizbNumber - 1) * 4) + 1,
                        uthmaniText = rawUthmani,
                        tajweedText = cleanTajweed,
                        cleanText = ArabicTextUtils.normalizeArabic(rawUthmani),
                        isSajda = false
                    )
                }

                val lines = lineBuckets.entries
                    .filter { it.value.isNotEmpty() }
                    .map { MushafLineItem(lineNumber = it.key, clusters = it.value.toList()) }

                if (entities.isNotEmpty()) {
                    dao.insertAyahs(entities)
                }
                if (lines.isNotEmpty()) {
                    dao.insertPageLines(
                        CachedPageLinesEntity(
                            pageNumber = safePage,
                            linesJson = linesListAdapter.toJson(lines),
                            surahStartsJson = surahStartsAdapter.toJson(surahStarts)
                        )
                    )
                }

                Result.success(
                    buildPageData(
                        pageNumber = safePage,
                        ayahs = entities.map { it.toModel() },
                        isFromCache = false,
                        lines = lines,
                        surahStarts = surahStarts
                    )
                )
            } else {
                // Fallback to AlQuran Cloud if Quran.com is unavailable
                val uthmaniResp = api.getUthmaniPage(safePage)
                val entities = uthmaniResp.data.ayahs.map { dto ->
                    val rawUthmani = stripLeadingBismillahIfNeeded(
                        text = dto.text,
                        surahNumber = dto.surah.number,
                        numberInSurah = dto.numberInSurah,
                        isTajweed = false
                    )
                    val rawTajweedSource = tajweedByNumber[dto.number]?.text ?: dto.text
                    val cleanTajweed = stripLeadingBismillahIfNeeded(
                        text = rawTajweedSource,
                        surahNumber = dto.surah.number,
                        numberInSurah = dto.numberInSurah,
                        isTajweed = true
                    )

                    CachedAyahEntity(
                        globalNumber = dto.number,
                        surahNumber = dto.surah.number,
                        surahName = dto.surah.name,
                        numberInSurah = dto.numberInSurah,
                        pageNumber = dto.page,
                        juzNumber = dto.juz,
                        hizbQuarter = dto.hizbQuarter,
                        uthmaniText = rawUthmani,
                        tajweedText = cleanTajweed,
                        cleanText = ArabicTextUtils.normalizeArabic(rawUthmani),
                        isSajda = dto.sajda
                    )
                }

                if (entities.isNotEmpty()) {
                    dao.insertAyahs(entities)
                }

                val models = entities.map { it.toModel() }
                val (synthLines, synthStarts) = buildSyntheticLinesFromAyahs(models)
                Result.success(
                    buildPageData(
                        pageNumber = safePage,
                        ayahs = models,
                        isFromCache = false,
                        lines = synthLines,
                        surahStarts = synthStarts
                    )
                )
            }
        } catch (t: Throwable) {
            if (cached.isNotEmpty()) {
                val models = cached.map { it.toModel() }
                val (synthLines, synthStarts) = buildSyntheticLinesFromAyahs(models)
                Result.success(
                    buildPageData(
                        pageNumber = safePage,
                        ayahs = models,
                        isFromCache = true,
                        lines = synthLines,
                        surahStarts = synthStarts
                    )
                )
            } else {
                val seed = QuranMetadataCatalog.getSeedPage(safePage)
                if (seed != null) {
                    val (synthLines, synthStarts) = buildSyntheticLinesFromAyahs(seed.ayahs)
                    Result.success(seed.copy(lines = synthLines, surahStarts = synthStarts))
                } else {
                    Result.failure(t)
                }
            }
        }
    }

    private suspend fun fetchAllQuranComPageVerses(page: Int): List<QuranComVerseDto> {
        val all = mutableListOf<QuranComVerseDto>()
        var paginationPage: Int? = 1
        while (paginationPage != null) {
            val resp = quranComApi.getVersesByPage(page = page, paginationPage = paginationPage)
            all.addAll(resp.verses)
            paginationPage = resp.pagination?.nextPage
        }
        return all
    }

    private fun buildSyntheticLinesFromAyahs(ayahs: List<AyahItem>): Pair<List<MushafLineItem>, Map<Int, Int>> {
        val lines = mutableListOf<MushafLineItem>()
        val surahStarts = linkedMapOf<Int, Int>()
        var curLine = 1
        var curClusters = mutableListOf<MushafWordCluster>()
        fun flushLine() {
            if (curClusters.isNotEmpty()) {
                lines.add(MushafLineItem(lineNumber = curLine++, clusters = curClusters.toList()))
                curClusters = mutableListOf()
            }
        }
        for (ayah in ayahs) {
            if (ayah.numberInSurah == 1 && !surahStarts.containsKey(ayah.surahNumber)) {
                flushLine()
                surahStarts[ayah.surahNumber] = curLine
            }
            val words = ayah.uthmaniText.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
            val tjWords = ArabicTextUtils.splitTajweedIntoWords(ayah.tajweedText)
            val matchTj = tjWords.size == words.size
            words.forEachIndexed { idx, w ->
                val isLast = idx == words.lastIndex
                curClusters.add(
                    MushafWordCluster(
                        globalNumber = ayah.globalNumber,
                        surahNumber = ayah.surahNumber,
                        numberInSurah = ayah.numberInSurah,
                        text = w,
                        tajweedText = if (matchTj) tjWords[idx] else w,
                        endAyahNumber = if (isLast) ayah.numberInSurah else null,
                        endGlobalNumber = if (isLast) ayah.globalNumber else null
                    )
                )
                if (curClusters.size >= 7) flushLine()
            }
        }
        flushLine()
        return lines to surahStarts
    }

    suspend fun prefetchPage(pageNumber: Int) {
        if (pageNumber !in 1..QuranMetadataCatalog.TOTAL_PAGES) return
        val cached = dao.getAyahsByPage(pageNumber)
        if (cached.isNotEmpty()) return
        runCatching { getPage(pageNumber) }
    }

    suspend fun getTafsir(surahNumber: Int, ayahNumber: Int): Result<String> {
        val key = "$surahNumber:$ayahNumber"
        val cached = dao.getTafsir(key)
        if (cached != null && cached.text.isNotBlank()) {
            return Result.success(cached.text)
        }
        return try {
            val resp = api.getAyahTafsir(key)
            val text = resp.data.text.trim()
            if (text.isNotBlank()) {
                dao.insertTafsir(
                    CachedTafsirEntity(
                        ayahKey = key,
                        text = text,
                        sourceName = "التفسير الميسر"
                    )
                )
            }
            Result.success(text)
        } catch (t: Throwable) {
            Result.failure(t)
        }
    }

    /**
     * Fetches & caches Al-Tafsir Al-Muyassar for all ayahs on [pageNumber] in a single request.
     * Keyed by Ayah globalNumber.
     */
    suspend fun getPageTafsirMap(pageNumber: Int, ayahs: List<AyahItem>): Result<Map<Int, String>> {
        if (ayahs.isEmpty()) return Result.success(emptyMap())

        val keys = ayahs.map { "${it.surahNumber}:${it.numberInSurah}" }
        val cachedList = dao.getTafsirsForKeys(keys).associateBy { it.ayahKey }
        if (cachedList.size >= ayahs.size) {
            val mapped = ayahs.associate { ayah ->
                val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
                ayah.globalNumber to (cachedList[key]?.text ?: "")
            }
            return Result.success(mapped)
        }

        return try {
            val resp = api.getMuyassarPage(pageNumber)
            val toInsert = resp.data.ayahs.map { dto ->
                CachedTafsirEntity(
                    ayahKey = "${dto.surah.number}:${dto.numberInSurah}",
                    text = dto.text.trim(),
                    sourceName = "التفسير الميسر"
                )
            }
            if (toInsert.isNotEmpty()) {
                dao.insertTafsirs(toInsert)
            }
            val resultMap = resp.data.ayahs.associate { it.number to it.text.trim() }
            Result.success(resultMap)
        } catch (t: Throwable) {
            if (cachedList.isNotEmpty()) {
                val partial = ayahs.associate { ayah ->
                    val key = "${ayah.surahNumber}:${ayah.numberInSurah}"
                    ayah.globalNumber to (cachedList[key]?.text ?: "")
                }
                Result.success(partial)
            } else {
                Result.failure(t)
            }
        }
    }

    suspend fun searchQuran(rawQuery: String): List<SearchResultItem> {
        val normalized = ArabicTextUtils.normalizeArabic(rawQuery)
        if (normalized.length < 2) return emptyList()

        val combined = LinkedHashMap<Int, SearchResultItem>()

        val localMatches = dao.searchCachedAyahs(normalized)
        for (entity in localMatches) {
            combined[entity.globalNumber] = SearchResultItem(
                globalAyahNumber = entity.globalNumber,
                surahNumber = entity.surahNumber,
                surahName = entity.surahName,
                ayahNumber = entity.numberInSurah,
                pageNumber = entity.pageNumber,
                text = entity.uthmaniText
            )
        }

        runCatching {
            val apiResp = api.searchQuran(normalized)
            for (match in apiResp.data.matches.take(40)) {
                if (!combined.containsKey(match.number)) {
                    val cachedEntity = dao.getAyahByGlobalNumber(match.number)
                    val resolvedPage = match.page
                        ?: cachedEntity?.pageNumber
                        ?: QuranMetadataCatalog.getSurahByNumber(match.surah.number).startPage
                    combined[match.number] = SearchResultItem(
                        globalAyahNumber = match.number,
                        surahNumber = match.surah.number,
                        surahName = match.surah.name,
                        ayahNumber = match.numberInSurah,
                        pageNumber = resolvedPage,
                        text = match.text
                    )
                }
            }
        }

        return combined.values.toList()
    }

    suspend fun resolveExactPageForAyah(globalAyahNumber: Int, fallbackPage: Int): Int {
        val cached = dao.getAyahByGlobalNumber(globalAyahNumber)
        if (cached != null) return cached.pageNumber
        return runCatching {
            api.getSingleAyah(globalAyahNumber.toString()).data.page
        }.getOrDefault(fallbackPage)
    }

    suspend fun resolvePageForSurahAyah(surahNumber: Int, ayahNumber: Int): Int? {
        val cached = dao.getAyahBySurahAndNumber(surahNumber, ayahNumber)
        if (cached != null) return cached.pageNumber
        return runCatching {
            api.getSingleAyah("$surahNumber:$ayahNumber").data.page
        }.getOrNull()
    }

    private fun buildPageData(
        pageNumber: Int,
        ayahs: List<AyahItem>,
        isFromCache: Boolean,
        lines: List<MushafLineItem> = emptyList(),
        surahStarts: Map<Int, Int> = emptyMap()
    ): MushafPageData {
        val firstAyah = ayahs.firstOrNull()
        val catalogSurah = QuranMetadataCatalog.surahForPage(pageNumber)
        val juz = firstAyah?.juzNumber ?: QuranMetadataCatalog.juzForPage(pageNumber).number
        val hizb = firstAyah?.let { ((it.hizbQuarter - 1) / 4) + 1 }
            ?: QuranMetadataCatalog.hizbForPage(pageNumber)
        return MushafPageData(
            pageNumber = pageNumber,
            ayahs = ayahs,
            primarySurahNumber = firstAyah?.surahNumber ?: catalogSurah.number,
            primarySurahName = firstAyah?.surahName ?: "سورة ${catalogSurah.arabicName}",
            juzNumber = juz,
            hizbNumber = hizb,
            isFromCache = isFromCache,
            lines = lines,
            surahStarts = surahStarts
        )
    }

    private fun stripLeadingBismillahIfNeeded(
        text: String,
        surahNumber: Int,
        numberInSurah: Int,
        isTajweed: Boolean
    ): String {
        if (numberInSurah != 1 || surahNumber == 1 || surahNumber == 9) {
            return text.trim()
        }

        val plainCheck = if (isTajweed) ArabicTextUtils.stripTajweedTags(text) else text
        val normalizedStart = ArabicTextUtils.normalizeArabic(plainCheck.take(65))
        if (!normalizedStart.startsWith("بسم الله الرحمن الرحيم")) {
            return text.trim()
        }

        var letterCount = 0
        val targetLetters = "بسماللهالرحمنالرحيم".length
        var i = 0
        while (i < text.length && letterCount < targetLetters) {
            val ch = text[i]
            if (isTajweed && ch == '[') {
                val inner = text.indexOf('[', i + 1)
                if (inner != -1 && inner - i <= 12) {
                    i = inner + 1
                    continue
                }
            }
            if (ch in '\u0621'..'\u064A' || ch == '\u0671') {
                letterCount++
            }
            i++
        }
        while (i < text.length) {
            val ch = text[i]
            val code = ch.code
            val isTrailingMark = (code in 0x064B..0x065F) ||
                (code == 0x0670) ||
                (ch == ']') ||
                ch.isWhitespace()
            if (isTrailingMark) {
                i++
            } else {
                break
            }
        }
        val remainder = text.substring(i).trim()
        return remainder.ifEmpty { text.trim() }
    }

    private fun CachedAyahEntity.toModel(): AyahItem = AyahItem(
        globalNumber = globalNumber,
        surahNumber = surahNumber,
        surahName = surahName,
        numberInSurah = numberInSurah,
        pageNumber = pageNumber,
        juzNumber = juzNumber,
        hizbQuarter = hizbQuarter,
        uthmaniText = uthmaniText,
        tajweedText = tajweedText,
        cleanText = cleanText,
        isSajda = isSajda
    )
}
