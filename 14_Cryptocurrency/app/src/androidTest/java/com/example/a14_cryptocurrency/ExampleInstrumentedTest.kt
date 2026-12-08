package com.example.a14_cryptocurrency

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*
import java.math.BigDecimal

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.a14_cryptocurrency", appContext.packageName)
    }

    @Test
    fun keepsHistoryWhenQuotesOrErrorsArrive() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            val model = MainViewModel { crypto, _, _ ->
                if (crypto == "SOL") throw QuoteApi.HttpError(429)
                BigDecimal("125.5")
            }
            model.refresh("ETH", "USD", "")
            assertEquals(R.string.key_required, model.state.value?.message)
            model.refresh("ETH", "USD", "test")
            model.refresh("BTC", "EUR", "test")
            model.refresh("SOL", "USD", "test")
            assertEquals(R.string.rate_limited, model.state.value?.message)
            assertEquals(listOf("BTC", "ETH"), model.state.value?.history?.map { it.crypto })
            assertEquals(BigDecimal("125.5"), model.state.value?.history?.first()?.price)
        }
    }
}
