package com.example.medlcx.alerts

import android.app.NotificationManager
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.util.Log
import com.example.medlcx.data.db.entity.AlertEntity
import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.repository.SessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlertManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val sessionRepository: SessionRepository
) {

    private val vibrator: Vibrator by lazy {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
            vm.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
    }

    companion object {
        var hrHighThreshold: Float = 120f
        var hrLowThreshold: Float = 45f
        var spo2MinThreshold: Float = 92f
        var skinTempMaxThreshold: Float = 38.0f
    }

    suspend fun checkAndAlert(sessionId: Long, reading: ReadingEntity) {
        val alert = when (reading.sensorType) {
            "HR" -> checkHr(reading)
            "SPO2" -> checkSpO2(reading)
            "SKIN_TEMP" -> checkSkinTemp(reading)
            else -> null
        }

        if (alert != null) {
            val alertEntity = AlertEntity(
                sessionId = sessionId,
                sensorType = alert.sensorType,
                value = alert.value,
                threshold = alert.threshold,
                direction = alert.direction,
                timestamp = alert.timestamp
            )
            sessionRepository.insertAlert(alertEntity)
            vibrate()
            Log.w("AlertManager", "Alert: ${alert.sensorType} ${alert.direction} threshold " +
                    "(${alert.value} vs ${alert.threshold})")
        }
    }

    private fun checkHr(reading: ReadingEntity): AlertInfo? {
        if (reading.value > hrHighThreshold) {
            return AlertInfo("HR", reading.value, hrHighThreshold, "ABOVE")
        }
        if (reading.value < hrLowThreshold) {
            return AlertInfo("HR", reading.value, hrLowThreshold, "BELOW")
        }
        return null
    }

    private fun checkSpO2(reading: ReadingEntity): AlertInfo? {
        if (reading.value < spo2MinThreshold) {
            return AlertInfo("SPO2", reading.value, spo2MinThreshold, "BELOW")
        }
        return null
    }

    private fun checkSkinTemp(reading: ReadingEntity): AlertInfo? {
        if (reading.value > skinTempMaxThreshold) {
            return AlertInfo("SKIN_TEMP", reading.value, skinTempMaxThreshold, "ABOVE")
        }
        return null
    }

    private fun vibrate() {
        val effect = VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE)
        vibrator.vibrate(effect)
    }

    private data class AlertInfo(
        val sensorType: String,
        val value: Float,
        val threshold: Float,
        val direction: String,
        val timestamp: Long = System.currentTimeMillis()
    )
}
