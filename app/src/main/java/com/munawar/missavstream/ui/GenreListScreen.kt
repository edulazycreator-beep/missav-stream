package com.munawar.missavstream.ui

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.MovieFilter
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.munawar.missavstream.data.UiState

@Composable
fun GenreListScreen(
    vm: MainViewModel,
    slug: String,
    title: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    val state by vm.list.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val page by vm.page.collectAsState()
    val totalPages by vm.totalPages.collectAsState()
    val gridState = rememberLazyGridState()
    LaunchedEffect(slug) { vm.loadList("/en/genres/$slug") }

    // Halaman berganti lewat paginasi -> kembali ke atas.
    LaunchedEffect(page) { gridState.scrollToItem(0) }

    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            Pair(info.visibleItemsInfo.lastOrNull()?.index ?: 0, info.totalItemsCount)
        }.collect { pair ->
            if (pair.second > 0 && pair.first >= pair.second - 4) vm.loadMore()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Palette.GlassStrong)
                    .border(1.dp, Palette.GlassBorder, CircleShape)
                    .clickable(role = Role.Button, onClick = onBack),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Kembali",
                    tint = Palette.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }
            Column(
                Modifier
                    .weight(1f)
                    .padding(start = 12.dp)
            ) {
                Text(
                    text = "Kategori",
                    style = MaterialTheme.typography.labelSmall,
                    color = Palette.AccentSoft
                )
                Text(
                    text = title.replaceFirstChar { it.uppercase() },
                    style = MaterialTheme.typography.headlineSmall,
                    color = Palette.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        when (val s = state) {
            is UiState.Loading -> SkeletonGrid()
            is UiState.Error -> ErrorBox(s.message) { vm.loadList("/en/genres/$slug") }
            is UiState.Ready -> {
                if (s.data.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.MovieFilter,
                        title = "Belum ada judul",
                        subtitle = "Kategori ini masih kosong. Coba kategori lain dulu."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(s.data, key = { it.id }) { item ->
                            VideoCard(item, onClick = { onOpen(item.id) })
                        }
                        if (loadingMore) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(top = 16.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        strokeWidth = 2.dp,
                                        color = Palette.Accent
                                    )
                                }
                            }
                        }
                        if (totalPages > 1) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                PagerBar(
                                    page = page,
                                    totalPages = totalPages,
                                    onPage = { vm.goToPage(it) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
