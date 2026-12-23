package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.munawar.missavstream.data.UiState

private val SUGGESTIONS = listOf("SSIS", "FC2", "Sub Indo", "VR", "4K", "Amateur")

@Composable
fun SearchScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    var q by remember { mutableStateOf("") }
    var searched by remember { mutableStateOf(false) }
    var focused by remember { mutableStateOf(false) }
    val state by vm.list.collectAsState()
    val loadingMore by vm.loadingMore.collectAsState()
    val page by vm.page.collectAsState()
    val totalPages by vm.totalPages.collectAsState()
    val gridState = rememberLazyGridState()

    // Gulir ke ujung = halaman berikutnya (tetap didukung walau ada paginasi bernomor).
    LaunchedEffect(gridState) {
        snapshotFlow {
            val info = gridState.layoutInfo
            (info.visibleItemsInfo.lastOrNull()?.index ?: 0) to info.totalItemsCount
        }.collect { (last, total) ->
            if (total > 0 && last >= total - 4) vm.loadMore()
        }
    }

    // Halaman berganti -> kembali ke atas supaya hasil baru terbaca dari awal.
    LaunchedEffect(page) {
        if (searched) gridState.scrollToItem(0)
    }

    fun run(key: String = q) {
        val k = key.trim()
        if (k.isEmpty()) return
        q = k
        searched = true
        vm.loadList("/en/search/$k")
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
                .padding(start = 16.dp, end = 16.dp, top = 18.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "Cari",
                style = MaterialTheme.typography.displaySmall,
                color = Palette.TextPrimary,
                modifier = Modifier.weight(1f)
            )
            Box(
                Modifier
                    .padding(bottom = 8.dp)
                    .clip(CircleShape)
                    .background(Palette.Accent.copy(alpha = 0.14f))
                    .border(1.dp, Palette.Accent.copy(alpha = 0.35f), CircleShape)
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    "MISSAV",
                    style = MaterialTheme.typography.labelSmall,
                    color = Palette.AccentSoft
                )
            }
        }
        Text(
            text = "Temukan judul, kode, atau aktris",
            style = MaterialTheme.typography.bodySmall,
            color = Palette.TextMuted,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 14.dp)
        )

        TextField(
            value = q,
            onValueChange = { q = it },
            placeholder = {
                Text(
                    "Judul, kode, atau aktris",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Palette.TextMuted
                )
            },
            singleLine = true,
            leadingIcon = {
                Icon(
                    Icons.Filled.Search,
                    contentDescription = null,
                    tint = Palette.TextMuted,
                    modifier = Modifier.size(20.dp)
                )
            },
            trailingIcon = {
                if (q.isNotEmpty()) {
                    IconButton(onClick = { q = "" }) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Hapus kata kunci",
                            tint = Palette.TextMuted,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            },
            shape = CircleShape,
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Palette.TextPrimary,
                unfocusedTextColor = Palette.TextPrimary,
                cursorColor = Palette.Accent
            ),
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { run() }),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(CircleShape)
                .background(Palette.GlassStrong)
                .border(
                    1.dp,
                    if (focused) Palette.Accent.copy(alpha = 0.55f) else Palette.GlassBorder,
                    CircleShape
                )
                .onFocusChanged { focused = it.isFocused }
        )

        if (!searched) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SUGGESTIONS.size) { i ->
                    PillChip(text = SUGGESTIONS[i], onClick = { run(SUGGESTIONS[i]) })
                }
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier
                        .size(6.dp)
                        .clip(CircleShape)
                        .background(Palette.Accent)
                )
                Text(
                    "Ketik lalu tekan cari di keyboard",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextMuted,
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }

        when (val s = state) {
            is UiState.Loading -> SkeletonGrid()
            is UiState.Error -> ErrorBox(s.message) { run() }
            is UiState.Ready -> {
                if (s.data.isEmpty()) {
                    EmptyState(
                        icon = Icons.Filled.SearchOff,
                        title = "Tidak ada hasil",
                        subtitle = "Coba kata kunci lain atau periksa ejaan pencarianmu."
                    )
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        state = gridState,
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(18.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(span = { GridItemSpan(maxLineSpan) }) {
                            SectionHeader("Hasil untuk \"$q\"") {
                                Text(
                                    "${s.data.size} judul",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Palette.TextMuted
                                )
                            }
                        }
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
