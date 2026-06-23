package com.example.medlcx.ui.monitor

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text


@Composable
fun LiveMonitorScreen(
    sessionId: Long,
    onSessionEnded: () -> Unit,
    viewModel: LiveMonitorViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(sessionId) {
        viewModel.start(sessionId)
    }

    ScalingLazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            ListHeader { Text(state.medicationName) }
        }

        item {
            val remaining = maxOf(0, state.totalDurationMs - state.elapsedMs)
            val hours = remaining / (60 * 60 * 1000)
            val minutes = (remaining % (60 * 60 * 1000)) / (60 * 1000)
            Text(
                text = "${hours}h ${minutes}m remaining",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                textAlign = TextAlign.Center
            )
        }

        if (state.offWrist) {
            item {
                Text(
                    text = "Watch removed — paused",
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }

        item {
            SensorTile("Heart Rate", state.hr?.value?.toInt()?.toString() ?: "--", "bpm")
        }

        item {
            SensorTile("Motion", String.format("%.2f", state.motionIntensity), "g")
        }

        item {
            SensorTile("SpO2", state.spo2?.value?.toInt()?.toString() ?: "--", "%")
        }

        if (state.eda != null) {
            item {
                SensorTile("EDA", String.format("%.1f", state.eda?.value ?: 0f), "µS")
            }
        }

        if (state.skinTemp != null) {
            item {
                SensorTile("Skin Temp", String.format("%.1f", state.skinTemp?.value ?: 0f), "°C")
            }
        }

        item {
            Button(
                onClick = {
                    viewModel.endSession()
                    onSessionEnded()
                },
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                colors = ButtonDefaults.buttonColors()
            ) {
                Text("End Session")
            }
        }
    }
}

@Composable
private fun SensorTile(label: String, value: String, unit: String) {
    Text(
        text = "$label: $value $unit",
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
        fontSize = 14.sp
    )
}
