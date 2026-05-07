package com.rayes.ray.models

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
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
    var lastUpdated: Long = 0L,
    
    // New Advanced Metadata
    var qualityScore: Int = 100, // 0-100 score based on image quality/relevance
    var normalizedMaterial: String = "", // e.g., "GOLD", "SILVER", "SILK"
    var isVerified: Boolean = false, // True if manually curated or high-confidence source
    var sourceUrl: String = "", // Original source for deep-linking/verification
    
    // LuxeAura Metadata
    var occasion: String = "", // e.g., "Wedding", "Gala", "Daily Luxury"
    var sustainabilityRating: Int = 0, // 0-100 score
    var videoUrl: String? = null // For high-res video headers
)

@Entity(tableName = "products_fts")
@androidx.room.Fts4(contentEntity = Product::class)
data class ProductFts(
    val name: String,
    val description: String,
    val material: String,
    val category: String,
    val occasion: String
)

@IgnoreExtraProperties
@Entity(
    tableName = "variations",
    foreignKeys = [
        ForeignKey(
            entity = Product::class,
            parentColumns = ["id"],
            childColumns = ["productId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("productId")]
)
data class Variation(
    @PrimaryKey
    var id: String = "",
    var productId: String = "",
    var type: String = "", // "SkinTone" or "Fit"
    var value: String = "",
    var imageUrl: String = ""
)
