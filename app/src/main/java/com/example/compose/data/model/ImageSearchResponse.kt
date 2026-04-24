package com.example.compose.data.model

import com.google.gson.annotations.SerializedName

data class ImageSearchResponse(
    val meta: Meta,
    val documents: List<ImageDocument>
)

data class ImageDocument(
    val collection: String,
    @SerializedName("thumbnail_url") val thumbnailUrl: String,
    @SerializedName("image_url") val imageUrl: String,
    val width: Int,
    val height: Int,
    @SerializedName("display_sitename") val displaySitename: String,
    @SerializedName("doc_url") val docUrl: String,
    val datetime: String
)
