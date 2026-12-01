package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DisasterAlertEntity::class,
        WeatherCacheEntity::class,
        SafeFacilityEntity::class,
        TrustedContactEntity::class,
        FamilyCheckInEntity::class,
        PreparednessItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun disasterAlertDao(): DisasterAlertDao
    abstract fun weatherCacheDao(): WeatherCacheDao
    abstract fun safeFacilityDao(): SafeFacilityDao
    abstract fun trustedContactDao(): TrustedContactDao
    abstract fun familyCheckInDao(): FamilyCheckInDao
    abstract fun preparednessDao(): PreparednessDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "disaster_shield.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
