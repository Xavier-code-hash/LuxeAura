package com.rayes.ray.data

import com.rayes.ray.models.Product
import com.rayes.ray.data.api.AmazonApiService
import com.rayes.ray.data.api.ApiClient
import com.rayes.ray.utils.ProductUtils

/**
 * Modern Fashion Discovery Service powered by Amazon API.
 * Optimized for women's fashion and jewelry.
 */
object ProductApiService {

    private val amazonApi = ApiClient.amazonRetrofit.create(AmazonApiService::class.java)

    /**
     * Search products live using Amazon API.
     */
    suspend fun searchProductsOnline(query: String): List<Product> {
        return try {
            // Enhanced query for strictly female products
            val focusedQuery = when {
                query.lowercase().contains("women") -> "$query product only still life"
                query.lowercase().contains("jewelry") -> "women's jewelry $query product only still life"
                else -> "women's $query fashion product only still life"
            }
            
            val response = amazonApi.searchProducts(focusedQuery)
            if (response.isSuccessful) {
                val apiProducts = response.body()?.result ?: emptyList()
                val mappedResults = apiProducts.mapNotNull { amz ->
                    if (ProductUtils.isLikelyMale(amz.title)) return@mapNotNull null
                    
                    val priceStr = amz.price?.replace("$", "")?.replace(",", "")?.trim()
                    val usdPrice = priceStr?.toDoubleOrNull() ?: 0.0
                    val category = ProductUtils.detectCategory(amz.title)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)
                    
                    Product(
                        id = "amz_${amz.ASIN}",
                        name = amz.title,
                        category = category,
                        price = finalPrice,
                        material = "Imported",
                        description = "Amazon Fashion: ${amz.title}",
                        mainImageUrl = amz.imageUrl ?: "",
                        rating = amz.rating?.toDoubleOrNull() ?: (4.0 + Math.random()),
                        reviewCount = amz.totalReviews?.toIntOrNull() ?: (50..1200).random(),
                        lastUpdated = System.currentTimeMillis(),
                        isVerified = false,
                        sourceUrl = amz.detailPageURL ?: ""
                    )
                }.filter { it.mainImageUrl.isNotBlank() }
                
                if (mappedResults.isNotEmpty()) {
                    android.util.Log.d("ProductApi", "Amazon API found ${mappedResults.size} items")
                    return mappedResults
                }
            }
            
            // Fallback to scraper if API returns nothing or fails
            android.util.Log.w("ProductApi", "Amazon API returned no results, falling back to scraper")
            ProductScraperService.scrapeProducts(query)
            
        } catch (e: Exception) {
            android.util.Log.e("ProductApi", "Amazon API Error: ${e.localizedMessage}")
            ProductScraperService.scrapeProducts(query)
        }
    }

    /**
     * Fetch initial products for the discovery screen.
     * Randomly picks from top feminine categories to keep the feed fresh.
     */
    suspend fun fetchFemaleProducts(): List<Product> {
        val categories = listOf(
            "designer jewelry",
            "silk dresses",
            "leather handbags",
            "luxury heels",
            "ladies accessories",
            "women's watches"
        )
        return searchProductsOnline(categories.random())
    }
}
