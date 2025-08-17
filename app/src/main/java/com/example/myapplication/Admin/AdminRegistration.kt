package com.example.myapplication.Admin

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.student.MainActivity
import com.example.myapplication.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class AdminRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var progressDialog: ProgressDialog

    // Views
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var assignedIdEditText: EditText
    private lateinit var cnicEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var closeButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_adminregistration)

        auth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Registering admin...")

        initViews()

        closeButton.setOnClickListener {
            onBackPressed()
        }

        registerButton.setOnClickListener {
            registerAdmin()
        }
    }

    private fun initViews() {
        nameEditText = findViewById(R.id.nameInputAD)
        emailEditText = findViewById(R.id.emailInputAD)
        assignedIdEditText = findViewById(R.id.assignedIdInputAD)
        cnicEditText = findViewById(R.id.CNICInputAD)
        phoneEditText = findViewById(R.id.phNoInputAD)
        passwordEditText = findViewById(R.id.passwordInputAD)
        confirmPasswordEditText = findViewById(R.id.ConfirmpswdAD)
        registerButton = findViewById(R.id.rgstrAdmin)
        closeButton = findViewById(R.id.closeButton)
    }

    private fun registerAdmin() {
        if (!validateAllFields()) return

        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val assignedId = assignedIdEditText.text.toString().trim()

        progressDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    saveDataToFirestore(userId, assignedId)
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveDataToFirestore(userId: String?, assignedId: String) {
        if (userId == null) return

        // Data to be saved in Admin collection
        val adminDetails = mapOf(
            "name" to nameEditText.text.toString().trim(),
            "email" to emailEditText.text.toString().trim(),
            "assignedId" to assignedId,
            "cnic" to cnicEditText.text.toString().trim(),
            "phone" to phoneEditText.text.toString().trim(),
            "createdAt" to System.currentTimeMillis()
        )

        // Data to be saved in Users collection for login
        val userLoginData = mapOf(
            "email" to emailEditText.text.toString().trim(),
            "role" to "Admin",
            "assignedId" to assignedId,
            "createdAt" to System.currentTimeMillis()
        )

        // Save to Admin collection
        db.collection("Admin")
            .document(assignedId)
            .set(adminDetails)
            .addOnSuccessListener {
                // Then save to Users collection
                db.collection("Users")
                    .document(userId)
                    .set(userLoginData)
                    .addOnSuccessListener {
                        progressDialog.dismiss()
                        Toast.makeText(this, "Admin registered successfully!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finishAffinity()
                    }
                    .addOnFailureListener { e ->
                        progressDialog.dismiss()
                        Toast.makeText(this, "Failed to save user login data: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Failed to save admin data: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }

    private fun validateAllFields(): Boolean {
        val email = emailEditText.text.toString().trim()
        val assignedId = assignedIdEditText.text.toString().trim()
        val cnic = cnicEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val password = passwordEditText.text.toString()
        val confirmPassword = confirmPasswordEditText.text.toString()

        return when {
            nameEditText.text.isNullOrEmpty() -> {
                nameEditText.error = "Name is required"; false
            }
            email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                emailEditText.error = "Enter valid email"; false
            }
            !email.endsWith("@gmail.com") -> {
                emailEditText.error = "Only Gmail is allowed"; false
            }
            assignedId.isEmpty() -> {
                assignedIdEditText.error = "Assigned ID is required"; false
            }
            cnic.isEmpty() || !Pattern.matches("^\\d{5}-\\d{7}-\\d{1}$", cnic) -> {
                cnicEditText.error = "Format: 12345-1234567-1"; false
            }
            phone.isEmpty() || !Pattern.matches("^\\d{11}$", phone) -> {
                phoneEditText.error = "Phone must be 11 digits"; false
            }
            password.isEmpty() || password.length < 8 -> {
                passwordEditText.error = "Min 8 characters"; false
            }
            confirmPassword != password -> {
                confirmPasswordEditText.error = "Passwords do not match"; false
            }
            else -> true
        }
    }
}
