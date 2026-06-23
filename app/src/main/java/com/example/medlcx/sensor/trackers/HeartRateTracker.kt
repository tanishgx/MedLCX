package com.example.medlcx.sensor.trackers

import android.util.Log
import com.example.medlcx.data.db.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emptyFlow
import javax.inject.Inject

class HeartRateTracker @Inject constructor() {

    private var offWristCallback: ((Boolean) -> Unit)? = null
    private val tag = "HeartRateTracker"

    fun initialize() {
        Log.d(tag, "Samsung SDK not available — using stub")
    }

    fun setOffWristCallback(callback: (Boolean) -> Unit) {
        offWristCallback = callback
    }

    fun start(sessionId: Long): Flow<ReadingEntity> {
        Log.w(tag, "Heart rate tracking disabled — Samsung SDK AAR not present")
        return emptyFlow()
    }

    fun stop() {
    }

    fun release() {
    }
}
