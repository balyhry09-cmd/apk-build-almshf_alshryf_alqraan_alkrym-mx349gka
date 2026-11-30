package com.example.ui.components

import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SurahMetadata
import com.example.ui.theme.AmiriClassicalFontFamily
import com.example.ui.theme.CairoUiFontFamily
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import com.example.util.ArabicTextUtils

/**
 * 100% Edge-to-Edge full-screen Mushaf paper surface (Ayah-app style),
 * extending cleanly under system bars with zero outer frames or corner ornaments.
 */
@Composable
fun MushafOrnateFrame(
    @Suppress("UNUSED_PARAMETER") frameStyle: MushafFrameStyle,
    modifier: Modifier = Modifier,
    edgeToEdgeContent: Boolean = false,
    content: @Composable () -> Unit
) {
    val colors = LocalMushafColors.current
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    Box(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .drawBehind {
                // Full-bleed paper background filling 100% of viewport edge-to-edge
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(colors.paperBackground, colors.paperVignette.copy(alpha = 0.45f)),
                        center = Offset(size.width / 2f, size.height / 2f),
                        radius = size.maxDimension * 0.85f
                    )
                )
            }
            .then(
                if (edgeToEdgeContent) {
                    Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Vertical))
                } else {
                    Modifier
                        .windowInsetsPadding(WindowInsets.safeDrawing)
                        .padding(
                            horizontal = if (isLandscape) 24.dp else 16.dp,
                            vertical = if (isLandscape) 6.dp else 8.dp
                        )
                }
            )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds()
        ) {
            content()
        }
    }
}

fun DrawScope.drawRubElHizbStar(
    center: Offset,
    radius: Float,
    fillColor: Color,
    strokeColor: Color,
    innerDotColor: Color
) {
    val side = radius * 1.414f
    val topLeft = Offset(center.x - side / 2f, center.y - side / 2f)
    val rectSize = Size(side, side)

    drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
    drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = Stroke(width = 1.1.dp.toPx()))

    rotate(degrees = 45f, pivot = center) {
        drawRect(color = fillColor, topLeft = topLeft, size = rectSize)
        drawRect(color = strokeColor, topLeft = topLeft, size = rectSize, style = Stroke(width = 1.1.dp.toPx()))
    }
    drawCircle(color = innerDotColor, radius = radius * 0.22f, center = center)
}

/**
 * Clean, calm Surah header cartouche (Ayah-app style).
 * Supports Long Press to reveal the Surah Info Card.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SurahHeaderCartouche(
    surah: SurahMetadata,
    onSingleTap: () -> Unit,
    onLongPressSurah: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(colors.surahBannerBg.copy(alpha = 0.82f))
            .border(
                width = 1.dp,
                color = colors.surahBannerBorder.copy(alpha = 0.48f),
                shape = RoundedCornerShape(10.dp)
            )
            .combinedClickable(
                onClick = { onSingleTap() },
                onLongClick = { onLongPressSurah(surah.number) }
            )
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .testTag("surah_banner_${surah.number}"),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = surah.revelationType.arabicLabel,
                fontFamily = CairoUiFontFamily,
                fontSize = 10.sp,
                color = colors.secondaryInk,
                maxLines = 1
            )
            Text(
                text = "سُورَةُ ${surah.arabicName}",
                fontFamily = AmiriClassicalFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = colors.inkText,
                textAlign = TextAlign.Center,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 6.dp)
            )
            Text(
                text = "${ArabicTextUtils.toArabicDigits(surah.ayahCount)} آية",
                fontFamily = CairoUiFontFamily,
                fontSize = 10.sp,
                color = colors.secondaryInk,
                maxLines = 1
            )
        }
    }
}

/**
 * Islamic 8-pointed star icon (NO rainbow!) for Tajweed & page emblems.
 */
@Composable
fun IslamicStarIcon(
    tintPrimary: Color,
    tintSecondary: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(22.dp)
            .drawBehind {
                drawRubElHizbStar(
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * 0.36f,
                    fillColor = tintSecondary.copy(alpha = 0.22f),
                    strokeColor = tintPrimary,
                    innerDotColor = tintSecondary
                )
            }
    )
}

/**
 * Calm, minimal bottom page number footer inside each Mushaf page.
 */
@Composable
fun PageNumberMedallion(
    pageNumber: Int,
    modifier: Modifier = Modifier
) {
    val colors = LocalMushafColors.current
    Box(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 2.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = ArabicTextUtils.toArabicDigits(pageNumber),
            fontFamily = AmiriClassicalFontFamily,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            color = colors.secondaryInk
        )
    }
}
