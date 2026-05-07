package com.rayes.ray.utils

object ProductUtils {

    fun isLikelyMale(text: String): Boolean {
        val lowerText = text.lowercase()
        
        // 1. Explicit Male Terms (Strict)
        val maleTerms = listOf(
            "men's", "mens ", " male ", " boy ", "boys ", "gentlemen", "unisex", 
            "man's", "guy", "groom", "beard", "razor", "father", "dad", "husband",
            "him", "his", "mister", "sir", "gentleman"
        )
        if (maleTerms.any { lowerText.contains(it) }) return true

        // 2. Exception: Some terms might look male but are female (e.g., "Boyfriend Jean")
        val femaleExceptions = listOf("boyfriend", "mom", "lady", "girl", "her", "female", "women", "wife", "mother", "miss", "mrs", "ms")
        if (femaleExceptions.any { lowerText.contains(it) }) return false

        // 3. Heuristic: If it doesn't contain a female term AND contains neutral items that are often male-only in generic scrapes
        val femaleTerms = listOf(
            "women", "lady", "girl", "female", "miss", "mrs", "ms", "her", "she", 
            "dress", "skirt", "bra", "lingerie", "heels", "makeup", "purse", "bag", 
            "jewelry", "earring", "necklace", "ring", "anklet", "bangle", "blouse",
            "tunic", "gown", "stiletto", "pump"
        )
        val isExplicitlyFemale = femaleTerms.any { lowerText.contains(it) }
        
        // If not explicitly female, and contains generic "men-skewed" items
        val neutralButSkewed = listOf("tie", "wallet", "boxer", "brief", "toolbox", "shaving", "cufflink", "beard", "aftershave")
        if (!isExplicitlyFemale && neutralButSkewed.any { lowerText.contains(it) }) return true

        return false
    }

    fun detectCategory(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("ring") || lower.contains("earring") || lower.contains("necklace") || lower.contains("jewelry") || lower.contains("bracelet") || lower.contains("pendant") || lower.contains("bangle") || lower.contains("brooch") -> "Jewelry"
            lower.contains("bag") || lower.contains("clutch") || lower.contains("handbag") || lower.contains("purse") || lower.contains("tote") || lower.contains("backpack") -> "Bags"
            lower.contains("shoe") || lower.contains("heels") || lower.contains("sandal") || lower.contains("boots") || lower.contains("pumps") || lower.contains("sneaker") || lower.contains("loafer") -> "Shoes"
            lower.contains("dress") || lower.contains("gown") || lower.contains("skirt") || lower.contains("midi") || lower.contains("maxi") || lower.contains("frock") -> "Dresses"
            lower.contains("watch") || lower.contains("timepiece") || lower.contains("chronograph") || lower.contains("belt") || lower.contains("scarf") || lower.contains("hat") || lower.contains("sunglasses") -> "Accessories"
            else -> "Clothing"
        }
    }

    /**
     * Calculates the real Kenyan market price for imported luxury goods.
     * Based on 2024-2025 Nairobi benchmarks (Duty + VAT + Logistics).
     */
    fun calculateKenyanPrice(usdPrice: Double, category: String): Double {
        if (usdPrice <= 0) return 0.0
        val exchangeRate = 132.0 // Accurate KES/USD 2025 avg
        val baseKes = usdPrice * exchangeRate
        
        // Multipliers based on real import markups in Kenya
        val markup = when (category) {
            "Jewelry" -> 1.75 // Gold/Diamonds are heavily taxed
            "Bags" -> 1.65    // High luxury tax/shipping weight
            "Watches" -> 1.70 // High duty/security shipping
            "Shoes" -> 1.55
            else -> 1.50      // Clothing
        }
        return formatToKenyanMarket(baseKes * markup)
    }

    /**
     * Normalizes an existing KES price to look "Customer Friendly" in the local market.
     */
    fun normalizePrice(kesPrice: Double): Double {
        return formatToKenyanMarket(kesPrice)
    }

    private fun formatToKenyanMarket(price: Double): Double {
        return when {
            price > 500000 -> (Math.round(price / 10000.0) * 10000).toDouble()
            price > 100000 -> (Math.round(price / 5000.0) * 5000).toDouble() - 100.0
            price > 20000 -> (Math.round(price / 1000.0) * 1000).toDouble() - 10.0
            price > 5000 -> (Math.round(price / 500.0) * 500).toDouble() - 10.0
            else -> (Math.round(price / 100.0) * 100).toDouble() - 10.0
        }
    }
}
