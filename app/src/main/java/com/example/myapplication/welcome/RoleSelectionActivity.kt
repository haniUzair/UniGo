package com.example.myapplication.welcome

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import com.example.myapplication.Admin.AdminRegistration
import com.example.myapplication.Driver.DriverRegistration
import com.example.myapplication.Employee.EmployeeRegistration
import com.example.myapplication.Login
import com.example.myapplication.R
import com.example.myapplication.student.StudentRegistration

class RoleSelectionActivity : AppCompatActivity() {

    private lateinit var studentCard: CardView
    private lateinit var driverCard: CardView
    private lateinit var adminCard: CardView
    private lateinit var employeeCard: CardView
    private lateinit var backButton: ImageButton
    private lateinit var nextButton: Button
    private var selectedRole: String? = null
    private var actionType: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_role_selection)

        // Get action type from intent
        actionType = intent.getStringExtra("ACTION_TYPE")

        // Initialize views
        initViews()
        setupClickListeners()

        // Update button text based on action type
        nextButton.text = if (actionType == "login") "Login" else "Register"
    }

    private fun initViews() {
        studentCard = findViewById(R.id.student)
        driverCard = findViewById(R.id.drivercardView)
        adminCard = findViewById(R.id.admincardView)
        employeeCard = findViewById(R.id.staffcardView)
        backButton = findViewById(R.id.back_btn)
        nextButton = findViewById(R.id.nextButton)
    }

    private fun setupClickListeners() {
        studentCard.setOnClickListener { onRoleSelected("Student") }
        driverCard.setOnClickListener { onRoleSelected("Driver") }
        adminCard.setOnClickListener { onRoleSelected("Admin") }
        employeeCard.setOnClickListener { onRoleSelected("Employee") }
        backButton.setOnClickListener { finish() }
        nextButton.setOnClickListener { proceedToNextScreen() }
    }

    private fun onRoleSelected(role: String) {
        unselectAllCards()
        selectedRole = role

        when (role) {
            "Student" -> updateCardUI(
                studentCard,
                R.id.roleIcon,
                R.drawable.student_selected,
                R.id.roleTitle,
                R.id.roleDescription
            )
            "Driver" -> updateCardUI(
                driverCard,
                R.id.driverroleIcon,
                R.drawable.driver_selected,
                R.id.driverroleTitle,
                R.id.driverroleDescription
            )
            "Admin" -> updateCardUI(
                adminCard,
                R.id.adminroleIcon,
                R.drawable.admin_selected,
                R.id.adminroleTitle,
                R.id.AdminroleDescription
            )
            "Employee" -> updateCardUI(
                employeeCard,
                R.id.staffroleIcon,
                R.drawable.staff_selected,
                R.id.staffroleTitle,
                R.id.staffroleDescription
            )
        }
    }

    private fun updateCardUI(
        card: CardView,
        iconId: Int,
        iconRes: Int,
        titleId: Int,
        descId: Int
    ) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.menu_background))
        findViewById<ImageView>(iconId).setImageResource(iconRes)
        findViewById<TextView>(titleId).setTextColor(ContextCompat.getColor(this, R.color.white))
        findViewById<TextView>(descId).setTextColor(ContextCompat.getColor(this, R.color.white))
    }

    private fun unselectAllCards() {
        resetCardUI(
            studentCard,
            R.id.roleIcon,
            R.drawable.ic_student,
            R.id.roleTitle,
            R.id.roleDescription
        )
        resetCardUI(
            driverCard,
            R.id.driverroleIcon,
            R.drawable.driver,
            R.id.driverroleTitle,
            R.id.driverroleDescription
        )
        resetCardUI(
            adminCard,
            R.id.adminroleIcon,
            R.drawable.admin,
            R.id.adminroleTitle,
            R.id.AdminroleDescription
        )
        resetCardUI(
            employeeCard,
            R.id.staffroleIcon,
            R.drawable.staff,
            R.id.staffroleTitle,
            R.id.staffroleDescription
        )
    }

    private fun resetCardUI(
        card: CardView,
        iconId: Int,
        iconRes: Int,
        titleId: Int,
        descId: Int
    ) {
        card.setCardBackgroundColor(ContextCompat.getColor(this, R.color.white))
        findViewById<ImageView>(iconId).setImageResource(iconRes)
        findViewById<TextView>(titleId).setTextColor(ContextCompat.getColor(this,
            R.color.menu_background
        ))
        findViewById<TextView>(descId).setTextColor(ContextCompat.getColor(this,
            R.color.menu_background
        ))
    }

    private fun proceedToNextScreen() {
        selectedRole?.let { role ->
            val intent = when {
                actionType == "login" -> Intent(this, Login::class.java)
                actionType == "register" -> {
                    when (selectedRole) {
                        "Student" -> Intent(this, StudentRegistration::class.java)
                        "Driver" -> Intent(this, DriverRegistration::class.java)
                        "Admin" -> Intent(this, AdminRegistration::class.java)
                        "Employee" -> Intent(this, EmployeeRegistration::class.java)
                        else -> null
                    }
                }
                else -> null
            }

            intent?.let { startActivity(it) }
        }
    }
}