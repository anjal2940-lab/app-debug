package com.tapas.redminote12.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val Emerald = Color(0xFF4CAF91)
private val Ink = Color(0xFF1B1F27)

private val LightColors = lightColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    background = Color(0xFFFAFAFA),
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = Emerald,
    onPrimary = Color.White,
    background = Ink,
    surface = Color(0xFF23262F)
)

@Composable
fun RedmiNote12Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        content = content
    )
}
