package com.slate.widgets.services

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.RemoteViews
import com.slate.widgets.data.DraftEntity
import com.slate.widgets.data.SlateDatabase
import com.slate.widgets.data.SlateDeviceDataCollector
import com.slate.widgets.data.SlateTokenEngine
import com.slate.widgets.data.SlateZipCodec
import com.slate.widgets.engine.SlateHtmlRenderer
import com.slate.widgets.engine.SlateStarterCatalog
import com.slate.widgets.engine.SlateWallpaperBlur
import com.slate.widgets.engine.SlateWebViewSnapshotter
import com.slate.widgets.model.SlateInputsSchema
import com.slate.widgets.model.SlateManifest
import com.slate.widgets.model.SlateWidgetPackage
import com.slate.widgets.model.WidgetSize
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Dual-path AppWidgetProvider base:
 * 1. Immediately displays the crisp native RemoteViews fast path.
 * 2. Renders the pinned draft's real HTML/CSS/SVG via headless WebView (+ optional
 *    frosted wallpaper blur) and pushes the bitmap straight to the launcher.
 */
abstract class BaseSlateWidgetProvider(private val sizeKey: String) : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        val snapshot = SlateDeviceDataCollector.collect(context)
        appWidgetIds.forEach { appWidgetId ->
            updateWidgetFast(context, appWidgetManager, appWidgetId, sizeKey, snapshot)
            renderWebViewAsync(context, appWidgetManager, appWidgetId, sizeKey, snapshot)
        }
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle
    ) {
        super.onAppWidgetOptionsChanged(context, appWidgetManager, appWidgetId, newOptions)
        val snapshot = SlateDeviceDataCollector.collect(context)
        renderWebViewAsync(context, appWidgetManager, appWidgetId, sizeKey, snapshot)
    }

    override fun onDeleted(context: Context, appWidgetIds: IntArray) {
        val db = SlateDatabase.getInstance(context)
        CoroutineScope(Dispatchers.IO).launch {
            appWidgetIds.forEach { db.widgetInstanceDao().delete(it) }
        }
    }

    companion object {
        private fun buildBaseRemoteViews(
            context: Context,
            appWidgetId: Int,
            sizeKey: String,
            snapshot: SlateTokenEngine.Snapshot,
            titleOverride: String?
        ): RemoteViews {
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
                putExtra(SlateActionReceiver.EXTRA_COMMAND, "tap-widget")
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                appWidgetId,
                refreshIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            rv.setOnClickPendingIntent(R.id.slate_widget_root, pi)
            return rv
        }

        fun updateWidgetFast(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            sizeKey: String,
            snapshot: SlateTokenEngine.Snapshot = SlateDeviceDataCollector.collect(context),
            titleOverride: String? = null
        ) {
            val rv = buildBaseRemoteViews(context, appWidgetId, sizeKey, snapshot, titleOverride)
            rv.setViewVisibility(R.id.slate_widget_fallback, View.VISIBLE)
            rv.setViewVisibility(R.id.slate_widget_bitmap, View.GONE)
            appWidgetManager.updateAppWidget(appWidgetId, rv)
        }

        fun renderWebViewAsync(
            context: Context,
            appWidgetManager: AppWidgetManager,
            appWidgetId: Int,
            sizeKey: String,
            snapshot: SlateTokenEngine.Snapshot = SlateDeviceDataCollector.collect(context)
        ) {
            val appCtx = context.applicationContext
            CoroutineScope(Dispatchers.IO).launch {
                val db = SlateDatabase.getInstance(appCtx)
                val instance = db.widgetInstanceDao().get(appWidgetId)
                val draftPkg = instance?.widgetDraftId?.let { id ->
                    db.draftDao().getById(id)?.toWidgetPackage()
                } ?: db.draftDao().getAll().firstOrNull()?.toWidgetPackage()
                    ?: SlateStarterCatalog.starters.first()

                val options = appWidgetManager.getAppWidgetOptions(appWidgetId)
                val defaultSize = WidgetSize.fromKey(sizeKey)
                val density = appCtx.resources.displayMetrics.density
                val widthDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_WIDTH, defaultSize.widthDp)
                    .coerceAtLeast(defaultSize.widthDp)
                val heightDp = options.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, defaultSize.heightDp)
                    .coerceAtLeast(defaultSize.heightDp)
                val widthPx = (widthDp * density).toInt().coerceIn(120, 1080)
                val heightPx = (heightDp * density).toInt().coerceIn(120, 1080)

                if (!SlateWebViewSnapshotter.shouldRender("w-$appWidgetId", draftPkg, snapshot, sizeKey)) {
                    return@launch
                }
                val captured = SlateWebViewSnapshotter.captureBitmap(
                    context = appCtx,
                    pkg = draftPkg,
                    snapshot = snapshot,
                    widthPx = widthPx,
                    heightPx = heightPx,
                    darkMode = true
                ) ?: return@launch

                val finalBitmap = if (SlateHtmlRenderer.requestsBackdropBlur(draftPkg)) {
                    SlateWallpaperBlur.compositeFrostedBackdrop(appCtx, captured, 20f * density)
                } else {
                    captured
                }

                val rv = buildBaseRemoteViews(appCtx, appWidgetId, sizeKey, snapshot, draftPkg.manifest.name)
                rv.setViewVisibility(R.id.slate_widget_fallback, View.GONE)
                rv.setViewVisibility(R.id.slate_widget_bitmap, View.VISIBLE)
                rv.setImageViewBitmap(R.id.slate_widget_bitmap, finalBitmap)
                appWidgetManager.updateAppWidget(appWidgetId, rv)
            }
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
                ids.forEach { id ->
                    renderWebViewAsync(context, manager, id, sizeKey, snapshot)
                }
            }
        }

        private fun DraftEntity.toWidgetPackage(): SlateWidgetPackage {
            val manifest = runCatching {
                SlateZipCodec.json.decodeFromString<SlateManifest>(manifestJson)
            }.getOrElse { SlateManifest(id = id, name = name) }
            val schema = runCatching {
                SlateZipCodec.json.decodeFromString<SlateInputsSchema>(inputsJson)
            }.getOrDefault(SlateInputsSchema())
            val values = runCatching {
                SlateZipCodec.json.decodeFromString<Map<String, String>>(inputValuesJson)
            }.getOrDefault(emptyMap())
            return SlateWidgetPackage(
                manifest = manifest,
                html = html,
                css = css,
                js = js,
                inputsSchema = schema,
                inputValues = values,
                updatedAtMillis = updatedAtMillis,
                isPinned = isPinned,
                isFavorite = isFavorite
            )
        }
    }
}

class SlateWidgetProvider1x1 : BaseSlateWidgetProvider("1x1")
class SlateWidgetProvider2x1 : BaseSlateWidgetProvider("2x1")
class SlateWidgetProvider2x2 : BaseSlateWidgetProvider("2x2")
class SlateWidgetProvider4x1 : BaseSlateWidgetProvider("4x1")
class SlateWidgetProvider4x2 : BaseSlateWidgetProvider("4x2")
class SlateWidgetProvider4x4 : BaseSlateWidgetProvider("4x4")
