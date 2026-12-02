package com.task.trackapplying.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Navy,
    onPrimary = White,
    primaryContainer = BlushPink,      // selected chips, highlights
    onPrimaryContainer = Navy,
    secondary = BlushPink,
    onSecondary = Navy,
    background = ScreenBackground,
    onBackground = Navy,
    surface = White,                   // cards
    onSurface = Navy,
    surfaceVariant = GreyLight,        // chips, secondary buttons
    onSurfaceVariant = TextMuted,
    error = StatusRed,
    onError = White
)

private val DarkColors = darkColorScheme(
    primary = BlushPink,
    onPrimary = Navy,
    primaryContainer = BlushPink,
    onPrimaryContainer = Navy,
    secondary = BlushPink,
    onSecondary = Navy,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkSurface,
    onSurface = DarkText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextMuted,
    error = Color(0xFFEF9A9A),
    onError = Navy
)

/**
 * Wraps the whole app. Every screen reads its colours and fonts from here,
 * so switching [darkTheme] restyles everything at once.
 * Later Settings screen will control [darkTheme]; for now it follows the phone.
 */
@Composable
fun TrackApplyingTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}