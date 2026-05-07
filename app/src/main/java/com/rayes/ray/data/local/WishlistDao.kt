package com.rayes.ray.data.local

import androidx.room.*
import com.rayes.ray.models.WishlistItem
import kotlinx.coroutines.flow.Flow

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist ORDER BY addedAt DESC")
    fun getAllWishlistItems(): Flow<List<WishlistItem>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addToWishlist(item: WishlistItem)

    @Delete
    suspend fun removeFromWishlist(item: WishlistItem)

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist WHERE id = :productId LIMIT 1)")
    fun isWishlisted(productId: String): Flow<Boolean>
}
