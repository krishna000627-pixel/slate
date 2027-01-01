package com.slate.widgets.appwidget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.RemoteViews
import com.slate.widgets.coreconfig.BrandConfig
import com.slate.widgets.R

class SlateAppWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            updateAppWidget(context, appWidgetManager, appWidgetId)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle?
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        updateAppWidget(context, appWidgetManager, appWidgetId)
    }

    override fun onDeleted(
        context: Context,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {
            // Clear any instance mapping if tracked
        }
    }

    override fun onEnabled(context: Context) {
        super.onEnabled(context)
    }

    override fun onDisabled(context: Context) {
        super.onDisabled(context)
    }

    private fun updateAppWidget(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int
    ) {
        val views = RemoteViews(context.packageName, R.layout.slate_widget_simple)
        views.setTextViewText(R.id.widget_text, "Slate")
        appWidgetManager.updateAppWidget(appWidgetId, views)
    }

    companion object {
        fun requestRefresh(context: Context) {
            val manager = context.getSystemService(Context.APPWIDGET_SERVICE) as AppWidgetManager
            val component = android.content.ComponentName(context, SlateAppWidgetProvider::class.java)
            val ids = manager.getAppWidgetIds(component)
            if (ids.isNotEmpty()) {
                manager.notifyAppWidgetViewDataChanged(ids, R.id.widget_text)
            }
        }
    }
}
