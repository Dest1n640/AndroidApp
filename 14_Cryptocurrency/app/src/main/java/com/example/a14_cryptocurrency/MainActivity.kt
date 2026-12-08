package com.example.a14_cryptocurrency

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ListView
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.DateFormat
import java.util.Date

class MainActivity : AppCompatActivity() {
    private val model: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val crypto = findViewById<Spinner>(R.id.crypto)
        val fiat = findViewById<Spinner>(R.id.fiat)
        val interval = findViewById<Spinner>(R.id.interval)
        val status = findViewById<TextView>(R.id.quote)
        val history = ArrayAdapter<String>(this, android.R.layout.simple_list_item_1)
        findViewById<ListView>(R.id.history).adapter = history
        val timeFormat = DateFormat.getTimeInstance(DateFormat.MEDIUM)
        val key = getString(R.string.coindesk_api_key)

        fun refresh() = model.refresh(crypto.selectedItem.toString(), fiat.selectedItem.toString(), key)
        fun format(quote: Quote) = getString(
            R.string.quote_value, quote.crypto, quote.price.stripTrailingZeros().toPlainString(), quote.fiat,
        )

        findViewById<Button>(R.id.refresh).setOnClickListener { refresh() }
        model.state.observe(this) { state ->
            if (state.message == null) status.text = format(state.history.first())
            else status.setText(state.message)
            if (history.count != state.history.size) {
                history.setNotifyOnChange(false)
                history.clear()
                history.addAll(state.history.map { quote ->
                    getString(R.string.history_entry, timeFormat.format(Date(quote.time)), format(quote))
                })
                history.notifyDataSetChanged()
            }
        }

        val intervals = resources.getIntArray(R.array.interval_seconds)
        var timer: Job? = null
        interval.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>, row: View?, position: Int, id: Long) {
                timer?.cancel()
                val seconds = intervals[position]
                if (seconds == 0) return
                timer = lifecycleScope.launch {
                    repeatOnLifecycle(Lifecycle.State.STARTED) {
                        while (true) {
                            delay(seconds * 1_000L)
                            refresh()
                        }
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>) = Unit
        }
    }
}
