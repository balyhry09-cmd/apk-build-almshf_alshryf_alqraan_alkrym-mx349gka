package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

val LocalMushafColors = staticCompositionLocalOf { CreamMushafColors }

@Composable
fun MushafTheme(
    paperMode: PaperThemeMode = PaperThemeMode.CREAM,
    content: @Composable () -> Unit
) {
    val mushafColors = mushafColorsFor(paperMode)

    val colorScheme = if (mushafColors.isDark) {
        darkColorScheme(
            primary = mushafColors.chromeAccent,
            onPrimary = Color(0xFF0A1410),
            primaryContainer = Color(0xFF1D3B2E),
            onPrimaryContainer = Color(0xFFCDE9DA),
            secondary = mushafColors.frameSecondary,
            onSecondary = Color(0xFF1A1405),
            background = mushafColors.paperBackground,
            onBackground = mushafColors.inkText,
            surface = mushafColors.chromeSurface,
            onSurface = mushafColors.chromeOnSurface,
            surfaceVariant = Color(0xFF1E2823),
            onSurfaceVariant = mushafColors.secondaryInk,
            outline = mushafColors.frameSecondary.copy(alpha = 0.45f)
        )
    } else {
        lightColorScheme(
            primary = mushafColors.framePrimary,
            onPrimary = Color.White,
            primaryContainer = mushafColors.frameAccentFill,
            onPrimaryContainer = mushafColors.inkText,
            secondary = mushafColors.frameSecondary,
            onSecondary = Color.White,
            background = mushafColors.paperBackground,
            onBackground = mushafColors.inkText,
            surface = mushafColors.chromeSurface,
            onSurface = mushafColors.chromeOnSurface,
            surfaceVariant = mushafColors.paperVignette,
            onSurfaceVariant = mushafColors.secondaryInk,
            outline = mushafColors.frameSecondary.copy(alpha = 0.45f)
        )
    }

    CompositionLocalProvider(
        LocalMushafColors provides mushafColors,
        LocalLayoutDirection provides LayoutDirection.Rtl
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = MushafTypography,
            content = content
        )
    }
}
