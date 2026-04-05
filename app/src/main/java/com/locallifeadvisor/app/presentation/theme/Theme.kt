package com.locallifeadvisor.app.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = DeepTeal,
    onPrimary = Color.White,
    primaryContainer = MintSurface,
    onPrimaryContainer = TextPrimary,
    secondary = ForestGreen,
    onSecondary = Color.White,
    tertiary = WarmAccent,
    onTertiary = TextPrimary,
    background = Color(0xFFF7FAF8),
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFE6EDE9),
    onSurfaceVariant = TextSecondary,
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF95D5B2),
    onPrimary = Color(0xFF0D1F17),
    primaryContainer = Color(0xFF1B4332),
    onPrimaryContainer = Color(0xFFE8F5E9),
    secondary = Color(0xFF74C69D),
    onSecondary = Color(0xFF0D1F17),
    tertiary = WarmAccent,
    onTertiary = Color(0xFF0D1F17),
    background = Color(0xFF0F1412),
    onBackground = Color(0xFFE6EDE9),
    surface = Color(0xFF151B18),
    onSurface = Color(0xFFE6EDE9),
    surfaceVariant = Color(0xFF1F2924),
    onSurfaceVariant = Color(0xFFB5C0BA),
)

@Composable
fun AdvisorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AdvisorTypography,
        content = content,
    )
}
