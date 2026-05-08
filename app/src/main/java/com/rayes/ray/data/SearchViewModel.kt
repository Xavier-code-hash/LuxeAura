package com.rayes.ray.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.data.repository.ProductRepository
import com.rayes.ray.data.repository.SearchRepository
import com.rayes.ray.models.Product
import com.rayes.ray.models.SearchHistory
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SearchViewModel(application: Application) : AndroidViewModel(application) {
    private val searchRepository: SearchRepository
    private val productRepository: ProductRepository

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _isSearching = MutableStateFlow(false)
    val isSearching: StateFlow<Boolean> = _isSearching.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    val recentSearches: StateFlow<List<SearchHistory>> 

    init {
        val db = AppDatabase.getDatabase(application)
        searchRepository = SearchRepository(db.searchHistoryDao())
        val productDao = db.productDao()
        val variationDao = db.variationDao()
        productRepository = ProductRepository(application, productDao, variationDao)

        recentSearches = searchRepository.recentSearches.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )
    }

    private val _searchResults = MutableStateFlow<List<Product>>(emptyList())
    val searchResults: StateFlow<List<Product>> = _searchResults.asStateFlow()

    private var searchJob: Job? = null

    fun onQueryChange(query: String) {
        _searchQuery.value = query
        if (query.isNotBlank()) {
            triggerSearchInternal(query)
        } else {
            _searchResults.value = emptyList()
        }
    }

    private fun triggerSearchInternal(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            _isSearching.value = true
            // 1. Show local results immediately
            _searchResults.value = productRepository.searchProductsSync(query)

            if (query.length >= 3) {
                // Short debounce before network call
                delay(500)
                _errorMessage.value = null
                try {
                    // 2. Trigger online fetch
                    productRepository.searchOnline(query)

                    // 3. Refresh results from local DB after online fetch
                    _searchResults.value = productRepository.searchProductsSync(query)
                } catch (e: Exception) {
                    android.util.Log.e("SearchVM", "Search Error: ${e.localizedMessage}")
                } finally {
                    _isSearching.value = false
                }
            } else {
                _isSearching.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun onSearchExplicit(query: String) {
        viewModelScope.launch {
            searchRepository.saveSearch(query)
            triggerSearchInternal(query)
        }
    }

    fun removeRecentSearch(query: String) {
        viewModelScope.launch {
            searchRepository.removeSearch(query)
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            searchRepository.clearHistory()
        }
    }
}
