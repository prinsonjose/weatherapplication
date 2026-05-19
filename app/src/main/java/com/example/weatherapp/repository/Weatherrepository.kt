package com.example.weatherapp.repository

import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.network.RetrofitClient

class WeatherRepository {

    private val api = RetrofitClient.weatherApiService

    // Sealed class for clean state handling in ViewModel / UI
    sealed class Result<out T> {
        data class Success<T>(val data: T) : Result<T>()
        data class Error(val message: String) : Result<Nothing>()
        object Loading : Result<Nothing>()
    }

    suspend fun getCurrentWeather(city: String): Result<WeatherResponse> {
        return try {
            val response = api.getCurrentWeather(city)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                val code = response.code()
                val msg = when (code) {
                    401  -> "Invalid API key. Check WeatherApiService.API_KEY."
                    404  -> "City \"$city\" not found. Try a different name."
                    429  -> "Too many requests. Free tier limit reached."
                    else -> "Server error ($code). Please try again."
                }
                Result.Error(msg)
            }
        } catch (e: Exception) {
            Result.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
        }
    }

    suspend fun getForecast(city: String): Result<ForecastResponse> {
        return try {
            val response = api.getForecast(city)
            if (response.isSuccessful && response.body() != null) {
                Result.Success(response.body()!!)
            } else {
                Result.Error("Forecast error (${response.code()})")
            }
        } catch (e: Exception) {
            Result.Error("Network error: ${e.localizedMessage ?: "Unknown error"}")
        }
    }
}