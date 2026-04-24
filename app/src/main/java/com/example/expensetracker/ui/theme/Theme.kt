package com.example.expensetracker.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = BrandBlue,
    background = AppBackground,
    surface = White,
    onPrimary = White,
    onBackground = Ink,
    onSurface = Ink
)

private val LightColorScheme = lightColorScheme(
    primary = BrandBlue,
    secondary = MutedText,
    tertiary = AccentBlue,
    background = AppBackground,
    surface = White,
    onPrimary = White,
    onSecondary = White,
    onTertiary = Ink,
    onBackground = Ink,
    onSurface = Ink
)

@Composable
fun ExpenseTrackerTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
