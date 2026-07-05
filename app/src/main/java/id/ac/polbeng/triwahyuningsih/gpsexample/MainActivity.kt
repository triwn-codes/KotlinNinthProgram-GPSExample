package id.ac.polbeng.triwahyuningsih.gpsexample

import android.Manifest
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.text.method.ScrollingMovementMethod
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.*
import id.ac.polbeng.triwahyuningsih.gpsexample.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    private lateinit var fusedLocationClient: FusedLocationProviderClient

    private lateinit var locationRequest: LocationRequest

    private lateinit var locationCallback: LocationCallback

    private var trackingLocation = false

    private val TAG = "MainActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.tvLocation.text = ""
        binding.tvLocation.movementMethod = ScrollingMovementMethod()

        val permissionLauncher =
            registerForActivityResult(
                ActivityResultContracts.RequestMultiplePermissions()
            ) { permissions ->

                val fine =
                    permissions[Manifest.permission.ACCESS_FINE_LOCATION] ?: false

                val coarse =
                    permissions[Manifest.permission.ACCESS_COARSE_LOCATION] ?: false

                if (!fine && !coarse) {
                    binding.btnUpdate.isEnabled = false
                }
            }

        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_FINE_LOCATION,
                Manifest.permission.ACCESS_COARSE_LOCATION
            )
        )

        fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(this)

        locationRequest =
            LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                20_000L
            )
                .setMinUpdateIntervalMillis(10_000L)
                .setMaxUpdateDelayMillis(40_000L)
                .build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                super.onLocationResult(locationResult)

                val location = locationResult.lastLocation ?: return

                showLocation(location)
            }
        }

        getLastLocation()

        binding.btnUpdate.setOnClickListener {

            if (!trackingLocation) {

                startLocationUpdates()

                trackingLocation = true

            } else {

                stopLocationUpdates()

                trackingLocation = false
            }

            updateButtonState()
        }
    }

    private fun getLastLocation() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.lastLocation
            .addOnSuccessListener { location: Location? ->
                location?.let {
                    showLocation(it)
                }
            }
    }

    private fun showLocation(location: Location) {

        val latitude = location.latitude
        val longitude = location.longitude

        val output =
            "$latitude, $longitude\n${binding.tvLocation.text}"

        binding.tvLocation.text = output
    }

    private fun startLocationUpdates() {

        if (ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback,
            Looper.getMainLooper()
        )

        Log.d(TAG, "Location Updates Started")
    }

    private fun stopLocationUpdates() {

        fusedLocationClient
            .removeLocationUpdates(locationCallback)
            .addOnSuccessListener {
                Log.d(TAG, "Location Updates Stopped")
            }
    }

    private fun updateButtonState() {

        if (trackingLocation) {
            binding.btnUpdate.text =
                getString(R.string.stop_update)
        } else {
            binding.btnUpdate.text =
                getString(R.string.start_update)
        }
    }

    override fun onPause() {
        super.onPause()

        if (trackingLocation) {
            stopLocationUpdates()
        }
    }
}