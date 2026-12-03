package com.sirdeku.mikasa.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object MikasaColors {
    val Background = Color(0xFF000000)
    val Surface = Color(0xFF0B0B10)
    val Glass = Color(0x14FFFFFF)
    val GlassStrong = Color(0x22FFFFFF)
    val NeonPurple = Color(0xFFB14EFF)
    val NeonPurpleDim = Color(0xFF6B2FA8)
    val Cyan = Color(0xFF4FE3F2)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextSecondary = Color(0xFF9A9AA5)
    val Danger = Color(0xFFFF5C7A)
    val Success = Color(0xFF54E39B)
}

private val MikasaScheme = darkColorScheme(
    primary = MikasaColors.NeonPurple,
    onPrimary = Color.Black,
    secondary = MikasaColors.Cyan,
    onSecondary = Color.Black,
    background = MikasaColors.Background,
    onBackground = MikasaColors.TextPrimary,
    surface = MikasaColors.Surface,
    onSurface = MikasaColors.TextPrimary,
    surfaceVariant = MikasaColors.Surface,
    onSurfaceVariant = MikasaColors.TextSecondary,
    error = MikasaColors.Danger,
    outline = MikasaColors.NeonPurpleDim
)

private val MikasaTypography = Typography(
    headlineLarge = TextStyle(fontSize = 30.sp, fontWeight = FontWeight.Bold, color = MikasaColors.TextPrimary),
    headlineSmall = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold, color = MikasaColors.TextPrimary),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold, color = MikasaColors.TextPrimary),
    bodyLarge = TextStyle(fontSize = 16.sp, color = MikasaColors.TextPrimary),
    bodyMedium = TextStyle(fontSize = 14.sp, color = MikasaColors.TextPrimary),
    bodySmall = TextStyle(fontSize = 12.sp, color = MikasaColors.TextSecondary),
    labelSmall = TextStyle(fontSize = 11.sp, fontWeight = FontWeight.Medium, color = MikasaColors.TextSecondary)
)

@Composable
fun MikasaTheme(content: @Composable () -> Unit) {
    // The product is dark-only in v1; the flag is read so a light theme can be added later.
    isSystemInDarkTheme()
    MaterialTheme(
        colorScheme = MikasaScheme,
        typography = MikasaTypography,
        content = content
    )
}
