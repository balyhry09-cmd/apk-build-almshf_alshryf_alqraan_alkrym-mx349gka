package com.example.ui.components

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.horizontalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarOutline
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.MushafSettings
import com.example.data.model.AyahItem
import com.example.data.model.BookmarkColor
import com.example.data.model.BookmarkItem
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.SearchResultItem
import com.example.data.model.SurahMetadata
import com.example.data.model.TafsirUiState
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import com.example.ui.theme.PaperThemeMode
import com.example.ui.theme.mushafColorsFor
import com.example.util.ArabicTextUtils
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AyahActionSheet(
    ayah: AyahItem,
    activeBookmarkColor: BookmarkColor?,
    isStarred: Boolean,
    existingNote: String?,
    tafsirState: TafsirUiState,
    onDismiss: () -> Unit,
    onListen: (AyahItem) -> Unit,
    onCopy: (AyahItem) -> Unit,
    onShare: (AyahItem) -> Unit,
    onSelectBookmarkColor: (AyahItem, BookmarkColor) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onToggleStar: (AyahItem) -> Unit,
    onSaveNote: (AyahItem, String) -> Unit,
    onDeleteNote: (Int) -> Unit,
    onRequestTafsir: () -> Unit
) {
    val colors = LocalMushafColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val surahMeta = remember(ayah.surahNumber) { QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber) }
    var showNoteEditor by remember(ayah.globalNumber) { mutableStateOf(!existingNote.isNullOrBlank()) }
    var noteDraft by remember(ayah.globalNumber, existingNote) { mutableStateOf(existingNote.orEmpty()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeSurface,
        contentColor = colors.chromeOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp)
                .padding(bottom = 24.dp)
        ) {
            // Surah + Ayah header pill
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    color = colors.chromeAccent.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Text(
                        text = "سورة ${surahMeta.arabicName} • الآية ${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)}",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp,
                        color = colors.chromeAccent,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Text(
                    text = "صفحة ${ArabicTextUtils.toArabicDigits(ayah.pageNumber)} • الجزء ${ArabicTextUtils.toArabicDigits(ayah.juzNumber)}",
                    fontFamily = CairoUiFontFamily,
                    fontSize = 12.sp,
                    color = colors.secondaryInk
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Ayah preview box
            Surface(
                color = colors.paperBackground,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.frameSecondary.copy(alpha = 0.35f), RoundedCornerShape(14.dp))
            ) {
                Text(
                    text = "${ayah.uthmaniText} ${ArabicTextUtils.formatAyahEndMarker(ayah.numberInSurah)}",
                    fontFamily = AmiriQuranFontFamily,
                    fontSize = 20.sp,
                    lineHeight = 38.sp,
                    color = colors.inkText,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // 6 Quick Actions: Listen, Tafsir Muyassar, Star, Note, Copy, Share
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AyahActionChip(
                    icon = Icons.Filled.PlayArrow,
                    label = stringResource(R.string.listen_ayah),
                    onClick = { onListen(ayah) },
                    highlighted = true,
                    modifier = Modifier
                        .widthIn(min = 78.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_listen_button")
                )
                AyahActionChip(
                    icon = Icons.Filled.MenuBook,
                    label = "التفسير",
                    onClick = onRequestTafsir,
                    highlighted = tafsirState is TafsirUiState.Ready,
                    modifier = Modifier
                        .widthIn(min = 78.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_tafsir_button")
                )
                AyahActionChip(
                    icon = if (isStarred) Icons.Filled.Star else Icons.Filled.StarOutline,
                    label = if (isStarred) "مميزة" else "نجمة",
                    onClick = { onToggleStar(ayah) },
                    highlighted = isStarred,
                    modifier = Modifier
                        .widthIn(min = 76.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_star_button")
                )
                AyahActionChip(
                    icon = Icons.Filled.EditNote,
                    label = if (!existingNote.isNullOrBlank()) "ملاحظتي" else "ملاحظة",
                    onClick = { showNoteEditor = !showNoteEditor },
                    highlighted = showNoteEditor || !existingNote.isNullOrBlank(),
                    modifier = Modifier
                        .widthIn(min = 78.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_note_button")
                )
                AyahActionChip(
                    icon = Icons.Filled.ContentCopy,
                    label = "نسخ",
                    onClick = { onCopy(ayah) },
                    modifier = Modifier
                        .widthIn(min = 72.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_copy_button")
                )
                AyahActionChip(
                    icon = Icons.Filled.Share,
                    label = "مشاركة",
                    onClick = { onShare(ayah) },
                    modifier = Modifier
                        .widthIn(min = 74.dp)
                        .heightIn(min = 58.dp)
                        .testTag("ayah_share_button")
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Colored Bookmark Selector Row (Red, Green, Blue, Yellow)
            Surface(
                color = colors.paperBackground,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.frameSecondary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (activeBookmarkColor != null) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = null,
                            tint = activeBookmarkColor?.colorHex ?: colors.chromeAccent,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "فاصل مرجعي ملون",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            color = colors.inkText
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BookmarkColor.entries.forEach { bColor ->
                            val isSelected = activeBookmarkColor == bColor
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(bColor.colorHex)
                                    .border(
                                        width = if (isSelected) 2.5.dp else 1.dp,
                                        color = if (isSelected) colors.inkText else Color.White.copy(alpha = 0.7f),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        if (isSelected) {
                                            onRemoveBookmark(ayah.globalNumber)
                                        } else {
                                            onSelectBookmarkColor(ayah, bColor)
                                        }
                                    }
                                    .testTag("bookmark_color_${bColor.name}")
                            ) {
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = "فاصل ${bColor.arabicLabel} محدد",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Personal Note Inline Editor
            if (showNoteEditor) {
                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                    color = colors.paperBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.3f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "ملاحظتك الشخصية وتدبرك على الآية",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.chromeAccent
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = noteDraft,
                            onValueChange = { noteDraft = it },
                            placeholder = {
                                Text(
                                    text = "اكتب خاطرة أو فائدة أو تذكيراً…",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 12.sp
                                )
                            },
                            minLines = 2,
                            maxLines = 5,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("ayah_note_input")
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!existingNote.isNullOrBlank()) {
                                OutlinedButton(
                                    onClick = {
                                        onDeleteNote(ayah.globalNumber)
                                        noteDraft = ""
                                        showNoteEditor = false
                                    },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Text("حذف الملاحظة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                                }
                            }
                            Button(
                                onClick = {
                                    onSaveNote(ayah, noteDraft)
                                    if (noteDraft.isBlank()) showNoteEditor = false
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("save_ayah_note_button")
                            ) {
                                Text("حفظ الملاحظة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }

            // Inline Tafsir Muyassar Display
            when (tafsirState) {
                is TafsirUiState.Loading -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = colors.chromeAccent
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "جاري جلب التفسير الميسر…",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 13.sp,
                            color = colors.secondaryInk
                        )
                    }
                }
                is TafsirUiState.Ready -> {
                    Spacer(modifier = Modifier.height(16.dp))
                    Surface(
                        color = colors.frameAccentFill,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = tafsirState.sourceName,
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = colors.chromeAccent
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = tafsirState.text,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 14.sp,
                                lineHeight = 24.sp,
                                color = colors.inkText
                            )
                        }
                    }
                }
                is TafsirUiState.Error -> {
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = tafsirState.message,
                        fontFamily = CairoUiFontFamily,
                        fontSize = 13.sp,
                        color = colors.tajweed.maddaRed
                    )
                }
                is TafsirUiState.Idle -> Unit
            }
        }
    }
}

@Composable
private fun AyahActionChip(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    highlighted: Boolean = false
) {
    val colors = LocalMushafColors.current
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(
                if (highlighted) colors.chromeAccent.copy(alpha = 0.16f)
                else colors.paperBackground
            )
            .border(
                width = 1.dp,
                color = if (highlighted) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.3f),
                shape = RoundedCornerShape(12.dp)
            )
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp, horizontal = 10.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (highlighted) colors.chromeAccent else colors.chromeOnSurface,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = label,
            fontFamily = CairoUiFontFamily,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = if (highlighted) colors.chromeAccent else colors.chromeOnSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun SurahInfoDialog(
    surah: SurahMetadata,
    onDismiss: () -> Unit,
    onShareSurahInfo: (SurahMetadata) -> Unit,
    onJumpToSurah: (Int) -> Unit
) {
    val colors = LocalMushafColors.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = colors.chromeSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, colors.frameSecondary.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
                .testTag("surah_info_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = colors.chromeAccent.copy(alpha = 0.15f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = surah.revelationType.arabicLabel,
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = colors.chromeAccent,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق",
                            tint = colors.secondaryInk
                        )
                    }
                }

                IslamicStarIcon(
                    tintPrimary = colors.framePrimary,
                    tintSecondary = colors.frameSecondary,
                    modifier = Modifier.size(36.dp)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "سُورَةُ ${surah.arabicName}",
                    fontFamily = AmiriClassicalFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 26.sp,
                    color = colors.inkText
                )

                Spacer(modifier = Modifier.height(14.dp))

                // 3-stat grid: Ayah count, Revelation order, Mushaf order
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SurahStatTile(
                        title = stringResource(R.string.ayahs_count_label),
                        value = ArabicTextUtils.toArabicDigits(surah.ayahCount),
                        modifier = Modifier.weight(1f)
                    )
                    SurahStatTile(
                        title = stringResource(R.string.mushaf_order_label),
                        value = ArabicTextUtils.toArabicDigits(surah.number),
                        modifier = Modifier.weight(1f)
                    )
                    SurahStatTile(
                        title = stringResource(R.string.revelation_order_label),
                        value = ArabicTextUtils.toArabicDigits(surah.revelationOrder),
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Surface(
                    color = colors.paperBackground,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.25f), RoundedCornerShape(14.dp))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "فضل السورة ومقصدها",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = colors.chromeAccent
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = surah.virtue,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 14.sp,
                            lineHeight = 23.sp,
                            color = colors.inkText
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = { onShareSurahInfo(surah) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("share_surah_info_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "مشاركة",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 13.sp
                        )
                    }
                    Button(
                        onClick = { onJumpToSurah(surah.startPage) },
                        colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("jump_to_surah_button")
                    ) {
                        Text(
                            text = "صفحة ${ArabicTextUtils.toArabicDigits(surah.startPage)}",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SurahStatTile(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    Surface(
        color = colors.frameAccentFill,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = AmiriClassicalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = colors.chromeAccent
            )
            Text(
                text = title,
                fontFamily = CairoUiFontFamily,
                fontSize = 11.sp,
                color = colors.secondaryInk,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomizationSheet(
    settings: MushafSettings,
    onDismiss: () -> Unit,
    onSelectPaperTheme: (PaperThemeMode) -> Unit,
    @Suppress("UNUSED_PARAMETER") onSelectFrameStyle: (MushafFrameStyle) -> Unit,
    onToggleTajweed: (Boolean) -> Unit,
    onOpenTajweedLegend: () -> Unit,
    onToggleSound: (Boolean) -> Unit,
    @Suppress("UNUSED_PARAMETER") onFontScaleChange: (Float) -> Unit
) {
    val colors = LocalMushafColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeSurface,
        contentColor = colors.chromeOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_title),
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colors.inkText
            )

            Spacer(modifier = Modifier.height(16.dp))

            // 1. Paper Theme & Night Mode
            Text(
                text = "لون الورق والمظهر",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.secondaryInk
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaperThemeMode.entries.forEach { mode ->
                    val previewColors = mushafColorsFor(mode)
                    val selected = settings.paperTheme == mode
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(previewColors.paperBackground)
                            .border(
                                width = if (selected) 2.2.dp else 1.dp,
                                color = if (selected) colors.chromeAccent else previewColors.frameSecondary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSelectPaperTheme(mode) }
                            .padding(vertical = 12.dp, horizontal = 4.dp)
                            .testTag("theme_option_${mode.name}")
                    ) {
                        Text(
                            text = "﴿١﴾",
                            fontFamily = AmiriQuranFontFamily,
                            fontSize = 16.sp,
                            color = previewColors.inkText
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = mode.displayNameAr,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = previewColors.inkText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(8.dp))

            // 4. Tajweed Switch + Legend Link
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IslamicStarIcon(
                        tintPrimary = colors.chromeAccent,
                        tintSecondary = colors.frameSecondary,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.tajweed_mode),
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = "تلوين أحكام المد والغنة والقلقلة والإدغام",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk
                        )
                    }
                }
                Switch(
                    checked = settings.tajweedEnabled,
                    onCheckedChange = onToggleTajweed,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.chromeAccent),
                    modifier = Modifier.testTag("settings_tajweed_switch")
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenTajweedLegend)
                    .padding(vertical = 8.dp, horizontal = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Outlined.Info,
                    contentDescription = null,
                    tint = colors.chromeAccent,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "عرض دليل ألوان التجويد المبسط",
                    fontFamily = CairoUiFontFamily,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = colors.chromeAccent
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(8.dp))

            // 5. Page Flip Sound Switch
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "صوت تقليب الصفحات",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = colors.inkText
                    )
                    Text(
                        text = "مؤثر صوتي واقعي لورق المصحف عند التقليب",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.secondaryInk
                    )
                }
                Switch(
                    checked = settings.pageFlipSoundEnabled,
                    onCheckedChange = onToggleSound,
                    colors = SwitchDefaults.colors(checkedTrackColor = colors.chromeAccent),
                    modifier = Modifier.testTag("settings_sound_switch")
                )
            }
        }
    }
}

@Composable
fun TajweedLegendDialog(
    onDismiss: () -> Unit
) {
    val colors = LocalMushafColors.current

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = colors.chromeSurface),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.5.dp, colors.frameSecondary.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                .testTag("tajweed_legend_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IslamicStarIcon(
                            tintPrimary = colors.chromeAccent,
                            tintSecondary = colors.frameSecondary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.tajweed_legend),
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 17.sp,
                            color = colors.inkText
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Filled.Close,
                            contentDescription = "إغلاق",
                            tint = colors.secondaryInk
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TajweedRuleRow(
                    color = colors.tajweed.maddaRed,
                    title = "المدود (الأحمر)",
                    description = "مد طبيعي، مد جائز، ومد واجب/لازم (٢ أو ٤ أو ٦ حركات).",
                    example = "وَلَا ٱلضَّآلِّينَ"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TajweedRuleRow(
                    color = colors.tajweed.ghunnahGreen,
                    title = "الغنة والإخفاء (الأخضر)",
                    description = "مواضع الغنة الظاهرة، الإخفاء، الإقلاب، والإدغام بغنة.",
                    example = "مِن قَبْلِكَ • مِمَّا"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TajweedRuleRow(
                    color = colors.tajweed.qalqalahBlue,
                    title = "القلقلة (الأزرق)",
                    description = "اهتزاز الصوت عند سكون حروف (ق ط ب ج د).",
                    example = "يَجْعَلُونَ • رَزَقْنَٰهُمْ"
                )
                Spacer(modifier = Modifier.height(10.dp))
                TajweedRuleRow(
                    color = colors.tajweed.idghamGray,
                    title = "الإدغام والحروف الصامتة (الرمادي)",
                    description = "الإدغام بلا غنة، همزة الوصل، واللام الشمسية التي لا تُنطق.",
                    example = "مِن رَّبِّهِمْ • ٱلرَّحْمَٰنِ"
                )
            }
        }
    }
}

@Composable
private fun TajweedRuleRow(
    color: Color,
    title: String,
    description: String,
    example: String
) {
    val colors = LocalMushafColors.current
    Surface(
        color = colors.paperBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    color = color
                )
                Text(
                    text = description,
                    fontFamily = CairoUiFontFamily,
                    fontSize = 12.sp,
                    color = colors.secondaryInk,
                    lineHeight = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = example,
                fontFamily = AmiriQuranFontFamily,
                fontSize = 15.sp,
                color = color
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun SearchAndIndexSheet(
    searchQuery: String,
    searchResults: List<SearchResultItem>,
    isSearching: Boolean,
    bookmarks: List<BookmarkItem>,
    currentPage: Int,
    onQueryChange: (String) -> Unit,
    onSelectSearchResult: (SearchResultItem) -> Unit,
    onJumpToPage: (Int) -> Unit,
    onLongPressSurah: (Int) -> Unit,
    onRemoveBookmark: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalMushafColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) }
    var surahFilter by remember { mutableStateOf("") }
    var pageInput by remember(currentPage) { mutableStateOf(currentPage.toString()) }

    val tabs = listOf("البحث", "السور", "الأجزاء", "الصفحة والعلامات")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.chromeSurface,
        contentColor = colors.chromeOnSurface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.86f)
        ) {
            Text(
                text = "البحث والفهرس الشامل",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = colors.inkText,
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            TabRow(
                selectedTabIndex = selectedTab,
                containerColor = colors.chromeSurface,
                contentColor = colors.chromeAccent,
                indicator = { tabPositions ->
                    TabRowDefaults.SecondaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTab]),
                        color = colors.chromeAccent
                    )
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        text = {
                            Text(
                                text = title,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                fontWeight = if (selectedTab == index) FontWeight.Bold else FontWeight.Medium,
                                maxLines = 1
                            )
                        }
                    )
                }
            }

            when (selectedTab) {
                // 0: Verse & Word Search + Quick Surah matches
                0 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = onQueryChange,
                            placeholder = {
                                Text(
                                    text = "ابحث بكلمة أو آية أو اسم سورة…",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 13.sp
                                )
                            },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onQueryChange("") }) {
                                        Icon(imageVector = Icons.Filled.Close, contentDescription = "مسح")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quran_search_input")
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        val matchingSurahs = remember(searchQuery) {
                            val norm = ArabicTextUtils.normalizeArabic(searchQuery)
                            if (norm.isEmpty()) emptyList()
                            else QuranMetadataCatalog.surahs.filter {
                                ArabicTextUtils.normalizeArabic(it.arabicName).contains(norm) ||
                                    it.number.toString() == searchQuery.trim()
                            }
                        }

                        if (isSearching) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.chromeAccent
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text = "جاري البحث في كتاب الله…",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 13.sp,
                                    color = colors.secondaryInk
                                )
                            }
                        }

                        LazyColumn(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            if (matchingSurahs.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "السور المطابقة",
                                        fontFamily = CairoUiFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = colors.chromeAccent
                                    )
                                }
                                items(matchingSurahs, key = { "surah_${it.number}" }) { surah ->
                                    SurahRowCard(
                                        surah = surah,
                                        onClick = { onJumpToPage(surah.startPage) },
                                        onLongPress = { onLongPressSurah(surah.number) }
                                    )
                                }
                            }

                            if (searchResults.isNotEmpty()) {
                                item {
                                    Text(
                                        text = "الآيات المطابقة (${ArabicTextUtils.toArabicDigits(searchResults.size)})",
                                        fontFamily = CairoUiFontFamily,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = colors.chromeAccent,
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                items(searchResults, key = { it.globalAyahNumber }) { item ->
                                    Surface(
                                        color = colors.paperBackground,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, colors.frameSecondary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
                                            .clickable { onSelectSearchResult(item) }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = "${item.surahName} • آية ${ArabicTextUtils.toArabicDigits(item.ayahNumber)}",
                                                    fontFamily = CairoUiFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = colors.chromeAccent
                                                )
                                                Text(
                                                    text = "صفحة ${ArabicTextUtils.toArabicDigits(item.pageNumber)}",
                                                    fontFamily = CairoUiFontFamily,
                                                    fontSize = 11.sp,
                                                    color = colors.secondaryInk
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = item.text,
                                                fontFamily = AmiriQuranFontFamily,
                                                fontSize = 17.sp,
                                                lineHeight = 30.sp,
                                                color = colors.inkText
                                            )
                                        }
                                    }
                                }
                            } else if (searchQuery.trim().length >= 2 && !isSearching && matchingSurahs.isEmpty()) {
                                item {
                                    Text(
                                        text = "لم يتم العثور على نتائج مطابقة. جرّب كلمة أخرى.",
                                        fontFamily = CairoUiFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.secondaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp)
                                    )
                                }
                            } else if (searchQuery.trim().length < 2) {
                                item {
                                    Text(
                                        text = "اكتب كلمتين أو أكثر للبحث الشامل في آيات القرآن الكريم وسوره.",
                                        fontFamily = CairoUiFontFamily,
                                        fontSize = 13.sp,
                                        color = colors.secondaryInk,
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(24.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                // 1: All 114 Surahs Index
                1 -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        OutlinedTextField(
                            value = surahFilter,
                            onValueChange = { surahFilter = it },
                            placeholder = {
                                Text("تصفية باسم السورة أو رقمها…", fontFamily = CairoUiFontFamily, fontSize = 13.sp)
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        val filteredSurahs = remember(surahFilter) {
                            val norm = ArabicTextUtils.normalizeArabic(surahFilter)
                            if (norm.isEmpty()) QuranMetadataCatalog.surahs
                            else QuranMetadataCatalog.surahs.filter {
                                ArabicTextUtils.normalizeArabic(it.arabicName).contains(norm) ||
                                    it.number.toString() == surahFilter.trim()
                            }
                        }
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 24.dp)
                        ) {
                            items(filteredSurahs, key = { it.number }) { surah ->
                                SurahRowCard(
                                    surah = surah,
                                    onClick = { onJumpToPage(surah.startPage) },
                                    onLongPress = { onLongPressSurah(surah.number) }
                                )
                            }
                        }
                    }
                }

                // 2: 30 Juz & 60 Hizb Navigation
                2 -> {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(QuranMetadataCatalog.juzList, key = { it.number }) { juz ->
                            val firstHizb = (juz.number - 1) * 2 + 1
                            val hizb1 = QuranMetadataCatalog.hizbList[firstHizb - 1]
                            val hizb2 = QuranMetadataCatalog.hizbList[firstHizb]
                            val firstSurah = QuranMetadataCatalog.getSurahByNumber(juz.firstSurahNumber)

                            Surface(
                                color = colors.paperBackground,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .border(1.dp, colors.frameSecondary.copy(alpha = 0.28f), RoundedCornerShape(14.dp))
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { onJumpToPage(juz.startPage) }
                                            .padding(4.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                text = juz.arabicName,
                                                fontFamily = CairoUiFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 15.sp,
                                                color = colors.inkText
                                            )
                                            Text(
                                                text = "يبدأ من سورة ${firstSurah.arabicName}",
                                                fontFamily = CairoUiFontFamily,
                                                fontSize = 11.sp,
                                                color = colors.secondaryInk
                                            )
                                        }
                                        Surface(
                                            color = colors.chromeAccent.copy(alpha = 0.14f),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text(
                                                text = "صفحة ${ArabicTextUtils.toArabicDigits(juz.startPage)}",
                                                fontFamily = CairoUiFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp,
                                                color = colors.chromeAccent,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf(hizb1, hizb2).forEach { hizb ->
                                            Surface(
                                                color = colors.frameAccentFill,
                                                shape = RoundedCornerShape(10.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onJumpToPage(hizb.startPage) }
                                            ) {
                                                Text(
                                                    text = "الحزب ${ArabicTextUtils.toArabicDigits(hizb.number)} • ص ${ArabicTextUtils.toArabicDigits(hizb.startPage)}",
                                                    fontFamily = CairoUiFontFamily,
                                                    fontSize = 12.sp,
                                                    color = colors.inkText,
                                                    textAlign = TextAlign.Center,
                                                    modifier = Modifier.padding(vertical = 8.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // 3: Direct Page Jump & Bookmarks
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(
                            text = "الانتقال السريع برقم الصفحة (١ – ٦٠٤)",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.inkText
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = pageInput,
                                onValueChange = { value ->
                                    if (value.length <= 3 && value.all { it.isDigit() }) {
                                        pageInput = value
                                    }
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Number,
                                    imeAction = ImeAction.Go
                                ),
                                keyboardActions = KeyboardActions(
                                    onGo = {
                                        pageInput.toIntOrNull()?.let { p ->
                                            onJumpToPage(p.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES))
                                        }
                                    }
                                ),
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("direct_page_input")
                            )
                            Button(
                                onClick = {
                                    pageInput.toIntOrNull()?.let { p ->
                                        onJumpToPage(p.coerceIn(1, QuranMetadataCatalog.TOTAL_PAGES))
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                                modifier = Modifier.testTag("direct_page_go_button")
                            ) {
                                Text("انتقال", fontFamily = CairoUiFontFamily)
                            }
                        }

                        Spacer(modifier = Modifier.height(18.dp))
                        Text(
                            text = "العلامات المرجعية المحفوظة",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = colors.inkText
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        if (bookmarks.isEmpty()) {
                            Text(
                                text = "لا توجد علامات محفوظة بعد. اضغط مطوّلاً على أي آية لحفظها.",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 13.sp,
                                color = colors.secondaryInk,
                                modifier = Modifier.padding(vertical = 12.dp)
                            )
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 24.dp)
                            ) {
                                items(bookmarks, key = { it.globalAyahNumber }) { bookmark ->
                                    Surface(
                                        color = colors.paperBackground,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .border(1.dp, bookmark.color.colorHex.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                            .clickable { onJumpToPage(bookmark.pageNumber) }
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Filled.Bookmark,
                                                contentDescription = bookmark.color.arabicLabel,
                                                tint = bookmark.color.colorHex,
                                                modifier = Modifier.size(22.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = "${bookmark.surahName} • آية ${ArabicTextUtils.toArabicDigits(bookmark.ayahNumber)} • صفحة ${ArabicTextUtils.toArabicDigits(bookmark.pageNumber)}",
                                                    fontFamily = CairoUiFontFamily,
                                                    fontWeight = FontWeight.Bold,
                                                    fontSize = 12.sp,
                                                    color = bookmark.color.colorHex
                                                )
                                                Spacer(modifier = Modifier.height(4.dp))
                                                Text(
                                                    text = bookmark.ayahPreview,
                                                    fontFamily = AmiriQuranFontFamily,
                                                    fontSize = 15.sp,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis,
                                                    color = colors.inkText
                                                )
                                            }
                                            IconButton(onClick = { onRemoveBookmark(bookmark.globalAyahNumber) }) {
                                                Icon(
                                                    imageVector = Icons.Filled.DeleteOutline,
                                                    contentDescription = "حذف العلامة",
                                                    tint = colors.secondaryInk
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
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun SurahRowCard(
    surah: SurahMetadata,
    onClick: () -> Unit,
    onLongPress: () -> Unit
) {
    val colors = LocalMushafColors.current
    Surface(
        color = colors.paperBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, colors.frameSecondary.copy(alpha = 0.25f), RoundedCornerShape(12.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongPress
            )
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(colors.frameAccentFill)
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.6f), CircleShape)
                ) {
                    Text(
                        text = ArabicTextUtils.toArabicDigits(surah.number),
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = colors.chromeAccent
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "سورة ${surah.arabicName}",
                        fontFamily = AmiriClassicalFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.inkText
                    )
                    Text(
                        text = "${surah.revelationType.arabicLabel} • ${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية (اضغط مطولاً للتفاصيل)",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.secondaryInk
                    )
                }
            }

            Surface(
                color = colors.chromeAccent.copy(alpha = 0.12f),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "ص ${ArabicTextUtils.toArabicDigits(surah.startPage)}",
                    fontFamily = CairoUiFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = colors.chromeAccent,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }
    }
}
