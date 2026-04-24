package com.example.compose.data.repository

import com.example.compose.data.model.SearchItem
import com.example.compose.data.network.RetrofitClient
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SearchRepository {
    private val apiService = RetrofitClient.kakaoApiService

    // TODO: Replace with your Kakao REST API key
    private val authorization = "KakaoAK YOUR_KAKAO_REST_API_KEY"

    suspend fun search(query: String): List<SearchItem> = coroutineScope {
        val imageDeferred = async {
            try {
                apiService.searchImages(authorization, query).documents
            } catch (e: Exception) {
                emptyList()
            }
        }
        val videoDeferred = async {
            try {
                apiService.searchVideos(authorization, query).documents
            } catch (e: Exception) {
                emptyList()
            }
        }

        val imageItems = imageDeferred.await().map { doc ->
            SearchItem.ImageItem(
                thumbnailUrl = doc.thumbnailUrl,
                imageUrl = doc.imageUrl,
                siteName = doc.displaySitename,
                docUrl = doc.docUrl,
                datetime = doc.datetime
            )
        }

        val videoItems = videoDeferred.await().map { doc ->
            SearchItem.VideoItem(
                title = doc.title,
                url = doc.url,
                thumbnailUrl = doc.thumbnail,
                author = doc.author,
                playTime = doc.playTime,
                datetime = doc.datetime
            )
        }

        (imageItems + videoItems).sortedByDescending { it.datetime }
    }
}
