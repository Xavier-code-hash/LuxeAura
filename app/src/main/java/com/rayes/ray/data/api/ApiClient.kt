package com.rayes.ray.data.api

import com.rayes.ray.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Centralized HTTP client configuration.
 */
object ApiClient {

    private val bodyLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
    }

    private val basicLoggingInterceptor = HttpLoggingInterceptor().apply {
        level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BASIC else HttpLoggingInterceptor.Level.NONE
    }

    /**
     * Specialized client for web scraping.
     * Uses BASIC logging to avoid dumping massive HTML bodies into Logcat.
     */
    val scrapingClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .addInterceptor(basicLoggingInterceptor)
            .build()
    }

    /**
     * Retrofit client for Amazon API.
     */
    val amazonRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.AMAZON_BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .addInterceptor(bodyLoggingInterceptor)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Retrofit client for M-Pesa API.
     */
    val mpesaRetrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BuildConfig.MPESA_BASE_URL)
            .client(
                OkHttpClient.Builder()
                    .connectTimeout(15, TimeUnit.SECONDS)
                    .addInterceptor(bodyLoggingInterceptor)
                    .build()
            )
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}
