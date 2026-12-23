package com.munawar.missavstream.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

/**
 * Paginasi bernomor: ‹ 1 2 3 … N ›.
 * Nomor di sekitar halaman aktif selalu terlihat, sisanya diringkas dengan elipsis
 * supaya bar tetap satu baris di layar sempit.
 */
@Composable
fun PagerBar(
    page: Int,
    totalPages: Int,
    onPage: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    if (totalPages <= 1) return
    val last = totalPages
    val numbers = buildList {
        add(1)
        for (n in (page - 1)..(page + 1)) if (n in 2..last - 1) add(n)
        if (last > 1) add(last)
    }.distinct().sorted()

    Row(
        modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ArrowButton(
            enabled = page > 1,
            forward = false,
            onClick = { onPage(page - 1) }
        )
        var prev = 0
        for (n in numbers) {
            if (prev != 0 && n - prev > 1) {
                Text(
                    "…",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.TextMuted,
                    modifier = Modifier.padding(horizontal = 2.dp)
                )
            }
            PageDot(n, n == page, onClick = { onPage(n) })
            prev = n
        }
        ArrowButton(
            enabled = page < last,
            forward = true,
            onClick = { onPage(page + 1) }
        )
    }
}

@Composable
private fun PageDot(n: Int, active: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .widthIn(min = 38.dp)
            .heightIn(min = 38.dp)
            .clip(CircleShape)
            .background(if (active) Palette.Accent else Palette.SurfaceHigh)
            .border(1.dp, if (active) Color.Transparent else Palette.Outline, CircleShape)
            .clickable(role = Role.Tab, onClick = onClick)
            .semantics { selected = active },
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = n.toString(),
            style = MaterialTheme.typography.labelLarge,
            color = if (active) Color.White else Palette.TextPrimary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ArrowButton(enabled: Boolean, forward: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Palette.SurfaceHigh)
            .border(1.dp, Palette.Outline, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (forward) Icons.AutoMirrored.Filled.KeyboardArrowRight
            else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
            contentDescription = if (forward) "Halaman berikutnya" else "Halaman sebelumnya",
            tint = if (enabled) Palette.TextPrimary else Palette.TextMuted.copy(alpha = 0.45f),
            modifier = Modifier.size(20.dp)
        )
    }
}
