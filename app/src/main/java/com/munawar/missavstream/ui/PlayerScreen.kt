@file:kotlin.OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.munawar.missavstream.ui

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.ActivityInfo
import android.content.res.Configuration
import android.view.ViewGroup
import android.view.WindowManager
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.munawar.missavstream.data.MissavClient
import com.munawar.missavstream.data.UiState
import kotlinx.coroutines.delay
import okhttp3.OkHttpClient

/**
 * Cloudflare di c.surrit.com memblokir TLS fingerprint non-browser
 * (curl/HttpURLConnection -> 403). OkHttp lolos, jadi semua permintaan
 * media wajib lewat OkHttp + header Referer missav.ws.
 */
@OptIn(UnstableApi::class)
private fun dataSourceFactory(): OkHttpDataSource.Factory {
    val client = OkHttpClient.Builder()
        .followRedirects(true)
        .followSslRedirects(true)
        .build()
    return OkHttpDataSource.Factory(client)
        .setDefaultRequestProperties(
            mapOf(
                "Referer" to MissavClient.REFERER,
                "Origin" to "https://missav.ws",
                "User-Agent" to MissavClient.UA
            )
        )
        .setUserAgent(MissavClient.UA)
}

private fun Context.findActivity(): Activity? {
    var c: Context = this
    while (c is ContextWrapper) {
        if (c is Activity) return c
        c = c.baseContext
    }
    return null
}

private fun formatTime(ms: Long): String {
    val total = ms.coerceAtLeast(0L) / 1000
    val h = total / 3600
    val m = (total % 3600) / 60
    val s = total % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}

private val SPEEDS = listOf(0.5f, 0.75f, 1f, 1.25f, 1.5f, 2f)

/**
 * Pemutar dengan kontrol sendiri (bukan controller bawaan PlayerView):
 * lapisan gelap sinematik, tombol bulat kaca, slider tipis, pilihan kecepatan,
 * kunci layar, dan layar penuh. Kontrol hilang otomatis saat memutar.
 */
@androidx.annotation.OptIn(UnstableApi::class)
@kotlin.OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlayerScreen(vm: MainViewModel, id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }
    val configuration = LocalConfiguration.current
    val isLandscape = configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    val state by vm.detail.collectAsState()
    LaunchedEffect(id) { vm.loadDetail(id) }

    val url = (state as? UiState.Ready)?.data?.streamUrl
    val title = (state as? UiState.Ready)?.data?.title.orEmpty()

    val player = remember {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory()))
            .build()
    }

    var controlsVisible by remember { mutableStateOf(true) }
    var isPlaying by remember { mutableStateOf(false) }
    var buffering by remember { mutableStateOf(true) }
    var ended by remember { mutableStateOf(false) }
    var position by remember { mutableLongStateOf(0L) }
    var duration by remember { mutableLongStateOf(0L) }
    var scrubbing by remember { mutableStateOf(false) }
    var scrubTarget by remember { mutableFloatStateOf(0f) }
    var speed by remember { mutableFloatStateOf(1f) }
    var muted by remember { mutableStateOf(false) }
    var locked by remember { mutableStateOf(false) }
    var speedMenu by remember { mutableStateOf(false) }

    DisposableEffect(Unit) { onDispose { player.release() } }

    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                buffering = playbackState == Player.STATE_BUFFERING
                ended = playbackState == Player.STATE_ENDED
            }
        }
        player.addListener(listener)
        onDispose { player.removeListener(listener) }
    }

    LaunchedEffect(url) {
        val u = url ?: return@LaunchedEffect
        val src = HlsMediaSource.Factory(dataSourceFactory())
            .createMediaSource(MediaItem.fromUri(u))
        player.setMediaSource(src)
        player.prepare()
        player.playWhenReady = true
    }

    // Jaga layar tetap menyala selama memutar.
    DisposableEffect(Unit) {
        activity?.window?.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose { activity?.window?.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON) }
    }

    // Selama di pemutar: bilah status & navigasi disembunyikan (imersif).
    // Saat keluar: bilah dikembalikan dan orientasi direset supaya layar
    // sebelumnya tidak ikut miring (bug orientasi setelah menutup pemutar).
    DisposableEffect(Unit) {
        val act = activity
        val controller = act?.let {
            WindowCompat.getInsetsController(it.window, it.window.decorView)
        }
        controller?.let {
            it.systemBarsBehavior =
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            it.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            act?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            if (!scrubbing) {
                position = player.currentPosition
                duration = player.duration.coerceAtLeast(0L)
            }
            delay(500)
        }
    }

    LaunchedEffect(controlsVisible, isPlaying, locked) {
        if (controlsVisible && isPlaying && !locked) {
            delay(4000)
            controlsVisible = false
        }
    }

    fun toggleFullscreen() {
        val act = activity ?: return
        act.requestedOrientation = if (isLandscape) {
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
        } else {
            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
        }
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = false
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        // Lapisan ketuk: sembunyikan / tampilkan kontrol.
        Box(
            Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    if (!locked) controlsVisible = !controlsVisible
                }
        )

        if (buffering && !ended) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    color = Palette.Accent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(42.dp)
                )
            }
        }

        // Saat terkunci, hanya tombol gembok yang tampil.
        if (locked) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(end = 16.dp)
                    .navigationBarsPadding(),
                contentAlignment = Alignment.CenterEnd
            ) {
                CircleButton(Icons.Filled.Lock, "Buka kunci", 44.dp) {
                    locked = false
                    controlsVisible = true
                }
            }
        }

        AnimatedVisibility(
            visible = controlsVisible && !locked,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(220))
        ) {
            Box(Modifier.fillMaxSize()) {
                // Scrim atas & bawah.
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(170.dp)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Black.copy(alpha = 0.88f),
                                0.6f to Color.Black.copy(alpha = 0.30f),
                                1f to Color.Transparent
                            )
                        )
                )
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(230.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                0f to Color.Transparent,
                                0.45f to Color.Black.copy(alpha = 0.45f),
                                1f to Color.Black.copy(alpha = 0.92f)
                            )
                        )
                )

                // ---- Atas: kembali, judul, kecepatan, kunci ----
                Row(
                    Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 10.dp, end = 12.dp, top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleButton(Icons.AutoMirrored.Filled.ArrowBack, "Kembali", 44.dp, onBack)
                    Column(
                        Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp)
                    ) {
                        Text(
                            text = title.ifBlank { "Memutar" },
                            style = MaterialTheme.typography.titleSmall,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "MISSAV STREAM",
                            style = MaterialTheme.typography.labelSmall,
                            color = Palette.AccentSoft
                        )
                    }

                    Box {
                        SpeedChip(speed) { speedMenu = true }
                        DropdownMenu(
                            expanded = speedMenu,
                            onDismissRequest = { speedMenu = false },
                            containerColor = Palette.GlassStrong
                        ) {
                            SPEEDS.forEach { s ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            if (s == 1f) "Normal" else "${s}x",
                                            color = if (s == speed) Palette.AccentSoft else Color.White,
                                            fontWeight = if (s == speed) FontWeight.Bold else FontWeight.Normal
                                        )
                                    },
                                    onClick = {
                                        speed = s
                                        player.setPlaybackSpeed(s)
                                        speedMenu = false
                                    }
                                )
                            }
                        }
                    }
                    Spacer(Modifier.width(8.dp))
                    CircleButton(Icons.Filled.Lock, "Kunci layar", 44.dp) {
                        locked = true
                        controlsVisible = false
                    }
                }

                // ---- Tengah: mundur 10, putar/jeda, maju 10 ----
                Row(
                    Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(26.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircleButton(Icons.Filled.Replay10, "Mundur 10 detik", 54.dp) {
                        player.seekTo((player.currentPosition - 10_000).coerceAtLeast(0L))
                    }
                    Box(
                        Modifier
                            .size(74.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable {
                                if (ended) {
                                    player.seekTo(0L)
                                    player.play()
                                } else if (isPlaying) {
                                    player.pause()
                                } else {
                                    player.play()
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = when {
                                ended -> Icons.Filled.Replay
                                isPlaying -> Icons.Filled.Pause
                                else -> Icons.Filled.PlayArrow
                            },
                            contentDescription = if (isPlaying) "Jeda" else "Putar",
                            tint = Color.Black,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                    CircleButton(Icons.Filled.Forward10, "Maju 10 detik", 54.dp) {
                        player.seekTo(player.currentPosition + 10_000)
                    }
                }

                // ---- Bawah: waktu, slider, aksi ----
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(start = 20.dp, end = 20.dp, bottom = 18.dp)
                ) {
                    val max = duration.coerceAtLeast(1L)
                    val current = if (scrubbing) (scrubTarget * max).toLong() else position
                    Slider(
                        value = (current.toFloat() / max).coerceIn(0f, 1f),
                        onValueChange = {
                            scrubbing = true
                            scrubTarget = it
                        },
                        onValueChangeFinished = {
                            player.seekTo((scrubTarget * max).toLong())
                            scrubbing = false
                        },
                        colors = SliderDefaults.colors(
                            thumbColor = Palette.Accent,
                            activeTrackColor = Palette.Accent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.28f)
                        ),
                        thumb = {
                            Box(
                                Modifier
                                    .size(15.dp)
                                    .clip(CircleShape)
                                    .background(Palette.Accent)
                            )
                        },
                        track = { sliderState ->
                            val frac = ((sliderState.value - sliderState.valueRange.start) /
                                (sliderState.valueRange.endInclusive - sliderState.valueRange.start))
                                .coerceIn(0f, 1f)
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(Color.White.copy(alpha = 0.26f))
                            ) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(frac)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(50))
                                        .background(Palette.Accent)
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${formatTime(current)} / ${formatTime(duration)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Spacer(Modifier.weight(1f))
                        CircleButton(
                            if (muted) Icons.Filled.VolumeOff else Icons.Filled.VolumeUp,
                            if (muted) "Nyalakan suara" else "Bisukan",
                            40.dp
                        ) {
                            muted = !muted
                            player.volume = if (muted) 0f else 1f
                        }
                        Spacer(Modifier.width(8.dp))
                        CircleButton(
                            if (isLandscape) Icons.Filled.FullscreenExit else Icons.Filled.Fullscreen,
                            if (isLandscape) "Keluar layar penuh" else "Layar penuh",
                            40.dp
                        ) { toggleFullscreen() }
                    }
                }
            }
        }

        // Status pengambilan sumber.
        when (val s = state) {
            is UiState.Loading -> PlayerStatus(
                title = "Menyiapkan video…",
                subtitle = "Mengambil sumber dari server",
                loading = true,
                onRetry = null
            )
            is UiState.Error -> PlayerStatus(
                title = "Gagal memuat",
                subtitle = s.message,
                loading = false,
                onRetry = { vm.loadDetail(id) }
            )
            is UiState.Ready -> if (s.data.streamUrl == null) {
                PlayerStatus(
                    title = "Sumber tidak ditemukan",
                    subtitle = "Coba buka ulang halaman detail.",
                    loading = false,
                    onRetry = { vm.loadDetail(id) }
                )
            }
        }
    }
}

/** Tombol bulat kaca di atas video. */
@Composable
private fun CircleButton(
    icon: ImageVector,
    label: String,
    size: Dp,
    onClick: () -> Unit
) {
    Box(
        Modifier
            .size(size)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = Color.White,
            modifier = Modifier.size(size * 0.46f)
        )
    }
}

@Composable
private fun SpeedChip(speed: Float, onClick: () -> Unit) {
    Box(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(Color.Black.copy(alpha = 0.42f))
            .border(1.dp, Color.White.copy(alpha = 0.14f), RoundedCornerShape(50))
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 7.dp)
    ) {
        Text(
            text = if (speed == 1f) "1x" else "${speed}x",
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}

@Composable
private fun PlayerStatus(
    title: String,
    subtitle: String,
    loading: Boolean,
    onRetry: (() -> Unit)?
) {
    val transition = rememberInfiniteTransition(label = "pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.35f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg.copy(alpha = 0.92f)),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (loading) {
                CircularProgressIndicator(
                    color = Palette.Accent,
                    strokeWidth = 2.5.dp,
                    modifier = Modifier.size(38.dp)
                )
            }
            Spacer(Modifier.height(18.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Palette.TextMuted.copy(alpha = pulse),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 32.dp)
            )
            if (onRetry != null) {
                Spacer(Modifier.height(20.dp))
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Palette.Accent)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 24.dp, vertical = 11.dp)
                ) {
                    Text(
                        "Coba lagi",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White
                    )
                }
            }
        }
    }
}
