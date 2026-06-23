package com.example.medlcx.data.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.medlcx.data.db.dao.AlertDao
import com.example.medlcx.data.db.dao.MedicationDao
import com.example.medlcx.data.db.dao.ReadingDao
import com.example.medlcx.data.db.dao.SessionDao
import com.example.medlcx.data.db.entity.AlertEntity
import com.example.medlcx.data.db.entity.MedicationEntity
import com.example.medlcx.data.db.entity.ReadingEntity
import com.example.medlcx.data.db.entity.SessionEntity

@Database(
    entities = [
        SessionEntity::class,
        ReadingEntity::class,
        AlertEntity::class,
        MedicationEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun readingDao(): ReadingDao
    abstract fun alertDao(): AlertDao
    abstract fun medicationDao(): MedicationDao
}
