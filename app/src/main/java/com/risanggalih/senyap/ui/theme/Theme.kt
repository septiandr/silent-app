package com.risanggalih.senyap.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val CanvasObsidian = Color(0xFF0A0B0E)
val SurfaceElevated = Color(0xFF12141A)
val SurfaceSubtle = Color(0xFF171A22)
val Hairline = Color(0xFF1F232D)
val HairlineStrong = Color(0xFF2D3240)

val InkPrimary = Color(0xFFF3F4F6)
val InkSecondary = Color(0xFF8B92A2)
val InkMuted = Color(0xFF565C6B)

val SignalVermilion = Color(0xFFFF4D00)
val SemanticSound = Color(0xFF34D399)
val SemanticVibrate = Color(0xFFFBBF24)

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
