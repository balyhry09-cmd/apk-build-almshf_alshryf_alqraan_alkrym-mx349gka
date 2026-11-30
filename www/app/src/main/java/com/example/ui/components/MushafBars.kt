package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Bookmarks
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.QuranMetadataCatalog
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.util.ArabicTextUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MushafTopBar(
    visible: Boolean,
    currentPage: Int,
    tajweedEnabled: Boolean,
    isRecitationActive: Boolean,
    onToggleTajweed: () -> Unit,
    onOpenTajweedLegend: () -> Unit,
    onOpenReciterTeacher: () -> Unit,
    onOpenTasmee: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenSettings: () -> Unit,
    onLongPressSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val surahMeta = remember(currentPage) { QuranMetadataCatalog.surahForPage(currentPage) }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { -it } + fadeIn(),
        exit = slideOutVertically { -it } + fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        Surface(
            color = colors.chromeSurface,
            tonalElevation = 6.dp,
            shadowElevation = 6.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(
                        horizontal = 6.dp,
                        vertical = if (isLandscape) 4.dp else 8.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Surah title + page summary (Long press opens Surah Info Card)
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .combinedClickable(
                            onClick = { onLongPressSurah(surahMeta.number) },
                            onLongClick = { onLongPressSurah(surahMeta.number) }
                        )
                        .padding(horizontal = 6.dp, vertical = 4.dp)
                        .testTag("top_bar_surah_info")
                ) {
                    Text(
                        text = "سورة ${surahMeta.arabicName}",
                        fontFamily = AmiriClassicalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = if (isLandscape) 15.sp else 17.sp,
                        color = colors.chromeOnSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "صفحة ${ArabicTextUtils.toArabicDigits(currentPage)} من ${ArabicTextUtils.toArabicDigits(QuranMetadataCatalog.TOTAL_PAGES)}",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.secondaryInk,
                        maxLines = 1
                    )
                }

                // Quick action controls
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Tajweed quick pill (Islamic 8-pointed star — NO rainbow!)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(18.dp))
                            .background(
                                if (tajweedEnabled) colors.chromeAccent.copy(alpha = 0.16f)
                                else colors.paperVignette.copy(alpha = 0.7f)
                            )
                            .border(
                                width = 1.dp,
                                color = if (tajweedEnabled) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.35f),
                                shape = RoundedCornerShape(18.dp)
                            )
                            .combinedClickable(
                                onClick = onToggleTajweed,
                                onLongClick = onOpenTajweedLegend
                            )
                            .padding(horizontal = 8.dp, vertical = 6.dp)
                            .testTag("toggle_tajweed_button")
                    ) {
                        IslamicStarIcon(
                            tintPrimary = if (tajweedEnabled) colors.chromeAccent else colors.secondaryInk,
                            tintSecondary = colors.frameSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "تجويد",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (tajweedEnabled) FontWeight.Bold else FontWeight.Medium,
                            color = if (tajweedEnabled) colors.chromeAccent else colors.chromeOnSurface
                        )
                    }

                    IconButton(
                        onClick = onOpenReciterTeacher,
                        modifier = Modifier.testTag("open_reciter_teacher_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Headphones,
                            contentDescription = stringResource(R.string.audio_player_title),
                            tint = if (isRecitationActive) colors.chromeAccent else colors.chromeOnSurface
                        )
                    }

                    IconButton(
                        onClick = onOpenTasmee,
                        modifier = Modifier.testTag("open_tasmee_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Mic,
                            contentDescription = stringResource(R.string.tasmee_mode_title),
                            tint = colors.chromeAccent
                        )
                    }

                    IconButton(
                        onClick = onOpenSearch,
                        modifier = Modifier.testTag("open_search_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = stringResource(R.string.search_quran),
                            tint = colors.chromeOnSurface
                        )
                    }

                    IconButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.testTag("open_settings_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Palette,
                            contentDescription = stringResource(R.string.settings_title),
                            tint = colors.chromeOnSurface
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MushafBottomBar(
    visible: Boolean,
    currentPage: Int,
    tajweedEnabled: Boolean,
    isSequentialTafsirMode: Boolean,
    onJumpToPage: (Int) -> Unit,
    onToggleSequentialTafsir: () -> Unit,
    onOpenTadabburHub: () -> Unit,
    onOpenIndex: () -> Unit,
    onOpenTajweedLegend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    var isDragging by remember { mutableStateOf(false) }
    var sliderValue by remember(currentPage) { mutableFloatStateOf(currentPage.toFloat()) }

    val previewPage = if (isDragging) {
        sliderValue.roundToInt().coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
    } else {
        currentPage
    }
    val previewSurah = remember(previewPage) { QuranMetadataCatalog.surahForPage(previewPage) }
    val previewJuz = remember(previewPage) { QuranMetadataCatalog.juzForPage(previewPage) }

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Floating live preview pill shown while dragging across the 604 pages
            AnimatedVisibility(
                visible = isDragging,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Surface(
                    color = colors.chromeAccent,
                    shape = RoundedCornerShape(24.dp),
                    shadowElevation = 8.dp,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "صفحة ${ArabicTextUtils.toArabicDigits(previewPage)}",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.paperBackground
                        )
                        Text(
                            text = "•",
                            color = colors.paperBackground.copy(alpha = 0.7f)
                        )
                        Text(
                            text = "سورة ${previewSurah.arabicName}",
                            fontFamily = AmiriClassicalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.paperBackground
                        )
                        Text(
                            text = "•",
                            color = colors.paperBackground.copy(alpha = 0.7f)
                        )
                        Text(
                            text = previewJuz.arabicName,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            color = colors.paperBackground.copy(alpha = 0.9f)
                        )
                    }
                }
            }

            Surface(
                color = colors.chromeSurface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(
                            horizontal = 12.dp,
                            vertical = if (isLandscape) 4.dp else 8.dp
                        )
                ) {
                    // Horizontal 604-page Slider with visible drag dot thumb
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                if (currentPage > 1) onJumpToPage(currentPage - 1)
                            },
                            enabled = currentPage > 1,
                            modifier = Modifier.testTag("prev_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "الصفحة السابقة",
                                tint = if (currentPage > 1) colors.chromeOnSurface else colors.secondaryInk.copy(alpha = 0.4f)
                            )
                        }

                        val interactionSource = remember { MutableInteractionSource() }
                        Slider(
                            value = sliderValue,
                            onValueChange = { newValue ->
                                isDragging = true
                                sliderValue = newValue
                            },
                            onValueChangeFinished = {
                                val target = sliderValue.roundToInt().coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES)
                                isDragging = false
                                onJumpToPage(target)
                            },
                            valueRange = 1f..QuranMetadataCatalog.TOTAL_PAGES.toFloat(),
                            interactionSource = interactionSource,
                            thumb = {
                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .shadow(4.dp, CircleShape)
                                        .clip(CircleShape)
                                        .background(colors.chromeAccent)
                                        .border(2.5.dp, colors.frameSecondary, CircleShape)
                                )
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = colors.chromeAccent,
                                activeTrackColor = colors.chromeAccent,
                                inactiveTrackColor = colors.frameSecondary.copy(alpha = 0.28f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("mushaf_page_slider")
                        )

                        IconButton(
                            onClick = {
                                if (currentPage < QuranMetadataCatalog.TOTAL_PAGES) onJumpToPage(currentPage + 1)
                            },
                            enabled = currentPage < QuranMetadataCatalog.TOTAL_PAGES,
                            modifier = Modifier.testTag("next_page_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "الصفحة التالية",
                                tint = if (currentPage < QuranMetadataCatalog.TOTAL_PAGES) colors.chromeOnSurface else colors.secondaryInk.copy(alpha = 0.4f)
                            )
                        }
                    }

                    // Bottom quick metadata + action chips strip (non-overlapping on compact screens)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${previewJuz.arabicName} • ح${ArabicTextUtils.toArabicDigits(QuranMetadataCatalog.hizbForPage(previewPage))}",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState())
                        ) {
                            // Sequential Reading & Al-Tafsir Al-Muyassar Mode toggle button
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(
                                        if (isSequentialTafsirMode) colors.chromeAccent
                                        else colors.chromeAccent.copy(alpha = 0.12f)
                                    )
                                    .clickable(onClick = onToggleSequentialTafsir)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                                    .testTag("toggle_sequential_tafsir_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ViewList,
                                    contentDescription = stringResource(R.string.sequential_tafsir_mode),
                                    tint = if (isSequentialTafsirMode) colors.paperBackground else colors.chromeAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "التفسير المتتالي",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSequentialTafsirMode) colors.paperBackground else colors.chromeAccent
                                )
                            }

                            // Tadabbur, Colored Bookmarks, Stars, Notes & Khatmah Hub
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(colors.frameAccentFill)
                                    .clickable(onClick = onOpenTadabburHub)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                                    .testTag("open_tadabbur_hub_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Bookmarks,
                                    contentDescription = stringResource(R.string.tadabbur_hub_title),
                                    tint = colors.chromeAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "التدبر والختمة",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.chromeAccent
                                )
                            }

                            if (tajweedEnabled) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable(onClick = onOpenTajweedLegend)
                                        .padding(horizontal = 6.dp, vertical = 5.dp)
                                        .testTag("tajweed_legend_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Info,
                                        contentDescription = stringResource(R.string.tajweed_legend),
                                        tint = colors.chromeAccent,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "دليل التجويد",
                                        fontFamily = CairoUiFontFamily,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = colors.chromeAccent
                                    )
                                }
                            }

                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(onClick = onOpenIndex)
                                    .padding(horizontal = 8.dp, vertical = 5.dp)
                                    .testTag("open_index_chip")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.MenuBook,
                                    contentDescription = "الفهرس",
                                    tint = colors.chromeAccent,
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "الفهرس",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.chromeAccent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
