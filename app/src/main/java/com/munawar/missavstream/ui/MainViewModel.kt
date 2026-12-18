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
import com.munawar.missavstream.data.HomeFeed
import com.munawar.missavstream.data.HomeSection
import com.munawar.missavstream.data.MissavClient
import com.munawar.missavstream.data.UiState
import com.munawar.missavstream.data.VideoDetail
import com.munawar.missavstream.data.VideoItem
import kotlinx.coroutines.Job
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

    /** Beranda beranda beranda: hero + baris-baris tematik. */
    private val _home = MutableStateFlow<UiState<HomeFeed>>(UiState.Loading)
    val home: StateFlow<UiState<HomeFeed>> = _home.asStateFlow()
    private var homeJob: Job? = null

    /** True selama halaman berikutnya sedang diambil (untuk spinner footer). */
    private val _loadingMore = MutableStateFlow(false)
    val loadingMore: StateFlow<Boolean> = _loadingMore.asStateFlow()

    var page = 1
        private set
    private var currentPath = ""
    private var listJob: Job? = null
    private var loadingMoreFlag = false
    private var endReached = false

    fun loadList(path: String, reset: Boolean = true) {
        if (reset) {
            listJob?.cancel()
            page = 1
            currentPath = path
            loadingMoreFlag = false
            endReached = false
            _loadingMore.value = false
            _list.value = UiState.Loading
        }
        listJob = viewModelScope.launch {
            val p = if (page > 1) "$path?page=$page" else path
            val items = runCatching { client.list(p) }.getOrElse { emptyList() }
            if (items.isEmpty()) {
                if (page == 1) {
                    _list.value = UiState.Error("Gagal memuat. Periksa koneksi lalu coba lagi.")
                } else {
                    // Halaman terakhir sudah habis: jangan minta lagi.
                    endReached = true
                    page -= 1
                }
            } else {
                val prev = (_list.value as? UiState.Ready)?.data.orEmpty()
                _list.value = UiState.Ready(if (reset) items else prev + items)
            }
            loadingMoreFlag = false
            _loadingMore.value = false
        }
    }

    /** Dipanggil dari scroll; aman dipanggil berulang kali. */
    fun loadMore() {
        if (currentPath.isBlank() || loadingMoreFlag || endReached) return
        if (_list.value !is UiState.Ready) return
        loadingMoreFlag = true
        _loadingMore.value = true
        page += 1
        loadList(currentPath, reset = false)
    }

    /**
     * Muat beranda: satu permintaan per baris, berurutan (WebView dipakai bergantian).
     * Baris pertama dipakai sebagai hero carousel.
     */
    fun loadHome() {
        homeJob?.cancel()
        _home.value = UiState.Loading
        homeJob = viewModelScope.launch {
            val sections = HOME_SECTIONS.map { (title, path) ->
                title to runCatching { client.list(path) }.getOrElse { emptyList() }
            }
            val hero = sections.firstOrNull()?.second.orEmpty().take(5)
            val rows = sections.mapNotNull { (title, items) ->
                val clean = items.distinctBy { it.id }
                if (clean.isEmpty()) null else HomeSection(title, clean.take(14))
            }
            _home.value = if (hero.isEmpty() && rows.isEmpty()) {
                UiState.Error("Gagal memuat. Periksa koneksi lalu coba lagi.")
            } else {
                UiState.Ready(HomeFeed(hero, rows))
            }
        }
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
        private val HOME_SECTIONS = listOf(
            "Baru" to "/en/new",
            "Rilis terbaru" to "/en/release",
            "Uncensored" to "/en/uncensored-leak",
            "Sub Inggris" to "/en/english-subtitle"
        )

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[APPLICATION_KEY] as Application
                MainViewModel(app)
            }
        }
    }
}
