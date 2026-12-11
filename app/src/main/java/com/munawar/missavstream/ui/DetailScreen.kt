package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoItem

@Composable
fun DetailScreen(
    vm: MainViewModel,
    id: String,
    onBack: () -> Unit,
    onPlay: (String) -> Unit,
    onGenre: (String, String) -> Unit
) {
    val state by vm.detail.collectAsState()
    LaunchedEffect(id) { vm.loadDetail(id) }
    var fav by remember(id) { mutableStateOf(vm.isFavorite(id)) }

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
                            .aspectRatio(16f / 11f)
                            .background(Palette.SurfaceHigh)
                            .clickable { onPlay(id) }
                    ) {
                        AsyncImage(
                            model = d.cover,
                            contentDescription = d.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Palette.HeroScrim)
                        )
                        Box(
                            Modifier
                                .align(Alignment.Center)
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(Palette.Accent.copy(alpha = 0.92f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.PlayArrow,
                                contentDescription = "Putar",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                        Column(
                            Modifier
                                .align(Alignment.BottomStart)
                                .padding(start = 16.dp, end = 16.dp, bottom = 14.dp)
                        ) {
                            Text(
                                text = d.title,
                                style = MaterialTheme.typography.headlineSmall,
                                color = Color.White,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // ---- Aksi utama ----
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(start = 16.dp, end = 16.dp, top = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Palette.Accent, Palette.AccentSoft)
                                    )
                                )
                                .clickable { onPlay(id) },
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.PlayArrow,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(22.dp)
                                )
                                Text(
                                    "  Putar sekarang",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                            }
                        }
                        Box(
                            Modifier
                                .size(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Palette.SurfaceHigh)
                                .clickable {
                                    vm.toggleFavorite(
                                        VideoItem(
                                            id = id,
                                            title = d.title,
                                            thumb = d.cover
                                        )
                                    )
                                    fav = !fav
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                if (fav) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = "Favorit",
                                tint = if (fav) Palette.Accent else Palette.TextMuted,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    // ---- Metadata ----
                    if (d.actresses.isNotEmpty()) {
                        MetaRow(
                            icon = Icons.Filled.Person,
                            label = d.actresses.joinToString(", ")
                        )
                    }
                    if (d.releaseDate.isNotBlank()) {
                        MetaRow(icon = Icons.Filled.CalendarMonth, label = d.releaseDate)
                    }

                    if (d.genres.isNotEmpty()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(start = 16.dp, end = 16.dp, top = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            d.genres.take(3).forEach { g ->
                                PillChip(text = g.name, onClick = { onGenre(g.slug, g.name) })
                            }
                        }
                    }

                    if (d.description.isNotBlank()) {
                        SectionHeader(
                            "Sinopsis",
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Text(
                            text = d.description,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Palette.TextMuted,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }

                    Spacer(Modifier.height(28.dp))
                }
            }
        }

        // ---- Tombol kembali mengapung ----
        Box(
            Modifier
                .statusBarsPadding()
                .padding(10.dp)
                .size(40.dp)
                .clip(CircleShape)
                .background(Color.Black.copy(alpha = 0.55f))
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
}

@Composable
private fun MetaRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, top = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = Palette.TextMuted,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = Palette.TextMuted,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(start = 8.dp)
        )
    }
}
