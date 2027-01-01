package com.slate.widgets.services.sync

import android.content.Context
import android.content.Intent
import androidx.work.Result
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coremodel.WidgetManifest
import com.slate.widgets.databridge.SecretVault
import com.slate.widgets.widgetengine.data.DataProviderRegistry
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json

class SlateRefreshWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): androidx.work.Result {
        val instanceId = inputData.getString(BrandConfig.EXTRA_INSTANCE_ID) ?: return Result.failure()
        val appContext = applicationContext

        val prefs = appContext.getSharedPreferences("slate_widget_state", Context.MODE_PRIVATE)
        val manifestJson = prefs.getString("manifest_$instanceId", null)
        val manifest = try {
            if (manifestJson != null) Json.decodeFromString<WidgetManifest>(manifestJson) else WidgetManifest()
        } catch (_: Exception) {
            WidgetManifest()
        }

        // Sync HTTPS weather + configured RSS/API feeds (offline falls back to cached snapshot)
        val vault = SecretVault(appContext)
        val registry = DataProviderRegistry(appContext, vault)
        runBlocking { registry.syncWebData(instanceId, manifest) }

        appContext.sendBroadcast(Intent(BrandConfig.ACTION_REFRESH_WIDGET).apply {
            putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
        })

        return Result.success()
    }

    companion object {
        const val KEY_INSTANCE_ID = "instance_id"
    }
}
