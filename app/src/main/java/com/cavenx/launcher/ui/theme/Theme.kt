package com.cavenx.launcher.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

// CheatCode Lounge brand palette: cyan #00E8FF, magenta #FF1F9C, yellow #FFD23F.
val CxBackground = Color(0xFF060912)
val CxSurface = Color(0xFF0E1626)
val CxSurfaceVariant = Color(0xFF182338)
val NeonMagenta = Color(0xFFFF1F9C)
val NeonCyan = Color(0xFF00E8FF)
val NeonPurple = Color(0xFF6C3BD6)
val Amber = Color(0xFFFFD23F)

private val CavenColorScheme = darkColorScheme(
    primary = NeonMagenta,
    onPrimary = Color.White,
    secondary = NeonCyan,
    onSecondary = Color.Black,
    tertiary = Amber,
    background = CxBackground,
    onBackground = Color.White,
    surface = CxSurface,
    onSurface = Color.White,
    surfaceVariant = CxSurfaceVariant,
    onSurfaceVariant = Color(0xFFD6C9F0),
    outline = NeonPurple,
)

private val CavenTypography = Typography(
    displayLarge = TextStyle(fontWeight = FontWeight.Black, fontSize = 64.sp, letterSpacing = 4.sp),
    headlineMedium = TextStyle(fontWeight = FontWeight.Bold, fontSize = 28.sp, letterSpacing = 1.sp),
    titleLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 22.sp),
    titleMedium = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 18.sp),
    bodyLarge = TextStyle(fontWeight = FontWeight.Normal, fontSize = 16.sp),
    labelLarge = TextStyle(fontWeight = FontWeight.Bold, fontSize = 16.sp, letterSpacing = 1.sp),
)

@Composable
fun CavenXTheme(content: @Composable () -> Unit) {
    // Always dark — this is a fixed arcade fixture, not a user device.
    @Suppress("UNUSED_VARIABLE") val ignored = isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = CavenColorScheme,
        typography = CavenTypography,
        content = content,
    )
}
