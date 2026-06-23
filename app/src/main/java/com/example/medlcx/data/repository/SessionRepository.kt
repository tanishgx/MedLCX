package com.example.medlcx.data.repository

import com.example.medlcx.data.db.dao.AlertDao
import com.example.medlcx.data.db.dao.MedicationDao
import com.example.medlcx.data.db.dao.ReadingDao
import com.example.medlcx.data.db.dao.SessionDao
import com.example.medlcx.data.db.entity.AlertEntity
import com.example.medlcx.data.db.entity.MedicationEntity
import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.db.entity.SessionEntity
import com.example.medlcx.data.model.SessionStatus
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao,
    private val readingDao: ReadingDao,
    private val alertDao: AlertDao,
    private val medicationDao: MedicationDao
) {

    fun getAllSessions(): Flow<List<SessionEntity>> = sessionDao.getAllSessions()

    fun getSessionByIdFlow(id: Long): Flow<SessionEntity?> = sessionDao.getSessionByIdFlow(id)

    suspend fun getSessionById(id: Long): SessionEntity? = sessionDao.getSessionById(id)

    fun getActiveSessionFlow(): Flow<SessionEntity?> = sessionDao.getActiveSessionFlow()

    suspend fun getActiveSession(): SessionEntity? = sessionDao.getActiveSession()

    suspend fun createSession(medicationName: String, doseMg: Float): Long {
        val session = SessionEntity(
            medicationName = medicationName,
            doseMg = doseMg,
            startTimestamp = System.currentTimeMillis(),
            status = SessionStatus.ACTIVE.value
        )
        return sessionDao.insert(session)
    }

    suspend fun endSession(id: Long, status: SessionStatus = SessionStatus.COMPLETE) {
        sessionDao.endSession(id, status.value, System.currentTimeMillis())
    }

    fun getReadingsBySession(sessionId: Long): Flow<List<ReadingEntity>> =
        readingDao.getReadingsBySession(sessionId)

    fun getReadingsBySessionAndType(sessionId: Long, sensorType: String): Flow<List<ReadingEntity>> =
        readingDao.getReadingsBySessionAndType(sessionId, sensorType)

    suspend fun getLatestReading(sessionId: Long, sensorType: String): ReadingEntity? =
        readingDao.getLatestReading(sessionId, sensorType)

    suspend fun insertReadings(readings: List<ReadingEntity>) =
        readingDao.insertAll(readings)

    suspend fun insertReading(reading: ReadingEntity) =
        readingDao.insert(reading)

    suspend fun getMinValue(sessionId: Long, sensorType: String): Float? =
        readingDao.getMinValue(sessionId, sensorType)

    suspend fun getMaxValue(sessionId: Long, sensorType: String): Float? =
        readingDao.getMaxValue(sessionId, sensorType)

    suspend fun getAvgValue(sessionId: Long, sensorType: String): Float? =
        readingDao.getAvgValue(sessionId, sensorType)

    fun getAlertsBySession(sessionId: Long): Flow<List<AlertEntity>> =
        alertDao.getAlertsBySession(sessionId)

    suspend fun getAlertsBySessionSync(sessionId: Long): List<AlertEntity> =
        alertDao.getAlertsBySessionSync(sessionId)

    suspend fun insertAlert(alert: AlertEntity): Long = alertDao.insert(alert)

    fun getAllMedications(): Flow<List<MedicationEntity>> = medicationDao.getAllMedications()

    suspend fun insertMedication(name: String, doseMg: Float): Long {
        return medicationDao.insert(MedicationEntity(name = name, defaultDoseMg = doseMg))
    }
}
