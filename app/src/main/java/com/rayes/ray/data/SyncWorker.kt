package com.rayes.ray.data

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rayes.ray.data.local.AppDatabase
import com.rayes.ray.data.repository.ProductRepository

/**
 * Background worker to sync products from Firebase to local Room database.
 * Optimized for low resource usage by running periodically in the background.
 */
class SyncWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val db = AppDatabase.getDatabase(applicationContext)
        val repository = ProductRepository(applicationContext, db.productDao(), db.variationDao())
        
        return try {
            android.util.Log.d("SyncWorker", "Starting periodic product sync from Firebase...")
            repository.syncProducts()
            Result.success()
        } catch (e: Exception) {
            android.util.Log.e("SyncWorker", "Sync failed: ${e.localizedMessage}")
            Result.retry()
        }
    }
}
