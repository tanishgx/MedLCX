package com.example.medlcx.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerts")
data class AlertEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val sensorType: String,
    val value: Float,
    val threshold: Float,
    val direction: String,
    val timestamp: Long
)
