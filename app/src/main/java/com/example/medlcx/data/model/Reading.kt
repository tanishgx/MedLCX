package com.example.medlcx.data.model

data class Reading(
    val id: Long,
    val sessionId: Long,
    val sensorType: SensorType,
    val value: Float,
    val valueJson: String?,
    val timestamp: Long
)

enum class SensorType(val value: String) {
    HR("HR"),
    HRV("HRV"),
    SPO2("SPO2"),
    ACCEL("ACCEL"),
    EDA("EDA"),
    SKIN_TEMP("SKIN_TEMP");

    companion object {
        fun from(value: String): SensorType =
            entries.firstOrNull { it.value == value } ?: HR
    }
}
