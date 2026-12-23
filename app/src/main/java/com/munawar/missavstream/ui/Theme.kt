package com.munawar.missavstream.ui

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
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
import com.munawar.missavstream.data.Prefs

/** Mode tampilan yang dipilih pengguna. */
enum class ThemeMode { Dark, Light }

/**
 * Token warna dinamis. Nilai dibaca ulang setiap komposisi, jadi mengganti
 * mode cukup dengan menaikkan [applyMode] lalu membiarkan AppTheme recompose.
 */
object Palette {
    private var dark = true

    fun applyMode(mode: ThemeMode) {
        dark = mode == ThemeMode.Dark
    }

    val Accent get() = if (dark) Color(0xFFE50914) else Color(0xFFC6070F)
    val AccentSoft get() = if (dark) Color(0xFFFF3B45) else Color(0xFFE50914)

    val Bg get() = if (dark) Color(0xFF08080A) else Color(0xFFF6F6F8)
    val Surface get() = if (dark) Color(0xFF101015) else Color(0xFFFFFFFF)
    val SurfaceHigh get() = if (dark) Color(0xFF17171E) else Color(0xFFECECF1)
    val SurfaceVariant get() = SurfaceHigh

    val Outline get() = if (dark) Color(0x14FFFFFF) else Color(0x14000000)
    val TextPrimary get() = if (dark) Color(0xFFF5F5F7) else Color(0xFF0B0B0F)
    val TextMuted get() = if (dark) Color(0xFF9A9AA5) else Color(0xFF6A6A76)
    val Gold get() = if (dark) Color(0xFFF5C518) else Color(0xFFB98A00)

    val Glass get() = if (dark) Color(0xB3101015) else Color(0xC9FFFFFF)
    val GlassStrong get() = if (dark) Color(0xE614141A) else Color(0xF2FFFFFF)
    val GlassBorder get() = if (dark) Color(0x1FFFFFFF) else Color(0x1F000000)

    /** Rona hangat di balik hero agar poster gelap tetap terasa hidup. */
    val HeroTint: Brush
        get() = if (dark) Brush.verticalGradient(
            0f to Color(0xFF3A1220),
            0.55f to Color(0xFF1A0A12),
            1f to Bg
        ) else Brush.verticalGradient(
            0f to Color(0xFFF7DDE2),
            0.55f to Color(0xFFFBF1F2),
            1f to Bg
        )

    /** Scrim poster: transparan -> gelap di kaki kartu (selalu gelap, poster gelap). */
    val PosterScrim: Brush
        get() = Brush.verticalGradient(
            0f to Color.Transparent,
            0.45f to Color(0x40000000),
            1f to Color(0xD9000000)
        )

    /** Scrim hero: gelap di puncak (status bar) & dasar (aksi). */
    val HeroScrim: Brush
        get() = if (dark) Brush.verticalGradient(
            0f to Color(0xE608080A),
            0.30f to Color(0x2208080A),
            0.55f to Color(0x0008080A),
            1f to Bg
        ) else Brush.verticalGradient(
            0f to Color(0xCC000000),
            0.32f to Color(0x33000000),
            0.58f to Color(0x00000000),
            1f to Bg
        )
}

private val DarkScheme = darkColorScheme(
    primary = Color(0xFFE50914),
    onPrimary = Color.White,
    primaryContainer = Color(0xFF3A0A0E),
    onPrimaryContainer = Color(0xFFFFD9DB),
    secondary = Color(0xFF9A9AA5),
    onSecondary = Color.Black,
    background = Color(0xFF08080A),
    onBackground = Color(0xFFF5F5F7),
    surface = Color(0xFF101015),
    onSurface = Color(0xFFF5F5F7),
    surfaceVariant = Color(0xFF17171E),
    onSurfaceVariant = Color(0xFF9A9AA5),
    outline = Color(0x33FFFFFF),
    outlineVariant = Color(0x14FFFFFF),
    error = Color(0xFFFF6B6B),
    onError = Color.Black
)

private val LightScheme = lightColorScheme(
    primary = Color(0xFFC6070F),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFDADC),
    onPrimaryContainer = Color(0xFF410003),
    secondary = Color(0xFF6A6A76),
    onSecondary = Color.White,
    background = Color(0xFFF6F6F8),
    onBackground = Color(0xFF0B0B0F),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0B0B0F),
    surfaceVariant = Color(0xFFECECF1),
    onSurfaceVariant = Color(0xFF6A6A76),
    outline = Color(0x33000000),
    outlineVariant = Color(0x14000000),
    error = Color(0xFFB3261E),
    onError = Color.White
)

/** Sora untuk judul (tegas, modern), Manrope untuk teks isi (lapang). */
val DisplayFont = FontFamily(
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_medium, FontWeight.Medium),
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_bold, FontWeight.Bold),
    Font(R.font.sora_extrabold, FontWeight.ExtraBold)
)

val AppFont = FontFamily(
    Font(R.font.manrope_regular, FontWeight.Normal),
    Font(R.font.manrope_medium, FontWeight.Medium),
    Font(R.font.manrope_semibold, FontWeight.SemiBold),
    Font(R.font.manrope_bold, FontWeight.Bold),
    Font(R.font.manrope_extrabold, FontWeight.ExtraBold)
)

private val AppTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 40.sp, lineHeight = 42.sp, letterSpacing = (-1.4).sp
    ),
    displayMedium = TextStyle(
        fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold,
        fontSize = 32.sp, lineHeight = 35.sp, letterSpacing = (-1.1).sp
    ),
    displaySmall = TextStyle(
        fontFamily = DisplayFont, fontWeight = FontWeight.Bold,
        fontSize = 27.sp, lineHeight = 31.sp, letterSpacing = (-0.8).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = DisplayFont, fontWeight = FontWeight.Bold,
        fontSize = 22.sp, lineHeight = 27.sp, letterSpacing = (-0.5).sp
    ),
    titleLarge = TextStyle(
        fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp, lineHeight = 23.sp, letterSpacing = (-0.3).sp
    ),
    titleMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp, lineHeight = 21.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Normal,
        fontSize = 15.sp, lineHeight = 23.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Normal,
        fontSize = 13.5.sp, lineHeight = 20.sp
    ),
    bodySmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Medium,
        fontSize = 12.sp, lineHeight = 17.sp
    ),
    labelLarge = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Bold,
        fontSize = 13.sp, lineHeight = 17.sp, letterSpacing = 0.2.sp
    ),
    labelMedium = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.SemiBold,
        fontSize = 11.5.sp, lineHeight = 15.sp, letterSpacing = 0.3.sp
    ),
    labelSmall = TextStyle(
        fontFamily = AppFont, fontWeight = FontWeight.Bold,
        fontSize = 10.sp, lineHeight = 13.sp, letterSpacing = 0.6.sp
    )
)

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(34.dp)
)

/**
 * Ikon bilah sistem: putih saat gelap, gelap saat terang.
 * Tanpa ini, ROM yang memaksa tema terang membuat jam/baterai hitam di atas hitam.
 */
@Composable
private fun SystemBars(lightIcons: Boolean) {
    val view = LocalView.current
    val context = LocalContext.current
    val activity = context as? Activity ?: return
    SideEffect {
        val window = activity.window
        WindowCompat.getInsetsController(window, view).apply {
            isAppearanceLightStatusBars = !lightIcons
            isAppearanceLightNavigationBars = !lightIcons
        }
    }
}

@Composable
fun AppTheme(mode: ThemeMode = ThemeMode.Dark, content: @Composable () -> Unit) {
    Palette.applyMode(mode)
    val dark = mode == ThemeMode.Dark
    SystemBars(lightIcons = dark)
    MaterialTheme(
        colorScheme = if (dark) DarkScheme else LightScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}

/** Baca mode tersimpan; dipakai MainActivity. */
fun savedThemeMode(context: android.content.Context): ThemeMode =
    if (Prefs.themeMode(context) == "light") ThemeMode.Light else ThemeMode.Dark
