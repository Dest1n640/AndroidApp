package com.example.a15_recyclerview

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

internal class ColorAdapter(private val colors: List<Int>) : RecyclerView.Adapter<ColorAdapter.Holder>() {
    class Holder(val label: TextView) : RecyclerView.ViewHolder(label)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): Holder {
        val row = LayoutInflater.from(parent.context).inflate(R.layout.item_color, parent, false)
        return Holder(row as TextView)
    }

    override fun getItemCount() = colors.size

    override fun onBindViewHolder(holder: Holder, position: Int) {
        val color = colors[position]
        holder.label.setBackgroundColor(color)
        holder.label.text = holder.label.context.getString(R.string.color_code, color and 0xFFFFFF)
    }
}
