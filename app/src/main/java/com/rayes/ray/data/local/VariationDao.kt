package com.rayes.ray.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.rayes.ray.models.Variation
import kotlinx.coroutines.flow.Flow

@Dao
interface VariationDao {
    @Query("SELECT * FROM variations WHERE productId = :productId")
    fun getVariationsByProductId(productId: String): Flow<List<Variation>>

    @Query("SELECT * FROM variations WHERE productId = :productId")
    suspend fun getVariationsByProductIdOnce(productId: String): List<Variation>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVariations(variations: List<Variation>)

    @Query("DELETE FROM variations")
    suspend fun deleteAllVariations()
}
