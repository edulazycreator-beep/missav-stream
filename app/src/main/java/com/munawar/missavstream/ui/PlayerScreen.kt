package com.munawar.missavstream.ui

import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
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

        IconButton(
            onClick = onBack,
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(8.dp)
                .background(Color.Black.copy(alpha = 0.4f))
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = Color.White
            )
        }

        when (val s = state) {
            is UiState.Loading -> Text(
                "Menyiapkan video…",
                color = Color.White,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.align(Alignment.Center)
            )
            is UiState.Error -> Text(
                s.message,
                color = Color.White,
                modifier = Modifier.align(Alignment.Center)
            )
            is UiState.Ready -> if (s.data.streamUrl == null) {
                Text(
                    "Sumber video tidak ditemukan.",
                    color = Color.White,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
