package com.slate.widgets.services.receivers

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.slate.widgets.coreconfig.BrandConfig

class SlateActionReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        when {
            action == BrandConfig.ACTION_WIDGET_TAP -> {
                val instanceId = intent.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID) ?: return
                val tapTargetId = intent.getStringExtra(BrandConfig.EXTRA_TAP_TARGET_ID) ?: return
                val widgetAction = intent.getStringExtra(BrandConfig.EXTRA_ACTION) ?: return
                com.slate.widgets.services.actions.SlateActionService.routeTap(
                    context, instanceId, tapTargetId, widgetAction
                )
            }
            action == BrandConfig.ACTION_REFRESH_WIDGET -> {
                val instanceId = intent.getStringExtra(BrandConfig.EXTRA_INSTANCE_ID)
                if (instanceId != null) {
                    com.slate.widgets.services.sync.SlateDataSyncService.enqueueRefresh(context, instanceId)
                }
            }
            action == "android.intent.action.BOOT_COMPLETED" -> {
                // Reschedule periodic refreshes after boot
            }
        }
    }
}
