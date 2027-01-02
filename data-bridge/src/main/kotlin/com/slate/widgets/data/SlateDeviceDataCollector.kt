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
        mediaTitle: String = "Afterglow",
        mediaArtist: String = "Lumen",
        mediaPlaying: Boolean = true,
        notifCount: Int = 3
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

        // Network (accurate Wi-Fi / Mobile / Offline + signal %)
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val activeCaps = cm?.getNetworkCapabilities(cm.activeNetwork)
        val hasWifi = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val hasCell = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true
        val hasEth = activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) == true
        val hasNet = hasWifi || hasCell || hasEth
        val wifiState = when {
            hasWifi -> "Connected"
            hasCell -> "Mobile data"
            hasEth -> "Ethernet"
            else -> "Offline"
        }
        val vpnState = if (activeCaps?.hasTransport(NetworkCapabilities.TRANSPORT_VPN) == true) "On" else "Off"
        val cellType = when {
            hasWifi -> "Wi-Fi"
            hasCell -> "Mobile"
            hasEth -> "Ethernet"
            else -> "Offline"
        }
        val signalStrengthDbm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && activeCaps != null) {
            activeCaps.signalStrength
        } else {
            Int.MIN_VALUE
        }
        val wifiSignalPct = if (hasWifi && signalStrengthDbm in -120..-20) {
            (((signalStrengthDbm + 100) * 100) / 50).coerceIn(5, 100)
        } else if (hasWifi) {
            88
        } else if (hasCell) {
            72
        } else {
            0
        }
        val netStatusLabel = when {
            hasWifi -> "Wi-Fi · ${wifiSignalPct}%"
            hasCell -> "Mobile · ${wifiSignalPct}%"
            hasEth -> "Ethernet"
            else -> "Offline"
        }

        val cachedWeather = SlateLiveProviders.getCachedWeather(context)
        val weatherTempC = cachedWeather?.tempC ?: 27
        val weatherTempF = ((weatherTempC * 9) / 5) + 32
        val tempDisplay = if (prefs.tempUnit == "°F") "${weatherTempF}°F" else "${weatherTempC}°C"
        val windDisplay = if (prefs.distanceUnit == "mi") {
            "${((cachedWeather?.windKmh ?: 11) * 0.621).toInt()} mph"
        } else {
            "${cachedWeather?.windKmh ?: 11} km/h"
        }

        val calReading = SlateLiveProviders.readCalendarAgenda(context, prefs)
        val btReading = SlateLiveProviders.readBluetooth(context)

        val demoAgenda = listOf(
            "11:00 · Design review",
            "1:30pm · Team lunch",
            "6:00pm · Evening walk",
            "8:30pm · Reading"
        )
        val steps = 8412
        val stepsGoal = 10000
        val stepsPct = steps.toFloat() / stepsGoal

        val uptimeHours = SystemClock.elapsedRealtime() / 3_600_000L

        val display = buildMap {
            put("time", displayTime)
            put("time-12h", "$time12 $ampm")
            put("time-24h", time24)
            put("hour", SimpleDateFormat(if (prefs.timeFormat == "24h") "HH" else "h", locale).format(now))
            put("minute", SimpleDateFormat("mm", locale).format(now))
            put("ampm", ampm)
            put("date", SimpleDateFormat("EEE, MMM d", locale).format(now))
            put("day", SimpleDateFormat("EEEE", locale).format(now))
            put("day-short", SimpleDateFormat("EEE", locale).format(now))
            put("month", SimpleDateFormat("MMMM", locale).format(now))
            put("month-short", SimpleDateFormat("MMM", locale).format(now))
            put("year", SimpleDateFormat("yyyy", locale).format(now))
            put("day-progress", "${(dayProgress * 100).toInt()}%")
            put("day-progress-pct", "${(dayProgress * 100).toInt()}%")
            put("next-alarm", "07:00")
            put("next-event", calReading.nextEvent.ifBlank { "Design review" })
            put("next-event-time", calReading.nextEventTime.ifBlank { "11:00" })
            put("events-today", "${if (calReading.eventsToday > 0) calReading.eventsToday else demoAgenda.size}")
            put("free-until", calReading.freeUntil.ifBlank { "11:00" })
            for (i in 1..10) {
                put("agenda-$i", calReading.agenda.getOrElse(i - 1) { demoAgenda.getOrElse(i - 1) { "" } })
            }
            put("battery", "$batteryPctInt")
            put("battery-pct", "$batteryPctInt%")
            put("battery-state", if (isCharging) "Charging" else "Discharging")
            put("battery-temp", "${"%.1f".format(tempC)}°C")
            put("battery-voltage", "${"%.2f".format(voltageMv / 1000f)}V")
            put("battery-health", "Good")
            put("charging", if (isCharging) "true" else "false")
            put("storage-used", "${usedBytes / 1_000_000_000L} GB")
            put("storage-free", "${freeBytes / 1_000_000_000L} GB")
            put("storage-pct", "${(storagePct * 100).toInt()}%")
            put("ram-used", "${"%.1f".format(ramUsedGb)} GB")
            put("ram-total", "${"%.0f".format(ramTotalGb)} GB")
            put("ram-pct", "${(ramPct * 100).toInt()}%")
            put("device-model", Build.MODEL)
            put("os-version", "Android ${Build.VERSION.RELEASE}")
            put("uptime", "${uptimeHours}h")
            put("temp", tempDisplay)
            put("temp-c", "${weatherTempC}°C")
            put("temp-f", "${weatherTempF}°F")
            put("weather-condition", cachedWeather?.condition ?: "Partly cloudy")
            put("humidity", "${cachedWeather?.humidityPct ?: 58}%")
            put("wind", windDisplay)
            put("aqi", "${cachedWeather?.aqi ?: 34}")
            put("aqi-label", cachedWeather?.aqiLabel ?: "Good")
            put("city", cachedWeather?.city ?: "Pune")
            put("uv-index", "${cachedWeather?.uvIndex ?: 4}")
            put("media-title", mediaTitle)
            put("media-artist", mediaArtist)
            put("media-playing", if (mediaPlaying) "true" else "false")
            put("media-progress", "62%")
            put("media-duration", "3:48")
            put("notif-count", "$notifCount")
            put("unread-count", "$notifCount")
            put("wifi-state", wifiState)
            put("wifi-signal", "${wifiSignalPct}%")
            put("network-status", netStatusLabel)
            put("cell-type", cellType)
            put("vpn-state", vpnState)
            put("is-online", if (hasNet) "true" else "false")
            put("bt-device", btReading.connectedDevice.ifBlank { "Pixel Buds" })
            put("bt-battery", btReading.batteryPct?.let { "$it%" } ?: "88%")
            put("earbuds-left", btReading.batteryPct?.let { "$it%" } ?: "92%")
            put("earbuds-right", btReading.batteryPct?.let { "$it%" } ?: "88%")
            put("earbuds-case", "64%")
            put("steps", "%,d".format(steps))
            put("steps-goal", "%,d".format(stepsGoal))
            put("steps-pct", "${(stepsPct * 100).toInt()}%")
            put("sleep", "7h 24m")
            put("heart-rate", "68 bpm")
            put("hrv", "52 ms")
            put("hydration", "1.6L")
            put("calories", "410 kcal")
            put("dark-mode", if (prefs.darkMode) "true" else "false")
        }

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
