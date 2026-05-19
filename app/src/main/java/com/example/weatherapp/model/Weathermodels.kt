package com.example.weatherapp.model

import com.google.gson.annotations.SerializedName

// ─── Current weather ───────────────────────────────────────────────────────

data class WeatherResponse(
    val name: String,                   // city name
    val main: Main,
    val weather: List<WeatherDesc>,
    val wind: Wind,
    val sys: Sys,
    val visibility: Int,
    val dt: Long                        // Unix timestamp
)

data class Main(
    val temp: Double,
    @SerializedName("feels_like")  val feelsLike: Double,
    val humidity: Int,
    @SerializedName("temp_min")    val tempMin: Double,
    @SerializedName("temp_max")    val tempMax: Double,
    val pressure: Int
)

data class WeatherDesc(
    val id: Int,
    val main: String,                   // e.g. "Clouds"
    val description: String,            // e.g. "partly cloudy"
    val icon: String                    // e.g. "02d"
)

data class Wind(
    val speed: Double,
    val deg: Int
)

data class Sys(
    val country: String,
    val sunrise: Long,
    val sunset: Long
)

// ─── 5-day / 3-hour forecast ───────────────────────────────────────────────

data class ForecastResponse(
    val list: List<ForecastItem>,
    val city: City
)

data class ForecastItem(
    val dt: Long,
    val main: Main,
    val weather: List<WeatherDesc>,
    val wind: Wind,
    @SerializedName("dt_txt") val dtTxt: String   // e.g. "2024-05-20 09:00:00"
)

data class City(
    val name: String,
    val country: String,
    val timezone: Int
)