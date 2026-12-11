package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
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
fun HomeScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    var tab by remember { mutableIntStateOf(0) }
    val state by vm.list.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val gridState = rememberLazyGridState()

    LaunchedEffect(tab) { vm.loadList(TABS[tab].second) }

    LaunchedEffect(gridState) {
        snapshotFlow { gridState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1 }
            .distinctUntilChanged()
            .collect { last ->
                val total = gridState.layoutInfo.totalItemsCount
                if (total > 0 && last >= total - 4) vm.loadMore()
            }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
    ) {
        BrandBar(onRefresh = { vm.loadList(TABS[tab].second) })

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(bottom = 14.dp)
        ) {
            items(TABS.size) { i ->
                PillChip(
                    text = TABS[i].first,
                    selected = tab == i,
                    onClick = { tab = i }
                )
            }
        }

        when (val s = state) {
            is UiState.Loading -> SkeletonGrid()
            is UiState.Error -> ErrorBox(s.message) { vm.loadList(TABS[tab].second) }
            is UiState.Ready -> {
                val hero = s.data.firstOrNull()
                val rest = if (s.data.size > 1) s.data.drop(1) else emptyList()
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    state = gridState,
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (hero != null) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            HeroCard(hero, onClick = { onOpen(hero.id) })
                        }
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader("Terkini") {
                                Text(
                                    "${s.data.size} judul",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Palette.TextMuted
                                )
                            }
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

@Composable
private fun BrandBar(onRefresh: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 10.dp, bottom = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(Palette.Accent)
        )
        Text(
            text = "MISSAV",
            style = MaterialTheme.typography.headlineSmall,
            color = Palette.TextPrimary,
            modifier = Modifier
                .padding(start = 8.dp)
                .weight(1f)
        )
        Text(
            text = "STREAM",
            style = MaterialTheme.typography.labelSmall,
            color = Palette.TextMuted,
            modifier = Modifier.padding(end = 4.dp)
        )
        IconButton(onClick = onRefresh) {
            Icon(Icons.Filled.Refresh, contentDescription = "Muat ulang", tint = Palette.TextMuted)
        }
    }
}

@Composable
private fun HeroCard(item: VideoItem, onClick: () -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 11f)
            .clip(MaterialTheme.shapes.large)
            .background(Palette.SurfaceHigh)
            .clickable(onClick = onClick)
    ) {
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
                        0.35f to Color.Transparent,
                        1f to Color(0xF208080B)
                    )
                )
        )
        Column(
            Modifier
                .align(Alignment.BottomStart)
                .padding(16.dp)
        ) {
            Text(
                text = "SEDANG TAYANG",
                style = MaterialTheme.typography.labelSmall,
                color = Palette.AccentSoft
            )
            Text(
                text = item.title,
                style = MaterialTheme.typography.titleLarge,
                color = Color.White,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 6.dp)
            )
            Row(
                Modifier
                    .padding(top = 12.dp)
                    .clip(CircleShape)
                    .background(Palette.Accent)
                    .padding(horizontal = 16.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    "Putar",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White,
                    modifier = Modifier.padding(start = 5.dp)
                )
            }
        }
    }
}
