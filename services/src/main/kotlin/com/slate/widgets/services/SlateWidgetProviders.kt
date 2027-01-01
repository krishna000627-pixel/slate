package com.slate.widgets.services

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.slate.widgets.data.SlateDatabase
import com.slate.widgets.data.SlateDeviceDataCollector
import com.slate.widgets.engine.SlateStarterCatalog
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Dual-path AppWidgetProvider base:
 * - Fast path renders crisp native RemoteViews for near-zero RAM/battery.
 * - Routes every tap deterministically through SlateActionReceiver.
 */
abstract class BaseSlateWidgetProvider(private val sizeKey: String) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val snapshot = SlateDeviceDataCollector.collect(context)
        appWidgetIds.forEach { appWidgetId ->
            updateWidget(context, appWidgetManager, appWidgetId, sizeKey, snapshot)
        }
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val db = SlateDatabase.getInstance(context)
        CoroutineScope(Dispatchers.IO).launch {
            appWidgetIds.forEach { db.widgetInstanceDao().delete(it) }
        }
    }

    companion object {
        fun updateWidget(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            sizeKey: String,
            snapshot: com.slate.widgets.data.SlateTokenEngine.Snapshot = SlateDeviceDataCollector.collect(context),
            titleOverride: String? = null
        ) {
            val rv = RemoteViews(context.packageName, R.layout.slate_widget_default)
            val title = titleOverride ?: SlateStarterCatalog.starters.first().manifest.name
            rv.setTextViewText(R.id.slate_widget_title, "$title · $sizeKey")
            rv.setTextViewText(R.id.slate_widget_time, snapshot.displayValues["time"] ?: "12:00")
            rv.setTextViewText(
                R.id.slate_widget_meta,
                "${snapshot.displayValues["date"] ?: ""} · ${snapshot.displayValues["battery-pct"] ?: ""}"
            )

            val refreshIntent = Intent(context, SlateActionReceiver::class.java).apply {
                action = SlateActionReceiver.ACTION_SLATE_TAP
                putExtra(SlateActionReceiver.EXTRA_COMMAND, "refresh")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            rv.setOnClickPendingIntent(R.id.slate_widget_root, pi)
            appWidgetManager.updateAppWidget(appWidgetId, rv)
        }

        fun refreshAll(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val providers = listOf(
                SlateWidgetProvider1x1::class.java to "1x1",
                SlateWidgetProvider2x1::class.java to "2x1",
                SlateWidgetProvider2x2::class.java to "2x2",
                SlateWidgetProvider4x1::class.java to "4x1",
                SlateWidgetProvider4x2::class.java to "4x2",
                SlateWidgetProvider4x4::class.java to "4x4"
            )
            val snapshot = SlateDeviceDataCollector.collect(context)
            providers.forEach { (cls, sizeKey) ->
                val ids = manager.getAppWidgetIds(ComponentName(context, cls))
                ids.forEach { id -> updateWidget(context, manager, id, sizeKey, snapshot) }
            }
        }
    }
}

class SlateWidgetProvider1x1 : BaseSlateWidgetProvider("1x1")
class SlateWidgetProvider2x1 : BaseSlateWidgetProvider("2x1")
class SlateWidgetProvider2x2 : BaseSlateWidgetProvider("2x2")
class SlateWidgetProvider4x1 : BaseSlateWidgetProvider("4x1")
class SlateWidgetProvider4x2 : BaseSlateWidgetProvider("4x2")
class SlateWidgetProvider4x4 : BaseSlateWidgetProvider("4x4")
