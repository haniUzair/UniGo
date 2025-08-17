package com.example.myapplication.welcome

import com.example.myapplication.R

object RoleData {
    val roles = listOf(
        Role(
            id = "student",
            name = "Student",
            description = "Track your bus routes and stay updated.",
            iconResId = R.drawable.ic_student, // Use drawable resource IDs
            selectedIconResId = R.drawable.student_selected // Selected icon
        ),
        Role(
            id = "driver",
            name = "Driver",
            description = "Access your routes, schedules, and tasks seamlessly",
            iconResId = R.drawable.driver,
            selectedIconResId = R.drawable.driver_selected
        ),
        Role(
            id = "admin",
            name = "Admin",
            description = "Manage vehicles, users, and schedules efficiently.",
            iconResId = R.drawable.admin,
            selectedIconResId = R.drawable.admin_selected
        ),
        Role(
            id = "employee",
            name = "Employee",
            description = "Request and track vehicles for official use with ease.",
            iconResId = R.drawable.staff,
            selectedIconResId = R.drawable.staff_selected
        )
    )

    fun getRoleById(id: String): Role? {
        return roles.find { it.id == id }
    }
}

data class Role(
    val id: String,
    val name: String,
    val description: String,
    val iconResId: Int, // Store resource IDs, not URLs
    val selectedIconResId: Int
)