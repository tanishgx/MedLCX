package com.example.medlcx.ui.input

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text
import androidx.wear.compose.material.items

@Composable
fun MedicationInputScreen(
    onSessionCreated: (Long, String) -> Unit,
    viewModel: MedicationInputViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    ScalingLazyColumn(
        modifier = Modifier.fillMaxWidth()
    ) {
        item {
            ListHeader {
                Text("New Medication")
            }
        }

        item {
            TextField(
                value = state.medicationName,
                onValueChange = viewModel::updateMedicationName,
                label = { Text("Medication") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            TextField(
                value = state.doseMg,
                onValueChange = viewModel::updateDose,
                label = { Text("Dose (mg)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            Button(
                onClick = { viewModel.createSession(onSessionCreated) },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                enabled = state.medicationName.isNotBlank() &&
                        state.doseMg.isNotBlank() &&
                        !state.isCreatingSession
            ) {
                Text("Start Tracking")
            }
        }

        if (state.savedMedications.isNotEmpty()) {
            item {
                ListHeader { Text("Saved Medications") }
            }

            items(state.savedMedications) { med ->
                Button(
                    onClick = { viewModel.selectMedication(med) },
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${med.name} (${med.defaultDoseMg.toInt()}mg)",
                        textAlign = TextAlign.Start,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
