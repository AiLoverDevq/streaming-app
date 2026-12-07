package com.vesper.core.design.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vesper.core.design.theme.VesperPalette
import com.vesper.core.design.theme.VesperType

@Composable
fun TvActionButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    primary: Boolean = false,
    enabled: Boolean = true,
    focusRequester: FocusRequester? = null,
    onFocused: (() -> Unit)? = null,
) {
    var focused by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(if (focused) 1.045f else 1f, tween(100), label = "vesper-action-focus")
    val shape = RoundedCornerShape(9.dp)
    val fill = when {
        !enabled -> VesperPalette.Surface
        primary -> VesperPalette.Accent
        focused -> VesperPalette.SurfaceRaised
        else -> Color(0xCC242329)
    }
    val content = if (primary) Color(0xFF21100D) else VesperPalette.TextPrimary
    Box(
        modifier = modifier
            .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
            .onFocusChanged { state -> focused = state.isFocused; if (state.isFocused) onFocused?.invoke() }
            .scale(scale)
            .defaultMinSize(minHeight = 46.dp)
            .background(fill, shape)
            .border(if (focused) 2.dp else 1.dp, if (focused) VesperPalette.Focus else if (primary) VesperPalette.Accent else VesperPalette.Divider, shape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .focusable(enabled)
            .padding(PaddingValues(horizontal = 22.dp, vertical = 13.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Text(text, style = VesperType.labelLarge, color = if (enabled) content else VesperPalette.TextSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
