package com.example.medlcx.data.model

data class Session(
    val id: Long,
    val medicationName: String,
    val doseMg: Float,
    val startTimestamp: Long,
    val endTimestamp: Long?,
    val status: SessionStatus
)

enum class SessionStatus(val value: String) {
    ACTIVE("ACTIVE"),
    COMPLETE("COMPLETE"),
    ABORTED("ABORTED");

    companion object {
        fun from(value: String): SessionStatus =
            entries.firstOrNull { it.value == value } ?: ACTIVE
    }
}
