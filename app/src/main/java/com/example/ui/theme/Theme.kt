package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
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

@Immutable
data class HesabSemanticColors(
    val isDark: Boolean,
    val bg: Color,
    val card: Color,
    val cardBorder: Color,
    val surfaceElevated: Color,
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

private val DarkSemanticColors = HesabSemanticColors(
    isDark = true,
    bg = Color(0xFF0B131E),
    card = Color(0xFF142030),
    cardBorder = Color(0xFF223347),
    surfaceElevated = Color(0xFF1A2A3E),
    gold = Color(0xFFE5B54B),
    onGold = Color(0xFF0B131E),
    goldBadgeBg = Color(0x26E5B54B),
    goldBadgeBorder = Color(0x59E5B54B),
    red = Color(0xFFEF4444),
    redBadgeBg = Color(0x29EF4444),
    redBadgeBorder = Color(0x59EF4444),
    green = Color(0xFF22C55E),
    greenBadgeBg = Color(0x2922C55E),
    greenBadgeBorder = Color(0x5922C55E),
    neutral = Color(0xFFCBD5E1),
    neutralBadgeBg = Color(0x2494A3B8),
    neutralBadgeBorder = Color(0x4794A3B8),
    textPrimary = Color(0xFFF8FAFC),
    textSecondary = Color(0xFFCBD5E1)
)

private val LightSemanticColors = HesabSemanticColors(
    isDark = false,
    bg = Color(0xFFF2F5F8),
    card = Color(0xFFFFFFFF),
    cardBorder = Color(0xFFE2E8F0),
    surfaceElevated = Color(0xFFEDF2F6),
    gold = Color(0xFFE5B54B),
    onGold = Color(0xFF0B131E),
    goldBadgeBg = Color(0xFFFFF8E8),
    goldBadgeBorder = Color(0xFFF1DFB8),
    red = Color(0xFFDC2626),
    redBadgeBg = Color(0x1ADC2626),
    redBadgeBorder = Color(0x4DDC2626),
    green = Color(0xFF16A34A),
    greenBadgeBg = Color(0x1A16A34A),
    greenBadgeBorder = Color(0x4D16A34A),
    neutral = Color(0xFF475569),
    neutralBadgeBg = Color(0x1A64748B),
    neutralBadgeBorder = Color(0x4064748B),
    textPrimary = Color(0xFF0F172A),
    textSecondary = Color(0xFF334155)
)

val LocalHesabColors = staticCompositionLocalOf { DarkSemanticColors }

object HesabTheme {
    val colors: HesabSemanticColors
        @Composable
        @ReadOnlyComposable
        get() = LocalHesabColors.current
}

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF153956),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD7E6F3),
    onPrimaryContainer = Color(0xFF0F2B42),
    secondary = Color(0xFFE5B54B),
    onSecondary = Color(0xFF0B131E),
    secondaryContainer = Color(0xFFFFF8E8),
    onSecondaryContainer = Color(0xFF785C1D),
    tertiary = Color(0xFF16A34A),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEAF6EF),
    onTertiaryContainer = Color(0xFF16A34A),
    background = BgLight,
    onBackground = InkLight,
    surface = PaperLight,
    onSurface = InkLight,
    surfaceVariant = SoftSurfaceLight,
    onSurfaceVariant = MutedLight,
    outline = LineLight,
    outlineVariant = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFFDC2626)
)

private val DarkColorScheme = darkColorScheme(
    primary = Color(0xFFE5B54B),
    onPrimary = Color(0xFF0B131E),
    primaryContainer = Color(0xFF1E3148),
    onPrimaryContainer = Color(0xFFE5B54B),
    secondary = Color(0xFFE5B54B),
    onSecondary = Color(0xFF0B131E),
    secondaryContainer = Color(0xFF282419),
    onSecondaryContainer = Color(0xFFE5B54B),
    tertiary = Color(0xFF22C55E),
    onTertiary = Color(0xFF0B131E),
    tertiaryContainer = Color(0xFF123024),
    onTertiaryContainer = Color(0xFF22C55E),
    background = BgDark,
    onBackground = InkDark,
    surface = PaperDark,
    onSurface = InkDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = MutedDark,
    outline = LineDark,
    outlineVariant = Color(0xFF2C425A),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFF381920),
    onErrorContainer = ErrorRed
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun HesabAlBaytTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    fontStyleMode: String = "MODERN",
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val semanticColors = if (darkTheme) DarkSemanticColors else LightSemanticColors

    CompositionLocalProvider(LocalHesabColors provides semanticColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = appTypographyFor(fontStyleMode),
            shapes = AppShapes,
            content = content
        )
    }
}
