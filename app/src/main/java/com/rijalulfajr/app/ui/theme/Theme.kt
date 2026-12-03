package com.rijalulfajr.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

object DarkDawnColors {
    val NightNavy = Color(0xFF070D19)
    val SurfaceNavy = Color(0xFF0F1A2E)
    val SurfaceElevated = Color(0xFF162440)
    val NavBarNavy = Color(0xFF0B1324)
    val BorderNavy = Color(0xFF233554)

    val GoldenAmber = Color(0xFFF5B041)
    val DawnGoldLight = Color(0xFFFFD27D)
    val AmberDeep = Color(0xFFD9821E)
    val AmberTint = Color(0x26F5B041)

    val EmeraldGlow = Color(0xFF34D399)
    val EmeraldTint = Color(0x2434D399)
    val SkyCalm = Color(0xFF60A5FA)
    val SkyTint = Color(0x2460A5FA)

    val TextPrimary = Color(0xFFF8FAFC)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)
    val DangerRose = Color(0xFFF87171)
    val DangerTint = Color(0x24F87171)
}

private val DarkDawnColorScheme = darkColorScheme(
    primary = DarkDawnColors.GoldenAmber,
    onPrimary = DarkDawnColors.NightNavy,
    primaryContainer = DarkDawnColors.SurfaceElevated,
    onPrimaryContainer = DarkDawnColors.DawnGoldLight,
    secondary = DarkDawnColors.EmeraldGlow,
    onSecondary = DarkDawnColors.NightNavy,
    secondaryContainer = DarkDawnColors.SurfaceElevated,
    onSecondaryContainer = DarkDawnColors.EmeraldGlow,
    tertiary = DarkDawnColors.SkyCalm,
    onTertiary = DarkDawnColors.NightNavy,
    background = DarkDawnColors.NightNavy,
    onBackground = DarkDawnColors.TextPrimary,
    surface = DarkDawnColors.SurfaceNavy,
    onSurface = DarkDawnColors.TextPrimary,
    surfaceVariant = DarkDawnColors.SurfaceElevated,
    onSurfaceVariant = DarkDawnColors.TextSecondary,
    outline = DarkDawnColors.BorderNavy,
    error = DarkDawnColors.DangerRose,
    onError = DarkDawnColors.NightNavy
)

private val DarkDawnTypography = Typography(
    headlineMedium = TextStyle(
        fontSize = 24.sp,
        lineHeight = 32.sp,
        fontWeight = FontWeight.Bold,
        color = DarkDawnColors.TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        color = DarkDawnColors.TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        color = DarkDawnColors.TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 23.sp,
        fontWeight = FontWeight.Normal,
        color = DarkDawnColors.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Normal,
        color = DarkDawnColors.TextSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium
    )
)

@Composable
fun RijalulFajrTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkDawnColorScheme,
        typography = DarkDawnTypography,
        content = content
    )
}
