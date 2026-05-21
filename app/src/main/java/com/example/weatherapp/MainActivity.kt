package com.example.weatherapp

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.weatherapp.databinding.ActivityMainBinding
import com.example.weatherapp.model.ForecastItem
import com.example.weatherapp.model.ForecastResponse
import com.example.weatherapp.model.WeatherResponse
import com.example.weatherapp.network.WeatherApiService
import com.example.weatherapp.util.WeatherIconMapper
import com.example.weatherapp.viewmodel.WeatherViewModel
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var hourlyAdapter: HourlyWeatherAdapter
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val viewModel: WeatherViewModel by viewModels()

    // Handler + Runnable that ticks the clock every second
    private val clockHandler = Handler(Looper.getMainLooper())
    private val clockRunnable = object : Runnable {
        override fun run() {
            updateDateTime()
            clockHandler.postDelayed(this, 1000)
        }
    }

    // ── Permission launcher ───────────────────────────────────────────────
    private val locationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                permissions[Manifest.permission.ACCESS_COARSE_LOCATION] == true
        if (granted) fetchCurrentLocation()
        else {
            Toast.makeText(this, "Location permission denied. Showing London.", Toast.LENGTH_SHORT).show()
            viewModel.fetchWeatherByCity("London")
        }
    }

    // ── Lifecycle ─────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupRecyclerView()
        setupSearch()
        observeViewModel()
        requestLocationOrFetch()

        // Start live clock
        clockHandler.post(clockRunnable)
    }

    override fun onDestroy() {
        super.onDestroy()
        clockHandler.removeCallbacks(clockRunnable)   // prevent memory leak
    }

    // ── Live date / time display ──────────────────────────────────────────

    /**
     * Updates tvDateTime every second.
     * Format example:  "Thursday, 21 May 2026  •  10:45:32 AM"
     */
    private fun updateDateTime() {
        val dateSdf = SimpleDateFormat("EEEE, d MMMM yyyy", Locale.getDefault())
        val timeSdf = SimpleDateFormat("hh:mm:ss a", Locale.getDefault())
        val now = Date()
        binding.tvDateTime.text = "${dateSdf.format(now)}  •  ${timeSdf.format(now)}"
    }

    // ── Location ──────────────────────────────────────────────────────────

    private fun requestLocationOrFetch() {
        val fine   = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ContextCompat.checkSelfPermission(this, fine)   == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(this, coarse) == PackageManager.PERMISSION_GRANTED) {
            fetchCurrentLocation()
        } else {
            locationPermissionLauncher.launch(arrayOf(fine, coarse))
        }
    }

    private fun fetchCurrentLocation() {
        val fine   = Manifest.permission.ACCESS_FINE_LOCATION
        val coarse = Manifest.permission.ACCESS_COARSE_LOCATION
        if (ContextCompat.checkSelfPermission(this, fine)   != PackageManager.PERMISSION_GRANTED &&
            ContextCompat.checkSelfPermission(this, coarse) != PackageManager.PERMISSION_GRANTED) return

        binding.tvCityName.text = "Locating…"
        val token = CancellationTokenSource()
        fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, token.token)
            .addOnSuccessListener { loc: Location? ->
                if (loc != null) {
                    viewModel.fetchWeatherByCoords(loc.latitude, loc.longitude)
                } else {
                    fusedLocationClient.lastLocation.addOnSuccessListener { last: Location? ->
                        if (last != null) viewModel.fetchWeatherByCoords(last.latitude, last.longitude)
                        else              viewModel.fetchWeatherByCity("London")
                    }
                }
            }
            .addOnFailureListener { viewModel.fetchWeatherByCity("London") }
    }

    // ── RecyclerView ──────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        hourlyAdapter = HourlyWeatherAdapter(emptyList())
        binding.rvHourlyForecast.apply {
            layoutManager = LinearLayoutManager(this@MainActivity, LinearLayoutManager.HORIZONTAL, false)
            adapter = hourlyAdapter
        }
    }

    // ── Search ────────────────────────────────────────────────────────────

    private fun setupSearch() {
        binding.etCitySearch.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) { performSearch(); true } else false
        }
        binding.ivSearchIcon.setOnClickListener { performSearch() }
    }

    private fun performSearch() {
        val city = binding.etCitySearch.text.toString().trim()
        if (city.isNotEmpty()) { viewModel.fetchWeatherByCity(city); hideKeyboard() }
        else Toast.makeText(this, "Please enter a city name", Toast.LENGTH_SHORT).show()
    }

    private fun hideKeyboard() {
        (getSystemService(INPUT_METHOD_SERVICE) as InputMethodManager)
            .hideSoftInputFromWindow(binding.etCitySearch.windowToken, 0)
    }

    // ── Observers ─────────────────────────────────────────────────────────

    private fun observeViewModel() {
        viewModel.isLoading.observe(this) { loading ->
            binding.progressBar.visibility  = if (loading) View.VISIBLE else View.GONE
            binding.contentGroup.visibility = if (loading) View.GONE   else View.VISIBLE
        }
        viewModel.errorMessage.observe(this) { msg ->
            msg?.let { Toast.makeText(this, it, Toast.LENGTH_LONG).show() }
        }
        viewModel.currentWeather.observe(this) { bindCurrentWeather(it) }
        viewModel.forecast.observe(this)       { bindForecast(it) }
    }

    // ── Bind current weather ──────────────────────────────────────────────

    private fun bindCurrentWeather(w: WeatherResponse) {
        binding.tvCityName.text    = "${w.name}, ${w.sys.country}"
        binding.tvTemperature.text = "${w.main.temp.toInt()}°C"
        binding.tvWeatherDesc.text = WeatherIconMapper.formatDescription(w.weather[0].description)
        binding.tvMinMax.text      = "H:${w.main.tempMax.toInt()}°  L:${w.main.tempMin.toInt()}°"
        binding.tvHumidity.text    = "Humidity: ${w.main.humidity}%"
        binding.tvWindSpeed.text   = "Wind: ${w.wind.speed.toInt()} km/h ${WeatherIconMapper.windDirection(w.wind.deg)}"
        binding.tvFeelsLike.text   = "Feels: ${w.main.feelsLike.toInt()}°C"

        val isDay  = w.weather[0].icon.endsWith("d")
        val iconRes = WeatherIconMapper.getIconResById(w.weather[0].id, isDay)
        Glide.with(this)
            .load(String.format(WeatherApiService.ICON_URL, w.weather[0].icon))
            .placeholder(iconRes)
            .error(iconRes)
            .into(binding.ivWeatherIcon)
    }

    // ── Build full 24-hour list (12:00 AM → 11:00 PM) ────────────────────

    /**
     * OWM free tier gives one slot per 3 hours (e.g. 00:00, 03:00, 06:00…).
     * We want EVERY hour labelled 12:00 AM, 1:00 AM … 11:00 PM regardless.
     *
     * Strategy:
     *  1. Parse OWM slots into a map  hour(0–23) → ForecastItem
     *  2. Walk hours 0–23; for each hour find the nearest OWM slot (round down)
     *  3. Use that slot's icon + interpolate temperature linearly between slots
     */
    private fun bindForecast(forecast: ForecastResponse) {

        // ── Parse OWM slots ──────────────────────────────────────────────
        val utcSdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
        val cal = Calendar.getInstance()

        // Map  localHour(0-23) → ForecastItem
        val slotMap = LinkedHashMap<Int, ForecastItem>()
        for (item in forecast.list) {
            val date = utcSdf.parse(item.dtTxt) ?: Date(item.dt * 1000L)
            cal.time = date
            cal.timeZone = TimeZone.getDefault()
            val localHour = cal.get(Calendar.HOUR_OF_DAY)   // 0-23 in LOCAL time
            slotMap[localHour] = item
        }

        // Sort available hours so we can interpolate
        val availableHours = slotMap.keys.sorted()

        // ── Helper: find the OWM slot closest to a given hour ─────────────
        fun nearestSlot(hour: Int): ForecastItem {
            // Find the largest available hour <= our hour (floor)
            val floorHour = availableHours.lastOrNull { it <= hour }
                ?: availableHours.first()   // wrap: hour is before first slot
            return slotMap[floorHour]!!
        }

        // ── Helper: linearly interpolate temperature between two slots ─────
        fun interpolateTemp(hour: Int): Int {
            val floorHour = availableHours.lastOrNull { it <= hour }
            val ceilHour  = availableHours.firstOrNull { it > hour }

            return when {
                floorHour == null -> slotMap[availableHours.first()]!!.main.temp.toInt()
                ceilHour  == null -> slotMap[floorHour]!!.main.temp.toInt()
                else -> {
                    val t0 = slotMap[floorHour]!!.main.temp
                    val t1 = slotMap[ceilHour]!!.main.temp
                    val span = (ceilHour - floorHour).toDouble()
                    val frac = (hour - floorHour).toDouble() / span
                    (t0 + frac * (t1 - t0)).toInt()
                }
            }
        }

        // ── Build 24 fixed slots: 0 AM → 11 PM ───────────────────────────
        val timeSdf = SimpleDateFormat("h:00 a", Locale.getDefault())  // "12:00 AM", "1:00 PM"

        val hourlyList = (0..23).map { hour ->
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            val timeLabel = timeSdf.format(cal.time)   // e.g. "12:00 AM", "3:00 PM"

            val slot    = nearestSlot(hour)
            val iconUrl = String.format(WeatherApiService.ICON_URL, slot.weather[0].icon)
            val temp    = interpolateTemp(hour)

            HourlyWeather(time = timeLabel, iconUrl = iconUrl, tempC = temp)
        }

        hourlyAdapter.updateData(hourlyList)
    }
}