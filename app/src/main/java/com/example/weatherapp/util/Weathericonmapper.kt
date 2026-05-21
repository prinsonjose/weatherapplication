package com.example.weatherapp.util

import com.example.weatherapp.R

/**
 * Maps every OpenWeatherMap icon code to a local drawable.
 *
 * OWM icon codes:
 *  01d/01n  = clear sky
 *  02d/02n  = few clouds
 *  03d/03n  = scattered clouds
 *  04d/04n  = broken / overcast clouds
 *  09d/09n  = shower rain
 *  10d/10n  = rain
 *  11d/11n  = thunderstorm
 *  13d/13n  = snow
 *  50d/50n  = mist / smoke / haze / fog / dust / sand / ash / squall / tornado
 *
 * TIP: Instead of local drawables, you can also load the remote icon directly with Glide:
 *   val url = "https://openweathermap.org/img/wn/${iconCode}@2x.png"
 *   Glide.with(context).load(url).into(imageView)
 * That way you never need to manage local drawables for weather icons at all.
 */
object WeatherIconMapper {

    fun getIconRes(iconCode: String): Int = when (iconCode) {

        // ── Clear ─────────────────────────────────────────────────────────
        "01d"        -> R.drawable.ic_sunny
        "01n"        -> R.drawable.ic_clear_night

        // ── Few clouds ────────────────────────────────────────────────────
        "02d"        -> R.drawable.ic_partly_cloudy
        "02n"        -> R.drawable.ic_partly_cloudy_night

        // ── Scattered / broken / overcast clouds ──────────────────────────
        "03d", "03n",
        "04d", "04n" -> R.drawable.ic_cloudy

        // ── Shower rain ───────────────────────────────────────────────────
        "09d", "09n" -> R.drawable.ic_shower_rain

        // ── Rain ──────────────────────────────────────────────────────────
        "10d"        -> R.drawable.ic_rainy
        "10n"        -> R.drawable.ic_rainy_night

        // ── Thunderstorm ──────────────────────────────────────────────────
        "11d", "11n" -> R.drawable.ic_thunderstorm

        // ── Snow ──────────────────────────────────────────────────────────
        "13d", "13n" -> R.drawable.ic_snow

        // ── Atmosphere (mist / smoke / haze / fog / dust / sand / ash / squall / tornado)
        // OWM always sends "50d" or "50n" for ALL of these —
        // but the condition.id lets you differentiate if needed (701=mist, 741=fog, 761=dust …)
        "50d", "50n" -> R.drawable.ic_foggy

        // ── Fallback (covers any new code OWM might add) ──────────────────
        else         -> R.drawable.ic_partly_cloudy
    }

    /**
     * More granular: use the condition ID (from WeatherDesc.id) to pick
     * a specific icon when the "50x" group isn't detailed enough.
     * Call this *instead of* getIconRes when you have the id available.
     */
    fun getIconResById(conditionId: Int, isDay: Boolean): Int = when (conditionId) {

        // Thunderstorm group (2xx)
        in 200..232  -> R.drawable.ic_thunderstorm

        // Drizzle group (3xx)
        in 300..321  -> R.drawable.ic_shower_rain

        // Rain group (5xx)
        500          -> if (isDay) R.drawable.ic_rainy else R.drawable.ic_rainy_night
        in 501..504  -> R.drawable.ic_heavy_rain
        511          -> R.drawable.ic_snow          // freezing rain
        in 520..531  -> R.drawable.ic_shower_rain

        // Snow group (6xx)
        in 600..622  -> R.drawable.ic_snow

        // Atmosphere group (7xx)
        701, 741     -> R.drawable.ic_foggy          // mist, fog
        711          -> R.drawable.ic_foggy          // smoke
        721          -> R.drawable.ic_foggy          // haze  ← fixes Delhi blank icon
        731, 751,
        761, 762     -> R.drawable.ic_foggy          // dust, sand, ash
        771          -> R.drawable.ic_thunderstorm   // squall
        781          -> R.drawable.ic_thunderstorm   // tornado

        // Clear (8xx)
        800          -> if (isDay) R.drawable.ic_sunny else R.drawable.ic_clear_night

        // Clouds (8xx)
        801          -> if (isDay) R.drawable.ic_partly_cloudy else R.drawable.ic_partly_cloudy_night
        802          -> R.drawable.ic_partly_cloudy
        803, 804     -> R.drawable.ic_cloudy

        else         -> R.drawable.ic_partly_cloudy
    }

    /** Capitalise first letter of each word in the OWM description. */
    fun formatDescription(desc: String): String =
        desc.split(" ").joinToString(" ") { it.replaceFirstChar(Char::titlecase) }

    /** Convert wind degrees to compass abbreviation. */
    fun windDirection(deg: Int): String {
        val dirs = arrayOf("N", "NE", "E", "SE", "S", "SW", "W", "NW")
        return dirs[((deg + 22) / 45) % 8]
    }
}