package com.example.medlcx.data.repository

import com.example.medlcx.data.db.dao.ReadingDao
import com.example.medlcx.data.db.entity.ReadingEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SensorRepository @Inject constructor(
    private val readingDao: ReadingDao
) {

    suspend fun saveReadings(readings: List<ReadingEntity>) {
        readingDao.insertAll(readings)
    }

    suspend fun saveReading(reading: ReadingEntity) {
        readingDao.insert(reading)
    }

    fun getReadingsBySession(sessionId: Long): Flow<List<ReadingEntity>> =
        readingDao.getReadingsBySession(sessionId)

    fun getReadingsBySessionAndType(sessionId: Long, sensorType: String): Flow<List<ReadingEntity>> =
        readingDao.getReadingsBySessionAndType(sessionId, sensorType)

    suspend fun getLatestReading(sessionId: Long, sensorType: String): ReadingEntity? =
        readingDao.getLatestReading(sessionId, sensorType)
}
