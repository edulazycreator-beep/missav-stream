package com.munawar.missavstream.ui

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.munawar.missavstream.data.HomeFeed
import com.munawar.missavstream.data.HomeSection
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoItem
import kotlinx.coroutines.delay

/**
 * Beranda sinematik: hero carousel penuh layar di puncak, lalu baris-baris
 * poster horizontal. Semua konten dimuat lewat [MainViewModel.loadHome].
 */
@Composable
fun HomeScreen(
    vm: MainViewModel,
    onSearch: () -> Unit = {},
    onGenres: () -> Unit = {},
    onOpen: (String) -> Unit
) {
    val state by vm.home.collectAsState()

    LaunchedEffect(Unit) { vm.loadHome() }

    Box(Modifier.fillMaxSize().background(Palette.Bg)) {
        when (val s = state) {
            is UiState.Loading -> SkeletonRows(Modifier.statusBarsPadding())

            is UiState.Error -> Box(Modifier.statusBarsPadding()) {
                ErrorBox(s.message) { vm.loadHome() }
            }

            is UiState.Ready -> Feed(
                feed = s.data,
                vm = vm,
                onSearch = onSearch,
                onGenres = onGenres,
                onOpen = onOpen
            )
        }
    }
}

@Composable
private fun Feed(
    feed: HomeFeed,
    vm: MainViewModel,
    onSearch: () -> Unit,
    onGenres: () -> Unit,
    onOpen: (String) -> Unit
) {
    var shown by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(260),
        label = "masukAlpha"
    )
    LaunchedEffect(Unit) { shown = true }

    // Hero lebih pendek: baris konten terlihat sejak awal (tidak tertutup layar penuh).
    val heroHeight = (LocalConfiguration.current.screenHeightDp * 0.52f).dp

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 108.dp)
    ) {
        item(key = "hero") {
            HeroCarousel(
                items = feed.hero,
                height = heroHeight,
                alpha = alpha,
                saved = { id -> vm.isFavorite(id) },
                onOpen = onOpen,
                onSave = { vm.toggleFavorite(it) },
                onSearch = onSearch,
                onGenres = onGenres
            )
        }

        items(feed.rows, key = { it.title }) { section ->
            SectionRow(section = section, onOpen = onOpen)
        }

        if (feed.rows.isEmpty()) {
            item {
                EmptyState(
                    icon = Icons.Filled.Movie,
                    title = "Belum ada video",
                    subtitle = "Coba muat ulang beranda.",
                    actionLabel = "Muat ulang",
                    onAction = { vm.loadHome() },
                    modifier = Modifier.height(300.dp)
                )
            }
        }
    }
}

/** Satu baris tematik: judul + deretan poster yang bisa digeser. */
@Composable
private fun SectionRow(section: HomeSection, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 26.dp)) {
        SectionHeader(title = section.title, trailing = {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = null,
                tint = Palette.TextMuted,
                modifier = Modifier.size(16.dp)
            )
        })
        LazyRow(
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(section.items, key = { it.id }) { item ->
                PosterCard(item = item, onClick = { onOpen(item.id) })
            }
        }
    }
}

/** Hero carousel: gambar penuh, scrim bawah, aksi, dan penanda halaman. */
@Composable
private fun HeroCarousel(
    items: List<VideoItem>,
    height: androidx.compose.ui.unit.Dp,
    alpha: Float,
    saved: (String) -> Boolean,
    onOpen: (String) -> Unit,
    onSave: (VideoItem) -> Unit,
    onSearch: () -> Unit,
    onGenres: () -> Unit
) {
    val pager = rememberPagerState(pageCount = { items.size })

    // Geser otomatis tiap 7 detik selama pengguna tidak menyentuh.
    if (items.size > 1) {
        LaunchedEffect(pager.settledPage) {
            delay(7000)
            val next = (pager.settledPage + 1) % items.size
            pager.animateScrollToPage(next)
        }
    }

    Box(Modifier.fillMaxWidth().height(height)) {
        if (items.isEmpty()) {
            Box(Modifier.fillMaxSize().background(Palette.HeroTint))
        } else {
            HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                HeroSlide(
                    item = items[page],
                    saved = saved(items[page].id),
                    onPlay = { onOpen(items[page].id) },
                    onSave = { onSave(items[page]) }
                )
            }
        }

        // Scrim puncak agar status bar & bilah merek tetap terbaca.
        Box(
            Modifier
                .fillMaxWidth()
                .height(170.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color(0xCC000000),
                        0.6f to Color(0x55000000),
                        1f to Color.Transparent
                    )
                )
        )

        BrandBar(
            onSearch = onSearch,
            onGenres = onGenres,
            modifier = Modifier.align(Alignment.TopStart).statusBarsPadding()
        )

        if (items.size > 1) {
            Row(
                Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 112.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                repeat(items.size) { i ->
                    val active = pager.currentPage == i
                    Box(
                        Modifier
                            .height(4.dp)
                            .width(if (active) 20.dp else 6.dp)
                            .clip(CircleShape)
                            .background(if (active) Palette.Accent else Color.White.copy(alpha = 0.35f))
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroSlide(
    item: VideoItem,
    saved: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit
) {
    Box(Modifier.fillMaxSize().background(Palette.SurfaceHigh)) {
        AsyncImage(
            model = item.thumb,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.42f to Color(0x99000000),
                        0.75f to Color(0xEE000000),
                        1f to Palette.Bg
                    )
                )
        )

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(start = 20.dp, end = 20.dp, bottom = 22.dp)
        ) {
            Text(
                text = "SEDANG TAYANG",
                style = MaterialTheme.typography.labelSmall,
                color = Palette.AccentSoft,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp)
            )
            if (item.duration.isNotBlank()) {
                Text(
                    text = item.duration,
                    style = MaterialTheme.typography.labelMedium,
                    color = Color.White.copy(alpha = 0.78f),
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
            Row(
                Modifier.padding(top = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .background(Color.White)
                        .clickable(onClick = onPlay)
                        .padding(horizontal = 22.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.PlayArrow,
                        contentDescription = null,
                        tint = Palette.Bg,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Tonton",
                        style = MaterialTheme.typography.labelLarge,
                        color = Palette.Bg,
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                Box(
                    Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.14f))
                        .border(1.dp, Color.White.copy(alpha = 0.28f), CircleShape)
                        .clickable(onClick = onSave),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (saved) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                        contentDescription = if (saved) "Hapus dari simpanan" else "Simpan video",
                        tint = Color.White,
                        modifier = Modifier.size(21.dp)
                    )
                }
            }
        }
    }
}

/** Baris merek minimal: titik aksen, nama aplikasi, chip kategori, dan cari. */
@Composable
private fun BrandBar(
    onSearch: () -> Unit,
    onGenres: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 12.dp, top = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Box(
            Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(Palette.Accent)
        )
        Text(
            text = "MissAvStream",
            style = MaterialTheme.typography.titleMedium,
            color = Palette.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .padding(start = 4.dp)
                .weight(1f)
        )
        GlassIconButton(
            icon = Icons.Filled.Search,
            contentDescription = "Cari video",
            onClick = onSearch
        )
        GlassIconButton(
            icon = Icons.Filled.Tune,
            contentDescription = "Kategori",
            onClick = onGenres
        )
    }
}
