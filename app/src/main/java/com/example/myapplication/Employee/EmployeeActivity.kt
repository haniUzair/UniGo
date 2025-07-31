package com.example.myapplication.Employee

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.google.android.material.bottomnavigation.BottomNavigationView

class EmployeeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employee)

        // Show HomeFragment first
        supportFragmentManager.beginTransaction()
            .replace(R.id.employee_fragment_container, EmployeeHomeFragment())
            .commit()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottom_navigation)

        bottomNav.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.nav_home -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.employee_fragment_container, EmployeeHomeFragment())
                        .commit()
                    true
                }

                R.id.nav_request -> {
                    supportFragmentManager.beginTransaction()
                        .replace(R.id.employee_fragment_container, RequestEmployeeFragment())
                        .commit()
                    true
                }

                else -> false
            }
        }
    }
}
