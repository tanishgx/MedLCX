package com.example.medlcx.sensor

import android.util.Log
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorCapabilityChecker @Inject constructor() {

    private val tag = "SensorCapability"

    fun isEdaAvailable(): Boolean {
        Log.w(tag, "Samsung SDK not available — assuming EDA unsupported")
        return false
    }

    fun isSkinTempAvailable(): Boolean {
        Log.w(tag, "Samsung SDK not available — assuming skin temp unsupported")
        return false
    }

    fun isHeartRateAvailable(): Boolean {
        Log.w(tag, "Samsung SDK not available — assuming HR unsupported")
        return false
    }

    fun isAccelerometerAvailable(): Boolean {
        Log.w(tag, "Samsung SDK not available — assuming accelerometer unsupported")
        return false
    }

    fun isSpO2Available(): Boolean {
        Log.w(tag, "Samsung SDK not available — assuming SpO2 unsupported")
        return false
    }
}
