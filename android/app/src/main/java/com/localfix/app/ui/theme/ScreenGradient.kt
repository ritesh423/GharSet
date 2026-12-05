package com.localfix.app.ui.theme

import androidx.compose.foundation.background
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush

/** A stationary, low-contrast color wash behind every screen. */
@Composable
fun Modifier.localFixScreenGradient(): Modifier {
    val colors = LocalScreenColors.current
    return background(
        brush = Brush.verticalGradient(
            colorStops = arrayOf(
                0f to colors.sky,
                0.31f to colors.lavender,
                0.63f to colors.blush,
                1f to colors.rose,
            ),
        ),
    )
}
