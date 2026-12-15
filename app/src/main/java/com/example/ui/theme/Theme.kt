package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val RookieV1ColorScheme = darkColorScheme(
    primary = AccentLime,
    onPrimary = BgMain,
    secondary = AccentCyan,
    onSecondary = BgMain,
    tertiary = AccentPurple,
    background = BgMain,
    onBackground = TextPrimary,
    surface = BgCard,
    onSurface = TextPrimary,
    surfaceVariant = BgSub,
    onSurfaceVariant = TextSecondary,
    outline = BorderColor,
    error = AccentRed
)

@Composable
fun TheRookieTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = RookieV1ColorScheme,
        typography = AppTypography,
        content = content
    )
}
