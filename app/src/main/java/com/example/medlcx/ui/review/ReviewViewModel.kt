package com.example.medlcx.ui.review

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.medlcx.data.db.entity.AlertEntity
import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ReviewState(
    val sessionId: Long = -1L,
    val medicationName: String = "",
    val doseMg: Float = 0f,
    val startTimestamp: Long = 0L,
    val endTimestamp: Long? = null,
    val hrReadings: List<ReadingEntity> = emptyList(),
    val spo2Readings: List<ReadingEntity> = emptyList(),
    val accelReadings: List<ReadingEntity> = emptyList(),
    val edaReadings: List<ReadingEntity> = emptyList(),
    val skinTempReadings: List<ReadingEntity> = emptyList(),
    val alerts: List<AlertEntity> = emptyList(),
    val hrMin: Float? = null,
    val hrMax: Float? = null,
    val hrAvg: Float? = null,
    val spo2Min: Float? = null,
    val spo2Max: Float? = null,
    val spo2Avg: Float? = null
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val sessionRepository: SessionRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ReviewState())
    val state: StateFlow<ReviewState> = _state.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), ReviewState()
    )

    fun load(sessionId: Long) {
        viewModelScope.launch {
            val session = sessionRepository.getSessionById(sessionId) ?: return@launch
            _state.value = _state.value.copy(
                sessionId = sessionId,
                medicationName = session.medicationName,
                doseMg = session.doseMg,
                startTimestamp = session.startTimestamp,
                endTimestamp = session.endTimestamp
            )

            sessionRepository.getAlertsBySession(sessionId).collect { alerts ->
                _state.value = _state.value.copy(alerts = alerts)
            }
        }

        viewModelScope.launch {
            sessionRepository.getReadingsBySessionAndType(sessionId, "HR").collect { readings ->
                _state.value = _state.value.copy(hrReadings = readings)
            }
        }

        viewModelScope.launch {
            sessionRepository.getReadingsBySessionAndType(sessionId, "SPO2").collect { readings ->
                _state.value = _state.value.copy(spo2Readings = readings)
            }
        }

        viewModelScope.launch {
            sessionRepository.getReadingsBySessionAndType(sessionId, "ACCEL").collect { readings ->
                _state.value = _state.value.copy(accelReadings = readings)
            }
        }

        viewModelScope.launch {
            sessionRepository.getReadingsBySessionAndType(sessionId, "EDA").collect { readings ->
                _state.value = _state.value.copy(edaReadings = readings)
            }
        }

        viewModelScope.launch {
            sessionRepository.getReadingsBySessionAndType(sessionId, "SKIN_TEMP").collect { readings ->
                _state.value = _state.value.copy(skinTempReadings = readings)
            }
        }

        viewModelScope.launch {
            val hrMin = sessionRepository.getMinValue(sessionId, "HR")
            val hrMax = sessionRepository.getMaxValue(sessionId, "HR")
            val hrAvg = sessionRepository.getAvgValue(sessionId, "HR")
            val spo2Min = sessionRepository.getMinValue(sessionId, "SPO2")
            val spo2Max = sessionRepository.getMaxValue(sessionId, "SPO2")
            val spo2Avg = sessionRepository.getAvgValue(sessionId, "SPO2")
            _state.value = _state.value.copy(
                hrMin = hrMin, hrMax = hrMax, hrAvg = hrAvg,
                spo2Min = spo2Min, spo2Max = spo2Max, spo2Avg = spo2Avg
            )
        }
    }
}
