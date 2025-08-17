package com.example.myapplication.welcome

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.viewpager2.widget.ViewPager2
import com.example.myapplication.R


class SliderScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_slider)

        val viewPager: ViewPager2 = findViewById(R.id.viewPager)
        val skipButton: TextView = findViewById(R.id.skip_button)

        val slides = listOf(
            Slide(R.drawable.image1, "Plan and Track Effortlessly", "MView your routes, track vehicles in real-time, and stay informed", "Next"),
            Slide(R.drawable.image2, "Secure Monitoring Access", "Admins manage bus camera recordings.Parents can ask to view when needed.", "Next"),
            Slide(R.drawable.image3, "Stay Connected for Important Updates", "Get instant notifications and important updates about your journey.", "Get Started")
        )

        val adapter = SliderAdapter(slides) { position ->
            if (position < slides.size - 1) {
                viewPager.currentItem = position + 1
            } else {
                startActivity(Intent(this, WelcomeScreen::class.java))
                finish()
            }
        }

        viewPager.adapter = adapter
        viewPager.setPageTransformer(DepthPageTransformer())
        // Skip button moves to last slide
        skipButton.setOnClickListener {
            startActivity(Intent(this, WelcomeScreen::class.java))
            finish()
        }
    }
}

