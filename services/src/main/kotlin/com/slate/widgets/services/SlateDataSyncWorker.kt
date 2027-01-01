package com.slate.widgets.services

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

import com.slate.widgets.data.SlateLiveProviders

/**
 * Battery-aware periodic sync worker for live Slate widgets.
 * Fetches Open-Meteo HTTPS weather (zero key) & refreshes all WebView home widgets.
 * Falls back cleanly to cached snapshots when offline.
 */
class SlateDataSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return runCatching {
            SlateLiveProviders.refreshWeather(applicationContext)
            BaseSlateWidgetProvider.refreshAll(applicationContext)
            Result.success()
        }.getOrElse {
            BaseSlateWidgetProvider.refreshAll(applicationContext)
            Result.retry()
        }
    }

    companion object {
        private const val WORK_NAME = "slate_periodic_widget_sync"

        fun schedule(context: Context, intervalMinutes: Long = 15L) {
            val req = PeriodicWorkRequestBuilder<SlateDataSyncWorker>(
                intervalMinutes.coerceAtLeast(15L),
                TimeUnit.MINUTES
            ).build()
            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.UPDATE,
                req
            )
        }
    }
}
