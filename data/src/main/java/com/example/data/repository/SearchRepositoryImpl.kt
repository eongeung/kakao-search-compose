package com.example.data.repository

import com.example.data.network.RetrofitClient
import com.example.domain.model.SearchItem
import com.example.domain.repository.SearchRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class SearchRepositoryImpl : SearchRepository {
    private val apiService = RetrofitClient.kakaoApiService
    private val authorization = "KakaoAK YOUR_KAKAO_REST_API_KEY"

    override suspend fun search(query: String): List<SearchItem> = coroutineScope {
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
