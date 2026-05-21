package com.example.weatherapp.repository

import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.network.RetrofitClient

class WeatherRepository {

    private val api = RetrofitClient.weatherApiService

    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String) : Result<Nothing>()
        object Loading : Result<Nothing>()
    }

    // ── By city name ──────────────────────────────────────────────────────

    suspend fun getCurrentWeather(city: String): Result<WeatherResponse> = safeCall {
        api.getCurrentWeather(city)
    }

    suspend fun getForecast(city: String): Result<ForecastResponse> = safeCall {
        api.getForecast(city)
    }

    // ── By GPS coordinates ────────────────────────────────────────────────

    suspend fun getCurrentWeatherByCoords(lat: Double, lon: Double): Result<WeatherResponse> = safeCall {
        api.getCurrentWeatherByCoords(lat, lon)
    }

    suspend fun getForecastByCoords(lat: Double, lon: Double): Result<ForecastResponse> = safeCall {
        api.getForecastByCoords(lat, lon)
    }

    // ── Shared error-handling wrapper ─────────────────────────────────────

    private suspend fun <T> safeCall(call: suspend () -> retrofit2.Response<T>): Result<T> {
        return try {
            val response = call()
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val msg = when (response.code()) {
                    401  -> "Invalid API key. Check WeatherApiService.API_KEY."
                    404  -> "City not found. Try a different name."
                    429  -> "Too many requests. Free-tier limit reached."
                    else -> "Server error (${response.code()}). Please try again."
                }
                Result.Error(msg)
            }
        } catch (e: Exception) {
            Result.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}