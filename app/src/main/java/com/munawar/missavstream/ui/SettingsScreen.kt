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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Link
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.munawar.missavstream.data.Prefs

/** Pengaturan ringkas: mode tampilan dan alamat situs sumber. */
@Composable
fun SettingsScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val mode by ThemeController.mode.collectAsState()
    var base by remember { mutableStateOf(Prefs.baseUrl(context)) }
    var savedHint by remember { mutableStateOf(false) }

    fun simpan() {
        val clean = base.trim().trimEnd('/')
        if (clean.startsWith("http")) {
            Prefs.setBaseUrl(context, clean)
            base = clean
            savedHint = true
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(Palette.Bg)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 18.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Palette.SurfaceHigh)
                    .border(1.dp, Palette.Outline, CircleShape)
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
            Column(Modifier.padding(start = 12.dp)) {
                Text(
                    "Pengaturan",
                    style = MaterialTheme.typography.labelSmall,
                    color = Palette.AccentSoft
                )
                Text(
                    "Tampilan & sumber",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Palette.TextPrimary
                )
            }
        }

        Label("Mode tampilan")
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            ModeTile(
                title = "Gelap",
                subtitle = "Nyaman malam",
                active = mode == ThemeMode.Dark,
                modifier = Modifier.weight(1f)
            ) { ThemeController.set(context, ThemeMode.Dark) }
            ModeTile(
                title = "Terang",
                subtitle = "Jelas siang",
                active = mode == ThemeMode.Light,
                modifier = Modifier.weight(1f)
            ) { ThemeController.set(context, ThemeMode.Light) }
        }

        Label("Alamat situs")
        Text(
            "Domain MissAV kerap berpindah. Ganti bila aplikasi gagal memuat.",
            style = MaterialTheme.typography.bodySmall,
            color = Palette.TextMuted,
            modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 10.dp)
        )
        TextField(
            value = base,
            onValueChange = {
                base = it
                savedHint = false
            },
            singleLine = true,
            placeholder = { Text(Prefs.DEFAULT_BASE, color = Palette.TextMuted) },
            leadingIcon = {
                Icon(Icons.Filled.Link, contentDescription = null, tint = Palette.TextMuted, modifier = Modifier.size(18.dp))
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { simpan() }),
            shape = RoundedCornerShape(16.dp),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Palette.SurfaceHigh,
                unfocusedContainerColor = Palette.SurfaceHigh,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
                focusedTextColor = Palette.TextPrimary,
                unfocusedTextColor = Palette.TextPrimary,
                cursorColor = Palette.Accent
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        )
        Row(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier
                    .heightIn(min = 44.dp)
                    .clip(CircleShape)
                    .background(Palette.Accent)
                    .clickable(role = Role.Button, onClick = { simpan() })
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Simpan alamat", style = MaterialTheme.typography.labelLarge, color = Color.White)
            }
            if (savedHint) {
                Text(
                    "Tersimpan",
                    style = MaterialTheme.typography.labelMedium,
                    color = Palette.AccentSoft,
                    modifier = Modifier.padding(start = 12.dp)
                )
            }
        }

        Label("Tentang")
        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Palette.Surface)
                .border(1.dp, Palette.Outline, RoundedCornerShape(18.dp))
                .padding(16.dp)
        ) {
            Column {
                Text("MissAvStream", style = MaterialTheme.typography.titleMedium, color = Palette.TextPrimary)
                Text(
                    "Pemutar ringan untuk katalog MissAV: beranda sinematik, pencarian, simpanan, dan pemutar dengan kontrol sendiri.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Palette.TextMuted,
                    modifier = Modifier.padding(top = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun Label(text: String) {
    Text(
        text = text.uppercase(),
        style = MaterialTheme.typography.labelSmall,
        color = Palette.TextMuted,
        modifier = Modifier.padding(start = 16.dp, top = 18.dp, bottom = 8.dp)
    )
}

@Composable
private fun ModeTile(
    title: String,
    subtitle: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier
            .clip(shape)
            .background(if (active) Palette.Accent.copy(alpha = 0.14f) else Palette.Surface)
            .border(1.dp, if (active) Palette.Accent else Palette.Outline, shape)
            .clickable(role = Role.RadioButton, onClick = onClick)
            .semantics { selected = active }
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (title == "Gelap") Icons.Filled.DarkMode else Icons.Filled.LightMode,
            contentDescription = null,
            tint = if (active) Palette.Accent else Palette.TextMuted,
            modifier = Modifier.size(20.dp)
        )
        Column(Modifier.padding(start = 10.dp)) {
            Text(title, style = MaterialTheme.typography.labelLarge, color = Palette.TextPrimary)
            Text(subtitle, style = MaterialTheme.typography.labelSmall, color = Palette.TextMuted)
        }
    }
}
