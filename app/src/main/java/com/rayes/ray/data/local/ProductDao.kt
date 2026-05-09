package com.rayes.ray.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rayes.ray.models.Product
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products")
    fun getAllProducts(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE id = :productId")
    suspend fun getProductById(productId: String): Product?

    @Query("SELECT * FROM products")
    fun getAllProductsSync(): List<Product>

    @Query("""
        SELECT * FROM products 
        WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(category) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(description) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(material) LIKE '%' || LOWER(:query) || '%'
    """)
    fun searchProducts(query: String): Flow<List<Product>>

    @Query("""
        SELECT * FROM products 
        WHERE LOWER(name) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(category) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(description) LIKE '%' || LOWER(:query) || '%' 
        OR LOWER(material) LIKE '%' || LOWER(:query) || '%'
    """)
    fun searchProductsList(query: String): List<Product>

    @Query("SELECT * FROM products WHERE category = :category ORDER BY price ASC")
    fun getProductsByCategory(category: String): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE price BETWEEN :minPrice AND :maxPrice")
    fun getProductsByPriceRange(minPrice: Double, maxPrice: Double): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE material LIKE '%' || :material || '%'")
    fun getProductsByMaterial(material: String): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY price ASC")
    fun getProductsSortedByPriceLowToHigh(): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY price DESC")
    fun getProductsSortedByPriceHighToLow(): Flow<List<Product>>

    @Query("SELECT * FROM products WHERE category = :category AND price BETWEEN :minPrice AND :maxPrice")
    fun getFilteredProducts(category: String?, minPrice: Double, maxPrice: Double): Flow<List<Product>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<Product>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProduct(product: Product)

    @Query("DELETE FROM products")
    suspend fun deleteAllProducts()

    @Query("SELECT * FROM products WHERE lastUpdated < :threshold OR lastUpdated = 0")
    suspend fun getStaleProducts(threshold: Long): List<Product>

    @Query("SELECT COUNT(*) FROM products")
    suspend fun getProductCount(): Int

    @Query("""
        SELECT products.* FROM products 
        JOIN products_fts ON products.id = products_fts.rowid 
        WHERE products_fts MATCH :query
    """)
    fun searchProductsFts(query: String): Flow<List<Product>>

    @Query("SELECT * FROM products ORDER BY qualityScore DESC, lastUpdated DESC")
    fun getHighQualityProducts(): Flow<List<Product>>
    
    @Query("UPDATE products SET normalizedMaterial = :material WHERE id = :productId")
    suspend fun updateNormalizedMaterial(productId: String, material: String)

    @Query("UPDATE products SET category = :category WHERE id = :productId")
    suspend fun updateCategory(productId: String, category: String)

    @Query("UPDATE products SET price = :price WHERE id = :productId")
    suspend fun updatePrice(productId: String, price: Double)

    @Query("UPDATE products SET mainImageUrl = :imageUrl WHERE id = :productId")
    suspend fun updateImageUrl(productId: String, imageUrl: String)
}
