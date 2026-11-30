package com.example

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.model.AyahItem
import com.example.data.model.PageUiState
import com.example.data.model.QuranMetadataCatalog
import com.example.ui.components.AyahActionSheet
import com.example.ui.components.AyahOfTheDayBannerCard
import com.example.ui.components.BookFlipPager
import com.example.ui.components.CustomizationSheet
import com.example.ui.components.FloatingRecitationPlayerBar
import com.example.ui.components.MushafBottomBar
import com.example.ui.components.MushafTopBar
import com.example.ui.components.ProfessionalShareSheet
import com.example.ui.components.ReciterTeacherSheet
import com.example.ui.components.SearchAndIndexSheet
import com.example.ui.components.SequentialTafsirView
import com.example.ui.components.SurahInfoDialog
import com.example.ui.components.TadabburAndKhatmahSheet
import com.example.ui.components.TajweedLegendDialog
import com.example.ui.components.TasmeeModeView
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafTheme
import com.example.ui.viewmodel.MushafViewModel
import com.example.util.ArabicTextUtils
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MushafViewModel = viewModel()
            MushafRootApp(viewModel = viewModel)
        }
    }
}

@Composable
fun MushafRootApp(viewModel: MushafViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val currentPage by viewModel.currentPage.collectAsStateWithLifecycle()
    val initialPageRestored by viewModel.initialPageRestored.collectAsStateWithLifecycle()
    val pagesMap by viewModel.pagesMap.collectAsStateWithLifecycle()
    val showChrome by viewModel.showChrome.collectAsStateWithLifecycle()
    val selectedAyah by viewModel.selectedAyah.collectAsStateWithLifecycle()
    val highlightedAyahGlobalNumber by viewModel.highlightedAyahGlobalNumber.collectAsStateWithLifecycle()
    val selectedSurahInfo by viewModel.selectedSurahInfo.collectAsStateWithLifecycle()
    val tafsirState by viewModel.tafsirState.collectAsStateWithLifecycle()
    val showSettingsSheet by viewModel.showSettingsSheet.collectAsStateWithLifecycle()
    val showSearchSheet by viewModel.showSearchSheet.collectAsStateWithLifecycle()
    val showTajweedLegend by viewModel.showTajweedLegend.collectAsStateWithLifecycle()
    val showReciterTeacherSheet by viewModel.showReciterTeacherSheet.collectAsStateWithLifecycle()
    val recitationState by viewModel.recitationState.collectAsStateWithLifecycle()
    val downloadState by viewModel.downloadState.collectAsStateWithLifecycle()
    val offlineVersionTick by viewModel.offlineVersionTick.collectAsStateWithLifecycle()
    val tasmeeState by viewModel.tasmeeState.collectAsStateWithLifecycle()
    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()
    val isSearching by viewModel.isSearching.collectAsStateWithLifecycle()
    val bookmarks by viewModel.bookmarks.collectAsStateWithLifecycle()
    val starredAyahs by viewModel.starredAyahs.collectAsStateWithLifecycle()
    val ayahNotes by viewModel.ayahNotes.collectAsStateWithLifecycle()
    val khatmahPlan by viewModel.khatmahPlan.collectAsStateWithLifecycle()
    val showTadabburSheet by viewModel.showTadabburSheet.collectAsStateWithLifecycle()
    val tadabburInitialTab by viewModel.tadabburInitialTab.collectAsStateWithLifecycle()
    val showAyahOfDayBanner by viewModel.showAyahOfDayBanner.collectAsStateWithLifecycle()
    val isSequentialTafsirMode by viewModel.isSequentialTafsirMode.collectAsStateWithLifecycle()
    val pageTafsirMap by viewModel.pageTafsirMap.collectAsStateWithLifecycle()
    val pageTafsirLoading by viewModel.pageTafsirLoading.collectAsStateWithLifecycle()
    val shareTarget by viewModel.shareTarget.collectAsStateWithLifecycle()
    val shareTafsirText by viewModel.shareTafsirText.collectAsStateWithLifecycle()
    val isShareTafsirLoading by viewModel.isShareTafsirLoading.collectAsStateWithLifecycle()
    val navigateToPageRequest by viewModel.navigateToPageRequest.collectAsStateWithLifecycle()

    val bookmarksByAyah = remember(bookmarks) { bookmarks.associateBy { it.globalAyahNumber } }
    val starredAyahIds = remember(starredAyahs) { starredAyahs.map { it.globalAyahNumber }.toSet() }
    val notesByAyah = remember(ayahNotes) { ayahNotes.associateBy { it.globalAyahNumber } }
    val notedAyahIds = remember(notesByAyah) { notesByAyah.keys }

    MushafTheme(paperMode = settings.paperTheme) {
        val colors = LocalMushafColors.current
        val context = LocalContext.current
        val view = LocalView.current
        val scope = rememberCoroutineScope()
        val snackbarHostState = remember { SnackbarHostState() }

        // Keep system status/nav bar icon luminance synchronized with active paper theme
        if (!view.isInEditMode) {
            SideEffect {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !colors.isDark
                    controller.isAppearanceLightNavigationBars = !colors.isDark
                }
            }
        }

        val pagerState = rememberPagerState(
            initialPage = (currentPage - 1).coerceIn(0, QuranMetadataCatalog.TOTAL_PAGES - 1),
            pageCount = { QuranMetadataCatalog.TOTAL_PAGES }
        )

        // Restore last saved reading page once DataStore loads
        LaunchedEffect(initialPageRestored) {
            if (initialPageRestored) {
                val targetIndex = (currentPage - 1).coerceIn(0, QuranMetadataCatalog.TOTAL_PAGES - 1)
                if (pagerState.currentPage != targetIndex) {
                    pagerState.scrollToPage(targetIndex)
                }
            }
        }

        // Sync settled page changes -> ViewModel + page flip sound
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.settledPage }
                .distinctUntilChanged()
                .collect { settledIndex ->
                    if (initialPageRestored) {
                        viewModel.onPageSettled(page = settledIndex + 1, playSound = true)
                    }
                }
        }

        // Programmatic page jumps (Slider, Search, Surah, Juz, Page Jump, Audio Auto-Page-Turn)
        LaunchedEffect(navigateToPageRequest) {
            val requestedPage = navigateToPageRequest ?: return@LaunchedEffect
            val targetIndex = (requestedPage - 1).coerceIn(0, QuranMetadataCatalog.TOTAL_PAGES - 1)
            val distance = kotlin.math.abs(pagerState.currentPage - targetIndex)
            if (distance <= 2) {
                pagerState.animateScrollToPage(targetIndex)
            } else {
                pagerState.scrollToPage(targetIndex)
                viewModel.onPageSettled(page = requestedPage, playSound = true)
            }
            viewModel.consumeNavigationRequest()
        }

        BackHandler(
            enabled = tasmeeState.isTasmeeMode ||
                isSequentialTafsirMode ||
                shareTarget != null ||
                showTadabburSheet ||
                showReciterTeacherSheet ||
                selectedAyah != null ||
                selectedSurahInfo != null ||
                showSettingsSheet ||
                showSearchSheet ||
                showTajweedLegend
        ) {
            when {
                shareTarget != null -> viewModel.dismissShareSheet()
                showTajweedLegend -> viewModel.dismissTajweedLegend()
                showReciterTeacherSheet -> viewModel.dismissReciterTeacherSheet()
                showTadabburSheet -> viewModel.dismissTadabburSheet()
                selectedAyah != null -> viewModel.dismissSelectedAyah()
                selectedSurahInfo != null -> viewModel.dismissSurahInfo()
                showSettingsSheet -> viewModel.dismissSettingsSheet()
                showSearchSheet -> viewModel.dismissSearchSheet()
                tasmeeState.isTasmeeMode -> viewModel.exitTasmeeMode()
                isSequentialTafsirMode -> viewModel.exitSequentialTafsirMode()
            }
        }

        if (tasmeeState.isTasmeeMode) {
            TasmeeModeView(
                state = tasmeeState,
                pageState = pagesMap[tasmeeState.pageNumber] ?: PageUiState.Loading,
                frameStyle = settings.frameStyle,
                tajweedEnabled = settings.tajweedEnabled,
                onRetryPage = { page -> viewModel.retryPage(page) },
                onStartListening = { viewModel.startTasmeeListening() },
                onStopListening = { viewModel.stopTasmeeListening() },
                onResetPage = { viewModel.resetTasmeePage() },
                onRevealHint = { viewModel.revealNextTasmeeHint() },
                onNextPage = {
                    val nextPage = (tasmeeState.pageNumber + 1).coerceAtMost(QuranMetadataCatalog.TOTAL_PAGES)
                    viewModel.requestJumpToPage(nextPage)
                    viewModel.prepareTasmeePage(nextPage)
                },
                onExit = { viewModel.exitTasmeeMode() }
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(colors.paperBackground)
            ) {
                val edgeToEdgeModifier = Modifier.fillMaxSize()

                if (isSequentialTafsirMode) {
                    SequentialTafsirView(
                        pageNumber = currentPage,
                        pageState = pagesMap[currentPage] ?: PageUiState.Loading,
                        frameStyle = settings.frameStyle,
                        tajweedEnabled = settings.tajweedEnabled,
                        fontSizeScale = 1.0f,
                        highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                        pageTafsirMap = pageTafsirMap[currentPage] ?: emptyMap(),
                        isTafsirLoading = currentPage in pageTafsirLoading,
                        bookmarksByAyah = bookmarksByAyah,
                        starredAyahIds = starredAyahIds,
                        notedAyahIds = notedAyahIds,
                        showChrome = showChrome,
                        onEnsurePageLoaded = { page -> viewModel.ensurePageLoaded(page) },
                        onLoadPageTafsir = { page -> viewModel.loadPageTafsir(page) },
                        onSingleTap = { viewModel.toggleChromeVisibility() },
                        onAyahLongPress = { ayah -> viewModel.onAyahLongPressed(ayah) },
                        onSurahLongPress = { surahNum -> viewModel.openSurahInfo(surahNum) },
                        onPrevPage = {
                            if (currentPage > 1) viewModel.requestJumpToPage(currentPage - 1)
                        },
                        onNextPage = {
                            if (currentPage < QuranMetadataCatalog.TOTAL_PAGES) {
                                viewModel.requestJumpToPage(currentPage + 1)
                            }
                        },
                        onExitSequentialMode = { viewModel.exitSequentialTafsirMode() },
                        modifier = edgeToEdgeModifier
                    )
                } else {
                    // Full-screen Edge-to-Edge Mushaf Book Pager
                    BookFlipPager(
                        pagerState = pagerState,
                        pagesMap = pagesMap,
                        frameStyle = settings.frameStyle,
                        tajweedEnabled = settings.tajweedEnabled,
                        fontSizeScale = 1.0f,
                        highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                        bookmarksByAyah = bookmarksByAyah,
                        starredAyahIds = starredAyahIds,
                        notedAyahIds = notedAyahIds,
                        onEnsurePageLoaded = { page -> viewModel.ensurePageLoaded(page) },
                        onSingleTap = { viewModel.toggleChromeVisibility() },
                        onAyahLongPress = { ayah -> viewModel.onAyahLongPressed(ayah) },
                        onSurahLongPress = { surahNum -> viewModel.openSurahInfo(surahNum) },
                        onRetryPage = { page -> viewModel.retryPage(page) },
                        modifier = edgeToEdgeModifier
                    )
                }

                // Top Stack: Top Chrome Bar + Collapsible Ayah of the Day Card (never overlap)
                Column(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                ) {
                    MushafTopBar(
                        visible = showChrome,
                        currentPage = currentPage,
                        tajweedEnabled = settings.tajweedEnabled,
                        isRecitationActive = recitationState.isActive,
                        onToggleTajweed = { viewModel.toggleTajweed() },
                        onOpenTajweedLegend = { viewModel.openTajweedLegend() },
                        onOpenReciterTeacher = { viewModel.openReciterTeacherSheet() },
                        onOpenTasmee = { viewModel.enterTasmeeMode() },
                        onOpenSearch = { viewModel.openSearchSheet() },
                        onOpenSettings = { viewModel.openSettingsSheet() },
                        onLongPressSurah = { surahNum -> viewModel.openSurahInfo(surahNum) }
                    )

                    AnimatedVisibility(
                        visible = showChrome && showAyahOfDayBanner && !isSequentialTafsirMode,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Column {
                            Spacer(modifier = Modifier.height(6.dp))
                            AyahOfTheDayBannerCard(
                                ayahOfTheDay = viewModel.ayahOfTheDay,
                                dualDates = viewModel.todayDualDates,
                                onJumpToAyahPage = { targetPage -> viewModel.requestJumpToPage(targetPage) },
                                onOpenFullHub = { viewModel.openTadabburSheet(tabIndex = 0) },
                                onShareBanner = { viewModel.openShareSheetForAyahOfDay() },
                                onDismissBanner = { viewModel.dismissAyahOfDayBanner() }
                            )
                        }
                    }
                }

                // Bottom Stack: Floating Recitation Player + 604-page Slider Bar (never overlap!)
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                ) {
                    FloatingRecitationPlayerBar(
                        playbackState = recitationState,
                        onTogglePlayPause = { viewModel.togglePlayPause() },
                        onNextAyah = { viewModel.nextRecitedAyah() },
                        onPreviousAyah = { viewModel.previousRecitedAyah() },
                        onStop = { viewModel.stopRecitation() },
                        onOpenTeacherSheet = { viewModel.openReciterTeacherSheet() }
                    )

                    MushafBottomBar(
                        visible = showChrome,
                        currentPage = currentPage,
                        tajweedEnabled = settings.tajweedEnabled,
                        isSequentialTafsirMode = isSequentialTafsirMode,
                        onJumpToPage = { page -> viewModel.requestJumpToPage(page) },
                        onToggleSequentialTafsir = { viewModel.toggleSequentialTafsirMode() },
                        onOpenTadabburHub = { viewModel.openTadabburSheet(tabIndex = 0) },
                        onOpenIndex = { viewModel.openSearchSheet() },
                        onOpenTajweedLegend = { viewModel.openTajweedLegend() }
                    )
                }

                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(bottom = if (recitationState.isActive) 156.dp else 84.dp)
                )
            }
        }

        // Long-Press Ayah Action Menu + Colored Bookmarks + Star + Note + Tafsir + Listen
        selectedAyah?.let { ayah ->
            val activeBookmarkColor = bookmarksByAyah[ayah.globalNumber]?.color
            val isStarred = ayah.globalNumber in starredAyahIds
            val existingNote = notesByAyah[ayah.globalNumber]?.noteText

            AyahActionSheet(
                ayah = ayah,
                activeBookmarkColor = activeBookmarkColor,
                isStarred = isStarred,
                existingNote = existingNote,
                tafsirState = tafsirState,
                onDismiss = { viewModel.dismissSelectedAyah() },
                onListen = { targetAyah -> viewModel.playFromAyah(targetAyah) },
                onCopy = { targetAyah ->
                    copyAyahToClipboard(context, targetAyah)
                    viewModel.dismissSelectedAyah()
                    scope.launch { snackbarHostState.showSnackbar("تم نسخ الآية الكريمة") }
                },
                onShare = { targetAyah ->
                    viewModel.openShareSheetForAyah(targetAyah)
                    viewModel.dismissSelectedAyah()
                },
                onSelectBookmarkColor = { targetAyah, color ->
                    viewModel.setColoredBookmark(targetAyah, color)
                    scope.launch {
                        snackbarHostState.showSnackbar("تم حفظ الفاصل (${color.arabicLabel})")
                    }
                },
                onRemoveBookmark = { globalNum ->
                    viewModel.removeBookmark(globalNum)
                    scope.launch { snackbarHostState.showSnackbar("تمت إزالة الفاصل المرجعي") }
                },
                onToggleStar = { targetAyah ->
                    viewModel.toggleStarForAyah(targetAyah)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (isStarred) "تمت إزالة الآية من المفضلة" else "تم تمييز الآية بنجمة"
                        )
                    }
                },
                onSaveNote = { targetAyah, noteText ->
                    viewModel.saveNoteForAyah(targetAyah, noteText)
                    scope.launch { snackbarHostState.showSnackbar("تم حفظ الملاحظة الشخصية") }
                },
                onDeleteNote = { globalNum ->
                    viewModel.deleteNote(globalNum)
                    scope.launch { snackbarHostState.showSnackbar("تم حذف الملاحظة") }
                },
                onRequestTafsir = { viewModel.loadTafsirForSelectedAyah() }
            )
        }

        // Reciter & Teacher Mode Sheet (6 Reciters, Range Picker, Repeats, Offline Download)
        if (showReciterTeacherSheet) {
            val currentSurah = QuranMetadataCatalog.surahForPage(currentPage)
            val currentPageAyahs = (pagesMap[currentPage] as? PageUiState.Ready)?.pageData?.ayahs
            val sameSurahAyahs = currentPageAyahs?.filter { it.surahNumber == currentSurah.number }
            val pageRange = if (!sameSurahAyahs.isNullOrEmpty()) {
                sameSurahAyahs.first().numberInSurah to sameSurahAyahs.last().numberInSurah
            } else {
                null
            }

            ReciterTeacherSheet(
                currentSurahNumber = currentSurah.number,
                pageAyahRange = pageRange,
                selectedReciterId = settings.selectedReciterId,
                downloadState = downloadState,
                offlineVersionTick = offlineVersionTick,
                countDownloadedInSurah = { reciterId, surahNum ->
                    viewModel.countDownloadedInSurah(reciterId, surahNum)
                },
                onSelectReciter = { viewModel.selectReciter(it) },
                onStartRecitation = { reciter, surahNum, start, end, ayahRep, rangeRep ->
                    viewModel.startTeacherRecitation(reciter, surahNum, start, end, ayahRep, rangeRep)
                },
                onDownloadRange = { reciter, surahNum, start, end ->
                    viewModel.downloadSurahOrRange(reciter, surahNum, start, end)
                },
                onCancelDownload = { viewModel.cancelDownload() },
                onDeleteSurahDownloads = { reciterId, surahNum ->
                    viewModel.deleteSurahDownloads(reciterId, surahNum)
                },
                onDismiss = { viewModel.dismissReciterTeacherSheet() }
            )
        }

        // Long-Press Surah Info Card
        selectedSurahInfo?.let { surah ->
            SurahInfoDialog(
                surah = surah,
                onDismiss = { viewModel.dismissSurahInfo() },
                onShareSurahInfo = { targetSurah ->
                    viewModel.openShareSheetForSurah(targetSurah)
                    viewModel.dismissSurahInfo()
                },
                onJumpToSurah = { startPage ->
                    viewModel.dismissSurahInfo()
                    viewModel.requestJumpToPage(startPage)
                }
            )
        }

        // Paper Color, Frame Style, Font Size, Tajweed & Sound Settings
        if (showSettingsSheet) {
            CustomizationSheet(
                settings = settings,
                onDismiss = { viewModel.dismissSettingsSheet() },
                onSelectPaperTheme = { viewModel.setPaperTheme(it) },
                onSelectFrameStyle = { viewModel.setFrameStyle(it) },
                onToggleTajweed = { viewModel.setTajweedEnabled(it) },
                onOpenTajweedLegend = {
                    viewModel.dismissSettingsSheet()
                    viewModel.openTajweedLegend()
                },
                onToggleSound = { viewModel.toggleSound() },
                onFontScaleChange = { viewModel.setFontSizeScale(it) }
            )
        }

        // Simplified Tajweed Color Guide Dialog
        if (showTajweedLegend) {
            TajweedLegendDialog(onDismiss = { viewModel.dismissTajweedLegend() })
        }

        // Comprehensive Search & Index (Verse/Word, 114 Surahs, 30 Juz, 60 Hizb, Page, Bookmarks)
        if (showSearchSheet) {
            SearchAndIndexSheet(
                searchQuery = searchQuery,
                searchResults = searchResults,
                isSearching = isSearching,
                bookmarks = bookmarks,
                currentPage = currentPage,
                onQueryChange = { viewModel.updateSearchQuery(it) },
                onSelectSearchResult = { result -> viewModel.jumpToSearchResult(result) },
                onJumpToPage = { page -> viewModel.requestJumpToPage(page) },
                onLongPressSurah = { surahNum ->
                    viewModel.dismissSearchSheet()
                    viewModel.openSurahInfo(surahNum)
                },
                onRemoveBookmark = { globalNum -> viewModel.removeBookmark(globalNum) },
                onDismiss = { viewModel.dismissSearchSheet() }
            )
        }
        // Tadabbur, Colored Bookmarks, Starred Ayahs, Personal Notes, Ayah of Day & Daily Khatmah Hub
        if (showTadabburSheet) {
            TadabburAndKhatmahSheet(
                initialTab = tadabburInitialTab,
                currentPage = currentPage,
                ayahOfTheDay = viewModel.ayahOfTheDay,
                dualDates = viewModel.todayDualDates,
                khatmahPlan = khatmahPlan,
                bookmarks = bookmarks,
                starredAyahs = starredAyahs,
                ayahNotes = ayahNotes,
                onCreateOrUpdateKhatmah = { totalDays, startPage ->
                    viewModel.createOrUpdateKhatmahPlan(totalDays, startPage)
                    scope.launch { snackbarHostState.showSnackbar("تم حفظ خطة الختمة اليومية") }
                },
                onCompleteTodayWird = {
                    viewModel.completeTodayWird()
                    scope.launch { snackbarHostState.showSnackbar("تم تسجيل إتمام ورد اليوم، تقبّل الله") }
                },
                onSyncKhatmahToCurrentPage = {
                    viewModel.syncKhatmahToCurrentPage()
                    scope.launch { snackbarHostState.showSnackbar("تم تحديث تقدم الختمة إلى الصفحة الحالية") }
                },
                onUpdateKhatmahReminder = { enabled, hour, minute ->
                    viewModel.updateKhatmahReminder(enabled, hour, minute)
                    scope.launch {
                        snackbarHostState.showSnackbar(
                            if (enabled) "تم تفعيل التذكير اليومي للختمة" else "تم إيقاف التذكير اليومي"
                        )
                    }
                },
                onJumpToPage = { page, highlightAyah ->
                    viewModel.requestJumpToPage(page, highlightAyahGlobalNumber = highlightAyah)
                },
                onShareAyahOfDay = { _, _ ->
                    viewModel.openShareSheetForAyahOfDay()
                    viewModel.dismissTadabburSheet()
                },
                onRemoveBookmark = { globalNum -> viewModel.removeBookmark(globalNum) },
                onRemoveStarred = { globalNum -> viewModel.removeStarred(globalNum) },
                onEditNote = { noteItem, newText ->
                    viewModel.saveNoteForAyah(
                        AyahItem(
                            globalNumber = noteItem.globalAyahNumber,
                            surahNumber = noteItem.surahNumber,
                            surahName = noteItem.surahName,
                            numberInSurah = noteItem.ayahNumber,
                            pageNumber = noteItem.pageNumber,
                            juzNumber = QuranMetadataCatalog.juzForPage(noteItem.pageNumber).number,
                            hizbQuarter = 1,
                            uthmaniText = noteItem.ayahPreview,
                            tajweedText = noteItem.ayahPreview,
                            cleanText = noteItem.ayahPreview
                        ),
                        newText
                    )
                },
                onDeleteNote = { globalNum -> viewModel.deleteNote(globalNum) },
                onDismiss = { viewModel.dismissTadabburSheet() }
            )
        }

        // Professional Share Sheet (Formatted Text + 10-Template Designed Image Studio)
        shareTarget?.let { target ->
            ProfessionalShareSheet(
                target = target,
                resolvedTafsirText = shareTafsirText,
                isTafsirLoading = isShareTafsirLoading,
                onRequestTafsir = { viewModel.fetchShareTafsirIfNeeded() },
                onShowMessage = { msg ->
                    scope.launch { snackbarHostState.showSnackbar(msg) }
                },
                onDismiss = { viewModel.dismissShareSheet() }
            )
        }
    }
}

private fun copyAyahToClipboard(context: Context, ayah: AyahItem) {
    val surah = QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber)
    val formatted = "﴿${ayah.uthmaniText}﴾\n[سورة ${surah.arabicName}: الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}]"
    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    clipboard.setPrimaryClip(ClipData.newPlainText("Quran Ayah", formatted))
}
