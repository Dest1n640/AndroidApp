package com.example.a14_cryptocurrency

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException
import java.math.BigDecimal

internal data class Quote(val crypto: String, val fiat: String, val price: BigDecimal, val time: Long)

internal data class QuoteState(
    val history: List<Quote> = emptyList(),
    val message: Int? = R.string.choose_pair,
)

internal class MainViewModel(
    private val loadPrice: suspend (String, String, String) -> BigDecimal = QuoteApi::price,
) : ViewModel() {
    private val mutableState = MutableLiveData(QuoteState())
    val state: LiveData<QuoteState> = mutableState
    private var request: Job? = null

    fun refresh(crypto: String, fiat: String, key: String) {
        if (request?.isActive == true) return
        val previous = checkNotNull(mutableState.value)
        if (key.isBlank()) {
            mutableState.value = previous.copy(message = R.string.key_required)
            return
        }

        request = viewModelScope.launch {
            mutableState.value = previous.copy(message = R.string.loading)
            mutableState.value = try {
                val quote = Quote(crypto, fiat, loadPrice(crypto, fiat, key), System.currentTimeMillis())
                QuoteState(history = listOf(quote) + previous.history, message = null)
            } catch (error: QuoteApi.HttpError) {
                val message = when (error.code) {
                    401, 403 -> R.string.key_rejected
                    429 -> R.string.rate_limited
                    else -> R.string.quote_failed
                }
                previous.copy(message = message)
            } catch (_: IOException) {
                previous.copy(message = R.string.quote_failed)
            } catch (_: JSONException) {
                previous.copy(message = R.string.quote_failed)
            }
        }
    }
}
