package com.example.a14_cryptocurrency

import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.IOException
import java.math.BigDecimal
import java.net.HttpURLConnection
import java.net.URL

internal object QuoteApi {
    class HttpError(val code: Int) : IOException()

    suspend fun price(crypto: String, fiat: String, key: String): BigDecimal =
        withContext(Dispatchers.IO) {
            val url = "https://min-api.cryptocompare.com/data/price".toUri().buildUpon()
                .appendQueryParameter("fsym", crypto)
                .appendQueryParameter("tsyms", fiat)
                .build()
            val connection = (URL(url.toString()).openConnection() as HttpURLConnection).apply {
                connectTimeout = 8_000
                readTimeout = 8_000
                instanceFollowRedirects = false
                setRequestProperty("Authorization", "Apikey $key")
            }
            try {
                val code = connection.responseCode
                if (code != HttpURLConnection.HTTP_OK) throw HttpError(code)
                val body = connection.inputStream.bufferedReader().use { it.readText() }
                JSONObject(body).getString(fiat).toBigDecimalOrNull()
                    ?.takeIf { it.signum() > 0 } ?: throw IOException("Invalid quote")
            } finally {
                connection.disconnect()
            }
        }
}
