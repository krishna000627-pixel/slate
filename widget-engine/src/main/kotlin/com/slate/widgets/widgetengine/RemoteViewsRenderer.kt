package com.slate.widgets.widgetengine

import android.appwidget.RemoteViews
import android.content.Context
import com.slate.widgets.coreconfig.BrandConfig

/** Native RemoteViews fast path for simple clocks, meters, lists. Near-zero RAM/battery. */
class RemoteViewsRenderer(private val context: Context) {

    fun clockRemoteViews(instanceId: String, size: String, time: String, date: String): RemoteViews {
        val layoutId = when (size) {
            "4x2" -> R.layout.widget_clock_4x2
            "4x4" -> R.layout.widget_clock_4x4
            else -> R.layout.widget_clock_default
        }
        val views = RemoteViews(context.packageName, layoutId)
        views.setTextViewText(R.id.widget_time, time)
        views.setTextViewText(R.id.widget_date, date)
        return views
    }

    fun meterRemoteViews(instanceId: String, label: String, pct: Int): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_meter_default)
        views.setTextViewText(R.id.widget_meter_label, label)
        views.setProgressBar(R.id.widget_meter_bar, 100, pct, false)
        views.setTextViewText(R.id.widget_meter_pct, "$pct%")
        return views
    }

    fun listRemoteViews(instanceId: String, items: List<String>): RemoteViews {
        val views = RemoteViews(context.packageName, R.layout.widget_list_default)
        views.setTextViewText(R.id.widget_list_empty, items.joinToString("\n"))
        return views
    }

    companion object {
        const val ACTION_REMOTE_VIEWS = "${BrandConfig.PACKAGE_ID}.action.REMOTE_VIEWS"
    }
}
