package com.example.myapplication.Admin

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.fragment.app.Fragment
import com.example.myapplication.R

class BussFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_buss, container, false)

        val addRouteBtn = view.findViewById<Button>(R.id.addRouteBtn)
        val addBusBtn = view.findViewById<Button>(R.id.addBusBtn)

        addRouteBtn.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.admin_content_frame, AddRouteFragment())
                .addToBackStack(null)
                .commit()
        }

        addBusBtn.setOnClickListener {
            requireActivity().supportFragmentManager.beginTransaction()
                .replace(R.id.admin_content_frame, AddNewBussFragment())
                .addToBackStack(null)
                .commit()
        }

        return view
    }
}
