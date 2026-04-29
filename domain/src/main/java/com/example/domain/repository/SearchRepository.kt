package com.example.domain.repository

import com.example.domain.model.SearchItem

interface SearchRepository {
    suspend fun search(query: String): List<SearchItem>
}
