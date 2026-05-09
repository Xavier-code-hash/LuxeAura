package com.rayes.ray.utils

object ProductUtils {

    fun isLikelyMale(text: String): Boolean {
        val lowerText = text.lowercase()
        
        val maleTerms = listOf(
            "men's", "mens ", " male ", " boy ", "boys ", "gentlemen", "unisex", 
            "man's", "guy", "groom", "beard", "razor", "father", "dad", "husband",
            "him", "his", "mister", "sir", "gentleman"
        )
        if (maleTerms.any { lowerText.contains(it) }) return true

        val femaleExceptions = listOf("boyfriend", "mom", "lady", "girl", "her", "female", "women", "wife", "mother", "miss", "mrs", "ms")
        if (femaleExceptions.any { lowerText.contains(it) }) return false

        val femaleTerms = listOf(
            "women", "lady", "girl", "female", "miss", "mrs", "ms", "her", "she", 
            "dress", "skirt", "bra", "lingerie", "heels", "makeup", "purse", "bag", 
            "jewelry", "earring", "necklace", "ring", "anklet", "bangle", "blouse",
            "tunic", "gown", "stiletto", "pump", "perfume", "fragrance"
        )
        val isExplicitlyFemale = femaleTerms.any { lowerText.contains(it) }
        
        val neutralButSkewed = listOf("tie", "wallet", "boxer", "brief", "toolbox", "shaving", "cufflink", "beard", "aftershave")
        if (!isExplicitlyFemale && neutralButSkewed.any { lowerText.contains(it) }) return true

        return false
    }

    fun detectCategory(name: String): String {
        val lower = name.lowercase()
        return when {
            lower.contains("perfume") || lower.contains("fragrance") || lower.contains("eau de") ||
            lower.contains("toilette") || lower.contains("cologne") || lower.contains("parfum") ||
            lower.contains("mist") || lower.contains("spray") -> "Fragrance"

            lower.contains("bag") || lower.contains("clutch") || lower.contains("handbag") || 
            lower.contains("purse") || lower.contains("tote") || lower.contains("backpack") || 
            lower.contains("wallet") || lower.contains("satchel") || lower.contains("hobo") || 
            lower.contains("crossbody") || lower.contains("shoulder") || lower.contains("messenger") ||
            lower.contains("wristlet") || lower.contains("pouch") || lower.contains("pomelo") || 
            lower.contains("cnoles") || lower.contains("travistar") -> "Bags"

            lower.contains("shoe") || lower.contains("heels") || lower.contains("sandal") || 
            lower.contains("boots") || lower.contains("pumps") || lower.contains("sneaker") || 
            lower.contains("loafer") || lower.contains("stiletto") || lower.contains("mules") ||
            lower.contains("flat") || lower.contains("platform") -> "Shoes"

            lower.contains("ring") || lower.contains("earring") || lower.contains("necklace") || 
            lower.contains("jewelry") || lower.contains("bracelet") || lower.contains("pendant") || 
            lower.contains("bangle") || lower.contains("brooch") || lower.contains("diamond") ||
            lower.contains("gold") || lower.contains("silver") || lower.contains("emerald") ||
            lower.contains("ruby") || lower.contains("sapphire") -> "Jewelry"

            lower.contains("dress") || lower.contains("gown") || lower.contains("skirt") || 
            lower.contains("midi") || lower.contains("maxi") || lower.contains("frock") || 
            lower.contains("jumpsuit") || lower.contains("romper") -> "Dresses"

            lower.contains("watch") || lower.contains("timepiece") || lower.contains("chronograph") || 
            lower.contains("belt") || lower.contains("scarf") || lower.contains("hat") || 
            lower.contains("sunglasses") || lower.contains("glasses") -> "Accessories"

            else -> "Clothing"
        }
    }

    fun calculateKenyanPrice(usdPrice: Double, category: String): Double {
        if (usdPrice <= 0) return 0.0
        val exchangeRate = 129.5 // More accurate current rate
        val baseKes = usdPrice * exchangeRate
        
        val variance = 1.0 + (System.nanoTime() % 1000 / 20000.0) // Reduced variance for more "product-based" results
        
        val markup = when (category) {
            "Jewelry" -> 1.60 
            "Fragrance" -> 1.75 // High shipping/import costs for liquids
            "Bags" -> 1.45
            "Shoes" -> 1.40
            else -> 1.35
        }
        
        var finalPrice = baseKes * markup * variance
        
        finalPrice = when (category) {
            "Shoes" -> finalPrice.coerceAtLeast(4500.0)
            "Bags" -> finalPrice.coerceAtLeast(5500.0)
            "Fragrance" -> finalPrice.coerceAtLeast(3500.0)
            "Dresses" -> finalPrice.coerceAtLeast(3500.0)
            "Jewelry" -> finalPrice.coerceAtLeast(1500.0)
            else -> finalPrice.coerceAtLeast(1500.0)
        }

        return formatToKenyanMarket(finalPrice)
    }

    fun normalizePrice(kesPrice: Double): Double {
        val variance = 1.0 + (System.nanoTime() % 500 / 20000.0)
        return formatToKenyanMarket(kesPrice * variance)
    }

    fun formatToKenyanMarket(price: Double): Double {
        return when {
            price > 100000 -> (Math.round(price / 500.0) * 500).toDouble()
            price > 20000 -> (Math.round(price / 100.0) * 100).toDouble() - 10.0
            price > 5000 -> (Math.round(price / 50.0) * 50).toDouble() - 5.0
            else -> (Math.round(price / 10.0) * 10).toDouble()
        }
    }
}
