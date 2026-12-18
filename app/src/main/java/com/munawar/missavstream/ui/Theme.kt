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
 * Sistem visual "bioskop malam": dasar hitam pekat, aksen merah sinyal,
 * kaca buram untuk lapisan mengambang, tipografi rapat berani.
 * Nama token lama dipertahankan agar seluruh layar tetap kompilasi.
 */
object Palette {
    val Accent = Color(0xFFE50914)
    val AccentSoft = Color(0xFFFF3B45)
    val Bg = Color(0xFF08080A)
    val Surface = Color(0xFF101015)
    val SurfaceHigh = Color(0xFF17171E)

    /** Alias eksplisit untuk permukaan elevasi tinggi. */
    val SurfaceVariant = SurfaceHigh

    /** Garis tipis putih 8% — bukan abu solid. */
    val Outline = Color(0x14FFFFFF)
    val TextPrimary = Color(0xFFF5F5F7)
    val TextMuted = Color(0xFF9A9AA5)
    val Gold = Color(0xFFF5C518)

    /** Kaca untuk bar mengambang & tombol ikon di atas poster. */
    val Glass = Color(0xB3101015)
    val GlassStrong = Color(0xE614141A)
    val GlassBorder = Color(0x1FFFFFFF)

    /** Rona hangat di balik hero agar poster gelap tetap terasa hidup. */
    val HeroTint = Brush.verticalGradient(
        0f to Color(0xFF3A1220),
        0.55f to Color(0xFF1A0A12),
        1f to Bg
    )

    /** Scrim poster: transparan -> hitam pekat di kaki kartu. */
    val PosterScrim = Brush.verticalGradient(
        0f to Color.Transparent,
        0.45f to Color(0x40000000),
        1f to Color(0xD9000000)
    )

    /** Scrim hero: gelap di puncak (status bar) & dasar (aksi). */
    val HeroScrim = Brush.verticalGradient(
        0f to Color(0xE608080A),
        0.30f to Color(0x2208080A),
        0.55f to Color(0x0008080A),
        1f to Bg
    )
}

private val DarkScheme = darkColorScheme(
    primary = Palette.Accent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0A0E),
    onPrimaryContainer = Color(0xFFFFD9DB),
    secondary = Palette.TextMuted,
    onSecondary = Color.Black,
    background = Palette.Bg,
    onBackground = Palette.TextPrimary,
    surface = Palette.Surface,
    onSurface = Palette.TextPrimary,
    surfaceVariant = Palette.SurfaceHigh,
    onSurfaceVariant = Palette.TextMuted,
    outline = Color(0x33FFFFFF),
    outlineVariant = Palette.Outline,
    error = Color(0xFFFF6B6B),
    onError = Color.Black
)

/** Skala tipografi: judul rapat & berani, teks bantu kecil dan tenang. */
private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontSize = 34.sp,
        lineHeight = 37.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-1).sp
    ),
    displayMedium = TextStyle(
        fontSize = 30.sp,
        lineHeight = 33.sp,
        fontWeight = FontWeight.ExtraBold,
        letterSpacing = (-0.9).sp
    ),
    displaySmall = TextStyle(
        fontSize = 26.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.7).sp
    ),
    headlineSmall = TextStyle(
        fontSize = 20.sp,
        lineHeight = 25.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.4).sp
    ),
    titleLarge = TextStyle(
        fontSize = 16.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.SemiBold
    ),
    titleSmall = TextStyle(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold
    ),
    bodyMedium = TextStyle(fontSize = 13.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontSize = 12.sp, lineHeight = 18.sp),
    labelLarge = TextStyle(
        fontSize = 12.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontSize = 11.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontSize = 10.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 1.2.sp
    )
)

/** Poster 14dp, panel 20dp, tombol & chip pil penuh. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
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
