# Commercial-Grade Search & Data Retrieval Overhaul for Ray (Women's Fashion)

## Background

The current app relies on **unreliable web scraping** (Jsoup parsing Amazon/Google Shopping) for all product data and uses basic `LIKE` SQL queries for local search. For a commercial women's fashion app, this is unacceptable.

**Architecture Decisions (per user feedback):**
- **Pluggable API layer** — Interface that can swap between ASOS2 RapidAPI (primary), Amazon PA-API 5.0 (fallback), and future providers
- **Firebase Realtime Database** — Keep as cloud data store for product catalog & analytics
- **Data pipeline** — Products fetched via API → stored locally in Room + synced to Firebase RTDB → app reads from Room (offline-first) with periodic background refresh via WorkManager
- **Product Analytics** — Firebase Analytics + Firebase RTDB for event tracking
- **Amazon Product Advertising API 5.0** as legitimate fallback (not scraping)

## Proposed Changes

### [1] Dependencies & Build Config

#### [gradle/libs.versions.toml](file:///C:/Users/Rayes/Desktop/Ray/gradle/libs.versions.toml)

Add version entries:
```toml
[versions]
firebase-analytics = "22.5.0"
firebase-database-ktx = "21.0.0"
work-runtime = "2.10.0"

[libraries]
firebase-analytics-ktx = { group = "com.google.firebase", name = "firebase-analytics-ktx", version.ref = "firebase-analytics" }
firebase-database-ktx = { group = "com.google.firebase", name = "firebase-database-ktx", version.ref = "firebase-database-ktx" }
work-runtime-ktx = { group = "androidx.work", name = "work-runtime-ktx", version.ref = "work-runtime" }
```

#### [app/build.gradle.kts](file:///C:/Users/Rayes/Desktop/Ray/app/build.gradle.kts)

```diff
+ implementation(libs.firebase.analytics.ktx)
+ implementation(libs.firebase.database.ktx)
+ implementation(libs.work.runtime.ktx)
- // Remove Jsoup dependency (no more scraping)
```

Add `AMAZON_PA_API_KEY`, `AMAZON_PA_API_SECRET`, `AMAZON_PA_ASSOCIATE_TAG` to BuildConfig fields.

---

### [2] Models Layer

#### [models/Product.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/models/Product.kt)

```diff
@Entity(tableName = "products")
data class Product(
    @PrimaryKey
    var id: String = "",
    var name: String = "",
    var category: String = "",
    var price: Double = 0.0,
    var material: String = "",
    var description: String = "",
    var mainImageUrl: String = "",
    var rating: Double = 0.0,
    var reviewCount: Int = 0,
-    var lastUpdated: Long = 0L
+    var brand: String = "",
+    var color: String = "",
+    var size: String = "",
+    var inStock: Boolean = true,
+    var source: String = "",        // "seed", "asos", "amazon", etc.
+    var lastUpdated: Long = 0L
)
```

#### [models/SearchSuggestion.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/models/SearchSuggestion.kt)

**[NEW]** Room entity for smart search suggestions:
```kotlin
@Entity(tableName = "search_suggestions")
data class SearchSuggestion(
    @PrimaryKey val query: String,
    val frequency: Int = 1,
    val lastSearched: Long = System.currentTimeMillis(),
    val source: String = "local"  // "local" | "trending" | "api"
)
```

---

### [3] Pluggable API Layer (Core Change)

#### [data/api/FashionProductDataSource.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/FashionProductDataSource.kt)

**[NEW]** Pluggable interface that all product data sources must implement:
```kotlin
interface FashionProductDataSource {
    /** Human-readable name for logging */
    val sourceName: String

    /** Search products by query text */
    suspend fun searchProducts(query: String, page: Int, pageSize: Int): Result<List<Product>>

    /** Get trending/female-focused products for homepage */
    suspend fun fetchFeaturedProducts(): Result<List<Product>>

    /** Get product details by ID */
    suspend fun getProductDetail(productId: String): Result<Product?>

    /** Get categories available in this source */
    suspend fun getCategories(): Result<List<String>>
}
```

#### [data/api/AsosFashionDataSource.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/AsosFashionDataSource.kt)

**[NEW]** **Primary data source** — ASOS2 RapidAPI (already configured):
- Uses Retrofit with the existing `RAPID_API_KEY`
- Targets women's fashion (`gender=female`)
- Currency: KES via conversion or USD display
- Categories: clothing, jewelry, bags, shoes, accessories

#### [data/api/AmazonFashionDataSource.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/AmazonFashionDataSource.kt)

**[NEW]** **Fallback data source** — Amazon Product Advertising API 5.0:
- Uses Amazon's official PA-API (not scraping!)
- Searches `SearchIndex=FashionWomen`
- Requires: `AMAZON_PA_API_KEY`, `AMAZON_PA_API_SECRET`, `AMAZON_PA_ASSOCIATE_TAG`
- Falls back automatically if ASOS API fails

#### [data/api/FashionDataSourceProvider.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/FashionDataSourceProvider.kt)

**[NEW]** Provider that manages the chain of sources:
```kotlin
object FashionDataSourceProvider {
    private val sources: List<FashionProductDataSource> = listOf(
        AsosFashionDataSource(),
        AmazonFashionDataSource()
    )

    suspend fun searchProducts(query: String, page: Int, pageSize: Int): List<Product> {
        for (source in sources) {
            val result = source.searchProducts(query, page, pageSize)
            if (result.isSuccess && result.getOrNull()!!.isNotEmpty()) {
                return result.getOrNull()!!.map { it.copy(source = source.sourceName) }
            }
        }
        return emptyList()
    }
}
```

#### [data/api/FashionApiModels.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/FashionApiModels.kt)

**[NEW]** Data transfer objects for the ASOS and Amazon API responses.

---

### [4] Database Layer — FTS5 + Suggestion Tracking

#### [data/local/AppDatabase.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/local/AppDatabase.kt)

**Changes:**
1. Add `SearchSuggestion` entity
2. Add FTS5 virtual table entity for products
3. Implement **manual migration** v12 → v13 (replace `fallbackToDestructiveMigration()`)
4. Add DAO accessor for `productFtsDao()` and `searchSuggestionDao()`

#### [data/local/ProductDao.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/local/ProductDao.kt)

**Replace all `LIKE` queries** with FTS5:
```diff
- @Query("SELECT * FROM products WHERE name LIKE '%' || :query || '%' OR category LIKE '%' || :query || '%' ...")
+ @Query("SELECT p.* FROM products p JOIN products_fts fts ON p.rowid = fts.rowid WHERE products_fts MATCH :query ORDER BY rank")
+ fun searchProductsFts(query: String): Flow<List<Product>>
```

Add:
```kotlin
@Query("INSERT INTO products_fts(products_fts) VALUES ('rebuild')")
suspend fun rebuildFtsIndex()
```

#### [data/local/ProductFtsEntity.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/local/ProductFtsEntity.kt)

**[NEW]** FTS5 virtual table entity:
```kotlin
@Fts4(contentEntity = Product::class)
@Entity(tableName = "products_fts")
data class ProductFts(
    val name: String,
    val category: String,
    val description: String,
    val material: String,
    val brand: String,
    val color: String
)
```

#### [data/local/SearchSuggestionDao.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/local/SearchSuggestionDao.kt)

**[NEW]** DAO with frequency-tracking operations.

---

### [5] Repository Layer — The Brain

#### [data/repository/ProductRepository.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/repository/ProductRepository.kt)

**Major rewrite — now an offline-first hybrid:**
1. **Reads**: Always from Room (FTS5 queries) — instant, offline-capable
2. **Writes**: Fetch from `FashionDataSourceProvider` → store in Room → sync to Firebase RTDB
3. **Sync**: WorkManager triggers periodic sync + rebuilds FTS index
4. **Fallback**: If all APIs fail, existing Room data + seed data serve as fallback
5. Remove all `ProductScraperService` usage

#### [data/repository/SearchRepository.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/repository/SearchRepository.kt)

**Enhance:**
1. Frequency tracking — each search increments frequency counter
2. Trending suggestions from Firebase RTDB
3. API-powered autocomplete suggestions
4. Prune old suggestions (keep top 50)

#### [data/repository/FashionAnalyticsRepository.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/repository/FashionAnalyticsRepository.kt)

**[NEW]** Tracks user behavior events:
```kotlin
class FashionAnalyticsRepository {
    // Search events
    fun trackSearch(query: String, resultCount: Int, source: String)
    fun trackFilterApplied(filters: Map<String, String>, resultCount: Int)
    fun trackProductView(productId: String, productName: String, source: String)

    // Shopping events
    fun trackAddToCart(productId: String, productName: String, price: Double)
    fun trackPurchase(items: List<CartItem>, total: Double, paymentMethod: String)

    // Uploads periodically to Firebase RTDB node "analytics/searches"
}
```

---

### [6] ViewModel Layer

#### [data/SearchViewModel.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/SearchViewModel.kt)

**Rewrite:**
1. FTS5 search instead of `searchProductsSync`
2. Autocomplete suggestions as StateFlow
3. Analytics tracking on every search
4. Shorter debounce (300ms) with smarter cancellation
5. Paginated search results (load 20, load more)

#### [data/ProductViewModel.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/ProductViewModel.kt)

**Enhance:**
1. Add new filter dimensions (brand, color, size, inStock)
2. Paginated product loading
3. FTS5-powered filter/search combo
4. Track product views in analytics

#### [data/SearchSuggestionsViewModel.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/SearchSuggestionsViewModel.kt)

**[NEW]** Dedicated ViewModel for autocomplete suggestions:
- Combines local frequent searches + trending from Firebase RTDB
- Debounced suggestion fetching from API when available

---

### [7] Background Worker

#### [data/worker/ProductSyncWorker.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/worker/ProductSyncWorker.kt)

**[NEW]** WorkManager PeriodicWorkRequest (min interval 6h):
1. Check network availability
2. Fetch fresh products from `FashionDataSourceProvider`
3. Store in Room + sync to Firebase RTDB
4. Rebuild FTS5 index
5. Upload buffered analytics events to Firebase RTDB

Constraint: `NetworkType.CONNECTED`

#### [data/worker/SyncScheduler.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/worker/SyncScheduler.kt)

**[NEW]** Helper to schedule the sync:
```kotlin
object SyncScheduler {
    fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<ProductSyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build())
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork("product_sync", ExistingPeriodicWorkPolicy.KEEP, request)
    }
}
```

---

### [8] UI Layer

#### [ui/theme/screens/search/SearchScreen.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/ui/theme/screens/search/SearchScreen.kt)

**Rewrite:**
1. **Autocomplete dropdown** with recent + trending + API suggestions
2. **Filter chips row** — category, price, brand, color, material
3. **Search result grid** with load-more pagination
4. **Pull-to-refresh** on results
5. **Empty state** with trending categories grid
6. **Error state** with retry button

#### [ui/theme/screens/search/components/SearchSuggestionsDropdown.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/ui/theme/screens/search/components/SearchSuggestionsDropdown.kt)

**[NEW]** Dropdown composable showing:
- Recent searches (with frequency bar indicator)
- Trending searches section (from Firebase RTDB)
- API-powered product suggestions

#### [ui/theme/components/FilterBottomSheet.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/ui/theme/components/FilterBottomSheet.kt)

**[NEW]** Modal bottom sheet with:
- Category chips (scrollable row)
- Price range slider (dual thumb)
- Brand autocomplete text field
- Color selector (named colors: Red, Blue, Gold, Silver, Nude, Black, White)
- Size selector (XS, S, M, L, XL, XXL, 3XL)
- Sort order (Relevance, Price Low-High, Price High-Low, Newest, Rating)
- Active filters count badge on search bar
- Apply / Clear buttons

---

### [9] Cleanup: Delete Unused Files

#### [DELETE] [data/ProductScraperService.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/ProductScraperService.kt)

Full removal — replaced by `FashionDataSourceProvider` + pluggable sources.

#### [data/ProductApiService.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/ProductApiService.kt)

Removed — its `searchProductsOnline()` / `fetchFemaleProducts()` are now handled by the pluggable sources.

#### [data/api/ApiClient.kt](file:///C:/Users/Rayes/Desktop/Ray/app/src/main/java/com/rayes/ray/data/api/ApiClient.kt)

Removed `scrapingClient` (no longer needed). Keep `mpesaRetrofit`.

---

### [10] Firebase RTDB Data Structure

The product catalog in Firebase Realtime Database will be restructured:

```json
{
  "products": {
    "product_id_1": {
      "name": "Gold Hoop Earrings",
      "category": "Jewelry",
      "price": 1500.0,
      "brand": "",
      "color": "Gold",
      "inStock": true,
      "source": "seed",
      "lastUpdated": 1234567890
    }
  },
  "analytics": {
    "searches": {
      "2026-05-05": {
        "trending": {
          "query_1": { "count": 42, "lastSearched": 1234567890 },
          "query_2": { "count": 28, "lastSearched": 1234567890 }
        }
      }
    },
    "product_views": {
      "2026-05-05": {
        "product_id_1": 156,
        "product_id_2": 89
      }
    }
  },
  "sync_metadata": {
    "lastFullSync": 1234567890,
    "productCount": 50
  }
}
```

---

## Verification Plan

### Build & Compilation
```bash
cd C:/Users/Rayes/Desktop/Ray
./gradlew assembleDebug --stacktrace
```

### Database Migration
- Install previous version of app → upgrade → verify no crash
- Verify `SearchSuggestion` table exists and FTS5 index is populated
- Verify FTS5 `MATCH` queries return ranked results for partial/fuzzy matches

### Search Functionality Verification
1. Type "go" → autocomplete shows "Gold Hoop Earrings", "Gold Chain Anklet"
2. Type "dress" → FTS5 returns "Floral Midi Sundress", "Blazer Dress", "Silk Wrap Blouse"
3. Type "dreess" (typo) → FTS5 fuzzy match still finds results
4. Apply category filter "Shoes" → only shoes shown
5. Apply price filter KES 2000-4000 → products in range
6. Sort by Price Low-High → verify order
7. Clear all filters → full results restored
8. Airplane mode → search works with cached Room data
9. Pull-to-refresh → triggers background sync

### API Pluggability
1. Normal operation → ASOS API serves results
2. Disconnect ASOS API → Amazon PA-API auto-fallback
3. Both fail → seed data served gracefully

### Analytics Verification
1. Perform search → verify Firebase Analytics event logged
2. View product → verify view tracked in Firebase RTDB
3. Apply filter → verify filter event tracked

### Existing Tests
```bash
./gradlew app:testDebugUnitTest   # No regressions
./gradlew app:connectedDebugAndroidTest
```

### New Unit Tests (`app/src/test/java/com/rayes/ray/data/`)
- **FashionDataSourceProviderTest.kt** — Tests source chain, fallback behavior
- **ProductRepositoryFtsTest.kt** — Tests FTS5 query building, result ranking
- **FashionAnalyticsRepositoryTest.kt** — Tests event tracking, batching

### Manual UI Testing
- Navigate through search → autocomplete → filter → pagination flow
- Kill app, reopen → verify FTS index persists
- Toggle airplane mode → verify offline functionality
- Verify filter bottom sheet renders correctly on different screen sizes
