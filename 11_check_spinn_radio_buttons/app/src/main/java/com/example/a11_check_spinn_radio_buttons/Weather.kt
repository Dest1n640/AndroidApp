package com.example.a11_check_spinn_radio_buttons

import org.json.JSONObject

internal data class Weather(val celsius: Double, val description: String, val windDegrees: Int?) {
    companion object {
        fun fromJson(data: JSONObject): Weather {
            val temperature = data.getJSONObject("main").getDouble("temp")
            val description = data.getJSONArray("weather").getJSONObject(0).getString("description")
            require(temperature.isFinite() && description.isNotBlank())
            val degrees = data.optJSONObject("wind")?.optInt("deg", -1)?.takeIf { it in 0..360 }
            return Weather(temperature, description, degrees)
        }
    }
}
