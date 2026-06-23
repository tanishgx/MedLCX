package com.example.medlcx.data.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "readings",
    indices = [
        Index("sessionId"),
        Index("sensorType"),
        Index("timestamp")
    ]
)
data class ReadingEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val sensorType: String,
    val value: Float,
    val valueJson: String? = null,
    val timestamp: Long
)
