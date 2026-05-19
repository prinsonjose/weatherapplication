package com.example.weatherapp

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide

// Updated data class: iconUrl replaces iconRes so Glide can load from network
data class HourlyWeather(
    val time: String,
    val iconUrl: String,   // e.g. "https://openweathermap.org/img/wn/01d@2x.png"
    val tempC: Int
)

class HourlyWeatherAdapter(private var items: List<HourlyWeather>) :
    RecyclerView.Adapter<HourlyWeatherAdapter.HourlyViewHolder>() {

    inner class HourlyViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvTime: TextView   = itemView.findViewById(R.id.tvHourTime)
        val ivIcon: ImageView  = itemView.findViewById(R.id.ivHourIcon)
        val tvTemp: TextView   = itemView.findViewById(R.id.tvHourTemp)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HourlyViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_hourly_weather, parent, false)
        return HourlyViewHolder(view)
    }

    override fun onBindViewHolder(holder: HourlyViewHolder, position: Int) {
        val item = items[position]
        holder.tvTime.text = item.time
        holder.tvTemp.text = "${item.tempC}°C"

        Glide.with(holder.itemView.context)
            .load(item.iconUrl)
            .placeholder(R.drawable.ic_partly_cloudy)
            .into(holder.ivIcon)
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<HourlyWeather>) {
        items = newItems
        notifyDataSetChanged()
    }
}