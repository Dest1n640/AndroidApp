package com.example.a11_check_spinn_radio_buttons

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.a11_check_spinn_radio_buttons.databinding.ActivityMainBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONObject
import kotlin.math.roundToInt

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var samples: JSONObject
    private var weather: Weather? = null
    private var request: Job? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.root) { view, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            view.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        samples = assets.open("weather.json").bufferedReader().use { JSONObject(it.readText()) }
        binding.cities.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, view: View?, position: Int, id: Long) {
                selectCity(parent.getItemAtPosition(position).toString())
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
        binding.temperatureScale.setOnCheckedChangeListener { _, _ -> renderWeather() }
        binding.showWind.setOnCheckedChangeListener { _, _ -> renderWeather() }
    }

    private fun selectCity(city: String) {
        request?.cancel()
        val sample = samples.getJSONObject(city)
        weather = Weather.fromJson(sample)
        renderWeather()
        val apiKey = getString(R.string.open_weather_api_key)
        if (apiKey.isBlank()) {
            binding.source.setText(R.string.source_sample)
            return
        }

        binding.source.setText(R.string.source_loading)
        val coordinates = sample.getJSONObject("coord")
        request = lifecycleScope.launch {
            val updated = WeatherApi.load(coordinates.getDouble("lat"), coordinates.getDouble("lon"), apiKey)
            if (updated == null) {
                binding.source.setText(R.string.source_unavailable)
            } else {
                weather = updated
                renderWeather()
                binding.source.setText(R.string.source_online)
            }
        }
    }

    private fun renderWeather() {
        val current = weather ?: return
        val fahrenheit = binding.temperatureScale.checkedRadioButtonId == R.id.fahrenheit
        binding.temperature.text = if (fahrenheit) {
            getString(R.string.temperature_fahrenheit, current.celsius * 9.0 / 5.0 + 32)
        } else {
            getString(R.string.temperature_celsius, current.celsius)
        }
        binding.conditions.text = current.description
        binding.wind.isVisible = binding.showWind.isChecked
        val degrees = current.windDegrees
        binding.wind.text = if (degrees == null) {
            getString(R.string.wind_unknown)
        } else {
            val directions = resources.getStringArray(R.array.wind_directions)
            val direction = directions[(degrees / 45.0).roundToInt() % directions.size]
            getString(R.string.wind_direction, direction, degrees)
        }
    }
}
