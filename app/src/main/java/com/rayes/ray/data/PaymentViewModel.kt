package com.rayes.ray.data

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.models.Order
import com.rayes.ray.models.CartItem
import com.rayes.ray.models.PaymentMethod
import com.rayes.ray.utils.AnalyticsHelper
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PaymentViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).paymentMethodDao()
    private val auth = FirebaseAuth.getInstance()
    private val rtd = FirebaseDatabase.getInstance().getReference()
    
    val paymentMethods: Flow<List<PaymentMethod>> = dao.getAllPaymentMethods()

    sealed class PaymentStatus {
        object Idle : PaymentStatus()
        object Loading : PaymentStatus()
        object PushSent : PaymentStatus() // Renamed from Success to reflect reality
        data class Error(val message: String) : PaymentStatus()
    }

    private val _paymentStatus = MutableStateFlow<PaymentStatus>(PaymentStatus.Idle)
    val paymentStatus: StateFlow<PaymentStatus> = _paymentStatus.asStateFlow()

    fun addPaymentMethod(paymentMethod: PaymentMethod) {
        viewModelScope.launch {
            dao.insertPaymentMethod(paymentMethod)
        }
    }

    fun deletePaymentMethod(paymentMethod: PaymentMethod) {
        viewModelScope.launch {
            dao.deletePaymentMethod(paymentMethod)
        }
    }

    fun setDefault(id: Int) {
        viewModelScope.launch {
            dao.setDefault(id)
        }
    }

    fun resetStatus() {
        _paymentStatus.value = PaymentStatus.Idle
    }

    /**
     * Trigger an M-Pesa STK Push and save order on success.
     */
    fun triggerMpesaPush(phoneNumber: String, amount: Double, cartItems: List<CartItem> = emptyList()) {
        viewModelScope.launch {
            _paymentStatus.value = PaymentStatus.Loading
            val uid = auth.currentUser?.uid ?: "anonymous"

            // Ensure phone number is in international format (254...)
            val formattedPhone = normalizePhoneNumber(phoneNumber)

            val result = MpesaService.triggerStkPush(
                phoneNumber = formattedPhone,
                amount = amount,
                accountRef = "AURA_FASHION",
                transactionDesc = "Aura Fashion Purchase"
            )

            _paymentStatus.value = result.fold(
                onSuccess = { response ->
                    if (response.isSuccess) {
                        saveOrderToRtd(uid, phoneNumber, amount, cartItems)
                        PaymentStatus.PushSent
                    } else {
                        PaymentStatus.Error(
                            response.ResponseDescription?.ifBlank {
                                "M-Pesa request failed with code ${response.ResponseCode ?: "unknown"}"
                            } ?: "M-Pesa request failed (no details)"
                        )
                    }
                },
                onFailure = { error ->
                    PaymentStatus.Error(
                        error.localizedMessage ?: "M-Pesa payment failed. Please try again."
                    )
                }
            )
        }
    }

    private fun saveOrderToRtd(uid: String, phone: String, amount: Double, items: List<CartItem>) {
        val orderId = rtd.child("orders").push().key ?: return
        val order = Order(
            orderId = orderId,
            userId = uid,
            phoneNumber = phone,
            totalAmount = amount,
            status = "Pending", // Initially Pending until callback confirms payment
            items = items
        )
        
        // Save globally
        rtd.child("orders").child(orderId).setValue(order)
        // Save to user's history
        rtd.child("users").child(uid).child("orders").child(orderId).setValue(true)
        
        AnalyticsHelper.logPurchase(orderId, amount)
    }

    private fun normalizePhoneNumber(phone: String): String {
        val cleaned = phone.replace("\\s+".toRegex(), "")
        return when {
            cleaned.startsWith("+") -> cleaned.removePrefix("+")
            cleaned.startsWith("0") -> "254${cleaned.removePrefix("0")}"
            cleaned.startsWith("254") -> cleaned
            else -> "254$cleaned"
        }
    }
}
