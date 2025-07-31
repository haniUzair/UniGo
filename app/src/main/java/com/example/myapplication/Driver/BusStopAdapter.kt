package com.example.myapplication.Driver

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class BusStopAdapter(private val stops: List<bussStop>) :
    RecyclerView.Adapter<BusStopAdapter.BusStopViewHolder>() {

    inner class BusStopViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val stopName: TextView = view.findViewById(R.id.tvStopName)
        val stopTime: TextView = view.findViewById(R.id.tvStopTime)
        val line: View = view.findViewById(R.id.verticalLine)
        val dot: View = view.findViewById(R.id.dotView)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BusStopViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_buss_stop, parent, false)
        return BusStopViewHolder(view)
    }

    override fun onBindViewHolder(holder: BusStopViewHolder, position: Int) {
        val stop = stops[position]
        holder.stopName.text = stop.name
        holder.stopTime.text = stop.time

        // Hide line for last item
        holder.line.visibility = if (position == stops.lastIndex) View.GONE else View.VISIBLE
    }


    override fun getItemCount(): Int = stops.size
}
