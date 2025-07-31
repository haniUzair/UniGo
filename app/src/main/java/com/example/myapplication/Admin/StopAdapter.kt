package com.example.myapplication.Admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
class StopAdapter(
    private val stops: List<Map<String, String>>,
    private val onEdit: (Int) -> Unit,
    private val onDelete: (Int) -> Unit
) : RecyclerView.Adapter<StopAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val stopName: TextView = view.findViewById(R.id.stopNameText)
        val stopTime: TextView = view.findViewById(R.id.stopTimeText)
        val editButton: TextView = view.findViewById(R.id.editBtn)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_stop, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val stop = stops[position]
        holder.stopName.text = stop["name"]
        holder.stopTime.text = stop["time"]
        holder.editButton.setOnClickListener {
            onEdit(position)
        }
        holder.editButton.setOnLongClickListener {
            onDelete(position)
            true
        }
    }

    override fun getItemCount(): Int = stops.size
}
