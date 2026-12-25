package com.example.data

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

enum class WeatherConditionKind {
    CLEAR,
    PARTLY_CLOUDY,
    CLOUDY,
    FOG,
    RAIN,
    THUNDER,
    SNOW
}

data class AmbientWeatherSnapshot(
    val latitude: Double = DEFAULT_LAT,
    val longitude: Double = DEFAULT_LON,
    val cityEn: String = "Dhaka",
    val temperatureC: Int = 26,
    val weatherCode: Int = 0,
    val isDay: Boolean = true,
    val sunriseIso: String = "",
    val sunsetIso: String = "",
    val fetchedAtMillis: Long = 0L,
    val isLive: Boolean = false
) {
    val kind: WeatherConditionKind
        get() = WeatherLocationService.classifyWmoCode(weatherCode)

    val isFresh: Boolean
        get() = isLive && (System.currentTimeMillis() - fetchedAtMillis) in 0L..CACHE_TTL_MS

    fun conditionLabel(isBn: Boolean): String = WeatherLocationService.conditionLabel(kind, isBn)

    fun cityLabel(isBn: Boolean): String = if (isBn) {
        WeatherLocationService.localizeCityBn(cityEn)
    } else {
        cityEn
    }

    /**
     * Evaluates true day/night from live sunrise/sunset when available, then Open-Meteo `is_day`,
     * and finally local wall clock (6 AM – 6 PM).
     */
    fun resolveIsDayNow(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val srMillis = parseLocalIsoMillis(sunriseIso)
        val ssMillis = parseLocalIsoMillis(sunsetIso)
        if (srMillis != null && ssMillis != null && ssMillis > srMillis) {
            return nowMillis in srMillis until ssMillis
        }
        if (isLive && (nowMillis - fetchedAtMillis) in 0L..(2 * 60 * 60 * 1000L)) {
            return isDay
        }
        val hour = Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.HOUR_OF_DAY)
        return hour in 6 until 18
    }

    private fun parseLocalIsoMillis(iso: String): Long? {
        if (iso.isBlank()) return null
        return runCatching {
            val clean = iso.trim().take(16) // yyyy-MM-ddTHH:mm
            val fmt = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
            fmt.parse(clean)?.time
        }.getOrNull()
    }

    fun toJsonString(): String = JSONObject().apply {
        put("lat", latitude)
        put("lon", longitude)
        put("cityEn", cityEn)
        put("tempC", temperatureC)
        put("code", weatherCode)
        put("isDay", isDay)
        put("sunriseIso", sunriseIso)
        put("sunsetIso", sunsetIso)
        put("fetchedAtMillis", fetchedAtMillis)
        put("isLive", isLive)
    }.toString()

    companion object {
        const val DEFAULT_LAT = 23.8103
        const val DEFAULT_LON = 90.4125
        const val CACHE_TTL_MS = 30L * 60L * 1000L // 30 minutes

        fun fromJsonString(raw: String?): AmbientWeatherSnapshot? {
            if (raw.isNullOrBlank()) return null
            return runCatching {
                val obj = JSONObject(raw)
                AmbientWeatherSnapshot(
                    latitude = obj.optDouble("lat", DEFAULT_LAT),
                    longitude = obj.optDouble("lon", DEFAULT_LON),
                    cityEn = obj.optString("cityEn", "Dhaka").ifBlank { "Dhaka" },
                    temperatureC = obj.optInt("tempC", 26),
                    weatherCode = obj.optInt("code", 0),
                    isDay = obj.optBoolean("isDay", true),
                    sunriseIso = obj.optString("sunriseIso", ""),
                    sunsetIso = obj.optString("sunsetIso", ""),
                    fetchedAtMillis = obj.optLong("fetchedAtMillis", 0L),
                    isLive = obj.optBoolean("isLive", false)
                )
            }.getOrNull()
        }
    }
}

object WeatherLocationService {
    private const val CONNECT_TIMEOUT_MS = 6000
    private const val READ_TIMEOUT_MS = 7000

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    fun toBanglaDigits(value: String): String = buildString(value.length) {
        value.forEach { ch ->
            if (ch in '0'..'9') append(banglaDigits[ch - '0']) else append(ch)
        }
    }

    fun formatCompactDate(isBn: Boolean, nowMillis: Long = System.currentTimeMillis()): String {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
        return if (isBn) {
            val weekdays = arrayOf("রবি", "সোম", "মঙ্গল", "বুধ", "বৃহঃ", "শুক্র", "শনি")
            val months = arrayOf(
                "জানু", "ফেব্রু", "মার্চ", "এপ্রিল", "মে", "জুন",
                "জুলাই", "আগস্ট", "সেপ্টে", "অক্টো", "নভে", "ডিসে"
            )
            val wd = weekdays[(cal.get(Calendar.DAY_OF_WEEK) - 1).coerceIn(0, 6)]
            val day = toBanglaDigits(cal.get(Calendar.DAY_OF_MONTH).toString())
            val mon = months[cal.get(Calendar.MONTH).coerceIn(0, 11)]
            "$wd, $day $mon"
        } else {
            SimpleDateFormat("EEE, d MMM", Locale.ENGLISH).format(Date(nowMillis))
        }
    }

    fun classifyWmoCode(code: Int): WeatherConditionKind = when (code) {
        0 -> WeatherConditionKind.CLEAR
        1, 2 -> WeatherConditionKind.PARTLY_CLOUDY
        3 -> WeatherConditionKind.CLOUDY
        45, 48 -> WeatherConditionKind.FOG
        51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82 -> WeatherConditionKind.RAIN
        71, 73, 75, 77, 85, 86 -> WeatherConditionKind.SNOW
        95, 96, 99 -> WeatherConditionKind.THUNDER
        else -> WeatherConditionKind.CLEAR
    }

    fun conditionLabel(kind: WeatherConditionKind, isBn: Boolean): String = if (isBn) {
        when (kind) {
            WeatherConditionKind.CLEAR -> "পরিষ্কার"
            WeatherConditionKind.PARTLY_CLOUDY -> "আংশিক মেঘলা"
            WeatherConditionKind.CLOUDY -> "মেঘলা"
            WeatherConditionKind.FOG -> "কুয়াশা"
            WeatherConditionKind.RAIN -> "বৃষ্টি"
            WeatherConditionKind.THUNDER -> "বজ্রবৃষ্টি"
            WeatherConditionKind.SNOW -> "তুষারপাত"
        }
    } else {
        when (kind) {
            WeatherConditionKind.CLEAR -> "Clear"
            WeatherConditionKind.PARTLY_CLOUDY -> "Partly Cloudy"
            WeatherConditionKind.CLOUDY -> "Cloudy"
            WeatherConditionKind.FOG -> "Foggy"
            WeatherConditionKind.RAIN -> "Rain"
            WeatherConditionKind.THUNDER -> "Storm"
            WeatherConditionKind.SNOW -> "Snow"
        }
    }

    private val cityBnMap = mapOf(
        "dhaka" to "ঢাকা",
        "chattogram" to "চট্টগ্রাম",
        "chittagong" to "চট্টগ্রাম",
        "sylhet" to "সিলেট",
        "rajshahi" to "রাজশাহী",
        "khulna" to "খুলনা",
        "barishal" to "বরিশাল",
        "barisal" to "বরিশাল",
        "rangpur" to "রংপুর",
        "mymensingh" to "ময়মনসিংহ",
        "cumilla" to "কুমিল্লা",
        "comilla" to "কুমিল্লা",
        "gazipur" to "গাজীপুর",
        "narayanganj" to "নারায়ণগঞ্জ",
        "cox's bazar" to "কক্সবাজার",
        "bogura" to "বগুড়া",
        "jessore" to "যশোর",
        "jashore" to "যশোর",
        "savar" to "সাভার"
    )

    fun localizeCityBn(cityEn: String): String {
        val key = cityEn.trim().lowercase(Locale.ENGLISH)
        return cityBnMap[key] ?: cityEn.trim().ifBlank { "ঢাকা" }
    }

    fun hasLocationPermission(context: Context): Boolean {
        val fine = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION)
        return fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED
    }

    suspend fun fetchLiveWeather(
        context: Context,
        fallback: AmbientWeatherSnapshot?
    ): AmbientWeatherSnapshot = withContext(Dispatchers.IO) {
        // 1. Try device last-known location if permission granted
        var lat: Double? = null
        var lon: Double? = null
        var cityFromIp: String? = null

        val deviceLoc = getBestLastKnownLocation(context)
        if (deviceLoc != null) {
            lat = deviceLoc.latitude
            lon = deviceLoc.longitude
        }

        // 2. Fallback to free IP-based geo lookup (no API key)
        if (lat == null || lon == null) {
            runCatching {
                val json = JSONObject(httpGet("https://get.geojs.io/v1/ip/geo.json"))
                val ipLat = json.optString("latitude").toDoubleOrNull()
                val ipLon = json.optString("longitude").toDoubleOrNull()
                val ipCity = json.optString("city").trim()
                if (ipLat != null && ipLon != null) {
                    lat = ipLat
                    lon = ipLon
                }
                if (ipCity.isNotEmpty()) cityFromIp = ipCity
            }
        }

        // 3. Final coordinate fallback: Dhaka
        val finalLat = lat ?: fallback?.latitude ?: AmbientWeatherSnapshot.DEFAULT_LAT
        val finalLon = lon ?: fallback?.longitude ?: AmbientWeatherSnapshot.DEFAULT_LON

        // 4. Reverse-geocode city name cleanly via BigDataCloud (free, keyless)
        var city = cityFromIp?.takeIf { it.isNotBlank() }
        if (city == null) {
            runCatching {
                val url =
                    "https://api.bigdatacloud.net/data/reverse-geocode-client?latitude=$finalLat&longitude=$finalLon&localityLanguage=en"
                val obj = JSONObject(httpGet(url))
                val resolved = obj.optString("city").ifBlank {
                    obj.optString("locality").ifBlank {
                        obj.optString("principalSubdivision")
                    }
                }.trim()
                if (resolved.isNotEmpty()) city = resolved
            }
        }
        val finalCity = city ?: fallback?.cityEn ?: "Dhaka"

        // 5. Fetch live weather + sunrise/sunset from Open-Meteo (free, keyless)
        val weatherResult = runCatching {
            val url =
                "https://api.open-meteo.com/v1/forecast?latitude=$finalLat&longitude=$finalLon" +
                    "&current=temperature_2m,weather_code,is_day&daily=sunrise,sunset&timezone=auto"
            val root = JSONObject(httpGet(url))
            val current = root.getJSONObject("current")
            val tempC = current.optDouble("temperature_2m", 26.0).roundToInt()
            val code = current.optInt("weather_code", 0)
            val isDay = current.optInt("is_day", 1) == 1
            val daily = root.optJSONObject("daily")
            val sunriseIso = daily?.optJSONArray("sunrise")?.optString(0).orEmpty()
            val sunsetIso = daily?.optJSONArray("sunset")?.optString(0).orEmpty()
            AmbientWeatherSnapshot(
                latitude = finalLat,
                longitude = finalLon,
                cityEn = finalCity,
                temperatureC = tempC,
                weatherCode = code,
                isDay = isDay,
                sunriseIso = sunriseIso,
                sunsetIso = sunsetIso,
                fetchedAtMillis = System.currentTimeMillis(),
                isLive = true
            )
        }

        weatherResult.getOrElse {
            fallback?.copy(cityEn = finalCity) ?: AmbientWeatherSnapshot(
                latitude = finalLat,
                longitude = finalLon,
                cityEn = finalCity,
                temperatureC = 26,
                weatherCode = 0,
                isDay = AmbientWeatherSnapshot().resolveIsDayNow(),
                fetchedAtMillis = System.currentTimeMillis(),
                isLive = false
            )
        }
    }

    @SuppressLint("MissingPermission")
    private fun getBestLastKnownLocation(context: Context): Location? {
        if (!hasLocationPermission(context)) return null
        return runCatching {
            val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
                ?: return@runCatching null
            val providers = listOf(
                LocationManager.GPS_PROVIDER,
                LocationManager.NETWORK_PROVIDER,
                LocationManager.PASSIVE_PROVIDER
            )
            providers.mapNotNull { provider ->
                runCatching {
                    if (lm.isProviderEnabled(provider)) lm.getLastKnownLocation(provider) else null
                }.getOrNull()
            }.maxByOrNull { it.time }
        }.getOrNull()
    }

    private fun httpGet(urlStr: String): String {
        val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Accept", "application/json")
            setRequestProperty("User-Agent", "BD-Bar-Council-Prep/1.0")
        }
        return try {
            val stream = if (conn.responseCode in 200..299) conn.inputStream else conn.errorStream
            if (stream == null) error("Empty HTTP response (${conn.responseCode})")
            BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).use { it.readText() }
        } finally {
            conn.disconnect()
        }
    }
}
