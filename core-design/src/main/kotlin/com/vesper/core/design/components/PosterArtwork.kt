package com.vesper.core.design.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.vesper.core.model.ArtworkStyle

/** Lightweight, original vector-like cover art made from a few cached-size Canvas primitives. */
@Composable
fun PosterArtwork(
    style: ArtworkStyle,
    modifier: Modifier = Modifier,
    cornerRadius: androidx.compose.ui.unit.Dp = 20.dp,
) {
    val palette = paletteFor(style)
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(cornerRadius))
            .background(Brush.linearGradient(listOf(palette.top, palette.bottom))),
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val shortSide = size.minDimension
            val center = Offset(size.width * 0.72f, size.height * 0.39f)
            val accent = palette.accent.copy(alpha = 0.65f)
            when (style) {
                ArtworkStyle.NORTHLIGHT -> {
                    drawCircle(accent.copy(alpha = 0.22f), shortSide * 0.36f, center)
                    drawCircle(accent.copy(alpha = 0.78f), shortSide * 0.16f, center)
                    drawLine(palette.line.copy(alpha = 0.70f), Offset(0f, size.height * 0.69f), Offset(size.width, size.height * 0.53f), shortSide * 0.012f)
                }
                ArtworkStyle.TIDELINE -> {
                    for (index in 0..5) {
                        val y = size.height * (0.30f + index * 0.075f)
                        val path = Path().apply {
                            moveTo(0f, y)
                            cubicTo(size.width * 0.30f, y - shortSide * 0.13f, size.width * 0.58f, y + shortSide * 0.15f, size.width, y - shortSide * 0.02f)
                        }
                        drawPath(path, palette.line.copy(alpha = 0.30f + index * 0.07f), style = Stroke(width = shortSide * 0.012f))
                    }
                }
                ArtworkStyle.EMBER -> {
                    drawCircle(accent.copy(alpha = 0.30f), shortSide * 0.28f, center)
                    drawCircle(palette.line.copy(alpha = 0.55f), shortSide * 0.19f, Offset(size.width * 0.68f, size.height * 0.34f))
                    drawLine(palette.line.copy(alpha = 0.68f), Offset(size.width * 0.2f, size.height * 0.8f), Offset(size.width * 0.84f, size.height * 0.45f), shortSide * 0.018f)
                }
                ArtworkStyle.GLASS -> {
                    val left = size.width * 0.56f
                    val top = size.height * 0.14f
                    val shard = Path().apply {
                        moveTo(left, top)
                        lineTo(size.width * 0.93f, size.height * 0.39f)
                        lineTo(size.width * 0.70f, size.height * 0.76f)
                        lineTo(size.width * 0.49f, size.height * 0.51f)
                        close()
                    }
                    drawPath(shard, accent.copy(alpha = 0.30f))
                    drawPath(shard, palette.line.copy(alpha = 0.55f), style = Stroke(width = shortSide * 0.009f))
                }
                ArtworkStyle.MOSS -> {
                    for (index in 0..4) {
                        val x = size.width * (0.48f + index * 0.09f)
                        val y = size.height * (0.29f + (index % 2) * 0.08f)
                        drawCircle(accent.copy(alpha = 0.22f + index * 0.04f), shortSide * (0.12f + index * 0.015f), Offset(x, y))
                    }
                    drawLine(palette.line.copy(alpha = 0.6f), Offset(size.width * 0.62f, size.height * 0.26f), Offset(size.width * 0.42f, size.height * 0.88f), shortSide * 0.012f)
                }
                ArtworkStyle.ORBIT -> {
                    drawCircle(accent.copy(alpha = 0.50f), shortSide * 0.18f, center)
                    drawCircle(palette.line.copy(alpha = 0.46f), shortSide * 0.31f, center, style = Stroke(width = shortSide * 0.012f))
                    drawCircle(palette.line.copy(alpha = 0.64f), shortSide * 0.045f, Offset(size.width * 0.42f, size.height * 0.22f))
                }
                ArtworkStyle.DUSK -> {
                    drawCircle(accent.copy(alpha = 0.58f), shortSide * 0.19f, Offset(size.width * 0.70f, size.height * 0.35f))
                    drawLine(palette.line.copy(alpha = 0.38f), Offset(0f, size.height * 0.63f), Offset(size.width, size.height * 0.63f), shortSide * 0.012f)
                    drawLine(palette.line.copy(alpha = 0.25f), Offset(0f, size.height * 0.72f), Offset(size.width, size.height * 0.72f), shortSide * 0.008f)
                }
                ArtworkStyle.POLAR -> {
                    for (index in 0..8) {
                        val x = size.width * ((index * 0.137f + 0.11f) % 1f)
                        val y = size.height * ((index * 0.193f + 0.13f) % 0.72f)
                        drawCircle(palette.line.copy(alpha = 0.35f + (index % 3) * 0.14f), shortSide * (0.008f + (index % 2) * 0.005f), Offset(x, y))
                    }
                    drawCircle(accent.copy(alpha = 0.18f), shortSide * 0.25f, center)
                }
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.52f to Color.Transparent,
                        1f to Color(0xC9000000),
                    ),
                ),
        )
    }
}

private data class ArtPalette(
    val top: Color,
    val bottom: Color,
    val accent: Color,
    val line: Color,
)

private fun paletteFor(style: ArtworkStyle): ArtPalette = when (style) {
    ArtworkStyle.NORTHLIGHT -> ArtPalette(Color(0xFF163047), Color(0xFF070F1B), Color(0xFFB6D9DE), Color(0xFF739BB5))
    ArtworkStyle.TIDELINE -> ArtPalette(Color(0xFF174A54), Color(0xFF071821), Color(0xFFB5E4D6), Color(0xFF8DC9CC))
    ArtworkStyle.EMBER -> ArtPalette(Color(0xFF804D37), Color(0xFF20111B), Color(0xFFFFC78F), Color(0xFFFFD9B0))
    ArtworkStyle.GLASS -> ArtPalette(Color(0xFF3B547C), Color(0xFF101A2D), Color(0xFFB8D5E8), Color(0xFFD7E8F2))
    ArtworkStyle.MOSS -> ArtPalette(Color(0xFF3D5742), Color(0xFF121C1B), Color(0xFFC3D7A4), Color(0xFF9CB58A))
    ArtworkStyle.ORBIT -> ArtPalette(Color(0xFF4F3E77), Color(0xFF130F24), Color(0xFFE5C5FF), Color(0xFFC5B9E9))
    ArtworkStyle.DUSK -> ArtPalette(Color(0xFF72505B), Color(0xFF1D1826), Color(0xFFFFC7A3), Color(0xFFE3B3AA))
    ArtworkStyle.POLAR -> ArtPalette(Color(0xFF34506A), Color(0xFF0B1522), Color(0xFFB7E3EC), Color(0xFFB6D6E6))
}
