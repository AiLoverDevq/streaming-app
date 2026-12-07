package com.vesper.core.design.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object VesperPalette {
    val Background = Color(0xFF09090B)
    val Surface = Color(0xFF17171B)
    val SurfaceRaised = Color(0xFF24242A)
    val TextPrimary = Color(0xFFF7F5F2)
    val TextSecondary = Color(0xFFAAA7A4)
    val Accent = Color(0xFFFF765F)
    val AccentDark = Color(0xFF3A1C1A)
    val Focus = Color(0xFFFFE4DC)
    val Divider = Color(0xFF343238)
    val Error = Color(0xFFFF9B91)
}

object VesperType {
    val displayLarge = TextStyle(fontSize = 46.sp, lineHeight = 50.sp, fontWeight = FontWeight.Bold, letterSpacing = (-1.8).sp)
    val headlineLarge = TextStyle(fontSize = 32.sp, lineHeight = 38.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.8).sp)
    val headlineMedium = TextStyle(fontSize = 26.sp, lineHeight = 32.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.4).sp)
    val titleLarge = TextStyle(fontSize = 23.sp, lineHeight = 29.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.25).sp)
    val titleMedium = TextStyle(fontSize = 18.sp, lineHeight = 23.sp, fontWeight = FontWeight.SemiBold)
    val bodyLarge = TextStyle(fontSize = 18.sp, lineHeight = 26.sp, fontWeight = FontWeight.Normal)
    val bodyMedium = TextStyle(fontSize = 15.sp, lineHeight = 22.sp, fontWeight = FontWeight.Normal)
    val labelLarge = TextStyle(fontSize = 14.sp, lineHeight = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = 0.2.sp)
    val labelSmall = TextStyle(fontSize = 11.sp, lineHeight = 15.sp, fontWeight = FontWeight.SemiBold, letterSpacing = 1.1.sp)
}

@Composable
fun VesperTheme(content: @Composable () -> Unit) = content()
