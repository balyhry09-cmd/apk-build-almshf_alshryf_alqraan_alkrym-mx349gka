package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioDownloadManager
import com.example.audio.RecitationPlayerController
import com.example.data.local.MushafDatabase
import com.example.data.local.MushafPreferences
import com.example.data.local.MushafSettings
import com.example.data.model.AudioDownloadState
import com.example.data.model.AyahItem
import com.example.data.model.AyahNoteItem
import com.example.data.model.AyahOfTheDay
import com.example.data.model.AyahOfTheDayCatalog
import com.example.data.model.BookmarkColor
import com.example.data.model.BookmarkItem
import com.example.data.model.DualDateDisplay
import com.example.data.model.KhatmahPlan
import com.example.data.model.PageUiState
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.RecitationConfig
import com.example.data.model.RecitationPlaybackState
import com.example.data.model.ReciterCatalog
import com.example.data.model.ReciterInfo
import com.example.data.model.SearchResultItem
import com.example.data.model.StarredAyahItem
import com.example.data.model.SurahMetadata
import com.example.data.model.TafsirUiState
import com.example.data.model.TasmeeSessionState
import com.example.data.model.TasmeeWordStatus
import com.example.data.remote.AlQuranCloudApi
import com.example.data.repository.MushafRepository
import com.example.reminder.KhatmahReminderScheduler
import com.example.share.ShareTarget
import com.example.tasmee.ContinuousArabicSpeechEngine
import com.example.tasmee.TasmeeMatcher
import com.example.ui.theme.MushafFrameStyle
import com.example.ui.theme.PaperThemeMode
import com.example.util.DualCalendarUtils
import com.example.util.MushafImageCache
import com.example.util.PageFlipSoundPlayer
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MushafViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MushafDatabase.getInstance(application)
    private val repository = MushafRepository(database.mushafDao(), AlQuranCloudApi.create())
    private val preferences = MushafPreferences(application)
    private val soundPlayer = PageFlipSoundPlayer()
    private val downloadManager = AudioDownloadManager(application)

    private val recitationController = RecitationPlayerController(
        downloadManager = downloadManager,
        onActiveAyahChanged = { surahNumber, ayahNumber ->
            onRecitedAyahProgressed(surahNumber, ayahNumber)
        }
    )

    private val speechEngine = ContinuousArabicSpeechEngine(
        context = application,
        onPartialTranscript = { text -> handleTasmeeSpeech(text, isFinal = false) },
        onFinalTranscript = { text -> handleTasmeeSpeech(text, isFinal = true) },
        onRmsChangedCallback = { rms ->
            _tasmeeState.update { it.copy(rmsLevel = rms) }
        },
        onFatalError = { errorMsg ->
            _tasmeeState.update {
                it.copy(isListening = false, sttErrorMessage = errorMsg)
            }
        }
    )

    val settings: StateFlow<MushafSettings> = preferences.settingsFlow
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = MushafSettings()
        )

    val bookmarks: StateFlow<List<BookmarkItem>> = repository.observeBookmarks()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val starredAyahs: StateFlow<List<StarredAyahItem>> = repository.observeStarredAyahs()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val ayahNotes: StateFlow<List<AyahNoteItem>> = repository.observeAyahNotes()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val khatmahPlan: StateFlow<KhatmahPlan?> = repository.observeKhatmahPlan()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = null
        )

    val ayahOfTheDay: AyahOfTheDay = AyahOfTheDayCatalog.forToday()
    val todayDualDates: DualDateDisplay = DualCalendarUtils.getTodayDualDates()

    val recitationState: StateFlow<RecitationPlaybackState> = recitationController.state
    val downloadState: StateFlow<AudioDownloadState> = downloadManager.downloadState
    val offlineVersionTick: StateFlow<Int> = downloadManager.offlineVersionTick

    private val _currentPage = MutableStateFlow(1)
    val currentPage: StateFlow<Int> = _currentPage.asStateFlow()

    private val _initialPageRestored = MutableStateFlow(false)
    val initialPageRestored: StateFlow<Boolean> = _initialPageRestored.asStateFlow()

    private val _pagesMap = MutableStateFlow<Map<Int, PageUiState>>(emptyMap())
    val pagesMap: StateFlow<Map<Int, PageUiState>> = _pagesMap.asStateFlow()

    private val _showChrome = MutableStateFlow(true)
    val showChrome: StateFlow<Boolean> = _showChrome.asStateFlow()

    private val _selectedAyah = MutableStateFlow<AyahItem?>(null)
    val selectedAyah: StateFlow<AyahItem?> = _selectedAyah.asStateFlow()

    private val _highlightedAyahGlobalNumber = MutableStateFlow<Int?>(null)
    val highlightedAyahGlobalNumber: StateFlow<Int?> = _highlightedAyahGlobalNumber.asStateFlow()

    private val _selectedSurahInfo = MutableStateFlow<SurahMetadata?>(null)
    val selectedSurahInfo: StateFlow<SurahMetadata?> = _selectedSurahInfo.asStateFlow()

    private val _tafsirState = MutableStateFlow<TafsirUiState>(TafsirUiState.Idle)
    val tafsirState: StateFlow<TafsirUiState> = _tafsirState.asStateFlow()

    private val _showSettingsSheet = MutableStateFlow(false)
    val showSettingsSheet: StateFlow<Boolean> = _showSettingsSheet.asStateFlow()

    private val _showSearchSheet = MutableStateFlow(false)
    val showSearchSheet: StateFlow<Boolean> = _showSearchSheet.asStateFlow()

    private val _showTajweedLegend = MutableStateFlow(false)
    val showTajweedLegend: StateFlow<Boolean> = _showTajweedLegend.asStateFlow()

    private val _showReciterTeacherSheet = MutableStateFlow(false)
    val showReciterTeacherSheet: StateFlow<Boolean> = _showReciterTeacherSheet.asStateFlow()

    private val _showTadabburSheet = MutableStateFlow(false)
    val showTadabburSheet: StateFlow<Boolean> = _showTadabburSheet.asStateFlow()

    private val _tadabburInitialTab = MutableStateFlow(0)
    val tadabburInitialTab: StateFlow<Int> = _tadabburInitialTab.asStateFlow()

    private val _showAyahOfDayBanner = MutableStateFlow(true)
    val showAyahOfDayBanner: StateFlow<Boolean> = _showAyahOfDayBanner.asStateFlow()

    private val _isSequentialTafsirMode = MutableStateFlow(false)
    val isSequentialTafsirMode: StateFlow<Boolean> = _isSequentialTafsirMode.asStateFlow()

    private val _pageTafsirMap = MutableStateFlow<Map<Int, Map<Int, String>>>(emptyMap())
    val pageTafsirMap: StateFlow<Map<Int, Map<Int, String>>> = _pageTafsirMap.asStateFlow()

    private val _pageTafsirLoading = MutableStateFlow<Set<Int>>(emptySet())
    val pageTafsirLoading: StateFlow<Set<Int>> = _pageTafsirLoading.asStateFlow()

    private val _shareTarget = MutableStateFlow<ShareTarget?>(null)
    val shareTarget: StateFlow<ShareTarget?> = _shareTarget.asStateFlow()

    private val _shareTafsirText = MutableStateFlow<String?>(null)
    val shareTafsirText: StateFlow<String?> = _shareTafsirText.asStateFlow()

    private val _isShareTafsirLoading = MutableStateFlow(false)
    val isShareTafsirLoading: StateFlow<Boolean> = _isShareTafsirLoading.asStateFlow()

    private val _tasmeeState = MutableStateFlow(TasmeeSessionState())
    val tasmeeState: StateFlow<TasmeeSessionState> = _tasmeeState.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _searchResults = MutableStateFlow<List<SearchResultItem>>(emptyList())
    val searchResults: StateFlow<List<SearchResultItem>> = _searchResults.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _navigateToPageRequest = MutableStateFlow<Int?>(null)
    val navigateToPageRequest: StateFlow<Int?> = _navigateToPageRequest.asStateFlow()

    private var searchJob: Job? = null
    private val activeLoads = mutableSetOf<Int>()
    private var utteranceConsumedWords = 0

    init {
        viewModelScope.launch {
            bookmarks.collect { list ->
                repository.updateBookmarkIdsCache(list.map { it.globalAyahNumber }.toSet())
            }
        }
        viewModelScope.launch {
            val saved = preferences.settingsFlow.first()
            _currentPage.value = saved.lastPage
            _initialPageRestored.value = true
            ensurePageLoaded(saved.lastPage)
            prefetchNeighbors(saved.lastPage)
        }
    }

    fun onPageSettled(page: Int, playSound: Boolean) {
        val safePage = page.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
        val changed = safePage != _currentPage.value
        _currentPage.value = safePage
        if (changed && playSound && settings.value.pageFlipSoundEnabled) {
            soundPlayer.playFlipSound()
        }
        viewModelScope.launch {
            preferences.saveLastPage(safePage)
        }
        ensurePageLoaded(safePage)
        prefetchNeighbors(safePage)

        if (_tasmeeState.value.isTasmeeMode && changed) {
            prepareTasmeePage(safePage)
        }
        if (_isSequentialTafsirMode.value) {
            loadPageTafsir(safePage)
        }
    }

    fun requestJumpToPage(page: Int, highlightAyahGlobalNumber: Int? = null) {
        val safePage = page.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
        _highlightedAyahGlobalNumber.value = highlightAyahGlobalNumber
        _navigateToPageRequest.value = safePage
        _showSearchSheet.value = false
        ensurePageLoaded(safePage)
        prefetchNeighbors(safePage)
    }

    fun consumeNavigationRequest() {
        _navigateToPageRequest.value = null
    }

    fun jumpToSearchResult(result: SearchResultItem) {
        viewModelScope.launch {
            val exactPage = repository.resolveExactPageForAyah(
                globalAyahNumber = result.globalAyahNumber,
                fallbackPage = result.pageNumber
            )
            requestJumpToPage(exactPage, highlightAyahGlobalNumber = result.globalAyahNumber)
        }
    }

    fun ensurePageLoaded(page: Int) {
        val safePage = page.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
        val existing = _pagesMap.value[safePage]
        if (existing is PageUiState.Ready) return
        if (!activeLoads.add(safePage)) return

        _pagesMap.update { it + (safePage to PageUiState.Loading) }
        viewModelScope.launch {
            val result = repository.getPage(safePage)
            activeLoads.remove(safePage)
            _pagesMap.update { current ->
                val newState = result.fold(
                    onSuccess = { PageUiState.Ready(it) },
                    onFailure = { PageUiState.Error("تعذر تحميل الصفحة. تأكد من الاتصال بالإنترنت.", safePage) }
                )
                current + (safePage to newState)
            }
            if (_tasmeeState.value.isTasmeeMode && _tasmeeState.value.pageNumber == safePage) {
                prepareTasmeePage(safePage)
            }
            if (_isSequentialTafsirMode.value && _currentPage.value == safePage) {
                loadPageTafsir(safePage)
            }
        }
    }

    fun retryPage(page: Int) {
        _pagesMap.update { it - page }
        activeLoads.remove(page)
        ensurePageLoaded(page)
    }

    private fun prefetchNeighbors(
        centerPage: Int,
        tajweedOverride: Boolean? = null
    ) {
        val tajweedMode = tajweedOverride ?: settings.value.tajweedEnabled
        val app = getApplication<Application>()
        viewModelScope.launch {
            listOf(centerPage + 1, centerPage - 1, centerPage + 2, centerPage - 2).forEach { target ->
                if (target in 1..QuranMetadataCatalog.TOTAL_PAGES) {
                    MushafImageCache.prefetchPageImage(app, target, tajweedMode)
                    repository.prefetchPage(target)
                    val existing = _pagesMap.value[target]
                    if (existing !is PageUiState.Ready) {
                        ensurePageLoaded(target)
                    } else if (!_pageTafsirMap.value.containsKey(target)) {
                        runCatching {
                            repository.getPageTafsirMap(target, existing.pageData.ayahs).onSuccess { map ->
                                _pageTafsirMap.update { it + (target to map) }
                            }
                        }
                    }
                }
            }
        }
    }

    /** Single tap toggles top & bottom overlay bars ONLY — never selects an ayah. */
    fun toggleChromeVisibility() {
        _showChrome.update { !it }
    }

    fun onAyahLongPressed(ayah: AyahItem) {
        _selectedAyah.value = ayah
        _highlightedAyahGlobalNumber.value = ayah.globalNumber
        _tafsirState.value = TafsirUiState.Idle
    }

    fun dismissSelectedAyah() {
        _selectedAyah.value = null
        _tafsirState.value = TafsirUiState.Idle
    }

    fun loadTafsirForSelectedAyah() {
        val ayah = _selectedAyah.value ?: return
        _tafsirState.value = TafsirUiState.Loading
        viewModelScope.launch {
            val result = repository.getTafsir(ayah.surahNumber, ayah.numberInSurah)
            _tafsirState.value = result.fold(
                onSuccess = { TafsirUiState.Ready(it) },
                onFailure = { TafsirUiState.Error("تعذر تحميل التفسير حالياً. تحقق من الاتصال بالشبكة.") }
            )
        }
    }

    fun toggleBookmarkForAyah(ayah: AyahItem) {
        viewModelScope.launch {
            repository.toggleBookmark(ayah)
        }
    }

    fun setColoredBookmark(ayah: AyahItem, color: BookmarkColor) {
        viewModelScope.launch {
            repository.setColoredBookmark(ayah, color)
        }
    }

    fun removeBookmark(globalAyahNumber: Int) {
        viewModelScope.launch {
            repository.removeBookmark(globalAyahNumber)
        }
    }

    fun toggleStarForAyah(ayah: AyahItem) {
        viewModelScope.launch {
            val currentlyStarred = starredAyahs.value.any { it.globalAyahNumber == ayah.globalNumber }
            repository.setStarred(ayah, !currentlyStarred)
        }
    }

    fun removeStarred(globalAyahNumber: Int) {
        viewModelScope.launch {
            repository.removeStarred(globalAyahNumber)
        }
    }

    fun saveNoteForAyah(ayah: AyahItem, noteText: String) {
        viewModelScope.launch {
            repository.saveNote(ayah, noteText)
        }
    }

    fun deleteNote(globalAyahNumber: Int) {
        viewModelScope.launch {
            repository.deleteNote(globalAyahNumber)
        }
    }

    // --- Sequential Reading & Tafsir Mode + Tadabbur & Khatmah Hub ---

    fun toggleSequentialTafsirMode() {
        val next = !_isSequentialTafsirMode.value
        _isSequentialTafsirMode.value = next
        if (next) {
            loadPageTafsir(_currentPage.value)
        }
    }

    fun exitSequentialTafsirMode() {
        _isSequentialTafsirMode.value = false
    }

    fun loadPageTafsir(pageNumber: Int) {
        val safePage = pageNumber.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
        if (_pageTafsirMap.value.containsKey(safePage)) return
        val ayahs = (_pagesMap.value[safePage] as? PageUiState.Ready)?.pageData?.ayahs ?: return
        if (_pageTafsirLoading.value.contains(safePage)) return

        _pageTafsirLoading.update { it + safePage }
        viewModelScope.launch {
            val result = repository.getPageTafsirMap(safePage, ayahs)
            _pageTafsirLoading.update { it - safePage }
            result.onSuccess { map ->
                _pageTafsirMap.update { it + (safePage to map) }
            }
        }
    }

    fun openTadabburSheet(tabIndex: Int = 0) {
        _tadabburInitialTab.value = tabIndex
        _showTadabburSheet.value = true
    }

    fun dismissTadabburSheet() {
        _showTadabburSheet.value = false
    }

    fun dismissAyahOfDayBanner() {
        _showAyahOfDayBanner.value = false
    }

    // --- Professional Share System (Formatted Text + 10-Template Image Studio) ---

    fun openShareSheetForAyah(ayah: AyahItem) {
        val surahName = QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber).arabicName
        val preloaded = (_tafsirState.value as? TafsirUiState.Ready)
            ?.takeIf { _selectedAyah.value?.globalNumber == ayah.globalNumber }
            ?.text
            ?: _pageTafsirMap.value[ayah.pageNumber]?.get(ayah.globalNumber)

        _shareTafsirText.value = preloaded
        _isShareTafsirLoading.value = false
        _shareTarget.value = ShareTarget.Ayah(
            ayah = ayah,
            surahDisplayName = surahName,
            cachedTafsir = preloaded
        )
        if (preloaded.isNullOrBlank()) {
            fetchShareTafsirIfNeeded(ayah)
        }
    }

    fun openShareSheetForSurah(surah: SurahMetadata) {
        _shareTafsirText.value = surah.virtue
        _isShareTafsirLoading.value = false
        _shareTarget.value = ShareTarget.SurahInfo(surah)
    }

    fun openShareSheetForAyahOfDay() {
        _shareTafsirText.value = ayahOfTheDay.muyassarNote
        _isShareTafsirLoading.value = false
        _shareTarget.value = ShareTarget.AyahOfDay(
            ayahOfTheDay = ayahOfTheDay,
            dualDates = todayDualDates
        )
    }

    fun fetchShareTafsirIfNeeded(ayah: AyahItem? = (_shareTarget.value as? ShareTarget.Ayah)?.ayah) {
        val targetAyah = ayah ?: return
        if (!_shareTafsirText.value.isNullOrBlank() || _isShareTafsirLoading.value) return
        _isShareTafsirLoading.value = true
        viewModelScope.launch {
            val result = repository.getTafsir(targetAyah.surahNumber, targetAyah.numberInSurah)
            _isShareTafsirLoading.value = false
            result.onSuccess { text ->
                _shareTafsirText.value = text
            }
        }
    }

    fun dismissShareSheet() {
        _shareTarget.value = null
        _isShareTafsirLoading.value = false
    }

    fun createOrUpdateKhatmahPlan(totalDays: Int, startPage: Int) {
        viewModelScope.launch {
            val existing = khatmahPlan.value
            val plan = KhatmahPlan(
                totalDays = totalDays.coerceIn(1, 365),
                startPage = startPage.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES),
                currentPage = startPage.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES),
                completedPages = 0,
                startDateMillis = System.currentTimeMillis(),
                reminderEnabled = existing?.reminderEnabled ?: false,
                reminderHour = existing?.reminderHour ?: 20,
                reminderMinute = existing?.reminderMinute ?: 0
            )
            repository.saveKhatmahPlan(plan)
        }
    }

    fun completeTodayWird() {
        viewModelScope.launch {
            val plan = khatmahPlan.value ?: return@launch
            val newCompleted = (plan.completedPages + plan.dailyPagesTarget)
                .coerceAtMost(plan.totalTargetPages)
            val nextCurrentPage = (plan.startPage + newCompleted)
                .coerceAtMost(QuranMetadataCatalog.TOTAL_PAGES)
            repository.saveKhatmahPlan(
                plan.copy(
                    completedPages = newCompleted,
                    currentPage = nextCurrentPage
                )
            )
        }
    }

    fun syncKhatmahToCurrentPage() {
        viewModelScope.launch {
            val plan = khatmahPlan.value ?: return@launch
            val readCount = (_currentPage.value - plan.startPage + 1)
                .coerceIn(0, plan.totalTargetPages)
            repository.saveKhatmahPlan(
                plan.copy(
                    completedPages = readCount,
                    currentPage = _currentPage.value
                )
            )
        }
    }

    fun updateKhatmahReminder(enabled: Boolean, hour: Int, minute: Int) {
        viewModelScope.launch {
            val base = khatmahPlan.value ?: KhatmahPlan()
            val updated = base.copy(
                reminderEnabled = enabled,
                reminderHour = hour.coerceIn(0, 23),
                reminderMinute = minute.coerceIn(0, 59)
            )
            repository.saveKhatmahPlan(updated)
            val app = getApplication<Application>()
            if (enabled) {
                KhatmahReminderScheduler.scheduleDailyReminder(app, updated.reminderHour, updated.reminderMinute)
            } else {
                KhatmahReminderScheduler.cancelDailyReminder(app)
            }
        }
    }

    fun openSurahInfo(surahNumber: Int) {
        _selectedSurahInfo.value = QuranMetadataCatalog.getSurahByNumber(surahNumber)
    }

    fun dismissSurahInfo() {
        _selectedSurahInfo.value = null
    }

    fun openSettingsSheet() {
        _showSettingsSheet.value = true
    }

    fun dismissSettingsSheet() {
        _showSettingsSheet.value = false
    }

    fun openSearchSheet() {
        _showSearchSheet.value = true
    }

    fun dismissSearchSheet() {
        _showSearchSheet.value = false
    }

    fun openTajweedLegend() {
        _showTajweedLegend.value = true
    }

    fun dismissTajweedLegend() {
        _showTajweedLegend.value = false
    }

    fun openReciterTeacherSheet() {
        _showReciterTeacherSheet.value = true
    }

    fun dismissReciterTeacherSheet() {
        _showReciterTeacherSheet.value = false
    }

    fun setPaperTheme(mode: PaperThemeMode) {
        viewModelScope.launch { preferences.setPaperTheme(mode) }
    }

    fun setFrameStyle(style: MushafFrameStyle) {
        viewModelScope.launch { preferences.setFrameStyle(style) }
    }

    fun toggleTajweed() {
        val next = !settings.value.tajweedEnabled
        viewModelScope.launch { preferences.setTajweedEnabled(next) }
        MushafImageCache.prefetchPageImage(getApplication(), _currentPage.value, next)
        prefetchNeighbors(_currentPage.value, tajweedOverride = next)
    }

    fun setTajweedEnabled(enabled: Boolean) {
        viewModelScope.launch { preferences.setTajweedEnabled(enabled) }
        MushafImageCache.prefetchPageImage(getApplication(), _currentPage.value, enabled)
        prefetchNeighbors(_currentPage.value, tajweedOverride = enabled)
    }

    fun toggleSound() {
        val next = !settings.value.pageFlipSoundEnabled
        viewModelScope.launch { preferences.setSoundEnabled(next) }
    }

    fun setFontSizeScale(scale: Float) {
        viewModelScope.launch { preferences.setFontSizeScale(scale) }
    }

    // --- Recitation Player & Teacher Mode ---

    fun selectReciter(reciterId: String) {
        viewModelScope.launch { preferences.setSelectedReciterId(reciterId) }
    }

    fun playFromAyah(ayah: AyahItem) {
        if (_tasmeeState.value.isTasmeeMode) {
            exitTasmeeMode()
        }
        val surah = QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber)
        val reciter = ReciterCatalog.getById(settings.value.selectedReciterId)
        _selectedAyah.value = null
        _highlightedAyahGlobalNumber.value = ayah.globalNumber
        recitationController.startRecitation(
            RecitationConfig(
                reciter = reciter,
                surahNumber = ayah.surahNumber,
                startAyah = ayah.numberInSurah,
                endAyah = surah.ayahCount,
                ayahRepeatCount = 1,
                rangeRepeatCount = 1
            )
        )
    }

    fun startTeacherRecitation(
        reciter: ReciterInfo,
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int,
        ayahRepeatCount: Int,
        rangeRepeatCount: Int
    ) {
        if (_tasmeeState.value.isTasmeeMode) {
            exitTasmeeMode()
        }
        selectReciter(reciter.id)
        _showReciterTeacherSheet.value = false
        recitationController.startRecitation(
            RecitationConfig(
                reciter = reciter,
                surahNumber = surahNumber,
                startAyah = startAyah,
                endAyah = endAyah,
                ayahRepeatCount = ayahRepeatCount,
                rangeRepeatCount = rangeRepeatCount
            )
        )
    }

    fun togglePlayPause() {
        recitationController.togglePlayPause()
    }

    fun nextRecitedAyah() {
        recitationController.nextAyah()
    }

    fun previousRecitedAyah() {
        recitationController.previousAyah()
    }

    fun stopRecitation() {
        recitationController.stop()
        _highlightedAyahGlobalNumber.value = null
    }

    fun downloadSurahOrRange(
        reciter: ReciterInfo,
        surahNumber: Int,
        startAyah: Int,
        endAyah: Int
    ) {
        downloadManager.downloadRange(reciter, surahNumber, startAyah, endAyah)
    }

    fun cancelDownload() {
        downloadManager.cancelDownload()
    }

    fun deleteSurahDownloads(reciterId: String, surahNumber: Int) {
        downloadManager.deleteSurahDownloads(reciterId, surahNumber)
    }

    fun countDownloadedInSurah(reciterId: String, surahNumber: Int): Int {
        return downloadManager.countDownloadedInSurah(reciterId, surahNumber)
    }

    fun isSurahFullyDownloaded(reciterId: String, surahNumber: Int): Boolean {
        return downloadManager.isSurahFullyDownloaded(reciterId, surahNumber)
    }

    private fun onRecitedAyahProgressed(surahNumber: Int, ayahNumber: Int) {
        viewModelScope.launch {
            // Check loaded pages first for immediate highlight
            val currentLoaded = (_pagesMap.value[_currentPage.value] as? PageUiState.Ready)?.pageData?.ayahs
            val matchedInCurrent = currentLoaded?.firstOrNull {
                it.surahNumber == surahNumber && it.numberInSurah == ayahNumber
            }
            if (matchedInCurrent != null) {
                _highlightedAyahGlobalNumber.value = matchedInCurrent.globalNumber
                return@launch
            }

            // Otherwise resolve page number and auto-turn the Mushaf to keep up with recitation
            val targetPage = repository.resolvePageForSurahAyah(surahNumber, ayahNumber)
            if (targetPage != null) {
                val pageResult = repository.getPage(targetPage)
                val targetAyah = pageResult.getOrNull()?.ayahs?.firstOrNull {
                    it.surahNumber == surahNumber && it.numberInSurah == ayahNumber
                }
                if (targetPage != _currentPage.value) {
                    requestJumpToPage(targetPage, highlightAyahGlobalNumber = targetAyah?.globalNumber)
                } else {
                    _highlightedAyahGlobalNumber.value = targetAyah?.globalNumber
                }
            }
        }
    }

    // --- Smart Tasmee' Mode (Hidden Text + Uninterrupted Arabic STT) ---

    fun enterTasmeeMode() {
        recitationController.stop()
        _selectedAyah.value = null
        _highlightedAyahGlobalNumber.value = null
        val page = _currentPage.value
        _tasmeeState.value = TasmeeSessionState(
            isTasmeeMode = true,
            pageNumber = page
        )
        prepareTasmeePage(page)
    }

    fun exitTasmeeMode() {
        speechEngine.stop()
        utteranceConsumedWords = 0
        _tasmeeState.value = TasmeeSessionState(isTasmeeMode = false)
    }

    fun prepareTasmeePage(pageNumber: Int) {
        val pageState = _pagesMap.value[pageNumber]
        val pageData = (pageState as? PageUiState.Ready)?.pageData
        if (pageData == null) {
            ensurePageLoaded(pageNumber)
            _tasmeeState.update {
                it.copy(
                    isTasmeeMode = true,
                    pageNumber = pageNumber,
                    words = emptyList(),
                    cursorIndex = 0
                )
            }
            return
        }

        utteranceConsumedWords = 0
        val wordSlots = TasmeeMatcher.buildWordSlotsForPage(pageData)
        val firstAyah = pageData.ayahs.firstOrNull()
        _tasmeeState.update {
            it.copy(
                isTasmeeMode = true,
                pageNumber = pageNumber,
                words = wordSlots,
                cursorIndex = 0,
                currentAyahNumber = firstAyah?.numberInSurah ?: 1,
                currentSurahNumber = firstAyah?.surahNumber ?: 1,
                liveTranscript = "",
                lastMistakeNotice = null,
                correctCount = 0,
                mistakeCount = 0,
                isPageCompleted = false,
                sttErrorMessage = null
            )
        }
    }

    fun isSpeechRecognitionAvailable(): Boolean = speechEngine.isAvailable()

    fun startTasmeeListening() {
        if (!speechEngine.isAvailable()) {
            _tasmeeState.update {
                it.copy(sttErrorMessage = "خدمة التعرف على الكلام غير متوفرة على هذا الجهاز.")
            }
            return
        }
        utteranceConsumedWords = 0
        _tasmeeState.update {
            it.copy(
                isListening = true,
                sttErrorMessage = null
            )
        }
        speechEngine.start()
    }

    fun stopTasmeeListening() {
        speechEngine.stop()
        utteranceConsumedWords = 0
        _tasmeeState.update {
            it.copy(isListening = false, rmsLevel = 0f)
        }
    }

    fun resetTasmeePage() {
        utteranceConsumedWords = 0
        prepareTasmeePage(_tasmeeState.value.pageNumber)
    }

    fun revealNextTasmeeHint() {
        _tasmeeState.update { state ->
            val cursor = state.cursorIndex
            if (cursor !in state.words.indices) return@update state
            val mutable = state.words.toMutableList()
            val slot = mutable[cursor]
            mutable[cursor] = slot.copy(status = TasmeeWordStatus.CORRECT, heardMistake = null)
            val nextCursor = (cursor + 1).coerceAtMost(mutable.size)
            val nextSlot = mutable.getOrNull(nextCursor)
            state.copy(
                words = mutable,
                cursorIndex = nextCursor,
                currentAyahNumber = nextSlot?.ayahNumberInSurah ?: state.currentAyahNumber,
                currentSurahNumber = nextSlot?.surahNumber ?: state.currentSurahNumber,
                correctCount = mutable.count { it.status == TasmeeWordStatus.CORRECT },
                isPageCompleted = nextCursor >= mutable.size
            )
        }
    }

    private fun handleTasmeeSpeech(transcript: String, isFinal: Boolean) {
        val state = _tasmeeState.value
        if (!state.isTasmeeMode || state.words.isEmpty()) return

        val result = TasmeeMatcher.processSpokenUtterance(
            slots = state.words,
            startCursor = state.cursorIndex,
            alreadyConsumedWordsInUtterance = utteranceConsumedWords,
            spokenText = transcript,
            isFinal = isFinal
        )

        utteranceConsumedWords = if (isFinal) 0 else result.matchedInUtterance
        val nextSlot = result.updatedSlots.getOrNull(result.newCursor)
        val completed = result.newCursor >= result.updatedSlots.size

        _tasmeeState.update { current ->
            current.copy(
                words = result.updatedSlots,
                cursorIndex = result.newCursor,
                currentAyahNumber = nextSlot?.ayahNumberInSurah ?: current.currentAyahNumber,
                currentSurahNumber = nextSlot?.surahNumber ?: current.currentSurahNumber,
                liveTranscript = transcript,
                lastMistakeNotice = result.lastMistakeNotice ?: current.lastMistakeNotice,
                correctCount = result.updatedSlots.count { it.status == TasmeeWordStatus.CORRECT },
                mistakeCount = result.updatedSlots.count { it.status == TasmeeWordStatus.MISTAKE },
                isPageCompleted = completed
            )
        }
    }

    // --- Search ---

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        searchJob?.cancel()
        if (query.trim().length < 2) {
            _searchResults.value = emptyList()
            _isSearching.value = false
            return
        }
        searchJob = viewModelScope.launch {
            delay(350L)
            _isSearching.value = true
            val results = repository.searchQuran(query)
            _searchResults.value = results
            _isSearching.value = false
        }
    }

    override fun onCleared() {
        super.onCleared()
        recitationController.release()
        speechEngine.stop()
    }
}
