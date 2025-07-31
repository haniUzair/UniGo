package com.example.myapplication.Employee

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.myapplication.R
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class RequestEmployeeFragment : Fragment() {

    private lateinit var nameInput: EditText
    private lateinit var idInput: EditText
    private lateinit var designationInput: EditText
    private lateinit var dateInput: EditText
    private lateinit var personsInput: EditText
    private lateinit var timeInput: EditText
    private lateinit var applicationInput: EditText
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button

    private lateinit var database: DatabaseReference

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_request, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Initialize views
        nameInput = view.findViewById(R.id.nameInputAD)
        idInput = view.findViewById(R.id.emailInputAD)
        designationInput = view.findViewById(R.id.assignedIdInputAD)
        dateInput = view.findViewById(R.id.CNICInputAD)
        personsInput = view.findViewById(R.id.epemp)
        timeInput = view.findViewById(R.id.etemp)
        applicationInput = view.findViewById(R.id.appemp)
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)

        // Initialize Firebase DB
        database = FirebaseDatabase.getInstance().reference.child("requests")

        saveButton.setOnClickListener {
            val request = Request(
                name = nameInput.text.toString(),
                universityId = idInput.text.toString(),
                designation = designationInput.text.toString(),
                date = dateInput.text.toString(),
                persons = personsInput.text.toString(),
                time = timeInput.text.toString(),
                application = applicationInput.text.toString()
            )

            // Push to Firebase
            database.push().setValue(request).addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Toast.makeText(requireContext(), "Request sent successfully!", Toast.LENGTH_SHORT).show()
                    clearFields()
                } else {
                    Toast.makeText(requireContext(), "Failed to send request.", Toast.LENGTH_SHORT).show()
                }
            }
        }

        cancelButton.setOnClickListener {
            clearFields()
        }
    }

    private fun clearFields() {
        nameInput.text.clear()
        idInput.text.clear()
        designationInput.text.clear()
        dateInput.text.clear()
        personsInput.text.clear()
        timeInput.text.clear()
        applicationInput.text.clear()
    }
}
