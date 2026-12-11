package com.munawar.missavstream.ui

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Palet gelap sinematik: dasar hampir hitam, aksen merah MissAV. */
object Palette {
    val Accent = Color(0xFFE50914)
    val AccentSoft = Color(0xFFFF4D57)
    val Bg = Color(0xFF08080B)
    val Surface = Color(0xFF101015)
    val SurfaceHigh = Color(0xFF17171E)
    val Outline = Color(0xFF2A2A34)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextMuted = Color(0xFF9A9AA6)
    val Gold = Color(0xFFF5C518)

    /** Gradient gelap untuk overlay poster agar judul terbaca. */
    val PosterScrim = Brush.verticalGradient(
        0.45f to Color.Transparent,
        1f to Color(0xE6000000)
    )

    val HeroScrim = Brush.verticalGradient(
        0f to Color(0xCC08080B),
        0.35f to Color(0x6608080B),
        1f to Bg
    )
}

private val DarkScheme = darkColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0A0D),
    onPrimaryContainer = Color(0xFFFFD9DB),
    secondary = Palette.AccentSoft,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF2A1013),
    onSecondaryContainer = Color(0xFFFFD9DB),
    background = Palette.Bg,
    onBackground = Palette.TextPrimary,
    surface = Palette.Surface,
    onSurface = Palette.TextPrimary,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.TextMuted,
    surfaceContainer = Palette.Surface,
    surfaceContainerHigh = Palette.SurfaceHigh,
    surfaceContainerHighest = Palette.SurfaceHigh,
    outline = Palette.Outline,
    outlineVariant = Palette.Outline,
    error = Color(0xFFFF6B6B),
    onError = Color.Black
)

private val AppTypography = Typography(
    displaySmall = TextStyle(
        fontSize = 30.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.6).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 22.sp,
        lineHeight = 27.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.3).sp
    ),
    titleLarge = TextStyle(
        fontSize = 19.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.Bold
    ),
    titleMedium = TextStyle(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(
        fontSize = 13.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp
    )
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
