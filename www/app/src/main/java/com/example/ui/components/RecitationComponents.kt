package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Headphones
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AudioDownloadState
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.RecitationPlaybackState
import com.example.data.model.ReciterCatalog
import com.example.data.model.ReciterInfo
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.util.ArabicTextUtils

@Composable
fun FloatingRecitationPlayerBar(
    playbackState: RecitationPlaybackState,
    onTogglePlayPause: () -> Unit,
    onNextAyah: () -> Unit,
    onPreviousAyah: () -> Unit,
    onStop: () -> Unit,
    onOpenTeacherSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val surah = remember(playbackState.surahNumber) {
        QuranMetadataCatalog.getSurahByNumber(playbackState.surahNumber)
    }

    AnimatedVisibility(
        visible = playbackState.isActive,
        enter = slideInVertically { it } + fadeIn(),
        exit = slideOutVertically { it } + fadeOut(),
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 12.dp, vertical = 8.dp)
    ) {
        Surface(
            color = colors.chromeSurface,
            shape = RoundedCornerShape(18.dp),
            shadowElevation = 10.dp,
            tonalElevation = 8.dp,
            modifier = Modifier
                .fillMaxWidth()
                .border(1.2.dp, colors.frameSecondary.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                .testTag("floating_recitation_player")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "سورة ${surah.arabicName} • الآية ${ArabicTextUtils.toArabicDigits(playbackState.currentAyah)}",
                                fontFamily = AmiriClassicalFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = colors.inkText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (playbackState.isPlayingOfflineFile) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Icon(
                                    imageVector = Icons.Filled.CloudDone,
                                    contentDescription = "تشغيل أوفلاين",
                                    tint = colors.chromeAccent,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                        val repeatSummary = buildString {
                            append("${playbackState.reciter.arabicName} (${playbackState.reciter.styleLabel})")
                            if (playbackState.totalAyahRepeats > 1) {
                                append(" • تكرار الآية ${ArabicTextUtils.toArabicDigits(playbackState.currentAyahRepeat)}/${ArabicTextUtils.toArabicDigits(playbackState.totalAyahRepeats)}")
                            }
                            if (playbackState.totalRangeRepeats == 0 || playbackState.totalRangeRepeats > 1) {
                                val totalLabel = if (playbackState.totalRangeRepeats == 0) "∞" else ArabicTextUtils.toArabicDigits(playbackState.totalRangeRepeats)
                                append(" • المقطع ${ArabicTextUtils.toArabicDigits(playbackState.currentRangeRepeat)}/$totalLabel")
                            }
                        }
                        Text(
                            text = repeatSummary,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onPreviousAyah, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Filled.SkipPrevious,
                                contentDescription = "الآية السابقة",
                                tint = colors.chromeOnSurface
                            )
                        }

                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(colors.chromeAccent)
                                .clickable(onClick = onTogglePlayPause)
                                .testTag("player_play_pause_button")
                        ) {
                            if (playbackState.isBuffering) {
                                CircularProgressIndicator(
                                    color = colors.paperBackground,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = if (playbackState.isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                                    contentDescription = if (playbackState.isPlaying) "إيقاف مؤقت" else "تشغيل",
                                    tint = colors.paperBackground
                                )
                            }
                        }

                        IconButton(onClick = onNextAyah, modifier = Modifier.size(36.dp)) {
                            Icon(
                                imageVector = Icons.Filled.SkipNext,
                                contentDescription = "الآية التالية",
                                tint = colors.chromeOnSurface
                            )
                        }

                        IconButton(
                            onClick = onOpenTeacherSheet,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("player_open_teacher_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Tune,
                                contentDescription = "إعدادات التلاوة والتكرار",
                                tint = colors.chromeAccent
                            )
                        }

                        IconButton(
                            onClick = onStop,
                            modifier = Modifier
                                .size(36.dp)
                                .testTag("player_stop_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Stop,
                                contentDescription = "إيقاف التلاوة",
                                tint = colors.secondaryInk
                            )
                        }
                    }
                }

                if (playbackState.durationMs > 0) {
                    Spacer(modifier = Modifier.height(6.dp))
                    val progress = (playbackState.positionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
                    LinearProgressIndicator(
                        progress = { progress },
                        color = colors.chromeAccent,
                        trackColor = colors.frameSecondary.copy(alpha = 0.2f),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.dp)
                            .clip(RoundedCornerShape(2.dp))
                    )
                }

                playbackState.errorMessage?.let { err ->
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = err,
                        fontFamily = CairoUiFontFamily,
                        fontSize = 11.sp,
                        color = colors.tajweed.maddaRed
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReciterTeacherSheet(
    currentSurahNumber: Int,
    pageAyahRange: Pair<Int, Int>?,
    selectedReciterId: String,
    downloadState: AudioDownloadState,
    offlineVersionTick: Int,
    countDownloadedInSurah: (reciterId: String, surahNumber: Int) -> Int,
    onSelectReciter: (String) -> Unit,
    onStartRecitation: (reciter: ReciterInfo, surahNumber: Int, startAyah: Int, endAyah: Int, ayahRepeat: Int, rangeRepeat: Int) -> Unit,
    onDownloadRange: (reciter: ReciterInfo, surahNumber: Int, startAyah: Int, endAyah: Int) -> Unit,
    onCancelDownload: () -> Unit,
    onDeleteSurahDownloads: (reciterId: String, surahNumber: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val colors = LocalMushafColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var chosenReciterId by remember(selectedReciterId) { mutableStateOf(selectedReciterId) }
    var chosenSurahNumber by remember(currentSurahNumber) { mutableIntStateOf(currentSurahNumber) }
    val surahMeta = remember(chosenSurahNumber) { QuranMetadataCatalog.getSurahByNumber(chosenSurahNumber) }

    var startAyah by remember(chosenSurahNumber, pageAyahRange) {
        mutableIntStateOf(
            if (chosenSurahNumber == currentSurahNumber && pageAyahRange != null) {
                pageAyahRange.first.coerceIn(1, surahMeta.ayahCount)
            } else 1
        )
    }
    var endAyah by remember(chosenSurahNumber, pageAyahRange) {
        mutableIntStateOf(
            if (chosenSurahNumber == currentSurahNumber && pageAyahRange != null) {
                pageAyahRange.second.coerceIn(1, surahMeta.ayahCount)
            } else surahMeta.ayahCount
        )
    }
    var ayahRepeat by remember { mutableIntStateOf(1) }
    var rangeRepeat by remember { mutableIntStateOf(1) }
    var showSurahDropdown by remember { mutableStateOf(false) }

    val chosenReciter = remember(chosenReciterId) { ReciterCatalog.getById(chosenReciterId) }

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
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Headphones,
                        contentDescription = null,
                        tint = colors.chromeAccent
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "المقرئ المعلم والتلاوة الصوتية",
                        fontFamily = CairoUiFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = colors.inkText
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(imageVector = Icons.Filled.Close, contentDescription = "إغلاق")
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 1. Reciter Selection + Offline Download Status per Reciter
            Text(
                text = "اختر القارئ (مع التحميل للاستماع أوفلاين)",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.secondaryInk
            )
            Spacer(modifier = Modifier.height(8.dp))

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ReciterCatalog.reciters.forEach { reciter ->
                    val isSelected = reciter.id == chosenReciterId
                    val downloadedCount = remember(offlineVersionTick, reciter.id, chosenSurahNumber) {
                        countDownloadedInSurah(reciter.id, chosenSurahNumber)
                    }
                    val isFullDownloaded = downloadedCount >= surahMeta.ayahCount
                    val isDownloadingThis = downloadState.isDownloading &&
                        downloadState.reciterId == reciter.id &&
                        downloadState.surahNumber == chosenSurahNumber

                    Surface(
                        color = if (isSelected) colors.chromeAccent.copy(alpha = 0.13f) else colors.paperBackground,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(
                                width = if (isSelected) 1.8.dp else 1.dp,
                                color = if (isSelected) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.25f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                chosenReciterId = reciter.id
                                onSelectReciter(reciter.id)
                            }
                            .testTag("reciter_card_${reciter.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = reciter.arabicName,
                                    fontFamily = AmiriClassicalFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = if (isSelected) colors.chromeAccent else colors.inkText
                                )
                                Text(
                                    text = "${reciter.styleLabel} • ${reciter.qualityLabel} • سورة ${surahMeta.arabicName}: ${ArabicTextUtils.toArabicDigits(downloadedCount)}/${ArabicTextUtils.toArabicDigits(surahMeta.ayahCount)}",
                                    fontFamily = CairoUiFontFamily,
                                    fontSize = 11.sp,
                                    color = colors.secondaryInk
                                )
                            }

                            if (isDownloadingThis) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.chromeAccent
                                )
                            } else if (isFullDownloaded) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Filled.CloudDone,
                                        contentDescription = "محملة بالكامل",
                                        tint = colors.chromeAccent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    IconButton(
                                        onClick = { onDeleteSurahDownloads(reciter.id, chosenSurahNumber) },
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.DeleteOutline,
                                            contentDescription = "حذف الملفات المحملة",
                                            tint = colors.secondaryInk,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            } else {
                                IconButton(
                                    onClick = {
                                        onDownloadRange(reciter, chosenSurahNumber, 1, surahMeta.ayahCount)
                                    },
                                    modifier = Modifier.testTag("download_surah_${reciter.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Download,
                                        contentDescription = "تحميل السورة أوفلاين",
                                        tint = colors.chromeAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Download progress banner
            if (downloadState.isDownloading || downloadState.statusMessage != null || downloadState.errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    color = colors.frameAccentFill,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = downloadState.errorMessage ?: downloadState.statusMessage.orEmpty(),
                                fontFamily = CairoUiFontFamily,
                                fontSize = 12.sp,
                                color = if (downloadState.errorMessage != null) colors.tajweed.maddaRed else colors.inkText,
                                modifier = Modifier.weight(1f)
                            )
                            if (downloadState.isDownloading) {
                                Text(
                                    text = "إلغاء",
                                    fontFamily = CairoUiFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp,
                                    color = colors.tajweed.maddaRed,
                                    modifier = Modifier
                                        .clickable(onClick = onCancelDownload)
                                        .padding(horizontal = 8.dp)
                                )
                            }
                        }
                        if (downloadState.isDownloading && downloadState.totalFiles > 0) {
                            Spacer(modifier = Modifier.height(6.dp))
                            LinearProgressIndicator(
                                progress = { downloadState.completedFiles.toFloat() / downloadState.totalFiles.toFloat() },
                                color = colors.chromeAccent,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${ArabicTextUtils.toArabicDigits(downloadState.completedFiles)} من ${ArabicTextUtils.toArabicDigits(downloadState.totalFiles)} آية",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 11.sp,
                                color = colors.secondaryInk
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = colors.frameSecondary.copy(alpha = 0.25f))
            Spacer(modifier = Modifier.height(14.dp))

            // 2. Range Selector (Surah + From Ayah -> To Ayah)
            Text(
                text = "تحديد نطاق القراءة والحفظ",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 14.sp,
                color = colors.secondaryInk
            )
            Spacer(modifier = Modifier.height(8.dp))

            Box {
                Surface(
                    color = colors.paperBackground,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, colors.frameSecondary.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                        .clickable { showSurahDropdown = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "سورة ${surahMeta.arabicName} (${ArabicTextUtils.toArabicDigits(surahMeta.ayahCount)} آية)",
                            fontFamily = AmiriClassicalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = "تغيير السورة",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            color = colors.chromeAccent
                        )
                    }
                }

                DropdownMenu(
                    expanded = showSurahDropdown,
                    onDismissRequest = { showSurahDropdown = false }
                ) {
                    QuranMetadataCatalog.surahs.forEach { s ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = "${ArabicTextUtils.toArabicDigits(s.number)}. سورة ${s.arabicName}",
                                    fontFamily = CairoUiFontFamily
                                )
                            },
                            onClick = {
                                chosenSurahNumber = s.number
                                startAyah = 1
                                endAyah = s.ayahCount
                                showSurahDropdown = false
                            }
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Quick range presets
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        startAyah = 1
                        endAyah = surahMeta.ayahCount
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("السورة كاملة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                }
                if (chosenSurahNumber == currentSurahNumber && pageAyahRange != null) {
                    OutlinedButton(
                        onClick = {
                            startAyah = pageAyahRange.first.coerceIn(1, surahMeta.ayahCount)
                            endAyah = pageAyahRange.second.coerceIn(startAyah, surahMeta.ayahCount)
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("آيات هذه الصفحة", fontFamily = CairoUiFontFamily, fontSize = 12.sp)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AyahStepperBox(
                    label = "من الآية",
                    value = startAyah,
                    onDecrement = { if (startAyah > 1) startAyah-- },
                    onIncrement = {
                        if (startAyah < endAyah) startAyah++
                        else if (startAyah < surahMeta.ayahCount) {
                            startAyah++
                            endAyah = startAyah
                        }
                    },
                    modifier = Modifier.weight(1f)
                )
                AyahStepperBox(
                    label = "إلى الآية",
                    value = endAyah,
                    onDecrement = { if (endAyah > startAyah) endAyah-- },
                    onIncrement = { if (endAyah < surahMeta.ayahCount) endAyah++ },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 3. Per-Ayah Repeat & Range Repeat
            Text(
                text = "تكرار كل آية",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = colors.secondaryInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 2, 3, 5, 7, 10).forEach { count ->
                    RepeatChip(
                        label = if (count == 1) "بدون" else "${ArabicTextUtils.toArabicDigits(count)} مرات",
                        selected = ayahRepeat == count,
                        onClick = { ayahRepeat = count }
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = "تكرار المقطع بالكامل",
                fontFamily = CairoUiFontFamily,
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = colors.secondaryInk
            )
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(1, 2, 3, 5, 10, 0).forEach { count ->
                    RepeatChip(
                        label = when (count) {
                            0 -> "مستمر (∞)"
                            1 -> "مرة واحدة"
                            else -> "${ArabicTextUtils.toArabicDigits(count)} مرات"
                        },
                        selected = rangeRepeat == count,
                        onClick = { rangeRepeat = count }
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = {
                        onDownloadRange(chosenReciter, chosenSurahNumber, startAyah, endAyah)
                    },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Download,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("تحميل النطاق", fontFamily = CairoUiFontFamily, fontSize = 13.sp)
                }

                Button(
                    onClick = {
                        onStartRecitation(
                            chosenReciter,
                            chosenSurahNumber,
                            startAyah,
                            endAyah,
                            ayahRepeat,
                            rangeRepeat
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                    modifier = Modifier
                        .weight(1.2f)
                        .testTag("start_teacher_recitation_button")
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("بدء التلاوة", fontFamily = CairoUiFontFamily, fontSize = 14.sp)
                }
            }
        }
    }
}

@Composable
private fun AyahStepperBox(
    label: String,
    value: Int,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    Surface(
        color = colors.paperBackground,
        shape = RoundedCornerShape(12.dp),
        modifier = modifier.border(1.dp, colors.frameSecondary.copy(alpha = 0.3f), RoundedCornerShape(12.dp))
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(8.dp)
        ) {
            Text(
                text = label,
                fontFamily = CairoUiFontFamily,
                fontSize = 11.sp,
                color = colors.secondaryInk
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                IconButton(onClick = onDecrement, modifier = Modifier.size(34.dp)) {
                    Icon(imageVector = Icons.Filled.Remove, contentDescription = "إنقاص", tint = colors.inkText)
                }
                Text(
                    text = ArabicTextUtils.toArabicDigits(value),
                    fontFamily = AmiriClassicalFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 19.sp,
                    color = colors.chromeAccent
                )
                IconButton(onClick = onIncrement, modifier = Modifier.size(34.dp)) {
                    Icon(imageVector = Icons.Filled.Add, contentDescription = "زيادة", tint = colors.inkText)
                }
            }
        }
    }
}

@Composable
private fun RepeatChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = LocalMushafColors.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(18.dp))
            .background(if (selected) colors.chromeAccent else colors.paperBackground)
            .border(
                width = 1.dp,
                color = if (selected) colors.chromeAccent else colors.frameSecondary.copy(alpha = 0.35f),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Icon(
            imageVector = Icons.Filled.Repeat,
            contentDescription = null,
            tint = if (selected) colors.paperBackground else colors.secondaryInk,
            modifier = Modifier.size(14.dp)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            fontFamily = CairoUiFontFamily,
            fontSize = 12.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) colors.paperBackground else colors.inkText
        )
    }
}
