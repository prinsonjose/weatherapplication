package com.example.weatherapp

import android.os.Bundle
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.weatherapp.databinding.ActivityMainBinding
import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.network.WeatherApiService
import com.example.weatherapp.util.WeatherIconMapper
import com.example.weatherapp.viewmodel.WeatherViewModel
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var hourlyAdapter: HourlyWeatherAdapter
    private val viewModel: WeatherViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        setupSearch()
        observeViewModel()

        // Default city on launch
        viewModel.fetchWeather("London")
    }

    // ── RecyclerView ──────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        hourlyAdapter = HourlyWeatherAdapter(emptyList())
        binding.rvHourlyForecast.apply {
            layoutManager = LinearLayoutManager(
                this@MainActivity, LinearLayoutManager.HORIZONTAL, false
            )
            adapter = hourlyAdapter
        }
    }

    // ── Search ────────────────────────────────────────────────────────────

    private fun setupSearch() {
        binding.etCitySearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                performSearch(); true
            } else false
        }
        binding.ivSearchIcon.setOnClickListener { performSearch() }
    }

    private fun performSearch() {
        val city = binding.etCitySearch.text.toString().trim()
        if (city.isNotEmpty()) {
            viewModel.fetchWeather(city)
            hideKeyboard()
        } else {
            Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
        }
    }

    private fun hideKeyboard() {
        val imm = getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(binding.etCitySearch.windowToken, 0)
    }

    // ── Observers ─────────────────────────────────────────────────────────

    private fun observeViewModel() {

        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility = if (loading) View.VISIBLE else View.GONE
            binding.contentGroup.visibility = if (loading) View.GONE else View.VISIBLE
        }

        viewModel.errorMessage.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_LONG).show() }
        }

        viewModel.currentWeather.observe(this) { weather ->
            bindCurrentWeather(weather)
        }

        viewModel.forecast.observe(this) { forecast ->
            bindForecast(forecast)
        }
    }

    // ── Bind current weather ──────────────────────────────────────────────

    private fun bindCurrentWeather(w: WeatherResponse) {
        binding.tvCityName.text    = "${w.name}, ${w.sys.country}"
        binding.tvTemperature.text = "${w.main.temp.toInt()}°C"
        binding.tvWeatherDesc.text = WeatherIconMapper.formatDescription(w.weather[0].description)
        binding.tvHumidity.text    = "Humidity: ${w.main.humidity}%"
        binding.tvWindSpeed.text   = "Wind: ${w.wind.speed.toInt()} km/h ${WeatherIconMapper.windDirection(w.wind.deg)}"
        binding.tvFeelsLike.text   = "Feels: ${w.main.feelsLike.toInt()}°C"
        binding.tvMinMax.text      = "H:${w.main.tempMax.toInt()}° L:${w.main.tempMin.toInt()}°"
        binding.tvVisibility.text  = "Visibility: ${w.visibility / 1000} km"
        binding.tvPressure.text    = "Pressure: ${w.main.pressure} hPa"

        // Load weather icon via Glide (remote URL) — no need for local drawables
        val iconUrl = String.format(WeatherApiService.ICON_URL, w.weather[0].icon)
        Glide.with(this)
            .load(iconUrl)
            .placeholder(R.drawable.ic_partly_cloudy)
            .into(binding.ivWeatherIcon)

        // Sunrise / sunset
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        binding.tvSunrise.text = "Sunrise: ${sdf.format(Date(w.sys.sunrise * 1000))}"
        binding.tvSunset.text  = "Sunset: ${sdf.format(Date(w.sys.sunset * 1000))}"
    }

    // ── Bind 24-hour forecast ─────────────────────────────────────────────

    private fun bindForecast(forecast: ForecastResponse) {
        val hourlyList = forecast.list.map { item ->
            val timeLabel = item.dtTxt.substring(11, 16)   // "HH:mm"
            val iconUrl   = String.format(WeatherApiService.ICON_URL, item.weather[0].icon)
            HourlyWeather(
                time    = timeLabel,
                iconUrl = iconUrl,
                tempC   = item.main.temp.toInt()
            )
        }
        hourlyAdapter.updateData(hourlyList)
    }
}