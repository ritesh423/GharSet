package com.localfix.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.unit.dp

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

private val LightColorScheme = lightColorScheme(
    primary = Ink,
    onPrimary = Color.White,
    primaryContainer = InkLight,
    onPrimaryContainer = OnInkLight,
    secondary = RoseAccent,
    onSecondary = Color.White,
    secondaryContainer = RoseAccentLight,
    onSecondaryContainer = OnInkLight,
    background = WarmCanvas,
    onBackground = Graphite,
    surface = Paper,
    onSurface = Graphite,
    surfaceVariant = Color(0xFFF4ECEF),
    onSurfaceVariant = MutedSlate,
    outline = Outline,
    outlineVariant = OutlineSoft,
    error = Brick,
    errorContainer = BrickContainer,
    onErrorContainer = OnBrickContainer,
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkInk,
    onPrimary = OnDarkInk,
    primaryContainer = Color(0xFF593346),
    onPrimaryContainer = Color(0xFFF7DCE6),
    secondary = DarkRoseAccent,
    onSecondary = OnDarkInk,
    secondaryContainer = Color(0xFF633048),
    onSecondaryContainer = Color(0xFFF8E1E9),
    background = DarkCanvas,
    onBackground = Color(0xFFF3E9ED),
    surface = DarkPaper,
    onSurface = Color(0xFFF3E9ED),
    surfaceVariant = DarkSurface,
    onSurfaceVariant = Color(0xFFD5C8CF),
    outline = DarkOutline,
    outlineVariant = Color(0xFF55434B),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF8C1D22),
    onErrorContainer = Color(0xFFFFDAD7),
)

private val LightStatusColors = LocalFixStatusColors(
    activeContainer = ServiceTealLight,
    onActiveContainer = OnServiceTealLight,
    attentionContainer = AmberContainer,
    onAttentionContainer = OnAmberContainer,
    overdueContainer = BrickContainer,
    onOverdueContainer = OnBrickContainer,
)

private val DarkStatusColors = LocalFixStatusColors(
    activeContainer = Color(0xFF254B43),
    onActiveContainer = Color(0xFFD8EEE6),
    attentionContainer = Color(0xFF5E3B08),
    onAttentionContainer = Color(0xFFFFDDB5),
    overdueContainer = Color(0xFF7A272A),
    onOverdueContainer = Color(0xFFFFDAD7),
)

private val LocalStatusColors = staticCompositionLocalOf { LightStatusColors }

internal data class LocalFixScreenColors(
    val sky: Color,
    val lavender: Color,
    val blush: Color,
    val rose: Color,
    val mutedText: Color,
)

private val LightScreenColors = LocalFixScreenColors(
    sky = ScreenSky,
    lavender = ScreenLavender,
    blush = ScreenBlush,
    rose = ScreenRose,
    mutedText = Color(0xFF493A43),
)

private val DarkScreenColors = LocalFixScreenColors(
    sky = DarkScreenSky,
    lavender = DarkScreenLavender,
    blush = DarkScreenBlush,
    rose = DarkScreenRose,
    mutedText = Color(0xFFF3E9ED),
)

internal val LocalScreenColors = staticCompositionLocalOf { LightScreenColors }

object LocalFixTheme {
    val statusColors: LocalFixStatusColors
        @Composable
        @ReadOnlyComposable
        get() = LocalStatusColors.current
}

@Composable
fun LocalFixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val statusColors = if (darkTheme) DarkStatusColors else LightStatusColors
    val screenColors = if (darkTheme) DarkScreenColors else LightScreenColors

    CompositionLocalProvider(
        LocalStatusColors provides statusColors,
        LocalScreenColors provides screenColors,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = LocalFixTypography,
            shapes = AppShapes,
        ) {
            CompositionLocalProvider(
                LocalContentColor provides colorScheme.onBackground,
                content = content,
            )
        }
    }
}
