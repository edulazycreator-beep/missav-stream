package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoItem

/**
 * Halaman detail sinematik: cover besar 55% tinggi layar dengan scrim gelap,
 * judul display, chip metadata, aksi Tonton/Simpan, lalu rekomendasi "Mirip ini"
 * dari daftar yang sudah dimuat (tanpa permintaan jaringan baru).
 */
@Composable
fun DetailScreen(
    vm: MainViewModel,
    id: String,
    onBack: () -> Unit,
    onPlay: (String) -> Unit,
    onGenre: (String, String) -> Unit
) {
    val state by vm.detail.collectAsState()
    val listState by vm.list.collectAsState()
    val homeState by vm.home.collectAsState()
    LaunchedEffect(id) { vm.loadDetail(id) }
    var fav by remember(id) { mutableStateOf(vm.isFavorite(id)) }

    val heroHeight = (LocalConfiguration.current.screenHeightDp * 0.55f).dp

    Box(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
    ) {
        when (val s = state) {
            is UiState.Loading -> LoadingBox()
            is UiState.Error -> Column(
                Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
            ) {
                ErrorBox(s.message) { vm.loadDetail(id) }
            }
            is UiState.Ready -> {
                val d = s.data
                val fromList = (listState as? UiState.Ready)?.data.orEmpty()
                val fromHome = (homeState as? UiState.Ready)?.data?.rows
                    ?.flatMap { it.items }
                    .orEmpty()
                val similar = (fromList + fromHome)
                    .filter { it.id != id }
                    .distinctBy { it.id }
                    .take(8)

                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                ) {
                    // ---- Hero cover ----
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(heroHeight)
                            .background(Palette.Surface)
                    ) {
                        AsyncImage(
                            model = d.cover,
                            contentDescription = "Sampul ${d.title}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        // Scrim: gelap di atas (agar tombol terbaca) lalu menyatu ke Bg.
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        0f to Color.Black.copy(alpha = 0.55f),
                                        0.35f to Color.Transparent,
                                        0.72f to Palette.Bg.copy(alpha = 0.75f),
                                        1f to Palette.Bg
                                    )
                                )
                        )
                        Column(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 20.dp, end = 20.dp, bottom = 6.dp)
                        ) {
                            Text(
                                text = d.title,
                                style = MaterialTheme.typography.displaySmall,
                                color = Palette.TextPrimary,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // ---- Chip metadata ----
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (id.isNotBlank()) {
                            MetaChip(text = id.uppercase())
                        }
                        if (d.releaseDate.isNotBlank()) {
                            MetaChip(text = d.releaseDate)
                        }
                        d.genres.take(2).forEach { g ->
                            MetaChip(text = g.name, onClick = { onGenre(g.slug, g.name) })
                        }
                    }

                    // ---- Deskripsi ringkas ----
                    if (d.description.isNotBlank()) {
                        Text(
                            text = d.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Palette.TextMuted,
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 14.dp)
                        )
                    }

                    if (d.actresses.isNotEmpty()) {
                        Text(
                            text = d.actresses.joinToString(", "),
                            style = MaterialTheme.typography.bodySmall,
                            color = Palette.TextMuted,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 8.dp)
                        )
                    }

                    // ---- Aksi utama ----
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 20.dp, end = 20.dp, top = 18.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            Modifier
                                .weight(1f)
                                .heightIn(min = 52.dp)
                                .clip(CircleShape)
                                .background(Palette.TextPrimary)
                                .clickable { onPlay(id) }
                                .padding(horizontal = 22.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Palette.Bg,
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "Tonton",
                                style = MaterialTheme.typography.titleMedium,
                                color = Palette.Bg
                            )
                        }

                        Row(
                            Modifier
                                .heightIn(min = 52.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.08f))
                                .border(1.dp, Palette.Outline, CircleShape)
                                .clickable {
                                    vm.toggleFavorite(
                                        VideoItem(
                                            id = id,
                                            title = d.title,
                                            thumb = d.cover
                                        )
                                    )
                                    fav = !fav
                                }
                                .padding(horizontal = 18.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (fav) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                                contentDescription = if (fav) "Hapus dari simpanan" else "Simpan video",
                                tint = if (fav) Palette.Accent else Palette.TextPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (fav) "Tersimpan" else "Simpan",
                                style = MaterialTheme.typography.labelLarge,
                                color = Palette.TextPrimary
                            )
                        }
                    }

                    // ---- Mirip ini ----
                    if (similar.isNotEmpty()) {
                        SectionHeader(
                            "Mirip ini",
                            modifier = Modifier.padding(top = 8.dp)
                        )
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(similar, key = { it.id }) { item ->
                                WideCard(item = item, onClick = { onPlay(item.id) })
                            }
                        }
                    }

                    Spacer(Modifier.height(32.dp))
                }
            }
        }

        // ---- Tombol kembali glass 48dp ----
        Box(
            Modifier
                .statusBarsPadding()
                .padding(12.dp)
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.45f))
                .border(1.dp, Palette.Outline, CircleShape)
                .clickable(onClick = onBack),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = Palette.TextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

/** Chip metadata kecil bergaya glass. */
@Composable
private fun MetaChip(text: String, onClick: (() -> Unit)? = null) {
    Box(
        Modifier
            .heightIn(min = 32.dp)
            .clip(RoundedCornerShape(50))
            .background(Color.White.copy(alpha = 0.07f))
            .border(1.dp, Palette.Outline, RoundedCornerShape(50))
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 12.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = Palette.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
