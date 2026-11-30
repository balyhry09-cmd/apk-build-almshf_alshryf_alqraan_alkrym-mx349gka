package com.example.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

enum class PaperThemeMode(val displayNameAr: String) {
    CREAM("ورق كريمي"),
    WHITE("أبيض ناصع"),
    GREEN("أخضر هادئ"),
    NIGHT("ليلي داكن")
}

enum class MushafFrameStyle(val displayNameAr: String) {
    MADINAH_ORNATE("إطار المدينة"),
    ANDALUSIAN_ARCH("الإطار الأندلسي"),
    MINIMAL_CLASSIC("كلاسيكي هادئ")
}

@Immutable
data class TajweedPalette(
    val maddaRed: Color,
    val ghunnahGreen: Color,
    val qalqalahBlue: Color,
    val idghamGray: Color
)

@Immutable
data class MushafColors(
    val mode: PaperThemeMode,
    val isDark: Boolean,
    val paperBackground: Color,
    val paperVignette: Color,
    val outerSurround: Color,
    val inkText: Color,
    val secondaryInk: Color,
    val ayahMarkerColor: Color,
    val framePrimary: Color,
    val frameSecondary: Color,
    val frameAccentFill: Color,
    val surahBannerBg: Color,
    val surahBannerBorder: Color,
    val chromeSurface: Color,
    val chromeOnSurface: Color,
    val chromeAccent: Color,
    val selectedAyahHighlight: Color,
    val tajweed: TajweedPalette
)

val CreamMushafColors = MushafColors(
    mode = PaperThemeMode.CREAM,
    isDark = false,
    paperBackground = Color(0xFFF8F1DF),
    paperVignette = Color(0xFFEDE1C4),
    outerSurround = Color(0xFFE7D9BA),
    inkText = Color(0xFF1D1811),
    secondaryInk = Color(0xFF6B5A3E),
    ayahMarkerColor = Color(0xFF9C711E),
    framePrimary = Color(0xFF165B42),
    frameSecondary = Color(0xFFB5892E),
    frameAccentFill = Color(0xFFF1E6CC),
    surahBannerBg = Color(0xFFEFE4C8),
    surahBannerBorder = Color(0xFF9E7422),
    chromeSurface = Color(0xF5F6EEDF),
    chromeOnSurface = Color(0xFF1D1811),
    chromeAccent = Color(0xFF165B42),
    selectedAyahHighlight = Color(0x40D4AF37),
    tajweed = TajweedPalette(
        maddaRed = Color(0xFFB71C1C),
        ghunnahGreen = Color(0xFF157A3D),
        qalqalahBlue = Color(0xFF1565C0),
        idghamGray = Color(0xFF7D8590)
    )
)

val WhiteMushafColors = MushafColors(
    mode = PaperThemeMode.WHITE,
    isDark = false,
    paperBackground = Color(0xFFFCFBF8),
    paperVignette = Color(0xFFF1EFE9),
    outerSurround = Color(0xFFEAE7DF),
    inkText = Color(0xFF14171A),
    secondaryInk = Color(0xFF5A626A),
    ayahMarkerColor = Color(0xFF175C43),
    framePrimary = Color(0xFF175C43),
    frameSecondary = Color(0xFFC29738),
    frameAccentFill = Color(0xFFF3F1EA),
    surahBannerBg = Color(0xFFF3F0E6),
    surahBannerBorder = Color(0xFF175C43),
    chromeSurface = Color(0xF5FFFFFF),
    chromeOnSurface = Color(0xFF14171A),
    chromeAccent = Color(0xFF175C43),
    selectedAyahHighlight = Color(0x33175C43),
    tajweed = TajweedPalette(
        maddaRed = Color(0xFFC62828),
        ghunnahGreen = Color(0xFF1B7A43),
        qalqalahBlue = Color(0xFF1565C0),
        idghamGray = Color(0xFF848D97)
    )
)

val GreenMushafColors = MushafColors(
    mode = PaperThemeMode.GREEN,
    isDark = false,
    paperBackground = Color(0xFFEAF3EA),
    paperVignette = Color(0xFFD7E8D8),
    outerSurround = Color(0xFFCEE1D0),
    inkText = Color(0xFF112318),
    secondaryInk = Color(0xFF456651),
    ayahMarkerColor = Color(0xFF145C3E),
    framePrimary = Color(0xFF135339),
    frameSecondary = Color(0xFFA9802A),
    frameAccentFill = Color(0xFFDDECD9),
    surahBannerBg = Color(0xFFDCEBD8),
    surahBannerBorder = Color(0xFF135339),
    chromeSurface = Color(0xF5E9F2E9),
    chromeOnSurface = Color(0xFF112318),
    chromeAccent = Color(0xFF135339),
    selectedAyahHighlight = Color(0x382E7D32),
    tajweed = TajweedPalette(
        maddaRed = Color(0xFFB71C1C),
        ghunnahGreen = Color(0xFF0E6B33),
        qalqalahBlue = Color(0xFF0D47A1),
        idghamGray = Color(0xFF6B7B73)
    )
)

val NightMushafColors = MushafColors(
    mode = PaperThemeMode.NIGHT,
    isDark = true,
    paperBackground = Color(0xFF000000),
    paperVignette = Color(0xFF050706),
    outerSurround = Color(0xFF000000),
    inkText = Color(0xFFEDE4D0),
    secondaryInk = Color(0xFFA69E8B),
    ayahMarkerColor = Color(0xFFD4AF4F),
    framePrimary = Color(0xFF3FA37A),
    frameSecondary = Color(0xFFC9A245),
    frameAccentFill = Color(0xFF19221E),
    surahBannerBg = Color(0xFF1A231F),
    surahBannerBorder = Color(0xFFC9A245),
    chromeSurface = Color(0xF218201C),
    chromeOnSurface = Color(0xFFEDE4D0),
    chromeAccent = Color(0xFF4AB88A),
    selectedAyahHighlight = Color(0x45D4AF4F),
    tajweed = TajweedPalette(
        maddaRed = Color(0xFFFF6B6B),
        ghunnahGreen = Color(0xFF56D88F),
        qalqalahBlue = Color(0xFF64B5F6),
        idghamGray = Color(0xFF939DA7)
    )
)

fun mushafColorsFor(mode: PaperThemeMode): MushafColors = when (mode) {
    PaperThemeMode.CREAM -> CreamMushafColors
    PaperThemeMode.WHITE -> WhiteMushafColors
    PaperThemeMode.GREEN -> GreenMushafColors
    PaperThemeMode.NIGHT -> NightMushafColors
}
