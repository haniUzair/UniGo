package com.example.myapplication.Admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.firebase.firestore.FirebaseFirestore

class AddNewBussFragment : Fragment() {

    // Firebase
    private val db = FirebaseFirestore.getInstance()

    // Views
    private lateinit var spinnerRoute: Spinner
    private lateinit var spinnerRouteNumber: Spinner
    private lateinit var saveButton: Button
    private lateinit var cancelButton: Button
    private lateinit var busIdInput: EditText
    private lateinit var busNumberInput: EditText
    private lateinit var capacityInput: EditText
    private lateinit var driverNameInput: EditText

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_add_new_buss, container, false)

        // Initialize views
        spinnerRoute = view.findViewById(R.id.spinnerRoute)
        spinnerRouteNumber = view.findViewById(R.id.spinnerRouteNumber)
        saveButton = view.findViewById(R.id.saveButton)
        cancelButton = view.findViewById(R.id.cancelButton)
        busIdInput = view.findViewById(R.id.nameInputAD)
        busNumberInput = view.findViewById(R.id.emailInputAD)
        capacityInput = view.findViewById(R.id.assignedIdInputAD)
        driverNameInput = view.findViewById(R.id.CNICInputAD)

        setupSpinners()

        saveButton.setOnClickListener {
            saveBusToFirestore()
        }

        cancelButton.setOnClickListener {
            clearFields()
            Toast.makeText(requireContext(), "Form Cleared", Toast.LENGTH_SHORT).show()
        }

        return view
    }

    private fun setupSpinners() {
        val routeList = listOf("Rawat", "Adyala", "Korang", "PWD", "Bahria", "Saddar")
        val routeNumberList = listOf("123", "456", "789", "321", "654")

        spinnerRoute.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, routeList)
        spinnerRouteNumber.adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, routeNumberList)
    }

    private fun saveBusToFirestore() {
        val busId = busIdInput.text.toString().trim()
        val busNumber = busNumberInput.text.toString().trim()
        val capacity = capacityInput.text.toString().trim()
        val driverName = driverNameInput.text.toString().trim()
        val route = spinnerRoute.selectedItem?.toString() ?: ""
        val routeNumber = spinnerRouteNumber.selectedItem?.toString() ?: ""

        if (busId.isEmpty() || busNumber.isEmpty() || capacity.isEmpty() || driverName.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val busData = hashMapOf(
            "busId" to busId,
            "busNumber" to busNumber,
            "capacity" to capacity,
            "driverName" to driverName,
            "route" to route,
            "routeNumber" to routeNumber,
            "createdAt" to System.currentTimeMillis()
        )

        db.collection("Buses")
            .add(busData)
            .addOnSuccessListener {
                Toast.makeText(requireContext(), "Bus saved successfully!", Toast.LENGTH_SHORT).show()
                clearFields()
            }
            .addOnFailureListener { e ->
                Toast.makeText(requireContext(), "Failed to save: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun clearFields() {
        busIdInput.text.clear()
        busNumberInput.text.clear()
        capacityInput.text.clear()
        driverNameInput.text.clear()
        spinnerRoute.setSelection(0)
        spinnerRouteNumber.setSelection(0)
    }
}
