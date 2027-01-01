package com.slate.widgets.services.actions

import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import com.slate.widgets.coreconfig.BrandConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class SlateActionService : Service() {

    override fun onCreate() {
        super.onCreate()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        intent?.let { handleAction(it) }
        return START_NOT_STICKY
    }

    override fun onBind(intent: Intent): IBinder? = null

    private fun handleAction(intent: Intent) {
        val action = intent.action ?: return
        when {
            action == BrandConfig.ACTION_WIDGET_TAP -> {
                val tapTarget = intent.getStringExtra(BrandConfig.EXTRA_TAP_TARGET_ID) ?: return
                val widgetAction = intent.getStringExtra(BrandConfig.EXTRA_ACTION) ?: return
                val instanceId = intent.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID) ?: return
                dispatchTap(instanceId, tapTarget, widgetAction)
            }
            action == BrandConfig.ACTION_REFRESH_WIDGET -> {
                val instanceId = intent.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID)
                if (instanceId != null) {
                    com.slate.widgets.services.sync.SlateDataSyncService.enqueueRefresh(this, instanceId)
                }
            }
        }
    }

    private fun dispatchTap(instanceId: String, tapTargetId: String, action: String) {
        when {
            action.startsWith("refresh") -> {
                com.slate.widgets.services.sync.SlateDataSyncService.enqueueRefresh(this, instanceId)
            }
            action.startsWith("open-url:") -> {
                val url = action.removePrefix("open-url:")
                val intent = Intent(Intent.ACTION_VIEW).apply {
                    data = android.net.Uri.parse(url)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                }
                startActivity(intent)
            }
            action.startsWith("open-app:") -> {
                val pkg = action.removePrefix("open-app:")
                val pm = packageManager
                val launchIntent = pm.getLaunchIntentForPackage(pkg) ?: return
                launchIntent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
                startActivity(launchIntent)
            }
            action.startsWith("text-input:") -> {
                val inputName = action.removePrefix("text-input:")
                val intent = Intent(this, com.slate.widgets.services.ui.SlateQuickInputActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
                    putExtra(BrandConfig.EXTRA_INPUT_KEY, inputName)
                }
                startActivity(intent)
            }
            action.startsWith("broadcast:") -> {
                val broadcastAction = action.removePrefix("broadcast:")
                sendBroadcast(Intent(broadcastAction))
            }
            action.startsWith("api:") -> {
                val apiId = action.removePrefix("api:")
                val vault = com.slate.widgets.databridge.SecretVault(this)
                val url = vault.get("api_url:$instanceId:$apiId")
                if (url != null) {
                    kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
                        val registry = com.slate.widgets.widgetengine.data.DataProviderRegistry(applicationContext, vault)
                        val result = registry.fetchApi(instanceId, apiId, url)
                        withContext(kotlinx.coroutines.Dispatchers.Main) {
                            sendBroadcast(Intent(BrandConfig.ACTION_REFRESH_WIDGET).apply {
                                putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
                                putExtra("slate_api_ok", result.ok)
                                putExtra("slate_api_cached", result.cached)
                            })
                        }
                    }
                }
            }
            action.startsWith("play-pause") -> {
                // Media control via media session
            }
            action.startsWith("timer-") -> {
                // Timer control
            }
            action.startsWith("tone:") -> {
                // Tone/haptic
            }
        }
    }

    companion object {
        fun routeTap(
            context: Context,
            instanceId: String,
            tapTargetId: String,
            action: String
        ) {
            val intent = Intent(context, SlateActionService::class.java)
            intent.action = BrandConfig.ACTION_WIDGET_TAP
            intent.putExtra(BrandConfig.EXTRA_INSTANCE_ID, instanceId)
            intent.putExtra(BrandConfig.EXTRA_TAP_TARGET_ID, tapTargetId)
            intent.putExtra(BrandConfig.EXTRA_ACTION, action)
            context.startService(intent)
        }
    }
}
