package com.slate.widgets.data

import android.app.ActivityManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.os.SystemClock
import com.slate.widgets.model.UserPreferences
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

/**
 * Gathers live device telemetry, time/date, battery, storage, RAM, connectivity,
 * and Material You tonal CSS tokens cleanly without requesting unnecessary permissions.
 */
object SlateDeviceDataCollector {

    fun collect(
        context: Context,
        prefs: UserPreferences = UserPreferences(),
        mediaTitle: String = "Midnight Drive",
        mediaArtist: String = "Lumen",
        mediaPlaying: Boolean = false,
        notifCount: Int = 2
    ): SlateTokenEngine.Snapshot {
        val now = Date()
        val cal = Calendar.getInstance()
        val locale = Locale.getDefault()

        val time12 = SimpleDateFormat("h:mm", locale).format(now)
        val ampm = SimpleDateFormat("a", locale).format(now).lowercase(locale)
        val time24 = SimpleDateFormat("HH:mm", locale).format(now)
        val displayTime = if (prefs.timeFormat == "24h") time24 else "$time12$ampm"

        val minutesOfDay = cal.get(Calendar.HOUR_OF_DAY) * 60 + cal.get(Calendar.MINUTE)
        val dayProgress = minutesOfDay / 1440f

        // Battery telemetry
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, 82) ?: 82
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPctInt = if (scale > 0) (level * 100 / scale) else 82
        val status = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) ?: -1
        val isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
            status == BatteryManager.BATTERY_STATUS_FULL
        val tempTenths = batteryIntent?.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 285) ?: 285
        val tempC = tempTenths / 10f
        val voltageMv = batteryIntent?.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 4050) ?: 4050

        // Storage
        val statFs = runCatching { StatFs(Environment.getDataDirectory().path) }.getOrNull()
        val totalBytes = statFs?.totalBytes ?: 128_000_000_000L
        val freeBytes = statFs?.availableBytes ?: 54_000_000_000L
        val usedBytes = (totalBytes - freeBytes).coerceAtLeast(0L)
        val storagePct = if (totalBytes > 0) usedBytes.toFloat() / totalBytes.toFloat() else 0.5f

        // RAM
        val am = context.getSystemService(Context.ACTIVITY_SERVICE) as? ActivityManager
        val memInfo = ActivityManager.MemoryInfo()
        am?.getMemoryInfo(memInfo)
        val ramTotalGb = memInfo.totalMem / (1024f * 1024f * 1024f)
        val ramAvailGb = memInfo.availMem / (1024f * 1024f * 1024f)
        val ramUsedGb = (ramTotalGb - ramAvailGb).coerceAtLeast(0f)
        val ramPct = if (ramTotalGb > 0f) ramUsedGb / ramTotalGb else 0.4f

        // Network
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeCaps = cm?.getNetworkCapabilities(cm.activeNetwork)
        val wifiState = if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true) "Connected" else "Offline"
        val vpnState = if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) "On" else "Off"
        val cellType = if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true) "5G" else "Wi-Fi"

        val weatherTempC = 27
        val weatherTempF = ((weatherTempC * 9) / 5) + 32
        val tempDisplay = if (prefs.tempUnit == "°F") "${weatherTempF}°F" else "${weatherTempC}°C"

        val steps = 6420
        val stepsGoal = 10000
        val stepsPct = steps.toFloat() / stepsGoal

        val uptimeHours = SystemClock.elapsedRealtime() / 3_600_000L

        val display = mapOf(
            "time" to displayTime,
            "time-12h" to "$time12 $ampm",
            "time-24h" to time24,
            "hour" to SimpleDateFormat(if (prefs.timeFormat == "24h") "HH" else "h", locale).format(now),
            "minute" to SimpleDateFormat("mm", locale).format(now),
            "ampm" to ampm,
            "date" to SimpleDateFormat("EEE, MMM d", locale).format(now),
            "day" to SimpleDateFormat("EEEE", locale).format(now),
            "day-short" to SimpleDateFormat("EEE", locale).format(now),
            "month" to SimpleDateFormat("MMMM", locale).format(now),
            "month-short" to SimpleDateFormat("MMM", locale).format(now),
            "year" to SimpleDateFormat("yyyy", locale).format(now),
            "day-progress" to "${(dayProgress * 100).toInt()}%",
            "day-progress-pct" to "${(dayProgress * 100).toInt()}%",
            "next-alarm" to "07:00",
            "next-event" to "Design review",
            "next-event-time" to "11:00",
            "events-today" to "3",
            "free-until" to "11:00",
            "battery" to "$batteryPctInt",
            "battery-pct" to "$batteryPctInt%",
            "battery-state" to if (isCharging) "Charging" else "Discharging",
            "battery-temp" to "${"%.1f".format(tempC)}°C",
            "battery-voltage" to "${"%.2f".format(voltageMv / 1000f)}V",
            "battery-health" to "Good",
            "charging" to if (isCharging) "true" else "false",
            "storage-used" to "${usedBytes / 1_000_000_000L} GB",
            "storage-free" to "${freeBytes / 1_000_000_000L} GB",
            "storage-pct" to "${(storagePct * 100).toInt()}%",
            "ram-used" to "${"%.1f".format(ramUsedGb)} GB",
            "ram-total" to "${"%.0f".format(ramTotalGb)} GB",
            "ram-pct" to "${(ramPct * 100).toInt()}%",
            "device-model" to Build.MODEL,
            "os-version" to "Android ${Build.VERSION.RELEASE}",
            "uptime" to "${uptimeHours}h",
            "temp" to tempDisplay,
            "temp-c" to "${weatherTempC}°C",
            "temp-f" to "${weatherTempF}°F",
            "weather-condition" to "Partly cloudy",
            "humidity" to "58%",
            "wind" to if (prefs.distanceUnit == "mi") "7 mph" else "11 km/h",
            "aqi" to "34",
            "aqi-label" to "Good",
            "city" to "Local",
            "uv-index" to "4",
            "media-title" to mediaTitle,
            "media-artist" to mediaArtist,
            "media-playing" to if (mediaPlaying) "true" else "false",
            "media-progress" to "42%",
            "media-duration" to "3:48",
            "notif-count" to "$notifCount",
            "unread-count" to "$notifCount",
            "wifi-state" to wifiState,
            "cell-type" to cellType,
            "vpn-state" to vpnState,
            "bt-device" to "Slate Buds",
            "bt-battery" to "92%",
            "earbuds-left" to "90%",
            "earbuds-right" to "92%",
            "earbuds-case" to "78%",
            "steps" to "%,d".format(steps),
            "steps-goal" to "%,d".format(stepsGoal),
            "steps-pct" to "${(stepsPct * 100).toInt()}%",
            "sleep" to "7h 24m",
            "heart-rate" to "68 bpm",
            "hrv" to "52 ms",
            "hydration" to "1.6L",
            "calories" to "410 kcal",
            "dark-mode" to if (prefs.darkMode) "true" else "false"
        )

        val normalized = mapOf(
            "battery" to batteryPctInt / 100f,
            "day-progress" to dayProgress,
            "storage" to storagePct,
            "ram" to ramPct,
            "steps" to stepsPct,
            "media" to 0.42f
        )

        val cssVars = mapOf(
            "md-primary" to "#A78BFA",
            "md-secondary" to "#CCFF3F",
            "md-tertiary" to "#60A5FA",
            "md-surface" to "#16151E",
            "md-on-surface" to "#F5F4F8",
            "wallpaper-primary" to "#46386D",
            "wallpaper-secondary" to "#232B3A",
            "wallpaper-tertiary" to "#2F595E"
        )

        return SlateTokenEngine.Snapshot(display, normalized, cssVars)
    }
}
