package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PaymentType {
    MPESA, CARD
}

@Entity(tableName = "payment_methods")
data class PaymentMethod(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val type: PaymentType = PaymentType.MPESA,
    val label: String = "", // e.g., "Personal M-Pesa", "Business Card"
    val detail: String = "", // e.g., "0712***789" or "**** 1234"
    val isDefault: Boolean = false
)
