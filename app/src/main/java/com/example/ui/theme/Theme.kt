package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = AviatorGold,
    onPrimary = Color(0xFF1E1B4B),
    primaryContainer = Color(0xFF78350F),
    onPrimaryContainer = Color(0xFFFEF3C7),
    secondary = AviatorCyan,
    onSecondary = Color(0xFF083344),
    secondaryContainer = Color(0xFF164E63),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = CategoryRose,
    onTertiary = Color.White,
    background = AviatorBg,
    onBackground = TextPrimary,
    surface = AviatorSurface,
    onSurface = TextPrimary,
    surfaceVariant = AviatorCard,
    onSurfaceVariant = TextSecondary,
    outline = AviatorCardBorder,
    error = AviatorRed,
    onError = Color.White
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Default to dark theme for high-contrast radar interface
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = Typography,
        content = content
    )
}
