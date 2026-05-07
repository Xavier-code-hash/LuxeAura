package com.rayes.ray.utils

import android.content.Context
import com.cloudinary.android.MediaManager

object CloudinaryHelper {

    fun init(context: Context) {
        val config = mapOf(
            "cloud_name" to "your_cloud_name",
            "secure" to true
        )
        try {
            MediaManager.init(context, config)
        } catch (e: Exception) {
            // Already initialized
        }
    }

    /**
     * Generates a transformed URL for thumbnails.
     */
    fun getThumbnailUrl(publicId: String): String {
        return MediaManager.get().url().transformation(
            com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
                .width(300).height(300).crop("fill").quality("auto")
        ).generate(publicId)
    }

    /**
     * Generates a transformed URL for detail pages.
     */
    fun getMediumUrl(publicId: String): String {
        return MediaManager.get().url().transformation(
            com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
                .width(800).height(800).crop("fit").quality("auto")
        ).generate(publicId)
    }

    /**
     * Generates a high-res URL for full-screen view.
     */
    fun getHighResUrl(publicId: String): String {
        return MediaManager.get().url().transformation(
            com.cloudinary.Transformation<com.cloudinary.Transformation<*>>()
                .quality("auto")
        ).generate(publicId)
    }
}
