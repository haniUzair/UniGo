package com.example.myapplication.welcome

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R

class WelcomeScreen : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.welcme)

        // Initialize buttons
        val loginButton = findViewById<Button>(R.id.loginButton)
        val registerButton = findViewById<Button>(R.id.registerButton)

        // Set click listener for Login button
        loginButton.setOnClickListener {
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.putExtra("ACTION_TYPE", "login")  // Pass login action
            startActivity(intent)
        }

        // Set click listener for Register button
        registerButton.setOnClickListener {
            val intent = Intent(this, RoleSelectionActivity::class.java)
            intent.putExtra("ACTION_TYPE", "register")  // Pass register action
            startActivity(intent)
        }
    }
}