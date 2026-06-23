package com.example.medlcx.sensor

import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.repository.SensorRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DataAggregator @Inject constructor(
    private val sensorRepository: SensorRepository
) {

    private val buffer = mutableListOf<ReadingEntity>()
    private val bufferCapacity = 50
    private val flushIntervalMs = 10_000L
    private var flushJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.IO + Job())

    private val _readingsFlow = MutableSharedFlow<ReadingEntity>(replay = 10)
    val readingsFlow: SharedFlow<ReadingEntity> = _readingsFlow

    private var enabled = true

    fun start() {
        enabled = true
        flushJob = scope.launch {
            while (true) {
                delay(flushIntervalMs)
                flush()
            }
        }
    }

    fun addReading(reading: ReadingEntity) {
        if (!enabled) return
        synchronized(buffer) {
            buffer.add(reading)
        }
        scope.launch {
            _readingsFlow.emit(reading)
        }
        if (buffer.size >= bufferCapacity) {
            flush()
        }
    }

    fun pause() {
        enabled = false
    }

    fun resume() {
        enabled = true
    }

    fun flush() {
        val batch: List<ReadingEntity>
        synchronized(buffer) {
            if (buffer.isEmpty()) return
            batch = buffer.toList()
            buffer.clear()
        }
        scope.launch {
            sensorRepository.saveReadings(batch)
        }
    }

    fun stop() {
        enabled = false
        flush()
        flushJob?.cancel()
        flushJob = null
    }
}
