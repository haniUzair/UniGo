package com.example.myapplication.student

import android.app.ProgressDialog
import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.myapplication.R
import com.example.myapplication.Login
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import java.util.regex.Pattern

class StudentRegistration : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private val db = FirebaseFirestore.getInstance()
    private lateinit var progressDialog: ProgressDialog

    // Views
    private lateinit var nameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var aridNumberEditText: EditText
    private lateinit var genderSpinner: Spinner
    private lateinit var cnicEditText: EditText
    private lateinit var phoneEditText: EditText
    private lateinit var guardianPhoneEditText: EditText
    private lateinit var busRouteSpinner: Spinner
    private lateinit var degreeSpinner: Spinner
    private lateinit var departmentSpinner: Spinner
    private lateinit var currentSemesterSpinner: Spinner
    private lateinit var addressEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var confirmPasswordEditText: EditText
    private lateinit var nextButton: Button
    private lateinit var loginTextView: TextView
    private lateinit var closeButton: ImageButton

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_studentregistration)

        auth = FirebaseAuth.getInstance()
        progressDialog = ProgressDialog(this)
        progressDialog.setMessage("Registering...")

        initViews()
        initSpinners()

        nextButton.setOnClickListener {
            registerStudent()
        }

        closeButton.setOnClickListener {
            onBackPressed()
        }

        loginTextView.setOnClickListener {
            startActivity(Intent(this, Login::class.java))
            finish()
        }
    }

    private fun initViews() {
        nameEditText = findViewById(R.id.nameInput)
        emailEditText = findViewById(R.id.emailInput)
        aridNumberEditText = findViewById(R.id.aridNumberInput)
        genderSpinner = findViewById(R.id.genderDropdown)
        cnicEditText = findViewById(R.id.cnicInput)
        phoneEditText = findViewById(R.id.phoneInput)
        guardianPhoneEditText = findViewById(R.id.guardianPhoneInput)
        busRouteSpinner = findViewById(R.id.busRouteInput)
        degreeSpinner = findViewById(R.id.degreeInput)
        departmentSpinner = findViewById(R.id.departmentInput)
        currentSemesterSpinner = findViewById(R.id.currentSemesterInput)
        addressEditText = findViewById(R.id.adressinput)
        passwordEditText = findViewById(R.id.pswd)
        confirmPasswordEditText = findViewById(R.id.cpswd)
        nextButton = findViewById(R.id.nextButton)
        loginTextView = findViewById(R.id.loginTextView)
        closeButton = findViewById(R.id.closeButton)
    }

    private fun initSpinners() {
        val genders = listOf("Male", "Female", "Other")
        val busRoutes = listOf("Route A", "Route B", "Route C", "Route D", "Route E")
        val degrees = listOf("BSCS", "BSIT", "BSSE", "MCS", "MIT")
        val departments = listOf("Computer Science", "Information Technology", "Software Engineering", "Data Science")
        val semesters = (1..8).map { "Semester $it" }

        fun Spinner.setup(items: List<String>) {
            adapter = ArrayAdapter(this@StudentRegistration, android.R.layout.simple_spinner_item, items).apply {
                setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        }

        genderSpinner.setup(genders)
        busRouteSpinner.setup(busRoutes)
        degreeSpinner.setup(degrees)
        departmentSpinner.setup(departments)
        currentSemesterSpinner.setup(semesters)
    }

    private fun registerStudent() {
        if (!validateAllFields()) return

        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        progressDialog.show()

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    saveStudentData(auth.currentUser?.uid)
                } else {
                    progressDialog.dismiss()
                    Toast.makeText(this, "Registration failed: ${task.exception?.message}", Toast.LENGTH_LONG).show()
                }
            }
    }

    private fun saveStudentData(userId: String?) {
        if (userId == null) return

        val studentData = hashMapOf(
            "name" to nameEditText.text.toString().trim(),
            "email" to emailEditText.text.toString().trim(),
            "aridNumber" to aridNumberEditText.text.toString().trim(),
            "gender" to genderSpinner.selectedItem.toString().trim(),
            "cnic" to cnicEditText.text.toString().trim(),
            "phone" to phoneEditText.text.toString().trim(),
            "guardianPhone" to guardianPhoneEditText.text.toString().trim(),
            "busRoute" to busRouteSpinner.selectedItem.toString().trim(),
            "degree" to degreeSpinner.selectedItem.toString().trim(),
            "department" to departmentSpinner.selectedItem.toString().trim(),
            "currentSemester" to currentSemesterSpinner.selectedItem.toString().trim(),
            "address" to addressEditText.text.toString().trim(),
            "createdAt" to System.currentTimeMillis()
        )

        val commonUserData = hashMapOf(
            "email" to emailEditText.text.toString().trim(),
            "role" to "Student",
            "aridNumber" to aridNumberEditText.text.toString().trim(),
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("Student")
            .document(userId)
            .set(studentData)
            .addOnSuccessListener {
                db.collection("Users")
                    .document(userId)
                    .set(commonUserData)
                    .addOnSuccessListener {
                        progressDialog.dismiss()
                        Toast.makeText(this, "Registration successful!", Toast.LENGTH_LONG).show()
                        startActivity(Intent(this, MainActivity::class.java))
                        finish()
                    }
                    .addOnFailureListener { e ->
                        progressDialog.dismiss()
                        Toast.makeText(this, "Failed to save role: ${e.message}", Toast.LENGTH_LONG).show()
                    }
            }
            .addOnFailureListener { e ->
                progressDialog.dismiss()
                Toast.makeText(this, "Error saving student data: ${e.message}", Toast.LENGTH_LONG).show()
                auth.currentUser?.delete()
            }
    }

    private fun validateAllFields(): Boolean {
        val email = emailEditText.text.toString().trim()
        val aridNumber = aridNumberEditText.text.toString().trim()
        val cnic = cnicEditText.text.toString().trim()
        val phone = phoneEditText.text.toString().trim()
        val guardianPhone = guardianPhoneEditText.text.toString().trim()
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
                emailEditText.error = "Use university email (e.g. @gmail.com)"; false
            }
            aridNumber.isEmpty() || !Pattern.matches("^\\d{2}-[aA][rR][iI][dD]-\\d{4}$", aridNumber) -> {
                aridNumberEditText.error = "Invalid ARID format"; false
            }
            cnic.isEmpty() || !Pattern.matches("^\\d{5}-\\d{7}-\\d{1}$", cnic) -> {
                cnicEditText.error = "Invalid CNIC format"; false
            }
            phone.isEmpty() || !Pattern.matches("^\\d{11}$", phone) -> {
                phoneEditText.error = "Phone number must be exactly 11 digits"; false
            }
            guardianPhone.isEmpty() || !Pattern.matches("^\\d{11}$", guardianPhone) -> {
                guardianPhoneEditText.error = "Guardian phone number must be exactly 11 digits"; false
            }
            addressEditText.text.isNullOrEmpty() -> {
                addressEditText.error = "Address required"; false
            }
            password.isEmpty() || password.length < 8 -> {
                passwordEditText.error = "Min 8 characters"; false
            }
            confirmPassword.isEmpty() || password != confirmPassword -> {
                confirmPasswordEditText.error = "Passwords do not match"; false
            }
            else -> true
        }
    }
}
