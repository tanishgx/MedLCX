package com.example.medlcx.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.medlcx.data.db.entity.AlertEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertDao {

    @Insert
    suspend fun insert(alert: AlertEntity): Long

    @Query("SELECT * FROM alerts WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getAlertsBySession(sessionId: Long): Flow<List<AlertEntity>>

    @Query("SELECT * FROM alerts WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    suspend fun getAlertsBySessionSync(sessionId: Long): List<AlertEntity>

    @Query("DELETE FROM alerts WHERE sessionId = :sessionId")
    suspend fun deleteBySession(sessionId: Long)
}
