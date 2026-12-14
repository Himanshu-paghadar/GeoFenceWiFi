package com.example.geofencewifi.ui

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.lifecycle.ViewModelProvider
import com.example.geofencewifi.R
import com.example.geofencewifi.databinding.ActivityMainBinding
import com.example.geofencewifi.utils.GeofenceHelper

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var viewModel: MainViewModel

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions(),
        { permissions ->
            val allGranted = permissions.values.all { it }
            if (allGranted) {
                startLocationService()
            } else {
                Toast.makeText(this, "Location permissions required", Toast.LENGTH_LONG).show()
            }
        }
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupButtons()
        checkLocationPermissions()
        observeUiState()
        updateHomeLocationDisplay()
    }

    private fun setupButtons() {
        binding.btnToggleMonitoring.setOnClickListener {
            if (GeofenceHelper.isMonitoring(this)) {
                GeofenceHelper.stopMonitoring(this)
                binding.btnToggleMonitoring.text = getString(R.string.start_monitoring)
            } else {
                GeofenceHelper.startMonitoring(this)
                binding.btnToggleMonitoring.text = getString(R.string.stop_monitoring)
            }
        }

        binding.btnOpenMobileDataSettings.setOnClickListener {
            val intent = Intent(android.provider.Settings.ACTION_DATA_ROAMING_SETTINGS)
            startActivity(intent)
        }
    }

    private fun checkLocationPermissions() {
        val fineLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
        val coarseLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_COARSE_LOCATION)
        val backgroundLocation = ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION)

        if (fineLocation == PackageManager.PERMISSION_GRANTED && coarseLocation == PackageManager.PERMISSION_GRANTED) {
            startLocationService()
        } else {
            requestPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_BACKGROUND_LOCATION
                )
            )
        }
    }

    private fun startLocationService() {
        val serviceIntent = Intent(this, GeofenceMonitoringService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }
    }

    private fun observeUiState() {
        viewModel.uiState.observe(this) { state ->
            binding.progressBar.visibility = if (state.isLoading) View.VISIBLE else View.GONE
            binding.tvErrorMessage.visibility = if (state.errorMessage != null) View.VISIBLE else View.GONE
            binding.tvSuccessMessage.visibility = if (state.successMessage != null) View.VISIBLE else View.GONE
            binding.tvSuccessMessage.text = state.successMessage ?: state.errorMessage ?: ""
        }
    }

    private fun updateHomeLocationDisplay() {
        // Show the hardcoded home location
        binding.tvHomeLocation.text = getString(R.string.home_location_format,
            GeofenceHelper.HOME_LATITUDE, GeofenceHelper.HOME_LONGITUDE, GeofenceHelper.HOME_RADIUS_METERS)
    }

    override fun onResume() {
        super.onResume()
        if (GeofenceHelper.isMonitoring(this)) {
            binding.btnToggleMonitoring.text = getString(R.string.stop_monitoring)
        } else {
            binding.btnToggleMonitoring.text = getString(R.string.start_monitoring)
        }
    }
}