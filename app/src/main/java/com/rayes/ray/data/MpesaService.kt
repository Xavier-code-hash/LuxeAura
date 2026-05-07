package com.rayes.ray.data

import android.util.Base64
import com.rayes.ray.BuildConfig
import com.rayes.ray.data.api.ApiClient
import com.rayes.ray.data.api.MpesaAuthService
import com.rayes.ray.data.api.MpesaStkPushService
import com.rayes.ray.data.api.StkPushRequest
import com.rayes.ray.data.api.StkPushResponse
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*

/**
 * M-Pesa Daraja API STK Push integration service.
 *
 * Uses Retrofit + OkHttp (via [ApiClient]) for all HTTP calls.
 * Credentials are sourced from [BuildConfig] — replace placeholders
 * with real credentials from https://developer.safaricom.co.ke/
 * before production release.
 */
object MpesaService {

    private val authService: MpesaAuthService by lazy {
        ApiClient.mpesaRetrofit.create(MpesaAuthService::class.java)
    }

    private val stkPushService: MpesaStkPushService by lazy {
        ApiClient.mpesaRetrofit.create(MpesaStkPushService::class.java)
    }

    /**
     * Initiate an M-Pesa STK Push to the customer's phone.
     *
     * @param phoneNumber  Customer's phone number in format 2547XXXXXXXX
     * @param amount       Amount to charge (KES)
     * @param accountRef   Reference that will appear on the customer's M-Pesa statement
     * @param transactionDesc Short description shown to the customer
     *
     * @return Result containing the [StkPushResponse] on success, or an error on failure.
     */
    suspend fun triggerStkPush(
        phoneNumber: String,
        amount: Double,
        accountRef: String = "AURA_FASHION",
        transactionDesc: String = "Aura Fashion Purchase"
    ): Result<StkPushResponse> = withContext(Dispatchers.IO) {
        try {
            // Step 1: Obtain OAuth token
            val credentials = "${BuildConfig.MPESA_CONSUMER_KEY}:${BuildConfig.MPESA_CONSUMER_SECRET}"
            val encodedCredentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

            val tokenResponse = authService.getAccessToken("Basic $encodedCredentials")
            val token = tokenResponse.access_token
                ?: return@withContext Result.failure(Exception("Failed to obtain M-Pesa access token"))

            // Step 2: Build and send STK Push request
            val timestamp = generateTimestamp()
            val password = generatePassword(timestamp)

            val request = StkPushRequest(
                BusinessShortCode = BuildConfig.MPESA_BUSINESS_SHORT_CODE,
                Password = password,
                Timestamp = timestamp,
                Amount = amount.toLong().toString(),
                PartyA = phoneNumber,
                PartyB = BuildConfig.MPESA_BUSINESS_SHORT_CODE,
                PhoneNumber = phoneNumber,
                CallBackURL = BuildConfig.MPESA_CALLBACK_URL,
                AccountReference = accountRef,
                TransactionDesc = transactionDesc
            )

            val response = stkPushService.triggerStkPush("Bearer $token", request)
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Generate the timestamp required by the Daraja API (YYYYMMDDHHmmss).
     */
    private fun generateTimestamp(): String {
        val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
        return sdf.format(Date())
    }

    /**
     * Generate the Base64-encoded password required by the Daraja API.
     * Formula: Base64(BusinessShortCode + Passkey + Timestamp)
     */
    private fun generatePassword(timestamp: String): String {
        val raw = "${BuildConfig.MPESA_BUSINESS_SHORT_CODE}${BuildConfig.MPESA_PASSKEY}$timestamp"
        return Base64.encodeToString(raw.toByteArray(), Base64.NO_WRAP)
    }
}
