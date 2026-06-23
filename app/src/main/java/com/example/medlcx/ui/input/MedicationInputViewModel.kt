package com.example.medlcx.ui.input

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.medlcx.data.db.entity.MedicationEntity
import com.example.medlcx.data.repository.SessionRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MedicationInputState(
    val medicationName: String = "",
    val doseMg: String = "",
    val savedMedications: List<MedicationEntity> = emptyList(),
    val isCreatingSession: Boolean = false
)

@HiltViewModel
class MedicationInputViewModel @Inject constructor(
    private val sessionRepository: SessionRepository,
    application: Application
) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(MedicationInputState())
    val state: StateFlow<MedicationInputState> = _state.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5000), MedicationInputState()
    )

    init {
        viewModelScope.launch {
            sessionRepository.getAllMedications().collect { meds ->
                _state.value = _state.value.copy(savedMedications = meds)
            }
        }
    }

    fun updateMedicationName(name: String) {
        _state.value = _state.value.copy(medicationName = name)
    }

    fun updateDose(dose: String) {
        _state.value = _state.value.copy(doseMg = dose)
    }

    fun selectMedication(medication: MedicationEntity) {
        _state.value = _state.value.copy(
            medicationName = medication.name,
            doseMg = medication.defaultDoseMg.toInt().toString()
        )
    }

    fun createSession(onCreated: (sessionId: Long, medicationName: String) -> Unit) {
        val s = _state.value
        if (s.medicationName.isBlank() || s.doseMg.isBlank()) return

        _state.value = s.copy(isCreatingSession = true)

        viewModelScope.launch {
            val dose = s.doseMg.toFloatOrNull() ?: return@launch
            val sessionId = sessionRepository.createSession(s.medicationName, dose)
            onCreated(sessionId, s.medicationName)
            _state.value = _state.value.copy(isCreatingSession = false)
        }
    }
}
