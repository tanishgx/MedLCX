package com.example.medlcx.data.model

data class Alert(
    val id: Long,
    val sessionId: Long,
    val sensorType: String,
    val value: Float,
    val threshold: Float,
    val direction: AlertDirection,
    val timestamp: Long
)

enum class AlertDirection(val value: String) {
    ABOVE("ABOVE"),
    BELOW("BELOW");

    companion object {
        fun from(value: String): AlertDirection =
            entries.firstOrNull { it.value == value } ?: ABOVE
    }
}
