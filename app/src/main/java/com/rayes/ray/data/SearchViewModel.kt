package com.rayes.ray.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.data.repository.ProductRepository
import com.rayes.ray.data.repository.SearchRepository
import com.rayes.ray.models.Product
import com.rayes.ray.models.SearchHistory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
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

    val searchResults: StateFlow<List<Product>> = _searchQuery
        .debounce(400)
        .flatMapLatest { query ->
            if (query.isBlank()) {
                flowOf(emptyList())
            } else {
                productRepository.searchProducts(query)
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var onlineSearchJob: Job? = null

    fun onQueryChange(query: String) {
        _searchQuery.value = query
        if (query.length >= 3) {
            triggerOnlineFetch(query)
        } else {
            onlineSearchJob?.cancel()
            _isSearching.value = false
        }
    }

    private fun triggerOnlineFetch(query: String) {
        onlineSearchJob?.cancel()
        val currentJob = viewModelScope.launch {
            delay(1000) 
            
            _isSearching.value = true
            _errorMessage.value = null
            
            try {
                productRepository.searchOnline(query)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                android.util.Log.e("SearchVM", "Search Error: ${e.localizedMessage}")
            } finally {
                if (onlineSearchJob == this.coroutineContext[Job]) {
                    _isSearching.value = false
                }
            }
        }
        onlineSearchJob = currentJob
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun onSearchExplicit(query: String) {
        viewModelScope.launch {
            if (query.isNotBlank()) {
                searchRepository.saveSearch(query)
                triggerOnlineFetch(query)
            }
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
