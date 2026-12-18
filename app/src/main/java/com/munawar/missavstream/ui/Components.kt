package com.munawar.missavstream.ui

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.munawar.missavstream.data.VideoItem

/**
 * Komponen dasar desain "bioskop malam": poster vertikal, kartu lebar,
 * baris geser horizontal, dan permukaan kaca untuk lapisan mengambang.
 */

private val PosterWidth = 118.dp
private val WideWidth = 252.dp

/** Poster 2:3 dengan judul dua baris & lencana durasi. */
@Composable
fun PosterCard(
    item: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    width: androidx.compose.ui.unit.Dp = PosterWidth,
    showTitle: Boolean = true
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = MaterialTheme.shapes.medium

    Column(
        modifier
            .width(width)
            .scale(if (pressed) 0.97f else 1f)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 3f)
                .shadow(if (pressed) 2.dp else 10.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
                .clip(shape)
                .background(Palette.SurfaceHigh)
        ) {
            AsyncImage(
                model = item.thumb,
                contentDescription = item.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(Modifier.fillMaxSize().background(Palette.PosterScrim))

            if (item.duration.isNotBlank()) {
                Text(
                    text = item.duration,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(7.dp)
                        .clip(RoundedCornerShape(5.dp))
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(horizontal = 5.dp, vertical = 2.dp)
                )
            }
        }
        if (showTitle) {
            Text(
                text = item.title,
                style = MaterialTheme.typography.bodySmall,
                color = Palette.TextPrimary.copy(alpha = 0.88f),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 7.dp)
            )
        }
    }
}

/** Kartu lebar 16:9 dengan judul di kaki kartu — untuk baris "Lanjut tonton". */
@Composable
fun WideCard(
    item: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    progress: Float? = null
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val shape = MaterialTheme.shapes.medium

    Box(
        modifier
            .width(WideWidth)
            .scale(if (pressed) 0.98f else 1f)
            .shadow(if (pressed) 2.dp else 10.dp, shape, ambientColor = Color.Black, spotColor = Color.Black)
            .clip(shape)
            .background(Palette.SurfaceHigh)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .aspectRatio(16f / 9f)
    ) {
        AsyncImage(
            model = item.thumb,
            contentDescription = item.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(Modifier.fillMaxSize().background(Palette.PosterScrim))

        Box(
            Modifier
                .align(Alignment.Center)
                .size(42.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = 0.92f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black, modifier = Modifier.size(22.dp))
        }

        Text(
            text = item.title,
            style = MaterialTheme.typography.titleSmall,
            color = Color.White,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth()
                .padding(start = 10.dp, end = 10.dp, bottom = if (progress != null) 14.dp else 9.dp)
        )

        if (progress != null) {
            Box(
                Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(3.dp)
                    .background(Color.White.copy(alpha = 0.22f))
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(progress.coerceIn(0f, 1f))
                        .height(3.dp)
                        .background(Palette.Accent)
                )
            }
        }
    }
}

/** Kartu grid 2 kolom (poster + judul) — dipakai layar daftar. */
@Composable
fun VideoCard(
    item: VideoItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    rank: Int? = null
) {
    Box(modifier) {
        PosterCard(item = item, onClick = onClick, modifier = Modifier.fillMaxWidth(), width = 9999.dp)
        if (rank != null) {
            Text(
                text = "$rank",
                style = MaterialTheme.typography.displaySmall,
                color = Color.White,
                modifier = Modifier
                    .padding(start = 8.dp, top = 2.dp)
                    .shadow(6.dp, CircleShape)
            )
        }
    }
}

/** Grid poster 2 kolom. */
@Composable
fun VideoGrid(
    items: List<VideoItem>,
    onOpen: (String) -> Unit,
    modifier: Modifier = Modifier,
    header: (@Composable () -> Unit)? = null,
    footer: (@Composable () -> Unit)? = null
) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 4.dp, bottom = 28.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        modifier = modifier.fillMaxSize()
    ) {
        if (header != null) {
            item(span = { GridItemSpan(maxLineSpan) }) { header() }
        }
        items(items.size, key = { items[it].id }) { i ->
            VideoCard(items[i], onClick = { onOpen(items[i].id) })
        }
        if (footer != null) {
            item(span = { GridItemSpan(maxLineSpan) }) { footer() }
        }
    }
}

/** Baris geser horizontal dengan judul bagian dan aksi opsional. */
@Composable
fun RowSection(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(start = 16.dp, end = 16.dp),
    content: @Composable () -> Unit
) {
    Column(modifier.fillMaxWidth().padding(top = 22.dp)) {
        SectionHeader(title = title, actionLabel = actionLabel, onAction = onAction)
        LazyRow(
            contentPadding = contentPadding,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) { item { content() } }
    }
}

/** Tombol ikon bulat bergaya kaca di atas poster/hero. */
@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color = Palette.TextPrimary
) {
    Box(
        modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Palette.Glass)
            .border(1.dp, Palette.GlassBorder, CircleShape)
            .clickable(role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = contentDescription, tint = tint, modifier = Modifier.size(18.dp))
    }
}

/** Sapuan shimmer untuk kerangka memuat. */
@Composable
private fun Modifier.shimmer(shape: Shape): Modifier {
    val transition = rememberInfiniteTransition(label = "shimmer")
    val x = transition.animateFloat(
        initialValue = -420f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(tween(1250), RepeatMode.Restart),
        label = "shimmerX"
    )
    return clip(shape)
        .background(Palette.SurfaceHigh)
        .drawBehind {
            val start = x.value
            drawRect(
                Brush.linearGradient(
                    colors = listOf(Palette.SurfaceHigh, Palette.Outline, Palette.SurfaceHigh),
                    start = Offset(start, 0f),
                    end = Offset(start + 420f, 260f)
                )
            )
        }
}

/** Kotak abu dengan animasi shimmer tanpa henti. */
@Composable
fun SkeletonShimmer(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.medium
) {
    Box(modifier.background(Palette.SurfaceHigh, shape).shimmer(shape))
}

/** Kerangka memuat berbentuk grid poster. */
@Composable
fun SkeletonGrid(modifier: Modifier = Modifier, count: Int = 6) {
    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
        userScrollEnabled = false,
        modifier = modifier.fillMaxSize()
    ) {
        items(count) {
            Column {
                SkeletonShimmer(Modifier.fillMaxWidth().aspectRatio(2f / 3f))
                SkeletonShimmer(
                    Modifier.padding(top = 8.dp).fillMaxWidth(0.85f).height(11.dp),
                    shape = RoundedCornerShape(4.dp)
                )
            }
        }
    }
}

/** Kerangka memuat halaman detail: hero lebar + baris teks. */
@Composable
fun SkeletonDetail(modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        SkeletonShimmer(
            Modifier.fillMaxWidth().aspectRatio(16f / 11f),
            shape = RoundedCornerShape(0.dp)
        )
        Column(Modifier.padding(16.dp)) {
            SkeletonShimmer(Modifier.fillMaxWidth(0.7f).height(24.dp), shape = RoundedCornerShape(6.dp))
            SkeletonShimmer(
                Modifier.padding(top = 18.dp).fillMaxWidth().height(46.dp),
                shape = CircleShape
            )
            repeat(3) { i ->
                SkeletonShimmer(
                    Modifier.padding(top = 10.dp).fillMaxWidth(if (i == 2) 0.6f else 1f).height(12.dp),
                    shape = RoundedCornerShape(4.dp)
                )
            }
        }
    }
}

/** Kerangka memuat daftar baris pendek. */
@Composable
fun SkeletonRows(modifier: Modifier = Modifier, count: Int = 8) {
    Column(modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        repeat(count) {
            SkeletonShimmer(Modifier.padding(top = 10.dp).fillMaxWidth().height(58.dp))
        }
    }
}

/**
 * Permukaan kaca: alpha 0.70 + border tipis putih 8%.
 * Blur latar dipakai bila perangkat mendukung (API 31+), di bawahnya no-op.
 */
@Composable
fun GlassBar(
    modifier: Modifier = Modifier,
    shape: Shape = MaterialTheme.shapes.large,
    content: @Composable BoxScope.() -> Unit
) {
    Box(modifier.clip(shape)) {
        Box(
            Modifier
                .matchParentSize()
                .blur(18.dp)
                .background(Palette.GlassStrong)
        )
        Box(Modifier.matchParentSize().border(BorderStroke(1.dp, Palette.GlassBorder), shape))
        content()
    }
}

/** Judul bagian tegas + aksi opsional "Lihat semua". */
@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Palette.TextPrimary,
            modifier = Modifier.weight(1f)
        )
        if (actionLabel != null && onAction != null) {
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .clickable(role = Role.Button, onClick = onAction)
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = Palette.TextMuted
                )
            }
        }
        trailing?.invoke()
        Spacer(Modifier.width(8.dp))
    }
}

/** Chip genre / filter berbentuk pil. */
@Composable
fun PillChip(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    selected: Boolean = false
) {
    Box(
        modifier
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(if (selected) Palette.Accent else Color.Transparent)
            .border(1.dp, if (selected) Color.Transparent else Palette.Outline, CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { this.selected = selected }
            .padding(horizontal = 15.dp, vertical = 9.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) Color.White else Palette.TextMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Keadaan kosong yang ramah. */
@Composable
fun EmptyState(
    icon: ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier.fillMaxSize().padding(36.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(74.dp)
                .clip(CircleShape)
                .background(Palette.SurfaceHigh)
                .border(1.dp, Palette.Outline, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = Palette.TextMuted, modifier = Modifier.size(32.dp))
        }
        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = Palette.TextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 16.dp)
        )
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = Palette.TextMuted,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 6.dp)
        )
        if (actionLabel != null && onAction != null) {
            Button(
                onClick = onAction,
                modifier = Modifier.padding(top = 18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Palette.Accent)
            ) { Text(actionLabel) }
        }
    }
}

@Composable
fun ErrorBox(message: String, onRetry: () -> Unit) {
    EmptyState(
        icon = Icons.Filled.CloudOff,
        title = "Gagal memuat",
        subtitle = message,
        actionLabel = "Coba lagi",
        onAction = onRetry
    )
}

/** Kerangka generik: deretan kotak shimmer. */
@Composable
fun LoadingBox(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SkeletonShimmer(Modifier.fillMaxWidth().aspectRatio(16f / 9f))
        repeat(3) {
            SkeletonShimmer(Modifier.fillMaxWidth().height(14.dp), shape = RoundedCornerShape(4.dp))
        }
    }
}
