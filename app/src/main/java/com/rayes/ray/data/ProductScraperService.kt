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


object ProductScraperService {

    private const val AMAZON_SEARCH_URL = "https://www.amazon.com/s?k="
    private const val MARKETPLACE_SEARCH_URL = "https://www.google.com/search?tbm=shop&q="
    
    private val USER_AGENTS = listOf(
        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/121.0.0.0 Safari/537.36",
        "Mozilla/5.0 (Macintosh; Intel Mac OS X 10_15_7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Safari/537.36",
        "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/119.0.0.0 Safari/537.36",
        "Mozilla/5.0 (iPhone; CPU iPhone OS 17_2 like Mac OS X) AppleWebKit/605.1.15 (KHTML, like Gecko) Version/17.2 Mobile/15E148 Safari/604.1"
    )

    suspend fun scrapeProducts(query: String): List<Product> = withContext(Dispatchers.IO) {
        val results = mutableListOf<Product>()
        
        val cleanQuery = query.replace("still life", "").trim()
        
        android.util.Log.d("Scraper", "Searching for: $cleanQuery")
        
        val amz = scrapeAmazon(cleanQuery)
        results.addAll(amz)
        
        if (results.size < 10) {
            val mkt = scrapeGlobalMarketplace(cleanQuery)
            results.addAll(mkt)
        }
        
        val distinctResults = results
            .filter { it.price > 0 } 
            .distinctBy { it.name.lowercase() }
            .shuffled()
            
        android.util.Log.d("Scraper", "Successfully scraped ${distinctResults.size} unique items for: $cleanQuery")
        return@withContext distinctResults
    }

    private suspend fun scrapeAmazon(query: String): List<Product> {
        val results = mutableListOf<Product>()
        try {
            val focusedQuery = when {
                query.lowercase().contains("women") -> query
                query.lowercase().contains("jewelry") -> "women's jewelry $query"
                query.lowercase().contains("perfume") || query.lowercase().contains("fragrance") -> "women's $query"
                else -> "women's $query fashion"
            }
            
            val url = "$AMAZON_SEARCH_URL${URLEncoder.encode(focusedQuery, "UTF-8")}"
            
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENTS.random())
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Referer", "https://www.amazon.com/")
                .build()

            val response = ApiClient.scrapingClient.newCall(request).execute()
            val html = response.body?.string() ?: ""
            
            if (html.contains("robot-check") || html.contains("captcha")) {
                android.util.Log.e("Scraper", "Amazon blocked search for: $query")
                return emptyList()
            }

            val doc = Jsoup.parse(html)
            val items = doc.select("div[data-component-type='s-search-result'], .s-result-item[data-asin]")
            
            for (item in items) {
                try {
                    val asin = item.attr("data-asin")
                    if (asin.isEmpty()) continue

                    val name = item.select("h2 a span, .a-size-base-plus, .a-size-medium").firstOrNull()?.text()?.trim() ?: ""
                    if (name.isBlank() || ProductUtils.isLikelyMale(name)) continue

                    var usdPrice = 0.0
                    
                    val priceElement = item.select(".a-price").firstOrNull()
                    if (priceElement != null) {
                        val whole = priceElement.select(".a-price-whole").text().replace(".", "").replace(",", "").trim()
                        val fraction = priceElement.select(".a-price-fraction").text().trim()
                        usdPrice = (whole + "." + fraction).toDoubleOrNull() ?: 0.0
                    }
                    
                    if (usdPrice == 0.0) {
                        usdPrice = item.select(".a-offscreen").firstOrNull()?.text()?.replace("$", "")?.replace(",", "")?.toDoubleOrNull() ?: 0.0
                    }
                    
                    if (usdPrice == 0.0) continue

                    val category = ProductUtils.detectCategory(name)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)

                    val imageUrl = item.select("img.s-image").attr("src")
                    if (imageUrl.isBlank()) continue

                    results.add(
                        Product(
                            id = "amz_$asin",
                            name = name,
                            category = category,
                            price = finalPrice,
                            material = "Imported",
                            description = "Collection: $query. $name", 
                            mainImageUrl = imageUrl,
                            rating = (4.0 + Math.random()),
                            reviewCount = (50..1200).random(),
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                } catch (e: Exception) { }
            }
        } catch (e: Exception) {
            android.util.Log.e("Scraper", "Amazon Scrape Error: ${e.localizedMessage}")
        }
        return results
    }

    private suspend fun scrapeGlobalMarketplace(query: String): List<Product> {
        val results = mutableListOf<Product>()
        try {
            val focusedQuery = if (query.lowercase().contains("perfume")) "luxury $query for women" else "women's boutique luxury $query"
            val url = "$MARKETPLACE_SEARCH_URL${URLEncoder.encode(focusedQuery, "UTF-8")}"
            
            val request = Request.Builder()
                .url(url)
                .header("User-Agent", USER_AGENTS.random())
                .build()

            val response = ApiClient.scrapingClient.newCall(request).execute()
            val doc = Jsoup.parse(response.body?.string() ?: "")
            
            val items = doc.select(".sh-dgr__content, .sh-dlr__content, .Ar_Z0c, .i0X6df")
            for (item in items) {
                try {
                    val name = item.select("h3, h2, .translate-content, .tAxDx").text().trim()
                    if (name.isBlank() || ProductUtils.isLikelyMale(name)) continue

                    val priceStr = item.select(".a8Pemb, .OFFNJ, .a96Mpf").text().replace("$", "").replace(",", "").trim()
                    val usdPrice = priceStr.split(" ").firstOrNull()?.toDoubleOrNull() ?: 0.0
                    
                    if (usdPrice == 0.0) continue

                    val category = ProductUtils.detectCategory(name)
                    val finalPrice = ProductUtils.calculateKenyanPrice(usdPrice, category)

                    val imageUrl = item.select("img").attr("src").ifBlank { item.select("img").attr("data-src") }
                    if (imageUrl.isBlank()) continue

                    results.add(
                        Product(
                            id = "mkt_${name.hashCode()}",
                            name = name,
                            category = category,
                            price = finalPrice,
                            material = "Designer",
                            description = "Curated luxury selection for $query.",
                            mainImageUrl = imageUrl,
                            rating = (4.5 + Math.random() * 0.5),
                            reviewCount = (10..400).random(),
                            lastUpdated = System.currentTimeMillis()
                        )
                    )
                } catch (e: Exception) { }
            }
        } catch (e: Exception) { }
        return results
    }
}
