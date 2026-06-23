package com.example.medlcx.di

import android.content.Context
import androidx.room.Room
import com.example.medlcx.data.db.AppDatabase
import com.example.medlcx.data.db.dao.AlertDao
import com.example.medlcx.data.db.dao.MedicationDao
import com.example.medlcx.data.db.dao.ReadingDao
import com.example.medlcx.data.db.dao.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "medtracker.db"
        ).build()
    }

    @Provides
    fun provideSessionDao(db: AppDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideReadingDao(db: AppDatabase): ReadingDao = db.readingDao()

    @Provides
    fun provideAlertDao(db: AppDatabase): AlertDao = db.alertDao()

    @Provides
    fun provideMedicationDao(db: AppDatabase): MedicationDao = db.medicationDao()
}
