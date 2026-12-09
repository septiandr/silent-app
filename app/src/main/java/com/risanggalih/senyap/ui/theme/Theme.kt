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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val SignalVermilion = Color(0xFFFF4D00)
val SignalRose = Color(0xFFF43F5E)
val SemanticSound = Color(0xFF10B981)
val SemanticSoundCyan = Color(0xFF06B6D4)
val SemanticVibrate = Color(0xFFF59E0B)

@Immutable
data class SenyapPalette(
    val isDark: Boolean,
    val canvas: Color,
    val backdropMid: Color,
    val backdropBottom: Color,
    val surfaceElevated: Color,
    val surfaceSubtle: Color,
    val hairline: Color,
    val hairlineStrong: Color,
    val glassFillTop: Color,
    val glassFillBottom: Color,
    val glassBorderTop: Color,
    val glassBorderBottom: Color,
    val inkPrimary: Color,
    val inkSecondary: Color,
    val inkMuted: Color,
    val controlTrackBg: Color,
    val selectedPillBg: Color,
    val selectedPillText: Color,
    val toggleOffTrack: Color,
    val dialTickMinor: Color
) {
    val glassPanelBrush: Brush
        get() = Brush.verticalGradient(listOf(glassFillTop, glassFillBottom))

    val glassBorderBrush: Brush
        get() = Brush.verticalGradient(listOf(glassBorderTop, glassBorderBottom))

    val ambientBackdropBrush: Brush
        get() = Brush.verticalGradient(listOf(canvas, backdropMid, backdropBottom))
}

val DarkSenyapPalette = SenyapPalette(
    isDark = true,
    canvas = Color(0xFF060913),
    backdropMid = Color(0xFF0C1324),
    backdropBottom = Color(0xFF070A14),
    surfaceElevated = Color(0xFF111829),
    surfaceSubtle = Color(0xFF1A233A),
    hairline = Color(0x1FFFFFFF),
    hairlineStrong = Color(0x38FFFFFF),
    glassFillTop = Color(0x661C2436),
    glassFillBottom = Color(0x47101624),
    glassBorderTop = Color(0x21FFFFFF),
    glassBorderBottom = Color(0x08FFFFFF),
    inkPrimary = Color(0xFFF8FAFC),
    inkSecondary = Color(0xFFCBD5E1),
    inkMuted = Color(0xFF7D8AA1),
    controlTrackBg = Color(0x33000000),
    selectedPillBg = Color(0x24FFFFFF),
    selectedPillText = Color(0xFFF8FAFC),
    toggleOffTrack = Color(0x1FFFFFFF),
    dialTickMinor = Color(0x24FFFFFF)
)

val LightSenyapPalette = SenyapPalette(
    isDark = false,
    canvas = Color(0xFFF3F6FB),
    backdropMid = Color(0xFFE7EEF8),
    backdropBottom = Color(0xFFF1F5FB),
    surfaceElevated = Color(0xFFFFFFFF),
    surfaceSubtle = Color(0xFFE2E8F0),
    hairline = Color(0x1A0F172A),
    hairlineStrong = Color(0x330F172A),
    glassFillTop = Color(0xEBFFFFFF),
    glassFillBottom = Color(0xC2FFFFFF),
    glassBorderTop = Color(0xFFFFFFFF),
    glassBorderBottom = Color(0x2694A3B8),
    inkPrimary = Color(0xFF0F172A),
    inkSecondary = Color(0xFF475569),
    inkMuted = Color(0xFF64748B),
    controlTrackBg = Color(0x140F172A),
    selectedPillBg = Color(0xE6FFFFFF),
    selectedPillText = Color(0xFF0F172A),
    toggleOffTrack = Color(0x240F172A),
    dialTickMinor = Color(0x260F172A)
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
    onSecondary = Color(0xFF060913),
    tertiary = SemanticVibrate,
    background = DarkSenyapPalette.canvas,
    onBackground = DarkSenyapPalette.inkPrimary,
    surface = DarkSenyapPalette.surfaceElevated,
    onSurface = DarkSenyapPalette.inkPrimary,
    surfaceVariant = DarkSenyapPalette.surfaceSubtle,
    onSurfaceVariant = DarkSenyapPalette.inkSecondary,
    outline = DarkSenyapPalette.hairline
)

private val LightMaterialScheme = lightColorScheme(
    primary = SignalVermilion,
    onPrimary = Color.White,
    secondary = SemanticSound,
    onSecondary = Color.White,
    tertiary = SemanticVibrate,
    background = LightSenyapPalette.canvas,
    onBackground = LightSenyapPalette.inkPrimary,
    surface = LightSenyapPalette.surfaceElevated,
    onSurface = LightSenyapPalette.inkPrimary,
    surfaceVariant = LightSenyapPalette.surfaceSubtle,
    onSurfaceVariant = LightSenyapPalette.inkSecondary,
    outline = LightSenyapPalette.hairline
)

val SenyapTypography = Typography(
    displaySmall = TextStyle(
        fontFamily = FontFamily.SansSerif,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 40.sp,
        letterSpacing = (-1.0).sp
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
        letterSpacing = 1.4.sp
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
