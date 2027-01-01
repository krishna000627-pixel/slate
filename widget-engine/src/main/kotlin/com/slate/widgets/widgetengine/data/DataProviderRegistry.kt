package com.slate.widgets.widgetengine.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import com.slate.widgets.coremodel.WidgetManifest
import com.slate.widgets.databridge.SecretVault

class DataProviderRegistry(
    context: Context,
    private val secretVault: SecretVault
) {
    val webDataProvider = WebDataProvider(context, secretVault)

    private val timeProvider = TimeProvider(context)
    private val batteryProvider = BatteryProvider(context)
    private val weatherProvider = WeatherProvider(webDataProvider)
    private val mediaProvider = MediaProvider(context)
    private val connectivityProvider = ConnectivityProvider(context)
    private val healthProvider = HealthProvider(context)
    private val themeProvider = ThemeProvider(context)

    // Dynamic web tokens from configured RSS/API endpoints (instanceId -> tokens)
    private val configuredWebTokens = java.util.concurrent.ConcurrentHashMap<String, Map<String, String>>()

    fun gatherAll(permissions: List<String> = emptyList()): Map<String, String> {
        val base = mutableMapOf(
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
        configuredWebTokens.values.forEach { base.putAll(it) }
        return base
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
        else -> configuredWebTokens.values.firstNotNullOfOrNull { it[token] }
    }

    /**
     * Load web data for a widget instance.
     * Endpoints are stored in the Keystore vault under:
     *   feed_url:<instanceId>          -> RSS/Atom URL
     *   api_url:<instanceId>:<id>      -> JSON API URL
     * Secrets referenced as {{secret:key}} inside these URLs are substituted at fetch time.
     */
    suspend fun syncWebData(instanceId: String, manifest: WidgetManifest) {
        val tokens = mutableMapOf<String, String>()
        tokens.putAll(weatherProvider.fetchLive())

        secretVault.keys()
            .filter { it.startsWith("feed_url:$instanceId") }
            .forEach { key ->
                secretVault.get(key)?.let { url ->
                    val prefix = key.substringAfter("feed_url:$instanceId").ifEmpty { "rss" }.removePrefix(":")
                    val result = webDataProvider.fetchRss(url, prefix = prefix)
                    if (result.ok) tokens.putAll(result.tokens)
                }
            }

        secretVault.keys()
            .filter { it.startsWith("api_url:$instanceId:") }
            .forEach { key ->
                val id = key.substringAfter("api_url:$instanceId:")
                secretVault.get(key)?.let { url ->
                    val result = webDataProvider.fetchJson(url, prefix = "api.$id")
                    if (result.ok) tokens.putAll(result.tokens)
                }
            }

        configuredWebTokens[instanceId] = tokens
    }

    /** Fetch an arbitrary HTTPS API by endpoint URL (secret-substituted). */
    suspend fun fetchApi(instanceId: String, id: String, url: String): WebDataProvider.FetchResult {
        val result = webDataProvider.fetchJson(url, prefix = "api.$id")
        if (result.ok) {
            configuredWebTokens[instanceId] = configuredWebTokens[instanceId].orEmpty() + result.tokens
        }
        return result
    }

    /** Fetch an HTTPS RSS/Atom feed and expose rss-title-N, rss-link-N, etc. */
    suspend fun fetchRss(instanceId: String, url: String, prefix: String = "rss", maxItems: Int = 10): WebDataProvider.FetchResult {
        val result = webDataProvider.fetchRss(url, prefix = prefix, maxItems = maxItems)
        if (result.ok) {
            configuredWebTokens[instanceId] = configuredWebTokens[instanceId].orEmpty() + result.tokens
        }
        return result
    }

    fun putWebTokens(instanceId: String, tokens: Map<String, String>) {
        configuredWebTokens[instanceId] = tokens
    }

    fun clearWebTokens(instanceId: String) {
        configuredWebTokens.remove(instanceId)
    }

    // ---- Individual providers (permission-gated at runtime) ----

    class TimeProvider(private val context: Context) {
        fun currentTime(): String = java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault()).format(java.util.Date())
        fun currentDate(): String = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault()).format(java.util.Date())
    }

    class BatteryProvider(private val context: Context) {
        fun percent(): String {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
            val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
            return if (level >= 0 && scale > 0) "${(level * 100 / scale)}%" else "0%"
        }
        fun isCharging(): Boolean {
            val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            val status = intent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            return status == BatteryManager.BATTERY_STATUS_CHARGING || status == BatteryManager.BATTERY_STATUS_FULL
        }
    }

    /** HTTPS weather + AQI via Open-Meteo, with cache + offline fallback. */
    class WeatherProvider(private val web: WebDataProvider) {
        private val baseUrl = "https://api.open-meteo.com/v1/forecast?latitude=28.61&longitude=77.21&current=temperature_2m,relative_humidity_2m,weather_code&air_quality=us_aqi"

        fun currentWeather(): String = web.cachedFor(baseUrl)["weather.temperature_2m"]?.let { "${it}°C" } ?: "--"
        fun currentAqi(): String = web.cachedFor(baseUrl)["aqi.us_aqi"] ?: "--"

        suspend fun fetchLive(): Map<String, String> {
            val result = web.fetchJson(baseUrl, prefix = "weather")
            return result.tokens
        }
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
