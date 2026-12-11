package com.example.tarifdefterim.data

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.coroutines.resume
import kotlin.math.roundToInt

data class Weather(
    val temperature: Int,
    val code: Int,
    val isDay: Boolean,
    val city: String?,
)

/** Hava durumuna göre ne pişirileceği önerisi. */
data class WeatherSuggestion(val message: String, val category: Category)

object WeatherService {

    /**
     * Konumdan hava durumunu getirir. Konum yalnızca şehir düzeyine yuvarlanıp
     * ücretsiz Open-Meteo servisine gönderilir; hiçbir yerde saklanmaz.
     */
    suspend fun fetch(context: Context): Result<Weather> = runCatching {
        val location = currentLocation(context) ?: error("Konum bulunamadı")
        val lat = "%.2f".format(Locale.US, location.latitude)
        val lon = "%.2f".format(Locale.US, location.longitude)
        val json = withContext(Dispatchers.IO) {
            val url = URL(
                "https://api.open-meteo.com/v1/forecast?latitude=$lat&longitude=$lon" +
                    "&current=temperature_2m,weather_code,is_day&timezone=auto",
            )
            val conn = url.openConnection() as HttpURLConnection
            conn.connectTimeout = 10_000
            conn.readTimeout = 10_000
            try {
                conn.inputStream.use { it.readBytes().decodeToString() }
            } finally {
                conn.disconnect()
            }
        }
        val current = JSONObject(json).getJSONObject("current")
        Weather(
            temperature = current.getDouble("temperature_2m").roundToInt(),
            code = current.getInt("weather_code"),
            isDay = current.optInt("is_day", 1) == 1,
            city = cityName(context, location),
        )
    }

    @SuppressLint("MissingPermission") // izin ekranda istenip verildikten sonra çağrılır
    private suspend fun currentLocation(context: Context): Location? {
        val lm = context.getSystemService(LocationManager::class.java) ?: return null
        val providers = listOf(LocationManager.NETWORK_PROVIDER, LocationManager.PASSIVE_PROVIDER)
            .filter { runCatching { lm.isProviderEnabled(it) }.getOrDefault(false) }
        val lastKnown = providers.mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }
            .maxByOrNull { it.time }
        // Son üç saat içindeki konum hava durumu için yeterli.
        if (lastKnown != null && System.currentTimeMillis() - lastKnown.time < 3 * 60 * 60 * 1000L) return lastKnown
        if (LocationManager.NETWORK_PROVIDER !in providers || Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return lastKnown

        val fresh = withTimeoutOrNull(10_000) {
            suspendCancellableCoroutine<Location?> { cont ->
                val signal = CancellationSignal()
                lm.getCurrentLocation(
                    LocationManager.NETWORK_PROVIDER,
                    signal,
                    ContextCompat.getMainExecutor(context),
                ) { loc -> if (cont.isActive) cont.resume(loc) }
                cont.invokeOnCancellation { signal.cancel() }
            }
        }
        return fresh ?: lastKnown
    }

    @Suppress("DEPRECATION")
    private suspend fun cityName(context: Context, location: Location): String? = withContext(Dispatchers.IO) {
        runCatching {
            Geocoder(context, Locale.forLanguageTag("tr"))
                .getFromLocation(location.latitude, location.longitude, 1)
                ?.firstOrNull()
                ?.let { it.adminArea ?: it.locality ?: it.subAdminArea }
        }.getOrNull()
    }

    fun emoji(w: Weather): String = when (w.code) {
        0 -> if (w.isDay) "☀️" else "🌙"
        1, 2 -> if (w.isDay) "⛅" else "☁️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        in 51..57 -> "🌦️"
        in 61..67, in 80..82 -> "🌧️"
        in 71..77, 85, 86 -> "❄️"
        in 95..99 -> "⛈️"
        else -> "🌤️"
    }

    fun description(code: Int): String = when (code) {
        0 -> "Açık"
        1 -> "Az bulutlu"
        2 -> "Parçalı bulutlu"
        3 -> "Kapalı"
        45, 48 -> "Sisli"
        in 51..57 -> "Çiseliyor"
        in 61..67 -> "Yağmurlu"
        in 71..77 -> "Karlı"
        in 80..82 -> "Sağanak"
        85, 86 -> "Kar sağanağı"
        in 95..99 -> "Fırtına"
        else -> ""
    }

    fun suggest(w: Weather): WeatherSuggestion {
        val rainy = w.code in 51..67 || w.code in 80..82 || w.code in 95..99
        val snowy = w.code in 71..77 || w.code == 85 || w.code == 86
        return when {
            snowy -> WeatherSuggestion("Kar yağıyor! Sıcacık bir çorbanın tam zamanı.", Category.SOUP)
            rainy && w.temperature < 18 -> WeatherSuggestion("Yağmurlu bir gün. Bir kâse çorba içini ısıtır.", Category.SOUP)
            rainy -> WeatherSuggestion("Yağmur var; evde güzel bir tatlı yapılır.", Category.DESSERT)
            w.temperature < 8 -> WeatherSuggestion("Hava soğuk, çorba yapılır! Yanına sıcak bir içecek de iyi gider.", Category.SOUP)
            w.temperature < 16 -> WeatherSuggestion("Serin bir gün. Doyurucu bir akşam yemeği tam yerinde olur.", Category.DINNER)
            w.temperature < 24 -> WeatherSuggestion("Hava çok güzel. Hafif bir öğle yemeği hazırlayabilirsin.", Category.LUNCH)
            w.temperature < 30 -> WeatherSuggestion("Sıcak bir gün. Hafif atıştırmalıklar iyi gider.", Category.SNACK)
            else -> WeatherSuggestion("Çok sıcak! Serinletici bir içecek yapılır.", Category.DRINK)
        }
    }
}
