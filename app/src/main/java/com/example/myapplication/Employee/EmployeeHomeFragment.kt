package com.example.myapplication.Employee

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import com.example.myapplication.R

class EmployeeHomeFragment : Fragment() {
    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_home, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val sendRequestBtn = view.findViewById<Button>(R.id.addRouteBtn)

        sendRequestBtn.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.employee_fragment_container, RequestEmployeeFragment())
                .addToBackStack(null) // So back button brings you back
                .commit()
        }
    }
}
