package com.munawar.missavstream.ui

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.okhttp.OkHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.hls.HlsMediaSource
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.munawar.missavstream.data.MissavClient
import com.munawar.missavstream.data.UiState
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

@OptIn(UnstableApi::class)
@Composable
fun PlayerScreen(vm: MainViewModel, id: String, onBack: () -> Unit) {
    val context = LocalContext.current
    val state by vm.detail.collectAsState()
    LaunchedEffect(id) { vm.loadDetail(id) }

    val url = (state as? UiState.Ready)?.data?.streamUrl

    val player = remember {
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(dataSourceFactory()))
            .build()
    }

    DisposableEffect(Unit) {
        onDispose { player.release() }
    }

    LaunchedEffect(url) {
        val u = url ?: return@LaunchedEffect
        val src = HlsMediaSource.Factory(dataSourceFactory())
            .createMediaSource(MediaItem.fromUri(u))
        player.setMediaSource(src)
        player.prepare()
        player.playWhenReady = true
    }

    Box(Modifier.fillMaxSize().background(Color.Black)) {
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    this.player = player
                    useController = true
                    resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                    layoutParams = ViewGroup.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.MATCH_PARENT
                    )
                }
            },
            modifier = Modifier.fillMaxSize()
        )

        IconButtonGlass(onBack = onBack)

        when (val s = state) {
            is UiState.Loading -> PlayerStatus(
                title = "Menyiapkan video…",
                subtitle = "Mengambil sumber dari server",
                loading = true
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

@Composable
private fun IconButtonGlass(onBack: () -> Unit) {
    Box(
        Modifier
            .statusBarsPadding()
            .padding(10.dp)
            .size(40.dp)
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onBack),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Kembali",
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun BoxScopeStatus() = Unit

@Composable
private fun PlayerStatus(
    title: String,
    subtitle: String,
    loading: Boolean,
    onRetry: (() -> Unit)? = null
) {
    val pulse = rememberInfiniteTransition(label = "pulse")
    val alpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "alpha"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.55f)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 32.dp)
        ) {
            if (loading) {
                CircularProgressIndicator(
                    color = Palette.Accent,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(34.dp)
                )
            } else {
                Icon(
                    Icons.Filled.CloudOff,
                    contentDescription = null,
                    tint = Palette.AccentSoft,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 14.dp)
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.7f),
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 6.dp)
            )
            if (onRetry != null) {
                Box(
                    Modifier
                        .padding(top = 18.dp)
                        .clip(CircleShape)
                        .background(Palette.Accent)
                        .clickable(onClick = onRetry)
                        .padding(horizontal = 22.dp, vertical = 10.dp)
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
