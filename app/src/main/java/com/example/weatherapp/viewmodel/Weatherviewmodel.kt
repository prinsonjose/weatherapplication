package com.example.weatherapp.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.repository.WeatherRepository
import kotlinx.coroutines.launch

class WeatherViewModel : ViewModel() {

    private val repository = WeatherRepository()

    private val _isLoading      = MutableLiveData(false)
    val isLoading: LiveData<Boolean> = _isLoading

    private val _errorMessage   = MutableLiveData<String?>()
    val errorMessage: LiveData<String?> = _errorMessage

    private val _currentWeather = MutableLiveData<WeatherResponse>()
    val currentWeather: LiveData<WeatherResponse> = _currentWeather

    private val _forecast       = MutableLiveData<ForecastResponse>()
    val forecast: LiveData<ForecastResponse> = _forecast

    // ── Fetch by city name (search bar) ───────────────────────────────────

    fun fetchWeatherByCity(city: String) {
        _isLoading.value    = true
        _errorMessage.value = null

        viewModelScope.launch {
            when (val result = repository.getCurrentWeather(city)) {
                is WeatherRepository.Result.Success -> _currentWeather.value = result.data
                is WeatherRepository.Result.Error   -> {
                    _errorMessage.value = result.message
                    _isLoading.value    = false
                    return@launch
                }
                else -> Unit
            }
            when (val result = repository.getForecast(city)) {
                is WeatherRepository.Result.Success -> _forecast.value = result.data
                is WeatherRepository.Result.Error   -> _errorMessage.value = result.message
                else -> Unit
            }
            _isLoading.value = false
        }
    }

    // ── Fetch by GPS coordinates (on app launch) ──────────────────────────

    fun fetchWeatherByCoords(lat: Double, lon: Double) {
        _isLoading.value    = true
        _errorMessage.value = null

        viewModelScope.launch {
            when (val result = repository.getCurrentWeatherByCoords(lat, lon)) {
                is WeatherRepository.Result.Success -> _currentWeather.value = result.data
                is WeatherRepository.Result.Error   -> {
                    _errorMessage.value = result.message
                    _isLoading.value    = false
                    return@launch
                }
                else -> Unit
            }
            when (val result = repository.getForecastByCoords(lat, lon)) {
                is WeatherRepository.Result.Success -> _forecast.value = result.data
                is WeatherRepository.Result.Error   -> _errorMessage.value = result.message
                else -> Unit
            }
            _isLoading.value = false
        }
    }
}