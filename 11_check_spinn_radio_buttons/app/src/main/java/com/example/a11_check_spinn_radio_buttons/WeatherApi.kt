package com.example.a11_check_spinn_radio_buttons

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONException
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL

internal object WeatherApi {
    suspend fun load(latitude: Double, longitude: Double, apiKey: String): Weather? =
        withContext(Dispatchers.IO) {
            val address = Uri.parse("https://api.openweathermap.org/data/2.5/weather").buildUpon()
                .appendQueryParameter("lat", latitude.toString())
                .appendQueryParameter("lon", longitude.toString())
                .appendQueryParameter("appid", apiKey)
                .appendQueryParameter("units", "metric")
                .appendQueryParameter("lang", "ru")
                .build()
            val connection = URL(address.toString()).openConnection() as HttpURLConnection
            try {
                connection.connectTimeout = 5_000
                connection.readTimeout = 5_000
                connection.instanceFollowRedirects = false
                if (connection.responseCode != HttpURLConnection.HTTP_OK) return@withContext null
                connection.inputStream.bufferedReader().use { Weather.fromJson(JSONObject(it.readText())) }
            } catch (_: IOException) {
                null
            } catch (_: JSONException) {
                null
            } catch (_: IllegalArgumentException) {
                null
            } finally {
                connection.disconnect()
            }
        }
}
