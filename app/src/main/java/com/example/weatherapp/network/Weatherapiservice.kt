package com.example.weatherapp.network

import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    // ── By city name ──────────────────────────────────────────────────────

    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q")      cityName: String,
        @Query("appid")  apiKey: String = API_KEY,
        @Query("units")  units: String  = "metric"
    ): Response<WeatherResponse>

    @GET("forecast")
    suspend fun getForecast(
        @Query("q")      cityName: String,
        @Query("appid")  apiKey: String = API_KEY,
        @Query("units")  units: String  = "metric",
        @Query("cnt")    count: Int     = 8          // 8 × 3h = 24 h
    ): Response<ForecastResponse>

    // ── By GPS coordinates (used on app launch) ───────────────────────────

    @GET("weather")
    suspend fun getCurrentWeatherByCoords(
        @Query("lat")    lat: Double,
        @Query("lon")    lon: Double,
        @Query("appid")  apiKey: String = API_KEY,
        @Query("units")  units: String  = "metric"
    ): Response<WeatherResponse>

    @GET("forecast")
    suspend fun getForecastByCoords(
        @Query("lat")    lat: Double,
        @Query("lon")    lon: Double,
        @Query("appid")  apiKey: String = API_KEY,
        @Query("units")  units: String  = "metric",
        @Query("cnt")    count: Int     = 8
    ): Response<ForecastResponse>

    companion object {
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
        // ⚠️  Replace with your key from https://openweathermap.org/api
        const val API_KEY  = ""
        // Remote icon URL — pass icon code e.g. "01d" → full URL
        const val ICON_URL = "https://openweathermap.org/img/wn/%s@2x.png"
    }
}