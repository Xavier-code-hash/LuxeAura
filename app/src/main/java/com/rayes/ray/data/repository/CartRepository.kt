package com.rayes.ray.data.repository

import com.rayes.ray.data.local.CartDao
import com.rayes.ray.models.CartItem
import kotlinx.coroutines.flow.Flow

class CartRepository(private val cartDao: CartDao) {
    val cartItems: Flow<List<CartItem>> = cartDao.getCartItems()

    suspend fun addToCart(item: CartItem) {
        cartDao.addToCart(item)
    }

    suspend fun removeFromCart(item: CartItem) {
        cartDao.removeFromCart(item)
    }

    suspend fun updateQuantity(item: CartItem, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.removeFromCart(item)
        } else {
            cartDao.updateCartItem(item.copy(quantity = newQuantity))
        }
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }
}
