package com.rayes.ray.data.local

import androidx.room.*
import com.rayes.ray.models.PaymentMethod
import kotlinx.coroutines.flow.Flow

@Dao
interface PaymentMethodDao {
    @Query("SELECT * FROM payment_methods")
    fun getAllPaymentMethods(): Flow<List<PaymentMethod>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPaymentMethod(paymentMethod: PaymentMethod)

    @Delete
    suspend fun deletePaymentMethod(paymentMethod: PaymentMethod)

    @Query("UPDATE payment_methods SET isDefault = 0")
    suspend fun clearDefaults()

    @Transaction
    suspend fun setDefault(paymentMethodId: Int) {
        clearDefaults()
        setAsDefault(paymentMethodId)
    }

    @Query("UPDATE payment_methods SET isDefault = 1 WHERE id = :paymentMethodId")
    suspend fun setAsDefault(paymentMethodId: Int)
}
