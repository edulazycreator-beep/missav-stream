package com.munawar.missavstream.data

data class VideoItem(
    val id: String,
    val title: String,
    val thumb: String,
    val duration: String = "",
    val preview: String = ""
)

data class Genre(val name: String, val slug: String)

data class HomeSection(val title: String, val items: List<VideoItem>)

data class HomeFeed(val hero: List<VideoItem>, val rows: List<HomeSection>)

data class VideoDetail(
    val id: String,
    val title: String,
    val cover: String,
    val description: String,
    val genres: List<Genre>,
    val actresses: List<String>,
    val releaseDate: String,
    val streamUrl: String?
)

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Error(val message: String) : UiState<Nothing>
    data class Ready<T>(val data: T) : UiState<T>
}
