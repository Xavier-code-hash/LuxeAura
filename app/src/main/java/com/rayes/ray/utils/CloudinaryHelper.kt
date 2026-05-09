package com.rayes.ray.utils

import android.content.Context
import android.util.Log
import com.cloudinary.android.MediaManager

object CloudinaryHelper {

    fun init(context: Context) {
        val config = mapOf(
            "cloud_name" to com.rayes.ray.BuildConfig.CLOUDINARY_CLOUD_NAME,
            "api_key" to com.rayes.ray.BuildConfig.CLOUDINARY_API_KEY,
            "secure" to true
        )
        try {
            MediaManager.init(context, config)
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "Initialization failed or already initialized: ${e.message}")
        }
    }

    fun uploadImage(uri: android.net.Uri, onResult: (String?) -> Unit) {
        try {
            MediaManager.get().upload(uri)
                .unsigned("ml_default")
                .callback(object : com.cloudinary.android.callback.UploadCallback {
                    override fun onStart(requestId: String) {}
                    override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                    override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                        onResult(resultData["secure_url"] as? String)
                    }
                    override fun onError(requestId: String, error: com.cloudinary.android.callback.ErrorInfo) {
                        onResult(null)
                    }
                    override fun onReschedule(requestId: String, error: com.cloudinary.android.callback.ErrorInfo) {}
                })
                .dispatch()
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "Upload failed: ${e.message}")
            onResult(null)
        }
    }

    suspend fun uploadFromUrl(url: String, isVideo: Boolean = false): String? = kotlinx.coroutines.suspendCancellableCoroutine { continuation ->
        if (url.contains("cloudinary.com")) {
            continuation.resume(url, null)
            return@suspendCancellableCoroutine
        }

        try {
            val uploadRequest = MediaManager.get().upload(url)
                .unsigned("ml_default")
            
            if (isVideo) {
                uploadRequest.option("resource_type", "video")
            }

            uploadRequest.callback(object : com.cloudinary.android.callback.UploadCallback {
                override fun onStart(requestId: String) {}
                override fun onProgress(requestId: String, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String, resultData: Map<*, *>) {
                    val secureUrl = resultData["secure_url"] as? String
                    continuation.resume(secureUrl, null)
                }
                override fun onError(requestId: String, error: com.cloudinary.android.callback.ErrorInfo) {
                    Log.e("CloudinaryHelper", "Upload error: ${error.description}")
                    continuation.resume(null, null)
                }
                override fun onReschedule(requestId: String, error: com.cloudinary.android.callback.ErrorInfo) {
                    continuation.resume(null, null)
                }
            }).dispatch()
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "Upload trigger failed: ${e.message}")
            continuation.resume(null, null)
        }
    }

    
    @Suppress("UNCHECKED_CAST")
    fun getThumbnailUrl(publicId: String): String {
        if (publicId.isEmpty()) return ""
        return try {
            val transformation = com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
            transformation.width(300)
            transformation.height(300)
            transformation.crop("fill")
            transformation.quality("auto")
            
            MediaManager.get().url().transformation(transformation).generate(publicId) ?: publicId
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "getThumbnailUrl failed: ${e.message}")
            publicId
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun getMediumUrl(publicId: String): String {
        if (publicId.isEmpty()) return ""
        return try {
            val transformation = com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
            transformation.width(800)
            transformation.height(800)
            transformation.crop("fit")
            transformation.quality("auto")
            
            MediaManager.get().url().transformation(transformation).generate(publicId) ?: publicId
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "getMediumUrl failed: ${e.message}")
            publicId
        }
    }

    @Suppress("UNCHECKED_CAST")
    fun getHighResUrl(publicId: String): String {
        if (publicId.isEmpty()) return ""
        return try {
            val transformation = com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
            transformation.quality("auto")
            
            MediaManager.get().url().transformation(transformation).generate(publicId) ?: publicId
        } catch (e: Exception) {
            Log.e("CloudinaryHelper", "getHighResUrl failed: ${e.message}")
            publicId
        }
    }
}
