package com.example.medlcx.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.medlcx.data.db.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ReadingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(readings: List<ReadingEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(reading: ReadingEntity)

    @Query("SELECT * FROM readings WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getReadingsBySession(sessionId: Long): Flow<List<ReadingEntity>>

    @Query("SELECT * FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType ORDER BY timestamp ASC")
    fun getReadingsBySessionAndType(sessionId: Long, sensorType: String): Flow<List<ReadingEntity>>

    @Query("SELECT * FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType AND timestamp > :since ORDER BY timestamp ASC")
    suspend fun getReadingsSince(sessionId: Long, sensorType: String, since: Long): List<ReadingEntity>

    @Query("SELECT * FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType ORDER BY timestamp DESC LIMIT 1")
    suspend fun getLatestReading(sessionId: Long, sensorType: String): ReadingEntity?

    @Query("SELECT COUNT(*) FROM readings WHERE sessionId = :sessionId")
    suspend fun getReadingCount(sessionId: Long): Int

    @Query("DELETE FROM readings WHERE sessionId = :sessionId")
    suspend fun deleteBySession(sessionId: Long)

    @Query("SELECT MIN(value) FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType")
    suspend fun getMinValue(sessionId: Long, sensorType: String): Float?

    @Query("SELECT MAX(value) FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType")
    suspend fun getMaxValue(sessionId: Long, sensorType: String): Float?

    @Query("SELECT AVG(value) FROM readings WHERE sessionId = :sessionId AND sensorType = :sensorType")
    suspend fun getAvgValue(sessionId: Long, sensorType: String): Float?
}
