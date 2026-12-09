package com.risanggalih.senyap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CanvasObsidian = Color(0xFF060913)
val BackdropMid = Color(0xFF0C1324)
val BackdropBottom = Color(0xFF070A14)

val SurfaceElevated = Color(0xFF111829)
val SurfaceSubtle = Color(0xFF1A233A)
val Hairline = Color(0x1FFFFFFF)
val HairlineStrong = Color(0x38FFFFFF)

val GlassFillTop = Color(0x52FFFFFF).let { Color(0x331E293B) }
val GlassFillBottom = Color(0x1F0F172A)
val GlassBorderTop = Color(0x47FFFFFF)
val GlassBorderBottom = Color(0x12FFFFFF)

val InkPrimary = Color(0xFFF8FAFC)
val InkSecondary = Color(0xFFCBD5E1)
val InkMuted = Color(0xFF7D8AA1)

val SignalVermilion = Color(0xFFFF4D00)
val SignalRose = Color(0xFFF43F5E)
val SemanticSound = Color(0xFF10B981)
val SemanticSoundCyan = Color(0xFF06B6D4)
val SemanticVibrate = Color(0xFFF59E0B)

val GlassPanelBrush = Brush.verticalGradient(
    colors = listOf(Color(0x591E293B), Color(0x380F172A))
)

val GlassBorderBrush = Brush.verticalGradient(
    colors = listOf(GlassBorderTop, GlassBorderBottom)
)

val AmbientBackdropBrush = Brush.verticalGradient(
    colors = listOf(CanvasObsidian, BackdropMid, BackdropBottom)
)

private val SenyapColorScheme = darkColorScheme(
    primary = SignalVermilion,
    onPrimary = Color.White,
    secondary = SemanticSound,
    onSecondary = CanvasObsidian,
    tertiary = SemanticVibrate,
    background = CanvasObsidian,
    onBackground = InkPrimary,
    surface = SurfaceElevated,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = Hairline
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
fun SenyapTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SenyapColorScheme,
        typography = SenyapTypography,
        content = content
    )
}
