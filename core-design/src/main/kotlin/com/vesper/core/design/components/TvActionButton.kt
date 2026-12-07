package com.vesper.core.design.components

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vesper.core.design.theme.VesperPalette

/** A comfortably sized remote-friendly action with an explicit high-contrast focus ring. */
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
    val shape = RoundedCornerShape(14.dp)
    val focusModifier = Modifier
        .then(focusRequester?.let { Modifier.focusRequester(it) } ?: Modifier)
        .onFocusChanged { state ->
            focused = state.isFocused
            if (state.isFocused) onFocused?.invoke()
        }
        .border(
            width = if (focused) 2.dp else 1.dp,
            color = if (focused) VesperPalette.Focus else Color.Transparent,
            shape = shape,
        )

    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.then(focusModifier),
        shape = shape,
        contentPadding = PaddingValues(horizontal = 22.dp, vertical = 14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = when {
                primary -> VesperPalette.Accent
                focused -> VesperPalette.SurfaceRaised
                else -> VesperPalette.Surface
            },
            contentColor = if (primary) Color(0xFF06211D) else VesperPalette.TextPrimary,
            disabledContainerColor = VesperPalette.Surface,
            disabledContentColor = VesperPalette.TextSecondary,
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
