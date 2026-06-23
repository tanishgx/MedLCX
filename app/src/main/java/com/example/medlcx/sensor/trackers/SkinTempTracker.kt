package com.example.medlcx.sensor.trackers

import android.util.Log
import com.example.medlcx.data.db.entity.ReadingEntity
import javax.inject.Inject

class SkinTempTracker @Inject constructor() {

    private val tag = "SkinTempTracker"

    fun initialize() {
        Log.d(tag, "Samsung SDK not available — using stub")
    }

    suspend fun poll(sessionId: Long): ReadingEntity? {
        Log.w(tag, "Skin temp polling disabled — Samsung SDK AAR not present")
        return null
    }

    fun release() {
    }
}
