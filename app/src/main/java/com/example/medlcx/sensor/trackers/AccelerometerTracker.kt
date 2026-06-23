package com.example.medlcx.sensor.trackers

import android.util.Log
import com.example.medlcx.data.db.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class AccelerometerTracker @Inject constructor() {

    private val tag = "AccelerometerTracker"

    fun initialize() {
        Log.d(tag, "Samsung SDK not available — using stub")
    }

    fun start(sessionId: Long): Flow<ReadingEntity> {
        Log.w(tag, "Accelerometer tracking disabled — Samsung SDK AAR not present")
        return emptyFlow()
    }

    fun stop() {
    }

    fun release() {
    }
}
