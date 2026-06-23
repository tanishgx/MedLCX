package com.example.medlcx.sensor

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.medlcx.MainActivity
import com.example.medlcx.R
import com.example.medlcx.alerts.AlertManager
import com.example.medlcx.data.model.SessionStatus
import com.example.medlcx.data.repository.SessionRepository
import com.example.medlcx.sensor.trackers.AccelerometerTracker
import com.example.medlcx.sensor.trackers.EdaTracker
import com.example.medlcx.sensor.trackers.HeartRateTracker
import com.example.medlcx.sensor.trackers.SkinTempTracker
import com.example.medlcx.sensor.trackers.SpO2Tracker
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class SensorForegroundService : LifecycleService() {

    @Inject lateinit var sessionRepository: SessionRepository
    @Inject lateinit var dataAggregator: DataAggregator
    @Inject lateinit var alertManager: AlertManager

    @Inject lateinit var heartRateTracker: HeartRateTracker
    @Inject lateinit var accelerometerTracker: AccelerometerTracker
    @Inject lateinit var spO2Tracker: SpO2Tracker
    @Inject lateinit var edaTracker: EdaTracker
    @Inject lateinit var skinTempTracker: SkinTempTracker

    private var sessionId: Long = -1L
    private var medicationName: String = ""
    private var countdownJob: Job? = null
    private var spo2Job: Job? = null
    private var skinTempJob: Job? = null
    private var offWrist = false
    private var sensorJobs = mutableListOf<Job>()

    private val channelId = "medtracker_tracking"
    private val notificationId = 1001
    private val tag = "SensorFgService"

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)

        when (intent?.action) {
            ACTION_START -> {
                sessionId = intent.getLongExtra(EXTRA_SESSION_ID, -1L)
                medicationName = intent.getStringExtra(EXTRA_MED_NAME) ?: ""
                startForeground(notificationId, buildNotification("Starting tracking..."))
                initializeAndTrack()
            }
            ACTION_STOP -> {
                endSession(SessionStatus.COMPLETE)
            }
            ACTION_ABORT -> {
                endSession(SessionStatus.ABORTED)
            }
        }

        return START_STICKY
    }

    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    private fun initializeAndTrack() {
        if (sessionId < 0) {
            stopSelf()
            return
        }

        Log.d(tag, "Samsung Health SDK AAR not present — running in stub mode")
        startTracking()
    }

    private fun startTracking() {
        dataAggregator.start()

        heartRateTracker.initialize()
        heartRateTracker.setOffWristCallback { off ->
            offWrist = off
            if (off) {
                dataAggregator.pause()
                updateNotification("$medicationName — Watch removed")
            } else {
                dataAggregator.resume()
            }
        }
        sensorJobs.add(launchCollector("HR", heartRateTracker.start(sessionId)))

        accelerometerTracker.initialize()
        sensorJobs.add(launchCollector("ACCEL", accelerometerTracker.start(sessionId)))

        edaTracker.initialize()
        sensorJobs.add(launchCollector("EDA", edaTracker.start(sessionId)))

        spO2Tracker.initialize()
        spo2Job = launchSpo2Poller()

        skinTempTracker.initialize()
        skinTempJob = launchSkinTempPoller()

        countdownJob = launchCountdown()
    }

    private fun launchCollector(name: String, flow: Flow<com.example.medlcx.data.db.entity.ReadingEntity>): Job {
        return lifecycleScope.launch(Dispatchers.IO) {
            try {
                flow.collect { reading ->
                    if (!offWrist) {
                        dataAggregator.addReading(reading)
                        alertManager.checkAndAlert(sessionId, reading)
                    }
                }
            } catch (e: Exception) {
                Log.e(tag, "Collector $name failed", e)
            }
        }
    }

    private fun launchSpo2Poller(): Job {
        return lifecycleScope.launch(Dispatchers.IO) {
            while (true) {
                delay(20 * 60 * 1000L)
                if (!offWrist) {
                    Log.d(tag, "Polling SpO2...")
                    val reading = spO2Tracker.poll(sessionId)
                    if (reading != null) {
                        dataAggregator.addReading(reading)
                        alertManager.checkAndAlert(sessionId, reading)
                    }
                }
            }
        }
    }

    private fun launchSkinTempPoller(): Job {
        return lifecycleScope.launch(Dispatchers.IO) {
            while (true) {
                delay(30 * 60 * 1000L)
                if (!offWrist) {
                    Log.d(tag, "Polling skin temp...")
                    val reading = skinTempTracker.poll(sessionId)
                    if (reading != null) {
                        dataAggregator.addReading(reading)
                        alertManager.checkAndAlert(sessionId, reading)
                    }
                }
            }
        }
    }

    private fun launchCountdown(): Job {
        return lifecycleScope.launch {
            val totalDuration = 6 * 60 * 60 * 1000L
            val startTime = System.currentTimeMillis()
            var elapsed = 0L

            while (elapsed < totalDuration) {
                val remaining = totalDuration - elapsed
                val hours = remaining / (60 * 60 * 1000)
                val minutes = (remaining % (60 * 60 * 1000)) / (60 * 1000)
                val text = "$medicationName — ${hours}h ${minutes}m remaining"
                updateNotification(text)
                delay(60_000L)
                elapsed = System.currentTimeMillis() - startTime
            }

            endSession(SessionStatus.COMPLETE)
        }
    }

    private fun endSession(status: SessionStatus) {
        countdownJob?.cancel()
        spo2Job?.cancel()
        skinTempJob?.cancel()
        sensorJobs.forEach { it.cancel() }
        sensorJobs.clear()

        heartRateTracker.release()
        accelerometerTracker.release()
        spO2Tracker.release()
        edaTracker.release()
        skinTempTracker.release()

        dataAggregator.stop()

        kotlinx.coroutines.GlobalScope.launch(Dispatchers.IO) {
            sessionRepository.endSession(sessionId, status)
            sendSessionCompleteNotification()
            stopForeground(STOP_FOREGROUND_REMOVE)
            stopSelf()
        }
    }

    private fun updateNotification(text: String) {
        val notification = buildNotification(text)
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId, notification)
    }

    private fun buildNotification(text: String): android.app.Notification {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("sessionId", sessionId)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("MedTracker")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setSilent(true)
            .build()
    }

    private fun sendSessionCompleteNotification() {
        val intent = Intent(this, MainActivity::class.java).apply {
            putExtra("sessionId", sessionId)
            putExtra("showReview", true)
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            this, 1, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, channelId)
            .setContentTitle("Tracking Complete")
            .setContentText("6-hour session for $medicationName is done. Tap to review.")
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(notificationId + 1, notification)
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            channelId,
            "Medication Tracking",
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = "Ongoing notification for medication sensor tracking"
            setShowBadge(false)
        }
        val nm = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    companion object {
        const val ACTION_START = "com.example.medlcx.action.START_TRACKING"
        const val ACTION_STOP = "com.example.medlcx.action.STOP_TRACKING"
        const val ACTION_ABORT = "com.example.medlcx.action.ABORT_TRACKING"
        const val EXTRA_SESSION_ID = "session_id"
        const val EXTRA_MED_NAME = "medication_name"
    }
}
