package com.example.medlcx.data.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.example.medlcx.data.db.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Update
    suspend fun update(session: SessionEntity)

    @Query("SELECT * FROM sessions ORDER BY id DESC")
    fun getAllSessions(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getSessionById(id: Long): SessionEntity?

    @Query("SELECT * FROM sessions WHERE id = :id")
    fun getSessionByIdFlow(id: Long): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE status = :status ORDER BY startTimestamp DESC")
    fun getSessionsByStatus(status: String): Flow<List<SessionEntity>>

    @Query("UPDATE sessions SET status = :status, endTimestamp = :endTimestamp WHERE id = :id")
    suspend fun endSession(id: Long, status: String, endTimestamp: Long)

    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startTimestamp DESC LIMIT 1")
    suspend fun getActiveSession(): SessionEntity?

    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startTimestamp DESC LIMIT 1")
    fun getActiveSessionFlow(): Flow<SessionEntity?>
}
