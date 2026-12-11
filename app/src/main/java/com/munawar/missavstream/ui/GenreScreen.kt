package com.munawar.missavstream.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.AssistChip
import androidx.compose.material3.ExperimentalMaterial3Api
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
fun GenreScreen(vm: MainViewModel, onPick: (String) -> Unit) {
    val state by vm.genres.collectAsState()
    LaunchedEffect(Unit) { vm.loadGenres() }

    Scaffold(topBar = { TopAppBar(title = { Text("Kategori") }) }) { pad ->
        when (val s = state) {
            is UiState.Loading -> LoadingBox(Modifier.padding(pad))
            is UiState.Error -> ErrorBox(s.message) { vm.loadGenres() }
            is UiState.Ready -> LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(14.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(pad).fillMaxSize()
            ) {
                items(s.data, key = { it.slug }) { g ->
                    AssistChip(
                        onClick = { onPick(g.slug) },
                        label = { Text(g.name) }
                    )
                }
            }
        }
    }
}
