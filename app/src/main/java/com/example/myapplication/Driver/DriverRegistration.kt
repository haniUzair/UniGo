package com.example.myapplication.Driver

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class DriverRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var progressDialog: ProgressDialog

    // Views
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var driverIdEditText: EditText
    private lateinit var cnicEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var vehicleIdEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var registerButton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driverregistration)

        auth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Registering driver...")

        initViews()

        registerButton.setOnClickListener {
            registerDriver()
        }
    }

    private fun initViews() {
        nameEditText = findViewById(R.id.nameInputDR)
        emailEditText = findViewById(R.id.emailInputDR)
        driverIdEditText = findViewById(R.id.driverIDInputDR)
        cnicEditText = findViewById(R.id.cnicInputDR)
        phoneEditText = findViewById(R.id.phoneInputDR)
        vehicleIdEditText = findViewById(R.id.VehicleidDr)
        passwordEditText = findViewById(R.id.pswdInputDR)
        confirmPasswordEditText = findViewById(R.id.cnfirmpswdInputDR)
        registerButton = findViewById(R.id.rgstrbtnDR)
    }

    private fun registerDriver() {
        if (!validateAllFields()) return

        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val driverId = driverIdEditText.text.toString().trim()

        progressDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid
                    saveDriverData(driverId, userId)
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveDriverData(driverId: String, userId: String?) {
        if (userId == null) return

        val driverData = hashMapOf(
            "name" to nameEditText.text.toString().trim(),
            "email" to emailEditText.text.toString().trim(),
            "driverId" to driverId,
            "cnic" to cnicEditText.text.toString().trim(),
            "phone" to phoneEditText.text.toString().trim(),
            "vehicleId" to vehicleIdEditText.text.toString().trim(),
            "role" to "Driver",
            "createdAt" to System.currentTimeMillis()
        )

        val commonUserData = hashMapOf(
            "email" to emailEditText.text.toString().trim(),
            "role" to "Driver",
            "driverId" to driverId,
            "createdAt" to System.currentTimeMillis()
        )

        // Save to Driver collection
        db.collection("Driver")
            .document(driverId)
            .set(driverData)
            .addOnSuccessListener {
                // Also save to Users collection for login check
                db.collection("Users")
                    .document(userId)
                    .set(commonUserData)
                    .addOnSuccessListener {
                        progressDialog.dismiss()
                        Toast.makeText(this, "Driver registered successfully!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, DriverActivity::class.java))
                        finishAffinity()
                    }
                    .addOnFailureListener { e ->
                        progressDialog.dismiss()
                        Toast.makeText(this, "Failed to save user role: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error saving driver data: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }

    private fun validateAllFields(): Boolean {
        val email = emailEditText.text.toString().trim()
        val driverId = driverIdEditText.text.toString().trim()
        val cnic = cnicEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val vehicleId = vehicleIdEditText.text.toString().trim()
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
                emailEditText.error = "Use valid email"; false
            }
            driverId.isEmpty() -> {
                driverIdEditText.error = "Driver ID is required"; false
            }
            cnic.isEmpty() || !Pattern.matches("^\\d{5}-\\d{7}-\\d{1}$", cnic) -> {
                cnicEditText.error = "Invalid CNIC format (00000-0000000-0)"; false
            }
            phone.isEmpty() || !Pattern.matches("^\\d{11}$", phone) -> {
                phoneEditText.error = "Phone number must be exactly 11 digits"; false
            }
            vehicleId.isEmpty() -> {
                vehicleIdEditText.error = "Vehicle ID is required"; false
            }
            password.isEmpty() || password.length < 8 -> {
                passwordEditText.error = "Password must be at least 8 characters"; false
            }
            confirmPassword.isEmpty() || password != confirmPassword -> {
                confirmPasswordEditText.error = "Passwords do not match"; false
            }
            else -> true
        }
    }
}
