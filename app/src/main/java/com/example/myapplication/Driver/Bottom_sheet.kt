package com.example.myapplication.Driver

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.myapplication.R
import com.google.android.material.bottomsheet.BottomSheetDialogFragment

class Bottom_sheet : BottomSheetDialogFragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val recyclerView = view.findViewById<RecyclerView>(R.id.rvBusStops)

        val stops = listOf(
            bussStop("Rawat Chowk", "7:00 AM", isStart = true),
            bussStop("DHA Phase 2", "7:05 AM"),
            bussStop("Bahria Town Phase 4", "7:10 AM"),
            bussStop("Soan Garden", "7:15 AM"),
            bussStop("PWD", "7:20 AM"),
            bussStop("Korang Town", "7:25 AM"),
            bussStop("Arid University", "7:30 AM", isEnd = true)
        )

        recyclerView.layoutManager = LinearLayoutManager(context)
        recyclerView.adapter = BusStopAdapter(stops)
    }
}
