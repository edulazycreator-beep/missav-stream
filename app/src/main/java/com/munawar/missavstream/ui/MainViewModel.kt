package com.munawar.missavstream.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import android.app.Application
import com.munawar.missavstream.data.FavoritesStore
import com.munawar.missavstream.data.Genre
import com.munawar.missavstream.data.MissavClient
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoDetail
import com.munawar.missavstream.data.VideoItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : ViewModel() {

    private val client = MissavClient(app)
    private val favorites = FavoritesStore(app)

    private val _list = MutableStateFlow<UiState<List<VideoItem>>>(UiState.Loading)
    val list: StateFlow<UiState<List<VideoItem>>> = _list.asStateFlow()

    private val _detail = MutableStateFlow<UiState<VideoDetail>>(UiState.Loading)
    val detail: StateFlow<UiState<VideoDetail>> = _detail.asStateFlow()

    private val _genres = MutableStateFlow<UiState<List<Genre>>>(UiState.Loading)
    val genres: StateFlow<UiState<List<Genre>>> = _genres.asStateFlow()

    private val _favs = MutableStateFlow(favorites.all())
    val favs: StateFlow<List<VideoItem>> = _favs.asStateFlow()

    var page = 1
        private set
    private var currentPath = ""

    fun loadList(path: String, reset: Boolean = true) {
        if (reset) {
            page = 1
            currentPath = path
            _list.value = UiState.Loading
        }
        viewModelScope.launch {
            val p = if (page > 1) "$path?page=$page" else path
            val items = runCatching { client.list(p) }.getOrElse { emptyList() }
            if (items.isEmpty() && page == 1) {
                _list.value = UiState.Error("Gagal memuat. Periksa koneksi lalu coba lagi.")
            } else {
                val prev = (_list.value as? UiState.Ready)?.data.orEmpty()
                _list.value = UiState.Ready(if (reset) items else prev + items)
            }
        }
    }

    fun loadMore() {
        if (currentPath.isBlank()) return
        page += 1
        loadList(currentPath, reset = false)
    }

    fun loadDetail(id: String) {
        _detail.value = UiState.Loading
        viewModelScope.launch {
            val d = runCatching { client.detail(id) }.getOrNull()
            _detail.value = if (d == null) UiState.Error("Detail tidak bisa dimuat.")
            else UiState.Ready(d)
        }
    }

    fun loadGenres() {
        _genres.value = UiState.Loading
        viewModelScope.launch {
            val g = runCatching { client.genres() }.getOrElse { emptyList() }
            _genres.value = if (g.isEmpty()) UiState.Error("Genre tidak bisa dimuat.")
            else UiState.Ready(g)
        }
    }

    fun isFavorite(id: String) = favorites.contains(id)

    fun toggleFavorite(item: VideoItem) {
        favorites.toggle(item)
        _favs.value = favorites.all()
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                MainViewModel(app)
            }
        }
    }
}
