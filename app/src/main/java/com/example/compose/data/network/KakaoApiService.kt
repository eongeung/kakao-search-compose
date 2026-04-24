package com.example.compose.data.network

import com.example.compose.data.model.ImageSearchResponse
import com.example.compose.data.model.VideoSearchResponse
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.Query

interface KakaoApiService {

    @GET("v2/search/image")
    suspend fun searchImages(
        @Header("Authorization") authorization: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 30
    ): ImageSearchResponse

    @GET("v2/search/vclip")
    suspend fun searchVideos(
        @Header("Authorization") authorization: String,
        @Query("query") query: String,
        @Query("page") page: Int = 1,
        @Query("size") size: Int = 30
    ): VideoSearchResponse
}
