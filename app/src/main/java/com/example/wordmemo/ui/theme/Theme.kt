package com.example.wordmemo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Indigo40,
    onPrimary = Gray10,
    secondary = Teal40,
    tertiary = Orange40,
    background = Gray20,
    surface = Gray10,
    onBackground = Gray90,
    onSurface = Gray90,
    error = Red40
)

private val DarkColors = darkColorScheme(
    primary = Indigo80,
    onPrimary = Gray90,
    secondary = Teal40,
    tertiary = Orange40,
    background = DarkBackground,
    surface = DarkSurface,
    onBackground = Gray10,
    onSurface = Gray10,
    error = Red40
)

@Composable
fun WordMemoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
