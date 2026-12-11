package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun FavoritesScreen(vm: MainViewModel, onOpen: (String) -> Unit) {
    val favs by vm.favs.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
    ) {
        Text(
            text = "Favorit",
            style = MaterialTheme.typography.headlineSmall,
            color = Palette.TextPrimary,
            modifier = Modifier.padding(start = 16.dp, top = 14.dp)
        )
        Text(
            text = if (favs.isEmpty()) "Koleksi pribadimu" else "${favs.size} judul tersimpan",
            style = MaterialTheme.typography.bodySmall,
            color = Palette.TextMuted,
            modifier = Modifier.padding(start = 16.dp, top = 4.dp, bottom = 14.dp)
        )

        if (favs.isEmpty()) {
            EmptyState(
                icon = Icons.Filled.FavoriteBorder,
                title = "Belum ada favorit",
                subtitle = "Tekan ikon hati di halaman detail untuk menyimpan judul ke sini."
            )
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    SectionHeader("Tersimpan")
                }
                items(favs, key = { it.id }) { item ->
                    VideoCard(item, onClick = { onOpen(item.id) })
                }
            }
        }
    }
}
