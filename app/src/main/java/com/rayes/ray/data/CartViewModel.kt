package com.rayes.ray.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.rayes.ray.models.CartItem
import com.rayes.ray.models.Product
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CartViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance().getReference("users")

    private val _cartItems = MutableStateFlow<List<CartItem>>(emptyList())
    val cartItems: StateFlow<List<CartItem>> = _cartItems.asStateFlow()

    init {
        observeCart()
    }

    private fun observeCart() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("cart")
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    val items = snapshot.children.mapNotNull { it.getValue(CartItem::class.java) }
                    _cartItems.value = items
                }

                override fun onCancelled(error: DatabaseError) {}
            })
    }

    fun addItem(product: Product, quantity: Int = 1) {
        val uid = auth.currentUser?.uid ?: return
        val existing = _cartItems.value.find { it.productId == product.id }
        
        if (existing != null) {
            database.child(uid).child("cart").child(product.id)
                .child("quantity").setValue(existing.quantity + quantity)
        } else {
            val item = CartItem(
                productId = product.id,
                name = product.name,
                price = product.price,
                imageUrl = product.mainImageUrl,
                quantity = quantity
            )
            database.child(uid).child("cart").child(product.id).setValue(item)
        }
    }

    fun removeItem(item: CartItem) {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("cart").child(item.productId).removeValue()
    }

    fun updateQuantity(item: CartItem, delta: Int) {
        val uid = auth.currentUser?.uid ?: return
        val newQuantity = item.quantity + delta
        if (newQuantity <= 0) {
            removeItem(item)
        } else {
            database.child(uid).child("cart").child(item.productId)
                .child("quantity").setValue(newQuantity)
        }
    }

    fun clearCart() {
        val uid = auth.currentUser?.uid ?: return
        database.child(uid).child("cart").removeValue()
    }
}
