package com.example.domain.usecase

import com.example.domain.model.SearchItem
import com.example.domain.repository.SearchRepository

class SearchUseCase(private val repository: SearchRepository) {
    suspend operator fun invoke(query: String): List<SearchItem> = repository.search(query)
}
