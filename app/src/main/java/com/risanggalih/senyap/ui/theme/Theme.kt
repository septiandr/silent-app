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

val CanvasObsidian = Color(0xFF07090E)
val BackdropMid = Color(0xFF101827)
val BackdropBottom = Color(0xFF090C12)

val SurfaceElevated = Color(0xFF131A26)
val SurfaceSubtle = Color(0xFF1D2636)
val Hairline = Color(0x1EFFFFFF)
val HairlineStrong = Color(0x36FFFFFF)

val GlassFillTop = Color(0x6B20293B)
val GlassFillBottom = Color(0x47121722)
val GlassBorderTop = Color(0x3DFFFFFF)
val GlassBorderBottom = Color(0x0DFFFFFF)

val InkPrimary = Color(0xFFF8FAFC)
val InkSecondary = Color(0xFFA6B0C3)
val InkMuted = Color(0xFF7B8499)

val SignalVermilion = Color(0xFFFF4D00)
val SemanticSound = Color(0xFF34D399)
val SemanticVibrate = Color(0xFFFBBF24)

val GlassPanelBrush = Brush.verticalGradient(
    colors = listOf(GlassFillTop, GlassFillBottom)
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
