package com.rayes.ray.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.models.ShippingAddress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

class ShippingViewModel(application: Application) : AndroidViewModel(application) {
    private val addressDao = AppDatabase.getDatabase(application).shippingAddressDao()

    private val currentUserId: String
        get() = FirebaseAuth.getInstance().currentUser?.uid ?: ""

    val allAddresses: Flow<List<ShippingAddress>> = addressDao.getAddressesForUser(currentUserId)
    val defaultAddress: Flow<ShippingAddress?> = addressDao.getDefaultAddress(currentUserId)

    fun addAddress(fullName: String, phoneNumber: String, addressLine: String, city: String, isDefault: Boolean) {
        viewModelScope.launch {
            val newAddress = ShippingAddress(
                userId = currentUserId,
                fullName = fullName,
                phoneNumber = phoneNumber,
                addressLine = addressLine,
                city = city,
                isDefault = isDefault
            )
            if (isDefault) {
                addressDao.clearDefaultAddresses(currentUserId)
            }
            addressDao.insertAddress(newAddress)
        }
    }

    fun setDefaultAddress(addressId: Int) {
        viewModelScope.launch {
            addressDao.setDefaultAddress(currentUserId, addressId)
        }
    }

    fun deleteAddress(address: ShippingAddress) {
        viewModelScope.launch {
            addressDao.deleteAddress(address)
        }
    }
}
