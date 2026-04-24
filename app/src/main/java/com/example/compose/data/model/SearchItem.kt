package com.example.compose.data.model

sealed class SearchItem {
    abstract val thumbnail: String
    abstract val datetime: String

    data class ImageItem(
        val thumbnailUrl: String,
        val imageUrl: String,
        val siteName: String,
        val docUrl: String,
        override val datetime: String
    ) : SearchItem() {
        override val thumbnail: String get() = thumbnailUrl
    }

    data class VideoItem(
        val title: String,
        val url: String,
        val thumbnailUrl: String,
        val author: String,
        val playTime: Int,
        override val datetime: String
    ) : SearchItem() {
        override val thumbnail: String get() = thumbnailUrl
    }
}
