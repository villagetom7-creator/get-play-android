package com.getplay.movies.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.getplay.movies.data.ThemeMode

val NetflixRed = Color(0xFFE50914)
val NetflixRedDark = Color(0xFFB20710)

private val DarkColorScheme = darkColorScheme(
    primary = NetflixRed,
    onPrimary = Color.White,
    secondary = Color(0xFFFF4D5A),
    onSecondary = Color.White,
    background = Color(0xFF0B0B0F),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF14141C),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF1F1F2B),
    onSurfaceVariant = Color(0xFFB0B0BE),
    outline = Color(0xFF2D2D3D)
)

private val LightColorScheme = lightColorScheme(
    primary = NetflixRed,
    onPrimary = Color.White,
    secondary = NetflixRedDark,
    onSecondary = Color.White,
    background = Color(0xFFF6F6F9),
    onBackground = Color(0xFF121218),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF121218),
    surfaceVariant = Color(0xFFE9E9F0),
    onSurfaceVariant = Color(0xFF525260),
    outline = Color(0xFFD0D0DC)
)

@Composable
fun GetPlayTheme(
    themeMode: ThemeMode,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    MaterialTheme(
        colorScheme = if (useDark) DarkColorScheme else LightColorScheme,
        content = content
    )
}
