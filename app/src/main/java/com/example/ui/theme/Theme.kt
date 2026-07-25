package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AmazonOrange,
    onPrimary = Color.Black,
    primaryContainer = AmazonSlateHeader,
    onPrimaryContainer = Color.White,
    secondary = AmazonPrimeBlue,
    background = Color(0xFF0F1111),
    surface = Color(0xFF1E242B),
    onBackground = Color.White,
    onSurface = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = AmazonSlateHeader,
    onPrimary = Color.White,
    primaryContainer = AmazonDarkHeader,
    onPrimaryContainer = Color.White,
    secondary = AmazonOrange,
    onSecondary = Color.Black,
    tertiary = AmazonPrimeBlue,
    background = AmazonBackground,
    surface = AmazonCardBackground,
    onBackground = AmazonTextPrimary,
    onSurface = AmazonTextPrimary
)

@Composable
fun AmazonTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
