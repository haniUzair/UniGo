package com.example.myapplication.Driver

import android.Manifest
import android.annotation.SuppressLint
import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.Bundle
import android.os.Looper
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.myapplication.R
import com.google.android.gms.common.api.ResolvableApiException
import com.google.android.gms.location.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase

class Nav_home_driver : Fragment(), OnMapReadyCallback {

    // Map variables
    private lateinit var map: GoogleMap
    private var isMapReady = false
    private var currentMarker: Marker? = null

    // Location variables
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    // Firebase variables
    private lateinit var database: FirebaseDatabase
    private lateinit var locationRef: DatabaseReference

    // UI elements
    private lateinit var btnStart: Button
    private lateinit var btnStop: Button
    private lateinit var tvBusInfo: TextView
    private lateinit var progressBar: ProgressBar

    // App state
    private var isSharing = false
    private val busNumber = "Bus-101"
    private val route = "Lahore to Islamabad"

    companion object {
        private const val TAG = "DriverLocation"
        private const val DEFAULT_ZOOM = 16f
        private const val LOCATION_UPDATE_INTERVAL = 10000L
        private const val FASTEST_UPDATE_INTERVAL = 5000L
        private const val REQUEST_CHECK_SETTINGS = 1001
    }

    // Location permission request
    private val locationPermissionRequest = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            enableLocation()
            checkLocationSettingsAndStartUpdates()
        } else {
            Toast.makeText(requireContext(), "Location permission required", Toast.LENGTH_SHORT).show()
            progressBar.visibility = View.GONE
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_nav_home_driver, container, false)

        // Initialize Firebase
        database = FirebaseDatabase.getInstance()
        locationRef = database.getReference("driver_locations")

        // Initialize UI components
        tvBusInfo = view.findViewById(R.id.tvBusInfo)
        btnStart = view.findViewById(R.id.btnStartSharing)
        btnStop = view.findViewById(R.id.btnStopSharing)
        progressBar = view.findViewById(R.id.progressBar)

        // Initialize Location Services
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(requireActivity())

        // Set up button listeners
        btnStart.setOnClickListener { startSharing() }
        btnStop.setOnClickListener { stopSharing() }

        // Initialize Map
        val mapFragment = childFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)

        return view
    }

    private fun startSharing() {
        if (checkPermission()) {
            isSharing = true
            progressBar.visibility = View.VISIBLE
            tvBusInfo.text = "Bus No: $busNumber | Route: $route"
            tvBusInfo.visibility = View.VISIBLE
            checkLocationSettingsAndStartUpdates()
        } else {
            requestLocationPermission()
        }
    }

    private fun stopSharing() {
        isSharing = false
        stopLocationUpdates()
        tvBusInfo.visibility = View.GONE
        progressBar.visibility = View.GONE
    }

    override fun onMapReady(googleMap: GoogleMap) {
        map = googleMap
        isMapReady = true

        // Configure map UI
        with(map.uiSettings) {
            isZoomControlsEnabled = true
            isMyLocationButtonEnabled = true
        }

        // Set initial camera position to Pakistan
        val pakistan = LatLng(30.3753, 69.3451)
        map.moveCamera(CameraUpdateFactory.newLatLngZoom(pakistan, 5f))

        // Check permissions and start location updates
        if (checkPermission()) {
            enableLocation()
            checkLocationSettingsAndStartUpdates()
        } else {
            requestLocationPermission() // MUST be called if not granted
        }

    }

    private fun checkLocationSettingsAndStartUpdates() {
        val locationRequest = createLocationRequest()
        val builder = LocationSettingsRequest.Builder()
            .addLocationRequest(locationRequest)

        val client = LocationServices.getSettingsClient(requireActivity())
        val task: Task<LocationSettingsResponse> = client.checkLocationSettings(builder.build())

        task.addOnSuccessListener {
            // Location settings are satisfied
            startLocationUpdates()
            getLastKnownLocation()
        }

        task.addOnFailureListener { exception ->
            progressBar.visibility = View.GONE
            if (exception is ResolvableApiException) {
                try {
                    // Show dialog to enable location settings
                    exception.startResolutionForResult(requireActivity(), REQUEST_CHECK_SETTINGS)
                } catch (sendEx: Exception) {
                    Log.e(TAG, "Error showing location settings dialog", sendEx)
                }
            } else {
                checkIfLocationEnabled()
            }
        }
    }

    private fun createLocationRequest(): LocationRequest {
        return LocationRequest.create().apply {
            priority = LocationRequest.PRIORITY_HIGH_ACCURACY
            interval = LOCATION_UPDATE_INTERVAL
            fastestInterval = FASTEST_UPDATE_INTERVAL
        }
    }

    private fun checkIfLocationEnabled() {
        val locationManager = requireContext().getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val isGpsEnabled = locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        val isNetworkEnabled = locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER)

        if (!isGpsEnabled && !isNetworkEnabled) {
            showEnableLocationDialog()
        } else {
            startLocationUpdates()
            getLastKnownLocation()
        }
    }

    private fun showEnableLocationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Enable Location")
            .setMessage("Please enable location services to continue")
            .setPositiveButton("Settings") { _, _ ->
                startActivity(Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS))
            }
            .setNegativeButton("Cancel") { dialog, _ ->
                dialog.dismiss()
                progressBar.visibility = View.GONE
            }
            .show()
    }

    private fun requestLocationPermission() {
        if (shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION)) {
            showLocationExplanationDialog()
        } else {
            locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    private fun showLocationExplanationDialog() {
        AlertDialog.Builder(requireContext())
            .setTitle("Location Permission Needed")
            .setMessage("This app needs location access to share your position")
            .setPositiveButton("Allow") { _, _ ->
                locationPermissionRequest.launch(Manifest.permission.ACCESS_FINE_LOCATION)
            }
            .setNegativeButton("Deny") { dialog, _ ->
                dialog.dismiss()
                progressBar.visibility = View.GONE
            }
            .show()
    }

    @SuppressLint("MissingPermission")
    private fun enableLocation() {
        if (checkPermission()) {
            try {
                map.isMyLocationEnabled = true
            } catch (e: SecurityException) {
                Log.e(TAG, "Error enabling location layer", e)
            }
        }
    }

    private fun checkPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            requireContext(),
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun getLastKnownLocation() {
        if (!checkPermission()) return

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location ->
                location?.let {
                    updateMapLocation(it)
                    if (isSharing) {
                        saveLocationToFirebase(it.latitude, it.longitude)
                    }
                } ?: run {
                    Toast.makeText(
                        requireContext(),
                        "Getting current location...",
                        Toast.LENGTH_SHORT
                    ).show()
                    startLocationUpdates() // If last location is null, start updates
                }
                progressBar.visibility = View.GONE
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Error getting last location", e)
                Toast.makeText(
                    requireContext(),
                    "Location error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
                progressBar.visibility = View.GONE
            }
    }

    private fun updateMapLocation(location: Location) {
        if (!isMapReady) return

        activity?.runOnUiThread {
            val latLng = LatLng(location.latitude, location.longitude)

            // Remove previous marker if exists
            currentMarker?.remove()

            // Add new marker
            currentMarker = map.addMarker(
                MarkerOptions()
                    .position(latLng)
                    .title("Your Location")
                    .icon(BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE))
            )

            // Move camera to location
            map.animateCamera(CameraUpdateFactory.newLatLngZoom(latLng, DEFAULT_ZOOM))
        }
    }

    @SuppressLint("MissingPermission")
    private fun startLocationUpdates() {
        if (!checkPermission()) return

        val locationRequest = createLocationRequest()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                super.onLocationResult(result)
                val location = result.lastLocation ?: return
                updateMapLocation(location)
                if (isSharing) {
                    saveLocationToFirebase(location.latitude, location.longitude)
                }
            }
        }

        try {
            fusedLocationClient.requestLocationUpdates(
                locationRequest,
                locationCallback!!,
                Looper.getMainLooper()
            )
        } catch (e: SecurityException) {
            Log.e(TAG, "Lost location permission", e)
        }
    }

    private fun saveLocationToFirebase(latitude: Double, longitude: Double) {
        val driverId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val locationData = hashMapOf(
            "latitude" to latitude,
            "longitude" to longitude,
            "busNumber" to busNumber,
            "route" to route,
            "timestamp" to System.currentTimeMillis()
        )

        locationRef.child(driverId).setValue(locationData)
            .addOnSuccessListener {
                Log.d(TAG, "Location saved to Firebase")
            }
            .addOnFailureListener { e ->
                Log.e(TAG, "Failed to save location", e)
            }
    }

    private fun stopLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }

        val driverId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        locationRef.child(driverId).removeValue()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopLocationUpdates()
    }
}