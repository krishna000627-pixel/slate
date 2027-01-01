package com.slate.widgets.services.sync

import android.app.Service
import android.content.Intent
import android.os.IBinder
import androidx.core.app.ServiceCompat
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequest
import androidx.work.WorkManager
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coreconfig.BrandConfig.RefreshMode
import com.slate.widgets.databridge.SecretVault
import com.slate.widgets.widgetengine.data.DataProviderRegistry
import java.util.concurrent.TimeUnit

class SlateDataSyncService : Service() {

    private lateinit var secretVault: SecretVault
    private lateinit var dataProviderRegistry: DataProviderRegistry

    override fun onCreate() {
        super.onCreate()
        secretVault = SecretVault(this)
        dataProviderRegistry = DataProviderRegistry(this, secretVault)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let {
            when (it.action) {
                BrandConfig.ACTION_REFRESH_WIDGET -> {
                    val instanceId = it.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID) ?: return START_NOT_STICKY
                    refreshInstance(instanceId)
                }
            }
        }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    fun scheduleRefresh(instanceId: String, mode: RefreshMode) {
        val workManager = WorkManager.getInstance(this)
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val request = when (mode) {
            RefreshMode.ON_TAP -> null // handled via tap intent
            RefreshMode.BATTERY_SAVER -> PeriodicWorkRequest.Builder(
                SlateRefreshWorker::class.java,
                60, TimeUnit.MINUTES
            ).setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 1, TimeUnit.MINUTES)
                .build()
            RefreshMode.BALANCED -> PeriodicWorkRequest.Builder(
                SlateRefreshWorker::class.java,
                15, TimeUnit.MINUTES
            ).setConstraints(constraints)
                .setBackoffCriteria(BackoffPolicy.LINEAR, 1, TimeUnit.MINUTES)
                .build()
            RefreshMode.CHARGING_LIVE -> PeriodicWorkRequest.Builder(
                SlateRefreshWorker::class.java,
                15, TimeUnit.MINUTES
            ).setConstraints(constraints)
                .build()
        }

        request?.let {
            workManager.enqueueUniquePeriodicWork(
                "slate_refresh_$instanceId",
                ExistingPeriodicWorkPolicy.UPDATE,
                it
            )
        }
    }

    fun cancelRefresh(instanceId: String) {
        WorkManager.getInstance(this).cancelUniqueWork("slate_refresh_$instanceId")
    }

    private fun refreshInstance(instanceId: String) {
        // Gather fresh data via providers, then notify renderer
        val data = dataProviderRegistry.gatherAll()
        // Broadcast to renderer + widget provider
        val intent = Intent(BrandConfig.ACTION_REFRESH_WIDGET).apply {
            putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
            putExtra("slate_data", data.toString())
        }
        sendBroadcast(intent)
    }

    companion object {
        fun enqueueRefresh(context: android.content.Context, instanceId: String) {
            val intent = android.content.Intent(context, SlateDataSyncService::class.java)
            intent.action = BrandConfig.ACTION_REFRESH_WIDGET
            intent.putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
            context.startService(intent)
        }
    }
}
