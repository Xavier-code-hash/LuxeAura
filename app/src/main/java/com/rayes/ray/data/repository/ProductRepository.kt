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

    private suspend fun processAndSave(onlineResults: List<Product>) = withContext(Dispatchers.IO) {
        android.util.Log.d("ProductRepo", "Processing ${onlineResults.size} raw results with Cloudinary migration")
        
        val processed = onlineResults.map { raw ->
            async {
                val finalImageUrl = com.rayes.ray.utils.CloudinaryHelper.uploadFromUrl(raw.mainImageUrl) ?: raw.mainImageUrl
                raw.copy(
                    price = com.rayes.ray.utils.ProductUtils.normalizePrice(raw.price),
                    normalizedMaterial = normalizeMaterial(raw.material, raw.name),
                    qualityScore = calculateQualityScore(raw),
                    lastUpdated = System.currentTimeMillis(),
                    mainImageUrl = finalImageUrl
                )
            }
        }.awaitAll()
        
        val qualified = processed.filter { it.qualityScore >= 30 && it.price > 0 }
        android.util.Log.d("ProductRepo", "Saving ${qualified.size} qualified products to DB")
        
        if (qualified.isNotEmpty()) {
            productDao.insertProducts(qualified)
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
            fixMisCategorizedProducts()
            fixRealisticPrices()
            fixImages()
        }
    }

    private suspend fun fixImages() = withContext(Dispatchers.IO) {
        val all = productDao.getAllProductsSync()
        all.forEach { product ->
            if (!product.mainImageUrl.contains("cloudinary.com") && product.mainImageUrl.startsWith("http")) {
                val newUrl = com.rayes.ray.utils.CloudinaryHelper.uploadFromUrl(product.mainImageUrl)
                if (newUrl != null && newUrl != product.mainImageUrl) {
                    productDao.updateImageUrl(product.id, newUrl)
                    android.util.Log.d("ProductRepo", "Migrated image for ${product.name} to Cloudinary")
                }
            }
        }
    }

    private suspend fun fixRealisticPrices() = withContext(Dispatchers.IO) {
        val all = productDao.getAllProductsSync()
        all.forEach { product ->
            if (product.price % 1000 == 990.0 || product.price == 84990.0) {
                val basePrice = product.price / 1.3 
                val newPrice = com.rayes.ray.utils.ProductUtils.normalizePrice(basePrice)
                productDao.updatePrice(product.id, newPrice)
            }
        }
    }

    private suspend fun fixMisCategorizedProducts() = withContext(Dispatchers.IO) {
        val all = productDao.getAllProductsSync()
        all.forEach { product ->
            val correctCategory = com.rayes.ray.utils.ProductUtils.detectCategory(product.name)
            if (correctCategory != product.category) {
                productDao.updateCategory(product.id, correctCategory)
                android.util.Log.d("ProductRepo", "Fixed category for ${product.name}: ${product.category} -> $correctCategory")
            }
        }
    }

    suspend fun searchOnline(query: String): Boolean = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext false

        val localResults = productDao.searchProductsList(query)
        val areResultsFresh = localResults.all { it.lastUpdated > 0L &&
            (System.currentTimeMillis() - it.lastUpdated) < STALE_THRESHOLD_MS }

        if (localResults.size >= 15 && areResultsFresh) {
            return@withContext true
        }

        try {
            val onlineResults = ProductApiService.searchProductsOnline(query)
            if (onlineResults.isNotEmpty()) {
                processAndSave(onlineResults)
                true
            } else {
                false
            }
        } catch (e: Exception) {
            android.util.Log.e("ProductRepo", "Search online failed: ${e.localizedMessage}")
            false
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

    private suspend fun seedCuratedCatalog() = withContext(Dispatchers.IO) {
        val cachedCount = productDao.getProductCount()
        if (cachedCount > 0) return@withContext

        val seedProducts = SeedData.getProducts(context)
        if (seedProducts.isNotEmpty()) {
            android.util.Log.d("ProductRepo", "Seeding initial catalog to Cloudinary...")
            val migratedSeeds = seedProducts.map { product ->
                async {
                    val cloudinaryUrl = com.rayes.ray.utils.CloudinaryHelper.uploadFromUrl(product.mainImageUrl)
                    product.copy(mainImageUrl = cloudinaryUrl ?: product.mainImageUrl)
                }
            }.awaitAll()
            
            productDao.insertProducts(migratedSeeds)
            android.util.Log.d("ProductRepo", "Initial seeding complete.")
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
        return productDao.searchProducts(query)
    }

    suspend fun searchProductsSync(query: String): List<Product> = withContext(Dispatchers.IO) {
        productDao.searchProductsList(query)
    }

    suspend fun getProductById(productId: String): Product? {
        return productDao.getProductById(productId)
    }

    fun getVariationsByProductId(productId: String): Flow<List<Variation>> {
        return variationDao.getVariationsByProductId(productId)
    }
}
