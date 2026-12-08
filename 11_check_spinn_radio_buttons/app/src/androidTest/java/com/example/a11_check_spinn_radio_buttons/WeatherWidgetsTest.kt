package com.example.a11_check_spinn_radio_buttons

import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.onData
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.action.ViewActions.click
import androidx.test.espresso.assertion.ViewAssertions.matches
import androidx.test.espresso.matcher.ViewMatchers.Visibility
import androidx.test.espresso.matcher.ViewMatchers.isDisplayed
import androidx.test.espresso.matcher.ViewMatchers.withEffectiveVisibility
import androidx.test.espresso.matcher.ViewMatchers.withId
import androidx.test.espresso.matcher.ViewMatchers.withSpinnerText
import androidx.test.espresso.matcher.ViewMatchers.withText
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.hamcrest.CoreMatchers.endsWith
import org.hamcrest.CoreMatchers.equalTo
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class WeatherWidgetsTest {
    @Test
    fun cityTemperatureScaleAndWindCanBeChanged() {
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            var useSamples = false
            var sampleFahrenheit = ""
            scenario.onActivity { activity ->
                useSamples = activity.getString(R.string.open_weather_api_key).isBlank()
                sampleFahrenheit = activity.getString(R.string.temperature_fahrenheit, 39.2)
            }

            onView(withId(R.id.temperature)).check(matches(withText(endsWith("°C"))))
            onView(withId(R.id.wind)).check(matches(isDisplayed()))
            onView(withId(R.id.fahrenheit)).perform(click())
            onView(withId(R.id.temperature)).check(matches(withText(endsWith("°F"))))
            onView(withId(R.id.show_wind)).perform(click())
            onView(withId(R.id.wind)).check(matches(withEffectiveVisibility(Visibility.GONE)))

            onView(withId(R.id.cities)).perform(click())
            onData(equalTo("Москва")).perform(click())
            onView(withId(R.id.cities)).check(matches(withSpinnerText("Москва")))
            if (useSamples) {
                onView(withId(R.id.temperature)).check(matches(withText(sampleFahrenheit)))
                onView(withId(R.id.conditions)).check(matches(withText("Облачно")))
            }

            scenario.recreate()
            onView(withId(R.id.cities)).check(matches(withSpinnerText("Москва")))
            onView(withId(R.id.temperature)).check(matches(withText(endsWith("°F"))))
            onView(withId(R.id.wind)).check(matches(withEffectiveVisibility(Visibility.GONE)))
            onView(withId(R.id.show_wind)).perform(click())
            onView(withId(R.id.wind)).check(matches(isDisplayed()))
            onView(withId(R.id.celsius)).perform(click())
            onView(withId(R.id.temperature)).check(matches(withText(endsWith("°C"))))
        }
    }
}
