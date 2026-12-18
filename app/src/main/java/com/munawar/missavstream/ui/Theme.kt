package com.munawar.missavstream.ui

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.munawar.missavstream.R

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

/**
 * Plus Jakarta Sans (OFL) — grotesk geometris modern: tegas di judul,
 * tetap lapang di teks kecil. Dipakai untuk SELURUH aplikasi.
 */
val AppFont = FontFamily(
    Font(R.font.plusjakartasans_regular, FontWeight.Normal),
    Font(R.font.plusjakartasans_medium, FontWeight.Medium),
    Font(R.font.plusjakartasans_semibold, FontWeight.SemiBold),
    Font(R.font.plusjakartasans_bold, FontWeight.Bold),
    Font(R.font.plusjakartasans_extrabold, FontWeight.ExtraBold)
)

private fun ts(
    size: Int,
    lineHeight: Int,
    weight: FontWeight,
    spacing: Double = 0.0
) = TextStyle(
    fontFamily = AppFont,
    fontSize = size.sp,
    lineHeight = lineHeight.sp,
    fontWeight = weight,
    letterSpacing = spacing.sp
)

/** Skala tipografi: judul rapat & berani, teks bantu kecil dan tenang. */
private val AppTypography = Typography(
    displayLarge = ts(34, 38, FontWeight.ExtraBold, -1.0),
    displayMedium = ts(30, 34, FontWeight.ExtraBold, -0.9),
    displaySmall = ts(26, 31, FontWeight.Bold, -0.7),
    headlineSmall = ts(20, 26, FontWeight.Bold, -0.4),
    titleLarge = ts(16, 22, FontWeight.Bold, -0.2),
    titleMedium = ts(14, 20, FontWeight.SemiBold),
    titleSmall = ts(13, 18, FontWeight.SemiBold),
    bodyMedium = ts(13, 20, FontWeight.Normal),
    bodySmall = ts(12, 18, FontWeight.Normal),
    labelLarge = ts(12, 16, FontWeight.SemiBold, 0.2),
    labelMedium = ts(11, 15, FontWeight.Medium, 0.3),
    labelSmall = ts(10, 14, FontWeight.Bold, 1.2)
)

/** Poster 14dp, panel 20dp, tombol & chip pil penuh. */
private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

/**
 * Ikon bilah status & navigasi selalu TERANG karena latar aplikasi selalu gelap.
 * Tanpa ini, ROM yang memaksa tema terang membuat jam/baterai hitam di atas hitam.
 */
@Composable
fun SystemBars(lightIcons: Boolean = true) {
    val view = LocalView.current
    val context = LocalContext.current
    if (view.isInEditMode) return
    SideEffect {
        val window = (context as? Activity)?.window ?: return@SideEffect
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !lightIcons
            isAppearanceLightNavigationBars = !lightIcons
        }
    }
}

@Composable
fun AppTheme(content: @Composable () -> Unit) {
    // Aplikasi selalu bertema gelap; paksa ikon sistem terang.
    SystemBars(lightIcons = true)
    MaterialTheme(
        colorScheme = DarkScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
