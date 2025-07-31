package com.example.myapplication

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.Admin.AdminActivity
import com.example.myapplication.Driver.DriverActivity
import com.example.myapplication.Employee.EmployeeActivity
import com.example.myapplication.student.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class Login : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog

    private lateinit var emailInput: EditText
    private lateinit var passwordInput: EditText
    private lateinit var loginButton: Button
    private lateinit var roleSpinner: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.fragment_login)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        progressDialog = ProgressDialog(this).apply {
            setMessage("Logging in...")
            setCancelable(false)
        }

        emailInput = findViewById(R.id.emailInput)
        passwordInput = findViewById(R.id.passwordInput)
        loginButton = findViewById(R.id.loginButton)
        roleSpinner = findViewById(R.id.roleDescriptionlg)

        // Spinner setup
        ArrayAdapter.createFromResource(
            this,
            R.array.roles_array, // Ensure this exists in res/values/strings.xml
            android.R.layout.simple_spinner_item
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            roleSpinner.adapter = it
        }

        loginButton.setOnClickListener { loginUser() }
    }

    private fun loginUser() {
        val email = emailInput.text.toString().trim()
        val password = passwordInput.text.toString().trim()
        val selectedRole = roleSpinner.selectedItem.toString()

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailInput.error = "Invalid email format"
            return
        }

        if (password.isEmpty()) {
            passwordInput.error = "Password required"
            return
        }

        if (selectedRole.equals("Select Role", ignoreCase = true)) {
            Toast.makeText(this, "Please select a role", Toast.LENGTH_SHORT).show()
            return
        }

        progressDialog.show()

        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener {
                Log.d("LOGIN_SUCCESS", "User logged in: $email")
                checkUserRole(email, selectedRole)
            }
            .addOnFailureListener {
                progressDialog.dismiss()
                showError("Login failed: ${it.message}")
            }
    }

    private fun checkUserRole(email: String, selectedRole: String) {
        db.collection("Users")
            .whereEqualTo("email", email)
            .limit(1)
            .get()
            .addOnSuccessListener { documents ->
                progressDialog.dismiss()

                if (documents.isEmpty) {
                    showError("User not found in database.")
                    return@addOnSuccessListener
                }

                val userDoc = documents.first()
                val roleInDb = userDoc.getString("role")

                Log.d("ROLE_DEBUG", "Role in DB: '$roleInDb' | Selected: '$selectedRole'")

                if (roleInDb == null) {
                    showError("Role not assigned in database.")
                    return@addOnSuccessListener
                }

                if (!roleInDb.equals(selectedRole, ignoreCase = true)) {
                    showError("Incorrect role selected. You are registered as: $roleInDb")
                    return@addOnSuccessListener
                }

                when (roleInDb.lowercase()) {
                    "student" -> {
                        startActivity(Intent(this, MainActivity::class.java))
                    }
                    "driver" -> {
                        startActivity(Intent(this, DriverActivity::class.java))
                    }
                    "employee" -> {
                        startActivity(Intent(this, EmployeeActivity::class.java))
                    }
                    "admin" -> {
                        startActivity(Intent(this, AdminActivity::class.java))
                    }
                    else -> {
                        showError("Unknown role: $roleInDb")
                        return@addOnSuccessListener
                    }
                }

                finish()
            }
            .addOnFailureListener {
                progressDialog.dismiss()
                showError("Error checking role: ${it.message}")
            }
    }

    private fun showError(message: String) {
        AlertDialog.Builder(this)
            .setTitle("Login Error")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }
}
