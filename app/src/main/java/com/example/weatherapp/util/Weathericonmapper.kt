package com.example.weatherapp.util

import com.example.weatherapp.R

/**
 * Maps an OpenWeatherMap icon code (e.g. "01d", "09n") to a local drawable resource.
 * Full icon list: https://openweathermap.org/weather-conditions
 *
 * Alternatively, load the remote URL with Glide:
 *   Glide.with(context).load(String.format(WeatherApiService.ICON_URL, iconCode)).into(imageView)
 */
object WeatherIconMapper {

    fun getIconRes(iconCode: String): Int = when (iconCode) {
        "01d", "01n"             -> R.drawable.ic_sunny          // clear sky
        "02d", "02n"             -> R.drawable.ic_partly_cloudy  // few clouds
        "03d", "03n",
        "04d", "04n"             -> R.drawable.ic_cloudy         // scattered / broken clouds
        "09d", "09n",
        "10d", "10n"             -> R.drawable.ic_rainy          // shower / rain
        "11d", "11n"             -> R.drawable.ic_thunderstorm   // thunderstorm
        "13d", "13n"             -> R.drawable.ic_snow           // snow
        "50d", "50n"             -> R.drawable.ic_foggy          // mist / fog
        else                     -> R.drawable.ic_partly_cloudy  // fallback
    }

    // Human-readable condition from the OWM description string
    fun formatDescription(desc: String): String =
        desc.split(" ").joinToString(" ") { it.replaceFirstChar(Char::titlecase) }

    // Wind direction in compass letters from degrees
    fun windDirection(deg: Int): String {
        val dirs = arrayOf("N","NE","E","SE","S","SW","W","NW")
        return dirs[((deg + 22) / 45) % 8]
    }
}