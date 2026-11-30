package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.AyahItem
import com.example.data.model.BookmarkItem
import com.example.data.model.PageUiState
import com.example.data.model.QuranMetadataCatalog
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import com.example.util.ArabicTextUtils

/**
 * وضع القراءة والتفسير المتتالي:
 * يعرض آيات الصفحة متتالية وتحت كل آية تفسيرها من كتاب "التفسير الميسر" مباشرة.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SequentialTafsirView(
    pageNumber: Int,
    pageState: PageUiState,
    frameStyle: MushafFrameStyle,
    tajweedEnabled: Boolean,
    fontSizeScale: Float,
    highlightedAyahGlobalNumber: Int?,
    pageTafsirMap: Map<Int, String>,
    isTafsirLoading: Boolean,
    bookmarksByAyah: Map<Int, BookmarkItem>,
    starredAyahIds: Set<Int>,
    notedAyahIds: Set<Int>,
    showChrome: Boolean,
    onEnsurePageLoaded: (Int) -> Unit,
    onLoadPageTafsir: (Int) -> Unit,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onSurahLongPress: (Int) -> Unit,
    onPrevPage: () -> Unit,
    onNextPage: () -> Unit,
    onExitSequentialMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val haptic = LocalHapticFeedback.current
    val fallbackSurah = QuranMetadataCatalog.surahForPage(pageNumber)
    val fallbackJuz = QuranMetadataCatalog.juzForPage(pageNumber)
    val fallbackHizb = QuranMetadataCatalog.hizbForPage(pageNumber)

    LaunchedEffect(pageNumber, pageState) {
        if (pageState !is PageUiState.Ready) {
            onEnsurePageLoaded(pageNumber)
        } else if (pageTafsirMap.isEmpty()) {
            onLoadPageTafsir(pageNumber)
        }
    }

    MushafOrnateFrame(
        frameStyle = frameStyle,
        modifier = modifier
            .fillMaxSize()
            .pointerInput(pageNumber) {
                detectTapGestures(onTap = { onSingleTap() })
            }
            .testTag("sequential_tafsir_view")
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Leave comfortable room when top overlay chrome is visible
            if (showChrome) {
                Spacer(modifier = Modifier.height(54.dp))
            }

            // Header Strip
            val displaySurah = (pageState as? PageUiState.Ready)
                ?.let { QuranMetadataCatalog.getSurahByNumber(it.pageData.primarySurahNumber) }
                ?: fallbackSurah
            val displayJuz = (pageState as? PageUiState.Ready)?.pageData?.juzNumber ?: fallbackJuz.number
            val displayHizb = (pageState as? PageUiState.Ready)?.pageData?.hizbNumber ?: fallbackHizb

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .combinedClickable(
                            onClick = onSingleTap,
                            onLongClick = { onSurahLongPress(displaySurah.number) }
                        )
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "سورة ${displaySurah.arabicName}",
                        fontFamily = AmiriClassicalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = colors.framePrimary
                    )
                    Text(
                        text = "صفحة ${ArabicTextUtils.toArabicDigits(pageNumber)} • الجزء ${ArabicTextUtils.toArabicDigits(displayJuz)} • الحزب ${ArabicTextUtils.toArabicDigits(displayHizb)}",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.secondaryInk
                    )
                }

                Surface(
                    color = colors.chromeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onExitSequentialMode)
                        .testTag("exit_sequential_tafsir_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "التفسير المتتالي",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp,
                            color = colors.chromeAccent
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "العودة لصفحة المصحف",
                            tint = colors.chromeAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.35f))

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            ) {
                when (pageState) {
                    is PageUiState.Loading -> {
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            CircularProgressIndicator(color = colors.framePrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = stringResource(R.string.loading_page),
                                fontFamily = CairoUiFontFamily,
                                fontSize = 14.sp,
                                color = colors.secondaryInk
                            )
                        }
                    }

                    is PageUiState.Error -> {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = pageState.message,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 14.sp,
                                color = colors.inkText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onEnsurePageLoaded(pageNumber) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.framePrimary)
                            ) {
                                Text(stringResource(R.string.retry_load), fontFamily = CairoUiFontFamily)
                            }
                        }
                    }

                    is PageUiState.Ready -> {
                        val ayahs = pageState.pageData.ayahs
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            contentPadding = PaddingValues(
                                top = 10.dp,
                                bottom = if (showChrome) 118.dp else 20.dp
                            )
                        ) {
                            itemsIndexed(
                                items = ayahs,
                                key = { _, item -> item.globalNumber }
                            ) { index, ayah ->
                                val prevSurah = if (index > 0) ayahs[index - 1].surahNumber else -1
                                if (ayah.numberInSurah == 1 && ayah.surahNumber != prevSurah) {
                                    val surahMeta = QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber)
                                    SurahHeaderCartouche(
                                        surah = surahMeta,
                                        onSingleTap = onSingleTap,
                                        onLongPressSurah = onSurahLongPress
                                    )
                                    if (ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                                        Text(
                                            text = stringResource(R.string.bismillah),
                                            fontFamily = AmiriQuranFontFamily,
                                            fontSize = (20f * fontSizeScale).sp,
                                            color = colors.framePrimary,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 4.dp)
                                        )
                                    }
                                }

                                val bookmark = bookmarksByAyah[ayah.globalNumber]
                                val isStarred = ayah.globalNumber in starredAyahIds
                                val hasNote = ayah.globalNumber in notedAyahIds
                                val isHighlighted = ayah.globalNumber == highlightedAyahGlobalNumber
                                val tafsirText = pageTafsirMap[ayah.globalNumber]

                                SequentialAyahTafsirCard(
                                    ayah = ayah,
                                    tajweedEnabled = tajweedEnabled,
                                    fontSizeScale = fontSizeScale,
                                    isHighlighted = isHighlighted,
                                    bookmark = bookmark,
                                    isStarred = isStarred,
                                    hasNote = hasNote,
                                    tafsirText = tafsirText,
                                    isTafsirLoading = isTafsirLoading,
                                    onSingleTap = onSingleTap,
                                    onLongPressOrAction = {
                                        haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                                        onAyahLongPress(ayah)
                                    },
                                    onRetryTafsir = { onLoadPageTafsir(pageNumber) }
                                )
                            }

                            item {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onPrevPage,
                                        enabled = pageNumber > 1,
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("seq_prev_page_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("الصفحة السابقة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                                    }
                                    Button(
                                        onClick = onNextPage,
                                        enabled = pageNumber < QuranMetadataCatalog.TOTAL_PAGES,
                                        colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("seq_next_page_button")
                                    ) {
                                        Text("الصفحة التالية", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SequentialAyahTafsirCard(
    ayah: AyahItem,
    tajweedEnabled: Boolean,
    fontSizeScale: Float,
    isHighlighted: Boolean,
    bookmark: BookmarkItem?,
    isStarred: Boolean,
    hasNote: Boolean,
    tafsirText: String?,
    isTafsirLoading: Boolean,
    onSingleTap: () -> Unit,
    onLongPressOrAction: () -> Unit,
    onRetryTafsir: () -> Unit
) {
    val colors = LocalMushafColors.current
    val ayahAnnotated = androidx.compose.runtime.remember(ayah, tajweedEnabled, colors) {
        androidx.compose.ui.text.buildAnnotatedString {
            if (tajweedEnabled) {
                ArabicTextUtils.appendTajweedText(this, ayah.tajweedText, colors.tajweed)
            } else {
                append(ayah.uthmaniText)
            }
            append(ArabicTextUtils.formatAyahEndMarker(ayah.numberInSurah))
        }
    }

    Surface(
        color = if (isHighlighted) colors.selectedAyahHighlight else colors.paperBackground.copy(alpha = 0.92f),
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(
                width = if (isHighlighted) 1.5.dp else 1.dp,
                color = if (isHighlighted) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(14.dp)
            )
            .combinedClickable(
                onClick = onSingleTap,
                onLongClick = onLongPressOrAction
            )
            .testTag("seq_ayah_card_${ayah.globalNumber}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            // Top bar: Ayah reference + saved markers + options icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(colors.chromeAccent.copy(alpha = 0.14f))
                    ) {
                        Text(
                            text = ArabicTextUtils.toArabicDigits(ayah.numberInSurah),
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.chromeAccent
                        )
                    }
                    Text(
                        text = "سورة ${ayah.surahName}",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 12.sp,
                        color = colors.secondaryInk
                    )
                    if (bookmark != null) {
                        Icon(
                            imageVector = Icons.Filled.Bookmark,
                            contentDescription = "فاصل ${bookmark.color.arabicLabel}",
                            tint = bookmark.color.colorHex,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (isStarred) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "آية مميزة بنجمة",
                            tint = Color(0xFFD4A017),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (hasNote) {
                        Icon(
                            imageVector = Icons.Filled.EditNote,
                            contentDescription = "ملاحظة شخصية",
                            tint = colors.chromeAccent,
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onLongPressOrAction,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "خيارات الآية",
                        tint = colors.secondaryInk,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Ayah Uthmani Text
            Text(
                text = ayahAnnotated,
                style = androidx.compose.ui.text.TextStyle(
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = (19.5f * fontSizeScale).coerceIn(16f, 28f).sp,
                    lineHeight = (37f * fontSizeScale).coerceIn(30f, 52f).sp,
                    color = colors.inkText,
                    textAlign = TextAlign.Justify,
                    textDirection = TextDirection.Rtl
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Al-Tafsir Al-Muyassar directly underneath the ayah
            Surface(
                color = colors.frameAccentFill,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(11.dp)) {
                    Text(
                        text = stringResource(R.string.tafsir_ayah),
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp,
                        color = colors.chromeAccent
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    when {
                        !tafsirText.isNullOrBlank() -> {
                            Text(
                                text = tafsirText,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 13.sp,
                                lineHeight = 22.sp,
                                color = colors.inkText
                            )
                        }
                        isTafsirLoading -> {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(15.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.chromeAccent
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = "جاري تحميل التفسير الميسر…",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.secondaryInk
                                )
                            }
                        }
                        else -> {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "تعذر جلب التفسير حالياً.",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 12.sp,
                                    color = colors.secondaryInk
                                )
                                Text(
                                    text = "إعادة المحاولة",
                                    fontFamily = CairoUiFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.chromeAccent,
                                    modifier = Modifier
                                        .clickable(onClick = onRetryTafsir)
                                        .padding(4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
