package com.munawar.missavstream.ui

import androidx.compose.animation.core.animateDpAsState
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoItem
import kotlinx.coroutines.flow.distinctUntilChanged

private val TABS = listOf(
    "Baru" to "/en/new",
    "Rilis" to "/en/release",
    "Uncensored" to "/en/uncensored-leak",
    "Sub Inggris" to "/en/english-subtitle",
)

@Composable
fun HomeScreen(
    vm: MainViewModel,
    onOpen: (String) -> Unit,
    onSearch: () -> Unit = {},
    onGenres: () -> Unit = {}
) {
    var tab by remember { mutableIntStateOf(0) }
    val state by vm.list.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val gridState = rememberLazyGridState()

    // Animasi masuk: fade + geser 12dp, 250ms.
    var shown by remember { mutableStateOf(false) }
    val alpha by animateFloatAsState(
        targetValue = if (shown) 1f else 0f,
        animationSpec = tween(250),
        label = "masukAlpha"
    )
    val slide by animateDpAsState(
        targetValue = if (shown) 0.dp else 12.dp,
        animationSpec = tween(250),
        label = "masukGeser"
    )
    LaunchedEffect(Unit) { shown = true }

    LaunchedEffect(tab) {
        vm.loadList(TABS[tab].second)
        gridState.scrollToItem(0)
    }

    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { last ->
                val total = gridState.layoutInfo.totalItemsCount
                if (total > 0 && last >= total - 4) vm.loadMore()
            }
    }

    val heroHeight = (LocalConfiguration.current.screenHeightDp * 0.62f).dp

    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
    ) {
        when (val s = state) {
            is UiState.Loading -> SkeletonGrid(Modifier.statusBarsPadding())

            is UiState.Error -> Box(Modifier.statusBarsPadding()) {
                ErrorBox(s.message) { vm.loadList(TABS[tab].second) }
            }

            is UiState.Ready -> {
                val hero = s.data.firstOrNull()
                val rest = if (s.data.size > 1) s.data.drop(1) else emptyList()

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            this.alpha = alpha
                            translationY = slide.toPx()
                        }
                ) {
                    if (hero != null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            HeroBanner(
                                item = hero,
                                height = heroHeight,
                                saved = vm.isFavorite(hero.id),
                                onPlay = { onOpen(hero.id) },
                                onSave = { vm.toggleFavorite(hero) },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = (-16).dp)
                            )
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        BrandBar(onSearch = onSearch)
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(
                            title = "Kategori",
                            actionLabel = "Lihat semua",
                            onAction = onGenres
                        )
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        LazyRow(
                            contentPadding = PaddingValues(end = 4.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            items(TABS.size) { i ->
                                PillChip(
                                    text = TABS[i].first,
                                    selected = tab == i,
                                    onClick = { tab = i }
                                )
                            }
                        }
                    }

                    item(span = { GridItemSpan(maxLineSpan) }) {
                        SectionHeader(
                            title = "Terkini",
                            trailing = {
                                Text(
                                    text = "${s.data.size} judul",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Palette.TextMuted
                                )
                            }
                        )
                    }

                    if (rest.isEmpty()) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            EmptyState(
                                icon = Icons.Filled.Movie,
                                title = "Belum ada video",
                                subtitle = "Coba muat ulang atau pilih kategori lain.",
                                actionLabel = "Muat ulang",
                                onAction = { vm.loadList(TABS[tab].second) },
                                modifier = Modifier.height(280.dp)
                            )
                        }
                    }

                    items(rest, key = { it.id }) { item ->
                        VideoCard(item, onClick = { onOpen(item.id) })
                    }

                    if (loadingMore) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .padding(top = 18.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(22.dp),
                                    strokeWidth = 2.dp,
                                    color = Palette.Accent
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/** Hero sinematik full-bleed: poster cover, scrim dari bawah, aksi di dasar. */
@Composable
private fun HeroBanner(
    item: VideoItem,
    height: androidx.compose.ui.unit.Dp,
    saved: Boolean,
    onPlay: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(height)
            .background(Palette.SurfaceHigh)
    ) {
        AsyncImage(
            model = item.thumb,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Scrim gelap di puncak agar status bar tetap terbaca.
        Box(
            Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(
                    Brush.verticalGradient(
                        0f to Color(0x99000000),
                        1f to Color.Transparent
                    )
                )
        )

        // Scrim utama dari bawah menuju latar aplikasi.
        Box(
            Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        0f to Color.Transparent,
                        0.45f to Color(0x8C000000),
                        0.78f to Color(0xE6000000),
                        1f to Palette.Bg
                    )
                )
        )

        Column(
            Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(20.dp)
        ) {
            Text(
                text = "SEDANG TAYANG",
                style = MaterialTheme.typography.labelSmall,
                color = Palette.AccentSoft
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

/** Baris merek minimal: logo teks + aksi cari. */
@Composable
private fun BrandBar(onSearch: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = 14.dp),
        verticalAlignment = Alignment.CenterVertically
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
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f)
        )
        IconButton(onClick = onSearch) {
            Icon(
                imageVector = Icons.Filled.Search,
                contentDescription = "Cari video",
                tint = Palette.TextMuted
            )
        }
    }
}
