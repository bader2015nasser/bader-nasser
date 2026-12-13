package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemePalette(
    val previewSurface: Color,
    val previewChrome: Color,
    val previewAccent: Color
) {
    ROYAL_NAVY(
        previewSurface = Color(0xFF142030),
        previewChrome = Color(0xFF0B131E),
        previewAccent = Color(0xFFE5B54B)
    ),
    EMERALD_LUXE(
        previewSurface = Color(0xFF0D221D),
        previewChrome = Color(0xFF064E3B),
        previewAccent = Color(0xFF10B981)
    ),
    SAPPHIRE_TECH(
        previewSurface = Color(0xFF0F1D34),
        previewChrome = Color(0xFF0C4A6E),
        previewAccent = Color(0xFF38BDF8)
    ),
    INDIGO_AMETHYST(
        previewSurface = Color(0xFF181330),
        previewChrome = Color(0xFF3B0764),
        previewAccent = Color(0xFFA78BFA)
    ),
    COPPER_BRONZE(
        previewSurface = Color(0xFF221814),
        previewChrome = Color(0xFF451A03),
        previewAccent = Color(0xFFF59E0B)
    ),
    SLATE_TEAL(
        previewSurface = Color(0xFF112126),
        previewChrome = Color(0xFF134E4A),
        previewAccent = Color(0xFF2DD4BF)
    );

    companion object {
        fun fromKey(raw: String?): AppThemePalette =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: ROYAL_NAVY
    }
}

enum class PdfColorTheme(
    val previewPrimary: Color,
    val previewAccent: Color
) {
    MATCH_APP(Color(0xFF102A43), Color(0xFFD4A017)),
    CLASSIC_NAVY(Color(0xFF102A43), Color(0xFFD4A017)),
    EMERALD_FINANCE(Color(0xFF064E3B), Color(0xFF10B981)),
    ROYAL_SAPPHIRE(Color(0xFF0C4A6E), Color(0xFF38BDF8)),
    PURPLE_LUXURY(Color(0xFF3B0764), Color(0xFFA78BFA)),
    WARM_BURGUNDY(Color(0xFF451A03), Color(0xFFF59E0B)),
    MODERN_SLATE(Color(0xFF1E293B), Color(0xFF2DD4BF));

    companion object {
        fun fromKey(raw: String?): PdfColorTheme =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: MATCH_APP
    }
}

@Immutable
data class HesabSemanticColors(
    val isDark: Boolean,
    val palette: AppThemePalette,
    val bg: Color,
    val card: Color,
    val cardBorder: Color,
    val surfaceElevated: Color,
    val topBarBg: Color,
    val navBarBg: Color,
    val navBarSelectedText: Color,
    val gold: Color,
    val onGold: Color,
    val goldBadgeBg: Color,
    val goldBadgeBorder: Color,
    val red: Color,
    val redBadgeBg: Color,
    val redBadgeBorder: Color,
    val green: Color,
    val greenBadgeBg: Color,
    val greenBadgeBorder: Color,
    val neutral: Color,
    val neutralBadgeBg: Color,
    val neutralBadgeBorder: Color,
    val textPrimary: Color,
    val textSecondary: Color
)

private fun buildSemanticColors(palette: AppThemePalette, dark: Boolean): HesabSemanticColors {
    val red = if (dark) Color(0xFFEF4444) else Color(0xFFDC2626)
    val redBg = if (dark) Color(0x29EF4444) else Color(0x1ADC2626)
    val redBorder = if (dark) Color(0x59EF4444) else Color(0x4DDC2626)
    val green = if (dark) Color(0xFF22C55E) else Color(0xFF16A34A)
    val greenBg = if (dark) Color(0x2922C55E) else Color(0x1A16A34A)
    val greenBorder = if (dark) Color(0x5922C55E) else Color(0x4D16A34A)
    val neutral = if (dark) Color(0xFFCBD5E1) else Color(0xFF475569)
    val neutralBg = if (dark) Color(0x2494A3B8) else Color(0x1A64748B)
    val neutralBorder = if (dark) Color(0x4794A3B8) else Color(0x4064748B)
    val textPrimary = if (dark) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    val textSecondary = if (dark) Color(0xFFCBD5E1) else Color(0xFF334155)

    return when (palette) {
        AppThemePalette.ROYAL_NAVY -> if (dark) {
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF0B131E), card = Color(0xFF142030), cardBorder = Color(0xFF223347),
                surfaceElevated = Color(0xFF1A2A3E), topBarBg = Color(0xFF0B131E),
                navBarBg = Color(0xFF060D17), navBarSelectedText = Color(0xFFFDE68A),
                gold = Color(0xFFE5B54B), onGold = Color(0xFF0B131E),
                goldBadgeBg = Color(0x26E5B54B), goldBadgeBorder = Color(0x59E5B54B),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFF2F5F8), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFE2E8F0),
                surfaceElevated = Color(0xFFEDF2F6), topBarBg = Color(0xFF0B131E),
                navBarBg = Color(0xFF132236), navBarSelectedText = Color(0xFFFDE68A),
                gold = Color(0xFFE5B54B), onGold = Color(0xFF0B131E),
                goldBadgeBg = Color(0xFFFFF8E8), goldBadgeBorder = Color(0xFFF1DFB8),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }

        AppThemePalette.EMERALD_LUXE -> if (dark) {
            val accent = Color(0xFF10B981)
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF061411), card = Color(0xFF0D221D), cardBorder = Color(0xFF183A31),
                surfaceElevated = Color(0xFF132E27), topBarBg = Color(0xFF061411),
                navBarBg = Color(0xFF040D0B), navBarSelectedText = Color(0xFF6EE7B7),
                gold = accent, onGold = Color(0xFF04120E),
                goldBadgeBg = accent.copy(alpha = 0.16f), goldBadgeBorder = accent.copy(alpha = 0.38f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            val accent = Color(0xFF059669)
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFEFF7F4), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFD1E7DD),
                surfaceElevated = Color(0xFFE2F1EB), topBarBg = Color(0xFF064E3B),
                navBarBg = Color(0xFF04382B), navBarSelectedText = Color(0xFFA7F3D0),
                gold = accent, onGold = Color.White,
                goldBadgeBg = accent.copy(alpha = 0.12f), goldBadgeBorder = accent.copy(alpha = 0.34f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }

        AppThemePalette.SAPPHIRE_TECH -> if (dark) {
            val accent = Color(0xFF38BDF8)
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF07101F), card = Color(0xFF0F1D34), cardBorder = Color(0xFF1C3154),
                surfaceElevated = Color(0xFF152744), topBarBg = Color(0xFF07101F),
                navBarBg = Color(0xFF050A14), navBarSelectedText = Color(0xFFBAE6FD),
                gold = accent, onGold = Color(0xFF061322),
                goldBadgeBg = accent.copy(alpha = 0.16f), goldBadgeBorder = accent.copy(alpha = 0.38f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            val accent = Color(0xFF0284C7)
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFEEF4FB), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFD3E2F4),
                surfaceElevated = Color(0xFFE2ECF8), topBarBg = Color(0xFF0C4A6E),
                navBarBg = Color(0xFF08334D), navBarSelectedText = Color(0xFFBAE6FD),
                gold = accent, onGold = Color.White,
                goldBadgeBg = accent.copy(alpha = 0.12f), goldBadgeBorder = accent.copy(alpha = 0.34f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }

        AppThemePalette.INDIGO_AMETHYST -> if (dark) {
            val accent = Color(0xFFA78BFA)
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF0E0B1D), card = Color(0xFF181330), cardBorder = Color(0xFF2B2252),
                surfaceElevated = Color(0xFF201A3F), topBarBg = Color(0xFF0E0B1D),
                navBarBg = Color(0xFF090714), navBarSelectedText = Color(0xFFDDD6FE),
                gold = accent, onGold = Color(0xFF120B29),
                goldBadgeBg = accent.copy(alpha = 0.16f), goldBadgeBorder = accent.copy(alpha = 0.38f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            val accent = Color(0xFF6D28D9)
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFF4F2FC), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFDDD6FE),
                surfaceElevated = Color(0xFFECE8FA), topBarBg = Color(0xFF3B0764),
                navBarBg = Color(0xFF270644), navBarSelectedText = Color(0xFFDDD6FE),
                gold = accent, onGold = Color.White,
                goldBadgeBg = accent.copy(alpha = 0.12f), goldBadgeBorder = accent.copy(alpha = 0.34f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }

        AppThemePalette.COPPER_BRONZE -> if (dark) {
            val accent = Color(0xFFF59E0B)
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF140E0C), card = Color(0xFF221814), cardBorder = Color(0xFF3C2A22),
                surfaceElevated = Color(0xFF2C1F1A), topBarBg = Color(0xFF140E0C),
                navBarBg = Color(0xFF0C0807), navBarSelectedText = Color(0xFFFDE68A),
                gold = accent, onGold = Color(0xFF1C1006),
                goldBadgeBg = accent.copy(alpha = 0.16f), goldBadgeBorder = accent.copy(alpha = 0.38f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            val accent = Color(0xFFB45309)
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFFAF5F0), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFEBD9C8),
                surfaceElevated = Color(0xFFF3EAE0), topBarBg = Color(0xFF451A03),
                navBarBg = Color(0xFF2E1102), navBarSelectedText = Color(0xFFFDE68A),
                gold = accent, onGold = Color.White,
                goldBadgeBg = accent.copy(alpha = 0.12f), goldBadgeBorder = accent.copy(alpha = 0.34f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }

        AppThemePalette.SLATE_TEAL -> if (dark) {
            val accent = Color(0xFF2DD4BF)
            HesabSemanticColors(
                isDark = true, palette = palette,
                bg = Color(0xFF091316), card = Color(0xFF112126), cardBorder = Color(0xFF1D373F),
                surfaceElevated = Color(0xFF162B31), topBarBg = Color(0xFF091316),
                navBarBg = Color(0xFF050C0E), navBarSelectedText = Color(0xFF99F6E4),
                gold = accent, onGold = Color(0xFF041715),
                goldBadgeBg = accent.copy(alpha = 0.16f), goldBadgeBorder = accent.copy(alpha = 0.38f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        } else {
            val accent = Color(0xFF0F766E)
            HesabSemanticColors(
                isDark = false, palette = palette,
                bg = Color(0xFFEFF9F8), card = Color(0xFFFFFFFF), cardBorder = Color(0xFFCCEAE6),
                surfaceElevated = Color(0xFFE2F3F1), topBarBg = Color(0xFF134E4A),
                navBarBg = Color(0xFF0B3330), navBarSelectedText = Color(0xFF99F6E4),
                gold = accent, onGold = Color.White,
                goldBadgeBg = accent.copy(alpha = 0.12f), goldBadgeBorder = accent.copy(alpha = 0.34f),
                red = red, redBadgeBg = redBg, redBadgeBorder = redBorder,
                green = green, greenBadgeBg = greenBg, greenBadgeBorder = greenBorder,
                neutral = neutral, neutralBadgeBg = neutralBg, neutralBadgeBorder = neutralBorder,
                textPrimary = textPrimary, textSecondary = textSecondary
            )
        }
    }
}

private fun buildMaterialColorScheme(semantic: HesabSemanticColors): ColorScheme =
    if (semantic.isDark) {
        darkColorScheme(
            primary = semantic.gold,
            onPrimary = semantic.onGold,
            primaryContainer = semantic.surfaceElevated,
            onPrimaryContainer = semantic.gold,
            secondary = semantic.gold,
            onSecondary = semantic.onGold,
            secondaryContainer = semantic.surfaceElevated,
            onSecondaryContainer = semantic.gold,
            tertiary = semantic.green,
            onTertiary = semantic.bg,
            tertiaryContainer = Color(0xFF123024),
            onTertiaryContainer = semantic.green,
            background = semantic.bg,
            onBackground = semantic.textPrimary,
            surface = semantic.card,
            onSurface = semantic.textPrimary,
            surfaceVariant = semantic.surfaceElevated,
            onSurfaceVariant = semantic.textSecondary,
            outline = semantic.cardBorder,
            outlineVariant = semantic.cardBorder,
            error = semantic.red,
            onError = Color.White,
            errorContainer = Color(0xFF381920),
            onErrorContainer = semantic.red
        )
    } else {
        lightColorScheme(
            primary = if (semantic.palette == AppThemePalette.ROYAL_NAVY) Color(0xFF153956) else semantic.gold,
            onPrimary = Color.White,
            primaryContainer = semantic.surfaceElevated,
            onPrimaryContainer = semantic.topBarBg,
            secondary = semantic.gold,
            onSecondary = semantic.onGold,
            secondaryContainer = semantic.goldBadgeBg,
            onSecondaryContainer = semantic.textPrimary,
            tertiary = semantic.green,
            onTertiary = Color.White,
            tertiaryContainer = Color(0xFFEAF6EF),
            onTertiaryContainer = semantic.green,
            background = semantic.bg,
            onBackground = semantic.textPrimary,
            surface = semantic.card,
            onSurface = semantic.textPrimary,
            surfaceVariant = semantic.surfaceElevated,
            onSurfaceVariant = semantic.textSecondary,
            outline = semantic.cardBorder,
            outlineVariant = semantic.cardBorder,
            error = semantic.red,
            onError = Color.White,
            errorContainer = Color(0xFFFEE2E2),
            onErrorContainer = semantic.red
        )
    }

private val DefaultDarkSemanticColors = buildSemanticColors(AppThemePalette.ROYAL_NAVY, true)

val LocalHesabColors = staticCompositionLocalOf { DefaultDarkSemanticColors }

object HesabTheme {
    val colors: HesabSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHesabColors.current
}

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun HesabAlBaytTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontStyleMode: String = "MODERN",
    palette: AppThemePalette = AppThemePalette.ROYAL_NAVY,
    content: @Composable () -> Unit
) {
    val semanticColors = buildSemanticColors(palette, darkTheme)
    val colorScheme = buildMaterialColorScheme(semanticColors)

    CompositionLocalProvider(LocalHesabColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypographyFor(fontStyleMode),
            shapes = AppShapes,
            content = content
        )
    }
}
