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

object MpesaService {

    private val authService: MpesaAuthService by lazy {
        ApiClient.mpesaRetrofit.create(MpesaAuthService::class.java)
    }

    private val stkPushService: MpesaStkPushService by lazy {
        ApiClient.mpesaRetrofit.create(MpesaStkPushService::class.java)
    }

    suspend fun triggerStkPush(
        phoneNumber: String,
        amount: Double,
        accountRef: String = "AURA_FASHION",
        transactionDesc: String = "Aura Fashion Purchase"
    ): Result<StkPushResponse> = withContext(Dispatchers.IO) {
        try {
            val credentials = "${BuildConfig.MPESA_CONSUMER_KEY}:${BuildConfig.MPESA_CONSUMER_SECRET}"
            val encodedCredentials = Base64.encodeToString(credentials.toByteArray(), Base64.NO_WRAP)

            val tokenResponse = authService.getAccessToken("Basic $encodedCredentials")
            val token = tokenResponse.access_token
                ?: return@withContext Result.failure(Exception("Failed to obtain M-Pesa access token"))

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

    private fun generateTimestamp(): String {
        val sdf = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault())
        return sdf.format(Date())
    }

    private fun generatePassword(timestamp: String): String {
        val raw = "${BuildConfig.MPESA_BUSINESS_SHORT_CODE}${BuildConfig.MPESA_PASSKEY}$timestamp"
        return Base64.encodeToString(raw.toByteArray(), Base64.NO_WRAP)
    }
}
