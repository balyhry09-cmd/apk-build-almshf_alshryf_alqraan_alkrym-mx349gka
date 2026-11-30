package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImagePainter
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.AyahItem
import com.example.data.model.AyahOverlayRect
import com.example.data.model.BookmarkItem
import com.example.data.model.MushafPageData
import com.example.data.model.MushafPageImageUrls
import com.example.data.model.PageUiState
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.SurahBannerOverlayRect
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import com.example.util.ArabicTextUtils
import com.example.util.MushafImageCache
import com.example.util.MushafOverlayGeometry
import com.example.util.PageCropSpec
import kotlin.math.roundToInt

@Composable
fun MushafPageView(
    pageNumber: Int,
    pageState: PageUiState,
    frameStyle: MushafFrameStyle,
    tajweedEnabled: Boolean,
    @Suppress("UNUSED_PARAMETER") fontSizeScale: Float,
    highlightedAyahGlobalNumber: Int?,
    bookmarksByAyah: Map<Int, BookmarkItem>,
    starredAyahIds: Set<Int>,
    notedAyahIds: Set<Int>,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onSurahLongPress: (Int) -> Unit,
    onRetry: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val fallbackSurah = remember(pageNumber) { QuranMetadataCatalog.surahForPage(pageNumber) }
    val fallbackJuz = remember(pageNumber) { QuranMetadataCatalog.juzForPage(pageNumber) }
    val fallbackHizb = remember(pageNumber) { QuranMetadataCatalog.hizbForPage(pageNumber) }

    val pageData = (pageState as? PageUiState.Ready)?.pageData

    MushafOrnateFrame(
        frameStyle = frameStyle,
        edgeToEdgeContent = true,
        modifier = modifier
            .fillMaxSize()
            .pointerInput(pageNumber) {
                detectTapGestures(onTap = { onSingleTap() })
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val displaySurah = if (pageData != null) {
                QuranMetadataCatalog.getSurahByNumber(pageData.primarySurahNumber)
            } else {
                fallbackSurah
            }
            val displayJuz = pageData?.juzNumber ?: fallbackJuz.number
            val displayHizb = pageData?.hizbNumber ?: fallbackHizb

            PageTopHeaderRow(
                surahName = "سورة ${displaySurah.arabicName}",
                surahNumber = displaySurah.number,
                juzNumber = displayJuz,
                hizbNumber = displayHizb,
                onSingleTap = onSingleTap,
                onSurahLongPress = onSurahLongPress
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                MushafPngPageBody(
                    pageNumber = pageNumber,
                    pageData = pageData,
                    tajweedEnabled = tajweedEnabled,
                    highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                    bookmarksByAyah = bookmarksByAyah,
                    starredAyahIds = starredAyahIds,
                    notedAyahIds = notedAyahIds,
                    onSingleTap = onSingleTap,
                    onAyahLongPress = onAyahLongPress,
                    onSurahLongPress = onSurahLongPress,
                    onRetry = onRetry
                )
            }

            PageNumberMedallion(
                pageNumber = pageNumber,
                modifier = Modifier.padding(top = 0.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PageTopHeaderRow(
    surahName: String,
    surahNumber: Int,
    juzNumber: Int,
    hizbNumber: Int,
    onSingleTap: () -> Unit,
    onSurahLongPress: (Int) -> Unit
) {
    val colors = LocalMushafColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 0.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = surahName,
            fontFamily = AmiriClassicalFontFamily,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = colors.secondaryInk,
            modifier = Modifier
                .combinedClickable(
                    onClick = { onSingleTap() },
                    onLongClick = { onSurahLongPress(surahNumber) }
                )
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("page_header_surah_title")
        )

        Text(
            text = "الجزء ${ArabicTextUtils.toArabicDigits(juzNumber)} • الحزب ${ArabicTextUtils.toArabicDigits(hizbNumber)}",
            fontFamily = AmiriClassicalFontFamily,
            fontSize = 12.5.sp,
            color = colors.secondaryInk
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MushafPngPageBody(
    pageNumber: Int,
    pageData: MushafPageData?,
    tajweedEnabled: Boolean,
    highlightedAyahGlobalNumber: Int?,
    bookmarksByAyah: Map<Int, BookmarkItem>,
    starredAyahIds: Set<Int>,
    notedAyahIds: Set<Int>,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onSurahLongPress: (Int) -> Unit,
    onRetry: (Int) -> Unit
) {
    val colors = LocalMushafColors.current
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val urlCandidates = remember(pageNumber, tajweedEnabled) {
        MushafPageImageUrls.candidatesForPage(pageNumber, tajweedEnabled)
    }
    var candidateIndex by remember(pageNumber, tajweedEnabled) { mutableIntStateOf(0) }
    var reloadNonce by remember(pageNumber, tajweedEnabled) { mutableIntStateOf(0) }
    var intrinsicImageSize by remember(pageNumber, tajweedEnabled) { mutableStateOf<Size?>(null) }

    val activeUrl = urlCandidates[candidateIndex.coerceIn(0, urlCandidates.lastIndex)]
    val mushafImageLoader = remember(context) { MushafImageCache.getImageLoader(context) }
    val painter = rememberAsyncImagePainter(
        model = remember(activeUrl, reloadNonce) {
            ImageRequest.Builder(context)
                .data(activeUrl)
                .diskCachePolicy(CachePolicy.ENABLED)
                .memoryCachePolicy(CachePolicy.ENABLED)
                .networkCachePolicy(CachePolicy.ENABLED)
                .crossfade(160)
                .build()
        },
        imageLoader = mushafImageLoader
    )

    val painterState = painter.state
    LaunchedEffect(painterState, activeUrl) {
        if (painterState is AsyncImagePainter.State.Success) {
            val sz = painterState.painter.intrinsicSize
            if (sz.width > 1f && sz.height > 1f) {
                intrinsicImageSize = sz
            }
        } else if (painterState is AsyncImagePainter.State.Error &&
            painterState.result.request.data == activeUrl &&
            candidateIndex < urlCandidates.lastIndex
        ) {
            candidateIndex++
        }
    }

    val isTajweedImage = activeUrl.contains("tajweed", ignoreCase = true)
    val isLegacyBoxedTajweed = activeUrl.contains("ayat/tajweed", ignoreCase = true) ||
        activeUrl.contains("safahat_tajweed", ignoreCase = true)
    val isAndroidQuranFallback = activeUrl.contains("android.quran.com", ignoreCase = true)
    val cropSpec = remember(pageNumber, isTajweedImage, isLegacyBoxedTajweed, isAndroidQuranFallback) {
        MushafOverlayGeometry.computePageCrop(
            pageNumber = pageNumber,
            isTajweedImage = isTajweedImage,
            isLegacyBoxedTajweed = isLegacyBoxedTajweed,
            isAndroidQuranFallback = isAndroidQuranFallback
        )
    }

    val activeColorFilter = remember(colors.isDark, tajweedEnabled, activeUrl, isTajweedImage, isLegacyBoxedTajweed) {
        when {
            colors.isDark -> ColorFilter.colorMatrix(
                ColorMatrix(MushafOverlayGeometry.DARK_MODE_INVERT_HUE_ROTATE_180_MATRIX)
            )
            isTajweedImage && !isLegacyBoxedTajweed ->
                ColorFilter.colorMatrix(
                    ColorMatrix(MushafOverlayGeometry.TAJWEED_TRANSPARENT_CRISP_MATRIX)
                )
            tajweedEnabled || activeUrl.endsWith(".jpg", ignoreCase = true) || isLegacyBoxedTajweed ->
                ColorFilter.colorMatrix(
                    ColorMatrix(MushafOverlayGeometry.WHITE_BG_TO_TRANSPARENT_MATRIX)
                )
            else -> null
        }
    }

    val overlayRects = remember(pageData) {
        if (pageData != null) MushafOverlayGeometry.computeAyahOverlays(pageData) else emptyList()
    }
    val surahBanners = remember(pageData, isTajweedImage, isLegacyBoxedTajweed) {
        if (pageData != null) {
            MushafOverlayGeometry.computeSurahBannerOverlays(
                pageData = pageData,
                isTajweedImage = isTajweedImage,
                isLegacyBoxedTajweed = isLegacyBoxedTajweed
            )
        } else {
            emptyList()
        }
    }
    val ayahByGlobalNumber = remember(pageData) {
        pageData?.ayahs?.associateBy { it.globalNumber }.orEmpty()
    }

    val pageAspectRatio = remember(intrinsicImageSize, cropSpec) {
        if (cropSpec.needsCrop) {
            cropSpec.croppedAspectRatio
        } else {
            val sz = intrinsicImageSize
            if (sz != null && sz.width > 1f && sz.height > 1f) {
                (sz.width / sz.height).coerceIn(0.45f, 0.85f)
            } else {
                MushafOverlayGeometry.DEFAULT_PAGE_ASPECT_RATIO
            }
        }
    }

    val allCandidatesFailed = painterState is AsyncImagePainter.State.Error &&
        candidateIndex >= urlCandidates.lastIndex

    if (allCandidatesFailed) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp)
        ) {
            Text(
                text = "تعذر تحميل صورة الصفحة القرآنية، تأكد من الاتصال بالإنترنت.",
                fontFamily = CairoUiFontFamily,
                fontSize = 14.sp,
                color = colors.inkText,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(14.dp))
            Button(
                onClick = {
                    candidateIndex = 0
                    reloadNonce++
                    onRetry(pageNumber)
                },
                colors = ButtonDefaults.buttonColors(containerColor = colors.framePrimary),
                modifier = Modifier.testTag("retry_page_button")
            ) {
                Text(
                    text = stringResource(R.string.retry_load),
                    fontFamily = CairoUiFontFamily
                )
            }
        }
        return
    }

    if (pageNumber <= 2) {
        val openingSurah = remember(pageNumber) { QuranMetadataCatalog.getSurahByNumber(pageNumber) }
        val haptic = LocalHapticFeedback.current
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            val density = LocalDensity.current
            val availW = maxWidth
            val availH = maxHeight
            val bannerHeightDp = if (isLandscape) 48.dp else 58.dp
            val gapDp = if (isLandscape) 8.dp else 12.dp
            val maxVersesH = (availH - bannerHeightDp - gapDp - 16.dp).coerceAtLeast(140.dp)
            val maxVersesW = (availW * 0.94f).coerceAtLeast(160.dp)
            val aspect = cropSpec.croppedAspectRatio
            val targetVersesW = minOf(maxVersesW, maxVersesH * aspect)
            val targetVersesH = targetVersesW / aspect

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (isLandscape) Modifier.verticalScroll(rememberScrollState()) else Modifier
                    )
                    .padding(vertical = 8.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Full-width (100%) Islamic Ornamental Surah Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(bannerHeightDp)
                        .combinedClickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = { onSingleTap() },
                            onLongClick = {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onSurahLongPress(openingSurah.number)
                            }
                        )
                        .testTag("mushaf_surah_banner_${openingSurah.number}"),
                    contentAlignment = Alignment.Center
                ) {
                    MushafSurahBannerOrnament(
                        surahArabicName = openingSurah.arabicName,
                        bannerHeightPx = with(density) { bannerHeightDp.toPx() },
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(gapDp))

                // Centered, enlarged & cleanly cropped verses block (no blank bottom rectangle)
                Box(
                    modifier = Modifier
                        .width(targetVersesW)
                        .height(targetVersesH)
                        .clipToBounds(),
                    contentAlignment = Alignment.Center
                ) {
                    val vWidthPx = with(density) { targetVersesW.toPx() }
                    val vHeightPx = with(density) { targetVersesH.toPx() }
                    val fittedRect = remember(vWidthPx, vHeightPx) {
                        MushafOverlayGeometry.computeFilledBounds(Size(vWidthPx, vHeightPx))
                    }

                    CroppedMushafPageImage(
                        pageNumber = pageNumber,
                        painter = painter,
                        cropSpec = cropSpec,
                        boxWidthPx = vWidthPx,
                        boxHeightPx = vHeightPx,
                        colorFilter = activeColorFilter,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("mushaf_page_png_image")
                    )

                    AyahInteractiveOverlayLayer(
                        pageNumber = pageNumber,
                        fittedRect = fittedRect,
                        overlayRects = overlayRects,
                        surahBanners = emptyList(),
                        ayahByGlobalNumber = ayahByGlobalNumber,
                        highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                        bookmarksByAyah = bookmarksByAyah,
                        starredAyahIds = starredAyahIds,
                        notedAyahIds = notedAyahIds,
                        onSingleTap = onSingleTap,
                        onAyahLongPress = onAyahLongPress,
                        onSurahLongPress = onSurahLongPress
                    )

                    if (painterState is AsyncImagePainter.State.Loading) {
                        MushafLoadingOverlay()
                    }
                }
            }
        }
        return
    }

    if (isLandscape) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(pageAspectRatio)
                    .clipToBounds()
            ) {
                val boxW = constraints.maxWidth.toFloat()
                val boxH = constraints.maxHeight.toFloat()
                val filledRect = remember(boxW, boxH) {
                    MushafOverlayGeometry.computeFilledBounds(Size(boxW, boxH))
                }

                CroppedMushafPageImage(
                    pageNumber = pageNumber,
                    painter = painter,
                    cropSpec = cropSpec,
                    boxWidthPx = boxW,
                    boxHeightPx = boxH,
                    colorFilter = activeColorFilter,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("mushaf_page_png_image")
                )

                AyahInteractiveOverlayLayer(
                    pageNumber = pageNumber,
                    fittedRect = filledRect,
                    overlayRects = overlayRects,
                    surahBanners = surahBanners,
                    hideCustomSurahBanner = pageNumber > 2 && (tajweedEnabled || isTajweedImage),
                    ayahByGlobalNumber = ayahByGlobalNumber,
                    highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                    bookmarksByAyah = bookmarksByAyah,
                    starredAyahIds = starredAyahIds,
                    notedAyahIds = notedAyahIds,
                    onSingleTap = onSingleTap,
                    onAyahLongPress = onAyahLongPress,
                    onSurahLongPress = onSurahLongPress
                )

                if (painterState is AsyncImagePainter.State.Loading) {
                    MushafLoadingOverlay()
                }
            }
        }
    } else {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
            contentAlignment = Alignment.Center
        ) {
            val boxW = constraints.maxWidth.toFloat()
            val boxH = constraints.maxHeight.toFloat()
            val filledRect = remember(boxW, boxH) {
                MushafOverlayGeometry.computeFilledBounds(Size(boxW, boxH))
            }

            CroppedMushafPageImage(
                pageNumber = pageNumber,
                painter = painter,
                cropSpec = cropSpec,
                boxWidthPx = boxW,
                boxHeightPx = boxH,
                colorFilter = activeColorFilter,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("mushaf_page_png_image")
            )

            AyahInteractiveOverlayLayer(
                pageNumber = pageNumber,
                fittedRect = filledRect,
                overlayRects = overlayRects,
                surahBanners = surahBanners,
                hideCustomSurahBanner = pageNumber > 2 && (tajweedEnabled || isTajweedImage),
                ayahByGlobalNumber = ayahByGlobalNumber,
                highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                bookmarksByAyah = bookmarksByAyah,
                starredAyahIds = starredAyahIds,
                notedAyahIds = notedAyahIds,
                onSingleTap = onSingleTap,
                onAyahLongPress = onAyahLongPress,
                onSurahLongPress = onSurahLongPress
            )

            if (painterState is AsyncImagePainter.State.Loading) {
                MushafLoadingOverlay()
            }
        }
    }
}

@Composable
private fun CroppedMushafPageImage(
    pageNumber: Int,
    painter: AsyncImagePainter,
    cropSpec: PageCropSpec,
    boxWidthPx: Float,
    boxHeightPx: Float,
    colorFilter: ColorFilter?,
    modifier: Modifier = Modifier
) {
    Image(
        painter = painter,
        contentDescription = "صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} من المصحف الشريف",
        contentScale = ContentScale.FillBounds,
        colorFilter = colorFilter,
        modifier = modifier.then(
            if (cropSpec.needsCrop && boxWidthPx > 1f && boxHeightPx > 1f) {
                Modifier.graphicsLayer {
                    transformOrigin = TransformOrigin(0f, 0f)
                    val sx = 1f / cropSpec.widthSpan
                    val sy = 1f / cropSpec.heightSpan
                    scaleX = sx
                    scaleY = sy
                    translationX = -cropSpec.leftFraction * boxWidthPx * sx
                    translationY = -cropSpec.topFraction * boxHeightPx * sy
                }
            } else {
                Modifier
            }
        )
    )
}

@Composable
private fun MushafLoadingOverlay() {
    val colors = LocalMushafColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier.padding(24.dp)
    ) {
        CircularProgressIndicator(color = colors.framePrimary)
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = stringResource(R.string.loading_page),
            fontFamily = CairoUiFontFamily,
            fontSize = 13.5.sp,
            color = colors.secondaryInk,
            textAlign = TextAlign.Center
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AyahInteractiveOverlayLayer(
    pageNumber: Int,
    fittedRect: Rect,
    overlayRects: List<AyahOverlayRect>,
    surahBanners: List<SurahBannerOverlayRect>,
    hideCustomSurahBanner: Boolean = false,
    ayahByGlobalNumber: Map<Int, AyahItem>,
    highlightedAyahGlobalNumber: Int?,
    bookmarksByAyah: Map<Int, BookmarkItem>,
    starredAyahIds: Set<Int>,
    notedAyahIds: Set<Int>,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onSurahLongPress: (Int) -> Unit
) {
    val colors = LocalMushafColors.current
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    if ((overlayRects.isEmpty() && surahBanners.isEmpty()) ||
        fittedRect.width <= 10f || fittedRect.height <= 10f
    ) return

    Box(modifier = Modifier.fillMaxSize()) {
        // Draw translucent gold highlight rects for the selected / currently recited Ayah
        if (highlightedAyahGlobalNumber != null) {
            val activeSegments = remember(overlayRects, highlightedAyahGlobalNumber) {
                overlayRects.filter { it.globalNumber == highlightedAyahGlobalNumber }
            }
            if (activeSegments.isNotEmpty()) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val corner = 6.dp.toPx()
                    activeSegments.forEach { seg ->
                        val left = fittedRect.left + seg.leftFraction * fittedRect.width
                        val top = fittedRect.top + seg.topFraction * fittedRect.height
                        val right = fittedRect.left + seg.rightFraction * fittedRect.width
                        val bottom = fittedRect.top + seg.bottomFraction * fittedRect.height
                        drawRoundRect(
                            color = colors.selectedAyahHighlight,
                            topLeft = Offset(left, top),
                            size = Size((right - left).coerceAtLeast(1f), (bottom - top).coerceAtLeast(1f)),
                            cornerRadius = CornerRadius(corner, corner)
                        )
                    }
                }
            }
        }

        // Transparent interactive bounding boxes for Long-Press & Tap on Ayahs
        overlayRects.forEach { seg ->
            val leftPx = (fittedRect.left + seg.leftFraction * fittedRect.width).roundToInt()
            val topPx = (fittedRect.top + seg.topFraction * fittedRect.height).roundToInt()
            val segWidthDp = with(density) { ((seg.rightFraction - seg.leftFraction) * fittedRect.width).coerceAtLeast(8f).toDp() }
            val segHeightDp = with(density) { ((seg.bottomFraction - seg.topFraction) * fittedRect.height).coerceAtLeast(12f).toDp() }

            val bm = if (seg.isEndSegment) bookmarksByAyah[seg.globalNumber] else null
            val isStar = seg.isEndSegment && (seg.globalNumber in starredAyahIds)
            val hasNote = seg.isEndSegment && (seg.globalNumber in notedAyahIds)

            Box(
                modifier = Modifier
                    .offset { IntOffset(leftPx, topPx) }
                    .width(segWidthDp)
                    .height(segHeightDp)
                    .clip(RoundedCornerShape(4.dp))
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSingleTap() },
                        onLongClick = {
                            val targetAyah = ayahByGlobalNumber[seg.globalNumber]
                            if (targetAyah != null) {
                                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                onAyahLongPress(targetAyah)
                            }
                        }
                    )
                    .testTag("mushaf_ayah_overlay_${seg.globalNumber}")
            ) {
                if (bm != null || isStar || hasNote) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(2.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(colors.paperBackground.copy(alpha = 0.85f))
                            .padding(horizontal = 3.dp, vertical = 1.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (bm != null) {
                            Icon(
                                imageVector = Icons.Filled.Bookmark,
                                contentDescription = "فاصل ${bm.color.arabicLabel}",
                                tint = bm.color.colorHex,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        if (isStar) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = "آية مميزة بنجمة",
                                tint = Color(0xFFD4A017),
                                modifier = Modifier.size(11.dp)
                            )
                        }
                        if (hasNote) {
                            Icon(
                                imageVector = Icons.Filled.EditNote,
                                contentDescription = "تحتوي على ملاحظة",
                                tint = colors.chromeAccent,
                                modifier = Modifier.size(11.dp)
                            )
                        }
                    }
                }
            }
        }

        // Islamic Ornamental Surah Header Banners
        surahBanners.forEach { banner ->
            val leftPx = (fittedRect.left + banner.leftFraction * fittedRect.width).roundToInt()
            val topPx = (fittedRect.top + banner.topFraction * fittedRect.height).roundToInt()
            val bannerWidthPx = ((banner.rightFraction - banner.leftFraction) * fittedRect.width).coerceAtLeast(40f)
            val bannerHeightPx = ((banner.bottomFraction - banner.topFraction) * fittedRect.height).coerceAtLeast(18f)
            val bannerWidthDp = with(density) { bannerWidthPx.toDp() }
            val bannerHeightDp = with(density) { bannerHeightPx.toDp() }
            val surahMeta = QuranMetadataCatalog.getSurahByNumber(banner.surahNumber)

            Box(
                modifier = Modifier
                    .offset { IntOffset(leftPx, topPx) }
                    .width(bannerWidthDp)
                    .height(bannerHeightDp)
                    .combinedClickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { onSingleTap() },
                        onLongClick = {
                            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                            onSurahLongPress(banner.surahNumber)
                        }
                    )
                    .testTag("mushaf_surah_banner_${banner.surahNumber}"),
                contentAlignment = Alignment.Center
            ) {
                if (pageNumber > 2 && !hideCustomSurahBanner) {
                    MushafSurahBannerOrnament(
                        surahArabicName = surahMeta.arabicName,
                        bannerHeightPx = bannerHeightPx,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }
    }
}

@Composable
private fun MushafSurahBannerOrnament(
    surahArabicName: String,
    bannerHeightPx: Float,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val density = LocalDensity.current
    val goldStroke = colors.frameSecondary
    val emeraldAccent = colors.framePrimary
    val bannerSurface = remember(colors.surahBannerBg, colors.paperBackground, colors.isDark) {
        lerp(colors.paperBackground, colors.surahBannerBg, if (colors.isDark) 0.90f else 0.96f).copy(alpha = 1f)
    }
    val centerPlaqueFill = remember(colors.paperBackground, colors.frameAccentFill, colors.isDark) {
        lerp(colors.paperBackground, colors.frameAccentFill, if (colors.isDark) 0.92f else 0.55f).copy(alpha = 1f)
    }
    val titleFontSp = remember(bannerHeightPx) {
        with(density) { (bannerHeightPx * 0.42f).toSp().value.coerceIn(11f, 18f).sp }
    }

    Box(
        modifier = modifier
            .background(colors.paperBackground.copy(alpha = 1f)),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val padX = 2.dp.toPx()
            val padY = 2.dp.toPx()
            val innerW = (w - padX * 2f).coerceAtLeast(10f)
            val innerH = (h - padY * 2f).coerceAtLeast(8f)
            val cy = h * 0.5f

            // 100% solid opaque full-bleed paper backing so zero old PNG Surah text ever shows above/below
            drawRect(
                color = colors.paperBackground.copy(alpha = 1f),
                topLeft = Offset.Zero,
                size = size
            )

            // Ornamental banner body gradient (100% opaque)
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    0.00f to bannerSurface,
                    0.50f to centerPlaqueFill,
                    1.00f to bannerSurface
                ),
                topLeft = Offset(padX, padY),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
            )

            // Outer double Islamic border lines
            drawRoundRect(
                color = goldStroke.copy(alpha = 0.85f),
                topLeft = Offset(padX, padY),
                size = Size(innerW, innerH),
                cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawRoundRect(
                color = emeraldAccent.copy(alpha = 0.55f),
                topLeft = Offset(padX + 3.dp.toPx(), padY + 2.5.dp.toPx()),
                size = Size((innerW - 6.dp.toPx()).coerceAtLeast(4f), (innerH - 5.dp.toPx()).coerceAtLeast(4f)),
                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                style = Stroke(width = 0.8.dp.toPx())
            )

            // Left & right wing medallions (8-pointed stars + floral arabesque curves)
            val wingStarRadius = (innerH * 0.28f).coerceIn(5.dp.toPx(), 11.dp.toPx())
            val leftWingX = padX + 14.dp.toPx() + wingStarRadius
            val rightWingX = w - padX - 14.dp.toPx() - wingStarRadius

            if (rightWingX - leftWingX > innerW * 0.52f) {
                // Symmetrical arabesque vine arcs connecting wing stars to central plaque
                val plaqueHalfW = innerW * 0.24f
                val leftPlaqueEdge = w * 0.5f - plaqueHalfW
                val rightPlaqueEdge = w * 0.5f + plaqueHalfW

                val leftScroll = Path().apply {
                    moveTo(leftWingX + wingStarRadius * 1.1f, cy)
                    cubicTo(
                        (leftWingX + leftPlaqueEdge) * 0.5f, padY + 4.dp.toPx(),
                        (leftWingX + leftPlaqueEdge) * 0.5f, h - padY - 4.dp.toPx(),
                        leftPlaqueEdge, cy
                    )
                }
                val rightScroll = Path().apply {
                    moveTo(rightWingX - wingStarRadius * 1.1f, cy)
                    cubicTo(
                        (rightWingX + rightPlaqueEdge) * 0.5f, padY + 4.dp.toPx(),
                        (rightWingX + rightPlaqueEdge) * 0.5f, h - padY - 4.dp.toPx(),
                        rightPlaqueEdge, cy
                    )
                }
                drawPath(leftScroll, color = goldStroke.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))
                drawPath(rightScroll, color = goldStroke.copy(alpha = 0.55f), style = Stroke(width = 1.dp.toPx()))

                // Subtle lattice diamond accents along both wings
                val midLeftX = (leftWingX + leftPlaqueEdge) * 0.5f
                val midRightX = (rightWingX + rightPlaqueEdge) * 0.5f
                listOf(midLeftX, midRightX).forEach { mx ->
                    val dR = wingStarRadius * 0.58f
                    val dPath = Path().apply {
                        moveTo(mx, cy - dR)
                        lineTo(mx + dR * 1.3f, cy)
                        lineTo(mx, cy + dR)
                        lineTo(mx - dR * 1.3f, cy)
                        close()
                    }
                    drawPath(dPath, color = emeraldAccent.copy(alpha = 0.16f))
                    drawPath(dPath, color = emeraldAccent.copy(alpha = 0.58f), style = Stroke(width = 0.8.dp.toPx()))
                }

                // 8-pointed Rub-el-Hizb stars on left & right wings
                drawRubElHizbStar(
                    center = Offset(leftWingX, cy),
                    radius = wingStarRadius,
                    fillColor = goldStroke.copy(alpha = 0.20f),
                    strokeColor = goldStroke.copy(alpha = 0.85f),
                    innerDotColor = emeraldAccent
                )
                drawRubElHizbStar(
                    center = Offset(rightWingX, cy),
                    radius = wingStarRadius,
                    fillColor = goldStroke.copy(alpha = 0.20f),
                    strokeColor = goldStroke.copy(alpha = 0.85f),
                    innerDotColor = emeraldAccent
                )
            }

            // Center Scalloped Cartouche Plaque surrounding the Surah Name
            val plaqueW = (innerW * 0.48f).coerceAtLeast(110.dp.toPx()).coerceAtMost(innerW * 0.72f)
            val plaqueLeft = (w - plaqueW) * 0.5f
            val plaqueRight = plaqueLeft + plaqueW
            val plaqueTop = padY + 3.dp.toPx()
            val plaqueBottom = h - padY - 3.dp.toPx()
            val pointInset = 10.dp.toPx().coerceAtMost(plaqueW * 0.12f)

            val cartouchePath = Path().apply {
                moveTo(plaqueLeft + pointInset, plaqueTop)
                lineTo(plaqueRight - pointInset, plaqueTop)
                quadraticTo(plaqueRight + pointInset * 0.35f, cy, plaqueRight - pointInset, plaqueBottom)
                lineTo(plaqueLeft + pointInset, plaqueBottom)
                quadraticTo(plaqueLeft - pointInset * 0.35f, cy, plaqueLeft + pointInset, plaqueTop)
                close()
            }
            drawPath(path = cartouchePath, color = centerPlaqueFill)
            drawPath(
                path = cartouchePath,
                color = goldStroke.copy(alpha = 0.92f),
                style = Stroke(width = 1.4.dp.toPx())
            )
            drawPath(
                path = cartouchePath,
                color = emeraldAccent.copy(alpha = 0.52f),
                style = Stroke(width = 0.7.dp.toPx())
            )
        }

        Text(
            text = "سُورَةُ $surahArabicName",
            fontFamily = AmiriQuranFontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = titleFontSp,
            color = colors.inkText,
            maxLines = 1,
            softWrap = false,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}
