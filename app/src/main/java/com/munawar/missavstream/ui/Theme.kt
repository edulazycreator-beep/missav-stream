package com.munawar.missavstream.ui

import androidx.compose.foundation.shape.CircleShape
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

/**
 * Palet gelap sinematik premium: dasar hampir hitam netral, aksen merah.
 * Nama token lama (Bg, Surface, SurfaceHigh, Accent, TextPrimary, TextMuted,
 * Outline, AccentSoft, Gold, PosterScrim, HeroScrim) dipertahankan agar
 * layar lain tetap kompilasi.
 */
object Palette {
    val Accent = Color(0xFFE50914)
    val AccentSoft = Color(0xFFFF3B45)
    val Bg = Color(0xFF0A0A0C)
    val Surface = Color(0xFF14141A)
    val SurfaceHigh = Color(0xFF1E1E26)

    /** Alias eksplisit untuk permukaan elevasi tinggi. */
    val SurfaceVariant = SurfaceHigh

    /** Garis tipis putih 8% — bukan abu solid. */
    val Outline = Color(0x14FFFFFF)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextMuted = Color(0xFF9A9AA5)
    val Gold = Color(0xFFF5C518)

    /** Scrim bawah untuk poster: transparan -> hitam 0.85. */
    val PosterScrim = Brush.verticalGradient(
        0f to Color.Transparent,
        0.45f to Color(0x40000000),
        1f to Color(0xD9000000)
    )

    val HeroScrim = Brush.verticalGradient(
        0f to Color(0xCC0A0A0C),
        0.35f to Color(0x660A0A0C),
        1f to Bg
    )
}

private val DarkScheme = darkColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0A0D),
    onPrimaryContainer = Color(0xFFFFD9DB),
    secondary = Palette.TextMuted,
    onSecondary = Color(0xFF0A0A0C),
    secondaryContainer = Palette.SurfaceHigh,
    onSecondaryContainer = Palette.TextPrimary,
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
        fontSize = 32.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.5).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 24.sp,
        lineHeight = 29.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(fontSize = 14.sp, lineHeight = 21.sp),
    bodySmall = TextStyle(fontSize = 13.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp
    )
)

/** Kartu 18dp, panel 24dp, tombol & chip pil penuh. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = CircleShape,
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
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
