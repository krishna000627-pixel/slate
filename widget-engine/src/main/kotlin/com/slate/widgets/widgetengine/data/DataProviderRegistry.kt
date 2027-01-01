package com.slate.widgets.widgetengine.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.slate.widgets.databridge.SecretVault

class DataProviderRegistry(
    context: Context,
    secretVault: SecretVault
) {
    private val timeProvider = TimeProvider(context)
    private val batteryProvider = BatteryProvider(context)
    private val weatherProvider = WeatherProvider(context, secretVault)
    private val mediaProvider = MediaProvider(context)
    private val connectivityProvider = ConnectivityProvider(context)
    private val healthProvider = HealthProvider(context)
    private val themeProvider = ThemeProvider(context)

    fun gatherAll(): Map<String, String> {
        return mapOf(
            "time" to timeProvider.currentTime(),
            "date" to timeProvider.currentDate(),
            "battery-pct" to batteryProvider.percent(),
            "charging" to batteryProvider.isCharging().toString(),
            "weather" to weatherProvider.currentWeather(),
            "aqi" to weatherProvider.currentAqi(),
            "now-playing" to mediaProvider.nowPlaying(),
            "unread-count" to mediaProvider.unreadCount().toString(),
            "wifi" to connectivityProvider.wifiSsid(),
            "signal" to connectivityProvider.signalBars(),
            "theme-dark" to themeProvider.isDark().toString()
        )
    }

    fun resolve(token: String): String? = when {
        token.startsWith("battery") -> batteryProvider.percent()
        token.startsWith("time") -> timeProvider.currentTime()
        token.startsWith("date") -> timeProvider.currentDate()
        token.startsWith("weather") -> weatherProvider.currentWeather()
        token.startsWith("aqi") -> weatherProvider.currentAqi()
        token.startsWith("media") || token.startsWith("now-playing") -> mediaProvider.nowPlaying()
        token.startsWith("unread") -> mediaProvider.unreadCount().toString()
        token.startsWith("wifi") -> connectivityProvider.wifiSsid()
        token.startsWith("signal") -> connectivityProvider.signalBars()
        token.startsWith("theme") -> themeProvider.isDark().toString()
        else -> null
    }

    // ---- Individual providers (permission-gated at runtime) ----

    class TimeProvider(private val context: Context) {
        fun currentTime(): String = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        fun currentDate(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    }

    class BatteryProvider(private val context: Context) {
        fun percent(): String {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            return if (level >= 0 && scale > 0) "${(level * 100 / scale)}%" else "0%"
        }
        fun isCharging(): Boolean {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        }
    }

    class WeatherProvider(context: Context, secretVault: SecretVault) {
        private val secretVault = secretVault
        fun currentWeather(): String = "--"
        fun currentAqi(): String = "--"
    }

    class MediaProvider(private val context: Context) {
        fun nowPlaying(): String = ""
        fun unreadCount(): Int = 0
    }

    class ConnectivityProvider(private val context: Context) {
        fun wifiSsid(): String = ""
        fun signalBars(): String = ""
    }

    class HealthProvider(private val context: Context) {
        fun steps(): String = ""
    }

    class ThemeProvider(private val context: Context) {
        fun isDark(): Boolean =
            (context.resources.configuration.uiMode and android.content.res.Configuration.UI_MODE_NIGHT_MASK) ==
                android.content.res.Configuration.UI_MODE_NIGHT_YES
    }
}
