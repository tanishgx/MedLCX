package com.example.medlcx.ui.review

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.wear.compose.material.ListHeader
import androidx.wear.compose.material.ScalingLazyColumn
import androidx.wear.compose.material.Text

import com.example.medlcx.data.db.entity.AlertEntity
import com.example.medlcx.data.db.entity.ReadingEntity

@Composable
fun ReviewScreen(
    sessionId: Long,
    viewModel: ReviewViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(sessionId) {
        viewModel.load(sessionId)
    }

    ScalingLazyColumn(modifier = Modifier.fillMaxWidth()) {
        item {
            ListHeader { Text("6-Hour Review") }
        }

        item {
            Text(
                text = "${state.medicationName} (${state.doseMg.toInt()}mg)",
                fontWeight = FontWeight.Bold,
                modifier = Modifier.fillMaxWidth().padding(8.dp),
                textAlign = TextAlign.Center
            )
        }

        if (state.hrReadings.isNotEmpty()) {
            item {
                ChartSection(
                    title = "Heart Rate (bpm)",
                    readings = state.hrReadings,
                    startTime = state.startTimestamp,
                    lineColor = Color.Red,
                    min = state.hrMin,
                    max = state.hrMax,
                    avg = state.hrAvg
                )
            }
        }

        if (state.spo2Readings.isNotEmpty()) {
            item {
                ChartSection(
                    title = "SpO2 (%)",
                    readings = state.spo2Readings,
                    startTime = state.startTimestamp,
                    lineColor = Color.Cyan,
                    min = state.spo2Min,
                    max = state.spo2Max,
                    avg = state.spo2Avg
                )
            }
        }

        if (state.accelReadings.isNotEmpty()) {
            item {
                ChartSection(
                    title = "Motion Intensity (g)",
                    readings = state.accelReadings,
                    startTime = state.startTimestamp,
                    lineColor = Color.Green
                )
            }
        }

        if (state.edaReadings.isNotEmpty()) {
            item {
                ChartSection(
                    title = "EDA (µS)",
                    readings = state.edaReadings,
                    startTime = state.startTimestamp,
                    lineColor = Color.Yellow
                )
            }
        }

        if (state.skinTempReadings.isNotEmpty()) {
            item {
                ChartSection(
                    title = "Skin Temp (°C)",
                    readings = state.skinTempReadings,
                    startTime = state.startTimestamp,
                    lineColor = Color.Magenta
                )
            }
        }

        if (state.alerts.isNotEmpty()) {
            item {
                ListHeader { Text("Alerts (${state.alerts.size})") }
            }
            state.alerts.forEach { alert ->
                item {
                    Text(
                        text = "${alert.sensorType}: ${alert.value} " +
                                "${alert.direction} ${alert.threshold}",
                        fontSize = 11.sp,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChartSection(
    title: String,
    readings: List<ReadingEntity>,
    startTime: Long,
    lineColor: Color,
    min: Float? = null,
    max: Float? = null,
    avg: Float? = null
) {
    Column(modifier = Modifier.fillMaxWidth().padding(8.dp)) {
        Text(
            text = title,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp,
            modifier = Modifier.fillMaxWidth().padding(bottom = 2.dp)
        )

        if (min != null || max != null || avg != null) {
            val parts = mutableListOf<String>()
            min?.let { parts.add("Min: ${String.format("%.1f", it)}") }
            max?.let { parts.add("Max: ${String.format("%.1f", it)}") }
            avg?.let { parts.add("Avg: ${String.format("%.1f", it)}") }
            Text(
                text = parts.joinToString(" | "),
                fontSize = 10.sp,
                modifier = Modifier.fillMaxWidth().padding(bottom = 4.dp)
            )
        }

        SimpleLineChart(
            readings = readings,
            startTime = startTime,
            lineColor = lineColor,
            modifier = Modifier.fillMaxWidth().height(80.dp)
        )
    }
}

@Composable
private fun SimpleLineChart(
    readings: List<ReadingEntity>,
    startTime: Long,
    lineColor: Color,
    modifier: Modifier = Modifier
) {
    if (readings.isEmpty()) return

    val minTime = startTime.toFloat()
    val maxTime = readings.last().timestamp.toFloat().coerceAtLeast(minTime + 1)
    val minVal = readings.minOf { it.value }
    val maxVal = readings.maxOf { it.value }
    val valRange = (maxVal - minVal).coerceAtLeast(0.1f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val padding = 2.dp.toPx()
        val drawW = w - 2 * padding
        val drawH = h - 2 * padding

        val path = Path()
        readings.forEachIndexed { index, reading ->
            val x = padding + ((reading.timestamp - minTime) / (maxTime - minTime)) * drawW
            val y = padding + drawH - ((reading.value - minVal) / valRange) * drawH
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path, color = lineColor, style = Stroke(width = 1.5.dp.toPx()))
    }
}
