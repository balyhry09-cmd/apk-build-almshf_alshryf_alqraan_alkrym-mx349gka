package com.example.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.data.model.AyahItem
import com.example.data.model.BookmarkItem
import com.example.data.model.PageUiState
import com.example.ui.theme.LocalMushafColors
import com.example.ui.theme.MushafFrameStyle
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.sin

/**
 * RTL Book-style HorizontalPager with strict single-page isolation at rest
 * and a realistic 3D curved paper Page Curl animation with fold crease & cast shadows.
 */
@Composable
fun BookFlipPager(
    pagerState: PagerState,
    pagesMap: Map<Int, PageUiState>,
    frameStyle: MushafFrameStyle,
    tajweedEnabled: Boolean,
    fontSizeScale: Float,
    highlightedAyahGlobalNumber: Int?,
    bookmarksByAyah: Map<Int, BookmarkItem>,
    starredAyahIds: Set<Int>,
    notedAyahIds: Set<Int>,
    onEnsurePageLoaded: (Int) -> Unit,
    onSingleTap: () -> Unit,
    onAyahLongPress: (AyahItem) -> Unit,
    onSurahLongPress: (Int) -> Unit,
    onRetryPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val mushafColors = LocalMushafColors.current
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl

    HorizontalPager(
        state = pagerState,
        beyondViewportPageCount = 1,
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
    ) { pageIndex ->
        val pageNumber = pageIndex + 1

        LaunchedEffect(pageNumber) {
            onEnsurePageLoaded(pageNumber)
        }

        val pageState = pagesMap[pageNumber] ?: PageUiState.Loading
        val pageOffset = (pagerState.currentPage - pageIndex) + pagerState.currentPageOffsetFraction
        val absOffset = abs(pageOffset)
        val isTurningLeaf = pageOffset >= 0f && pageOffset < 0.999f
        val isUnderLeaf = pageOffset < 0f && pageOffset > -0.999f

        val pageZIndex = when {
            isTurningLeaf -> 1f
            isUnderLeaf -> 0f
            else -> -1f
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(pageZIndex)
                .graphicsLayer {
                    // Cancel HorizontalPager's flat slide so pages turn cleanly in place like a real book
                    translationX = if (isRtl) {
                        -pageOffset * size.width
                    } else {
                        pageOffset * size.width
                    }

                    // Keep resting & underlying pages 100% full-scale with zero neighbor peeks
                    scaleX = 1f
                    scaleY = 1f

                    // Hide pages outside the active 2-page turn pair
                    alpha = if (absOffset >= 0.999f) 0f else 1f

                    // Subtle 3D lift along the spine for the turning leaf
                    if (pageOffset in 0.001f..0.998f) {
                        cameraDistance = 32f * density
                        transformOrigin = if (isRtl) {
                            TransformOrigin(1f, 0.5f)
                        } else {
                            TransformOrigin(0f, 0.5f)
                        }
                        val spineLiftAngle = (pageOffset * 9f).coerceIn(0f, 9f)
                        rotationY = if (isRtl) spineLiftAngle else -spineLiftAngle
                    } else {
                        rotationY = 0f
                    }
                }
                .clipToBounds()
                .drawWithContent {
                    if (absOffset >= 0.999f) return@drawWithContent

                    if (pageOffset <= 0.001f) {
                        // Resting page or flat underlying revealed page
                        drawContent()
                        if (pageOffset < -0.001f) {
                            // Subtle ambient shadow from the lifted page above
                            val dimAlpha = (absOffset * 0.20f).coerceIn(0f, 0.20f)
                            drawRect(color = Color.Black.copy(alpha = dimAlpha))
                        }
                        return@drawWithContent
                    }

                    // Realistic 3D curved paper curl for turning leaf (0 < t < 1)
                    val t = pageOffset.coerceIn(0f, 1f)
                    val arc = sin(t * PI).toFloat().coerceIn(0f, 1f)
                    val curlPresence = (arc * 0.85f + 0.15f) * (1f - t * 0.22f)

                    val w = size.width
                    val h = size.height
                    val bow = 22.dp.toPx() * arc

                    val paperHighlight = if (mushafColors.isDark) {
                        lerp(mushafColors.paperBackground, Color.White, 0.16f)
                    } else {
                        lerp(mushafColors.paperBackground, Color.White, 0.40f)
                    }
                    val paperEdgeColor = lerp(mushafColors.paperVignette, Color.Black, 0.12f)
                    val paperCreaseShadow = lerp(mushafColors.paperVignette, Color.Black, 0.28f)

                    if (isRtl) {
                        // Peels from Left (0) toward Right spine (w)
                        val peelX = (w * t).coerceIn(0f, w)
                        val flapWidth = (minOf(peelX * 0.90f, w * 0.29f) * (0.32f + 0.68f * arc))
                            .coerceAtLeast(0f)

                        // Clip front content along the subtle arched crease line [peelX .. w]
                        val frontClipPath = Path().apply {
                            moveTo(peelX, 0f)
                            quadraticTo((peelX - bow).coerceAtLeast(0f), h * 0.5f, peelX, h)
                            lineTo(w, h)
                            lineTo(w, 0f)
                            close()
                        }
                        clipPath(frontClipPath) {
                            this@drawWithContent.drawContent()
                        }

                        // Soft inner crease shadow on the front face right next to peelX
                        val frontShadowW = 18.dp.toPx().coerceAtMost(w - peelX)
                        if (frontShadowW > 1f) {
                            drawRect(
                                brush = Brush.horizontalGradient(
                                    colors = listOf(
                                        Color.Black.copy(alpha = 0.18f * curlPresence),
                                        Color.Transparent
                                    ),
                                    startX = peelX - bow * 0.5f,
                                    endX = peelX + frontShadowW
                                ),
                                topLeft = Offset((peelX - bow).coerceAtLeast(0f), 0f),
                                size = Size(frontShadowW + bow, h)
                            )
                        }

                        // Curled-back paper flap + faint mirrored back-page text + cast shadow onto underlying page
                        if (flapWidth > 2f) {
                            val flapLeftCenter = (peelX - bow - flapWidth).coerceAtLeast(0f)
                            val flapLeftCorner = (peelX - flapWidth * 0.85f).coerceAtLeast(0f)
                            val shadowW = (34.dp.toPx() * curlPresence).coerceAtLeast(0f)
                            val shadowLeft = (flapLeftCenter - shadowW).coerceAtLeast(0f)

                            if (flapLeftCenter > shadowLeft + 1f) {
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            Color.Black.copy(alpha = 0.32f * curlPresence)
                                        ),
                                        startX = shadowLeft,
                                        endX = flapLeftCenter + 5.dp.toPx()
                                    ),
                                    topLeft = Offset(shadowLeft, 0f),
                                    size = Size((flapLeftCenter - shadowLeft) + 7.dp.toPx(), h)
                                )
                            }

                            val flapPath = Path().apply {
                                moveTo(peelX, 0f)
                                quadraticTo((peelX - bow).coerceAtLeast(0f), h * 0.5f, peelX, h)
                                lineTo(flapLeftCorner, h)
                                quadraticTo(flapLeftCenter, h * 0.5f, flapLeftCorner, 0f)
                                close()
                            }

                            clipPath(flapPath) {
                                // Opaque paper base blocks the underlying page cleanly
                                drawRect(color = mushafColors.paperBackground)
                                // Faint horizontally mirrored text bleed-through on the back of the page
                                withTransform({
                                    scale(scaleX = -1f, scaleY = 1f, pivot = Offset(peelX, h * 0.5f))
                                }) {
                                    this@drawWithContent.drawContent()
                                }
                                // Translucent cylindrical paper shading veil (~84% opacity -> ~16% ghost text)
                                drawPath(
                                    path = flapPath,
                                    brush = Brush.horizontalGradient(
                                        0.00f to paperEdgeColor.copy(alpha = 0.88f),
                                        0.30f to mushafColors.paperBackground.copy(alpha = 0.84f),
                                        0.70f to paperHighlight.copy(alpha = 0.82f),
                                        1.00f to paperCreaseShadow.copy(alpha = 0.90f),
                                        startX = flapLeftCenter,
                                        endX = peelX
                                    )
                                )
                            }
                            drawPath(
                                path = flapPath,
                                color = mushafColors.frameSecondary.copy(alpha = 0.36f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    } else {
                        // LTR fallback: peels from Right (w) toward Left spine (0)
                        val peelX = (w * (1f - t)).coerceIn(0f, w)
                        val flapWidth = (minOf((w - peelX) * 0.90f, w * 0.29f) * (0.32f + 0.68f * arc))
                            .coerceAtLeast(0f)

                        val frontClipPath = Path().apply {
                            moveTo(0f, 0f)
                            lineTo(peelX, 0f)
                            quadraticTo((peelX + bow).coerceAtMost(w), h * 0.5f, peelX, h)
                            lineTo(0f, h)
                            close()
                        }
                        clipPath(frontClipPath) {
                            this@drawWithContent.drawContent()
                        }

                        if (flapWidth > 2f) {
                            val flapRightCenter = (peelX + bow + flapWidth).coerceAtMost(w)
                            val flapRightCorner = (peelX + flapWidth * 0.85f).coerceAtMost(w)
                            val shadowW = (34.dp.toPx() * curlPresence).coerceAtLeast(0f)
                            val shadowRight = (flapRightCenter + shadowW).coerceAtMost(w)

                            if (shadowRight > flapRightCenter + 1f) {
                                drawRect(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color.Black.copy(alpha = 0.32f * curlPresence),
                                            Color.Transparent
                                        ),
                                        startX = flapRightCenter - 5.dp.toPx(),
                                        endX = shadowRight
                                    ),
                                    topLeft = Offset((flapRightCenter - 7.dp.toPx()).coerceAtLeast(0f), 0f),
                                    size = Size((shadowRight - flapRightCenter) + 7.dp.toPx(), h)
                                )
                            }

                            val flapPath = Path().apply {
                                moveTo(peelX, 0f)
                                quadraticTo((peelX + bow).coerceAtMost(w), h * 0.5f, peelX, h)
                                lineTo(flapRightCorner, h)
                                quadraticTo(flapRightCenter, h * 0.5f, flapRightCorner, 0f)
                                close()
                            }

                            clipPath(flapPath) {
                                drawRect(color = mushafColors.paperBackground)
                                withTransform({
                                    scale(scaleX = -1f, scaleY = 1f, pivot = Offset(peelX, h * 0.5f))
                                }) {
                                    this@drawWithContent.drawContent()
                                }
                                drawPath(
                                    path = flapPath,
                                    brush = Brush.horizontalGradient(
                                        0.00f to paperCreaseShadow.copy(alpha = 0.90f),
                                        0.30f to paperHighlight.copy(alpha = 0.82f),
                                        0.70f to mushafColors.paperBackground.copy(alpha = 0.84f),
                                        1.00f to paperEdgeColor.copy(alpha = 0.88f),
                                        startX = peelX,
                                        endX = flapRightCenter
                                    )
                                )
                            }
                            drawPath(
                                path = flapPath,
                                color = mushafColors.frameSecondary.copy(alpha = 0.36f),
                                style = Stroke(width = 1.dp.toPx())
                            )
                        }
                    }
                }
        ) {
            MushafPageView(
                pageNumber = pageNumber,
                pageState = pageState,
                frameStyle = frameStyle,
                tajweedEnabled = tajweedEnabled,
                fontSizeScale = fontSizeScale,
                highlightedAyahGlobalNumber = highlightedAyahGlobalNumber,
                bookmarksByAyah = bookmarksByAyah,
                starredAyahIds = starredAyahIds,
                notedAyahIds = notedAyahIds,
                onSingleTap = onSingleTap,
                onAyahLongPress = onAyahLongPress,
                onSurahLongPress = onSurahLongPress,
                onRetry = onRetryPage
            )
        }
    }
}
