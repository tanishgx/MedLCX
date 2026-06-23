package com.example.medlcx.data.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val medicationName: String,
    val doseMg: Float,
    val startTimestamp: Long,
    val endTimestamp: Long? = null,
    val status: String
)
