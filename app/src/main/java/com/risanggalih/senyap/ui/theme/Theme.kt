package com.risanggalih.senyap.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SignalVermilion = Color(0xFFFF4D00)
val SemanticSound = Color(0xFF10B981)
val SemanticVibrate = Color(0xFFF59E0B)

@Immutable
data class SenyapPalette(
    val isDark: Boolean,
    val canvas: Color,
    val surfaceCard: Color,
    val surfaceElevated: Color,
    val surfaceTrack: Color,
    val surfaceThumb: Color,
    val divider: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val soundHeroStart: Color,
    val soundHeroEnd: Color,
    val vibrateHeroStart: Color,
    val vibrateHeroEnd: Color,
    val silentHeroStart: Color,
    val silentHeroEnd: Color,
    val heroInkPrimary: Color,
    val heroInkSecondary: Color,
    val heroPillBg: Color
)

val DarkSenyapPalette = SenyapPalette(
    isDark = true,
    canvas = Color(0xFF0B0E14),
    surfaceCard = Color(0xFF141923),
    surfaceElevated = Color(0xFF1B2230),
    surfaceTrack = Color(0xFF131822),
    surfaceThumb = Color(0xFF252E40),
    divider = Color(0x14FFFFFF),
    inkPrimary = Color(0xFFF8FAFC),
    inkSecondary = Color(0xFFB6C0D2),
    inkMuted = Color(0xFF7B8599),
    soundHeroStart = Color(0xFF065F46),
    soundHeroEnd = Color(0xFF047857),
    vibrateHeroStart = Color(0xFF78350F),
    vibrateHeroEnd = Color(0xFFB45309),
    silentHeroStart = Color(0xFF9A3412),
    silentHeroEnd = Color(0xFFEA580C),
    heroInkPrimary = Color(0xFFFFFFFF),
    heroInkSecondary = Color(0xE0FFFFFF),
    heroPillBg = Color(0x2BFFFFFF)
)

val LightSenyapPalette = SenyapPalette(
    isDark = false,
    canvas = Color(0xFFF2F5FA),
    surfaceCard = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceTrack = Color(0xFFE4E9F2),
    surfaceThumb = Color(0xFFFFFFFF),
    divider = Color(0x120F172A),
    inkPrimary = Color(0xFF0F172A),
    inkSecondary = Color(0xFF475569),
    inkMuted = Color(0xFF64748B),
    soundHeroStart = Color(0xFF059669),
    soundHeroEnd = Color(0xFF10B981),
    vibrateHeroStart = Color(0xFFD97706),
    vibrateHeroEnd = Color(0xFFF59E0B),
    silentHeroStart = Color(0xFFEA580C),
    silentHeroEnd = Color(0xFFFF4D00),
    heroInkPrimary = Color(0xFFFFFFFF),
    heroInkSecondary = Color(0xEBFFFFFF),
    heroPillBg = Color(0x33FFFFFF)
)

val LocalSenyapPalette = staticCompositionLocalOf { DarkSenyapPalette }

object SenyapColors {
    val current: SenyapPalette
        @Composable get() = LocalSenyapPalette.current
}

private val DarkMaterialScheme = darkColorScheme(
    primary = SignalVermilion,
    onPrimary = Color.White,
    secondary = SemanticSound,
    onSecondary = Color(0xFF0B0E14),
    tertiary = SemanticVibrate,
    background = DarkSenyapPalette.canvas,
    onBackground = DarkSenyapPalette.inkPrimary,
    surface = DarkSenyapPalette.surfaceCard,
    onSurface = DarkSenyapPalette.inkPrimary,
    surfaceVariant = DarkSenyapPalette.surfaceElevated,
    onSurfaceVariant = DarkSenyapPalette.inkSecondary,
    outline = DarkSenyapPalette.divider
)

private val LightMaterialScheme = lightColorScheme(
    primary = SignalVermilion,
    onPrimary = Color.White,
    secondary = SemanticSound,
    onSecondary = Color.White,
    tertiary = SemanticVibrate,
    background = LightSenyapPalette.canvas,
    onBackground = LightSenyapPalette.inkPrimary,
    surface = LightSenyapPalette.surfaceCard,
    onSurface = LightSenyapPalette.inkPrimary,
    surfaceVariant = LightSenyapPalette.surfaceElevated,
    onSurfaceVariant = LightSenyapPalette.inkSecondary,
    outline = LightSenyapPalette.divider
)

val SenyapTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 40.sp,
        lineHeight = 44.sp,
        letterSpacing = (-1.2).sp
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    labelSmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 1.2.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp
    )
)

@Composable
fun SenyapTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val palette = if (darkTheme) DarkSenyapPalette else LightSenyapPalette
    val colorScheme = if (darkTheme) DarkMaterialScheme else LightMaterialScheme

    CompositionLocalProvider(LocalSenyapPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = SenyapTypography,
            content = content
        )
    }
}
