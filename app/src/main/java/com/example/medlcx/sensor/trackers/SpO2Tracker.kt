package com.example.medlcx.sensor.trackers

import android.util.Log
import com.example.medlcx.data.db.entity.ReadingEntity
import javax.inject.Inject

class SpO2Tracker @Inject constructor() {

    private val tag = "SpO2Tracker"

    fun initialize() {
        Log.d(tag, "Samsung SDK not available — using stub")
    }

    suspend fun poll(sessionId: Long): ReadingEntity? {
        Log.w(tag, "SpO2 polling disabled — Samsung SDK AAR not present")
        return null
    }

    fun release() {
    }
}
