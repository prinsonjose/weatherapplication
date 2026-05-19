package com.example.weatherapp.network

import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface WeatherApiService {

    // Current weather by city name
    @GET("weather")
    suspend fun getCurrentWeather(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric"
    ): Response<WeatherResponse>

    // 5-day / 3-hour forecast (gives 40 entries; we slice to 24 hours = 8 entries)
    @GET("forecast")
    suspend fun getForecast(
        @Query("q") cityName: String,
        @Query("appid") apiKey: String = API_KEY,
        @Query("units") units: String = "metric",
        @Query("cnt") count: Int = 8          // 8 × 3h = 24 h
    ): Response<ForecastResponse>

    companion object {
        const val BASE_URL = "https://api.openweathermap.org/data/2.5/"
        // ⚠️  Replace with your own key from https://openweathermap.org/api
        const val API_KEY  = ""
        const val ICON_URL = "https://openweathermap.org/img/wn/%s@2x.png"
    }
}