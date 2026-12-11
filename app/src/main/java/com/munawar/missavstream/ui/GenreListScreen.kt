package com.munawar.missavstream.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.munawar.missavstream.data.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GenreListScreen(
    vm: MainViewModel,
    slug: String,
    title: String,
    onBack: () -> Unit,
    onOpen: (String) -> Unit
) {
    val state by vm.list.collectAsState()
    LaunchedEffect(slug) { vm.loadList("/en/genres/$slug") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { pad ->
        when (val s = state) {
            is UiState.Loading -> LoadingBox(Modifier.padding(pad))
            is UiState.Error -> ErrorBox(s.message) { vm.loadList("/en/genres/$slug") }
            is UiState.Ready -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.padding(pad).fillMaxSize()
            ) {
                items(s.data, key = { it.id }) { item ->
                    VideoCard(item, onClick = { onOpen(item.id) })
                }
            }
        }
    }
}
