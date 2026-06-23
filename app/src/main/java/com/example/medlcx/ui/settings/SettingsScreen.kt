package com.example.medlcx.ui.settings

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text

import com.example.medlcx.alerts.AlertManager

@Composable
fun SettingsScreen(
    onBack: () -> Unit
) {
    var hrHigh by remember { mutableStateOf(AlertManager.hrHighThreshold.toInt().toString()) }
    var hrLow by remember { mutableStateOf(AlertManager.hrLowThreshold.toInt().toString()) }
    var spo2Min by remember { mutableStateOf(AlertManager.spo2MinThreshold.toInt().toString()) }
    var skinTempMax by remember { mutableStateOf(AlertManager.skinTempMaxThreshold.toString()) }

    ScalingLazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            ListHeader { Text("Alert Thresholds") }
        }

        item {
            TextField(
                value = hrHigh,
                onValueChange = { hrHigh = it },
                label = { Text("HR max (bpm)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            TextField(
                value = hrLow,
                onValueChange = { hrLow = it },
                label = { Text("HR min (bpm)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            TextField(
                value = spo2Min,
                onValueChange = { spo2Min = it },
                label = { Text("SpO2 min (%)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            TextField(
                value = skinTempMax,
                onValueChange = { skinTempMax = it },
                label = { Text("Skin temp max (°C)") },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                colors = TextFieldDefaults.colors()
            )
        }

        item {
            Button(
                onClick = {
                    AlertManager.hrHighThreshold = hrHigh.toFloatOrNull() ?: 120f
                    AlertManager.hrLowThreshold = hrLow.toFloatOrNull() ?: 45f
                    AlertManager.spo2MinThreshold = spo2Min.toFloatOrNull() ?: 92f
                    AlertManager.skinTempMaxThreshold = skinTempMax.toFloatOrNull() ?: 38.0f
                    onBack()
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Text("Save")
            }
        }

        item {
            Button(
                onClick = onBack,
                modifier = Modifier.fillMaxWidth().padding(8.dp)
            ) {
                Text("Back")
            }
        }
    }
}
