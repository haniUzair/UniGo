package com.example.myapplication.Admin

import android.os.Bundle
import android.view.*
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.google.firebase.firestore.FirebaseFirestore

class AddRouteFragment : Fragment() {

    private lateinit var routeNumberInput: EditText
    private lateinit var routeNameInput: EditText
    private lateinit var stopNameInput: EditText
    private lateinit var timePicker: TimePicker
    private lateinit var addStopButton: Button
    private lateinit var cancelButton: Button
    private lateinit var saveButton: Button
    private lateinit var stopRecyclerView: RecyclerView

    private val stopList = mutableListOf<Map<String, String>>()
    private lateinit var stopAdapter: StopAdapter

    private val db = FirebaseFirestore.getInstance()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        val view = inflater.inflate(R.layout.fragment_add_route_fragment, container, false)

        routeNumberInput = view.findViewById(R.id.routeNumberInput)
        routeNameInput = view.findViewById(R.id.routeNameInput)
        stopNameInput = view.findViewById(R.id.stopNameInput)
        timePicker = view.findViewById(R.id.timePicker)
        addStopButton = view.findViewById(R.id.addStopButton)
        cancelButton = view.findViewById(R.id.cancelButton)
        saveButton = view.findViewById(R.id.saveRouteButton)
        stopRecyclerView = view.findViewById(R.id.stopRecyclerView)

        timePicker.setIs24HourView(false)

        stopRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        stopAdapter = StopAdapter(stopList,
            onEdit = { position ->
                val stop = stopList[position]
                stopNameInput.setText(stop["name"])
                val timeParts = stop["time"]?.split(" ", ":")
                if (timeParts != null && timeParts.size == 3) {
                    var hour = timeParts[0].toInt()
                    val minute = timeParts[1].toInt()
                    val amPm = timeParts[2]
                    if (amPm == "PM" && hour != 12) hour += 12
                    if (amPm == "AM" && hour == 12) hour = 0
                    timePicker.hour = hour
                    timePicker.minute = minute
                }
                stopList.removeAt(position)
                stopAdapter.notifyItemRemoved(position)
            },
            onDelete = { position ->
                stopList.removeAt(position)
                stopAdapter.notifyItemRemoved(position)
            }
        )
        stopRecyclerView.adapter = stopAdapter

        addStopButton.setOnClickListener {
            val stopName = stopNameInput.text.toString().trim()
            val hour = timePicker.hour
            val minute = timePicker.minute
            val time = String.format("%02d:%02d %s",
                if (hour == 0 || hour == 12) 12 else hour % 12,
                minute,
                if (hour >= 12) "PM" else "AM"
            )

            if (stopName.isNotEmpty()) {
                val stop = mapOf("name" to stopName, "time" to time)
                stopList.add(stop)
                stopAdapter.notifyItemInserted(stopList.size - 1)
                stopNameInput.text.clear()
            } else {
                Toast.makeText(requireContext(), "Enter stop name", Toast.LENGTH_SHORT).show()
            }
        }

        cancelButton.setOnClickListener {
            routeNumberInput.text.clear()
            routeNameInput.text.clear()
            stopNameInput.text.clear()
            stopList.clear()
            stopAdapter.notifyDataSetChanged()
        }

        saveButton.setOnClickListener {
            val routeNumber = routeNumberInput.text.toString().trim()
            val routeName = routeNameInput.text.toString().trim()

            if (routeNumber.isEmpty() || routeName.isEmpty() || stopList.isEmpty()) {
                Toast.makeText(requireContext(), "Please complete all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val routeData = mapOf(
                "routeNumber" to routeNumber,
                "routeName" to routeName,
                "stops" to stopList,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("Routes")
                .document(routeNumber)
                .set(routeData)
                .addOnSuccessListener {
                    Toast.makeText(requireContext(), "Route saved successfully!", Toast.LENGTH_SHORT).show()
                    cancelButton.performClick()
                }
                .addOnFailureListener {
                    Toast.makeText(requireContext(), "Failed to save route: ${it.message}", Toast.LENGTH_SHORT).show()
                }
        }

        return view
    }
}
