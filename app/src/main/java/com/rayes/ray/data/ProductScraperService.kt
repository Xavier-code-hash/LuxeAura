package com.rayes.ray.data

import com.rayes.ray.data.api.ApiClient
import com.rayes.ray.models.Product
import com.rayes.ray.utils.ProductUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.Request
import org.jsoup.Jsoup
import java.net.URLEncoder

/**
 * Optimized Fashion Scraper Service.
 * Implements smarter delay logic and randomized navigation to avoid bot detection.
 */
object ProductScraperService {

    private const val AMAZON_SEARCH_URL = "https://www.amazon.com/s?k="
    private const val MARKETPLACE_SEARCH_URL = "https://www.google.com/search?tbm=shop&q="
    
    private val USER_AGENTS = listOf(
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Mobile/15E148 Safari/604.1"
    )

    /**
     * Scrapes products. Now sequential with randomized delays to look human.
     */
    suspend fun scrapeProducts(query: String): List<Product> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Product>()
        
        // Simplified query to avoid over-filtering at the search engine level
        val productCentricQuery = "$query still life"
        
        android.util.Log.d("Scraper", "Searching for: $productCentricQuery")
        
        // Amazon search (Primary)
        val amz = scrapeAmazon(productCentricQuery)
        android.util.Log.d("Scraper", "Amazon found ${amz.size} items")
        results.addAll(amz)
        
        // Human-like pause before second engine
        if (results.size < 5) {
            delay((500..1500).random().toLong())
            val mkt = scrapeGlobalMarketplace(productCentricQuery)
            android.util.Log.d("Scraper", "Marketplace found ${mkt.size} items")
            results.addAll(mkt)
        }
        
        val distinctResults = results.filter { !it.name.lowercase().contains("model") }
            .distinctBy { it.name }
            .shuffled()
            
        android.util.Log.d("Scraper", "Total unique items after filtering: ${distinctResults.size}")
        return@withContext distinctResults
    }

    private suspend fun scrapeAmazon(query: String): List<Product> {
        val results = mutableListOf<Product>()
        try {
            // Enhanced query for strictly female products
            val focusedQuery = when {
                query.lowercase().contains("women") -> query
                query.lowercase().contains("jewelry") -> "women's jewelry $query"
                else -> "women's $query fashion"
            }
            val url = "$AMAZON_SEARCH_URL${URLEncoder.encode(focusedQuery, "UTF-8")}"
            
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENTS.random())
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Referer", "https://www.google.com/")
                .build()

            val response = ApiClient.scrapingClient.newCall(request).execute()
            val html = response.body?.string() ?: ""
            if (html.contains("robot-check") || html.contains("captcha")) {
                android.util.Log.e("Scraper", "Amazon blocked with Captcha")
                return emptyList()
            }

            val doc = Jsoup.parse(html)
            val items = doc.select("div[data-component-type='s-search-result'], .s-result-item[data-asin]")
            
            for (item in items) {
                try {
                    val asin = item.attr("data-asin")
                    if (asin.isEmpty()) continue

                    val name = item.select("h2 a span, .a-size-base-plus").firstOrNull()?.text()?.trim() ?: ""
                    if (name.isBlank() || ProductUtils.isLikelyMale(name)) continue

                    val priceWhole = item.select(".a-price-whole").firstOrNull()?.text()?.replace(".", "")?.replace(",", "")
                    var usdPrice = priceWhole?.toDoubleOrNull() ?: 0.0
                    if (usdPrice == 0.0) {
                        usdPrice = item.select(".a-offscreen").firstOrNull()?.text()?.replace("$", "")?.replace(",", "")?.toDoubleOrNull() ?: 0.0
                    }
                    val category = ProductUtils.detectCategory(name)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)

                    val imageUrl = item.select("img.s-image").attr("src")
                    if (imageUrl.isBlank()) continue

                    results.add(
                        Product(
                            id = "amz_$asin",
                            name = name,
                            category = ProductUtils.detectCategory(name),
                            price = finalPrice,
                            material = "Imported",
                            description = "Amazon Fashion: $name",
                            mainImageUrl = imageUrl,
                            rating = (4.0 + Math.random()),
                            reviewCount = (50..1200).random(),
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                } catch (e: Exception) {}
            }
        } catch (e: Exception) {}
        return results
    }

    private suspend fun scrapeGlobalMarketplace(query: String): List<Product> {
        val results = mutableListOf<Product>()
        try {
            val focusedQuery = "women's boutique fashion $query"
            val url = "$MARKETPLACE_SEARCH_URL${URLEncoder.encode(focusedQuery, "UTF-8")}"
            
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENTS.random())
                .header("Referer", "https://www.bing.com/")
                .build()

            val response = ApiClient.scrapingClient.newCall(request).execute()
            val doc = Jsoup.parse(response.body?.string() ?: "")
            
            val items = doc.select(".sh-dgr__content, .sh-dlr__content")
            for (item in items) {
                try {
                    val name = item.select("h3, h2").text().trim()
                    if (name.isBlank() || ProductUtils.isLikelyMale(name)) continue

                    val priceStr = item.select(".a8Pemb, .OFFNJ").text().replace("$", "").replace(",", "").trim()
                    val usdPrice = priceStr.split(" ").firstOrNull()?.toDoubleOrNull() ?: 0.0
                    val category = ProductUtils.detectCategory(name)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)

                    val imageUrl = item.select("img").attr("src").ifBlank { item.select("img").attr("data-src") }

                    results.add(
                        Product(
                            id = "mkt_${name.hashCode()}",
                            name = name,
                            category = ProductUtils.detectCategory(name),
                            price = finalPrice,
                            material = "Designer",
                            description = "Boutique Selection: $name",
                            mainImageUrl = imageUrl,
                            rating = (4.5 + Math.random() * 0.5),
                            reviewCount = (10..400).random(),
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                } catch (e: Exception) {}
            }
        } catch (e: Exception) {}
        return results
    }
}
