package com.slate.widgets.services

import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.Uri
import android.view.KeyEvent
import com.slate.widgets.data.SlateDatabase
import com.slate.widgets.data.WidgetInstanceEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Deterministic tap action router for home screen widgets.
 * Handles built-in actions, shortcuts, media controls, quick input, and cross-widget broadcasts.
 */
class SlateActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action == ACTION_PIN_SUCCESS) {
            val appWidgetId = intent.getIntExtra(
                AppWidgetManager.EXTRA_APPWIDGET_ID,
                AppWidgetManager.INVALID_APPWIDGET_ID
            )
            val draftId = intent.getStringExtra(EXTRA_WIDGET_ID).orEmpty()
            val sizeKey = intent.getStringExtra(EXTRA_SIZE_KEY).orEmpty().ifBlank { "4x2" }
            if (appWidgetId != AppWidgetManager.INVALID_APPWIDGET_ID && draftId.isNotBlank()) {
                val pending = goAsync()
                CoroutineScope(Dispatchers.IO).launch {
                    runCatching {
                        val db = SlateDatabase.getInstance(context.applicationContext)
                        db.widgetInstanceDao().upsert(WidgetInstanceEntity(appWidgetId, draftId, sizeKey))
                        db.draftDao().setPinned(draftId, true)
                        val mgr = AppWidgetManager.getInstance(context.applicationContext)
                        BaseSlateWidgetProvider.renderWebViewAsync(context.applicationContext, mgr, appWidgetId, sizeKey)
                    }
                    pending.finish()
                }
            }
            return
        }

        if (intent.action != ACTION_SLATE_TAP) return
        val cmd = intent.getStringExtra(EXTRA_COMMAND)?.trim() ?: return

        when {
            cmd == "block-open" -> Unit
            cmd == "refresh" -> BaseSlateWidgetProvider.refreshAll(context)
            cmd == "play-pause" -> dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE)
            cmd == "next" -> dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_NEXT)
            cmd == "previous" -> dispatchMediaKey(context, KeyEvent.KEYCODE_MEDIA_PREVIOUS)
            cmd == "torch" -> toggleTorch(context)
            cmd == "open-url" -> {
                val url = intent.getStringExtra(EXTRA_URL).orEmpty()
                if (url.startsWith("https://")) {
                    context.startActivity(
                        Intent(Intent.ACTION_VIEW, Uri.parse(url))
                            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    )
                }
            }
            cmd.startsWith("open-app:") -> {
                val pkg = cmd.removePrefix("open-app:")
                context.packageManager.getLaunchIntentForPackage(pkg)?.let { launch ->
                    context.startActivity(launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
                }
            }
            cmd.startsWith("text-input:") -> {
                val key = cmd.removePrefix("text-input:")
                val widgetId = intent.getStringExtra(EXTRA_WIDGET_ID).orEmpty()
                context.startActivity(
                    Intent(context, SlateQuickInputActivity::class.java).apply {
                        putExtra(SlateQuickInputActivity.EXTRA_INPUT_KEY, key)
                        putExtra(SlateQuickInputActivity.EXTRA_WIDGET_ID, widgetId)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
            }
            cmd.startsWith("broadcast:") -> {
                val customAction = cmd.removePrefix("broadcast:")
                context.sendBroadcast(Intent(customAction))
                BaseSlateWidgetProvider.refreshAll(context)
            }
        }
    }

    private fun dispatchMediaKey(context: Context, keyCode: Int) {
        val audio = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager ?: return
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        audio.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
    }

    private fun toggleTorch(context: Context) {
        runCatching {
            val cam = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager ?: return
            val cameraId = cam.cameraIdList.firstOrNull() ?: return
            torchEnabled = !torchEnabled
            cam.setTorchMode(cameraId, torchEnabled)
        }
    }

    companion object {
        const val ACTION_SLATE_TAP = "com.slate.widgets.action.TAP"
        const val ACTION_PIN_SUCCESS = "com.slate.widgets.action.PIN_SUCCESS"
        const val EXTRA_COMMAND = "slate_command"
        const val EXTRA_URL = "slate_url"
        const val EXTRA_WIDGET_ID = "slate_widget_id"
        const val EXTRA_SIZE_KEY = "slate_size_key"
        @Volatile private var torchEnabled = false
    }
}
