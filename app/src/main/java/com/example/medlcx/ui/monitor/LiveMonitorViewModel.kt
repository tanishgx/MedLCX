package com.example.medlcx.ui.monitor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.repository.SessionRepository
import com.example.medlcx.sensor.DataAggregator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LiveMonitorState(
    val sessionId: Long = -1L,
    val medicationName: String = "",
    val doseMg: Float = 0f,
    val hr: ReadingEntity? = null,
    val spo2: ReadingEntity? = null,
    val eda: ReadingEntity? = null,
    val skinTemp: ReadingEntity? = null,
    val motionIntensity: Float = 0f,
    val elapsedMs: Long = 0L,
    val totalDurationMs: Long = 6 * 60 * 60 * 1000L,
    val offWrist: Boolean = false
)

@HiltViewModel
class LiveMonitorViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    private val dataAggregator: DataAggregator
) : ViewModel() {

    private val _state = MutableStateFlow(LiveMonitorState())
    val state: StateFlow<LiveMonitorState> = _state.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), LiveMonitorState()
    )

    fun start(sessionId: Long) {
        viewModelScope.launch {
            val session = sessionRepository.getSessionById(sessionId) ?: return@launch
            _state.value = _state.value.copy(
                sessionId = sessionId,
                medicationName = session.medicationName,
                doseMg = session.doseMg
            )

            dataAggregator.readingsFlow.collect { reading ->
                val current = _state.value
                _state.value = when (reading.sensorType) {
                    "HR" -> current.copy(hr = reading)
                    "SPO2" -> current.copy(spo2 = reading)
                    "EDA" -> current.copy(eda = reading)
                    "SKIN_TEMP" -> current.copy(skinTemp = reading)
                    "ACCEL" -> current.copy(motionIntensity = reading.value)
                    else -> current
                }
            }
        }

        viewModelScope.launch {
            while (true) {
                val session = sessionRepository.getSessionById(sessionId) ?: break
                val elapsed = System.currentTimeMillis() - session.startTimestamp
                _state.value = _state.value.copy(elapsedMs = elapsed)
                kotlinx.coroutines.delay(2_000)
            }
        }
    }

    fun endSession() {
        viewModelScope.launch {
            val id = _state.value.sessionId
            if (id >= 0) {
                sessionRepository.endSession(id)
            }
        }
    }
}
