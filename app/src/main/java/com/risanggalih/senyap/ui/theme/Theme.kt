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

val CanvasObsidian = Color(0xFF07090D)
val BackdropMid = Color(0xFF0E131D)
val BackdropBottom = Color(0xFF080A0F)

val SurfaceElevated = Color(0xFF121620)
val SurfaceSubtle = Color(0xFF1A202E)
val Hairline = Color(0x1FFFFFFF)
val HairlineStrong = Color(0x2EFFFFFF)

val GlassFillTop = Color(0x8A181E2B)
val GlassFillBottom = Color(0x6610141D)
val GlassBorderTop = Color(0x2EFFFFFF)
val GlassBorderBottom = Color(0x0AFFFFFF)

val InkPrimary = Color(0xFFF5F7FA)
val InkSecondary = Color(0xFF949CAE)
val InkMuted = Color(0xFF5A6273)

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
        fontSize = 32.sp,
        lineHeight = 36.sp,
        letterSpacing = (-0.8).sp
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
