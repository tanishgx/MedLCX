package com.example.medlcx

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import androidx.wear.compose.material.Scaffold
import com.example.medlcx.sensor.SensorForegroundService
import com.example.medlcx.ui.navigation.AppNavGraph
import com.example.medlcx.ui.theme.MedTrackerTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    private var initialSessionId: Long? = null
    private var showReview by mutableStateOf(false)

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { /* permissions granted or denied */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        initialSessionId = intent?.getLongExtra("sessionId", -1L)?.takeIf { it > 0 }
        showReview = intent?.getBooleanExtra("showReview", false) ?: false

        requestPermissions()

        setContent {
            MedTrackerTheme {
                Scaffold {
                    AppNavGraph(
                        initialSessionId = initialSessionId,
                        showReview = showReview
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        initialSessionId = intent.getLongExtra("sessionId", -1L).takeIf { it > 0 }
        showReview = intent.getBooleanExtra("showReview", false)
    }

    private fun requestPermissions() {
        val permissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions.add(Manifest.permission.POST_NOTIFICATIONS)
        }

        val bodySensorsPermission = if (Build.VERSION.SDK_INT >= 34) {
            "com.samsung.android.hardware.sensormanager.permission.READ_ADDITIONAL_HEALTH_DATA"
        } else {
            Manifest.permission.BODY_SENSORS
        }
        permissions.add(bodySensorsPermission)
        permissions.add(Manifest.permission.ACTIVITY_RECOGNITION)
        permissions.add(Manifest.permission.FOREGROUND_SERVICE)
        if (Build.VERSION.SDK_INT >= 34) {
            permissions.add("android.permission.FOREGROUND_SERVICE_HEALTH")
        }

        val missing = permissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }
        if (missing.isNotEmpty()) {
            permissionLauncher.launch(missing.toTypedArray())
        }
    }

    companion object {
        fun startSensorService(
            context: android.content.Context,
            sessionId: Long,
            medicationName: String
        ) {
            val intent = Intent(context, SensorForegroundService::class.java).apply {
                action = SensorForegroundService.ACTION_START
                putExtra(SensorForegroundService.EXTRA_SESSION_ID, sessionId)
                putExtra(SensorForegroundService.EXTRA_MED_NAME, medicationName)
            }
            ContextCompat.startForegroundService(context, intent)
        }

        fun stopSensorService(context: android.content.Context) {
            val intent = Intent(context, SensorForegroundService::class.java).apply {
                action = SensorForegroundService.ACTION_STOP
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
