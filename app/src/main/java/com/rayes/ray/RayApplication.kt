package com.rayes.ray

import android.app.Application
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.rayes.ray.data.SyncWorker
import com.rayes.ray.utils.AnalyticsHelper
import com.rayes.ray.utils.CloudinaryHelper
import java.util.concurrent.TimeUnit

class RayApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        CloudinaryHelper.init(this)
        AnalyticsHelper.init(this)
        scheduleProductSync()
    }

    private fun scheduleProductSync() {
        val syncRequest = PeriodicWorkRequestBuilder<SyncWorker>(
            6, TimeUnit.HOURS,
        )
            .setConstraints(
                androidx.work.Constraints.Builder()
                    .setRequiredNetworkType(androidx.work.NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(this)
            .enqueueUniquePeriodicWork(
                "product_sync",
                ExistingPeriodicWorkPolicy.KEEP,
                syncRequest
            )
    }
}
