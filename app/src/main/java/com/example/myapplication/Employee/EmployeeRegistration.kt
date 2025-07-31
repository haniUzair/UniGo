package com.example.myapplication.Employee

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.ImageButton
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.student.MainActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class EmployeeRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore
    private lateinit var progressDialog: ProgressDialog

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_employeeregistration)

        // Initialize Firebase
        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        // Setup progress dialog
        progressDialog = ProgressDialog(this).apply {
            setMessage("Registering employee...")
            setCancelable(false)
        }

        // Set click listeners
        findViewById<ImageButton>(R.id.closeButton).setOnClickListener {
            finish()
        }

        findViewById<Button>(R.id.registerBtnEM).setOnClickListener {
            if (validateFields()) {
                registerEmployee()
            }
        }
    }

    private fun validateFields(): Boolean {
        val name = findViewById<EditText>(R.id.nameInputEM).text.toString().trim()
        val email = findViewById<EditText>(R.id.emailInputEM).text.toString().trim()
        val employeeId = findViewById<EditText>(R.id.employeeIdInputEM).text.toString().trim()
        val cnic = findViewById<EditText>(R.id.cnicInputEM).text.toString().trim()
        val phone = findViewById<EditText>(R.id.phoneInputEM).text.toString().trim()
        val password = findViewById<EditText>(R.id.pswdInputEM).text.toString()
        val confirmPassword = findViewById<EditText>(R.id.confirmPswdInputEM).text.toString()

        return when {
            name.isEmpty() -> {
                showError("Name is required")
                false
            }
            email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                showError("Please enter a valid email")
                false
            }
            employeeId.isEmpty() -> {
                showError("Employee ID is required")
                false
            }
            cnic.isEmpty() || !Pattern.matches("^\\d{5}-\\d{7}-\\d{1}$", cnic) -> {
                showError("Invalid CNIC format (XXXXX-XXXXXXX-X)")
                false
            }
            phone.isEmpty() || !Pattern.matches("^\\d{4}-\\d{7}$", phone) -> {
                showError("Phone must be in format XXXX-XXXXXXX")
                false
            }
            password.length < 8 -> {
                showError("Password must be at least 8 characters")
                false
            }
            confirmPassword != password -> {
                showError("Passwords do not match")
                false
            }
            else -> true
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
    }

    private fun registerEmployee() {
        val email = findViewById<EditText>(R.id.emailInputEM).text.toString().trim()
        val password = findViewById<EditText>(R.id.pswdInputEM).text.toString()
        val employeeId = findViewById<EditText>(R.id.employeeIdInputEM).text.toString().trim()

        progressDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    saveEmployeeData(auth.currentUser?.uid, employeeId)
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(
                        this,
                        "Registration failed: ${task.exception?.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
    }

    private fun saveEmployeeData(userId: String?, employeeId: String) {
        if (userId == null) {
            progressDialog.dismiss()
            return
        }

        val employeeData = hashMapOf(
            "name" to findViewById<EditText>(R.id.nameInputEM).text.toString().trim(),
            "email" to findViewById<EditText>(R.id.emailInputEM).text.toString().trim(),
            "employeeId" to employeeId,
            "cnic" to findViewById<EditText>(R.id.cnicInputEM).text.toString().trim(),
            "phone" to findViewById<EditText>(R.id.phoneInputEM).text.toString().trim(),
            "role" to "Employee",
            "createdAt" to System.currentTimeMillis()
        )

        val userLoginData = hashMapOf(
            "email" to findViewById<EditText>(R.id.emailInputEM).text.toString().trim(),
            "role" to "Employee",
            "employeeId" to employeeId
        )

        // Save to Employee collection
        db.collection("Employees")
            .document(employeeId)
            .set(employeeData)
            .addOnSuccessListener {
                // Save to Users collection for login reference
                db.collection("Users")
                    .document(userId)
                    .set(userLoginData)
                    .addOnSuccessListener {
                        progressDialog.dismiss()
                        Toast.makeText(
                            this,
                            "Registration successful!",
                            Toast.LENGTH_SHORT
                        ).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener { e ->
                        progressDialog.dismiss()
                        Toast.makeText(
                            this,
                            "Failed to save user data: ${e.message}",
                            Toast.LENGTH_LONG
                        ).show()
                        // Delete the created user if we couldn't save the data
                        auth.currentUser?.delete()
                    }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(
                    this,
                    "Failed to save employee data: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
                // Delete the created user if we couldn't save the data
                auth.currentUser?.delete()
            }
    }
}