package com.example.compose.data.model

import com.google.gson.annotations.SerializedName

data class VideoSearchResponse(
    val meta: Meta,
    val documents: List<VideoDocument>
)

data class VideoDocument(
    val title: String,
    val url: String,
    val datetime: String,
    @SerializedName("play_time") val playTime: Int,
    val thumbnail: String,
    val author: String
)
