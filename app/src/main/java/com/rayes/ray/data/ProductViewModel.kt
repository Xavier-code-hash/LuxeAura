package com.rayes.ray.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.data.repository.ProductRepository
import com.rayes.ray.models.Product
import com.rayes.ray.models.Variation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay

data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: String? = null,
    val selectedMaterial: String? = null,
    val selectedOccasion: String? = null,
    val minPrice: Double = 0.0,
    val maxPrice: Double = Double.MAX_VALUE,
    val minSustainability: Int = 0,
    val sortOrder: SortOrder = SortOrder.NEWEST,
    val isFilterActive: Boolean = false
)

enum class SortOrder {
    NEWEST,
    PRICE_LOW_TO_HIGH,
    PRICE_HIGH_TO_LOW
}

/** Default feminine-focused categories always shown in the nav bar */
val DEFAULT_CATEGORIES = listOf("Clothing", "Jewelry", "Bags", "Shoes", "Accessories")

class ProductViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: ProductRepository

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val _isSearchingOnline = MutableStateFlow(false)
    val isSearchingOnline: StateFlow<Boolean> = _isSearchingOnline.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _filterState = MutableStateFlow(FilterState())
    val filterState: StateFlow<FilterState> = _filterState.asStateFlow()

    private val _availableCategories = MutableStateFlow(DEFAULT_CATEGORIES)
    val availableCategories: StateFlow<List<String>> = _availableCategories.asStateFlow()

    private val _availableMaterials = MutableStateFlow<List<String>>(emptyList())
    val availableMaterials: StateFlow<List<String>> = _availableMaterials.asStateFlow()

    private val _availableOccasions = MutableStateFlow<List<String>>(emptyList())
    val availableOccasions: StateFlow<List<String>> = _availableOccasions.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        val productDao = db.productDao()
        val variationDao = db.variationDao()
        repository = ProductRepository(application, productDao, variationDao)

        // Load cached products — the repository handles seeding/background refresh on its own
        loadCachedProducts()
    }

    private fun loadCachedProducts() {
        viewModelScope.launch {
            repository.allProducts.collect { products ->
                if (products.isNotEmpty()) {
                    updateAvailableFilters(products)
                }
            }
        }
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    val products: StateFlow<List<Product>> = combine(
        _filterState,
        repository.allProducts
    ) { filter, allProducts ->
        // Apply filters on the full product list
        var filtered = allProducts

        // Search query filter (Multi-word "AND" logic)
        if (filter.searchQuery.isNotEmpty()) {
            val keywords = filter.searchQuery.lowercase().split("\\s+".toRegex()).filter { it.isNotBlank() }
            filtered = filtered.filter { product ->
                val searchField = (product.name + " " + product.category + " " + product.description + " " + product.material).lowercase()
                keywords.all { searchField.contains(it) }
            }
        }

        // Category filter
        if (filter.selectedCategory != null) {
            filtered = filtered.filter { it.category.equals(filter.selectedCategory, ignoreCase = true) }
        }

        // Material filter
        if (filter.selectedMaterial != null) {
            filtered = filtered.filter { it.material.contains(filter.selectedMaterial, ignoreCase = true) }
        }

        // Occasion filter
        if (filter.selectedOccasion != null) {
            filtered = filtered.filter { it.occasion.equals(filter.selectedOccasion, ignoreCase = true) }
        }

        // Sustainability filter
        if (filter.minSustainability > 0) {
            filtered = filtered.filter { it.sustainabilityRating >= filter.minSustainability }
        }

        // Price range filter
        filtered = filtered.filter { product ->
            product.price >= filter.minPrice && product.price <= filter.maxPrice
        }

        // Sort
        when (filter.sortOrder) {
            SortOrder.NEWEST -> filtered
            SortOrder.PRICE_LOW_TO_HIGH -> filtered.sortedBy { it.price }
            SortOrder.PRICE_HIGH_TO_LOW -> filtered.sortedByDescending { it.price }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Trending products - first 10 from Room
    val trendingProducts: StateFlow<List<Product>> = repository.allProducts.map { list ->
        list.shuffled().take(10)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun getVariationsByProductId(productId: String): Flow<List<Variation>> {
        return repository.getVariationsByProductId(productId)
    }

    fun onCategorySelected(category: String?) {
        _filterState.value = _filterState.value.copy(
            selectedCategory = category,
            isFilterActive = category != null ||
                _filterState.value.searchQuery.isNotEmpty() ||
                _filterState.value.selectedMaterial != null ||
                _filterState.value.minPrice > 0.0 ||
                _filterState.value.maxPrice < Double.MAX_VALUE
        )
    }

    fun onMaterialSelected(material: String?) {
        _filterState.value = _filterState.value.copy(
            selectedMaterial = material,
            isFilterActive = material != null ||
                _filterState.value.selectedCategory != null ||
                _filterState.value.searchQuery.isNotEmpty() ||
                _filterState.value.selectedOccasion != null ||
                _filterState.value.minSustainability > 0 ||
                _filterState.value.minPrice > 0.0 ||
                _filterState.value.maxPrice < Double.MAX_VALUE
        )
    }

    fun onOccasionSelected(occasion: String?) {
        _filterState.value = _filterState.value.copy(
            selectedOccasion = occasion,
            isFilterActive = occasion != null ||
                _filterState.value.selectedCategory != null ||
                _filterState.value.searchQuery.isNotEmpty() ||
                _filterState.value.selectedMaterial != null ||
                _filterState.value.minSustainability > 0 ||
                _filterState.value.minPrice > 0.0 ||
                _filterState.value.maxPrice < Double.MAX_VALUE
        )
    }

    fun onSustainabilityChanged(rating: Int) {
        _filterState.value = _filterState.value.copy(
            minSustainability = rating,
            isFilterActive = true
        )
    }

    fun onPriceRangeChanged(min: Double, max: Double) {
        _filterState.value = _filterState.value.copy(
            minPrice = min,
            maxPrice = max,
            isFilterActive = true
        )
    }

    fun onSortOrderChanged(order: SortOrder) {
        _filterState.value = _filterState.value.copy(sortOrder = order)
    }

    fun onSearchQueryChange(newQuery: String) {
        _filterState.value = _filterState.value.copy(
            searchQuery = newQuery,
            isFilterActive = newQuery.isNotEmpty() ||
                _filterState.value.selectedCategory != null ||
                _filterState.value.selectedMaterial != null ||
                _filterState.value.minPrice > 0.0 ||
                _filterState.value.maxPrice < Double.MAX_VALUE
        )

        // Trigger debounced online search
        if (newQuery.length >= 3) {
            triggerOnlineSearch(newQuery)
        }
    }

    private var searchJob: Job? = null
    private fun triggerOnlineSearch(query: String) {
        searchJob?.cancel()
        searchJob = viewModelScope.launch {
            delay(800) // Debounce for 800ms
            _isSearchingOnline.value = true
            val didScrape = repository.searchOnline(query)
            // Show the indicator briefly even if cached, so user knows system is working
            if (didScrape) {
                delay(1500) // Let the indicator show for a moment
            }
            _isSearchingOnline.value = false
        }
    }

    fun clearFilters() {
        _filterState.value = FilterState()
    }

    private fun updateAvailableFilters(products: List<Product>) {
        val dbCategories = products.map { it.category }
            .distinct()
            .filter { it.isNotBlank() }
        // Merge default categories with database ones, keeping defaults first
        val mergedCategories = (DEFAULT_CATEGORIES + dbCategories).distinct()
        _availableCategories.value = mergedCategories

        _availableMaterials.value = products.map { it.material }
            .distinct()
            .filter { it.isNotBlank() }

        _availableOccasions.value = products.map { it.occasion }
            .distinct()
            .filter { it.isNotBlank() }
    }

    fun refreshProducts() {
        viewModelScope.launch {
            _isRefreshing.value = true
            _errorMessage.value = null
            try {
                repository.syncProducts()
            } catch (e: Exception) {
                _errorMessage.value = "Sync failed: ${e.localizedMessage}"
            } finally {
                _isRefreshing.value = false
            }
        }
    }

    fun clearError() {
        _errorMessage.value = null
    }

    suspend fun getProductById(productId: String): Product? {
        return repository.getProductById(productId)
    }
}
