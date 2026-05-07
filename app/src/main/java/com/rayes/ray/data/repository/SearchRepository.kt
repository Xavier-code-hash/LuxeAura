package com.rayes.ray.data.repository

import com.rayes.ray.data.local.SearchHistoryDao
import com.rayes.ray.models.SearchHistory
import kotlinx.coroutines.flow.Flow

class SearchRepository(private val searchHistoryDao: SearchHistoryDao) {

    val recentSearches: Flow<List<SearchHistory>> = searchHistoryDao.getRecentSearches()

    suspend fun saveSearch(query: String) {
        if (query.isBlank()) return
        searchHistoryDao.insertSearch(SearchHistory(query = query.trim()))
    }

    suspend fun removeSearch(query: String) {
        searchHistoryDao.deleteSearch(query)
    }

    suspend fun clearHistory() {
        searchHistoryDao.clearHistory()
    }
}
