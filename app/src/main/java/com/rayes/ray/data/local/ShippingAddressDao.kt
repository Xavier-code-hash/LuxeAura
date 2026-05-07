package com.rayes.ray.data.local

import androidx.room.*
import com.rayes.ray.models.ShippingAddress
import kotlinx.coroutines.flow.Flow

@Dao
interface ShippingAddressDao {
    @Query("SELECT * FROM shipping_addresses WHERE userId = :userId")
    fun getAddressesForUser(userId: String): Flow<List<ShippingAddress>>

    @Query("SELECT * FROM shipping_addresses WHERE userId = :userId AND isDefault = 1 LIMIT 1")
    fun getDefaultAddress(userId: String): Flow<ShippingAddress?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAddress(address: ShippingAddress)

    @Update
    suspend fun updateAddress(address: ShippingAddress)

    @Delete
    suspend fun deleteAddress(address: ShippingAddress)

    @Query("UPDATE shipping_addresses SET isDefault = 0 WHERE userId = :userId")
    suspend fun clearDefaultAddresses(userId: String)

    @Transaction
    suspend fun setDefaultAddress(userId: String, addressId: Int) {
        clearDefaultAddresses(userId)
        setAddressAsDefault(addressId)
    }

    @Query("UPDATE shipping_addresses SET isDefault = 1 WHERE id = :addressId")
    suspend fun setAddressAsDefault(addressId: Int)
}
