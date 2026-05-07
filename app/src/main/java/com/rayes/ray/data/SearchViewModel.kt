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
        if (query.length >= 3) { // Require 3+ chars
            triggerOnlineSearch(query)
        } else {
            _searchResults.value = emptyList()
        }
    }

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private fun triggerOnlineSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            // Local search first
            _searchResults.value = productRepository.searchProductsSync(query)
            
            delay(1500) // Much longer debounce (1.5s) to avoid spamming APIs while typing
            _isSearching.value = true
            _errorMessage.value = null
            try {
                productRepository.searchOnline(query)
                // Update results after online search
                _searchResults.value = productRepository.searchProductsSync(query)
            } catch (e: Exception) {
                // Silently handle common scraper blocks or network issues
                println("Search Search Error: ${e.localizedMessage}")
            } finally {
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
            triggerOnlineSearch(query)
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
