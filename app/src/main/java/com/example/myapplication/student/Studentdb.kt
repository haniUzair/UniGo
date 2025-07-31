package com.example.myapplication.student

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "student_registration") // Change table name here
data class Studentdb(
    @PrimaryKey val aridNumber: String,
    val name: String,
    val email: String,
    val gender: String,
    val cnic: String,
    val phoneNumber: String,
    val guardianNumber: String,
    val busRoute: String,
    val degree: String,
    val department: String,
    val currentSemester: String,
    val address: String
)

