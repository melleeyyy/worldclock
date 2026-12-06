package com.worldclock.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val NightBackground = Color(0xFF0B0F17)
val NightSurface = Color(0xFF121826)
val NightSurfaceHigh = Color(0xFF1B2233)
val AccentBlue = Color(0xFF8AB4F8)
val AccentTeal = Color(0xFF7BD0C1)
val AccentAmber = Color(0xFFFFC46B)
val TextPrimary = Color(0xFFE6EAF2)
val TextSecondary = Color(0xFFA9B2C3)
val AlarmRed = Color(0xFFFF6B6B)

private val DarkColors = darkColorScheme(
    primary = AccentBlue,
    onPrimary = Color(0xFF08152B),
    primaryContainer = Color(0xFF1B2A4A),
    onPrimaryContainer = Color(0xFFD6E3FF),
    secondary = AccentTeal,
    onSecondary = Color(0xFF00312B),
    secondaryContainer = Color(0xFF14453E),
    onSecondaryContainer = Color(0xFFB7EFE5),
    tertiary = AccentAmber,
    onTertiary = Color(0xFF3A2600),
    background = NightBackground,
    onBackground = TextPrimary,
    surface = NightBackground,
    onSurface = TextPrimary,
    surfaceVariant = NightSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    surfaceContainer = NightSurface,
    surfaceContainerHigh = NightSurfaceHigh,
    outline = Color(0xFF3A4358),
    outlineVariant = Color(0xFF262E40),
    error = AlarmRed,
    onError = Color(0xFF3A0000)
)

/**
 * The app is designed dark-only (as requested), so the same scheme is used
 * whether or not the phone is in dark mode.
 */
@Composable
fun WorldClockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkColors,
        content = content
    )
}
