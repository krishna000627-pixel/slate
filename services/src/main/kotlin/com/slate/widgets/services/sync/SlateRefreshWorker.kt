package com.slate.widgets.services.sync

import android.content.Context
import android.content.SharedPreferences
import androidx.work.ListenableWorker
import androidx.work.Worker
import androidx.work.WorkerParameters
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.coreconfig.BrandConfig.RefreshMode
import com.slate.widgets.databridge.SlateZipCodec
import com.slate.widgets.databridge.SlateWidgetBundle
import kotlinx.coroutines.runBlocking

class SlateRefreshWorker(
    context: Context,
    params: WorkerParameters
) : Worker(context, params) {

    override fun doWork(): androidx.work.Result {
        val instanceId = inputData.getString(BrandConfig.EXTRA_INSTANCE_ID) ?: return Result.failure()
        val appContext = applicationContext

        // Reconstruct widget bundle from persisted data
        val prefs = appContext.getSharedPreferences("slate_widget_state", Context.MODE_PRIVATE)
        val widgetJson = prefs.getString("widget_$instanceId", null)
        if (widgetJson == null) return Result.failure()

        // In production we'd unpack the .slate bundle and render; here we signal refresh
        val intent = android.content.Intent(BrandConfig.ACTION_REFRESH_WIDGET)
        intent.putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
        appContext.sendBroadcast(intent)

        return Result.success()
    }

    companion object {
        const val KEY_INSTANCE_ID = "instance_id"
    }
}
