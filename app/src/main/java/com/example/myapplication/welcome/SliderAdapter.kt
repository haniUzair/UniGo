package com.example.myapplication.welcome

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R

class SliderAdapter(
    private val slides: List<Slide>,
    private val onButtonClick: (Int) -> Unit
) : RecyclerView.Adapter<SliderAdapter.SliderViewHolder>() {

    inner class SliderViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageView: ImageView = itemView.findViewById(R.id.slide_image)
        private val titleText: TextView = itemView.findViewById(R.id.slide_title)
        private val descriptionText: TextView = itemView.findViewById(R.id.slide_description)
        private val nextButton: TextView = itemView.findViewById(R.id.slide_button)

        fun bind(slide: Slide, position: Int) {
            imageView.setImageResource(slide.image)
            titleText.text = slide.title
            descriptionText.text = slide.description
            nextButton.text = slide.buttonText

            nextButton.setOnClickListener {
                onButtonClick(position)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SliderViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.slider_items, parent, false)
        return SliderViewHolder(view)
    }

    override fun onBindViewHolder(holder: SliderViewHolder, position: Int) {
        holder.bind(slides[position], position)
    }

    override fun getItemCount(): Int = slides.size
}
