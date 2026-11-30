package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.PageUiState
import com.example.data.model.QuranMetadataCatalog
import com.example.data.model.TasmeeSessionState
import com.example.data.model.TasmeeWordStatus
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.AmiriQuranFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import com.example.util.ArabicTextUtils

@Composable
fun TasmeeModeView(
    state: TasmeeSessionState,
    pageState: PageUiState,
    frameStyle: MushafFrameStyle,
    tajweedEnabled: Boolean,
    onRetryPage: (Int) -> Unit,
    onStartListening: () -> Unit,
    onStopListening: () -> Unit,
    onResetPage: () -> Unit,
    onRevealHint: () -> Unit,
    onNextPage: () -> Unit,
    onExit: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val context = LocalContext.current
    var permissionDeniedMessage by remember { mutableStateOf<String?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedMessage = null
            onStartListening()
        } else {
            permissionDeniedMessage = context.getString(R.string.mic_permission_required)
        }
    }

    val surahMeta = remember(state.pageNumber) {
        QuranMetadataCatalog.surahForPage(state.pageNumber)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(colors.paperBackground)
    ) {
        // Top Tasmee' Control Bar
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
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("tasmee_exit_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "العودة للمصحف",
                            tint = colors.chromeOnSurface
                        )
                    }
                    Column {
                        Text(
                            text = "التسميع الذكي • سورة ${surahMeta.arabicName}",
                            fontFamily = AmiriClassicalFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = colors.inkText
                        )
                        Text(
                            text = "صفحة ${ArabicTextUtils.toArabicDigits(state.pageNumber)} • صحيح: ${ArabicTextUtils.toArabicDigits(state.correctCount)} • أخطاء: ${ArabicTextUtils.toArabicDigits(state.mistakeCount)}",
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk
                        )
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onRevealHint,
                        enabled = !state.isPageCompleted,
                        modifier = Modifier.testTag("tasmee_hint_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Lightbulb,
                            contentDescription = "تلميح الكلمة التالية",
                            tint = colors.frameSecondary
                        )
                    }
                    IconButton(
                        onClick = onResetPage,
                        modifier = Modifier.testTag("tasmee_reset_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "إعادة اختبار الصفحة",
                            tint = colors.chromeOnSurface
                        )
                    }
                }
            }
        }

        // Clean Cream/White Mushaf Paper Sheet for Tasmee' (No cropped PNG images!)
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .testTag("tasmee_clean_mushaf_container")
        ) {
            TasmeeCleanPaperPage(
                state = state,
                pageState = pageState,
                onRetryPage = onRetryPage,
                modifier = Modifier.fillMaxSize()
            )

            androidx.compose.animation.AnimatedVisibility(
                visible = state.isPageCompleted,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    color = colors.chromeSurface.copy(alpha = 0.96f),
                    shadowElevation = 10.dp,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.5.dp, colors.chromeAccent, RoundedCornerShape(16.dp))
                        .testTag("tasmee_page_completed_banner")
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = colors.chromeAccent,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "أحسنت! أتممت تسميع الصفحة ${ArabicTextUtils.toArabicDigits(state.pageNumber)}",
                                fontFamily = CairoUiFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = colors.chromeAccent
                            )
                        }
                        if (state.pageNumber < QuranMetadataCatalog.TOTAL_PAGES) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Button(
                                onClick = onNextPage,
                                colors = ButtonDefaults.buttonColors(containerColor = colors.chromeAccent),
                                modifier = Modifier.testTag("tasmee_next_page_button")
                            ) {
                                Text("تسميع الصفحة التالية", fontFamily = CairoUiFontFamily)
                            }
                        }
                    }
                }
            }
        }

        // Bottom Continuous Voice Recognition Dock
        Surface(
            color = colors.chromeSurface,
            tonalElevation = 8.dp,
            shadowElevation = 10.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
            ) {
                val activeNotice = permissionDeniedMessage
                    ?: state.sttErrorMessage
                    ?: state.lastMistakeNotice

                if (!activeNotice.isNullOrBlank()) {
                    val isErrorOrMistake = permissionDeniedMessage != null ||
                        state.sttErrorMessage != null ||
                        state.lastMistakeNotice != null
                    Surface(
                        color = if (isErrorOrMistake) colors.tajweed.maddaRed.copy(alpha = 0.12f)
                        else colors.frameAccentFill,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp)
                    ) {
                        Text(
                            text = activeNotice,
                            fontFamily = CairoUiFontFamily,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = colors.tajweed.maddaRed,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                if (state.liveTranscript.isNotBlank()) {
                    Text(
                        text = "المسموع: ${state.liveTranscript}",
                        fontFamily = CairoUiFontFamily,
                        fontSize = 12.sp,
                        color = colors.secondaryInk,
                        maxLines = 1,
                        modifier = Modifier.padding(bottom = 6.dp)
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    val pulseScale = if (state.isListening) {
                        1f + (state.rmsLevel * 0.25f)
                    } else {
                        1f
                    }

                    val infiniteTransition = rememberInfiniteTransition(label = "micPulse")
                    val ringScale by infiniteTransition.animateFloat(
                        initialValue = 1f,
                        targetValue = 1.18f,
                        animationSpec = infiniteRepeatable(
                            animation = tween(900),
                            repeatMode = RepeatMode.Reverse
                        ),
                        label = "ring"
                    )

                    Box(contentAlignment = Alignment.Center) {
                        if (state.isListening) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .scale(ringScale * pulseScale)
                                    .clip(CircleShape)
                                    .background(colors.tajweed.maddaRed.copy(alpha = 0.2f))
                            )
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(54.dp)
                                .clip(CircleShape)
                                .background(
                                    if (state.isListening) colors.tajweed.maddaRed
                                    else colors.chromeAccent
                                )
                                .clickable {
                                    if (state.isListening) {
                                        onStopListening()
                                    } else {
                                        val hasPerm = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.RECORD_AUDIO
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (hasPerm) {
                                            permissionDeniedMessage = null
                                            onStartListening()
                                        } else {
                                            micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                        }
                                    }
                                }
                                .testTag("tasmee_mic_button")
                        ) {
                            Icon(
                                imageVector = if (state.isListening) Icons.Filled.Stop else Icons.Filled.Mic,
                                contentDescription = if (state.isListening) "إيقاف الميكروفون" else "بدء التسميع الصوتي",
                                tint = colors.paperBackground,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column {
                        Text(
                            text = if (state.isListening) "يستمع الآن دون انقطاع…" else "اضغط لبدء التسميع بالصوت",
                            fontFamily = CairoUiFontFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = if (state.isListening) colors.tajweed.maddaRed else colors.inkText
                        )
                        Text(
                            text = if (state.isListening) {
                                "اقرأ بتأنٍّ وستظهر كلمات الآيات في مكانها تباعاً"
                            } else {
                                "الآيات مخفية تماماً وأرقام الآيات فقط ظاهرة — ابدأ التسميع"
                            },
                            fontFamily = CairoUiFontFamily,
                            fontSize = 11.sp,
                            color = colors.secondaryInk
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TasmeeCleanPaperPage(
    state: TasmeeSessionState,
    pageState: PageUiState,
    onRetryPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    val fallbackSurah = remember(state.pageNumber) { QuranMetadataCatalog.surahForPage(state.pageNumber) }
    val fallbackJuz = remember(state.pageNumber) { QuranMetadataCatalog.juzForPage(state.pageNumber) }
    val fallbackHizb = remember(state.pageNumber) { QuranMetadataCatalog.hizbForPage(state.pageNumber) }

    MushafOrnateFrame(
        frameStyle = MushafFrameStyle.MINIMAL_CLASSIC,
        edgeToEdgeContent = false,
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 10.dp, vertical = 8.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val pageData = (pageState as? PageUiState.Ready)?.pageData
            val displaySurah = if (pageData != null) {
                QuranMetadataCatalog.getSurahByNumber(pageData.primarySurahNumber)
            } else {
                fallbackSurah
            }
            val displayJuz = pageData?.juzNumber ?: fallbackJuz.number
            val displayHizb = pageData?.hizbNumber ?: fallbackHizb

            // Top Mushaf sheet header (Surah Name & Juz/Hizb)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "سورة ${displaySurah.arabicName}",
                    fontFamily = AmiriClassicalFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = colors.secondaryInk
                )
                Text(
                    text = "الجزء ${ArabicTextUtils.toArabicDigits(displayJuz)} • الحزب ${ArabicTextUtils.toArabicDigits(displayHizb)}",
                    fontFamily = AmiriClassicalFontFamily,
                    fontSize = 12.5.sp,
                    color = colors.secondaryInk
                )
            }

            HorizontalDivider(
                color = colors.frameSecondary.copy(alpha = 0.35f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 4.dp)
            )

            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                when (pageState) {
                    is PageUiState.Loading -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            CircularProgressIndicator(color = colors.framePrimary)
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = "جاري تجهيز آيات الصفحة للتسميع…",
                                fontFamily = CairoUiFontFamily,
                                fontSize = 13.5.sp,
                                color = colors.secondaryInk
                            )
                        }
                    }
                    is PageUiState.Error -> {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(
                                text = pageState.message,
                                fontFamily = CairoUiFontFamily,
                                fontSize = 13.5.sp,
                                color = colors.inkText,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = { onRetryPage(state.pageNumber) },
                                colors = ButtonDefaults.buttonColors(containerColor = colors.framePrimary)
                            ) {
                                Text(text = stringResource(R.string.retry_load), fontFamily = CairoUiFontFamily)
                            }
                        }
                    }
                    is PageUiState.Ready -> {
                        val wordsByAyah = remember(state.words) {
                            state.words.groupBy { it.ayahGlobalNumber }
                        }
                        val scrollState = rememberScrollState()

                        CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(scrollState)
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = if (state.pageNumber <= 2) Alignment.CenterHorizontally else Alignment.Start
                            ) {
                                pageState.pageData.ayahs.forEach { ayah ->
                                    if (ayah.numberInSurah == 1) {
                                        val sMeta = QuranMetadataCatalog.getSurahByNumber(ayah.surahNumber)
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(colors.surahBannerBg.copy(alpha = 0.85f))
                                                .border(1.dp, colors.frameSecondary.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                                                .padding(vertical = 6.dp, horizontal = 12.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "سُورَةُ ${sMeta.arabicName}",
                                                fontFamily = AmiriQuranFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 17.sp,
                                                color = colors.inkText
                                            )
                                        }
                                        if (ayah.surahNumber != 1 && ayah.surahNumber != 9) {
                                            Text(
                                                text = "بِسْمِ ٱللَّهِ ٱلرَّحْمَـٰنِ ٱلرَّحِيمِ",
                                                fontFamily = AmiriQuranFontFamily,
                                                fontSize = 19.sp,
                                                color = colors.framePrimary,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(bottom = 8.dp)
                                            )
                                        }
                                    }

                                    val ayahSlots = wordsByAyah[ayah.globalNumber].orEmpty()
                                    if (ayahSlots.isNotEmpty()) {
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(
                                                7.dp,
                                                if (state.pageNumber <= 2) Alignment.CenterHorizontally else Alignment.Start
                                            ),
                                            verticalArrangement = Arrangement.spacedBy(6.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(bottom = 10.dp)
                                        ) {
                                            ayahSlots.forEach { slot ->
                                                val isCursor = slot.status == TasmeeWordStatus.HIDDEN &&
                                                    slot.id == state.cursorIndex &&
                                                    !state.isPageCompleted
                                                val isMistake = slot.status == TasmeeWordStatus.MISTAKE
                                                val isVisible = slot.status != TasmeeWordStatus.HIDDEN

                                                Box(
                                                    modifier = Modifier
                                                        .clip(RoundedCornerShape(6.dp))
                                                        .background(
                                                            when {
                                                                isMistake -> colors.tajweed.maddaRed.copy(alpha = 0.14f)
                                                                isCursor -> colors.chromeAccent.copy(alpha = 0.09f)
                                                                else -> colors.paperBackground.copy(alpha = 0f)
                                                            }
                                                        )
                                                        .then(
                                                            if (isCursor || isMistake) {
                                                                Modifier.border(
                                                                    width = 1.dp,
                                                                    color = if (isMistake) colors.tajweed.maddaRed.copy(alpha = 0.5f)
                                                                    else colors.chromeAccent.copy(alpha = 0.45f),
                                                                    shape = RoundedCornerShape(6.dp)
                                                                )
                                                            } else {
                                                                Modifier
                                                            }
                                                        )
                                                        .padding(horizontal = 3.dp, vertical = 1.dp)
                                                ) {
                                                    Text(
                                                        text = slot.displayUthmaniWord,
                                                        fontFamily = AmiriQuranFontFamily,
                                                        fontSize = 22.sp,
                                                        lineHeight = 36.sp,
                                                        color = if (isMistake) colors.tajweed.maddaRed else colors.inkText,
                                                        modifier = Modifier.alpha(if (isVisible) 1f else 0f)
                                                    )
                                                }
                                            }

                                            // Ornate Ayah number marker ALWAYS visible in place
                                            Text(
                                                text = "(${ArabicTextUtils.toArabicDigits(ayah.numberInSurah)})",
                                                fontFamily = AmiriQuranFontFamily,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 18.sp,
                                                lineHeight = 36.sp,
                                                color = colors.ayahMarkerColor,
                                                modifier = Modifier.padding(horizontal = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            PageNumberMedallion(
                pageNumber = state.pageNumber,
                modifier = Modifier.padding(top = 2.dp)
            )
        }
    }
}
