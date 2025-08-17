package com.example.myapplication.welcome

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

class StaffRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var progressDialog: ProgressDialog

    // Views
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var assignedIdEditText: EditText // Renamed from driverIdEditText
    private lateinit var cnicEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var vehicleIdEditText: AutoCompleteTextView // Changed to AutoCompleteTextView
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var registerButton: Button
    private lateinit var closeButton: ImageButton

    // Constants
    private val COLLECTION_NAME = "Employee" // Changed from "Driver" to "Employee"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_driverregistration) // Make sure this is the correct layout

        auth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Registering driver...") // Keep the message as "driver" if that's your user type

        initViews()
        setupAutoComplete() // Setup the autoCompleteTextView

        closeButton.setOnClickListener {
            // Implement the action you want when the close button is clicked.
            // For example, you might want to navigate back to the previous activity:
            finish() // Closes the current activity
            // or
            // startActivity(Intent(this, SomeOtherActivity::class.java)) // Go to another activity
        }

        registerButton.setOnClickListener {
            registerDriver()
        }
    }

    private fun initViews() {
        nameEditText = findViewById(R.id.nameInputDR)
        emailEditText = findViewById(R.id.emailInputDR)
        assignedIdEditText = findViewById(R.id.driverIDInputDR) // Keep this ID, and use it as "Assigned ID"
        cnicEditText = findViewById(R.id.cnicInputDR)
        phoneEditText = findViewById(R.id.phoneInputDR)
        vehicleIdEditText = findViewById(R.id.VehicleidDr) // This is now an AutoCompleteTextView
        passwordEditText = findViewById(R.id.pswdInputDR)
        confirmPasswordEditText = findViewById(R.id.cnfirmpswdInputDR)
        registerButton = findViewById(R.id.rgstrbtnDR)
        closeButton = findViewById(R.id.closeButton)
    }

    private fun setupAutoComplete() {
        // Sample data for vehicle IDs.  Replace this with your actual data source.
        val vehicleIds = arrayOf("Bus-123", "Van-456", "Car-789", "Bus-234", "Van-567")

        // Create an ArrayAdapter to populate the AutoCompleteTextView
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, vehicleIds)
        vehicleIdEditText.setAdapter(adapter)
        vehicleIdEditText.threshold = 1 // Start suggesting after 1 character is typed
    }

    private fun registerDriver() {
        if (!validateAllFields()) return

        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()
        val assignedId = assignedIdEditText.text.toString().trim() // Use assignedId

        progressDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveDriverData(assignedId) // Use assignedId as document ID
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveDriverData(assignedId: String) { // Use assignedId as the parameter
        val driverData = hashMapOf(
            "name" to nameEditText.text.toString().trim(),
            "email" to emailEditText.text.toString().trim(),
            "assignedId" to assignedId, // Store assignedId
            "cnic" to cnicEditText.text.toString().trim(),
            "phone" to phoneEditText.text.toString().trim(),
            "vehicleId" to vehicleIdEditText.text.toString().trim(),
            "role" to "driver", // Keep role as driver
            "createdAt" to System.currentTimeMillis()
        )

        db.collection(COLLECTION_NAME) // Use "Employee" collection
            .document(assignedId) // Use assignedId as document ID
            .set(driverData)
            .addOnSuccessListener {
                progressDialog.dismiss()
                Toast.makeText(this, "Driver registered successfully!", Toast.LENGTH_LONG).show()
                startActivity(Intent(this, MainActivity::class.java)) //  Go to main.
                finishAffinity()
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error saving driver data: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }

    private fun validateAllFields(): Boolean {
        val email = emailEditText.text.toString().trim()
        val assignedId = assignedIdEditText.text.toString().trim() // Use assignedId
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
            assignedId.isEmpty() -> { // Use assignedId
                assignedIdEditText.error = "Assigned ID is required"; false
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

