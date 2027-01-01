package com.slate.widgets.data

import android.Manifest
import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.content.ContentUris
import android.content.Context
import android.content.pm.PackageManager
import android.location.LocationManager
import android.os.Build
import android.provider.CalendarContract
import androidx.core.content.ContextCompat
import com.slate.widgets.model.UserPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.net.URLEncoder
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

data class LiveWeatherReading(
    val tempC: Int = 27,
    val condition: String = "Partly cloudy",
    val humidityPct: Int = 58,
    val windKmh: Int = 11,
    val aqi: Int = 34,
    val aqiLabel: String = "Good",
    val uvIndex: Int = 4,
    val city: String = "Local",
    val fetchedAtMillis: Long = 0L
)

data class LiveCalendarReading(
    val nextEvent: String = "",
    val nextEventTime: String = "",
    val eventsToday: Int = 0,
    val freeUntil: String = "",
    val agenda: List<String> = emptyList()
)

data class LiveBluetoothReading(
    val connectedDevice: String = "",
    val batteryPct: Int? = null
)

/**
 * Live HTTPS Weather (Open-Meteo, no API key required), CalendarContract agenda,
 * and connected Bluetooth device + battery providers. Every provider is permission-gated
 * and falls back gracefully offline without crashing.
 */
object SlateLiveProviders {

    private const val PREFS_NAME = "slate_live_cache"
    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(12, TimeUnit.SECONDS)
        .build()

    fun getCachedWeather(context: Context): LiveWeatherReading? {
        val sp = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val ts = sp.getLong("weather_ts", 0L)
        if (ts == 0L) return null
        return LiveWeatherReading(
            tempC = sp.getInt("weather_temp_c", 27),
            condition = sp.getString("weather_cond", "Clear").orEmpty(),
            humidityPct = sp.getInt("weather_humidity", 55),
            windKmh = sp.getInt("weather_wind", 10),
            aqi = sp.getInt("weather_aqi", 32),
            aqiLabel = sp.getString("weather_aqi_label", "Good").orEmpty(),
            uvIndex = sp.getInt("weather_uv", 3),
            city = sp.getString("weather_city", "Local").orEmpty(),
            fetchedAtMillis = ts
        )
    }

    /** Fetches live HTTPS weather + AQI via Open-Meteo (zero API key needed) and caches locally. */
    suspend fun refreshWeather(
        context: Context,
        cityQuery: String? = null
    ): Result<LiveWeatherReading> = withContext(Dispatchers.IO) {
        runCatching {
            val (lat, lon, resolvedCity) = resolveCoordinates(context, cityQuery)
            val weatherUrl =
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,relative_humidity_2m,weather_code,wind_speed_10m&timezone=auto"
            val weatherJson = httpGetJson(weatherUrl)
            val current = weatherJson.getJSONObject("current")
            val tempC = current.optDouble("temperature_2m", 24.0).toInt()
            val humidity = current.optDouble("relative_humidity_2m", 55.0).toInt()
            val wind = current.optDouble("wind_speed_10m", 10.0).toInt()
            val code = current.optInt("weather_code", 0)
            val condition = wmoCodeToCondition(code)

            var aqi = 32
            var uv = 3
            runCatching {
                val aqiUrl =
                    "https://air-quality-api.open-meteo.com/v1/air-quality?latitude=$lat&longitude=$lon" +
                        "&current=us_aqi,uv_index"
                val aqiJson = httpGetJson(aqiUrl)
                val aqCur = aqiJson.getJSONObject("current")
                aqi = aqCur.optDouble("us_aqi", 32.0).toInt()
                uv = aqCur.optDouble("uv_index", 3.0).toInt()
            }

            val reading = LiveWeatherReading(
                tempC = tempC,
                condition = condition,
                humidityPct = humidity,
                windKmh = wind,
                aqi = aqi,
                aqiLabel = aqiToLabel(aqi),
                uvIndex = uv,
                city = resolvedCity,
                fetchedAtMillis = System.currentTimeMillis()
            )
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
                .putInt("weather_temp_c", reading.tempC)
                .putString("weather_cond", reading.condition)
                .putInt("weather_humidity", reading.humidityPct)
                .putInt("weather_wind", reading.windKmh)
                .putInt("weather_aqi", reading.aqi)
                .putString("weather_aqi_label", reading.aqiLabel)
                .putInt("weather_uv", reading.uvIndex)
                .putString("weather_city", reading.city)
                .putLong("weather_ts", reading.fetchedAtMillis)
                .apply()
            reading
        }
    }

    @SuppressLint("MissingPermission")
    private fun resolveCoordinates(context: Context, cityQuery: String?): Triple<Double, Double, String> {
        val cleanCity = cityQuery?.trim().orEmpty()
        if (cleanCity.isNotBlank() && !cleanCity.equals("Local", ignoreCase = true)) {
            runCatching {
                val encoded = URLEncoder.encode(cleanCity, "UTF-8")
                val geo = httpGetJson("https://geocoding-api.open-meteo.com/v1/search?name=$encoded&count=1")
                val results = geo.optJSONArray("results")
                if (results != null && results.length() > 0) {
                    val first = results.getJSONObject(0)
                    return Triple(
                        first.getDouble("latitude"),
                        first.getDouble("longitude"),
                        first.optString("name", cleanCity)
                    )
                }
            }
        }

        val hasCoarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val hasFine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (hasCoarse || hasFine) {
            runCatching {
                val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                val loc = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER, LocationManager.GPS_PROVIDER)
                    .mapNotNull { runCatching { lm?.getLastKnownLocation(it) }.getOrNull() }
                    .maxByOrNull { it.time }
                if (loc != null) {
                    return Triple(loc.latitude, loc.longitude, "Local")
                }
            }
        }

        // Default fallback coordinates (Bengaluru / India) if no location permission or city set
        return Triple(12.9716, 77.5946, "Local")
    }

    fun readCalendarAgenda(context: Context, prefs: UserPreferences): LiveCalendarReading {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CALENDAR
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) return LiveCalendarReading()

        return runCatching {
            val now = System.currentTimeMillis()
            val endOfDay = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 23)
                set(Calendar.MINUTE, 59)
                set(Calendar.SECOND, 59)
            }.timeInMillis

            val builder = CalendarContract.Instances.CONTENT_URI.buildUpon()
            ContentUris.appendId(builder, now)
            ContentUris.appendId(builder, endOfDay)

            val projection = arrayOf(
                CalendarContract.Instances.TITLE,
                CalendarContract.Instances.BEGIN
            )
            val timeFmt = SimpleDateFormat(if (prefs.timeFormat == "24h") "HH:mm" else "h:mm a", Locale.getDefault())
            val rows = mutableListOf<Pair<String, String>>()

            context.contentResolver.query(
                builder.build(),
                projection,
                null,
                null,
                "${CalendarContract.Instances.BEGIN} ASC"
            )?.use { cursor ->
                val titleIdx = cursor.getColumnIndex(CalendarContract.Instances.TITLE)
                val beginIdx = cursor.getColumnIndex(CalendarContract.Instances.BEGIN)
                while (cursor.moveToNext() && rows.size < 10) {
                    val title = if (titleIdx >= 0) cursor.getString(titleIdx).orEmpty() else ""
                    val begin = if (beginIdx >= 0) cursor.getLong(beginIdx) else now
                    if (title.isNotBlank()) {
                        rows += title to timeFmt.format(Date(begin))
                    }
                }
            }

            val first = rows.firstOrNull()
            LiveCalendarReading(
                nextEvent = first?.first.orEmpty(),
                nextEventTime = first?.second.orEmpty(),
                eventsToday = rows.size,
                freeUntil = first?.second.orEmpty(),
                agenda = rows.map { "${it.second} · ${it.first}" }
            )
        }.getOrDefault(LiveCalendarReading())
    }

    @SuppressLint("MissingPermission")
    fun readBluetooth(context: Context): LiveBluetoothReading {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.BLUETOOTH_CONNECT
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return LiveBluetoothReading()
        }
        return runCatching {
            val bm = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
                ?: return LiveBluetoothReading()
            val adapter: BluetoothAdapter = bm.adapter ?: return LiveBluetoothReading()
            if (!adapter.isEnabled) return LiveBluetoothReading()

            val connected = runCatching {
                bm.getConnectedDevices(BluetoothProfile.HEADSET) +
                    bm.getConnectedDevices(BluetoothProfile.A2DP)
            }.getOrDefault(emptyList())

            val device: BluetoothDevice = connected.firstOrNull()
                ?: adapter.bondedDevices?.firstOrNull { isDeviceConnected(it) }
                ?: return LiveBluetoothReading()

            val battery = runCatching {
                val method = device.javaClass.getMethod("getBatteryLevel")
                (method.invoke(device) as? Int)?.takeIf { it in 0..100 }
            }.getOrNull()

            LiveBluetoothReading(
                connectedDevice = device.name.orEmpty(),
                batteryPct = battery
            )
        }.getOrDefault(LiveBluetoothReading())
    }

    private fun isDeviceConnected(device: BluetoothDevice): Boolean = runCatching {
        val m = device.javaClass.getMethod("isConnected")
        m.invoke(device) as? Boolean ?: false
    }.getOrDefault(false)

    private fun httpGetJson(url: String): JSONObject {
        val req = Request.Builder().url(url).get().build()
        http.newCall(req).execute().use { res ->
            if (!res.isSuccessful) error("HTTP ${res.code}")
            return JSONObject(res.body?.string().orEmpty())
        }
    }

    private fun wmoCodeToCondition(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly cloudy"
        3 -> "Overcast"
        45, 48 -> "Foggy"
        51, 53, 55 -> "Drizzle"
        61, 63, 65 -> "Rain"
        71, 73, 75 -> "Snow"
        80, 81, 82 -> "Showers"
        95, 96, 99 -> "Thunderstorm"
        else -> "Fair"
    }

    private fun aqiToLabel(aqi: Int): String = when {
        aqi <= 50 -> "Good"
        aqi <= 100 -> "Moderate"
        aqi <= 150 -> "Sensitive"
        else -> "Poor"
    }
}
