package com.example.a15_recyclerview

import android.graphics.Color
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.res.use
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        val list = findViewById<RecyclerView>(R.id.palette)
        ViewCompat.setOnApplyWindowInsetsListener(list) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val colors = resources.obtainTypedArray(R.array.palette).use { palette ->
            List(palette.length()) { palette.getColor(it, Color.WHITE) }
        }
        list.apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = ColorAdapter(colors)
        }
    }
}
