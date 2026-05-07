package com.rayes.ray.data.api

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

/**
 * Retrofit interfaces for the Safaricom Daraja API (M-Pesa).
 *
 * Documentation: https://developer.safaricom.co.ke/APIs
 */

interface MpesaAuthService {
    @GET("oauth/v1/generate?grant_type=client_credentials")
    suspend fun getAccessToken(
        @Header("Authorization") authHeader: String
    ): MpesaTokenResponse
}

interface MpesaStkPushService {
    @POST("mpesa/stkpush/v1/processrequest")
    suspend fun triggerStkPush(
        @Header("Authorization") authorization: String,
        @Body request: StkPushRequest
    ): StkPushResponse
}

// ── Request / Response Data Classes ──

data class MpesaTokenResponse(
    val access_token: String?,
    val expires_in: String?
)

data class StkPushRequest(
    val BusinessShortCode: String,
    val Password: String,
    val Timestamp: String,
    val TransactionType: String = "CustomerPayBillOnline",
    val Amount: String,
    val PartyA: String,
    val PartyB: String,
    val PhoneNumber: String,
    val CallBackURL: String,
    val AccountReference: String,
    val TransactionDesc: String
)

data class StkPushResponse(
    val MerchantRequestID: String?,
    val CheckoutRequestID: String?,
    val ResponseCode: String?,
    val ResponseDescription: String?,
    val CustomerMessage: String?
) {
    val isSuccess: Boolean get() = ResponseCode == "0"
}
