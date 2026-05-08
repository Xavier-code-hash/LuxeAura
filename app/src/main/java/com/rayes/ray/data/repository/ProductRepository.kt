package com.rayes.ray.data.repository

import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rayes.ray.data.ProductApiService
import com.rayes.ray.data.SeedData
import com.rayes.ray.data.local.ProductDao
import com.rayes.ray.data.local.VariationDao
import com.rayes.ray.models.Product
import com.rayes.ray.models.Variation
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.Flow


class ProductRepository(
    private val context: android.content.Context,
    private val productDao: ProductDao,
    private val variationDao: VariationDao
) {
    private val repositoryScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val rtd = FirebaseDatabase.getInstance().reference
    private val productsRef = rtd.child("products")
    private val variationsRef = rtd.child("variations")

    
    private val STALE_THRESHOLD_MS = 6 * 60 * 60 * 1000L
    
    private val MIN_CACHED_PRODUCTS = 20

    
    val allProducts: Flow<List<Product>> = productDao.getHighQualityProducts()

    
    private suspend fun processAndSave(onlineResults: List<Product>) {
        android.util.Log.d("ProductRepo", "Processing ${onlineResults.size} raw results")
        val processed = onlineResults.map { raw ->
            raw.copy(
                price = com.rayes.ray.utils.ProductUtils.normalizePrice(raw.price),
                normalizedMaterial = normalizeMaterial(raw.material, raw.name),
                qualityScore = calculateQualityScore(raw),
                lastUpdated = System.currentTimeMillis()
            )
        }
        
        val highQuality = processed.filter { it.qualityScore >= 50 }
        android.util.Log.d("ProductRepo", "Saving ${highQuality.size} qualified products to DB")
        
        if (highQuality.isNotEmpty()) {
            productDao.insertProducts(highQuality)
        }
    }

    private fun normalizeMaterial(rawMaterial: String, name: String): String {
        val lower = (rawMaterial + " " + name).lowercase()
        return when {
            lower.contains("gold") -> "GOLD"
            lower.contains("silver") -> "SILVER"
            lower.contains("silk") -> "SILK"
            lower.contains("leather") -> "LEATHER"
            lower.contains("cotton") -> "COTTON"
            else -> "OTHER"
        }
    }

    private fun calculateQualityScore(product: Product): Int {
        var score = 100
        val lowerName = product.name.lowercase()
        
        if (product.mainImageUrl.isBlank()) return 0
        if (lowerName.contains(" wearing ") || lowerName.contains(" model ")) score -= 20
        if (product.description.length < 5) score -= 20
        
        return score.coerceAtLeast(0)
    }

    init {
        
        variationsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val variations = mutableListOf<Variation>()
                for (child in snapshot.children) {
                    child.getValue(Variation::class.java)?.let { variations.add(it) }
                }
                if (variations.isNotEmpty()) {
                    repositoryScope.launch {
                        variationDao.deleteAllVariations()
                        variationDao.insertVariations(variations)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("ProductRepo", "RTD variations sync failed: ${error.message}")
            }
        })

        
        productsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val onlineProducts = mutableListOf<Product>()
                for (child in snapshot.children) {
                    child.getValue(Product::class.java)?.let { onlineProducts.add(it) }
                }
                if (onlineProducts.isNotEmpty()) {
                    repositoryScope.launch {
                        processAndSave(onlineProducts)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {
                android.util.Log.e("ProductRepo", "RTD products sync failed: ${error.message}")
            }
        })

        repositoryScope.launch {
            seedCuratedCatalog()
        }
    }

    
    suspend fun searchOnline(query: String): Boolean = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext false

        
        val localResults = productDao.searchProductsList(query)
        val areResultsFresh = localResults.all { it.lastUpdated > 0L &&
            (System.currentTimeMillis() - it.lastUpdated) < STALE_THRESHOLD_MS }

        
        if (localResults.size >= 10 && areResultsFresh) {
            return@withContext false
        }

        
        try {
            val onlineResults = ProductApiService.searchProductsOnline(query)
            if (onlineResults.isNotEmpty()) {
                processAndSave(onlineResults)
            }
            return@withContext true
        } catch (e: Exception) {
            e.printStackTrace()
            
            return@withContext false
        }
    }

    
    suspend fun syncProducts() {
        val cachedCount = productDao.getProductCount()
        if (cachedCount < MIN_CACHED_PRODUCTS) {
            forceSyncInBackground()
        } else {
            refreshStaleProductsInBackground()
        }
    }

    
    private suspend fun seedCuratedCatalog() {
        val seedProducts = SeedData.getProducts(context)
        if (seedProducts.isNotEmpty()) {
            productDao.insertProducts(seedProducts)
        }
    }

    private suspend fun forceSyncInBackground() = withContext(Dispatchers.IO) {
        try {
            val apiProducts = ProductApiService.fetchFemaleProducts()
            if (apiProducts.isNotEmpty()) {
                processAndSave(apiProducts)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private suspend fun refreshStaleProductsInBackground() {
        val staleThreshold = System.currentTimeMillis() - STALE_THRESHOLD_MS
        val staleProducts = productDao.getStaleProducts(staleThreshold)

        if (staleProducts.isNotEmpty()) {
            try {
                val freshProducts = ProductApiService.fetchFemaleProducts()
                if (freshProducts.isNotEmpty()) {
                    processAndSave(freshProducts)
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    fun searchProducts(query: String): Flow<List<Product>> {
        return productDao.searchProductsFts(query)
    }

    suspend fun searchProductsSync(query: String): List<Product> = withContext(Dispatchers.IO) {
        val keywords = query.lowercase().split("\\s+".toRegex()).filter { it.isNotBlank() }
        if (keywords.isEmpty()) return@withContext emptyList()

        productDao.getAllProductsSync().filter { product ->
            val searchField = (product.name + " " + product.category + " " + product.description + " " + product.material).lowercase()
            keywords.all { searchField.contains(it) }
        }
    }

    suspend fun getProductById(productId: String): Product? {
        return productDao.getProductById(productId)
    }

    fun getVariationsByProductId(productId: String): Flow<List<Variation>> {
        return variationDao.getVariationsByProductId(productId)
    }
}
