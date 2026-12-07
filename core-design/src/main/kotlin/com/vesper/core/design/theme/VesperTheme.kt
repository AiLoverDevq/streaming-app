package com.vesper.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VesperPalette {
    val Background = Color(0xFF080B10)
    val Surface = Color(0xFF111720)
    val SurfaceRaised = Color(0xFF1A2430)
    val TextPrimary = Color(0xFFF4F6F8)
    val TextSecondary = Color(0xFFA8B2BD)
    val Accent = Color(0xFFA2E8D8)
    val AccentDark = Color(0xFF183A39)
    val Focus = Color(0xFFE5FFF6)
    val Divider = Color(0xFF28323D)
    val Error = Color(0xFFFFB4AB)
}

private val VesperDarkColors = darkColorScheme(
    primary = VesperPalette.Accent,
    onPrimary = Color(0xFF06211D),
    secondary = Color(0xFFBCD7F2),
    onSecondary = Color(0xFF1A2A3B),
    background = VesperPalette.Background,
    onBackground = VesperPalette.TextPrimary,
    surface = VesperPalette.Surface,
    onSurface = VesperPalette.TextPrimary,
    surfaceVariant = VesperPalette.SurfaceRaised,
    onSurfaceVariant = VesperPalette.TextSecondary,
    outline = VesperPalette.Divider,
    error = VesperPalette.Error,
)

private val VesperTypography = Typography().let { base ->
    base.copy(
        displayLarge = base.displayLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-1.4).sp),
        headlineLarge = base.headlineLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.7).sp),
        titleLarge = base.titleLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = (-0.2).sp),
        titleMedium = base.titleMedium.copy(fontWeight = FontWeight.Medium),
        bodyLarge = base.bodyLarge.copy(fontWeight = FontWeight.Normal, lineHeight = 25.sp),
        bodyMedium = base.bodyMedium.copy(fontWeight = FontWeight.Normal, lineHeight = 22.sp),
        labelLarge = base.labelLarge.copy(fontWeight = FontWeight.SemiBold, letterSpacing = 0.3.sp),
        labelSmall = base.labelSmall.copy(fontWeight = FontWeight.Medium, letterSpacing = 1.2.sp),
    )
}

@Composable
fun VesperTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = VesperDarkColors,
        typography = VesperTypography,
        content = content,
    )
}
