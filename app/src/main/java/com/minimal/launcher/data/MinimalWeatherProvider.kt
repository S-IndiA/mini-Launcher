package com.minimal.launcher.data

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.TimeZone
import kotlin.math.roundToInt

data class MinimalWeatherSummary(
    val displayText: String,
    val isLive: Boolean = false
)

/**
 * Privacy-friendly lightweight weather fetcher derived from device timezone city
 * via Open-Meteo (zero location permissions requested, cached locally for 30 minutes).
 */
object MinimalWeatherProvider {

    private const val PREFS = "minimal_weather_cache"
    private const val KEY_TEXT = "weather_text"
    private const val KEY_TIME = "weather_ts"
    private const val CACHE_TTL_MS = 30 * 60 * 1000L

    fun loadCached(context: Context): MinimalWeatherSummary {
        val prefs = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val cached = prefs.getString(KEY_TEXT, null)
        if (!cached.isNullOrBlank()) {
            return MinimalWeatherSummary(displayText = cached, isLive = true)
        }
        val city = resolveCityFromTimezone()
        return MinimalWeatherSummary(displayText = if (city.isNotEmpty()) "$city · Weather" else "Local Weather", isLive = false)
    }

    suspend fun refreshWeather(context: Context, force: Boolean = false): MinimalWeatherSummary =
        withContext(Dispatchers.IO) {
            val appCtx = context.applicationContext
            val prefs = appCtx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val now = System.currentTimeMillis()
            val prevText = prefs.getString(KEY_TEXT, null)
            val prevTs = prefs.getLong(KEY_TIME, 0L)
            if (!force && !prevText.isNullOrBlank() && (now - prevTs) < CACHE_TTL_MS) {
                return@withContext MinimalWeatherSummary(prevText, isLive = true)
            }

            val city = resolveCityFromTimezone().ifBlank { "London" }
            val fetched = fetchWeatherText(city)
            if (fetched != null) {
                prefs.edit().putString(KEY_TEXT, fetched).putLong(KEY_TIME, now).apply()
                MinimalWeatherSummary(fetched, isLive = true)
            } else if (!prevText.isNullOrBlank()) {
                MinimalWeatherSummary(prevText, isLive = true)
            } else {
                MinimalWeatherSummary(displayText = "$city · Clear", isLive = false)
            }
        }

    private fun resolveCityFromTimezone(): String {
        val rawId = TimeZone.getDefault().id
        val segment = rawId.substringAfterLast('/', rawId).replace('_', ' ').trim()
        return if (segment.equals("UTC", ignoreCase = true) || segment.equals("GMT", ignoreCase = true)) {
            ""
        } else {
            segment
        }
    }

    private fun fetchWeatherText(city: String): String? {
        return try {
            val geoUrl = "https://geocoding-api.open-meteo.com/v1/search?name=${Uri.encode(city)}&count=1&language=en&format=json"
            val geoJson = getJson(geoUrl) ?: return null
            val first = geoJson.optJSONArray("results")?.optJSONObject(0) ?: return null
            val lat = first.optDouble("latitude", Double.NaN)
            val lon = first.optDouble("longitude", Double.NaN)
            if (lat.isNaN() || lon.isNaN()) return null

            val weatherUrl =
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon&current=temperature_2m,weather_code"
            val weatherJson = getJson(weatherUrl) ?: return null
            val current = weatherJson.optJSONObject("current") ?: return null
            val tempC = current.optDouble("temperature_2m", Double.NaN)
            if (tempC.isNaN()) return null
            val code = current.optInt("weather_code", 0)
            val label = mapWeatherCode(code)
            "${tempC.roundToInt()}°C · $label"
        } catch (_: Exception) {
            null
        }
    }

    private fun getJson(urlStr: String): JSONObject? {
        var conn: HttpURLConnection? = null
        return try {
            conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 5000
                readTimeout = 5000
                setRequestProperty("User-Agent", "mini-Launcher")
            }
            if (conn.responseCode !in 200..299) return null
            val text = conn.inputStream.bufferedReader().use { it.readText() }
            JSONObject(text)
        } catch (_: Exception) {
            null
        } finally {
            conn?.disconnect()
        }
    }

    private fun mapWeatherCode(code: Int): String = when (code) {
        0 -> "Clear"
        1, 2 -> "Partly Cloudy"
        3 -> "Cloudy"
        45, 48 -> "Fog"
        51, 53, 55, 56, 57 -> "Drizzle"
        61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
        71, 73, 75, 77, 85, 86 -> "Snow"
        95, 96, 99 -> "Storm"
        else -> "Fair"
    }
}
